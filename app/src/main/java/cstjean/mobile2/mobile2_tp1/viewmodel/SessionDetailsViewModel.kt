package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionRepository
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    private val repository: ISessionRepository = FakeSessionRepository(),
    private val idSession: Int
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(SessionDetailsUiState())

    val uiState =
        _uiState.asStateFlow()

    init {
        loadSession()
    }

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
            _uiState.update { state ->
                state.copy(session = state.session?.copy(completed = completed))
            }
        }
    }

    /** Charge la séance depuis le repository à partir de [idSession]. */
    private fun loadSession() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(isLoading = true)
            }

            try {

                val session =
                    repository.findSession(idSession)

                _uiState.update {
                    it.copy(
                        session = session,
                        isLoading = false
                    )
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
}
