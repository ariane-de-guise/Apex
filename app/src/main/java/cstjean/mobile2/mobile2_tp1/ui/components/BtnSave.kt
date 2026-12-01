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
 * Bouton « Sauvegarder » du formulaire de création ou de modification d'une séance.
 *
 * @param enabled Indique si le bouton est actif (formulaire valide).
 * @param onClick Action à exécuter lorsque le bouton est appuyé.
 */
@Composable
fun BtnSave(
    enabled: Boolean = true,
    onClick : () -> Unit
){
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth()
            .padding(0.dp,20.dp)

    ){
        Text(stringResource(R.string.txt_save))
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun BtnSavePreview(){
    Mobile2TP1Theme{
        BtnSave (
            enabled = true,
            onClick = {}
        )
    }
}