package cstjean.mobile2.mobile2_tp1

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ProcessLifecycleOwner
import cstjean.mobile2.mobile2_tp1.ui.Mobile2Tp1App
import cstjean.mobile2.mobile2_tp1.ui.screens.LockScreen
import cstjean.mobile2.mobile2_tp1.ui.theme.Mobile2TP1Theme
import cstjean.mobile2.mobile2_tp1.util.BiometricAuthManager
import cstjean.mobile2.mobile2_tp1.util.LockManager

/**
 * Activité principale et unique point d'entrée de l'application. Elle affiche
 * le composable racine [Mobile2Tp1App] à l'intérieur du thème de l'application,
 * ou l'écran [LockScreen] tant que l'application est verrouillée par [LockManager].
 *
 * @author Eva Beaulieu
 * @author Ariane De Guise
 * @author Laurianne Loiselle
 */
class MainActivity : FragmentActivity() {
    private val biometricAuthManager by lazy { BiometricAuthManager(this) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ProcessLifecycleOwner.get().lifecycle.addObserver(LockManager)
        setContent {
            Mobile2TP1Theme {
                val isLocked by LockManager.locked.collectAsState()

                LaunchedEffect(isLocked) {
                    if (isLocked && !LockManager.autoPromptShown) {
                        LockManager.autoPromptShown = true
                        startBiometricAuthentication()
                    }
                }

                if (isLocked) {
                    LockScreen(
                        onRetryClick = { startBiometricAuthentication() }
                    )
                } else {
                    Mobile2Tp1App()
                }
            }
        }
    }
    /**
     * Demande l'authentification (biométrie ou code de l'appareil) pour déverrouiller
     * l'application. Si l'appareil ne permet plus l'authentification, le verrouillage
     * est désactivé pour ne pas bloquer l'utilisateur.
     */
    private fun startBiometricAuthentication() {
        if (LockManager.authenticationInProgress) return

        if (biometricAuthManager.canAuthenticate()) {
            LockManager.authenticationInProgress = true
            biometricAuthManager.authenticate(
                title = getString(R.string.biometric_prompt_title),
                subtitle = getString(R.string.biometric_prompt_subtitle),
                onSuccess = {
                    Log.d("BIOMETRIC", "Succès depuis le manager !")
                    LockManager.unlock()
                },
                onFailed = {
                    Log.d("BIOMETRIC", "Échec ponctuel")
                },
                onError = { code, msg ->
                    Log.e("BIOMETRIC", "Erreur [$code] : $msg")
                    LockManager.authenticationInProgress = false
                }
            )
        } else {
            // L'appareil n'offre plus d'authentification (ex. : code retiré) : la protection
            // est impossible, on désactive donc le paramètre au lieu de bloquer l'utilisateur.
            Log.w("BIOMETRIC", "Biométrie non configurée.")
            LockManager.setLockEnabled(false)
        }
    }
}