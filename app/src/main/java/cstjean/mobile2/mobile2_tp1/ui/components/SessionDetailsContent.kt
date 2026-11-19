package cstjean.mobile2.mobile2_tp1.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import kotlin.Unit

/**
 * Ligne réutilisable "label + valeur", utilisée pour afficher les différents
 * champs d'une séance sur la fiche détaillée.
 *
 * @param label Libellé du champ.
 * @param value Valeur du champ.
 * @param modifier Modificateur appliqué à la ligne.
 */
@Composable
fun DetailField(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            ) {
                append(label)
            }
            append(value)
        },
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier.padding(vertical = 4.dp)
    )
}

/**
 * Affiche l'intégralité des champs d'une séance : titre, type d'activité,
 * lieu (avec la mention Extérieur/Intérieur), niveau d'intensité (sur 10),
 * notes/consignes et, pour la musculation, la liste des exercices.
 *
 * @param session Séance dont les détails sont affichés.
 * @param modifier Modificateur appliqué au contenu.
 */
@Composable
fun SessionDetailContent(session: Session, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var permissionStatus by remember { mutableStateOf(etatInitial(context)) }

    val permissionInitiale = permissionStatus == PermissionLocalisation.PRECISE ||
            permissionStatus == PermissionLocalisation.APPROXIMATIVE
    viewModel.setPermissionAccordee(permissionInitiale)

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultats ->
        permissionStatus = when {
            resultats[Manifest.permission.ACCESS_FINE_LOCATION] == true -> PermissionLocalisation.PRECISE
            resultats[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> PermissionLocalisation.APPROXIMATIVE
            else -> PermissionLocalisation.REFUSEE
        }

        // Informer le ViewModel que l'utilisateur vient d'accorder la permission
        val accordee = permissionStatus == PermissionLocalisation.PRECISE ||
                permissionStatus == PermissionLocalisation.APPROXIMATIVE
        viewModel.setPermissionAccordee(accordee)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = session.title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        DetailField(stringResource(R.string.txt_type_card), session.type.display)
        DetailField(
            stringResource(R.string.txt_place_card),
            session.place + " (" +
                    stringResource(if (session.isOutside) R.string.txt_outside else R.string.txt_inside) +
                    ")"
        )
        DetailField(
            stringResource(R.string.txt_intensity_card),
            stringResource(R.string.txt_intensity_value, session.intensity)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = stringResource(R.string.txt_notes_label),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = session.note,
                    style = MaterialTheme.typography.bodyMedium
                )

            }
        }
        if (session.type == TypeActivity.MUSCILATION) {
            Text(
                text = stringResource(R.string.title_exercises),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            if (session.exercises.isEmpty()) {
                Text(stringResource(R.string.txt_no_exercise))
            }
            session.exercises.forEach { exercise ->
                MusculationContent(exercise)
            }
        }
        else if(session.type == TypeActivity.COURSE) {
            CourseContent(onTrackingActivation = {
                launcher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            })
        }
    }
}

@Composable
private fun MusculationContent(exercise: Exercise) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(exercise.title, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(
                    R.string.txt_sets_reps_load,
                    exercise.sets ?: 0,
                    exercise.reps ?: 0,
                    exercise.load?.toString() ?: "-"
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            val details = listOfNotNull(
                exercise.target?.ifBlank { null }?.let { "Cible : $it" },
                exercise.equipment?.ifBlank { null }?.let { "Équipement : $it" }
            )
            if (details.isNotEmpty()) {
                Text(
                    text = details.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (exercise.instructionSteps.isNotEmpty()) {
                Text(
                    text = "Consignes :",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
                exercise.instructionSteps.forEachIndexed { index, step ->
                    Text(
                        text = "${index + 1}. $step",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CourseContent(
    onTrackingActivation: () -> Unit = {}
) {
    Text(
        text = stringResource(R.string.title_course),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
    ButtonTracking(onClick = {onTrackingActivation()})
}

@Preview(
    name = "Details of an exercise session"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun SessionDetailContentPreview() {
    Mobile2TP1Theme {
        SessionDetailContent(
            Session(
                id = 1,
                title = "Jambes",
                type = TypeActivity.MUSCILATION,
                place = "Gym",
                intensity = 7,
                note = "Bien s'échauffer avant de commencer.",
                exercises = listOf(
                    Exercise(1, "Squat à la barre", sets = 4, reps = 10, load = 62.5),
                    Exercise(2, "Fente avant", sets = 3, reps = 12)
                )
            )
        )
    }
}
