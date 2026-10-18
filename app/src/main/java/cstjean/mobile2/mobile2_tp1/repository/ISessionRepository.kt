package cstjean.mobile2.mobile2_tp1.repository

import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import kotlinx.coroutines.flow.Flow

/**
 * Définit les opérations disponibles pour obtenir et modifier les séances
 * d'entraînement, indépendamment de la source de données réelle (fausses
 * données, base de données, API, etc.).
 */
interface ISessionRepository {
    /**
     * Charge la liste complète des séances.
     *
     * @return La liste des séances.
     */
    suspend fun loadSessions(): List<Session>

    /**
     * Observe la liste des séances sous forme de flux continu.
     *
     * @return Un [Flow] émettant la liste des séances à chaque mise à jour.
     */
    fun observeSessions(): Flow<List<Session>>

    /**
     * Recherche une séance à partir de son identifiant.
     *
     * @param id Identifiant de la séance recherchée.
     * @return La séance correspondante, ou `null` si elle est introuvable.
     */
    suspend fun findSession(id: Int): Session?

    /**
     * Supprime une séance.
     *
     * @param id Identifiant de la séance à supprimer.
     */
    suspend fun deleteSession(id: Int)

    /**
     * Inverse le statut favori d'une séance.
     *
     * @param id Identifiant de la séance à modifier.
     */
    suspend fun toggleFavorite(id: Int)

    /**
     * Met à jour le statut de complétion d'une séance.
     *
     * @param id Identifiant de la séance à modifier.
     * @param completed Nouveau statut de complétion.
     */
    suspend fun updateCompletion(id: Int, completed: Boolean)

    /**
     * Crée une nouvelle séance contenant un premier exercice.
     *
     * @param exercise Exercice de la nouvelle séance.
     */
    suspend fun addSession(exercise: Exercise)

    /**
     * Recherche des exercices dans le catalogue MoveBase (résultats en français).
     *
     * @param keyword Mot-clé fourni par l'utilisateur.
     * @param apiKey Clé RapidAPI.
     * @return Les exercices trouvés, ou un échec (ex. : absence de connexion).
     */
    suspend fun searchExercises(keyword: String, apiKey: String): Result<List<Exercise>>
}
