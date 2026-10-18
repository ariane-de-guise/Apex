package cstjean.mobile2.mobile2_tp1.database

import androidx.room.TypeConverter
import cstjean.mobile2.mobile2_tp1.data.Training
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SessionTypeConverters {
    @TypeConverter
    fun fromTraining(training: Training): String {
        return Json.encodeToString(training)
    }

    @TypeConverter
    fun toTraining(value: String): Training {
        return Json.decodeFromString(value)
    }
}