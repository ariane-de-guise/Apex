package cstjean.mobile2.mobile2_tp1.util

import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import cstjean.mobile2.mobile2_tp1.auth.SecureStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Gère le verrouillage de l'application : le paramètre « Verrouiller l'application »
 * (conservé localement avec [SecureStorage]) et l'état verrouillé, qui revient au
 * lancement et après plus de 30 secondes en arrière-plan.
 *
 * L'objet survit aux rotations de l'écran : une rotation ne redemande donc pas
 * l'authentification.
 */
object LockManager : DefaultLifecycleObserver {
    private const val KEY_LOCK_ENABLED = "verrouillage_actif"
    private const val LOCK_DELAY_MS = 30_000L

    /** Vrai pendant qu'une boîte d'authentification est affichée (évite les doublons). */
    var authenticationInProgress = false

    /** Vrai si l'authentification a déjà été proposée automatiquement depuis le verrouillage. */
    var autoPromptShown = false
    private var backgroundSinceMs = 0L

    // Paramètre « Verrouiller l'application »
    private val _lockEnabled = MutableStateFlow(false)
    val lockEnabled: StateFlow<Boolean> = _lockEnabled

    // État observable pour l'interface Compose
    private val _locked = MutableStateFlow(false)
    val locked: StateFlow<Boolean> = _locked

    /**
     * Lit le paramètre conservé localement. Si le verrouillage est actif,
     * l'application démarre verrouillée. À appeler après l'initialisation de [SecureStorage].
     */
    fun initialize() {
        val isEnabled = SecureStorage.getKey(KEY_LOCK_ENABLED) == true.toString()
        _lockEnabled.value = isEnabled
        _locked.value = isEnabled
    }

    override fun onStop(owner: LifecycleOwner) {
        // Enregistre l'instant précis où l'application quitte l'écran
        backgroundSinceMs = SystemClock.elapsedRealtime()
    }

    override fun onStart(owner: LifecycleOwner) {
        // Au retour au premier plan, on vérifie si le délai de 30 secondes est dépassé
        if (_lockEnabled.value && backgroundSinceMs > 0L &&
            (SystemClock.elapsedRealtime() - backgroundSinceMs > LOCK_DELAY_MS)
        ) {
            _locked.value = true
            autoPromptShown = false
        }
    }

    /**
     * Active ou désactive le verrouillage et conserve ce choix localement.
     * L'activation doit être faite seulement après une authentification réussie.
     *
     * @param enabled Vrai pour activer le verrouillage.
     */
    fun setLockEnabled(enabled: Boolean) {
        SecureStorage.saveKey(KEY_LOCK_ENABLED, enabled.toString())
        _lockEnabled.value = enabled
        if (!enabled) _locked.value = false
    }

    /** Déverrouille l'application après une authentification réussie. */
    fun unlock() {
        authenticationInProgress = false
        _locked.value = false
    }
}
