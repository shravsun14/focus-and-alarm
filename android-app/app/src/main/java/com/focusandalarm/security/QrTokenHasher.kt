package com.focusandalarm.security

import java.security.MessageDigest

object QrTokenHasher {
    fun hash(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(value.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
