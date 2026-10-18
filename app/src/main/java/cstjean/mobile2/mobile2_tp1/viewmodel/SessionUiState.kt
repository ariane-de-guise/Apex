package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Session

/**
 * État de l'interface de l'écran du tableau de bord.
 *
 * @property sessions Liste complète des séances.
 * @property isLoading Indique si les séances sont en cours de chargement.
 * @property error Message d'erreur à afficher, le cas échéant.
 */
data class SessionUiState(
    val sessions: List<Session> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
