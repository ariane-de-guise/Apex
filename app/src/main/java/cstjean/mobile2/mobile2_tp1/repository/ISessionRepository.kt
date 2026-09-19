package cstjean.mobile2.mobile2_tp1.repository

import cstjean.mobile2.mobile2_tp1.data.Session
import kotlinx.coroutines.flow.Flow

interface ISessionRepository {
    suspend fun loadSessions(): List<Session>
    fun observeSessions(): Flow<List<Session>>

}