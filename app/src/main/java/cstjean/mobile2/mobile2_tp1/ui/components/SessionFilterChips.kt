package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Rangée de puces de filtre pour la liste des séances : puce "Favoris" et une
 * puce par type d'activité (en plus de la puce "Tous").
 *
 * @param favoritesOnly Indique si le filtre "Favoris" est activé.
 * @param onFavoritesOnlyChange Action à exécuter lorsque le filtre "Favoris" change.
 * @param selectedType Type d'activité sélectionné, ou `null` pour "Tous".
 * @param onTypeSelected Action à exécuter lors de la sélection d'un type d'activité.
 * @param modifier Modificateur appliqué à la rangée de puces.
 */
@Composable
fun SessionFilterChips(
    favoritesOnly: Boolean,
    onFavoritesOnlyChange: (Boolean) -> Unit,
    selectedType: TypeActivity?,
    onTypeSelected: (TypeActivity?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = favoritesOnly,
            onClick = { onFavoritesOnlyChange(!favoritesOnly) },
            label = { Text(stringResource(R.string.txt_filter_favorites)) }
        )
        FilterChip(
            selected = selectedType == null,
            onClick = { onTypeSelected(null) },
            label = { Text(stringResource(R.string.txt_filter_all)) }
        )
        TypeActivity.entries.forEach { type ->
            FilterChip(
                selected = selectedType == type,
                onClick = { onTypeSelected(type) },
                label = { Text(stringResource(type.labelRes)) }
            )
        }
    }
}

@Preview(
    name = "Session filter chips"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun SessionFilterChipsPreview() {
    Mobile2TP1Theme {
        SessionFilterChips(
            favoritesOnly = false,
            onFavoritesOnlyChange = {},
            selectedType = null,
            onTypeSelected = {}
        )
    }
}
