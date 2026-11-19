package cstjean.mobile2.mobile2_tp1.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.mobile2_tp1.repository.ISessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran de détails d'une séance. Charge la séance à partir de
 * son identifiant et permet de la supprimer ou de modifier son statut de
 * complétion.
 *
 * @property repository Source de données utilisée pour charger et modifier la séance.
 * @property idSession Identifiant de la séance à afficher.
 */
class SessionDetailsViewModel(
    private val repository: ISessionRepository,
    private val idSession: Int
) : ViewModel() {
    private val _permissionAccordee = MutableStateFlow(false)

    fun setPermissionAccordee(accordee: Boolean) {
        _permissionAccordee.value = accordee
    }

    private val _erreur = MutableStateFlow<String?>(null)

    private val positions: Flow<Location?> = _permissionAccordee
        .flatMapLatest { accordee ->
            if (accordee) {
                locationRepository.positions()
                    .map<Location, Location?> { it }
                    .onStart { emit(null) }
                    .catch { e ->
                        _erreur.value = "Position indisponible"
                        emit(null)
                    }
            } else {
                flowOf(null)
            }
        }

    val uiState: StateFlow<SessionDetailsUiState> = repository.observeSession(idSession)
        .map { session -> SessionDetailsUiState(session = session, isLoading = false) }
        .catch { e ->
            emit(SessionDetailsUiState(error = e.message, isLoading = false))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SessionDetailsUiState(isLoading = true)
        )

    /** Supprime la séance affichée. */
    fun deleteSession() {
        viewModelScope.launch {
            repository.deleteSession(idSession)
        }
    }

    /**
     * Met à jour le statut de complétion de la séance affichée.
     *
     * @param completed Nouveau statut de complétion.
     */
    fun updateCompletion(completed: Boolean) {
        viewModelScope.launch {
            repository.updateCompletion(idSession, completed)
        }
    }

}

private fun distanceKm(
    position: Location,
    cinema: cstjean.mobile2.demofilms.data.cinema.Cinema
): Double {
    val resultat = FloatArray(1)
    Location.distanceBetween(
        position.latitude, position.longitude,
        cinema.latitude, cinema.longitude,
        resultat
    )
    return resultat[0] / 1000.0
}
