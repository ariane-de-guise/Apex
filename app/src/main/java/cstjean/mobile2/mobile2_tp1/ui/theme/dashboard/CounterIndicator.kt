package cstjean.mobile2.mobile2_tp1.ui.theme.dashboard

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.Training
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.ui.theme.dashboard.FakeSessions.fullSessions
import cstjean.mobile2.mobile2_tp1.ui.theme.dashboard.FakeTraining.fullTrainings

@Composable
fun CounterIndicator(sessions: List<Session>) {
    Card {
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
    name = "Compteur de nombre de séances complétés sur le total"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun CounterIndicatorPreview() {
    Mobile2TP1Theme() {
        CounterIndicator(fullSessions)
    }
}

object FakeSessions {
    val fullSessions = listOf(
        Session(fullTrainings[0].id, fullTrainings[0], true),
        Session(fullTrainings[0].id, fullTrainings[0],false)
    )
}

object FakeTraining {
    val fullTrainings = listOf(
        Training(1,"Course à pied", TypeActivity.COURSE, "Parc", true, 3, "4.4")
    )
}