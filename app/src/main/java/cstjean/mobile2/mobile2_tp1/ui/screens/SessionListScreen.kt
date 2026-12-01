package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.components.SessionFilterChips
import cstjean.mobile2.mobile2_tp1.ui.components.SessionListItemCard
import cstjean.mobile2.mobile2_tp1.ui.components.SessionSearchField
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionListUiState
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionListViewModel

/**
 * Écran affichant la liste des séances avec un champ de recherche et des
 * puces de filtre (favoris, type d'activité).
 *
 * @param modifier Modificateur appliqué à l'écran.
 * @param viewModel ViewModel fournissant les données des séances.
 * @param onSessionClick Action à exécuter lors d'un clic sur une séance.
 * @param onCreateSessionClick Action à exécuter lors d'un clic sur le bouton de création.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionListScreen(
    modifier: Modifier = Modifier,
    viewModel: SessionListViewModel = viewModel(),
    onSessionClick: (Session) -> Unit = {},
    onCreateSessionClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.txt_title_session_list)) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = onCreateSessionClick) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(
                            R.string.txt_fab_create_session_content_description
                        )
                    )
                }
            }
        ) { innerPadding ->
            SessionListContent(
                uiState = uiState,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onFavoritesOnlyChange = viewModel::onFavoritesOnlyChange,
                onTypeSelected = viewModel::onTypeSelected,
                onSessionClick = onSessionClick,
                onFavoriteClick = viewModel::toggleFavorite,
                modifier = modifier.padding(innerPadding)
            )
        }
    }
}

/**
 * Contenu de l'écran de liste des séances : champ de recherche, puces de
 * filtre et liste des séances filtrées.
 *
 * @param uiState État courant de l'écran.
 * @param onSearchQueryChange Action à exécuter lorsque le texte de recherche change.
 * @param onFavoritesOnlyChange Action à exécuter lorsque le filtre "Favoris" change.
 * @param onTypeSelected Action à exécuter lors de la sélection d'un type d'activité.
 * @param onSessionClick Action à exécuter lors d'un clic sur une séance.
 * @param onFavoriteClick Action à exécuter lors d'un clic sur l'icône favori d'une séance.
 * @param modifier Modificateur appliqué au contenu.
 */
@Composable
private fun SessionListContent(
    uiState: SessionListUiState,
    onSearchQueryChange: (String) -> Unit,
    onFavoritesOnlyChange: (Boolean) -> Unit,
    onTypeSelected: (TypeActivity?) -> Unit,
    onSessionClick: (Session) -> Unit,
    onFavoriteClick: (Session) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SessionSearchField(
            query = uiState.searchQuery,
            onQueryChange = onSearchQueryChange
        )
        SessionFilterChips(
            favoritesOnly = uiState.favoritesOnly,
            onFavoritesOnlyChange = onFavoritesOnlyChange,
            selectedType = uiState.selectedType,
            onTypeSelected = onTypeSelected
        )
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
        if (uiState.error != null) {
            Text(text = uiState.error)
        }
        if (!uiState.isLoading) {
            if (uiState.filteredSessions.isEmpty()) {
                Text(text = stringResource(R.string.txt_no_session_found))
            } else {
                val sessionCount = uiState.filteredSessions.count()
                Text(
                    text = pluralStringResource(R.plurals.txt_sessions_displayed_count, sessionCount, sessionCount),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            LazyColumn(
                contentPadding = PaddingValues(bottom = 70.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.filteredSessions, key = { it.id }) { session ->
                    SessionListItemCard(
                        session = session,
                        onClick = onSessionClick,
                        onFavoriteClick = onFavoriteClick
                    )
                }
            }
        }
    }
}

@Preview(
    name = "Session list and search"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun SessionListScreenPreview() {
    Mobile2TP1Theme {
        SessionListContent(
            uiState = SessionListUiState(
                sessions = listOf(
                    Session(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0", false),
                    Session(2, "Haltérophilie", TypeActivity.MUSCILATION, "Gym", false, 8, "8.0", true),
                    Session(3, "Nage synchronisée", TypeActivity.NATATION, "Piscine", false, 3, "9.0", false),
                )
            ),
            onSearchQueryChange = {},
            onFavoritesOnlyChange = {},
            onTypeSelected = {},
            onSessionClick = {},
            onFavoriteClick = {}
        )
    }
}
