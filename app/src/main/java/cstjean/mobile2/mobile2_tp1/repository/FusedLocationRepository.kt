package cstjean.mobile2.mobile2_tp1.repository

import android.annotation.SuppressLint
import android.location.Location
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow

/**
 * État du suivi GPS d'une séance.
 *
 * @property isTracking Indique si un suivi est en cours.
 * @property sessionId Identifiant de la séance suivie, ou `null`.
 * @property elapsedSeconds Durée écoulée du suivi, en secondes.
 * @property distanceMeters Distance parcourue, en mètres.
 */
data class TrackingState(
    val isTracking: Boolean = false,
    val sessionId: Int? = null,
    val elapsedSeconds: Long = 0,
    val distanceMeters: Double = 0.0
)

/**
 * Fournit les positions GPS avec le Fused Location Provider. L'état du suivi est
 * partagé (compagnon) entre le service de suivi et l'interface.
 *
 * @property client Client Google Play Services utilisé pour obtenir les positions.
 */
class FusedLocationRepository(
    private val client: FusedLocationProviderClient
) {
    companion object {
        private val _state = MutableStateFlow(TrackingState())
        val state: StateFlow<TrackingState> = _state.asStateFlow()

        private var lastLocation: Location? = null

        /** Initialise l'état du suivi pour la séance identifiée. */
        fun startTracking(sessionId: Int) {
            lastLocation = null
            _state.value = TrackingState(
                isTracking = true,
                sessionId = sessionId,
                elapsedSeconds = 0,
                distanceMeters = 0.0
            )
        }

        /** Met à jour la durée écoulée du suivi. */
        fun updateTick(seconds: Long) {
            _state.value = _state.value.copy(elapsedSeconds = seconds)
        }

        /** Ajoute au suivi la distance séparant la position reçue de la précédente. */
        fun onLocationReceived(newLocation: Location) {
            lastLocation?.let { prev ->
                val delta = prev.distanceTo(newLocation)
                if (delta > 0.5) {
                    _state.value = _state.value.copy(
                        distanceMeters = _state.value.distanceMeters + delta
                    )
                }
            }
            lastLocation = newLocation
        }

        /** Termine le suivi, réinitialise son état et retourne son dernier résultat. */
        fun stopTracking(): TrackingState {
            val finalState = _state.value
            _state.value = TrackingState(isTracking = false)
            lastLocation = null
            return finalState
        }
    }

    /** Émet les positions GPS et retire les mises à jour lorsque le flux est annulé. */
    @SuppressLint("MissingPermission")
    fun positions(): Flow<Location> = callbackFlow {
        // La haute précision aide à calculer la distance; 3 s entre les mises à jour,
        // avec un minimum de 2 s, garde le suivi réactif sans solliciter le GPS chaque seconde.
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            3_000L
        )
            .setMinUpdateIntervalMillis(2_000L)
            .setMinUpdateDistanceMeters(1f)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { trySend(it) }
            }
        }

        Log.d("Localisation", "Démarrage des mises à jour")
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())

        awaitClose {
            Log.d("Localisation", "Arrêt des mises à jour")
            client.removeLocationUpdates(callback)
        }
    }
}
