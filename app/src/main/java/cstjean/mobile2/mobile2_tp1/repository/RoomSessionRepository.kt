package cstjean.mobile2.mobile2_tp1.repository

import android.content.Context
import androidx.room.withTransaction
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.database.AppDatabase
import cstjean.mobile2.mobile2_tp1.database.toEntity
import cstjean.mobile2.mobile2_tp1.database.toModel
import cstjean.mobile2.mobile2_tp1.network.MoveBaseApiService
import cstjean.mobile2.mobile2_tp1.network.RetrofitInstance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalDateTime

/**
 * Implémente l'accès aux séances avec Room et la recherche d'exercices via MoveBase.
 *
 * Les opérations qui modifient une séance et ses exercices sont exécutées dans
 * une transaction afin de conserver leur cohérence.
 *
 * @property database Base de données Room de l'application.
 * @property apiService Service réseau MoveBase.
 * @property context Contexte utilisé pour obtenir les messages d'erreur traduits.
 */
class RoomSessionRepository(
    private val database: AppDatabase,
    private val apiService: MoveBaseApiService = RetrofitInstance.api,
    private val context: Context
) : ISessionRepository {
    private val sessionDao = database.sessionDao()
    private val exerciseDao = database.exerciseDao()

    override fun observeSessions(): Flow<List<Session>> =
        sessionDao.observeSessionsWithExercises().map { sessions -> sessions.map { it.toModel() } }

    override fun observeSession(id: Int): Flow<Session?> =
        sessionDao.observeSessionWithExercises(id).map { it?.toModel() }

    override suspend fun findSession(id: Int): Session? =
        sessionDao.getSessionWithExercises(id)?.toModel()

    override suspend fun deleteSession(id: Int) = sessionDao.deleteSessionById(id)

    override suspend fun toggleFavorite(id: Int) = sessionDao.toggleFavorite(id)

    override suspend fun updateCompletion(id: Int, completed: Boolean) {
        database.withTransaction {
            sessionDao.updateCompletion(id, completed)
            exerciseDao.updateCompletionForSession(id, completed)
        }
    }

    override suspend fun addSession(session: Session) {
        database.withTransaction {
            val sessionId = sessionDao.insertSession(session.copy(id = 0).toEntity()).toInt()
            session.exercises.forEach {
                exerciseDao.insertExercise(
                    it.copy(id = 0).toEntity(sessionId)
                )
            }
        }
    }

    override suspend fun updateSession(session: Session) {
        database.withTransaction {
            sessionDao.updateSession(session.toEntity())
            exerciseDao.deleteExercisesForSession(session.id)
            session.exercises.forEach {
                exerciseDao.insertExercise(
                    it.copy(id = 0).toEntity(session.id)
                )
            }
        }
    }

    override suspend fun updateExerciseCompletion(
        sessionId: Int,
        exerciseId: Int,
        completed: Boolean
    ) {
        database.withTransaction {
            exerciseDao.updateCompletion(exerciseId, completed)
            val exercises = sessionDao.getSessionWithExercises(sessionId)?.exercises.orEmpty()
            sessionDao.updateCompletion(sessionId, exercises.all { it.completed })
        }
    }

    override suspend fun loadSessionsToRemind(from: LocalDateTime, to: LocalDateTime): List<Session> =
        sessionDao.getSessionsWithPendingReminder()
            .map { it.toModel() }
            .filter { session ->
                val scheduledAt = session.scheduledAt
                scheduledAt != null && scheduledAt.isAfter(from) && !scheduledAt.isAfter(to)
            }

    override suspend fun markReminderSent(id: Int) = sessionDao.markReminderSent(id)

    override suspend fun searchExercises(keyword: String, apiKey: String, lang: String): Result<List<Exercise>> {
        if (keyword.isBlank()) {
            val msg = context.getString(R.string.error_keyword_blank)
            return Result.failure(IllegalArgumentException(msg))
        }
        if (apiKey.isBlank()) {
            val msg = context.getString(R.string.error_api_key_missing)
            return Result.failure(IllegalStateException(msg))
        }
        return try {
            val response = apiService.searchExercises(keyword.trim(), apiKey.trim(), lang = lang)
            Result.success(response.data.map { it.toModel() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            val msg = context.getString(R.string.error_no_internet)
            Result.failure(IOException(msg, e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTrackingResult(id: Int, distanceMeters: Double, durationSeconds: Long) {
        sessionDao.updateTrackingResult(id, distanceMeters, durationSeconds)
    }
}
