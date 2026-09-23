package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionRepository
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran de liste et de recherche des séances. Gère le
 * chargement des séances, les filtres (recherche, favoris, type d'activité)
 * ainsi que la mise à jour du statut favori.
 *
 * @property repository Source de données utilisée pour charger et modifier les séances.
 */
class SessionListViewModel(
    private val repository: ISessionRepository = FakeSessionRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionListUiState())
    val uiState: StateFlow<SessionListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    /**
     * Recharge la liste des séances depuis le repository. Appelé à l'entrée
     * sur l'écran (y compris lors d'un retour depuis la fiche détaillée) afin
     * de refléter les changements faits ailleurs (complétion, suppression,
     * favoris, ...).
     */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val sessions = repository.loadSessions()
                _uiState.update {
                    it.copy(
                        sessions = sessions,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }

    /**
     * Met à jour le texte de recherche.
     *
     * @param query Nouveau texte de recherche.
     */
    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    /**
     * Active ou désactive le filtre "Favoris".
     *
     * @param favoritesOnly Nouvel état du filtre.
     */
    fun onFavoritesOnlyChange(favoritesOnly: Boolean) {
        _uiState.update { it.copy(favoritesOnly = favoritesOnly) }
    }

    /**
     * Change le type d'activité sélectionné pour le filtre.
     *
     * @param type Type d'activité à filtrer, ou `null` pour "Tous".
     */
    fun onTypeSelected(type: TypeActivity?) {
        _uiState.update { it.copy(selectedType = type) }
    }

    /**
     * Inverse le statut favori d'une séance, à la fois dans le repository et
     * dans l'état affiché.
     *
     * @param session Séance dont le statut favori doit être inversé.
     */
    fun toggleFavorite(session: Session) {
        viewModelScope.launch {
            repository.toggleFavorite(session.id)
            _uiState.update { state ->
                state.copy(
                    sessions = state.sessions.map {
                        if (it.id == session.id) it.copy(isFavorite = !it.isFavorite) else it
                    }
                )
            }
        }
    }
}
