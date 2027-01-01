package com.hamdan.salawat

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import java.util.Locale

class ReminderService : Service(), TextToSpeech.OnInitListener {
    private val handler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false
    private var wakeLock: PowerManager.WakeLock? = null
    private val interval = 5 * 60 * 1000L
    private val speakTask = object : Runnable {
        override fun run() {
            if (ready) tts?.speak("صلِّ على النبي", TextToSpeech.QUEUE_FLUSH, null, "salawat_reminder")
            handler.postDelayed(this, interval)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val notification: Notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, "salawat_channel")
                .setContentTitle("صلِّ على النبي ﷺ")
                .setContentText("التذكير الصوتي يعمل كل خمس دقائق")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setOngoing(true).build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this).setContentTitle("صلِّ على النبي ﷺ")
                .setContentText("التذكير الصوتي يعمل كل خمس دقائق")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setOngoing(true).build()
        }
        startForeground(7, notification)
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SalawatReminder:AudioTimer").apply { acquire() }
        tts = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("ar"))
            ready = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            if (ready) handler.postDelayed(speakTask, interval)
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel("salawat_channel", "تذكير الصلاة على النبي", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        handler.removeCallbacks(speakTask)
        tts?.stop()
        tts?.shutdown()
        tts = null
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
