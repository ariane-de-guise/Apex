package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import java.time.LocalDateTime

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
 * @property session Séance chargée en modification (champs du formulaire), ou null.
 * @property exercises Exercices MoveBase ajoutés à la séance (musculation).
 * @property isLoading Indique si la séance à modifier est en cours de chargement.
 * @property error Message d'erreur à afficher.
 */
data class SessionExerciseUiState (
    val session: Session? = null,
    val exercises: List<ExerciseInput> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    /** Vrai si tous les exercices ajoutés ont des séries, répétitions et charge valides. */
    val areExercisesValid: Boolean
        get() = exercises.all { it.isSetsValid && it.isRepsValid && it.isLoadValid }

    /**
     * Valide les champs du formulaire (règles du TP #1 et du rappel). Appelée à chaque
     * changement pour une validation en temps réel.
     *
     * @param title Titre saisi.
     * @param place Lieu saisi.
     * @param isPlaceTouched Vrai si le champ du lieu a déjà été modifié (l'erreur n'est affichée qu'ensuite).
     * @param type Type d'activité choisi.
     * @param scheduledAt Date et heure prévues, ou null.
     * @param isReminderEnabled Vrai si le rappel est activé.
     * @param now Instant de référence pour vérifier que la date est dans le futur.
     * @return Le résultat de la validation.
     */
    fun validate(
        title: String,
        place: String,
        isPlaceTouched: Boolean,
        type: TypeActivity,
        scheduledAt: LocalDateTime?,
        isReminderEnabled: Boolean,
        now: LocalDateTime = LocalDateTime.now()
    ): SessionFormValidation {
        // Si le rappel est actif, la date et l'heure sont obligatoires et doivent être dans le futur
        val scheduledAtError = when {
            !isReminderEnabled -> null
            scheduledAt == null -> ScheduledAtError.REQUIRED
            !scheduledAt.isAfter(now) -> ScheduledAtError.PAST
            else -> null
        }
        val isStrengthTraining = type == TypeActivity.MUSCILATION
        return SessionFormValidation(
            isTitleTooShort = title.isNotEmpty() && title.length < MIN_TITLE_LENGTH,
            isPlaceMissing = isPlaceTouched && place.isBlank(),
            scheduledAtError = scheduledAtError,
            // Le bouton reste désactivé tant qu'une règle n'est pas respectée (lieu obligatoire inclus)
            isValid = title.length >= MIN_TITLE_LENGTH &&
                place.isNotBlank() &&
                (!isStrengthTraining || areExercisesValid) &&
                scheduledAtError == null
        )
    }

    companion object {
        /** Nombre minimal de caractères du titre d'une séance. */
        const val MIN_TITLE_LENGTH = 3
    }
}

/** Erreur possible du champ « Date et heure prévues ». */
enum class ScheduledAtError {
    /** Le rappel est actif, mais aucune date n'est choisie. */
    REQUIRED,

    /** La date choisie n'est pas dans le futur. */
    PAST
}

/**
 * Résultat de la validation du formulaire de séance.
 *
 * @property isTitleTooShort Vrai si le titre est commencé mais trop court.
 * @property isPlaceMissing Vrai si le lieu a été modifié puis laissé vide.
 * @property scheduledAtError Erreur de la date et heure prévues, ou null.
 * @property isValid Vrai si toutes les règles sont respectées (bouton « Sauvegarder » actif).
 */
data class SessionFormValidation(
    val isTitleTooShort: Boolean,
    val isPlaceMissing: Boolean,
    val scheduledAtError: ScheduledAtError?,
    val isValid: Boolean
)
