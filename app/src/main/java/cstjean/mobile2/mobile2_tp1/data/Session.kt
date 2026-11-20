package cstjean.mobile2.mobile2_tp1.data

import java.time.LocalDateTime
import kotlin.time.Duration

/**
 * Représente une séance d'entraînement planifiée.
 *
 * @property id Identifiant unique de la séance.
 * @property title Titre de la séance.
 * @property type Type d'activité de la séance.
 * @property place Lieu où se déroule la séance.
 * @property isOutside Indique si la séance se déroule à l'extérieur.
 * @property intensity Niveau d'intensité de la séance (ex. : 1 à 10).
 * @property note Notes ou consignes supplémentaires pour la séance.
 * @property completed Indique si la séance a été complétée.
 * @property isFavorite Indique si la séance est marquée comme favorite (faux par défaut).
 * @property exercises Exercices MoveBase de la séance (musculation seulement, vide par défaut).
 * @property scheduledAt Date et heure prévues pour la séance.
 * @property isReminderEnabled Indique si le rappel pour la séance est activé.
 * @property isReminderSent Indique si la notification de rappel a déjà été envoyée.
 * @property distanceMeters Distance enregistrée lors du suivi GPS (en mètres).
 * @property duration Durée enregistrée lors du suivi GPS.
 * @property travelledDistance Distance parcourue (en kilomètres).
 */
data class Session(
    val id: Int = 0,
    val title: String,
    val type: TypeActivity,
    val place: String = "",
    val isOutside: Boolean = false,
    val intensity: Int = 0,
    val note: String = "",
    val completed: Boolean = false,
    val isFavorite: Boolean = false,
    val exercises: List<Exercise> = emptyList(),
    val scheduledAt: LocalDateTime? = null,
    val isReminderEnabled: Boolean = false,
    val isReminderSent: Boolean = false,
    val distanceMeters: Double? = null,
    val duration: Duration? = null,
    val travelledDistance: Double? = null
)
