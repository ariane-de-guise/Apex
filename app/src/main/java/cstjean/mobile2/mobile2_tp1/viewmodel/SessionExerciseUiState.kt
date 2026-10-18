package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Exercise


/**
 * Exercice MoveBase ajouté à la séance, avec les champs saisis par
 * l'utilisateur (gardés en texte pendant la saisie).
 *
 * @property exercise Exercice MoveBase sélectionné.
 * @property sets Nombre de séries saisi.
 * @property reps Nombre de répétitions saisi.
 * @property load Charge saisie (facultative).
 */
data class ExerciseInput(
    val exercise: Exercise,
    val sets: String = "",
    val reps: String = "",
    val load: String = ""
) {
    val isSetsValid: Boolean get() = (sets.toIntOrNull() ?: 0) > 0
    val isRepsValid: Boolean get() = (reps.toIntOrNull() ?: 0) > 0
    val isLoadValid: Boolean get() = load.isBlank() || load.replace(',', '.').toDoubleOrNull() != null
}

/**
 * État de l'interface de l'écran de création/modification d'une séance.
 *
 * @property exercise Premier exercice de la séance (champs du formulaire) chargé en modification, ou null.
 * @property exercises Exercices MoveBase ajoutés à la séance (musculation).
 * @property isLoading Indique si la séance à modifier est en cours de chargement.
 * @property error Message d'erreur à afficher.
 */
data class SessionExerciseUiState (
    val exercise : Exercise? = null,
    val exercises: List<ExerciseInput> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    /** Vrai si tous les exercices ajoutés ont des séries, répétitions et charge valides. */
    val areExercisesValid: Boolean
        get() = exercises.all { it.isSetsValid && it.isRepsValid && it.isLoadValid }
}
