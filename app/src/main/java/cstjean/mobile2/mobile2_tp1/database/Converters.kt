package cstjean.mobile2.mobile2_tp1.database

import androidx.room.TypeConverter
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Convertisseurs entre les types Kotlin utilisés par l'application et les types
 * stockables dans SQLite.
 */
class Converters {
    /**
     * Convertit une liste de chaînes en JSON. Le JSON conserve les virgules
     * contenues dans les éléments (ex. : une consigne d'exercice).
     *
     * @param value Liste à convertir, ou null.
     * @return Chaîne JSON représentant la liste, ou null.
     */
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.let { Json.encodeToString(it) }
    }

    /**
     * Reconstitue une liste à partir de sa représentation JSON. Les valeurs
     * enregistrées avant ce format (séparées par des virgules) restent lisibles.
     *
     * @param value Chaîne enregistrée, ou null.
     * @return Liste reconstituée, ou liste vide si la valeur est nulle ou vide.
     */
    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        return try {
            Json.decodeFromString<List<String>>(value)
        } catch (e: SerializationException) {
            // Ancien format : éléments séparés par des virgules
            value.split(",")
        } catch (e: IllegalArgumentException) {
            value.split(",")
        }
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

    /**
     * Convertit une date et heure en chaîne ISO-8601 pour le stockage.
     *
     * @param value Date et heure à convertir, ou null.
     * @return Représentation sous forme de chaîne, ou null.
     */
    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? {
        return value?.toString()
    }

    /**
     * Reconstitue une date et heure à partir de sa chaîne enregistrée.
     *
     * @param value Chaîne ISO-8601 enregistrée, ou null.
     * @return Date et heure réhydratée, ou null.
     */
    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it) }
    }

    /**
     * Convertit une durée en nombre de secondes pour le stockage dans la base de données.
     *
     * @param duration Durée à convertir, ou null.
     * @return Durée en secondes, ou null.
     */
    @TypeConverter
    fun fromDuration(duration: Duration?): Long? {
        return duration?.inWholeSeconds
    }

    /**
     * Reconstitue une durée à partir d'un nombre de secondes enregistré.
     *
     * @param seconds Nombre de secondes enregistrées, ou null.
     * @return Instance de [Duration], ou null.
     */
    @TypeConverter
    fun toDuration(seconds: Long?): Duration? {
        return seconds?.seconds
    }
}
