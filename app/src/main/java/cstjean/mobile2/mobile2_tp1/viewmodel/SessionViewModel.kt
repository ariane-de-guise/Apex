package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran du tableau de bord. Gère le chargement des séances et
 * les observe de façon réactive.
 *
 * @property repository Source de données utilisée pour observer les séances.
 */
class SessionViewModel(
    private val repository: ISessionRepository
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SessionUiState> = repository.observeSessions()
        .catch { e ->
            _errorMessage.value = e.message
            emit(emptyList())
        }
        .map { sessions ->
            SessionUiState(
                sessions = sessions,
                isLoading = false,
                error = _errorMessage.value
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SessionUiState(isLoading = true)
        )

    /** Inverse le statut favori d'une séance. */
    fun toggleFavorite(session: Session) {
        viewModelScope.launch {
            repository.toggleFavorite(session.id)
        }
    }

    /** Efface le message d'erreur actuellement affiché. */
    fun eraseError() {
        _errorMessage.value = null
    }
}
