package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Affiche le bouton permettant de démarrer ou d'arrêter le suivi.
 *
 * @param onClick Action exécutée lors du clic.
 * @param enabled Indique si le bouton est activé.
 */
@Composable
fun ButtonTracking(
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(text = stringResource(R.string.btn_tracking_label))
    }
}

@Preview(
    name = "Session Tracking button"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun ButtonTrackingPreview() {
    Mobile2TP1Theme {
        ButtonTracking(onClick = { println("tracking enabled!") })
    }
}