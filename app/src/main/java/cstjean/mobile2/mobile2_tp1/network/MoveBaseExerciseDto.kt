package cstjean.mobile2.mobile2_tp1.network

import kotlinx.serialization.Serializable

/**
 * Représentation sérialisable d'un exercice fourni par l'API MoveBase.
 *
 * @property id Identifiant MoveBase de l'exercice.
 * @property name Nom de l'exercice.
 * @property category Catégorie de l'exercice, si fournie.
 * @property equipment Équipement requis, si indiqué.
 * @property target Muscle ciblé, si indiqué.
 * @property muscleGroup Groupe musculaire principal, si fourni.
 * @property secondaryMuscles Groupes musculaires secondaires.
 * @property instructionSteps Étapes d'exécution de l'exercice.
 * @property imageUrl Adresse de l'image de l'exercice, si disponible.
 * @property gifUrl Adresse de l'animation de l'exercice, si disponible.
 */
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

/**
 * Réponse de recherche MoveBase, dont le champ `data` contient les exercices.
 *
 * @property data Exercices retournés par l'API, vide par défaut.
 */
@Serializable
data class MoveBaseResponseDto(
    val data: List<MoveBaseExerciseDto> = emptyList()
)
