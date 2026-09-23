package cstjean.mobile2.mobile2_tp1.ui.theme.form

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
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cstjean.mobile2.mobile2_tp1.data.Training
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

var minCharTitle : Int = 3
@Composable
fun FormScreen(){

    var newTitle : String = "";
    var newTrainingType : TypeActivity = TypeActivity.COURSE
    var newLocation : String = ""
    var newNote : String = ""
    var newOutsideField : Boolean = false
    var newIntensity : Int = 0
    val isTitleTooShort = newTitle.isNotEmpty() && newTitle.length < minCharTitle
    val isNoteEmpty = newNote.isNotEmpty()

    val isFormValide = isTitleTooShort && isNoteEmpty


    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,

    ) {
        Text("Nouvel entrainement",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(0.dp, 40.dp))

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

        MenuDropDownActivity()

        OutlinedTextField(
            value = newLocation,
            onValueChange = { newLocation = it },
            label = { Text("Lieu") },
            placeholder = {Text("30, Bd du Séminaire N, St-Jean-sur-Richelieu")},
            isError = isNoteEmpty,
            supportingText = {
                if (isNoteEmpty) {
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

        SliderIntensite()

        OutlinedTextField(
            value = newNote,
            onValueChange = { newNote = it },
            label = { Text("Notes/Consignes") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(10.dp)
        )

        BtnSave(
            enabled = isFormValide

        ){
            Training(newTitle, newTrainingType, newLocation,newOutsideField, newIntensity, newNote )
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