package cstjean.mobile2.mobile2_tp1.ui.theme.form

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import kotlin.math.roundToInt

@Composable
fun SliderIntensite(
    intensity: Int,
    onIntensityChange: (Int) -> Unit,
){
    var sliderPosition by remember { mutableIntStateOf(0) }
    Column (){
        Text(text = "Intensité")
        Slider(
            value = sliderPosition.toFloat(),
            onValueChange = { floatValue ->
                onIntensityChange(floatValue.roundToInt())
            },
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.secondary,
                activeTrackColor = MaterialTheme.colorScheme.secondary,
                inactiveTrackColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
            steps = 9,
            valueRange = 0f..10f
        )
        Text(text = intensity.toString())
    }
}

@Preview(name = "Slider")
@Composable
fun SliderIntensitePreview(){
    Mobile2TP1Theme{
        SliderIntensite(
            intensity = 3,
            onIntensityChange = {})
    }
}


