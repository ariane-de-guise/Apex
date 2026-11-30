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
private val ESPACEMENT_ONGLETS = 8.dp

/**
 * Calcule une taille de police commune à tous les libellés de la barre : la plus
 * grande taille (sans dépasser celle du thème et de la police de l'appareil) pour
 * laquelle chaque libellé tient sur une ligne dans la largeur d'un onglet.
 * Ainsi, avec une police agrandie, tous les mots ont la même grosseur et aucun
 * n'est coupé.
 *
 * @param libelles Libellés des onglets.
 * @param largeurOnglet Largeur disponible pour un onglet.
 * @return La taille de police à appliquer à tous les libellés.
 */
@Composable
private fun rememberTailleCommune(libelles: List<String>, largeurOnglet: Dp): TextUnit {
    val style = MaterialTheme.typography.labelMedium
    val mesureur = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(libelles, largeurOnglet, style, density) {
        val largeurMax = with(density) { largeurOnglet.roundToPx() }
        var taille = style.fontSize.value
        while (taille > TAILLE_MIN_SP &&
            libelles.any { libelle ->
                mesureur.measure(
                    text = libelle,
                    style = style.copy(fontSize = taille.sp),
                    maxLines = 1,
                    softWrap = false
                ).size.width > largeurMax
            }
        ) {
            taille -= PAS_SP
        }
        taille.sp
    }
}

private const val TAILLE_MIN_SP = 6f
private const val PAS_SP = 0.5f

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
    val libelleListe = stringResource(R.string.txt_bottom_nav_list)
    val libelleAccueil = stringResource(R.string.txt_bottom_nav_dashboard)
    val libelleCreer = stringResource(R.string.txt_bottom_nav_create)
    val libelleParametres = stringResource(R.string.param_nav_bar)

    BoxWithConstraints(modifier = modifier) {
        val largeurOnglet = (maxWidth - ESPACEMENT_ONGLETS * 3) / 4
        val tailleCommune = rememberTailleCommune(
            listOf(libelleListe, libelleAccueil, libelleCreer, libelleParametres),
            largeurOnglet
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
                label = { NavLabel(libelleListe, tailleCommune) }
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
                label = { NavLabel(libelleAccueil, tailleCommune) }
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
                label = { NavLabel(libelleCreer, tailleCommune) }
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
                label = { NavLabel(libelleParametres, tailleCommune) }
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
