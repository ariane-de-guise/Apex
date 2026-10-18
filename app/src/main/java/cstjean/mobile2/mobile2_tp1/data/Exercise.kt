package cstjean.mobile2.mobile2_tp1.data

/**
 * Représente un exercice d'une séance.
 *
 * Les informations MoveBase sont présentes seulement si l'exercice provient
 * du catalogue; les séries, répétitions et charge sont propres à la séance
 * (exclusivement locales, elles ne proviennent pas de MoveBase).
 *
 * @property id Identifiant unique de l'exercice (0 s'il n'est pas encore enregistré).
 * @property title Titre de l'exercice.
 * @property type Type d'activité de l'exercice.
 * @property place Lieu où se déroule l'exercice.
 * @property isOutside Indique si l'exercice se déroule à l'extérieur.
 * @property intensity Niveau d'intensité de l'exercice (ex. : 1 à 10).
 * @property note Notes ou consignes supplémentaires pour l'exercice.
 * @property moveBaseId Identifiant MoveBase de l'exercice (ex. : "0001"), ou `null`.
 * @property category Partie du corps / catégorie MoveBase (ex. : "chest").
 * @property equipment Équipement requis.
 * @property target Muscle principal ciblé.
 * @property muscleGroup Groupe musculaire.
 * @property secondaryMuscles Muscles secondaires sollicités.
 * @property instructionSteps Étapes d'exécution, dans la langue demandée.
 * @property imageUrl URL de l'image de l'exercice.
 * @property gifUrl URL de l'animation de l'exercice.
 * @property sets Nombre de séries.
 * @property reps Nombre de répétitions.
 * @property load Charge utilisée (en kg).
 * @property completed Indique si l'exercice a été fait pendant la séance.
 */
data class Exercise(
    val id: Int = 0,
    val title: String,
    val type: TypeActivity,
    val place: String = "",
    val isOutside: Boolean = false,
    val intensity: Int = 0,
    val note: String = "",
    val moveBaseId: String? = null,
    val category: String? = null,
    val equipment: String? = null,
    val target: String? = null,
    val muscleGroup: String? = null,
    val secondaryMuscles: List<String> = emptyList(),
    val instructionSteps: List<String> = emptyList(),
    val imageUrl: String? = null,
    val gifUrl: String? = null,
    val sets: Int? = null,
    val reps: Int? = null,
    val load: Double? = null,
    val completed: Boolean = false,
)
