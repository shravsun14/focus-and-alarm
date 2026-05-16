package com.focusandalarm.blocking

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.focusandalarm.model.FocusConfig
import java.time.ZoneId

class BlockingScheduler(private val context: Context) {
    fun reassertNow(config: FocusConfig) {
        BlockingEnforcer(context).apply(config)
        scheduleNext(config)
    }

    fun scheduleNext(config: FocusConfig) {
        val boundary = ScheduleEvaluator.nextBoundary(config) ?: return
        val epochMillis = boundary.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, BlockingReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            2002,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, epochMillis, pi)
    }
}
