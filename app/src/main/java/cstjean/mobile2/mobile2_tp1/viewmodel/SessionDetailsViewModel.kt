package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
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
}
