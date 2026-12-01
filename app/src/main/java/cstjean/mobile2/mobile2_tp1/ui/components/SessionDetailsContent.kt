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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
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
import cstjean.mobile2.mobile2_tp1.util.FormatUtils

/**
 * Ligne réutilisable "libellé + valeur".
 *
 * @param label Libellé affiché en couleur secondaire.
 * @param value Valeur affichée après le libellé.
 * @param modifier Modificateur appliqué au texte.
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
 *
 * @param session Séance à afficher.
 * @param modifier Modificateur appliqué au contenu.
 * @param viewModel ViewModel utilisé pour le suivi GPS, ou `null` (ex. : aperçu).
 */
@Composable
fun SessionDetailContent(
    session: Session,
    modifier: Modifier = Modifier,
    viewModel: SessionDetailsViewModel? = null
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    // Lu depuis LocalConfiguration (observable) : un changement de langue recompose
    val locale = configuration.locales[0]
    val trackingState = viewModel?.trackingState?.collectAsStateWithLifecycle()?.value

    // rememberSaveable : une rotation de l'écran ne ferme pas les boîtes de dialogue
    var showLocationRationaleDialog by rememberSaveable { mutableStateOf(false) }
    var showCoarseWarningDialog by rememberSaveable { mutableStateOf(false) }
    var showDeniedDialog by rememberSaveable { mutableStateOf(false) }
    var showCompletionDialog by rememberSaveable { mutableStateOf(false) }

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

    // Fin du suivi de cette séance (depuis la fiche ou la notification) : on propose
    // de marquer la séance comme complétée
    var wasTracking by rememberSaveable { mutableStateOf(isCurrentSessionTracking) }
    LaunchedEffect(isCurrentSessionTracking) {
        if (wasTracking && !isCurrentSessionTracking) showCompletionDialog = true
        wasTracking = isCurrentSessionTracking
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
        DetailField(stringResource(R.string.txt_type_card), stringResource(session.type.labelRes))
        DetailField(
            stringResource(R.string.txt_place_card),
            stringResource(
                R.string.txt_place_with_setting,
                session.place,
                stringResource(if (session.isOutside) R.string.txt_outside else R.string.txt_inside)
            )
        )
        DetailField(
            stringResource(R.string.txt_intensity_card),
            stringResource(R.string.txt_intensity_value, session.intensity)
        )

        // Affichage des résultats de suivi enregistrés en base de données
        if (session.distanceMeters != null && session.distanceMeters > 0) {
            DetailField(
                stringResource(R.string.txt_detail_distance_traveled),
                FormatUtils.formatDistance(context, session.distanceMeters, locale)
            )
        }
        if (session.duration != null) {
            val formattedDuration = FormatUtils.formatDuration(session.duration.inWholeSeconds)
            DetailField(stringResource(R.string.txt_detail_duration_recorded), formattedDuration)
        }

        // La carte des notes n'est affichée que s'il y a des notes
        if (session.note.isNotBlank()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                StrengthExerciseContent(exercise)
            }
        }

        if (session.isOutside && !session.completed && viewModel != null) {
            Text(
                text = stringResource(R.string.title_gps_tracking),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )

            if (isCurrentSessionTracking) {
                // Affichage direct pendant le suivi en cours
                val timeFormatted = FormatUtils.formatDuration(trackingState.elapsedSeconds)
                val distanceFormatted = FormatUtils.formatDistance(context, trackingState.distanceMeters, locale)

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
                            onClick = { viewModel.stopTracking(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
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
                // Un seul suivi à la fois : on explique pourquoi le bouton est désactivé
                if (isTrackingActive) {
                    Text(
                        text = stringResource(R.string.txt_tracking_other_session),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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

/**
 * Construit le résumé « séries × répétitions · charge » d'un exercice, avec les
 * pluriels et le séparateur décimal propres à la langue de l'appareil.
 *
 * @param exercise Exercice à résumer.
 * @return Le résumé traduit (ex. : « 4 séries × 10 répétitions · 62,5 kg »).
 */
@Composable
fun exerciseSummary(exercise: Exercise): String {
    val configuration = LocalConfiguration.current
    // Lu depuis LocalConfiguration (observable) : un changement de langue recompose
    val locale = configuration.locales[0]
    val sets = exercise.sets ?: 0
    val reps = exercise.reps ?: 0
    val setsText = pluralStringResource(R.plurals.txt_sets_count, sets, sets)
    val repsText = pluralStringResource(R.plurals.txt_reps_count, reps, reps)
    val load = exercise.load
    // Sans charge (exercice au poids du corps), on n'affiche pas « - kg »
    return if (load == null) {
        stringResource(R.string.txt_sets_reps, setsText, repsText)
    } else {
        stringResource(R.string.txt_sets_reps_load, setsText, repsText, FormatUtils.formatNumber(load, locale))
    }
}

/** Affiche le titre, le nombre de séries et de répétitions ainsi que la charge d'un exercice. */
@Composable
private fun StrengthExerciseContent(exercise: Exercise) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(exercise.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = exerciseSummary(exercise),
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