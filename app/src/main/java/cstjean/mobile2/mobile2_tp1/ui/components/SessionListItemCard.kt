package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Carte représentant une séance dans la liste : titre, type d'activité, lieu
 * et icône favori. Le clic sur l'icône favori est indépendant du clic sur le
 * reste de la carte (qui déclenche la navigation vers la fiche détaillée).
 *
 * @param session Séance à afficher.
 * @param onClick Action à exécuter lors d'un clic sur la carte (hors icône favori).
 * @param onFavoriteClick Action à exécuter lors d'un clic sur l'icône favori.
 * @param modifier Modificateur appliqué à la carte.
 */
@Composable
fun SessionListItemCard(
    session: Session,
    onClick: (Session) -> Unit,
    onFavoriteClick: (Session) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = { onClick(session) },
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(text = stringResource(session.type.labelRes))
                Text(text = session.place)
            }
            IconButton(onClick = { onFavoriteClick(session) }) {
                Icon(
                    imageVector = if (session.isFavorite) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Filled.FavoriteBorder
                    },
                    // Une icône qui agit : on décrit l'ACTION
                    contentDescription = stringResource(
                        if (session.isFavorite) {
                            R.string.txt_remove_favorite_content_description
                        } else {
                            R.string.txt_add_favorite_content_description
                        }
                    ),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(
    name = "Session card in the list"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun SessionListItemCardPreview() {
    Mobile2TP1Theme {
        SessionListItemCard(
            session = Session(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0", false),
            onClick = {},
            onFavoriteClick = {}
        )
    }
}
