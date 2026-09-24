package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Training


/**
 * État de l'interface de l'écran de création d'un nouvel entrainement.
 *
 * @property training Nouvel entrainement qui est créer ou null s'il n'en a pas.
 * @property error Message d'erreur à afficher.
 */
data class SessionTrainingUiState (
    val training : Training? = null,
    val error: String? = null
)