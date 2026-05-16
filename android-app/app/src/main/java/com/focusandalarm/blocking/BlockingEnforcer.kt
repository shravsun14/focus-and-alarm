package com.focusandalarm.blocking

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.focusandalarm.admin.FocusDeviceAdminReceiver
import com.focusandalarm.model.FocusConfig

class BlockingEnforcer(private val context: Context) {
    fun apply(config: FocusConfig) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (!dpm.isDeviceOwnerApp(context.packageName)) return
        val admin = ComponentName(context, FocusDeviceAdminReceiver::class.java)
        val shouldBlock = ScheduleEvaluator.isBlockedNow(config)
        val packages = config.blockedPackages.toTypedArray()
        if (packages.isNotEmpty()) {
            runCatching { dpm.setPackagesSuspended(admin, packages, shouldBlock) }
        }
        runCatching { dpm.setUninstallBlocked(admin, context.packageName, true) }
    }
}
