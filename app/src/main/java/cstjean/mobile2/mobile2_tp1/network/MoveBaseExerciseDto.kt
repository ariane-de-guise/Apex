package cstjean.mobile2.mobile2_tp1.network

import kotlinx.serialization.Serializable

@Serializable
data class MoveBaseExerciseDto(
    val id: String,
    val name: String,
    val category: String? = null,
    val equipment: String? = null,
    val target: String? = null,
    val muscleGroup: String? = null,
    val secondaryMuscles: List<String> = emptyList(),
    val instructionSteps: List<String> = emptyList(),
    val imageUrl: String? = null,
    val gifUrl: String? = null
)

// MoveBase retourne la liste des exercices dans un champ "data"
@Serializable
data class MoveBaseResponseDto(
    val data: List<MoveBaseExerciseDto> = emptyList()
)
