package cstjean.mobile2.mobile2_tp1.repository

import cstjean.mobile2.mobile2_tp1.data.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class FakeSessionRepository : ISessionRepository {
    override suspend fun loadSessions(): List<Session> = withContext(Dispatchers.IO) {
        delay(3000.milliseconds)
        cstjean.mobile2.mobile2_tp1.repository.FakeSessionData.fullList
    }

    override fun observeSessions(): Flow<List<Session>> = flow<List<Session>> {
        emit(cstjean.mobile2.mobile2_tp1.repository.FakeSessionData.fullList.take(3))
        delay(2000.milliseconds)
        emit(cstjean.mobile2.mobile2_tp1.repository.FakeSessionData.fullList)
    }.flowOn(Dispatchers.IO)
}

object FakeSessionData {
    val fullList = listOf(
        Session(, false),
        Session(, true),
        Session(, false),
        Session(, false),
        Session(, true),
        Session(, true),
        Session(, false),
        Session(, true),
    )
}