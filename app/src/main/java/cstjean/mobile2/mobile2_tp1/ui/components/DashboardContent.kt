package cstjean.mobile2.mobile2_tp1.ui.components

import android.widget.Space
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionData
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

@Composable
fun DashboardContent(
    sessions: List<Session>,
    nextSession: Session?,
    modifier: Modifier = Modifier,
    onNextSessionClick: (Session) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CounterIndicator(sessions)
        ProgressIndicator(sessions)
        if (nextSession == null) {
            Text(
                stringResource(R.string.txt_no_upcoming_session),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        } else {
            NextSessionCard(
                session = nextSession,
                onNextSessionClick = onNextSessionClick,
            )
        }
        ActionButton {}
    }
}

@Preview(
    name = "Contenu de la page d'accueil complète"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun CompleteDashboardPreview() {
    Mobile2TP1Theme() {
        DashboardContent(
            sessions = FakeSessionData.fullList,
            nextSession = null,
            onNextSessionClick = {})
    }
}