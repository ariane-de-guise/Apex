package cstjean.mobile2.mobile2_tp1.repository

import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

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
     * Observe une séance (avec ses exercices) sous forme de flux continu.
     *
     * @param id Identifiant de la séance observée.
     * @return Un [Flow] émettant la séance à chaque mise à jour.
     */
    fun observeSession(id: Int): Flow<Session?>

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
     * Met à jour le statut de complétion d'une séance et de tous ses exercices.
     *
     * @param id Identifiant de la séance à modifier.
     * @param completed Nouveau statut de complétion.
     */
    suspend fun updateCompletion(id: Int, completed: Boolean)

    /**
     * Crée une nouvelle séance avec ses exercices.
     *
     * @param session Séance à créer, avec ses exercices MoveBase.
     */
    suspend fun addSession(session: Session)

    /**
     * Modifie une séance existante et remplace ses exercices.
     *
     * @param session Séance modifiée, avec ses nouveaux exercices MoveBase.
     */
    suspend fun updateSession(session: Session)

    /**
     * Coche ou décoche un exercice d'une séance. La séance est complétée
     * lorsque tous ses exercices sont cochés.
     *
     * @param sessionId Identifiant de la séance.
     * @param exerciseId Identifiant de l'exercice.
     * @param completed Nouveau statut de l'exercice.
     */
    suspend fun updateExerciseCompletion(sessionId: Int, exerciseId: Int, completed: Boolean)

    /**
     * Charge les séances à rappeler : rappel actif, non complétées, non notifiées
     * et qui débutent entre [from] (exclu) et [to] (inclus).
     *
     * @param from Début de la période, habituellement l'heure actuelle.
     * @param to Fin de la période.
     * @return Les séances à rappeler.
     */
    suspend fun loadSessionsToRemind(from: LocalDateTime, to: LocalDateTime): List<Session>

    /**
     * Indique que le rappel d'une séance a été envoyé.
     *
     * @param id Identifiant de la séance.
     */
    suspend fun markReminderSent(id: Int)

    /**
     * Recherche des exercices dans le catalogue MoveBase.
     *
     * @param keyword Mot-clé fourni par l'utilisateur.
     * @param apiKey Clé RapidAPI.
     * @param lang Langue des résultats (« fr » ou « en »).
     * @return Les exercices trouvés, ou un échec (ex. : absence de connexion).
     */
    suspend fun searchExercises(keyword: String, apiKey: String, lang: String): Result<List<Exercise>>

    /**
     * Enregistre la distance parcourue et la durée du suivi GPS d'une séance.
     *
     * @param id Identifiant de la séance.
     * @param distanceMeters Distance parcourue, en mètres.
     * @param durationSeconds Durée du suivi, en secondes.
     */
    suspend fun updateTrackingResult(id: Int, distanceMeters: Double, durationSeconds: Long)
}
