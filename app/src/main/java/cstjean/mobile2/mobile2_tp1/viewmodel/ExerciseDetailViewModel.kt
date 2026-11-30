package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel de la fiche détaillée d'un exercice. L'exercice est observé dans Room
 * à travers sa séance : la fiche se met à jour si l'exercice est modifié.
 *
 * @property repository Source de données des séances.
 * @property idSession Identifiant de la séance qui contient l'exercice.
 * @property idExercise Identifiant de l'exercice à afficher.
 */
class ExerciseDetailViewModel(
    private val repository: ISessionRepository,
    private val idSession: Int,
    private val idExercise: Int
) : ViewModel() {

    /** Exercice affiché, ou `null` pendant le chargement ou s'il n'existe plus. */
    val exercise: StateFlow<Exercise?> = repository.observeSession(idSession)
        .map { session -> session?.exercises?.firstOrNull { it.id == idExercise } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
}
