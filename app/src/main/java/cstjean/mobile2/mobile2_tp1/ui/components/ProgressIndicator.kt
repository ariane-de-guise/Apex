package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionData
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

@Composable
fun ProgressIndicator(sessions: List<Session>) {
    val progression = if (!sessions.isEmpty()) {
        sessions.count { it.completed }.toFloat() / sessions.size.toFloat()
    } else {
        0f
    }
    Box() {
        LinearProgressIndicator(
            progress = { progression },
            modifier = Modifier.padding(0.dp, 0.dp, 0.dp, 10.dp),
            color = ProgressIndicatorDefaults.linearColor,
            trackColor = ProgressIndicatorDefaults.linearTrackColor,
            strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
        )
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
        ProgressIndicator(FakeSessionData.fullList);
    }
}
