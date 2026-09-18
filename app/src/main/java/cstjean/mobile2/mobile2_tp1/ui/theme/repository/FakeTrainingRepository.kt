package cstjean.mobile2.mobile2_tp1.ui.theme.repository

import cstjean.mobile2.mobile2_tp1.data.Training
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class FakeTrainingRepository : ITrainingRepository {
    override suspend fun chargerTrainings() : List<Training> = withContext(Dispatchers.IO) {
        delay(3000.milliseconds)
        FakeTrainingData.fullList
    }

    override fun observerTrainings(): Flow<List<Training>> = flow<List<Training>> {
        emit(FakeTrainingData.fullList.take(3))
        delay(2000.milliseconds)
        emit(FakeTrainingData.fullList)
    }.flowOn(Dispatchers.IO)

    override suspend fun trouverTraining(id: Int): Training? =
        withContext(Dispatchers.IO) {

            delay(1000.milliseconds)

            FakeTrainingData.fullList
                .firstOrNull { it.id == id }
        }

    override suspend fun supprimerTraining(id: Int) {
        withContext(Dispatchers.IO) {
            val training = FakeTrainingData.fullList.firstOrNull { it.id == id }
            if (training != null) {
                FakeTrainingData.fullList.remove(training)
            } else {
                throw Exception("Training introuvable")
            }
        }
    }

    object FakeTrainingData {
        val fullList = mutableListOf(
            Training(1, "Training 1", TypeActivity.Course, "là bas là", true, 3, "4.5"),
            Training(2, "Training 2", TypeActivity.Course, "là bas là", true, 3, "4.5"),
            Training(3, "Training 3", TypeActivity.Course, "là bas là", true, 3, "4.5"),
            Training(4, "Training 4", TypeActivity.Course, "là bas là", true, 3, "4.5"),
            Training(5, "Training 5", TypeActivity.Course, "là bas là", true, 3, "4.5"),
            Training(6, "Training 6", TypeActivity.Course, "là bas là", true, 3, "4.5"),
            Training(7, "Training 7", TypeActivity.Course, "là bas là", true, 3, "4.5"),
        )
    }
}