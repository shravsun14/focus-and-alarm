package com.focusandalarm.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focusandalarm.alarm.AlarmScheduler

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        // TODO: load encrypted config and reassert schedules/blocking on boot/time changes.
        // TODO: implement reboot buffer logic for undismissed alarms.
        AlarmScheduler(context).scheduleExact(System.currentTimeMillis() + 60_000L)
    }
}
