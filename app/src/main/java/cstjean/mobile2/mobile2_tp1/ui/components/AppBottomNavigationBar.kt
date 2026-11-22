package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/** Destinations accessibles depuis la barre de navigation inférieure. */
enum class BottomNavDestination {
    LIST, DASHBOARD, CREATE, SETTINGS
}

/**
 * Barre de navigation inférieure partagée par l'application, permettant
 * d'accéder à la liste des entraînements, au tableau de bord et (à terme) à
 * la création d'une séance.
 *
 * @param selected Destination actuellement sélectionnée, ou `null` si aucune
 * des trois onglets ne correspond à l'écran affiché.
 * @param onListClick Action à exécuter lors d'un clic sur l'onglet "Entraînements".
 * @param onDashboardClick Action à exécuter lors d'un clic sur l'onglet "Accueil".
 * @param onCreateClick Action à exécuter lors d'un clic sur l'onglet "Créer".
 * @param modifier Modificateur appliqué à la barre de navigation.
 */
@Composable
fun AppBottomNavigationBar(
    selected: BottomNavDestination?,
    onListClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onCreateClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        NavigationBarItem(
            selected = selected == BottomNavDestination.LIST,
            onClick = onListClick,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.txt_bottom_nav_list)) }
        )
        NavigationBarItem(
            selected = selected == BottomNavDestination.DASHBOARD,
            onClick = onDashboardClick,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.txt_bottom_nav_dashboard)) }
        )
        NavigationBarItem(
            selected = selected == BottomNavDestination.CREATE,
            onClick = onCreateClick,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.txt_bottom_nav_create)) }
        )
        NavigationBarItem(
            selected = selected == BottomNavDestination.SETTINGS,
            onClick = onSettingsClick,
            icon = {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.param_nav_bar)) }
        )
    }
}

@Preview(
    name = "Bottom navigation bar"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun AppBottomNavigationBarPreview() {
    Mobile2TP1Theme {
        AppBottomNavigationBar(
            selected = BottomNavDestination.DASHBOARD,
            onListClick = {},
            onDashboardClick = {},
            onCreateClick = {},
            onSettingsClick = {}
        )
    }
}
