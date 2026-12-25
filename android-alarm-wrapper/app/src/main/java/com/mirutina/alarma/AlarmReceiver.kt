package com.mirutina.alarma

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.os.PowerManager

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        val pm = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "MiRutina:AlarmWakeLock"
        )
        wakeLock.acquire(60_000L)

        var player: MediaPlayer? = null
        try {
            val afd = appContext.resources.openRawResourceFd(R.raw.clave_ali)
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                prepare()
                start()
            }
        } catch (_: Exception) {
            player?.release()
            player = null
            if (wakeLock.isHeld) wakeLock.release()
            return
        }

        Handler(Looper.getMainLooper()).postDelayed({
            try {
                if (player?.isPlaying == true) player?.stop()
            } catch (_: IllegalStateException) {
            }
            player?.release()
            if (wakeLock.isHeld) wakeLock.release()
        }, 30_000L)
    }
}
