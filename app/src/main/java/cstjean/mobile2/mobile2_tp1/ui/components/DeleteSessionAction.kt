package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Icône de suppression (poubelle) destinée à la barre supérieure de la fiche
 * détaillée. Gère elle-même l'affichage de la boîte de dialogue de
 * confirmation ; [onDelete] n'est appelé qu'après confirmation.
 *
 * @param onDelete Action à exécuter après confirmation de la suppression.
 * @param modifier Modificateur appliqué à l'icône.
 */
@Composable
fun DeleteSessionAction(onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    IconButton(onClick = { showDialog = true }, modifier = modifier) {
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = stringResource(R.string.txt_delete_content_description),
            tint = MaterialTheme.colorScheme.error
        )
    }

    DeleteConfirmationDialog(
        show = showDialog,
        onConfirm = {
            showDialog = false
            onDelete()
        },
        onDismiss = { showDialog = false }
    )
}

@Preview(
    name = "Delete icon with confirmation"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun DeleteSessionActionPreview() {
    Mobile2TP1Theme {
        DeleteSessionAction(onDelete = { println("Delete action triggered") })
    }
}