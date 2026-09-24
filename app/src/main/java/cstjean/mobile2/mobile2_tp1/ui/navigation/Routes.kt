package cstjean.mobile2.mobile2_tp1.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Route vers la fiche détaillée d'une séance.
 *
 * @property idSession Identifiant de la séance à afficher.
 */
@Serializable
data class NextSessionRoute(val idSession: Int)

/** Route vers l'écran du tableau de bord (écran de démarrage de l'application). */
@Serializable
object DashboardRoute

/** Route vers l'écran de liste et de recherche des séances. */
@Serializable
object SessionListRoute

/** Route vers l'écran de création d'un entrainement. */
@Serializable
object CreateTrainingRoute