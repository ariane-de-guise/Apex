package cstjean.mobile2.mobile2_tp1.ui.theme.repository

import cstjean.mobile2.mobile2_tp1.data.Training
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

interface ITrainingRepository {
    suspend fun chargerTrainings(): List<Training>
    fun observerTrainings(): Flow<List<Training>>
    suspend fun trouverTraining(id: Int): Training?
    suspend fun supprimerTraining(id: Int)
}