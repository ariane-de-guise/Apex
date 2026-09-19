package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.ui.components.CounterIndicator
import cstjean.mobile2.mobile2_tp1.ui.components.NextSessionCard
import cstjean.mobile2.mobile2_tp1.ui.components.ProgressIndicator
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionUiState
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

@Composable
fun CompleteDashboardScreen(
    viewModel: SessionViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SessionViewModel()
            }
        }
    ),
    onNextSessionClick: (Session) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CounterIndicator(uiState.sessions)
    ProgressIndicator(uiState.sessions)
    DashboardContent(onNextSessionClick = onNextSessionClick, uiState = uiState)
}

@Composable
fun DashboardContent(uiState: SessionUiState, onNextSessionClick: (Session) -> Unit) {
    when {
        uiState.isLoading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
        }

        uiState.error != null -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Erreur: ${uiState.error}")
            }
        }

        uiState.nextSession == null -> {
            Text(
                "Aucune scéance à venir",
                style = MaterialTheme.typography.titleMedium
            )
        }

        else -> {
            SessionList(uiState.sessions, onNextSessionClick)
        }
    }
}

@Composable
fun SessionList(
    sessions: List<Session>,
    onNextSessionClick: (Session) -> Unit
) {
    Surface {
        LazyColumn(
            contentPadding = PaddingValues(top = 45.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            items(sessions) { session ->
                NextSessionCard(
                    session.training.title,
                    session.training.type.toString(),
                    session.training.place,
                    session.training.intensity.toString(),
                    onNextSessionClick = { onNextSessionClick(session) })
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
        CompleteDashboardScreen { }
    }
}