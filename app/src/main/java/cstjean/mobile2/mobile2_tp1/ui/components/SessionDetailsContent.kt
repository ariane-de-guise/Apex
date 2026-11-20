package cstjean.mobile2.mobile2_tp1.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionDetailsViewModel
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/**
 * Ligne réutilisable "label + valeur".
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
 * Affiche les détails d'une séance : informations, exercices, ainsi que le suivi GPS
 * et les boutons de démarrage/arrêt pour les séances à l'extérieur non complétées.
 */
@Composable
fun SessionDetailContent(
    session: Session,
    viewModel: SessionDetailsViewModel? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val trackingState = viewModel?.trackingState?.collectAsStateWithLifecycle()?.value

    var showLocationRationaleDialog by remember { mutableStateOf(false) }
    var showCoarseWarningDialog by remember { mutableStateOf(false) }
    var showDeniedDialog by remember { mutableStateOf(false) }
    var showCompletionDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        when {
            fineGranted -> {
                viewModel?.startTracking(context)

                if (
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            coarseGranted -> showCoarseWarningDialog = true
            else -> showDeniedDialog = true
        }
    }

    fun requestLocationPermissions() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    fun requestPermissionsAndStart() {
        showLocationRationaleDialog = true
    }

    val isTrackingActive = trackingState?.isTracking == true
    val isCurrentSessionTracking = isTrackingActive && trackingState?.sessionId == session.id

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

        // Affichage des résultats de suivi enregistrés en base de données
        if (session.distanceMeters != null && session.distanceMeters > 0) {
            DetailField(
                stringResource(R.string.txt_detail_distance_traveled),
                stringResource(R.string.txt_distance_km, session.distanceMeters / 1000.0)
            )
        }
        if (session.duration != null) {
            val seconds = session.duration.inWholeSeconds
            val formattedDuration = stringResource(
                R.string.txt_duration_time,
                seconds / 3600,
                (seconds % 3600) / 60,
                seconds % 60
            )
            DetailField(stringResource(R.string.txt_detail_duration_recorded), formattedDuration)
        }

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

        if (session.isOutside && !session.completed && viewModel != null) {
            Text(
                text = stringResource(R.string.title_gps_tracking),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )

            if (isCurrentSessionTracking && trackingState != null) {
                // Affichage direct pendant le suivi en cours
                val seconds = trackingState.elapsedSeconds
                val timeFormatted = stringResource(
                    R.string.txt_duration_time,
                    seconds / 3600,
                    (seconds % 3600) / 60,
                    seconds % 60
                )
                val distanceFormatted = stringResource(
                    R.string.txt_distance_km,
                    trackingState.distanceMeters / 1000.0
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.txt_tracking_in_progress),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = stringResource(R.string.txt_duration_formatted, timeFormatted),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = stringResource(R.string.txt_distance_formatted, distanceFormatted),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Button(
                            onClick = {
                                viewModel.stopTracking(context) {
                                    showCompletionDialog = true
                                }
                            },
                            modifier = Modifier.padding(top = 12.dp)
                        ) {
                            Text(stringResource(R.string.txt_stop_tracking))
                        }
                    }
                }
            } else {
                ButtonTracking(
                    onClick = { requestPermissionsAndStart() },
                    enabled = !isTrackingActive
                )
            }
        }
    }
    when {
        showLocationRationaleDialog -> AlertDialog(
            onDismissRequest = { showLocationRationaleDialog = false },
            title = { Text(stringResource(R.string.title_location_rationale)) },
            text = { Text(stringResource(R.string.txt_location_rationale)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLocationRationaleDialog = false
                        requestLocationPermissions()
                    }
                ) {
                    Text(stringResource(R.string.txt_btn_continue))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationRationaleDialog = false }) {
                    Text(stringResource(R.string.txt_btn_cancel))
                }
            }
        )
    }

    when {
        showCoarseWarningDialog -> AlertDialog(
            onDismissRequest = { showCoarseWarningDialog = false },
            title = { Text(stringResource(R.string.title_fine_location_required)) },
            text = { Text(stringResource(R.string.txt_fine_location_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showCoarseWarningDialog = false
                    requestLocationPermissions()
                }) { Text(stringResource(R.string.txt_btn_retry)) }
            },
            dismissButton = {
                TextButton(onClick = { showCoarseWarningDialog = false }) {
                    Text(stringResource(R.string.txt_btn_cancel))
                }
            }
        )
    }

    when {
        showDeniedDialog -> AlertDialog(
            onDismissRequest = { showDeniedDialog = false },
            title = { Text(stringResource(R.string.title_permission_denied)) },
            text = { Text(stringResource(R.string.txt_location_permission_message)) },
            confirmButton = {
                TextButton(onClick = { showDeniedDialog = false }) {
                    Text(stringResource(R.string.txt_btn_ok))
                }
            }
        )
    }

    when {
        showCompletionDialog -> AlertDialog(
            onDismissRequest = { showCompletionDialog = false },
            title = { Text(stringResource(R.string.title_tracking_completed)) },
            text = { Text(stringResource(R.string.txt_tracking_completed_message)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel?.updateCompletion(true)
                    showCompletionDialog = false
                }) { Text(stringResource(R.string.txt_btn_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { showCompletionDialog = false }) {
                    Text(stringResource(R.string.txt_btn_no))
                }
            }
        )
    }
}

/** Affiche le titre, le nombre de séries et de répétitions ainsi que la charge d'un exercice. */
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
                    exercise.load?.toString() ?: stringResource(R.string.txt_no_load)
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            val targetLabel = stringResource(R.string.txt_target_formatted, exercise.target.orEmpty())
            val equipmentLabel = stringResource(R.string.txt_equipment_formatted, exercise.equipment.orEmpty())
            val details = listOfNotNull(
                exercise.target?.ifBlank { null }?.let { targetLabel },
                exercise.equipment?.ifBlank { null }?.let { equipmentLabel }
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
                    text = stringResource(R.string.title_instructions),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
                exercise.instructionSteps.forEachIndexed { index, step ->
                    Text(
                        text = stringResource(R.string.txt_step_formatted, index + 1, step),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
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