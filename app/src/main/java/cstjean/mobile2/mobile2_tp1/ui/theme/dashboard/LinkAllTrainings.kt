package cstjean.mobile2.mobile2_tp1.ui.theme.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

@Composable
fun LinkAllTrainings()
{

}




@Preview(
    name = "Lien pour accéder à tous les entrainements"
)

@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun LinkAllTrainingsPreview() {
    Mobile2TP1Theme() {
        LinkAllTrainings()
    }
}