package cstjean.mobile2.mobile2_tp1.database

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

/**
 * Convertisseurs permettant à Room de stocker des types qu'il ne gère pas
 * nativement. Les listes de texte de MoveBase (muscles secondaires, étapes)
 * sont enregistrées sous forme de tableau JSON dans une colonne TEXT.
 */
class Converters {
    @TypeConverter
    fun fromStringList(values: List<String>): String = Json.encodeToString(values)

    @TypeConverter
    fun toStringList(value: String): List<String> = Json.decodeFromString(value)
}
