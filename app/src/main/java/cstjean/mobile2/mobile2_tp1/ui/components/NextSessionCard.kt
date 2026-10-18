package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Sports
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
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
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Timer,
                contentDescription = null,
                modifier = Modifier.padding(0.dp, 0.dp, 8.dp, 0.dp)
            )
            Text(
                stringResource(R.string.txt_title_next_session),
                style = MaterialTheme.typography.headlineLarge
                    .copy(color = MaterialTheme.colorScheme.primary),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Sports,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.txt_title_card) + session.firstExercise?.title.orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.MonitorHeart,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.txt_type_card) + session.firstExercise?.type?.display.orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.txt_place_card) + session.firstExercise?.place.orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.SignalCellularAlt,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = stringResource(R.string.txt_intensity_card) + (session.firstExercise?.intensity ?: 0),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
            }
        }
        CompositionLocalProvider(
            LocalMinimumInteractiveComponentSize provides 0.dp
        )
        {
            Button(
                onClick = { onNextSessionClick(session) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(0.dp, 0.dp),
                shape = RectangleShape
            ) {
                Text(stringResource(R.string.txt_voir_plus))
            }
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
    val nextSession = Session(1, false, exercises = listOf(Exercise(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0")))
    Mobile2TP1Theme() {
        NextSessionCard(
            session = nextSession,
            onNextSessionClick = { },
        )
    }
}