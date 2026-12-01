package cstjean.mobile2.mobile2_tp1.util

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import cstjean.mobile2.mobile2_tp1.R

/**
 * Simplifie l'utilisation de [BiometricPrompt] : biométrie, avec le code
 * de l'appareil (NIP, schéma ou mot de passe) comme solution de repli.
 *
 * @property activity Activité qui affiche la boîte d'authentification.
 */
class BiometricAuthManager(private val activity: FragmentActivity) {

    private val biometricManager = BiometricManager.from(activity)

    // BIOMETRIC_WEAK inclut aussi la biométrie forte. La combinaison STRONG + DEVICE_CREDENTIAL
    // n'est pas prise en charge sous Android 9 et 10 (API 28-29); celle-ci l'est sur toutes les versions.
    private val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL

    /**
     * Vérifie si l'appareil supporte et a configuré la biométrie ou les identifiants de l'appareil.
     *
     * @return Vrai si l'authentification est possible.
     */
    fun canAuthenticate(): Boolean {
        return biometricManager.canAuthenticate(authenticators) ==
                BiometricManager.BIOMETRIC_SUCCESS
    }

    /**
     * Lance l'authentification biométrique avec solution de repli (NIP, schéma ou mot de passe).
     *
     * @param title Titre de la boîte d'authentification.
     * @param subtitle Sous-titre de la boîte d'authentification.
     * @param onSuccess Action à exécuter après une authentification réussie.
     * @param onFailed Action à exécuter après une tentative non reconnue.
     * @param onError Action à exécuter en cas d'erreur ou d'annulation (code et message).
     */
    fun authenticate(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onFailed: () -> Unit = {},
        onError: (Int, CharSequence) -> Unit = { _, _ -> }
    ) {
        if (!canAuthenticate()) {
            onError(-1, activity.getString(R.string.error_authentication_not_available))
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    onFailed()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onError(errorCode, errString)
                }
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(authenticators)
            .build()

        prompt.authenticate(info)
    }
}
