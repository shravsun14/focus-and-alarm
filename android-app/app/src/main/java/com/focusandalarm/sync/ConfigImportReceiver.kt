package com.focusandalarm.sync

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focusandalarm.alarm.AlarmScheduler
import com.focusandalarm.blocking.BlockingScheduler

class ConfigImportReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val importer = ConfigImportExport(context)
        when (action) {
            ACTION_IMPORT -> {
                val config = importer.importFromExternal() ?: return
                AlarmScheduler(context).scheduleNext(config)
                BlockingScheduler(context).reassertNow(config)
            }
            ACTION_EXPORT -> importer.exportStateToExternal()
        }
    }

    companion object {
        const val ACTION_IMPORT = "com.focusandalarm.action.IMPORT_CONFIG"
        const val ACTION_EXPORT = "com.focusandalarm.action.EXPORT_STATE"
    }
}
