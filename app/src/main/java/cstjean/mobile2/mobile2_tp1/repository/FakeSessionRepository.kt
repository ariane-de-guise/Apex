package cstjean.mobile2.mobile2_tp1.repository

import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.Training
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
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
        Session(Training(1, "course à pied", TypeActivity.Course, "dehors", true, 5, "2.0"), false),
        Session(
            Training(2, "Altérophilie", TypeActivity.Musculation, "gym", false, 8, "8.0"),
            true
        ),
        Session(
            Training(3, "Nage synchro", TypeActivity.Natation, "piscine", false, 3, "9.0"),
            false
        ),
        Session(
            Training(
                4,
                "Redressements assis",
                TypeActivity.Musculation,
                "partout",
                true,
                4,
                "2.5"
            ), false
        ),
        Session(Training(5, "marche", TypeActivity.Musculation, "dehors", true, 1, "1.0"), true),
        Session(
            Training(6, "velo de montagne", TypeActivity.Velo, "montagnes", true, 9, "8.0"),
            true
        ),
        Session(
            Training(
                7,
                "velo de course",
                TypeActivity.Velo,
                "piste cyclables",
                true,
                10,
                "10.0"
            ), false
        ),
        Session(
            Training(8, "velo de promenade", TypeActivity.Velo, "partout", true, 6, "7.0"),
            true
        ),
    )
}