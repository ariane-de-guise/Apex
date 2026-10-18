package cstjean.mobile2.mobile2_tp1.data

import kotlinx.serialization.Serializable

/**
 * Représente les caractéristiques d'un entraînement.
 *
 * @property id Identifiant unique de l'entraînement.
 * @property title Titre de l'entraînement.
 * @property type Type d'activité de l'entraînement.
 * @property place Lieu où se déroule l'entraînement.
 * @property isOutside Indique si l'entraînement se déroule à l'extérieur.
 * @property intensity Niveau d'intensité de l'entraînement (ex. : 1 à 10).
 * @property note Notes ou consignes supplémentaires pour l'entraînement.
 */
@Serializable
data class Training (
    val id: Int,
    val title: String,
    val type: TypeActivity,
    val place: String,
    val isOutside: Boolean,
    val intensity: Int,
    val note: String,
)