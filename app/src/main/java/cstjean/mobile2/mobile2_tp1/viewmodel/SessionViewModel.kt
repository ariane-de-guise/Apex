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
import kotlin.collections.emptyList


/**
 * ViewModel de l'écran du tableau de bord. Gère le chargement des séances et
 * détermine la prochaine séance à afficher.
 *
 * @property repository Source de données utilisée pour charger les séances.
 */
class SessionViewModel(private val repository: ISessionRepository) : ViewModel() {
    private val _errorMessage = MutableStateFlow<String?>(null)

    // On combine le Flow de Room avec nos états locaux de tri et de sélection
    val uiState: StateFlow<SessionUiState> = repository.observeSessions()
        .catch { e ->
            _errorMessage.value = e.message
            emit(emptyList())
        }.map { sessions ->
        val nextSession = sessions.firstOrNull { !it.completed }
        SessionUiState(
            sessions = sessions,
            nextSession = nextSession,
            isLoading = false,
            error = _errorMessage.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SessionUiState(isLoading = true)
    )

    fun eraseError() {
        _errorMessage.value = null
    }
}