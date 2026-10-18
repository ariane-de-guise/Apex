package cstjean.mobile2.mobile2_tp1.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cstjean.mobile2.mobile2_tp1.data.Training

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val training: Training,
    var completed: Boolean,
    var isFavorite: Boolean,
)