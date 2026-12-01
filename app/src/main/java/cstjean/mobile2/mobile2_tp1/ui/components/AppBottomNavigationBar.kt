package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/** Espacement horizontal entre les onglets de la NavigationBar Material 3. */
private val TAB_SPACING = 8.dp

/**
 * Calcule une taille de police commune à tous les libellés de la barre : la plus
 * grande taille (sans dépasser celle du thème et de la police de l'appareil) pour
 * laquelle chaque libellé tient sur une ligne dans la largeur d'un onglet.
 * Ainsi, avec une police agrandie, tous les mots ont la même grosseur et aucun
 * n'est coupé.
 *
 * @param labels Libellés des onglets.
 * @param tabWidth Largeur disponible pour un onglet.
 * @return La taille de police à appliquer à tous les libellés.
 */
@Composable
private fun rememberCommonFontSize(labels: List<String>, tabWidth: Dp): TextUnit {
    val style = MaterialTheme.typography.labelMedium
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(labels, tabWidth, style, density) {
        val maxWidthPx = with(density) { tabWidth.roundToPx() }
        var size = style.fontSize.value
        while (size > MIN_FONT_SIZE_SP &&
            labels.any { label ->
                measurer.measure(
                    text = label,
                    style = style.copy(fontSize = size.sp),
                    maxLines = 1,
                    softWrap = false
                ).size.width > maxWidthPx
            }
        ) {
            size -= FONT_SIZE_STEP_SP
        }
        size.sp
    }
}

/** Taille de police minimale des libellés, en sp. */
private const val MIN_FONT_SIZE_SP = 6f

/** Pas de réduction de la taille de police, en sp. */
private const val FONT_SIZE_STEP_SP = 0.5f

/**
 * Libellé d'un onglet sur une seule ligne, à la taille commune calculée.
 *
 * @param text Libellé à afficher.
 * @param fontSize Taille commune à tous les libellés.
 */
@Composable
private fun NavLabel(text: String, fontSize: TextUnit) {
    Text(
        text = text,
        fontSize = fontSize,
        maxLines = 1,
        softWrap = false
    )
}

/** Destinations accessibles depuis la barre de navigation inférieure. */
enum class BottomNavDestination {
    LIST, DASHBOARD, CREATE, SETTINGS
}

/**
 * Barre de navigation inférieure partagée par l'application, permettant
 * d'accéder à la liste des entraînements, au tableau de bord, à la création
 * d'une séance et aux paramètres.
 *
 * @param selected Destination actuellement sélectionnée, ou `null` si aucun
 * des quatre onglets ne correspond à l'écran affiché.
 * @param onListClick Action à exécuter lors d'un clic sur l'onglet "Entraînements".
 * @param onDashboardClick Action à exécuter lors d'un clic sur l'onglet "Accueil".
 * @param onCreateClick Action à exécuter lors d'un clic sur l'onglet "Créer".
 * @param onSettingsClick Action à exécuter lors d'un clic sur l'onglet "Paramètres".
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
    val listLabel = stringResource(R.string.txt_bottom_nav_list)
    val dashboardLabel = stringResource(R.string.txt_bottom_nav_dashboard)
    val createLabel = stringResource(R.string.txt_bottom_nav_create)
    val settingsLabel = stringResource(R.string.txt_bottom_nav_settings)

    BoxWithConstraints(modifier = modifier) {
        val tabWidth = (maxWidth - TAB_SPACING * 3) / 4
        val commonFontSize = rememberCommonFontSize(
            listOf(listLabel, dashboardLabel, createLabel, settingsLabel),
            tabWidth
        )
        NavigationBar {
            NavigationBarItem(
                selected = selected == BottomNavDestination.LIST,
                onClick = onListClick,
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.List,
                        contentDescription = null
                    )
                },
                label = { NavLabel(listLabel, commonFontSize) }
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
                label = { NavLabel(dashboardLabel, commonFontSize) }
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
                label = { NavLabel(createLabel, commonFontSize) }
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
                label = { NavLabel(settingsLabel, commonFontSize) }
            )
        }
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
