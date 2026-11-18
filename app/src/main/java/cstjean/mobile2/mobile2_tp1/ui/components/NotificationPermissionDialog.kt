package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Boîte de dialogue expliquant pourquoi l'application a besoin de la permission
 * de notification, affichée avant la demande du système.
 *
 * @param show Indique si la boîte de dialogue doit être affichée.
 * @param onConfirm Action à exécuter pour continuer vers la demande de permission.
 * @param onDismiss Action à exécuter lorsque l'utilisateur refuse de continuer.
 */
@Composable
fun NotificationPermissionDialog(
    show: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (show) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.title_notification_permission)) },
            text = { Text(stringResource(R.string.txt_notification_permission)) },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(stringResource(R.string.txt_btn_continue))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.txt_btn_cancel))
                }
            }
        )
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun NotificationPermissionDialogPreview() {
    var show by remember { mutableStateOf(true) }
    Mobile2TP1Theme {
        NotificationPermissionDialog(
            show = show,
            onConfirm = { show = false },
            onDismiss = { show = false }
        )
    }
}
