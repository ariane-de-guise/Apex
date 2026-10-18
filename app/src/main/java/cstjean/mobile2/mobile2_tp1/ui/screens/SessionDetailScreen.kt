package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cstjean.mobile2.mobile2_tp1.ui.components.CompletionSwitch
import cstjean.mobile2.mobile2_tp1.ui.components.DeleteSessionAction
import cstjean.mobile2.mobile2_tp1.ui.components.SessionDetailContent
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionDetailsViewModel

/**
 * Assemble la fiche détaillée à partir des composants ci-dessus (titre +
 * icône de suppression dans la barre supérieure, détails de la séance,
 * commutateur de complétion). La séance est chargée par
 * [SessionDetailsViewModel] à partir de l'identifiant reçu via la
 * navigation, ce qui permet de retrouver n'importe quelle séance (pas
 * seulement celles d'un jeu de données de test limité).
 *
 * @param idSession Identifiant de la séance à afficher.
 * @param modifier Modificateur appliqué à l'écran.
 * @param viewModel ViewModel fournissant les détails de la séance.
 * @param onBackClick Action à exécuter pour revenir à l'écran précédent.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    idSession: Int?,
    modifier: Modifier = Modifier,
    viewModel: SessionDetailsViewModel = viewModel(
        factory = viewModelFactory {
            initializer { SessionDetailsViewModel(idSession = idSession ?: 0) }
        }
    ),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val session = uiState.session
    var completed by rememberSaveable(session?.id) {
        mutableStateOf(session?.completed ?: false)
    }

    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(session?.training?.title.orEmpty()) },
                    actions = {
                        DeleteSessionAction(
                            onDelete = {
                                viewModel.deleteSession()
                                onBackClick()
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 16.dp)
                    )
                }
                if (uiState.error != null) {
                    Text(
                        text = uiState.error!!,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 16.dp)
                    )
                }
                if (session != null) {
                    SessionDetailContent(session)
                    CompletionSwitch(
                        completed = completed,
                        onCompletedChange = {
                            completed = it
                            viewModel.updateCompletion(it)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Preview(
    name = "Complete session detail screen"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun SessionDetailScreenPreview() {
    Mobile2TP1Theme {
        SessionDetailScreen(idSession = 1)
    }
}