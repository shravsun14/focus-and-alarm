package com.focusandalarm.blocking

enum class EnforcementMode { DEVICE_OWNER, FALLBACK_OVERLAY, UNAVAILABLE }

data class BlockingStatus(
    val mode: EnforcementMode,
    val missingPrivileges: List<String>
)

class BlockingEngine {
    fun evaluateMode(deviceOwnerAvailable: Boolean, overlayGranted: Boolean): BlockingStatus {
        return when {
            deviceOwnerAvailable -> BlockingStatus(EnforcementMode.DEVICE_OWNER, emptyList())
            overlayGranted -> BlockingStatus(
                EnforcementMode.FALLBACK_OVERLAY,
                listOf("Device Owner not provisioned; running reduced-guarantee mode")
            )
            else -> BlockingStatus(
                EnforcementMode.UNAVAILABLE,
                listOf("Device Owner missing", "Usage access/accessibility/overlay missing")
            )
        }
    }
}
