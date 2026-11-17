package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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
    private val repository: ISessionRepository
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    private val _favoritesOnly = MutableStateFlow(false)
    private val _selectedType = MutableStateFlow<TypeActivity?>(null)
    val uiState: StateFlow<SessionListUiState> = combine(
        repository.observeSessions(),
        _searchQuery,
        _favoritesOnly,
        _selectedType
    ) { sessions, query, favoritesOnly, selectedType ->
        SessionListUiState(
            sessions = sessions,
            searchQuery = query,
            favoritesOnly = favoritesOnly,
            selectedType = selectedType,
            isLoading = false
        )
    }.catch { e ->
        emit(SessionListUiState(error = e.message, isLoading = false))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SessionListUiState(isLoading = true)
    )
    /**
     * Met à jour le texte de recherche.
     *
     * @param query Nouveau texte de recherche.
     */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    /**
     * Active ou désactive le filtre "Favoris".
     *
     * @param favoritesOnly Nouvel état du filtre.
     */
    fun onFavoritesOnlyChange(favoritesOnly: Boolean) {
        _favoritesOnly.value = favoritesOnly
    }

    /**
     * Change le type d'activité sélectionné pour le filtre.
     *
     * @param type Type d'activité à filtrer, ou `null` pour "Tous".
     */
    fun onTypeSelected(type: TypeActivity?) {
        _selectedType.value = type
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
        }
    }
}
