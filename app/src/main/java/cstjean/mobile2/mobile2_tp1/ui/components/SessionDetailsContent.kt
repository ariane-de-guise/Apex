package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.Training
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Ligne réutilisable "label + valeur", utilisée pour afficher les différents
 * champs d'une séance sur la fiche détaillée.
 *
 * @param label Libellé du champ.
 * @param value Valeur du champ.
 * @param modifier Modificateur appliqué à la ligne.
 */
@Composable
fun DetailField(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            ) {
                append(label)
            }
            append(value)
        },
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier.padding(vertical = 4.dp)
    )
}

/**
 * Affiche l'intégralité des champs d'une séance : titre, type d'activité,
 * lieu (avec la mention Extérieur/Intérieur), niveau d'intensité (sur 10)
 * et notes/consignes.
 *
 * @param session Séance dont les détails sont affichés.
 * @param modifier Modificateur appliqué au contenu.
 */
@Composable
fun SessionDetailContent(session: Session, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = session.training.title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        DetailField(stringResource(R.string.txt_type_card), session.training.type.toString())
        DetailField(
            stringResource(R.string.txt_place_card),
            session.training.place + " (" +
                    stringResource(if (session.training.isOutside) R.string.txt_outside else R.string.txt_inside) +
                    ")"
        )
        DetailField(
            stringResource(R.string.txt_intensity_card),
            stringResource(R.string.txt_intensity_value, session.training.intensity)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = stringResource(R.string.txt_notes_label),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = session.training.note,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Preview(
    name = "Details of a training session"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun SessionDetailContentPreview() {
    Mobile2TP1Theme {
        SessionDetailContent(
            Session(1,
                Training(
                    1,
                    "Course à pied",
                    TypeActivity.COURSE,
                    "Parc",
                    true,
                    7,
                    "Bien s'échauffer avant de partir."
                ),
                false
            )
        )
    }
}