package cstjean.mobile2.mobile2_tp1.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import cstjean.mobile2.mobile2_tp1.database.entity.ExerciseEntity

/** Requêtes Room permettant de lire et modifier les exercices enregistrés. */
@Dao
interface ExerciseDao {
    /** Insère un exercice dans la base de données. */
    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity)

    /** Modifie le statut de complétion d'un exercice identifié par son identifiant. */
    @Query("UPDATE exercises SET completed = :completed WHERE id = :id")
    suspend fun updateCompletion(id: Int, completed: Boolean)

    /** Applique un statut de complétion à tous les exercices d'une séance. */
    @Query("UPDATE exercises SET completed = :completed WHERE sessionId = :sessionId")
    suspend fun updateCompletionForSession(sessionId: Int, completed: Boolean)

    /** Supprime tous les exercices associés à une séance. */
    @Query("DELETE FROM exercises WHERE sessionId = :sessionId")
    suspend fun deleteExercisesForSession(sessionId: Int)
}
