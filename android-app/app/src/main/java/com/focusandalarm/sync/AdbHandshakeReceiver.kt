package com.focusandalarm.sync

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focusandalarm.security.AdbHandshakeStore

class AdbHandshakeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        AdbHandshakeStore(context).recordHandshake()
    }
}
