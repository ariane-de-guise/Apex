package cstjean.mobile2.mobile2_tp1.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.ui.components.BtnSave
import cstjean.mobile2.mobile2_tp1.ui.components.ExerciseSearchBar
import cstjean.mobile2.mobile2_tp1.ui.components.MenuDropDownActivity
import cstjean.mobile2.mobile2_tp1.ui.components.NotificationPermissionDialog
import cstjean.mobile2.mobile2_tp1.ui.components.ScheduledAtField
import cstjean.mobile2.mobile2_tp1.ui.components.SessionExerciseItem
import cstjean.mobile2.mobile2_tp1.ui.components.SliderIntensite
import cstjean.mobile2.mobile2_tp1.viewmodel.ExerciseSearchUiState
import cstjean.mobile2.mobile2_tp1.viewmodel.ExerciseSearchViewModel
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionExerciseUiState
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionExerciseViewModel
import java.time.LocalDateTime

var minCharTitle : Int = 3

/**
 * Écran de création/modification d'une séance.
 *
 * @param viewModel ViewModel permettant de charger et sauvegarder la séance.
 * @param searchViewModel ViewModel de la recherche d'exercices MoveBase.
 * @param isEditing Indique si l'écran modifie une séance existante.
 * @param onSaveSuccess Action à effectuer une fois la séance enregistrée.
 */
@Composable
fun FormScreen(
    viewModel: SessionExerciseViewModel = viewModel(),
    searchViewModel: ExerciseSearchViewModel = viewModel(),
    isEditing: Boolean = false,
    onSaveSuccess: () -> Unit = {}
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState by searchViewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var isNotificationDenied by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        isNotificationDenied = !granted
    }

    // Explication affichée avant la demande de permission du système
    NotificationPermissionDialog(
        show = showPermissionDialog,
        onConfirm = {
            showPermissionDialog = false
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        },
        onDismiss = {
            showPermissionDialog = false
            isNotificationDenied = true
        }
    )

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        FormContent(
            uiState = uiState,
            searchState = searchState,
            isEditing = isEditing,
            onQueryChange = searchViewModel::onQueryChange,
            onSearchClick = searchViewModel::searchExercises,
            onExerciseSelected = { exercise ->
                viewModel.addExercise(exercise)
                searchViewModel.reset()
            },
            onSetsChange = viewModel::updateSets,
            onRepsChange = viewModel::updateReps,
            onLoadChange = viewModel::updateLoad,
            onRemoveExercise = viewModel::removeExercise,
            isNotificationDenied = isNotificationDenied,
            onReminderEnabled = {
                // La permission n'existe qu'à partir d'Android 13
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    showPermissionDialog = true
                }
            },
            onSave = { session -> viewModel.saveSession(session, onSaveSuccess) }
        )
    }
}

