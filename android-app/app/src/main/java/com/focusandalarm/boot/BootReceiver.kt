package com.focusandalarm.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focusandalarm.alarm.AlarmScheduler
import com.focusandalarm.alarm.AlarmStateStore
import com.focusandalarm.blocking.BlockingScheduler
import com.focusandalarm.security.ConfigStore
import java.time.Duration
import java.time.Instant

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val config = ConfigStore(context).load()
        if (config != null) {
            AlarmScheduler(context).scheduleNext(config)
            BlockingScheduler(context).reassertNow(config)
        }

        val alarmState = AlarmStateStore(context)
        if (alarmState.isActive()) {
            val lastTriggered = alarmState.lastTriggeredAt()
            val shouldResume = lastTriggered?.let {
                Duration.between(it, Instant.now()).toMinutes() < 12 * 60
            } ?: false
            if (shouldResume) {
                val tenMinutes = System.currentTimeMillis() + Duration.ofMinutes(10).toMillis()
                AlarmScheduler(context).scheduleExact(tenMinutes)
            }
        }
    }
}
