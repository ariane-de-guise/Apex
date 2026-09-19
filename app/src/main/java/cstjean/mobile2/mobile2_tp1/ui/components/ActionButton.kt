package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

@Composable
fun ActionButton(onActionClick: () -> Unit) {
    Button(
        onClick = onActionClick,
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Text(stringResource(R.string.txt_btn_create_session))
    }
}

@Preview(
    name = "Bouton de création de séance"
)

@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)

@Composable
fun ActionButtonPreview() {
    Mobile2TP1Theme() {
        ActionButton(onActionClick = { System.out.println("I love sport!") });
    }
}