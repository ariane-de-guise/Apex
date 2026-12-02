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
 * ViewModel de l'écran de détails d'une séance. Observe la séance à partir de
 * son identifiant, permet de la supprimer ou de modifier son statut de
 * complétion, et démarre ou arrête son suivi GPS.
 *
 * @property repository Source de données utilisée pour charger et modifier la séance.
 * @property idSession Identifiant de la séance à afficher.
 */
class SessionDetailsViewModel(
    private val repository: ISessionRepository,
    private val idSession: Int
) : ViewModel() {

    /** État courant du suivi GPS (durée, distance et séance suivie). */
    val trackingState: StateFlow<TrackingState> = FusedLocationRepository.state

    /** État de l'écran, mis à jour à chaque modification de la séance dans Room. */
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

    /**
     * Démarre le service de suivi GPS pour cette séance, si aucun autre suivi n'est actif.
     *
     * @param context Contexte utilisé pour démarrer le service.
     */
    fun startTracking(context: Context) {
        val currentState = FusedLocationRepository.state.value
        if (currentState.isTracking && currentState.sessionId != idSession) return

        val intent = Intent(context, TrackingService::class.java).apply {
            putExtra(TrackingService.EXTRA_SESSION_ID, idSession)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    /**
     * Demande l'arrêt du suivi. Le service enregistre lui-même la durée et la distance
     * dans Room, que l'arrêt vienne de la fiche ou du bouton « Arrêter » de la notification.
     *
     * @param context Contexte utilisé pour arrêter le service.
     */
    fun stopTracking(context: Context) {
        val intent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_STOP
        }
        context.startService(intent)
    }
}
