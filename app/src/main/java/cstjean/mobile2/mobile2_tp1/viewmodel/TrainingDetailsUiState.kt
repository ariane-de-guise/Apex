package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Training

data class TrainingDetailsUiState (
    val training: Training? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)