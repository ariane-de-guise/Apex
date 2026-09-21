package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.Training
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionData
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionRepository
import cstjean.mobile2.mobile2_tp1.ui.components.FakeTraining.fullTrainings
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
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(
                    R.string.txt_counter_completed,
                    countCompletedSessions(sessions),
                    sessions.size
                ),
                modifier = Modifier.padding(8.dp)
            )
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
        CounterIndicator(FakeSessionData.fullList)
    }
}

/** Jeu de séances factices limité, utilisé pour des aperçus (@Preview). */
object FakeSessions {
    val fullSessions = listOf(
        Session(1, fullTrainings[0], true),
        Session(2, fullTrainings[0], false)
    )
}

/** Jeu d'entraînements factices limité, utilisé pour des aperçus (@Preview). */
object FakeTraining {
    val fullTrainings = listOf(
        Training(1, "Course à pied", TypeActivity.Cardio, "Parc", true, 3, "4.4")
    )
}