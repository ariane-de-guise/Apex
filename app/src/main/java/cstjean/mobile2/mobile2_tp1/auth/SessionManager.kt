package cstjean.mobile2.mobile2_tp1.auth

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SessionManager {
    private const val KEY_TOKEN = "jwt_token"
    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    val commonToken: String? get() = _token.value

    /**
     * Initialise le stockage sécurisé.
     */
    fun initialize(context: Context) {
        SecureStorage.initialize(context)

        try {
            _token.value = SecureStorage.getKey(KEY_TOKEN)
        } catch (e: Exception) {
            e.printStackTrace()
            SecureStorage.deleteKey(KEY_TOKEN)
            _token.value = null
        }
    }

    /**
     * Ouvre une session et sauvegarde le jeton.
     */
    fun openSession(jeton: String) {
        SecureStorage.saveKey(KEY_TOKEN, jeton)
        _token.value = jeton
    }

    /**
     * Ferme la session.
     */
    fun closeSession() {
        SecureStorage.deleteKey(KEY_TOKEN)
        _token.value = null
    }
}