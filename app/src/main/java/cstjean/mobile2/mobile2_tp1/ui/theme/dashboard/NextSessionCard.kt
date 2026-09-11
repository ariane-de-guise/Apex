package cstjean.mobile2.mobile2_tp1.ui.theme.dashboard

import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.ui.theme.dashboard.FakeSessions.fullSessions


@Composable
fun NextSessionCard(sessions: List<Session>) {
    val nonCompletedSessions = sessions.filter { x -> !x.completed }
    Card(
        onClick = { cardRedirectionToDetails(sessions.first()) }
    ) {
        Text(
            "Prochaine scéance",
            style = MaterialTheme.typography.titleMedium
        )
        if (nonCompletedSessions.isNotEmpty()) {
            Text(stringResource(R.string.txt_title_card) + nonCompletedSessions.first().training.title)
            Text(stringResource(R.string.txt_type_card) + nonCompletedSessions.first().training.type.toString())
            Text(stringResource(R.string.txt_place_card) + nonCompletedSessions.first().training.place)
            Text(stringResource(R.string.txt_intensity_card) + nonCompletedSessions.first().training.intensity.toString())
        } else {
            Text(
                "Aucune scéance à venir",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

fun cardRedirectionToDetails(session: Session) {
    // add logic for redirection
}

@Preview(
    name = "Carte affichant la prochaine scéance à effectuer"
)

@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun NextSessionCardPreview() {
    Mobile2TP1Theme() {
        NextSessionCard(fullSessions)
    }
}