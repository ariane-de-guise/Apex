package cstjean.mobile2.mobile2_tp1.ui.theme.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.ui.theme.dashboard.FakeSessions.fullSessions

/**
 * Assemblage de la fiche détaillée à partir des composants ci-dessus
 * (titre + icône de suppression dans la barre supérieure, détails de la
 * séance, commutateur de complétion). Cet écran ne fait qu'exposer des
 * callbacks : la récupération de la séance via son identifiant, l'appel au
 * ViewModel et la navigation seront branchés dans MainActivity par la suite.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteTrainingDetail(session: Session) {
    var completed by remember { mutableStateOf(session.completed) }

    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(session.training.title) },
                    actions = {
                        DeleteTrainingAction(onDelete = { deleteSessionFromViewModel() })
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                TrainingDetailContent(session.training)
                CompletionSwitch(
                    completed = completed,
                    onCompletedChange = {
                        completed = it
                        updateCompletionInViewModel(session, it)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

fun updateCompletionInViewModel(session: Session, completed: Boolean) {
    // à brancher sur le ViewModel : mise à jour du statut de la séance,
    // répercutée automatiquement sur le tableau de bord
}

@Preview(
    name = "Fiche détaillée complète d'une séance"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun CompleteTrainingDetailPreview() {
    Mobile2TP1Theme {
        CompleteTrainingDetail(fullSessions.first())
    }
}