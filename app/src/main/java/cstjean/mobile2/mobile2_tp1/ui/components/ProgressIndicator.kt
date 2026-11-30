package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Barre de progression affichant le pourcentage de séances complétées.
 *
 * @param sessions Liste des séances utilisée pour calculer la progression.
 * @param modifier Modificateur appliqué à la barre de progression.
 */
@Composable
fun ProgressIndicator(
    sessions: List<Session>,
    modifier: Modifier = Modifier
) {
    val progression = if (!sessions.isEmpty()) {
        sessions.count { it.completed }.toFloat() / sessions.size.toFloat()
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        LinearProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            // Piste aux couleurs du thème pour rester lisible en clair comme en sombre
            trackColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.2f),
            progress = { progression },
            gapSize = 0.dp,
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp))
    }
}


@Preview(
    name = "Session progress bar"
)

@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)

@Composable
fun ProgressIndicatorPreview() {
    Mobile2TP1Theme() {
        val sessions = listOf(
            Session(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0", false),
            Session(2, "Haltérophilie", TypeActivity.MUSCILATION, "Gym", false, 8, "8.0", true),
            Session(3, "Nage synchronisée", TypeActivity.NATATION, "Piscine", false, 3, "9.0", false),
        )
        ProgressIndicator(sessions)
    }
}
