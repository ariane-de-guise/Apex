package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.repository.FakeSessionData
import cstjean.mobile2.mobile2_tp1.ui.components.ActionButton
import cstjean.mobile2.mobile2_tp1.ui.components.CounterIndicator
import cstjean.mobile2.mobile2_tp1.ui.components.DashboardContent
import cstjean.mobile2.mobile2_tp1.ui.components.NextSessionCard
import cstjean.mobile2.mobile2_tp1.ui.components.ProgressIndicator
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionUiState
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.ui.theme.details.CompletionSwitch
import cstjean.mobile2.mobile2_tp1.ui.theme.details.DeleteTrainingAction
import cstjean.mobile2.mobile2_tp1.ui.theme.details.TrainingDetailContent
import cstjean.mobile2.mobile2_tp1.ui.theme.details.deleteSessionFromViewModel
import cstjean.mobile2.mobile2_tp1.ui.theme.details.updateCompletionInViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteDashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = viewModel(),
    onNextSessionClick: (Session) -> Unit = { }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
            Column(modifier = Modifier.padding(innerPadding)) {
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
                if (uiState.sessions.isNotEmpty()) {
                    DashboardContent(
                        sessions = uiState.sessions,
                        nextSession = uiState.nextSession,
                        onNextSessionClick = onNextSessionClick
                    )
                }
            }
        }
    }
}

@Preview(
    name = "Page d'accueil complète"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun CompleteDashboardPreview() {
    Mobile2TP1Theme() {
        CompleteDashboardScreen()
    }
}