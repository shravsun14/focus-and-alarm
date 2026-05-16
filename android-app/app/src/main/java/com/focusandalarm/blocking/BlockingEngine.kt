package com.focusandalarm.blocking

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.provider.Settings

enum class EnforcementMode(val label: String) { DEVICE_OWNER("Device Owner"), FALLBACK_OVERLAY("Fallback overlay"), UNAVAILABLE("Unavailable") }

data class BlockingStatus(
    val mode: EnforcementMode,
    val missingPrivileges: List<String>
) {
    companion object {
        fun unknown() = BlockingStatus(EnforcementMode.UNAVAILABLE, listOf("No config imported"))
    }
}

class BlockingEngine(private val context: Context) {
    fun evaluateStatus(): BlockingStatus {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val deviceOwner = dpm.isDeviceOwnerApp(context.packageName)
        val overlayGranted = Settings.canDrawOverlays(context)
        return when {
            deviceOwner -> BlockingStatus(EnforcementMode.DEVICE_OWNER, emptyList())
            overlayGranted -> BlockingStatus(
                EnforcementMode.FALLBACK_OVERLAY,
                listOf("Device Owner not provisioned; running reduced-guarantee mode")
            )
            else -> BlockingStatus(
                EnforcementMode.UNAVAILABLE,
                listOf("Device Owner missing", "Overlay permission missing")
            )
        }
    }
}
