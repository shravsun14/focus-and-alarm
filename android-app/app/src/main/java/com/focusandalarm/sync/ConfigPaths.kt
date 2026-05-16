package com.focusandalarm.sync

import android.content.Context
import java.io.File

object ConfigPaths {
    private const val INCOMING_DIR = "incoming"
    private const val STATE_DIR = "state"
    private const val CONFIG_FILE = "focus_config_v1.json"
    private const val STATE_FILE = "focus_state_v1.json"

    fun incomingConfigFile(context: Context): File {
        val base = File(context.getExternalFilesDir(null), INCOMING_DIR)
        if (!base.exists()) base.mkdirs()
        return File(base, CONFIG_FILE)
    }

    fun exportedStateFile(context: Context): File {
        val base = File(context.getExternalFilesDir(null), STATE_DIR)
        if (!base.exists()) base.mkdirs()
        return File(base, STATE_FILE)
    }
}
