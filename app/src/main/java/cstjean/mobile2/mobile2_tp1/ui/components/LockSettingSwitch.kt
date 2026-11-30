package cstjean.mobile2.mobile2_tp1.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme

/**
 * Paramètre « Verrouiller l'application » : libellé, explication et commutateur.
 * Toute la carte est une seule cible tactile, lue comme un seul commutateur par TalkBack.
 *
 * @param checked Indique si le verrouillage est actif.
 * @param enabled Indique si l'appareil permet l'authentification.
 * @param onCheckedChange Action à exécuter lorsque l'utilisateur change le paramètre.
 * @param modifier Modificateur appliqué à la carte.
 */
@Composable
fun LockSettingSwitch(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.btn_lock_label),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(R.string.txt_lock_setting_description),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Switch(
                checked = checked,
                // Déjà géré par la ligne (toggleable)
                onCheckedChange = null,
                enabled = enabled,
                modifier = Modifier.padding(start = 16.dp)
            )
        }
    }
}

@Preview
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun LockSettingSwitchPreview() {
    Mobile2TP1Theme {
        LockSettingSwitch(checked = true, enabled = true, onCheckedChange = {})
    }
}
