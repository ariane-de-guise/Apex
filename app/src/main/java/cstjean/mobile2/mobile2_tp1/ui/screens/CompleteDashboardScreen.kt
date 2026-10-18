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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.components.DashboardContent
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Écran du tableau de bord affichant un résumé des séances (compteur,
 * progression) ainsi que la prochaine séance à effectuer.
 *
 * @param modifier Modificateur appliqué à l'écran.
 * @param viewModel ViewModel fournissant les données des séances.
 * @param onNextSessionClick Action à exécuter lors d'un clic sur la prochaine séance.
 * @param onAllExercisesClick Action à exécuter lors d'un clic sur le lien "Tous les entraînements".
 * @param onCreateSessionClick Action à exécuter lors d'un clic sur le bouton "Créer une séance".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteDashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = viewModel(),
    onNextSessionClick: (Session) -> Unit = { },
    onAllExercisesClick: () -> Unit = {},
    onCreateSessionClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.txt_title_dashboard)) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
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
                if (!uiState.isLoading && uiState.error == null && uiState.sessions.isEmpty()) {
                    Text(
                        stringResource(R.string.txt_no_session),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 16.dp)
                    )
                }
                if (!uiState.isLoading && uiState.sessions.isNotEmpty()) {
                    DashboardContent(
                        sessions = uiState.sessions,
                        nextSession = uiState.nextSession,
                        onNextSessionClick = onNextSessionClick,
                        onAllExercisesClick = onAllExercisesClick,
                        onCreateSessionClick = onCreateSessionClick
                    )
                }
            }
        }
    }
}

@Preview(
    name = "Complete home page"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun CompleteDashboardPreview() {
    Mobile2TP1Theme() {
        val sessions = listOf(
            Session(1, false, exercises = listOf(Exercise(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0"))),
            Session(2, true, exercises = listOf(Exercise(2, "Haltérophilie", TypeActivity.MUSCILATION, "Gym", false, 8, "8.0"))),
            Session(3, false, exercises = listOf(Exercise(3, "Nage synchronisée", TypeActivity.NATATION, "Piscine", false, 3, "9.0"))),
        )
        DashboardContent(
            sessions = sessions,
            nextSession = sessions.first(),
            onNextSessionClick = {}
        )
    }
}