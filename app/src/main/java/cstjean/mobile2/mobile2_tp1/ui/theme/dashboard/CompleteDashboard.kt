package cstjean.mobile2.mobile2_tp1.ui.theme.dashboard

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.ui.theme.dashboard.FakeSessions.fullSessions

@Composable
fun CompleteDashboard() {
    Surface() {
        CounterIndicator(fullSessions)
        ProgressIndicator(fullSessions.first())
        ActionButton()
        NextSessionCard(fullSessions)
    }
}


@Preview(
    name = "Page d'accueil complète"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun CompleteDashboardPreview() {
    Mobile2TP1Theme() {
        CompleteDashboard()
    }
}