package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.viewmodel.WorkoutViewModel

/**
 * Écran d'une séance de musculation : on coche les exercices au fur et à
 * mesure qu'on les fait.
 *
 * @param viewModel ViewModel fournissant la séance.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(viewModel: WorkoutViewModel) {
    val session by viewModel.session.collectAsStateWithLifecycle()

    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(session?.firstExercise?.title.orEmpty()) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            // Le 1er exercice contient les champs du formulaire : on affiche les exercices MoveBase
            val exercises = session?.exercises.orEmpty().drop(1)
            if (session != null && exercises.isEmpty()) {
                Text(
                    stringResource(R.string.txt_no_exercise),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(innerPadding)
                        .padding(16.dp)
                )
            } else {
                WorkoutContent(
                    exercises = exercises,
                    onExerciseClick = viewModel::toggleExercise,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

/**
 * Liste des exercices de la séance avec une case à cocher chacun.
 *
 * @param exercises Exercices à afficher.
 * @param onExerciseClick Action à exécuter pour cocher ou décocher un exercice.
 * @param modifier Modificateur appliqué à la liste.
 */
@Composable
private fun WorkoutContent(
    exercises: List<Exercise>,
    onExerciseClick: (Exercise) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxSize().padding(16.dp)) {
        items(exercises, key = { it.id }) { exercise ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExerciseClick(exercise) }
                    .padding(vertical = 8.dp)
            ) {
                Checkbox(
                    checked = exercise.completed,
                    onCheckedChange = { onExerciseClick(exercise) }
                )
                Column {
                    Text(exercise.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(
                            R.string.txt_sets_reps_load,
                            exercise.sets ?: 0,
                            exercise.reps ?: 0,
                            exercise.load?.toString() ?: "-"
                        )
                    )
                }
            }
        }
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun WorkoutContentPreview() {
    Mobile2TP1Theme {
        Surface {
            WorkoutContent(
                exercises = listOf(
                    Exercise(1, "barbell bench squat", TypeActivity.MUSCILATION, sets = 4, reps = 10, load = 62.5, completed = true),
                    Exercise(2, "barbell full squat", TypeActivity.MUSCILATION, sets = 2, reps = 20, load = 35.0),
                ),
                onExerciseClick = {}
            )
        }
    }
}
