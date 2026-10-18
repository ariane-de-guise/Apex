package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Exercise

/**
 * État de la recherche d'exercices dans le catalogue MoveBase.
 *
 * @property query Mot-clé saisi par l'utilisateur.
 * @property results Exercices trouvés lors de la dernière recherche.
 * @property isSearching Indique si une requête est en cours.
 * @property error Message d'erreur à afficher, le cas échéant.
 */
data class ExerciseSearchUiState(
    val query: String = "",
    val results: List<Exercise> = emptyList(),
    val isSearching: Boolean = false,
    val error: String? = null
)
