package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Session

data class SessionUiState(
    val sessions: List<Session> = emptyList(),
    val nextSession: Session? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

