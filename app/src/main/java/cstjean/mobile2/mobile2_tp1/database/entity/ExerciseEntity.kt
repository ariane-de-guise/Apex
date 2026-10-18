package cstjean.mobile2.mobile2_tp1.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import cstjean.mobile2.mobile2_tp1.data.TypeActivity

/**
 * Table des exercices. Chaque exercice appartient à une séance et conserve
 * les informations propres à cette association (séries, répétitions, charge).
 * Les informations MoveBase y sont copiées pour rester consultables hors ligne.
 */
@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            // La suppression d'une séance supprime ses exercices
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionId"])]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val sessionId: Int,
    val title: String,
    val type: TypeActivity,
    val place: String,
    val isOutside: Boolean,
    val intensity: Int,
    val note: String,
    // Informations MoveBase (null si l'exercice ne provient pas du catalogue)
    val moveBaseId: String?,
    val category: String?,
    val equipment: String?,
    val target: String?,
    val muscleGroup: String?,
    // Listes converties en texte par Converters
    val secondaryMuscles: List<String>,
    val instructionSteps: List<String>,
    val imageUrl: String?,
    val gifUrl: String?,
    // Informations propres à la séance
    val sets: Int?,
    val reps: Int?,
    val load: Double?,
    // Nouvelle colonne (version 2)
    @ColumnInfo(defaultValue = "0")
    val completed: Boolean = false
)
