package cstjean.mobile2.mobile2_tp1.database

import androidx.room.TypeConverter
import cstjean.mobile2.mobile2_tp1.data.TypeActivity

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        return if (value.isNullOrBlank()) emptyList() else value.split(",")
    }

    @TypeConverter
    fun fromTypeActivity(type: TypeActivity?): String? {
        return type?.name
    }

    @TypeConverter
    fun toTypeActivity(value: String?): TypeActivity? {
        return value?.let { TypeActivity.valueOf(it) }
    }
}