/**
 * Formulaire de création/modification d'une séance. En musculation, il
 * permet aussi d'ajouter des exercices MoveBase et de préciser leurs séries,
 * répétitions et charge.
 *
 * @param uiState État du formulaire (séance chargée et exercices ajoutés).
 * @param searchState État de la recherche MoveBase.
 * @param isEditing Indique si le formulaire modifie une séance existante.
 * @param onQueryChange Action à exécuter lorsque le mot-clé de recherche change.
 * @param onSearchClick Action à exécuter pour lancer la recherche.
 * @param onExerciseSelected Action à exécuter lors de la sélection d'un exercice MoveBase.
 * @param onSetsChange Action à exécuter lorsque les séries d'un exercice changent.
 * @param onRepsChange Action à exécuter lorsque les répétitions d'un exercice changent.
 * @param onLoadChange Action à exécuter lorsque la charge d'un exercice change.
 * @param onRemoveExercise Action à exécuter pour retirer un exercice.
 * @param isNotificationDenied Indique si la permission de notification a été refusée.
 * @param onReminderEnabled Action à exécuter lorsque le rappel est activé.
 * @param onSave Action à effectuer avec la séance du formulaire lorsque le bouton est appuyé.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormContent(
    uiState: SessionExerciseUiState,
    searchState: ExerciseSearchUiState,
    isEditing: Boolean,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onExerciseSelected: (Exercise) -> Unit,
    onSetsChange: (Int, String) -> Unit,
    onRepsChange: (Int, String) -> Unit,
    onLoadChange: (Int, String) -> Unit,
    onRemoveExercise: (Int) -> Unit,
    isNotificationDenied: Boolean,
    onReminderEnabled: () -> Unit,
    onSave: (Session) -> Unit
){
    // En modification, les champs sont pré-remplis avec la séance chargée
    val initial = uiState.session

    var newTitle by rememberSaveable { mutableStateOf(initial?.title ?: "") }
    var newExerciseType by rememberSaveable { mutableStateOf(initial?.type ?: TypeActivity.COURSE) }
    var newLocation by rememberSaveable { mutableStateOf(initial?.place ?: "") }
    var newNote by rememberSaveable { mutableStateOf(initial?.note ?: "") }
    var newOutsideField by rememberSaveable { mutableStateOf(initial?.isOutside ?: false) }
    var newIntensity by rememberSaveable { mutableIntStateOf(initial?.intensity ?: 0) }
    var newScheduledAt by rememberSaveable { mutableStateOf(initial?.scheduledAt) }
    var newReminderEnabled by rememberSaveable { mutableStateOf(initial?.isReminderEnabled ?: false) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    val isMusculation = newExerciseType == TypeActivity.MUSCILATION

    // Si le rappel est actif, la date et l'heure sont obligatoires et doivent être dans le futur
    val scheduledAt = newScheduledAt
    val scheduledAtError = when {
        !newReminderEnabled -> null
        scheduledAt == null -> stringResource(R.string.error_scheduled_at_required)
        !scheduledAt.isAfter(LocalDateTime.now()) -> stringResource(R.string.error_scheduled_at_past)
        else -> null
    }

    val isTitleTooShort = newTitle.isNotEmpty() && newTitle.length < minCharTitle
    // Validation en temps réel : l'erreur du lieu s'affiche dès que le champ a été modifié
    var isLocationTouched by rememberSaveable { mutableStateOf(false) }
    val isLocationEmpty = isLocationTouched && newLocation.isBlank()

    // Le bouton reste désactivé tant qu'une règle n'est pas respectée (lieu obligatoire inclus)
    val isFormValide = newTitle.length >= minCharTitle &&
        newLocation.isNotBlank() &&
        (!isMusculation || uiState.areExercisesValid) &&
        scheduledAtError == null

    Surface{
        Scaffold(
            topBar = {
            TopAppBar(
                title = { Text(stringResource(if (isEditing) R.string.title_edit_page else R.string.title_page)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }){ innerPadding ->
                Column(modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                    // Espacement régulier entre tous les champs du formulaire
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text(stringResource(R.string.title_newTrainingTitle)) },
                        placeholder = {Text(stringResource(R.string.txt_newTraining))},
                        isError = isTitleTooShort,
                        supportingText = {
                            if (isTitleTooShort) {
                                Text(
                                    stringResource(R.string.error_title, minCharTitle),
                                    color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    MenuDropDownActivity(
                        selectedActivity = newExerciseType,
                        onActivitySelected = { newExerciseType = it }
                    )

                    OutlinedTextField(
                        value = newLocation,
                        onValueChange = {
                            newLocation = it
                            isLocationTouched = true
                        },
                        label = { Text(stringResource(R.string.title_place)) },
                        placeholder = {Text(stringResource(R.string.txt_place))},
                        isError = isLocationEmpty,
                        supportingText = {
                            if (isLocationEmpty) {
                                Text(
                                    stringResource(R.string.error_place),
                                    color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    //switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.title_outside),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f))

                        Switch(
                            checked = newOutsideField,
                            onCheckedChange = { newOutsideField = it }
                        )
                    }

                    ScheduledAtField(
                        scheduledAt = newScheduledAt,
                        error = scheduledAtError,
                        onScheduledAtChange = { newScheduledAt = it },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.title_reminder),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f))

                        Switch(
                            checked = newReminderEnabled,
                            onCheckedChange = {
                                newReminderEnabled = it
                                if (it) onReminderEnabled()
                            }
                        )
                    }

                    if (newReminderEnabled && isNotificationDenied) {
                        Text(
                            stringResource(R.string.txt_notification_denied),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    SliderIntensite(
                        intensity = newIntensity,
                        onIntensityChange = {newIntensity = it}
                    )

                    OutlinedTextField(
                        value = newNote,
                        onValueChange = { newNote = it },
                        label = { Text(stringResource(R.string.title_note)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 5,
                        maxLines = 8,
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Champs et fonctionnalités propres aux séances de musculation
                    if (isMusculation) {
                        Text(
                            stringResource(R.string.title_exercises),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                        uiState.exercises.forEachIndexed { index, input ->
                            SessionExerciseItem(
                                input = input,
                                onSetsChange = { onSetsChange(index, it) },
                                onRepsChange = { onRepsChange(index, it) },
                                onLoadChange = { onLoadChange(index, it) },
                                onRemoveClick = { onRemoveExercise(index) },
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                        if (showSearch) {
                            ExerciseSearchBar(
                                query = searchState.query,
                                isSearching = searchState.isSearching,
                                error = searchState.error,
                                results = searchState.results,
                                onQueryChange = onQueryChange,
                                onSearchClick = onSearchClick,
                                onExerciseSelected = {
                                    onExerciseSelected(it)
                                    showSearch = false
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            Button(
                                onClick = { showSearch = true },
                                // Même largeur que les champs du formulaire
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(stringResource(R.string.txt_btn_add_exercise))
                            }
                        }
                    }

                    if (uiState.error != null) {
                        Text(
                            text = uiState.error,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    BtnSave(
                        enabled = isFormValide

                    ) {
                        onSave(
                            Session(
                                title = newTitle,
                                type = newExerciseType,
                                place = newLocation,
                                isOutside = newOutsideField,
                                intensity = newIntensity,
                                note = newNote,
                                scheduledAt = newScheduledAt,
                                isReminderEnabled = newReminderEnabled
                            )
                        )
                    }
                }

        }
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun FormScreenPreview(){
    Mobile2TP1Theme() {
        FormContent(
            uiState = SessionExerciseUiState(),
            searchState = ExerciseSearchUiState(),
            isEditing = false,
            onQueryChange = {},
            onSearchClick = {},
            onExerciseSelected = {},
            onSetsChange = { _, _ -> },
            onRepsChange = { _, _ -> },
            onLoadChange = { _, _ -> },
            onRemoveExercise = {},
            isNotificationDenied = false,
            onReminderEnabled = {},
            onSave = {}
        )
    }
}