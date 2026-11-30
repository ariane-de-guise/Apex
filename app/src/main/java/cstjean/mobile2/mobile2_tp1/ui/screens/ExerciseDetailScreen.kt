package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.ui.components.DetailField
import cstjean.mobile2.mobile2_tp1.ui.components.exerciseSummary
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.viewmodel.ExerciseDetailViewModel

/**
 * Fiche détaillée d'un exercice : séries, répétitions et charge, informations
 * MoveBase et toutes les consignes d'exécution (dans la langue de l'application).
 *
 * @param viewModel ViewModel fournissant l'exercice.
 * @param onBackClick Action à exécuter pour revenir à l'écran précédent.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    viewModel: ExerciseDetailViewModel,
    onBackClick: () -> Unit = {}
) {
    val exercise by viewModel.exercise.collectAsStateWithLifecycle()

    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(exercise?.title.orEmpty()) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.txt_back_content_description)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            exercise?.let {
                ExerciseDetailContent(
                    exercise = it,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

/**
 * Contenu de la fiche d'un exercice.
 *
 * @param exercise Exercice à afficher.
 * @param modifier Modificateur appliqué au contenu.
 */
@Composable
private fun ExerciseDetailContent(exercise: Exercise, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = exercise.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Séries, répétitions et charge propres à la séance
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        ) {
            Text(
                text = exerciseSummary(exercise),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )
        }

        // Informations fournies par MoveBase, affichées seulement si présentes
        Column {
            exercise.target?.ifBlank { null }?.let {
                DetailField(stringResource(R.string.txt_target_label), it)
            }
            exercise.muscleGroup?.ifBlank { null }?.let {
                DetailField(stringResource(R.string.txt_muscle_group_label), it)
            }
            exercise.equipment?.ifBlank { null }?.let {
                DetailField(stringResource(R.string.txt_equipment_label), it)
            }
            if (exercise.secondaryMuscles.isNotEmpty()) {
                DetailField(
                    stringResource(R.string.txt_secondary_muscles_label),
                    exercise.secondaryMuscles.joinToString(", ")
                )
            }
        }

        Text(
            text = stringResource(R.string.title_exercise_instructions),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        if (exercise.instructionSteps.isEmpty()) {
            Text(
                text = stringResource(R.string.txt_no_instructions),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        exercise.instructionSteps.forEachIndexed { index, step ->
            // Numéro de l'étape à gauche, consigne à droite
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = (index + 1).toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .widthIn(min = 32.dp)
                        .padding(end = 8.dp)
                )
                Text(
                    text = step.trim(),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun ExerciseDetailContentPreview() {
    Mobile2TP1Theme {
        Surface {
            ExerciseDetailContent(
                Exercise(
                    id = 1,
                    title = "barbell full squat",
                    target = "quads",
                    equipment = "barbell",
                    secondaryMuscles = listOf("glutes", "hamstrings"),
                    instructionSteps = listOf(
                        "Commence debout, les pieds écartés à la largeur des épaules.",
                        "Descends en pliant les genoux, le dos droit.",
                        "Remonte en poussant sur les talons."
                    ),
                    sets = 4,
                    reps = 10,
                    load = 62.5
                )
            )
        }
    }
}
