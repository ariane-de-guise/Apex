package cstjean.mobile2.mobile2_tp1.ui.theme.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.ui.theme.dashboard.FakeSessions.fullSessions

@Composable
fun ProgressIndicator(session: Session) {
    Box() {
        Text("Complétion de séance", Modifier.padding(0.dp, 10.dp, 0.dp, 0.dp))
        // demander quoi suivre avec le linearprogressindicator
        LinearProgressIndicator()
    }
}


@Preview(
    name = "Barre de progrès de la scéance"
)

@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)

@Composable
fun ProgressIndicatorPreview() {
    Mobile2TP1Theme() {
        ProgressIndicator(fullSessions[0]);
    }
}
