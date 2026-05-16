package com.focusandalarm.model

import kotlinx.serialization.Serializable

@Serializable
data class FocusConfig(
    val blockedPackages: List<String> = emptyList(),
    val schedules: List<ScheduleWindow> = emptyList(),
    val alarm: AlarmConfig = AlarmConfig(),
    val unlockWindow: UnlockWindow? = null,
    val qrTokens: List<String> = emptyList(),
    val smartLight: SmartLightConfig? = null,
    val lastUpdatedAt: String,
    val version: Int = 1
)

@Serializable
data class ScheduleWindow(
    val timezone: String,
    val days: List<Int>,
    val startLocalTime: String,
    val endLocalTime: String
)

@Serializable
data class AlarmConfig(
    val wakeTime: String = "07:00",
    val ringtoneUri: String? = null,
    val startVolumePercent: Int = 10,
    val maxVolumePercent: Int = 100,
    val rampDurationSeconds: Int = 30,
    val vibrationPatternMillis: List<Long> = listOf(0, 500, 250, 500)
)

@Serializable
data class UnlockWindow(
    val durationMinutes: Int
)

@Serializable
data class SmartLightConfig(
    val enabled: Boolean = false,
    val provider: String = "google_home",
    val preAlarmMinutes: Int = 15,
    val colorTemperatureKelvin: Int = 6500,
    val brightnessPercent: Int = 100
)
