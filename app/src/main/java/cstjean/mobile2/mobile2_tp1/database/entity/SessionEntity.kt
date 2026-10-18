package cstjean.mobile2.mobile2_tp1.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Table des séances d'entraînement. Les exercices de la séance sont dans la
 * table `exercises` (relation 1 à N).
 */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val completed: Boolean = false,
    val isFavorite: Boolean = false
)
