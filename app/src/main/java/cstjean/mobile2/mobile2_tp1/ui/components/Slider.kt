package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import kotlin.math.roundToInt

/**
 * Curseur pour choisir l'intensité de la séance (de 0 à 10), avec la valeur choisie affichée.
 *
 * @param intensity Choix de l'intensité.
 * @param onIntensityChange Action à exécuter lorsque le curseur de l'intensité change.
 */
@Composable
fun IntensitySlider(
    intensity: Int,
    onIntensityChange: (Int) -> Unit,
){
    Column(modifier = Modifier.fillMaxWidth()) {
        // Libellé à gauche, valeur à droite
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.txt_intensity),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.txt_intensity_value, intensity),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Slider(
            value = intensity.toFloat(),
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
    }
}

@Preview(name = "Slider")
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun IntensitySliderPreview(){
    Mobile2TP1Theme{
        IntensitySlider(
            intensity = 3,
            onIntensityChange = {})
    }
}


