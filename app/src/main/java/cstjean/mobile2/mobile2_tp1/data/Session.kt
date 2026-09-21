package cstjean.mobile2.mobile2_tp1.data

/**
 * Représente une séance d'entraînement planifiée.
 *
 * @property id Identifiant unique de la séance.
 * @property training Entraînement associé à cette séance.
 * @property completed Indique si la séance a été complétée.
 * @property isFavorite Indique si la séance est marquée comme favorite (faux par défaut).
 */
data class Session(
    val id: Int,
    val training: Training,
    val completed: Boolean,
    val isFavorite: Boolean = false,
)