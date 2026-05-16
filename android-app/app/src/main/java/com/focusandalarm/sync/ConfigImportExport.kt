package com.focusandalarm.sync

import android.content.Context
import com.focusandalarm.model.FocusConfig
import com.focusandalarm.security.ConfigStore
import java.io.File

class ConfigImportExport(context: Context) {
    private val store = ConfigStore(context)

    fun importFromFile(path: String): FocusConfig {
        val config = kotlinx.serialization.json.Json.decodeFromString(
            FocusConfig.serializer(),
            File(path).readText()
        )
        store.save(config)
        return config
    }

    fun exportToFile(path: String) {
        val current = store.load() ?: return
        File(path).writeText(kotlinx.serialization.json.Json.encodeToString(FocusConfig.serializer(), current))
    }
}
