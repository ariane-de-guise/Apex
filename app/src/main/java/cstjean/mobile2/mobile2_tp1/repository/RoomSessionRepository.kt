package cstjean.mobile2.mobile2_tp1.repository

import androidx.room.withTransaction
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.database.AppDatabase
import cstjean.mobile2.mobile2_tp1.database.entity.SessionEntity
import cstjean.mobile2.mobile2_tp1.database.toEntity
import cstjean.mobile2.mobile2_tp1.database.toModel
import cstjean.mobile2.mobile2_tp1.network.MoveBaseApiService
import cstjean.mobile2.mobile2_tp1.network.RetrofitInstance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

class RoomSessionRepository(
    private val database: AppDatabase,
    private val apiService: MoveBaseApiService = RetrofitInstance.api
) : ISessionRepository {
    private val sessionDao = database.sessionDao()
    private val exerciseDao = database.exerciseDao()

    override suspend fun loadSessions(): List<Session> =
        sessionDao.getSessionsWithExercises().map { it.toModel() }

    override fun observeSessions(): Flow<List<Session>> =
        sessionDao.observeSessionsWithExercises().map { sessions -> sessions.map { it.toModel() } }

    override fun observeSession(id: Int): Flow<Session?> =
        sessionDao.observeSessionWithExercises(id).map { it?.toModel() }

    override suspend fun findSession(id: Int): Session? =
        sessionDao.getSessionWithExercises(id)?.toModel()

    // Les exercices de la séance sont supprimés en cascade (clé étrangère)
    override suspend fun deleteSession(id: Int) = sessionDao.deleteSessionById(id)

    override suspend fun toggleFavorite(id: Int) = sessionDao.toggleFavorite(id)

    override suspend fun updateCompletion(id: Int, completed: Boolean) {
        // Cocher/décocher la séance coche/décoche aussi tous ses exercices
        database.withTransaction {
            sessionDao.updateCompletion(id, completed)
            exerciseDao.updateCompletionForSession(id, completed)
        }
    }

    override suspend fun addSession(exercises: List<Exercise>) {
        // La séance et ses exercices sont enregistrés dans une seule transaction.
        database.withTransaction {
            val sessionId = sessionDao.insertSession(SessionEntity()).toInt()
            exercises.forEach { exerciseDao.insertExercise(it.copy(id = 0).toEntity(sessionId)) }
        }
    }

    override suspend fun updateSession(id: Int, exercises: List<Exercise>) {
        // Les anciens exercices sont remplacés par les nouveaux dans une seule transaction.
        database.withTransaction {
            exerciseDao.deleteExercisesForSession(id)
            exercises.forEach { exerciseDao.insertExercise(it.copy(id = 0).toEntity(id)) }
        }
    }

    override suspend fun updateExerciseCompletion(sessionId: Int, exerciseId: Int, completed: Boolean) {
        database.withTransaction {
            exerciseDao.updateCompletion(exerciseId, completed)
            // Le 1er exercice contient les champs du formulaire : seuls les suivants se cochent
            val exercises = sessionDao.getSessionWithExercises(sessionId)?.toModel()?.exercises.orEmpty().drop(1)
            sessionDao.updateCompletion(sessionId, exercises.all { it.completed })
        }
    }

    override suspend fun searchExercises(keyword: String, apiKey: String): Result<List<Exercise>> {
        if (keyword.isBlank()) return Result.failure(IllegalArgumentException("Saisissez un mot-clé."))
        if (apiKey.isBlank()) return Result.failure(IllegalStateException(
            "Ajoutez votre clé RapidAPI dans local.properties (X-RapidAPI-Key), puis recompilez l'application."
        ))
        return try {
            val response = apiService.searchExercises(keyword.trim(), apiKey.trim())
            Result.success(response.data.map { it.toModel() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(IOException(
                "Aucune connexion Internet. Vos séances enregistrées restent accessibles.", e
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
