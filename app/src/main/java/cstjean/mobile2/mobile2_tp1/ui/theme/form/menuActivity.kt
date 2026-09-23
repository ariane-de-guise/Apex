package cstjean.mobile2.mobile2_tp1.ui.theme.form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Label
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuDropDownActivity(
    selectedActivity: TypeActivity,
    onActivitySelected: (TypeActivity) -> Unit
){
    var expanded by remember { mutableStateOf(false) }
    val listActivities : Array<TypeActivity> = TypeActivity.entries.toTypedArray();
    //var selectedActivity : TypeActivity? = null;

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            // Rend le champ cliquable pour ouvrir le menu
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            readOnly = true,
            value = selectedActivity.display,
            onValueChange = {},
            label = { Text("Type d'activité") },
            placeholder = { Text("Sélectionner une activité") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            shape = RoundedCornerShape(10.dp)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            listActivities.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option.display) },
                    onClick = {
                        onActivitySelected(option)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }

}

@Preview
@Composable
fun MenuDropDownActivityPreview(){
    Mobile2TP1Theme() {
        MenuDropDownActivity(
            selectedActivity = TypeActivity.COURSE,
            onActivitySelected = {}
        )
    }
}