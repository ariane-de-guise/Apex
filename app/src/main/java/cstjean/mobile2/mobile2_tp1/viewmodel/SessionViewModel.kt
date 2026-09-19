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


class SessionViewModel(
    private val repository: ISessionRepository = FakeSessionRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()


    init {
        loadSessions()
    }

    fun nextSession(sessions: List<Session>) {
        val nextSession: Session? = _uiState.value.sessions.firstOrNull { !it.completed }
        _uiState.update { it.copy(nextSession = nextSession) }
    }

    private fun loadSessions() {
        viewModelScope.launch {
            _uiState.update { it.copy() }
            try {
                val sessions = repository.loadSessions()
                _uiState.update {
                    it.copy(
                        sessions = sessions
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