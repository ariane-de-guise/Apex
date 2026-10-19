package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Contenu principal du tableau de bord : compteur de séances complétées,
 * carte de la prochaine séance, puis la liste des autres séances qui ne sont
 * pas encore complétées.
 *
 * @param sessions Liste complète des séances.
 * @param onSessionClick Action à exécuter lors d'un clic sur une séance.
 * @param onFavoriteClick Action à exécuter lors d'un clic sur l'icône favori d'une séance.
 * @param modifier Modificateur appliqué au contenu.
 */
@Composable
fun DashboardContent(
    sessions: List<Session>,
    onSessionClick: (Session) -> Unit,
    onFavoriteClick: (Session) -> Unit,
    modifier: Modifier = Modifier
) {
    // Les séances complétées n'apparaissent plus (le compteur les compte toujours)
    val upcomingSessions = sessions.filter { !it.completed }
    val nextSession = upcomingSessions.firstOrNull()

    // Toute la page est une seule LazyColumn pour que tout défile ensemble
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CounterIndicator(
                sessions,
                modifier = Modifier.padding(0.dp, 16.dp)
            )
        }
        item {
            if (nextSession == null) {
                Text(
                    stringResource(R.string.txt_no_upcoming_session),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                NextSessionCard(
                    session = nextSession,
                    onNextSessionClick = onSessionClick,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
        // La prochaine séance est déjà dans la carte : la liste montre les suivantes
        items(upcomingSessions.drop(1), key = { it.id }) { session ->
            SessionListItemCard(
                session = session,
                onClick = onSessionClick,
                onFavoriteClick = onFavoriteClick
            )
        }
    }
}

@Preview(
    name = "Complete home page content"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun CompleteDashboardPreview() {
    Mobile2TP1Theme {
        DashboardContent(
            sessions = listOf(
                Session(1, false, exercises = listOf(Exercise(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0"))),
                Session(2, true, exercises = listOf(Exercise(2, "Haltérophilie", TypeActivity.MUSCILATION, "Gym", false, 8, "8.0"))),
                Session(3, false, exercises = listOf(Exercise(3, "Nage synchronisée", TypeActivity.NATATION, "Piscine", false, 3, "9.0"))),
            ),
            onSessionClick = {},
            onFavoriteClick = {}
        )
    }
}