package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Affiche, dans une carte, le nombre de séances complétées sur le nombre
 * total de séances.
 *
 * @param sessions Liste des séances à comptabiliser.
 * @param modifier Modificateur appliqué à la carte.
 */
@Composable
fun CounterIndicator(
    sessions: List<Session>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth().padding(16.dp),
        ) {
            val completedCount = countCompletedSessions(sessions)
            Text(
                pluralStringResource(
                    R.plurals.txt_counter_completed,
                    completedCount,
                    completedCount,
                    sessions.size
                ),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(8.dp)
            )
            ProgressIndicator(sessions)
        }
    }
}

/**
 * Compte le nombre de séances complétées dans une liste.
 *
 * @param sessions Liste des séances à parcourir.
 * @return Le nombre de séances dont le statut est complété.
 */
fun countCompletedSessions(sessions: List<Session>): Int {
    var total = 0
    for (session in sessions) {
        if (session.completed) {
            total++
        }
    }
    return total
}

@Preview(
    name = "Completed session count vs total"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun CounterIndicatorPreview() {
    Mobile2TP1Theme() {
        val sessions = listOf(
            Session(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0", false),
            Session(2, "Haltérophilie", TypeActivity.MUSCILATION, "Gym", false, 8, "8.0", true, isFavorite = true),
            Session(3, "Nage synchronisée", TypeActivity.NATATION, "Piscine", false, 3, "9.0", false)
        )
        CounterIndicator(sessions)
    }
}