package cstjean.mobile2.mobile2_tp1.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import cstjean.mobile2.mobile2_tp1.data.TypeActivity

/**
 * Table des séances d'entraînement. Les exercices MoveBase de la séance sont
 * dans la table `exercises` (relation 1 à N).
 */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val type: TypeActivity,
    val place: String,
    val isOutside: Boolean,
    val intensity: Int,
    val note: String,
    val completed: Boolean = false,
    val isFavorite: Boolean = false
)
