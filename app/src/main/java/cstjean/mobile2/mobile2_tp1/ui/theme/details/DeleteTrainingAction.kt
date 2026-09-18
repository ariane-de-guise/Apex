package cstjean.mobile2.mobile2_tp1.ui.theme.details

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
 */
@Composable
fun DeleteTrainingAction(onDelete: () -> Unit, modifier: Modifier = Modifier) {
    var showDialog by remember { mutableStateOf(false) }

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

fun deleteSessionFromViewModel() {
    // à brancher sur le ViewModel (suppression de la séance) et sur la
    // navigation de retour lors de l'intégration dans MainActivity
}

@Preview(
    name = "Icône de suppression avec confirmation"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun DeleteTrainingActionPreview() {
    Mobile2TP1Theme {
        DeleteTrainingAction(onDelete = { deleteSessionFromViewModel() })
    }
}