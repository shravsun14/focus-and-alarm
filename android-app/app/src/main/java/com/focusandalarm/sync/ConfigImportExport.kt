package com.focusandalarm.sync

import android.content.Context
import com.focusandalarm.model.FocusConfig
import com.focusandalarm.security.ConfigStore
import kotlinx.serialization.json.Json
import java.io.File

class ConfigImportExport(context: Context) {
    private val store = ConfigStore(context)
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val appContext = context.applicationContext

    fun importFromFile(path: String): FocusConfig {
        val config = json.decodeFromString(FocusConfig.serializer(), File(path).readText())
        store.save(config)
        return config
    }

    fun exportToFile(path: String) {
        val current = store.load() ?: return
        File(path).writeText(json.encodeToString(FocusConfig.serializer(), current))
    }

    fun importFromExternal(): FocusConfig? {
        val file = ConfigPaths.incomingConfigFile(appContext)
        if (!file.exists()) return null
        return importFromFile(file.absolutePath)
    }

    fun exportStateToExternal() {
        val file = ConfigPaths.exportedStateFile(appContext)
        exportToFile(file.absolutePath)
    }
}
