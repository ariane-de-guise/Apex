package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran de création/modification d'une séance.
 *
 * @property repository Source de données utilisée pour charger et modifier la séance.
 * @property idSession Identifiant de la séance à modifier, ou null pour une création.
 */
class SessionExerciseViewModel (
    private val repository: ISessionRepository,
    private val idSession: Int? = null
) : ViewModel() {
    private val _uiState = MutableStateFlow(SessionExerciseUiState(isLoading = idSession != null))

    val uiState = _uiState.asStateFlow()

    init {
        if (idSession != null) loadSession(idSession)
    }

    /** Charge la séance à modifier : le 1er exercice remplit le formulaire, les autres la liste. */
    private fun loadSession(id: Int) {
        viewModelScope.launch {
            try {
                val session = repository.findSession(id)
                _uiState.update {
                    it.copy(
                        exercise = session?.firstExercise,
                        exercises = session?.exercises.orEmpty().drop(1).map { exercise ->
                            ExerciseInput(
                                exercise = exercise,
                                sets = exercise.sets?.toString().orEmpty(),
                                reps = exercise.reps?.toString().orEmpty(),
                                load = exercise.load?.toString().orEmpty()
                            )
                        },
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    /** Ajoute un exercice MoveBase sélectionné à la séance. */
    fun addExercise(exercise: Exercise) {
        _uiState.update { it.copy(exercises = it.exercises + ExerciseInput(exercise)) }
    }

    /** Retire l'exercice à la position [index]. */
    fun removeExercise(index: Int) {
        _uiState.update { it.copy(exercises = it.exercises.filterIndexed { i, _ -> i != index }) }
    }

    fun updateSets(index: Int, sets: String) = updateInput(index) { it.copy(sets = sets) }

    fun updateReps(index: Int, reps: String) = updateInput(index) { it.copy(reps = reps) }

    fun updateLoad(index: Int, load: String) = updateInput(index) { it.copy(load = load) }

    private fun updateInput(index: Int, transform: (ExerciseInput) -> ExerciseInput) {
        _uiState.update {
            it.copy(exercises = it.exercises.mapIndexed { i, input -> if (i == index) transform(input) else input })
        }
    }

    /**
     * Sauvegarde la séance (création ou modification) avec ses exercices.
     * Les exercices MoveBase sont gardés seulement pour une séance de musculation.
     *
     * @param exercise Exercice contenant les champs du formulaire.
     * @param onSuccess Action à effectuer une fois la séance enregistrée.
     */
    fun saveSession(exercise: Exercise, onSuccess: () -> Unit) {
        val moveBaseExercises = if (exercise.type == TypeActivity.MUSCILATION) {
            _uiState.value.exercises.map { input ->
                input.exercise.copy(
                    sets = input.sets.toIntOrNull(),
                    reps = input.reps.toIntOrNull(),
                    load = input.load.replace(',', '.').toDoubleOrNull()
                )
            }
        } else {
            emptyList()
        }
        val exercises = listOf(exercise) + moveBaseExercises

        viewModelScope.launch {
            try {
                if (idSession == null) {
                    repository.addSession(exercises)
                } else {
                    repository.updateSession(idSession, exercises)
                }
                onSuccess()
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
