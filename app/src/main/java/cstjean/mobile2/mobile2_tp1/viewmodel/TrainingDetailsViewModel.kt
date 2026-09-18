package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.ui.theme.repository.FakeTrainingRepository
import cstjean.mobile2.mobile2_tp1.ui.theme.repository.ITrainingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TrainingDetailsViewModel(
    private val repository: ITrainingRepository = FakeTrainingRepository(),
    private val idTraining: Int
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(TrainingDetailsUiState())

    val uiState =
        _uiState.asStateFlow()

    init {
        chargerTraining()
    }

    fun supprimerTraining() {
        viewModelScope.launch {
            repository.supprimerTraining(idTraining)
        }
    }

    private fun chargerTraining() {

        viewModelScope.launch {

            _uiState.update {
                it.copy(isLoading = true)
            }

            try {

                val training =
                    repository.trouverTraining(idTraining)

                _uiState.update {
                    it.copy(
                        training = training,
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