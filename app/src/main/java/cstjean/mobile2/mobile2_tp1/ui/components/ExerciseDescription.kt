package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Courte description d'un exercice : sa première consigne d'exécution, fournie
 * par MoveBase dans la langue de l'application. N'affiche rien si l'exercice
 * n'a pas de consigne.
 *
 * @param exercise Exercice à décrire.
 * @param modifier Modificateur appliqué au texte.
 */
@Composable
fun ExerciseDescription(exercise: Exercise, modifier: Modifier = Modifier) {
    val description = exercise.instructionSteps.firstOrNull()?.trim()
    if (!description.isNullOrEmpty()) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(top = 4.dp)
        )
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun ExerciseDescriptionPreview() {
    Mobile2TP1Theme {
        Surface {
            ExerciseDescription(
                Exercise(
                    title = "barbell full squat",
                    instructionSteps = listOf("Commence debout, les pieds écartés à la largeur des épaules.")
                )
            )
        }
    }
}
