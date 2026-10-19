package cstjean.mobile2.mobile2_tp1.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cstjean.mobile2.mobile2_tp1.database.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises WHERE sessionId = :sessionId")
    fun observeExercisesForSession(sessionId: Int): Flow<List<ExerciseEntity>>

    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity)

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Delete
    suspend fun deleteExercise(exercise: ExerciseEntity)

    @Query("UPDATE exercises SET completed = :completed WHERE id = :id")
    suspend fun updateCompletion(id: Int, completed: Boolean)

    @Query("UPDATE exercises SET completed = :completed WHERE sessionId = :sessionId")
    suspend fun updateCompletionForSession(sessionId: Int, completed: Boolean)

    @Query("DELETE FROM exercises WHERE sessionId = :sessionId")
    suspend fun deleteExercisesForSession(sessionId: Int)
}
