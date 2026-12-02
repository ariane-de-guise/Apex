package cstjean.mobile2.mobile2_tp1.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import androidx.activity.compose.BackHandler

/**
 * Écran affiché tant que l'application est verrouillée. Le bouton Retour est
 * désactivé et le bouton permet de relancer l'authentification.
 *
 * @param onRetryClick Action à exécuter pour relancer l'authentification.
 */
@Composable
fun LockScreen(onRetryClick: () -> Unit) {
    BackHandler(enabled = true) {
        // Ne rien faire au retour en arrière.
        // NavHost inaccessible depuis l'écran de verrouillage,
        // donc ne peut pas être géré par le navhost.
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(64.dp)
                    .padding(bottom = 16.dp)
            )
            Text(
                text = stringResource(R.string.lock_screen_title),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.lock_screen_message),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onRetryClick) {
                Text(stringResource(R.string.lock_screen_button))
            }
        }
    }
}

@Preview(
    name = "Écran de verrouillage"
)
@Preview(
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES
)
@Composable
fun LockScreenPreview() {
    Mobile2TP1Theme {
        LockScreen(onRetryClick = {})
    }
}