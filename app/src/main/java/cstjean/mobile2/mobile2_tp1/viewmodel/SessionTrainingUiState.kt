package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Training

data class SessionTrainingUiState (
    val training : Training? = null,
    val error: String? = null
)