package cstjean.mobile2.mobile2_tp1.data

/**
 * Représente un exercice MoveBase ajouté à une séance de musculation.
 *
 * Le nom, l'identifiant et les caractéristiques proviennent de MoveBase;
 * les séries, répétitions, charge et l'état de complétion sont propres à la
 * séance (exclusivement locales, elles ne proviennent pas de MoveBase).
 *
 * @property id Identifiant local de l'exercice (0 s'il n'est pas encore enregistré).
 * @property title Nom de l'exercice, dans la langue demandée.
 * @property moveBaseId Identifiant MoveBase de l'exercice (ex. : "0001").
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
