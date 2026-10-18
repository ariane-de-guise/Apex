package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran de création d'un nouvel exercice.
 *
 * @property repository Source de données utilisée pour charger et modifier la séance.
 */
class SessionExerciseViewModel (
    private val repository: ISessionRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SessionExerciseUiState())
    /**
     * Crée une nouvelle séance contenant l'exercice.
     *
     * @param exercise Exercice de la nouvelle séance.
     */
    fun addSession(exercise: Exercise) {
        viewModelScope.launch {
            try {
                repository.addSession(exercise)

                _uiState.update { state ->
                    state.copy(
                        exercise = exercise,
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
