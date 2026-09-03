package com.siseptima.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Wraps EncryptedSharedPreferences to keep the Anthropic API key and the
 * user's profile/instructions off disk in plaintext.
 */
class SecureStore(context: Context) {

    private val prefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context.applicationContext,
            PREFS_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    var apiKey: String
        get() = prefs.getString(KEY_API_KEY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_API_KEY, value).apply()

    var userProfile: String
        get() = prefs.getString(KEY_USER_PROFILE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_USER_PROFILE, value).apply()

    fun hasApiKey(): Boolean = apiKey.isNotBlank()

    companion object {
        private const val PREFS_FILE_NAME = "siseptima_secure_prefs"
        private const val KEY_API_KEY = "anthropic_api_key"
        private const val KEY_USER_PROFILE = "user_profile"

        @Volatile
        private var instance: SecureStore? = null

        fun getInstance(context: Context): SecureStore =
            instance ?: synchronized(this) {
                instance ?: SecureStore(context.applicationContext).also { instance = it }
            }
    }
}
