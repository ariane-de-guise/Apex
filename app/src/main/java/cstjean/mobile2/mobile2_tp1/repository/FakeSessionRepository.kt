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

/**
 * Implémentation factice de [ISessionRepository], utilisée en attendant une
 * vraie source de données (base de données, API, etc.). Simule des délais
 * réseau et conserve les séances en mémoire via [FakeSessionData].
 */
class FakeSessionRepository : ISessionRepository {
    /**
     * Charge la liste complète des séances après un délai simulant un appel
     * réseau. Retourne une copie défensive : la liste interne de
     * [FakeSessionData] reste mutable (toggleFavorite/updateCompletion/
     * deleteSession la modifient en place), sa référence ne doit donc
     * jamais être exposée directement.
     */
    override suspend fun loadSessions(): List<Session> = withContext(Dispatchers.IO) {
        delay(3000.milliseconds)
        FakeSessionData.fullList.toList()
    }

    /**
     * Émet d'abord un sous-ensemble des séances, puis la liste complète
     * après un délai, afin de simuler un chargement progressif.
     */
    override fun observeSessions(): Flow<List<Session>> = flow {
        emit(FakeSessionData.fullList.take(3))
        delay(2000.milliseconds)
        emit(FakeSessionData.fullList.toList())
    }.flowOn(Dispatchers.IO)

    /**
     * Recherche une séance par identifiant après un court délai simulé.
     */
    override suspend fun findSession(id: Int): Session? =
        withContext(Dispatchers.IO) {

            delay(1000.milliseconds)

            FakeSessionData.fullList
                .firstOrNull { it.id == id }
        }

    /**
     * Supprime la séance correspondante de la liste interne.
     *
     * @throws Exception si aucune séance ne correspond à [id].
     */
    override suspend fun deleteSession(id: Int) {
        withContext(Dispatchers.IO) {
            val session = FakeSessionData.fullList.firstOrNull { it.id == id }
            if (session != null) {
                FakeSessionData.fullList.remove(session)
            } else {
                throw Exception("Session not found")
            }
        }
    }

    /**
     * Inverse le statut favori de la séance correspondante.
     *
     * @throws Exception si aucune séance ne correspond à [id].
     */
    override suspend fun toggleFavorite(id: Int) {
        withContext(Dispatchers.IO) {
            val index = FakeSessionData.fullList.indexOfFirst { it.id == id }
            if (index != -1) {
                val session = FakeSessionData.fullList[index]
                FakeSessionData.fullList[index] = session.copy(isFavorite = !session.isFavorite)
            } else {
                throw Exception("Session not found")
            }
        }
    }

    /**
     * Met à jour le statut de complétion de la séance correspondante.
     *
     * @throws Exception si aucune séance ne correspond à [id].
     */
    override suspend fun updateCompletion(id: Int, completed: Boolean) {
        withContext(Dispatchers.IO) {
            val index = FakeSessionData.fullList.indexOfFirst { it.id == id }
            if (index != -1) {
                val session = FakeSessionData.fullList[index]
                FakeSessionData.fullList[index] = session.copy(completed = completed)
            } else {
                throw Exception("Session not found")
            }
        }
    }

    /**
     * Création d'un nouvel entrainement. Puis l'ajoute à la FakeList.
     */
    override suspend fun addTraining(training: Training) {
        withContext(Dispatchers.IO) {
            synchronized(FakeSessionData.fullList) {
                val newId = FakeSessionData.fullList.maxOfOrNull { session ->
                    maxOf(session.id, session.training.id)
                }?.plus(1) ?: 1

                val newSession = Session(
                    id = newId,
                    training = training.copy(id = newId),
                    isFavorite = false,
                    completed = false
                )
                FakeSessionData.fullList.add(newSession)
            }
        }
    }

}

/**
 * Jeu de données factice utilisé par [FakeSessionRepository], partagé (objet
 * singleton) et mutable afin de simuler une vraie source de données.
 */
object FakeSessionData {
    /** Liste mutable des séances factices affichées dans l'application. */
    val fullList = mutableListOf(
        Session(1, Training(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0"), false),
        Session(
            2, Training(2, "Haltérophilie", TypeActivity.MUSCILATION, "Gym", false, 8, "8.0"),
            true
        ),
        Session(
            3, Training(3, "Nage synchronisée", TypeActivity.NATATION, "Piscine", false, 3, "9.0"),
            false
        ),
        Session(
            4, Training(
                4,
                "Redressements assis",
                TypeActivity.MUSCILATION,
                "Partout",
                true,
                4,
                "2.5"
            ), false
        ),
        Session(5, Training(5, "Marche", TypeActivity.COURSE, "À l'extérieur", true, 1, "1.0"), true),
        Session(
            6, Training(6, "Vélo de montagne", TypeActivity.VELO, "Montagnes", true, 9, "8.0"),
            true
        ),
        Session(
            7, Training(
                7,
                "Vélo de course",
                TypeActivity.VELO,
                "Piste cyclables",
                true,
                10,
                "10.0"
            ), false
        ),
        Session(
            8, Training(8, "Vélo de promenade", TypeActivity.VELO, "Partout", true, 6, "7.0"),
            true
        ),
    )
}