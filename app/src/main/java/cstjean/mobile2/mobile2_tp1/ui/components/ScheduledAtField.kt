package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import android.text.format.DateFormat
import cstjean.mobile2.mobile2_tp1.util.FormatUtils
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Champ « Date et heure prévues » du formulaire. L'icône ouvre un sélecteur de
 * date, puis un sélecteur d'heure; la date et l'heure choisies sont ensuite
 * transmises à [onScheduledAtChange].
 *
 * @param scheduledAt Date et heure actuellement choisies, ou null.
 * @param error Message d'erreur à afficher sous le champ, ou null.
 * @param onScheduledAtChange Action à exécuter avec la nouvelle date et heure.
 * @param modifier Modificateur appliqué au champ.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledAtField(
    scheduledAt: LocalDateTime?,
    error: String?,
    onScheduledAtChange: (LocalDateTime) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    // Date choisie dans le 1er sélecteur, en attente de l'heure
    var selectedDate by rememberSaveable { mutableStateOf<LocalDate?>(null) }

    // Locale de l'appareil, pour formater la date et l'heure selon la langue et la région
    val configuration = LocalConfiguration.current
    // Lu depuis LocalConfiguration (observable) : un changement de langue recompose
    val locale = configuration.locales[0]
    // Format 12 h ou 24 h selon les paramètres de l'appareil
    val is24Hour = DateFormat.is24HourFormat(LocalContext.current)

    OutlinedTextField(
        value = scheduledAt
            ?.let { FormatUtils.formatDateTime(it, locale) }
            .orEmpty(),
        onValueChange = {},
        readOnly = true,
        label = { Text(stringResource(R.string.title_scheduled_at)) },
        trailingIcon = {
            IconButton(onClick = { showDatePicker = true }) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = stringResource(R.string.txt_choose_date_content_description)
                )
            }
        },
        isError = error != null,
        supportingText = {
            if (error != null) {
                Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    )

    if (showDatePicker) {
        // Le DatePicker travaille en millisecondes UTC
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = scheduledAt?.toLocalDate()
                ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) {
                    Text(stringResource(R.string.txt_btn_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.txt_btn_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    selectedDate?.let { date ->
        val timePickerState = rememberTimePickerState(
            initialHour = scheduledAt?.hour ?: 12,
            initialMinute = scheduledAt?.minute ?: 0,
            is24Hour = is24Hour
        )
        AlertDialog(
            onDismissRequest = { selectedDate = null },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    onScheduledAtChange(date.atTime(timePickerState.hour, timePickerState.minute))
                    selectedDate = null
                }) {
                    Text(stringResource(R.string.txt_btn_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDate = null }) {
                    Text(stringResource(R.string.txt_btn_cancel))
                }
            }
        )
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun ScheduledAtFieldPreview() {
    var scheduledAt by remember { mutableStateOf<LocalDateTime?>(LocalDateTime.of(2026, 11, 20, 18, 30)) }
    Mobile2TP1Theme {
        ScheduledAtField(
            scheduledAt = scheduledAt,
            error = null,
            onScheduledAtChange = { scheduledAt = it }
        )
    }
}
