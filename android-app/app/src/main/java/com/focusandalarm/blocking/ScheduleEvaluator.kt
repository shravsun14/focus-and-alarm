package com.focusandalarm.blocking

import com.focusandalarm.model.FocusConfig
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object ScheduleEvaluator {
    fun isBlockedNow(config: FocusConfig, now: LocalDateTime = LocalDateTime.now()): Boolean {
        return config.schedules.any { window ->
            val zone = runCatching { ZoneId.of(window.timezone) }.getOrDefault(ZoneId.systemDefault())
            val localNow = now.atZone(ZoneId.systemDefault()).withZoneSameInstant(zone).toLocalDateTime()
            val start = LocalTime.parse(window.startLocalTime)
            val end = LocalTime.parse(window.endLocalTime)
            val dayMatch = window.days.contains(localNow.dayOfWeek.value)
            if (!dayMatch) return@any false
            if (start <= end) {
                !localNow.toLocalTime().isBefore(start) && localNow.toLocalTime().isBefore(end)
            } else {
                !localNow.toLocalTime().isBefore(start) || localNow.toLocalTime().isBefore(end)
            }
        }
    }

    fun nextBoundary(config: FocusConfig, now: LocalDateTime = LocalDateTime.now()): LocalDateTime? {
        val zone = ZoneId.systemDefault()
        val candidates = mutableListOf<LocalDateTime>()
        for (window in config.schedules) {
            val windowZone = runCatching { ZoneId.of(window.timezone) }.getOrDefault(zone)
            val start = LocalTime.parse(window.startLocalTime)
            val end = LocalTime.parse(window.endLocalTime)
            val today = LocalDateTime.now(windowZone).toLocalDate()
            for (offset in 0..7) {
                val date = today.plusDays(offset.toLong())
                val dayOfWeek = DayOfWeek.from(date).value
                if (!window.days.contains(dayOfWeek)) continue
                candidates.add(LocalDateTime.of(date, start))
                candidates.add(LocalDateTime.of(date, end))
            }
        }
        return candidates
            .map { it.atZone(zone).toLocalDateTime() }
            .filter { it.isAfter(now) }
            .minOrNull()
    }
}
