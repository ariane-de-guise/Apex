package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.components.LockSettingSwitch
import cstjean.mobile2.mobile2_tp1.util.LockManager
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.util.BiometricAuthManager

/**
 * Écran des paramètres. Le paramètre « Verrouiller l'application » est désactivé,
 * avec une explication, si l'appareil ne permet pas l'authentification (biométrie
 * ou code de l'appareil). L'activer exige une authentification réussie.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen() {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val biometricAuthManager = remember(activity) { activity?.let { BiometricAuthManager(it) } }
    val canAuth = biometricAuthManager?.canAuthenticate() ?: false
    val lockEnabled by LockManager.lockEnabled.collectAsStateWithLifecycle()
    val promptTitle = stringResource(R.string.biometric_prompt_title)
    val promptSubtitle = stringResource(R.string.biometric_prompt_subtitle)

    Surface {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.txt_bottom_nav_settings)) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                LockSettingSwitch(
                    checked = lockEnabled,
                    enabled = canAuth,
                    onCheckedChange = { isEnabled ->
                        if (isEnabled) {
                            // Activer le verrouillage exige une authentification réussie
                            biometricAuthManager?.authenticate(
                                title = promptTitle,
                                subtitle = promptSubtitle,
                                onSuccess = { LockManager.setLockEnabled(true) }
                            )
                        } else {
                            LockManager.setLockEnabled(false)
                        }
                    }
                )
                if (!canAuth) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.error_biometric_not_configured),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Preview(
    name = "Écran de paramètre"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun SettingsScreenPreview() {
    Mobile2TP1Theme {
        SettingScreen()
    }
}
