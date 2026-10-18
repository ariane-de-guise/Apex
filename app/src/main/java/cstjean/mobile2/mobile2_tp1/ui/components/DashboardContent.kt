package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
 * barre de progression, carte de la prochaine séance (ou message indiquant
 * qu'aucune séance n'est à venir), lien vers la liste des entraînements et
 * bouton de création d'une séance.
 *
 * @param sessions Liste complète des séances.
 * @param nextSession Prochaine séance non complétée à afficher, ou `null`.
 * @param modifier Modificateur appliqué au contenu.
 * @param onNextSessionClick Action à exécuter lors d'un clic sur la prochaine séance.
 * @param onAllExercisesClick Action à exécuter lors d'un clic sur le lien "Tous les entraînements".
 * @param onCreateSessionClick Action à exécuter lors d'un clic sur le bouton "Créer une séance".
 */
@Composable
fun DashboardContent(
    sessions: List<Session>,
    nextSession: Session?,
    modifier: Modifier = Modifier,
    onNextSessionClick: (Session) -> Unit,
    onAllExercisesClick: () -> Unit = {},
    onCreateSessionClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CounterIndicator(
            sessions,
            modifier = modifier.padding(0.dp, 16.dp)
        )
        if (nextSession == null) {
            Text(
                stringResource(R.string.txt_no_upcoming_session),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        } else {
            NextSessionCard(
                session = nextSession,
                onNextSessionClick = onNextSessionClick,
            )
        }
        Row(
            modifier.fillMaxWidth().padding(8.dp)
        ) {
            Button(onClick = onCreateSessionClick,
                modifier.padding(0.dp,0.dp,16.dp,0.dp)
            ) {
                Text(stringResource(R.string.txt_btn_create_session))
            }
            TextButton(onClick = onAllExercisesClick) {
                Text(stringResource(R.string.txt_all_trainings_link))
            }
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
            nextSession = null,
            onNextSessionClick = {}
        )
    }
}