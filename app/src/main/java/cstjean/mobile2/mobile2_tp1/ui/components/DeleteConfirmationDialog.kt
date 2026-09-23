package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
 * Boîte de dialogue de confirmation avant suppression d'une séance.
 * Contient uniquement les boutons "Annuler" et "Supprimer" demandés.
 *
 * @param show Indique si la boîte de dialogue doit être affichée.
 * @param onConfirm Action à exécuter lorsque la suppression est confirmée.
 * @param onDismiss Action à exécuter lorsque la boîte de dialogue est fermée sans confirmation.
 */
@Composable
fun DeleteConfirmationDialog(
    show: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (show) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.txt_delete_dialog_title)) },
            text = { Text(stringResource(R.string.txt_delete_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = onConfirm,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.txt_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.txt_delete_cancel))
                }
            }
        )
    }
}

@Preview(
    name = "Delete confirmation dialog"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun DeleteConfirmationDialogPreview() {
    var show by remember { mutableStateOf(true) }
    Mobile2TP1Theme {
        DeleteConfirmationDialog(
            show = show,
            onConfirm = { show = false },
            onDismiss = { show = false }
        )
    }
}