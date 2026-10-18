package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran où l'on coche les exercices d'une séance de
 * musculation. La séance est observée de façon réactive.
 *
 * @property repository Source de données utilisée pour observer et modifier la séance.
 * @property idSession Identifiant de la séance affichée.
 */
class WorkoutViewModel(
    private val repository: ISessionRepository,
    private val idSession: Int
) : ViewModel() {

    val session: StateFlow<Session?> = repository.observeSession(idSession)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /** Coche ou décoche un exercice de la séance. */
    fun toggleExercise(exercise: Exercise) {
        viewModelScope.launch {
            repository.updateExerciseCompletion(idSession, exercise.id, !exercise.completed)
        }
    }
}
