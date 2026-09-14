package cstjean.mobile2.mobile2_tp1.ui.theme.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Commutateur "Séance complétée". Le composant est purement UI : il expose
 * l'état courant et notifie le changement via [onCompletedChange], à charger
 * de répercuter la mise à jour dans le ViewModel lors de l'intégration.
 */
@Composable
fun CompletionSwitch(
    completed: Boolean,
    onCompletedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.txt_completed_switch),
            style = MaterialTheme.typography.bodyLarge
        )
        Switch(checked = completed, onCheckedChange = onCompletedChange)
    }
}

@Preview(
    name = "Commutateur de complétion de la séance"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun CompletionSwitchPreview() {
    var completed by remember { mutableStateOf(false) }
    Mobile2TP1Theme {
        CompletionSwitch(completed = completed, onCompletedChange = { completed = it })
    }
}