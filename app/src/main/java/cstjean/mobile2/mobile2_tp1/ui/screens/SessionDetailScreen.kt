package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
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
 * seulement celles d'un jeu de données de test limitado).
 *
 * @param idSession Identifiant de la séance à afficher.
 * @param modifier Modificateur appliqué à l'écran.
 * @param viewModel ViewModel fournissant les détails de la séance.
 * @param onBackClick Action à exécuter pour revenir à l'écran précédent.
 * @param onEditClick Action à exécuter pour modifier la séance.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    idSession: Int?,
    modifier: Modifier = Modifier,
    viewModel: SessionDetailsViewModel,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadSession()
    }

    val session = uiState.session
    var completed by rememberSaveable(session?.id) {
        mutableStateOf(session?.completed ?: false)
    }

    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(session?.title.orEmpty()) },
                    actions = {
                        IconButton(onClick = onEditClick) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.txt_edit_content_description)
                            )
                        }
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
                    .verticalScroll(rememberScrollState())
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
        SessionDetailContent(Session(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0", false))
    }
}
