package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.components.ExerciseDescription
import cstjean.mobile2.mobile2_tp1.ui.components.exerciseSummary
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.viewmodel.WorkoutViewModel

/**
 * Écran d'une séance de musculation : on coche les exercices au fur et à
 * mesure qu'on les fait.
 *
 * @param viewModel ViewModel fournissant la séance.
 * @param onBackClick Action à exécuter pour revenir à l'écran précédent.
 * @param onEditClick Action à exécuter pour modifier la séance et ses exercices.
 * @param onExerciseClick Action à exécuter pour ouvrir la fiche détaillée d'un exercice.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onExerciseClick: (Exercise) -> Unit = {}
) {
    val session by viewModel.session.collectAsStateWithLifecycle()

    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(session?.title.orEmpty()) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.txt_back_content_description)
                            )
                        }
                    },
                    actions = {
                        // Accès direct à la modification de la séance et de ses exercices
                        IconButton(onClick = onEditClick) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.txt_edit_content_description)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            // Le 1er exercice contient les champs du formulaire : on affiche les exercices MoveBase
            val exercises = session?.exercises.orEmpty()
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
                    onExerciseCheck = viewModel::toggleExercise,
                    onExerciseClick = onExerciseClick,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

/**
 * Liste des exercices de la séance. La case coche ou décoche l'exercice; le reste
 * de la ligne ouvre sa fiche détaillée avec toutes les consignes.
 *
 * @param exercises Exercices à afficher.
 * @param onExerciseCheck Action à exécuter pour cocher ou décocher un exercice.
 * @param onExerciseClick Action à exécuter pour ouvrir la fiche d'un exercice.
 * @param modifier Modificateur appliqué à la liste.
 */
@Composable
private fun WorkoutContent(
    exercises: List<Exercise>,
    onExerciseCheck: (Exercise) -> Unit,
    onExerciseClick: (Exercise) -> Unit,
    modifier: Modifier = Modifier
) {
    val libelleOuvrir = stringResource(R.string.txt_view_exercise_details)
    LazyColumn(modifier = modifier.fillMaxSize().padding(16.dp)) {
        items(exercises, key = { it.id }) { exercise ->
            val etatLisible = stringResource(
                if (exercise.completed) R.string.txt_exercise_state_done else R.string.txt_exercise_state_todo
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                // La case seule coche l'exercice (cible tactile de 48 dp)
                Checkbox(
                    checked = exercise.completed,
                    onCheckedChange = { onExerciseCheck(exercise) },
                    modifier = Modifier.semantics {
                        contentDescription = exercise.title
                        stateDescription = etatLisible
                    }
                )
                // Le reste de la ligne ouvre la fiche détaillée de l'exercice
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClickLabel = libelleOuvrir) { onExerciseClick(exercise) }
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(exercise.title, style = MaterialTheme.typography.titleMedium)
                        Text(exerciseSummary(exercise))
                        ExerciseDescription(exercise)
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.padding(start = 8.dp)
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
                    Exercise(
                        1, "barbell bench squat", sets = 4, reps = 10, load = 62.5, completed = true,
                        instructionSteps = listOf("Commence debout, les pieds écartés à la largeur des épaules.")
                    ),
                    Exercise(2, "barbell full squat", sets = 2, reps = 20, load = 35.0),
                ),
                onExerciseCheck = {},
                onExerciseClick = {}
            )
        }
    }
}
