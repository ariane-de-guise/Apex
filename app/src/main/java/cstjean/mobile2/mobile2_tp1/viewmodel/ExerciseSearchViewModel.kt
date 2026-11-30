package cstjean.mobile2.mobile2_tp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.BuildConfig
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel de la recherche d'exercices MoveBase.
 *
 * @property repository Source de données utilisée pour interroger MoveBase.
 */
class ExerciseSearchViewModel(
    private val repository: ISessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseSearchUiState())
    val uiState: StateFlow<ExerciseSearchUiState> = _uiState.asStateFlow()

    /** Met à jour le mot-clé recherché et efface l'erreur précédente. */
    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query, error = null) }
    }

    /** Recherche les exercices correspondant au mot-clé courant et publie le résultat dans l'état. */
    fun searchExercises() {
        val query = _uiState.value.query.trim()
        if (query.isEmpty() || _uiState.value.isSearching) return
        _uiState.update { it.copy(isSearching = true, error = null) }
        viewModelScope.launch {
            try {
                // Récupération de la clé du fichier local.properties
                repository.searchExercises(query, BuildConfig.RAPIDAPI_KEY, apiLanguage())
                    .onSuccess { exercises -> _uiState.update { it.copy(results = exercises) } }
                    .onFailure { e -> _uiState.update { it.copy(error = e.message ?: e.localizedMessage) } }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: e.localizedMessage) }
            } finally {
                _uiState.update { it.copy(isSearching = false) }
            }
        }
    }

    /**
     * Langue demandée à l'API MoveBase : elle suit la langue de l'application
     * (anglais si l'appareil est en anglais, français sinon).
     *
     * @return Le code de langue « en » ou « fr ».
     */
    private fun apiLanguage(): String {
        val locale = java.util.Locale.getDefault()
        return if (locale.language == "en") "en" else "fr"
    }

    /** Efface l'erreur de recherche actuellement affichée. */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    /** Réinitialise la recherche (mot-clé, résultats et erreur). */
    fun reset() {
        _uiState.value = ExerciseSearchUiState()
    }
}
