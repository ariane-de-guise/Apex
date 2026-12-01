package cstjean.mobile2.mobile2_tp1.auth

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Stockage local chiffré : chaque valeur est chiffrée en AES/GCM avec une clé
 * conservée dans l'Android Keystore, puis enregistrée dans les SharedPreferences
 * avec son vecteur d'initialisation.
 */
object SecureStorage {

    private const val PREFS_NAME = "secure_sport_prefs"
    private const val KEY_ALIAS = "sport_aes_key"

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    private var preferences: SharedPreferences? = null

    /**
     * Ouvre les SharedPreferences utilisées pour le stockage. À appeler au démarrage.
     *
     * @param context Contexte de l'application.
     */
    fun initialize(context: Context) {
        preferences = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /** Récupère la clé AES du Keystore, ou en génère une nouvelle si elle n'existe pas. */
    private fun getKey(): SecretKey {

        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)

        val existingKey = keyStore.getKey(KEY_ALIAS, null)

        if (existingKey != null) {
            return existingKey as SecretKey
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        val specification = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setKeySize(256)
            .build()

        keyGenerator.init(specification)

        return keyGenerator.generateKey()
    }

    /**
     * Chiffre et sauvegarde une valeur.
     *
     * @param key Nom de l'entrée.
     * @param value Valeur à chiffrer.
     */
    fun saveKey(key: String, value: String) {

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(Cipher.ENCRYPT_MODE, getKey())

        val bytes = cipher.doFinal(
            value.toByteArray(Charsets.UTF_8)
        )

        val encodedData = Base64.encodeToString(
            bytes,
            Base64.NO_WRAP
        )

        val encodedIv = Base64.encodeToString(
            cipher.iv,
            Base64.NO_WRAP
        )

        preferences?.edit {
            putString(key, encodedData)
            putString("${key}_iv", encodedIv)
        }
    }

    /**
     * Récupère et déchiffre une valeur. Une entrée illisible est supprimée.
     *
     * @param key Nom de l'entrée.
     * @return La valeur déchiffrée, ou `null` si elle est absente ou illisible.
     */
    fun getKey(key: String): String? {
        return try {
            val prefs = preferences ?: return null

            val encodedData = prefs.getString(key, null) ?: return null
            val encodedIv = prefs.getString("${key}_iv", null) ?: return null

            val bytes = Base64.decode(encodedData, Base64.NO_WRAP)
            val iv = Base64.decode(encodedIv, Base64.NO_WRAP)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getKey(),
                GCMParameterSpec(128, iv)
            )

            val decryptedBytes = cipher.doFinal(bytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            // En cas de corruption, de modification du keystore ou d'erreur de clé,
            // on nettoie l'entrée corrompue pour éviter un crash en boucle.
            e.printStackTrace()
            deleteKey(key)
            null
        }
    }

    /**
     * Supprime une valeur et son vecteur d'initialisation.
     *
     * @param key Nom de l'entrée.
     */
    fun deleteKey(key: String) {
        preferences?.edit {
            remove(key)
            remove("${key}_iv")
        }
    }
}
