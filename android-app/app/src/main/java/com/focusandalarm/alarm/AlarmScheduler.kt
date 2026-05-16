package com.focusandalarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.focusandalarm.model.FocusConfig
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class AlarmScheduler(private val context: Context) {
    fun scheduleExact(triggerAtMillis: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }

    fun scheduleNext(config: FocusConfig) {
        val triggerAt = nextAlarmEpoch(config) ?: return
        scheduleExact(triggerAt)
    }

    fun nextAlarmLabel(config: FocusConfig): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        val localDateTime = nextAlarmLocal(config) ?: return "Not scheduled"
        return localDateTime.format(formatter)
    }

    private fun nextAlarmEpoch(config: FocusConfig): Long? {
        val localDateTime = nextAlarmLocal(config) ?: return null
        val zone = ZoneId.systemDefault()
        return localDateTime.atZone(zone).toInstant().toEpochMilli()
    }

    private fun nextAlarmLocal(config: FocusConfig): LocalDateTime? {
        val wakeTime = runCatching { LocalTime.parse(config.alarm.wakeTime) }.getOrNull() ?: return null
        val now = LocalDateTime.now()
        val today = LocalDate.now()
        val candidate = LocalDateTime.of(today, wakeTime)
        return if (candidate.isAfter(now)) candidate else LocalDateTime.of(today.plusDays(1), wakeTime)
    }
}
