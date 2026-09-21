package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionData
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme


/**
 * Carte cliquable affichant les détails de la prochaine séance à effectuer
 * (titre, type d'activité, lieu et intensité).
 *
 * @param session Séance à afficher.
 * @param modifier Modificateur appliqué à la carte.
 * @param onNextSessionClick Action à exécuter lors d'un clic sur la carte.
 */
@Composable
fun NextSessionCard(
    session: Session,
    modifier: Modifier = Modifier,
    onNextSessionClick: (Session) -> Unit,
) {

    Card(
        onClick = { onNextSessionClick(session) },
        modifier = modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.txt_title_next_session),
                style = MaterialTheme.typography.titleMedium
                    .copy(color = MaterialTheme.colorScheme.primary),
            )
            Text(stringResource(R.string.txt_title_card) + session.training.title)
            Text(stringResource(R.string.txt_type_card) + session.training.type)
            Text(stringResource(R.string.txt_place_card) + session.training.place)
            Text(stringResource(R.string.txt_intensity_card) + session.training.intensity)
        }
    }
}

@Preview(
    name = "Card showing the next session to complete"
)

@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun NextSessionCardPreview() {
    val nextSession = FakeSessionData.fullList.first()
    Mobile2TP1Theme() {
        NextSessionCard(
            session = nextSession,
            onNextSessionClick = { System.out.println("I love sport!") },
        )
    }
}