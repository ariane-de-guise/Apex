package cstjean.mobile2.mobile2_tp1.ui.navigation

import kotlinx.serialization.Serializable

/** Début du lien profond menant à la fiche d'une séance (ex. : app://session/3). */
const val DEEP_LINK_SESSION = "app://session"

/**
 * Route vers la fiche détaillée d'une séance.
 *
 * @property idSession Identifiant de la séance à afficher.
 */
@Serializable
data class NextSessionRoute(val idSession: Int)

/**
 * Route vers l'écran où l'on coche les exercices d'une séance de musculation.
 *
 * @property idSession Identifiant de la séance.
 */
@Serializable
data class WorkoutRoute(val idSession: Int)

/**
 * Route vers la fiche détaillée d'un exercice d'une séance.
 *
 * @property idSession Identifiant de la séance qui contient l'exercice.
 * @property idExercise Identifiant de l'exercice à afficher.
 */
@Serializable
data class ExerciseDetailRoute(val idSession: Int, val idExercise: Int)

/** Route vers l'écran du tableau de bord (écran de démarrage de l'application). */
@Serializable
object DashboardRoute

/** Route vers l'écran de liste et de recherche des séances. */
@Serializable
object SessionListRoute

/**
 * Route vers l'écran de modification d'une séance.
 *
 * @property idSession Identifiant de la séance à modifier.
 */
@Serializable
data class EditSessionRoute(val idSession: Int)

/** Route vers l'écran de création d'une séance. */
@Serializable
object CreateExerciseRoute

/** Route vers l'écran des paramètres. */
@Serializable
object SettingsRoute
