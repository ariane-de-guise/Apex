package cstjean.mobile2.mobile2_tp1.viewmodel

import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity

/**
 * État de l'interface de l'écran de liste et de recherche des séances.
 *
 * @property sessions Liste complète des séances chargées.
 * @property searchQuery Texte de recherche saisi par l'utilisateur.
 * @property favoritesOnly Indique si le filtre "Favoris" est activé.
 * @property selectedType Type d'activité sélectionné pour filtrer, ou `null` pour "Tous".
 * @property isLoading Indique si les séances sont en cours de chargement.
 * @property error Message d'erreur à afficher, le cas échéant.
 */
data class SessionListUiState(
    val sessions: List<Session> = emptyList(),
    val searchQuery: String = "",
    val favoritesOnly: Boolean = false,
    val selectedType: TypeActivity? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    /**
     * Séances résultant du cumul des filtres de recherche textuelle, de
     * favoris et de type d'activité.
     */
    val filteredSessions: List<Session>
        get() = sessions.filter { session ->
            session.exercises.any { it.title.contains(searchQuery, ignoreCase = true) } &&
                (!favoritesOnly || session.isFavorite) &&
                (selectedType == null || session.exercises.any { it.type == selectedType })
        }
}
