package cstjean.mobile2.mobile2_tp1.ui.screens

import android.hardware.SensorManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.sensors.shakes
import cstjean.mobile2.mobile2_tp1.ui.components.DashboardContent
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Écran du tableau de bord affichant le compteur de séances complétées et
 * la liste de toutes les séances. Secouer l'appareil (ou appuyer sur « Surprenez-moi »)
 * suggère une séance non complétée choisie au hasard.
 *
 * @param modifier Modificateur appliqué à l'écran.
 * @param viewModel ViewModel fournissant les données des séances.
 * @param onSessionClick Action à exécuter lors d'un clic sur une séance.
 * @param onSuggestionClick Action à exécuter pour ouvrir la fiche détaillée de la séance suggérée.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompleteDashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = viewModel(),
    onSessionClick: (Session) -> Unit = { },
    onSuggestionClick: (Session) -> Unit = { }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // On garde l'identifiant (et non la séance) pour survivre à une rotation de l'écran
    var suggestionId by rememberSaveable { mutableStateOf<Int?>(null) }
    var showNoSuggestion by rememberSaveable { mutableStateOf(false) }

    /** Choisit au hasard une séance non complétée, sauf si une suggestion est déjà affichée. */
    fun suggestSession() {
        if (suggestionId != null || showNoSuggestion) return
        val candidates = uiState.sessions.filter { !it.completed }
        if (candidates.isEmpty()) showNoSuggestion = true else suggestionId = candidates.random().id
    }

    // repeatOnLifecycle : l'écoute n'est active que lorsque l'écran est visible (STARTED)
    // et le capteur est désinscrit automatiquement dès qu'il ne l'est plus.
    LaunchedEffect(lifecycleOwner) {
        val sensorManager = context.getSystemService(SensorManager::class.java)
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // Sans accéléromètre, le flux se termine sans erreur : seul le bouton reste utilisable
            sensorManager?.shakes()?.collect { suggestSession() }
        }
    }

    val suggestion = uiState.sessions.firstOrNull { it.id == suggestionId }
    if (suggestion != null) {
        AlertDialog(
            onDismissRequest = { suggestionId = null },
            title = { Text(stringResource(R.string.title_suggestion)) },
            text = { Text(stringResource(R.string.txt_suggestion_message, suggestion.title, stringResource(suggestion.type.labelRes))) },
            confirmButton = {
                TextButton(onClick = {
                    suggestionId = null
                    onSuggestionClick(suggestion)
                }) { Text(stringResource(R.string.txt_btn_view_session)) }
            },
            dismissButton = {
                TextButton(onClick = { suggestionId = null }) {
                    Text(stringResource(R.string.txt_btn_close))
                }
            }
        )
    }
    if (showNoSuggestion) {
        AlertDialog(
            onDismissRequest = { showNoSuggestion = false },
            title = { Text(stringResource(R.string.title_suggestion)) },
            text = { Text(stringResource(R.string.txt_no_suggestion)) },
            confirmButton = {
                TextButton(onClick = { showNoSuggestion = false }) {
                    Text(stringResource(R.string.txt_btn_ok))
                }
            }
        )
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
                // Toujours présent : même suggestion sans secousse (ou sans accéléromètre)
                Button(
                    onClick = { suggestSession() },
                    // Même largeur que les cartes du tableau de bord (marges de 16 dp)
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(stringResource(R.string.txt_btn_surprise_me))
                }
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 16.dp)
                    )
                }
                uiState.error?.let { error ->
                    Text(
                        text = error,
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
                        onSessionClick = onSessionClick,
                        onFavoriteClick = viewModel::toggleFavorite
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
            Session(1, "Course à pied", TypeActivity.COURSE, "À l'extérieur", true, 5, "2.0", false),
            Session(2, "Haltérophilie", TypeActivity.MUSCILATION, "Gym", false, 8, "8.0", true),
            Session(3, "Nage synchronisée", TypeActivity.NATATION, "Piscine", false, 3, "9.0", false),
        )
        DashboardContent(
            sessions = sessions,
            onSessionClick = {},
            onFavoriteClick = {}
        )
    }
}