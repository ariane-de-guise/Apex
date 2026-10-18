package cstjean.mobile2.mobile2_tp1.database.relation

import androidx.room.Embedded
import androidx.room.Relation
import cstjean.mobile2.mobile2_tp1.database.entity.ExerciseEntity
import cstjean.mobile2.mobile2_tp1.database.entity.SessionEntity

/**
 * Séance accompagnée de ses exercices (relation 1 à N).
 */
data class SessionWithExercises(
    @Embedded val session: SessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val exercises: List<ExerciseEntity>
)
