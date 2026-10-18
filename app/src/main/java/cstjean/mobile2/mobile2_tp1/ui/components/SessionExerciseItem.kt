package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.viewmodel.ExerciseInput

/**
 * Carte d'un exercice ajouté à la séance, avec les champs propres à la
 * séance (séries, répétitions, charge) et un bouton pour le retirer.
 *
 * @param input Exercice et valeurs saisies.
 * @param onSetsChange Action à exécuter lorsque le nombre de séries change.
 * @param onRepsChange Action à exécuter lorsque le nombre de répétitions change.
 * @param onLoadChange Action à exécuter lorsque la charge change.
 * @param onRemoveClick Action à exécuter pour retirer l'exercice.
 * @param modifier Modificateur appliqué à la carte.
 */
@Composable
fun SessionExerciseItem(
    input: ExerciseInput,
    onSetsChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onLoadChange: (String) -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = input.exercise.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRemoveClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.txt_remove_exercise_content_description)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = input.sets,
                    onValueChange = onSetsChange,
                    label = { Text(stringResource(R.string.txt_sets)) },
                    isError = !input.isSetsValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = input.reps,
                    onValueChange = onRepsChange,
                    label = { Text(stringResource(R.string.txt_reps)) },
                    isError = !input.isRepsValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            // La charge est sur sa propre ligne pour que les libellés ne soient pas coupés
            OutlinedTextField(
                value = input.load,
                onValueChange = onLoadChange,
                label = { Text(stringResource(R.string.txt_load)) },
                isError = !input.isLoadValid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun SessionExerciseItemPreview() {
    Mobile2TP1Theme {
        SessionExerciseItem(
            input = ExerciseInput(
                exercise = Exercise(title = "Squat à la barre", type = TypeActivity.MUSCILATION, moveBaseId = "0043"),
                sets = "4",
                reps = "10",
                load = "60"
            ),
            onSetsChange = {},
            onRepsChange = {},
            onLoadChange = {},
            onRemoveClick = {}
        )
    }
}
