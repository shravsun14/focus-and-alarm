package com.focusandalarm.dismissal

import com.focusandalarm.security.AdbHandshakeStore

class DismissalValidator(private val adbHandshakeStore: AdbHandshakeStore) {
    fun canDismiss(expectedTokens: List<String>, scannedTokens: List<String>): Boolean {
        if (!adbHandshakeStore.isHandshakeValid()) return false
        if (expectedTokens.isEmpty()) return false
        val distinctMatches = scannedTokens.distinct().count { expectedTokens.contains(it) }
        return distinctMatches >= 2
    }
}
