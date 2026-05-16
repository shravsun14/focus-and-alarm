package com.focusandalarm.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.focusandalarm.model.FocusConfig
import kotlinx.serialization.json.Json

class ConfigStore(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun save(config: FocusConfig) {
        prefs.edit()
            .putString(KEY_CONFIG, json.encodeToString(FocusConfig.serializer(), config))
            .apply()
    }

    fun load(): FocusConfig? {
        val raw = prefs.getString(KEY_CONFIG, null) ?: return null
        return runCatching { json.decodeFromString(FocusConfig.serializer(), raw) }.getOrNull()
    }

    companion object {
        private const val PREFS_NAME = "focus_config_secure"
        private const val KEY_CONFIG = "focus_config_v1"
    }
}
