package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.data.Training
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionRepository
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran de création d'un nouvel entrainement.
 *
 * @property repository Source de données utilisée pour charger et modifier la séance.
 */
class SessionTrainingViewModel (
    private val repository: ISessionRepository = FakeSessionRepository()
) : ViewModel(){
    val trainingList = mutableStateListOf<Training>()

    private val _uiState = MutableStateFlow(SessionTrainingUiState())
    val uiState: StateFlow<SessionTrainingUiState> = _uiState.asStateFlow()


    fun addTraining(training: Training) {
        viewModelScope.launch {
            try {
                repository.addTraining(training)

                _uiState.update { state ->
                    state.copy(
                        training = training,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        error = e.message ?: "Une erreur est survenue lors de l'enregistrement."
                    )
                }
            }
        }
    }
}
