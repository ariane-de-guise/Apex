package cstjean.mobile2.mobile2_tp1.ui.theme.components

import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.viewModel.SessionViewModel


@Composable
fun NextSessionCard(
    title: String,
    type: String,
    place: String,
    intensity: String,
    onNextSessionClick: () -> Unit
) {

    Card(
        onClick = { onNextSessionClick() }
    ) {
        Text(
            "Prochaine scéance",
            style = MaterialTheme.typography.titleMedium
        )
        Text(stringResource(R.string.txt_title_card) + title)
        Text(stringResource(R.string.txt_type_card) + type)
        Text(stringResource(R.string.txt_place_card) + place)
        Text(stringResource(R.string.txt_intensity_card) + intensity)
    }
}

fun cardRedirectionToDetails(session: Session) {
    // add logic for redirection
}

@Preview(
    name = "Carte affichant la prochaine scéance à effectuer"
)

@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun NextSessionCardPreview() {
    Mobile2TP1Theme() {
        NextSessionCard()
    }
}