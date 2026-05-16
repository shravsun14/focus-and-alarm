package com.focusandalarm.blocking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focusandalarm.security.ConfigStore

class BlockingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val config = ConfigStore(context).load() ?: return
        BlockingScheduler(context).reassertNow(config)
    }
}
