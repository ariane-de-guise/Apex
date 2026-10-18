package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Exercise


/**
 * État de l'interface de l'écran de création d'un nouvel exercice.
 *
 * @property exercise Nouvel exercice qui est créé ou null s'il n'y en a pas.
 * @property error Message d'erreur à afficher.
 */
data class SessionExerciseUiState (
    val exercise : Exercise? = null,
    val error: String? = null
)
