package cstjean.mobile2.mobile2_tp1.data

/**
 * Représente une séance d'entraînement planifiée.
 *
 * @property id Identifiant unique de la séance.
 * @property completed Indique si la séance a été complétée.
 * @property isFavorite Indique si la séance est marquée comme favorite (faux par défaut).
 * @property exercises Exercices de la séance (vide par défaut).
 */
data class Session(
    val id: Int,
    val completed: Boolean,
    val isFavorite: Boolean = false,
    val exercises: List<Exercise> = emptyList(),
) {
    /** Premier exercice de la séance, utilisé pour l'affichage (titre, type, lieu...). */
    val firstExercise: Exercise?
        get() = exercises.firstOrNull()
}
