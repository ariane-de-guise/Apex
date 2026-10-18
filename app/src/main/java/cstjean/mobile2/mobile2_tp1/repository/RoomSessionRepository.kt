package cstjean.mobile2.mobile2_tp1.repository

import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.Training
import cstjean.mobile2.mobile2_tp1.database.dao.SessionDao
import cstjean.mobile2.mobile2_tp1.database.toEntity
import cstjean.mobile2.mobile2_tp1.database.toModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomSessionRepository(
    private val sessionDao: SessionDao,
) : ISessionRepository {
    override suspend fun loadSessions(): List<Session> {
        return sessionDao.loadAllSessions().map { entity ->
            entity.toModel()
        }
    }

    override fun observeSessions(): Flow<List<Session>> {
        return sessionDao.getAllSessions().map { listeEntities ->
            listeEntities.map { entity -> entity.toModel() }
        }
    }

    override suspend fun findSession(id: Int): Session? {
        return sessionDao.findById(id)?.toModel()
    }

    override suspend fun deleteSession(id: Int) {
        sessionDao.deleteById(id)
    }

    override suspend fun updateCompletion(id: Int, completed: Boolean) {
        val session = sessionDao.findById(id)
        if (session != null) {
            session.completed = completed
            sessionDao.updateSession(session)
        }
    }

    override suspend fun toggleFavorite(id: Int) {
        val session = sessionDao.findById(id)
        if (session != null) {
            session.isFavorite = !session.isFavorite
            sessionDao.updateSession(session)
        }
    }

    override suspend fun addTraining(training: Training) {
        val session = Session(completed = false, isFavorite = false, training = training, id = 0)
        sessionDao.addSession(session.toEntity())
    }
}