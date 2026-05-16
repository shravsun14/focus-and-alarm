package com.focusandalarm.alarm

import android.app.Service
import android.content.Intent
import android.media.AudioManager
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class AlarmForegroundService : Service() {
    private val scope = CoroutineScope(Dispatchers.Default)
    private var rampJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startVolumeRampOver30Seconds(startPercent = 10, maxPercent = 100)
        return START_STICKY
    }

    private fun startVolumeRampOver30Seconds(startPercent: Int, maxPercent: Int) {
        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        val stream = AudioManager.STREAM_ALARM
        val maxSteps = audioManager.getStreamMaxVolume(stream).coerceAtLeast(1)
        val start = ((startPercent / 100.0) * maxSteps).roundToInt().coerceAtLeast(1)
        val end = ((maxPercent / 100.0) * maxSteps).roundToInt().coerceAtMost(maxSteps)

        rampJob?.cancel()
        rampJob = scope.launch {
            val totalDurationMillis = 30_000L
            val steps = (end - start).coerceAtLeast(1)
            val delayPerStep = (totalDurationMillis / steps).coerceAtLeast(50L)
            for (v in start..end) {
                audioManager.setStreamVolume(stream, v, 0)
                delay(delayPerStep)
            }
        }
    }

    override fun onDestroy() {
        rampJob?.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
