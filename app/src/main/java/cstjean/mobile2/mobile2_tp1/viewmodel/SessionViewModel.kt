package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionRepository
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


/**
 * ViewModel de l'écran du tableau de bord. Gère le chargement des séances et
 * détermine la prochaine séance à afficher.
 *
 * @property repository Source de données utilisée pour charger les séances.
 */
class SessionViewModel(
    private val repository: ISessionRepository = FakeSessionRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    /**
     * Détermine la prochaine séance non complétée et met à jour l'état.
     *
     * @param sessions Liste des séances à partir de laquelle chercher.
     */
    fun nextSession(sessions: List<Session>) {
        val nextSession: Session? = _uiState.value.sessions.firstOrNull { !it.completed }
        _uiState.update { it.copy(nextSession = nextSession) }
    }

    /**
     * Recharge les séances depuis le repository. Appelé à l'entrée sur
     * l'écran (y compris lors d'un retour depuis la fiche détaillée) afin de
     * refléter les changements faits ailleurs (complétion, suppression, ...).
     */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val sessions = repository.loadSessions()
                _uiState.update {
                    it.copy(
                        sessions = sessions,
                        isLoading = false
                    )
                }
                nextSession(_uiState.value.sessions)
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