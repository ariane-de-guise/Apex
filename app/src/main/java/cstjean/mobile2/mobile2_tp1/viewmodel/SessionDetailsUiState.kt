package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Session

/**
 * État de l'interface de l'écran de détails d'une séance.
 *
 * @property session Séance affichée, ou `null` tant qu'elle n'est pas chargée.
 * @property isLoading Indique si la séance est en cours de chargement.
 * @property error Message d'erreur à afficher, le cas échéant.
 */
data class SessionDetailsUiState(
    val session: Session? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)
