package com.focusandalarm.security

import android.content.Context
import com.focusandalarm.model.FocusConfig
import kotlinx.serialization.json.Json
import java.io.File

class ConfigStore(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val configFile: File by lazy { File(context.filesDir, "focus_config_v1.json") }

    fun save(config: FocusConfig) {
        // TODO: Replace with EncryptedFile/Jetpack Security in production.
        configFile.writeText(json.encodeToString(FocusConfig.serializer(), config))
    }

    fun load(): FocusConfig? {
        if (!configFile.exists()) return null
        return json.decodeFromString(FocusConfig.serializer(), configFile.readText())
    }
}
