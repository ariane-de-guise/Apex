package cstjean.mobile2.mobile2_tp1.viewmodel

import android.content.Context
import android.content.Intent
import android.location.Location
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.repository.FusedLocationRepository
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import cstjean.mobile2.mobile2_tp1.repository.TrackingState
import cstjean.mobile2.mobile2_tp1.service.TrackingService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran de détails d'une séance. Charge la séance à partir de
 * son identifiant et permet de la supprimer ou de modifier son statut de
 * complétion.
 *
 * @property repository Source de données utilisée pour charger et modifier la séance.
 * @property idSession Identifiant de la séance à afficher.
 */
class SessionDetailsViewModel(
    private val repository: ISessionRepository,
    private val idSession: Int
) : ViewModel() {

    val trackingState: StateFlow<TrackingState> = FusedLocationRepository.state
    val uiState: StateFlow<SessionDetailsUiState> = repository.observeSession(idSession)
        .map { session -> SessionDetailsUiState(session = session, isLoading = false) }
        .catch { e ->
            emit(SessionDetailsUiState(error = e.message, isLoading = false))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SessionDetailsUiState(isLoading = true)
        )

    /** Supprime la séance affichée. */
    fun deleteSession() {
        viewModelScope.launch {
            repository.deleteSession(idSession)
        }
    }

    /**
     * Met à jour le statut de complétion de la séance affichée.
     *
     * @param completed Nouveau statut de complétion.
     */
    fun updateCompletion(completed: Boolean) {
        viewModelScope.launch {
            repository.updateCompletion(idSession, completed)
        }
    }

    /** Démarre le service de suivi GPS pour cette séance, si aucun autre suivi n'est actif. */
    fun startTracking(context: Context) {
        val currentState = FusedLocationRepository.state.value
        if (currentState.isTracking && currentState.sessionId != idSession) return

        val intent = Intent(context, TrackingService::class.java).apply {
            putExtra(TrackingService.EXTRA_SESSION_ID, idSession)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    /**
     * Arrête le suivi, enregistre son résultat pour cette séance et appelle [onStopped].
     *
     * @param context Contexte utilisé pour arrêter le service.
     * @param onStopped Action exécutée après l'enregistrement du résultat.
     */
    fun stopTracking(context: Context, onStopped: () -> Unit) {
        val intent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_STOP
        }
        context.startService(intent)

        val result = FusedLocationRepository.stopTracking()
        viewModelScope.launch {
            repository.updateTrackingResult(idSession, result.distanceMeters, result.elapsedSeconds)
            onStopped()
        }
    }
}
