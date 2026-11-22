package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R

@Composable
fun BtnLock(
    onLockClick: () -> Unit = {},
    enabled: Boolean = true
) {
    Button(
        onClick = onLockClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(0.dp, 20.dp)
    ) {
        Text(stringResource(R.string.btn_lock_label))
    }
}
