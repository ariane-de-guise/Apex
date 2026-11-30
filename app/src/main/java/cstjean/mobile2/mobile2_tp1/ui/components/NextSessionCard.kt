package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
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
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    stringResource(R.string.txt_title_next_session),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = session.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            NextSessionInfo(
                icon = Icons.Outlined.MonitorHeart,
                label = stringResource(R.string.txt_type_card),
                value = stringResource(session.type.labelRes)
            )
            NextSessionInfo(
                icon = Icons.Outlined.LocationOn,
                label = stringResource(R.string.txt_place_card),
                value = session.place
            )
            NextSessionInfo(
                icon = Icons.Outlined.SignalCellularAlt,
                label = stringResource(R.string.txt_intensity_card),
                value = stringResource(R.string.txt_intensity_value, session.intensity)
            )
        }
        // Cible tactile d'au moins 48 dp, sans marge autour du bouton collé au bas de la carte
        CompositionLocalProvider(
            LocalMinimumInteractiveComponentSize provides 0.dp
        ) {
            Button(
                onClick = { onNextSessionClick(session) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RectangleShape
            ) {
                Text(stringResource(R.string.txt_voir_plus))
            }
        }
    }
}

/**
 * Ligne d'information de la carte : icône décorative, libellé et valeur.
 *
 * @param icon Icône décorative de la ligne.
 * @param label Libellé de l'information.
 * @param value Valeur de l'information.
 */
@Composable
private fun NextSessionInfo(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.padding(end = 12.dp)
        )
        DetailField(label = label, value = value)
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
    val nextSession = Session(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0", false)
    Mobile2TP1Theme() {
        NextSessionCard(
            session = nextSession,
            onNextSessionClick = { },
        )
    }
}