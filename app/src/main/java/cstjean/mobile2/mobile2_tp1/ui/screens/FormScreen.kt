package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Training
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.ui.theme.form.BtnSave
import cstjean.mobile2.mobile2_tp1.ui.theme.form.MenuDropDownActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.form.SliderIntensite
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionTrainingViewModel
import cstjean.mobile2.mobile2_tp1.viewmodel.SessionViewModel

var minCharTitle : Int = 3
var compteurID : Int = 0

fun CreateId(): Int {
    return compteurID++
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    viewModel: SessionTrainingViewModel = viewModel()
){

    var newTitle by remember { mutableStateOf("") }
    var newTrainingType by remember { mutableStateOf(TypeActivity.COURSE) }
    var newLocation by remember { mutableStateOf("") }
    var newNote by remember { mutableStateOf("") }
    var newOutsideField by remember { mutableStateOf(false) }
    var newIntensity by remember { mutableIntStateOf(0) }

    val isTitleTooShort = newTitle.isNotEmpty() && newTitle.length < minCharTitle
    val isLocationEmpty = newLocation.isEmpty()

    val isFormValide = newTitle.length >= minCharTitle && newLocation.isNotEmpty()

    Surface{
        Scaffold(
            topBar = {
            TopAppBar(
                title = { Text("Nouvel entrainement") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }){ innerPadding ->
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding)
                    .padding(16.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Nouvel entrainement") },
                        placeholder = {Text("Nouvel entrainement")},
                        isError = isTitleTooShort,
                        supportingText = {
                            if (isTitleTooShort) {
                                Text("*Le titre doit contenir au moins $minCharTitle caractères.",
                                    color = Color.Red)
                            }
                        },
                        shape = RoundedCornerShape(10.dp)
                    )

                    MenuDropDownActivity(
                        selectedActivity = newTrainingType,
                        onActivitySelected = { newTrainingType = it }
                    )

                    OutlinedTextField(
                        value = newLocation,
                        onValueChange = { newLocation = it },
                        label = { Text("Lieu") },
                        placeholder = {Text("30, Bd du Séminaire N, St-Jean-sur-Richelieu")},
                        isError = isLocationEmpty,
                        supportingText = {
                            if (isLocationEmpty) {
                                Text("*Le lieu est obligatoire.",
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
                        horizontalArrangement = Arrangement.SpaceBetween, // Pushes text to left, switch to right
                        verticalAlignment = Alignment.CenterVertically    // Centers them vertically alignment-wise
                    ) {
                        Text("Activité extérieure",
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
                        label = { Text("Notes/Consignes") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 5,
                        maxLines = 8,
                        shape = RoundedCornerShape(10.dp)
                    )

                    BtnSave(
                        enabled = isFormValide

                    ) {
                        val trainingCreated = Training(
                            CreateId(),
                            newTitle,
                            newTrainingType,
                            newLocation,
                            newOutsideField,
                            newIntensity,
                            newNote
                        )
                        println("Successfully created: $trainingCreated")
                        viewModel.addTraining(trainingCreated)

                        newTitle = ""
                        newLocation = ""
                        newNote = ""
                        newOutsideField = false
                        newIntensity = 0
                        newTrainingType = TypeActivity.COURSE

                    }
                }

        }
    }
}

@Preview
@Composable
fun FormScreenPreview(){
    Mobile2TP1Theme() {
        FormScreen()
    }
}