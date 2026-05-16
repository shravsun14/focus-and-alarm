package com.focusandalarm.security

import android.content.Context
import java.time.Duration
import java.time.Instant

class AdbHandshakeStore(context: Context) {
    private val prefs = context.getSharedPreferences("adb_handshake", Context.MODE_PRIVATE)

    fun recordHandshake() {
        prefs.edit().putString(KEY_LAST_HANDSHAKE, Instant.now().toString()).apply()
    }

    fun isHandshakeValid(): Boolean {
        val last = prefs.getString(KEY_LAST_HANDSHAKE, null) ?: return false
        return runCatching {
            val elapsed = Duration.between(Instant.parse(last), Instant.now())
            elapsed.toMinutes() < 5
        }.getOrDefault(false)
    }

    companion object {
        private const val KEY_LAST_HANDSHAKE = "last_handshake"
    }
}
