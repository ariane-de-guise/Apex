package cstjean.mobile2.mobile2_tp1.ui.theme.dashboard

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

@Composable
fun ActionButton() {
    Button(
        onClick = { navigateToCreation() },
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Text("Créer une séance")
    }
}

fun navigateToCreation() {
    // ajout de la navigation vers la page de création de séance
}


@Preview(
    name = "Bouton de création de séance"
)

@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)

@Composable
fun ActionButtonPreview() {
    Mobile2TP1Theme() {
        ActionButton();
    }
}