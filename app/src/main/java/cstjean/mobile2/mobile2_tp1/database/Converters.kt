package cstjean.mobile2.mobile2_tp1.database

import androidx.room.TypeConverter
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import java.time.LocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Convertisseurs entre les types Kotlin utilisés par l'application et les types
 * stockables dans SQLite.
 */
class Converters {
    /**
     * Convertit une liste de chaînes en une valeur séparée par des virgules.
     *
     * @param value Liste à convertir, ou null.
     * @return Chaîne représentant la liste, ou null.
     */
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(",")
    }

    /**
     * Reconstitue une liste à partir de sa représentation séparée par des virgules.
     *
     * @param value Chaîne enregistrée, ou null.
     * @return Liste découpée, ou liste vide si la valeur est nulle ou vide.
     */
    @TypeConverter
    fun toStringList(value: String?): List<String> {
        return if (value.isNullOrBlank()) emptyList() else value.split(",")
    }

    /**
     * Convertit un type d'activité en son nom d'énumération pour le stockage.
     *
     * @param type Type à convertir, ou null.
     * @return Nom de l'énumération, ou null.
     */
    @TypeConverter
    fun fromTypeActivity(type: TypeActivity?): String? {
        return type?.name
    }

    /**
     * Reconstitue un type d'activité à partir de son nom enregistré.
     *
     * @param value Nom d'un élément de [TypeActivity], ou null.
     * @return Type correspondant, ou `null` si la valeur est nulle.
     */
    @TypeConverter
    fun toTypeActivity(value: String?): TypeActivity? {
        return value?.let { TypeActivity.valueOf(it) }
    }
    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it) }
    }


    // 2. Duration <-> Long (stored as seconds)
    @TypeConverter
    fun fromDuration(duration: Duration?): Long? {
        return duration?.inWholeSeconds
    }

    @TypeConverter
    fun toDuration(seconds: Long?): Duration? {
        return seconds?.seconds
    }
}
