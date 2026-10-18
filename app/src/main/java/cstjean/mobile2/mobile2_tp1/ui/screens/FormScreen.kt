package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.ui.components.BtnSave
import cstjean.mobile2.mobile2_tp1.ui.components.MenuDropDownActivity
import cstjean.mobile2.mobile2_tp1.ui.components.SliderIntensite
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionExerciseViewModel

var minCharTitle : Int = 3

/**
 * Écran de création d'un nouvel exercice.
 *
 * @param viewModel ViewModel permet d'ajouter le nouvel exercice.
 * @param onSaveSuccess Action a effectuer lorsque le bouton est appuyer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    viewModel: SessionExerciseViewModel = viewModel(),
    onSaveSuccess: () -> Unit = {}
){
    FormContent(
        onSave = { exercise ->
            viewModel.addSession(exercise)
            onSaveSuccess()
        }
    )
}

/**
 * Formulaire de création d'un nouvel exercice.
 *
 * @param onSave Action à effectuer avec l'exercice créé lorsque le bouton est appuyé.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormContent(
    onSave: (Exercise) -> Unit
){

    var newTitle by rememberSaveable { mutableStateOf("") }
    var newExerciseType by rememberSaveable { mutableStateOf(TypeActivity.COURSE) }
    var newLocation by rememberSaveable { mutableStateOf("") }
    var newNote by rememberSaveable { mutableStateOf("") }
    var newOutsideField by rememberSaveable { mutableStateOf(false) }
    var newIntensity by rememberSaveable { mutableIntStateOf(0) }

    val isTitleTooShort = newTitle.isNotEmpty() && newTitle.length < minCharTitle
    val isLocationEmpty = newLocation.isEmpty()

    val isFormValide = newTitle.length >= minCharTitle && newLocation.isNotEmpty()

    Surface{
        Scaffold(
            topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_page)) },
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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)) {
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
                                    color = Color.Red)
                            }
                        },
                        shape = RoundedCornerShape(10.dp)
                    )

                    MenuDropDownActivity(
                        selectedActivity = newExerciseType,
                        onActivitySelected = { newExerciseType = it }
                    )

                    OutlinedTextField(
                        value = newLocation,
                        onValueChange = { newLocation = it },
                        label = { Text(stringResource(R.string.title_place)) },
                        placeholder = {Text(stringResource(R.string.txt_place))},
                        isError = isLocationEmpty,
                        supportingText = {
                            if (isLocationEmpty) {
                                Text(
                                    stringResource(R.string.error_place),
                                    color = Color.Red)
                            }
                        },
                        shape = RoundedCornerShape(10.dp)
                    )

                    //switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.title_outside),
                            fontSize = 20.sp)

                        Switch(
                            checked = newOutsideField,
                            onCheckedChange = { newOutsideField = it }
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

                    BtnSave(
                        enabled = isFormValide

                    ) {
                        val exerciseCreated = Exercise(
                            0,
                            newTitle,
                            newExerciseType,
                            newLocation,
                            newOutsideField,
                            newIntensity,
                            newNote
                        )
                        println("Successfully created: $exerciseCreated")
                        onSave(exerciseCreated)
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
        FormContent(onSave = {})
    }
}