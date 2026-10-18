package cstjean.mobile2.mobile2_tp1.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import cstjean.mobile2.mobile2_tp1.database.entity.SessionEntity
import cstjean.mobile2.mobile2_tp1.database.relation.SessionWithExercises
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Transaction
    @Query("SELECT * FROM sessions")
    fun observeSessionsWithExercises(): Flow<List<SessionWithExercises>>

    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :id")
    fun observeSessionWithExercises(id: Int): Flow<SessionWithExercises?>

    @Transaction
    @Query("SELECT * FROM sessions")
    suspend fun getSessionsWithExercises(): List<SessionWithExercises>

    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getSessionWithExercises(id: Int): SessionWithExercises?

    @Insert
    suspend fun insertSession(session: SessionEntity): Long

    @Update
    suspend fun updateSession(session: SessionEntity)

    @Delete
    suspend fun deleteSession(session: SessionEntity)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Int)

    @Query("UPDATE sessions SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Int)

    @Query("UPDATE sessions SET completed = :completed WHERE id = :id")
    suspend fun updateCompletion(id: Int, completed: Boolean)
}
