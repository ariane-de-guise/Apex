package cstjean.mobile2.mobile2_tp1.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import cstjean.mobile2.mobile2_tp1.database.entity.SessionEntity
import cstjean.mobile2.mobile2_tp1.database.relation.SessionWithExercises
import kotlinx.coroutines.flow.Flow

/** Requêtes Room permettant de lire et modifier les séances et leurs exercices. */
@Dao
interface SessionDao {
    /** Observe toutes les séances avec leurs exercices associés. */
    @Transaction
    @Query("SELECT * FROM sessions")
    fun observeSessionsWithExercises(): Flow<List<SessionWithExercises>>

    /** Observe une séance et ses exercices à partir de son identifiant. */
    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :id")
    fun observeSessionWithExercises(id: Int): Flow<SessionWithExercises?>

    /** Charge toutes les séances avec leurs exercices associés. */
    @Transaction
    @Query("SELECT * FROM sessions")
    suspend fun getSessionsWithExercises(): List<SessionWithExercises>

    /** Charge une séance et ses exercices à partir de son identifiant. */
    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getSessionWithExercises(id: Int): SessionWithExercises?

    /** Insère une séance et retourne l'identifiant généré. */
    @Insert
    suspend fun insertSession(session: SessionEntity): Long

    /** Met à jour les informations d'une séance existante. */
    @Update
    suspend fun updateSession(session: SessionEntity)

    /** Supprime la séance fournie. */
    @Delete
    suspend fun deleteSession(session: SessionEntity)

    /** Supprime une séance à partir de son identifiant. */
    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Int)

    /** Inverse le statut favori de la séance identifiée. */
    @Query("UPDATE sessions SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Int)

    /** Définit le statut de complétion de la séance identifiée. */
    @Query("UPDATE sessions SET completed = :completed WHERE id = :id")
    suspend fun updateCompletion(id: Int, completed: Boolean)

    /** Charge les séances avec rappel actif, non complétées et dont le rappel n'a pas été envoyé. */
    @Transaction
    @Query("SELECT * FROM sessions WHERE isReminderEnabled = 1 AND completed = 0 AND isReminderSent = 0")
    suspend fun getSessionsWithPendingReminder(): List<SessionWithExercises>

    /** Indique que le rappel de la séance identifiée a été envoyé. */
    @Query("UPDATE sessions SET isReminderSent = 1 WHERE id = :id")
    suspend fun markReminderSent(id: Int)
    /** Met à jour les résultats de suivi GPS de la séance identifiée. */
    @Query("UPDATE sessions SET distanceMeters = :distanceMeters, duration = :durationSeconds WHERE id = :id")
    suspend fun updateTrackingResult(id: Int, distanceMeters: Double, durationSeconds: Long)
}
