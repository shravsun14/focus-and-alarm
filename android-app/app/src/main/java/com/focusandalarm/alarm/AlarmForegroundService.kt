package com.focusandalarm.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioFocusRequest
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.focusandalarm.model.FocusConfig
import com.focusandalarm.security.ConfigStore
import com.focusandalarm.ui.AlarmActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class AlarmForegroundService : Service() {
    private val scope = CoroutineScope(Dispatchers.Default)
    private var rampJob: Job? = null
    private var ringtone: Ringtone? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var vibrator: Vibrator? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALARM) {
            stopAlarm()
            stopSelf()
            return START_NOT_STICKY
        }

        val config = ConfigStore(this).load() ?: FocusConfig(
            blockedPackages = emptyList(),
            schedules = emptyList(),
            alarm = com.focusandalarm.model.AlarmConfig(),
            unlockWindow = null,
            qrTokens = emptyList(),
            smartLight = null,
            lastUpdatedAt = "",
            version = 1
        )
        AlarmStateStore(this).markActive()
        startForeground(NOTIFICATION_ID, buildNotification())
        startAudioFocus()
        startRingtone(config)
        startVibration(config)
        startVolumeRamp(config)
        acquireWakeLock()
        return START_STICKY
    }

    private fun buildNotification(): android.app.Notification {
        val channelId = ensureChannel()
        val fullScreenIntent = PendingIntent.getActivity(
            this,
            2001,
            Intent(this, AlarmActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Alarm active")
            .setContentText("Scan two trained QR codes to dismiss.")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setFullScreenIntent(fullScreenIntent, true)
            .build()
    }

    private fun ensureChannel(): String {
        val channelId = CHANNEL_ID
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                channelId,
                "Alarm",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                setSound(null, null)
                enableVibration(false)
            }
            manager.createNotificationChannel(channel)
        }
        return channelId
    }

    private fun startAudioFocus() {
        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                .setAudioAttributes(attributes)
                .setOnAudioFocusChangeListener {}
                .build()
            audioManager.requestAudioFocus(request)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(null, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
        }
    }

    private fun startRingtone(config: FocusConfig) {
        val uri = config.alarm.ringtoneUri
            ?.let { android.net.Uri.parse(it) }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ringtone = RingtoneManager.getRingtone(this, uri).apply {
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            play()
        }
    }

    private fun startVibration(config: FocusConfig) {
        vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        val pattern = config.alarm.vibrationPatternMillis.toLongArray()
        if (pattern.isNotEmpty()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        }
    }

    private fun startVolumeRamp(config: FocusConfig) {
        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        val stream = AudioManager.STREAM_ALARM
        val maxSteps = audioManager.getStreamMaxVolume(stream).coerceAtLeast(1)
        val start = ((config.alarm.startVolumePercent / 100.0) * maxSteps)
            .roundToInt()
            .coerceAtLeast(1)
        val end = ((config.alarm.maxVolumePercent / 100.0) * maxSteps)
            .roundToInt()
            .coerceAtMost(maxSteps)

        rampJob?.cancel()
        rampJob = scope.launch {
            val totalDurationMillis = config.alarm.rampDurationSeconds * 1000L
            val steps = (end - start).coerceAtLeast(1)
            val delayPerStep = (totalDurationMillis / steps).coerceAtLeast(50L)
            for (v in start..end) {
                audioManager.setStreamVolume(stream, v, 0)
                delay(delayPerStep)
            }
        }
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "FocusAlarm:AlarmWakeLock"
        ).apply { acquire(60 * 60 * 1000L) }
    }

    private fun stopAlarm() {
        AlarmStateStore(this).markDismissed()
        rampJob?.cancel()
        ringtone?.stop()
        ringtone = null
        vibrator?.cancel()
        vibrator = null
        wakeLock?.release()
        wakeLock = null
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        stopAlarm()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP_ALARM = "com.focusandalarm.action.STOP_ALARM"
        private const val CHANNEL_ID = "alarm_channel"
        private const val NOTIFICATION_ID = 1002
    }
}
