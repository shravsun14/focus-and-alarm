package com.focusandalarm.alarm

import android.content.Context
import java.time.Instant

class AlarmStateStore(context: Context) {
    private val prefs = context.getSharedPreferences("alarm_state", Context.MODE_PRIVATE)

    fun markActive() {
        prefs.edit()
            .putBoolean(KEY_ACTIVE, true)
            .putString(KEY_TRIGGERED_AT, Instant.now().toString())
            .apply()
    }

    fun markDismissed() {
        prefs.edit()
            .putBoolean(KEY_ACTIVE, false)
            .putString(KEY_DISMISSED_AT, Instant.now().toString())
            .apply()
    }

    fun isActive(): Boolean = prefs.getBoolean(KEY_ACTIVE, false)

    fun lastTriggeredAt(): Instant? {
        val raw = prefs.getString(KEY_TRIGGERED_AT, null) ?: return null
        return runCatching { Instant.parse(raw) }.getOrNull()
    }

    companion object {
        private const val KEY_ACTIVE = "active"
        private const val KEY_TRIGGERED_AT = "triggered_at"
        private const val KEY_DISMISSED_AT = "dismissed_at"
    }
}
