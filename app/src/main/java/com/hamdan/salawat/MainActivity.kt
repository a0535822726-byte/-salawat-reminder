package com.hamdan.salawat

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var toggle: Button
    private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        running = getSharedPreferences("salawat", MODE_PRIVATE).getBoolean("running", false)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 40, 28, 40)
            setBackgroundColor(Color.rgb(8, 42, 32))
        }
        val title = TextView(this).apply {
            text = "صلِّ على النبي ﷺ"
            textSize = 30f
            setTextColor(Color.rgb(232, 194, 103))
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 28)
        }
        toggle = Button(this).apply { textSize = 18f; setOnClickListener { changeState() } }
        val note = TextView(this).apply {
            text = "سيُنطق الذكر بصوت الهاتف كل 5 دقائق، حتى عند إطفاء الشاشة ما دام التنبيه مفعّلًا."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 0)
        }
        root.addView(title)
        root.addView(status)
        root.addView(toggle)
        root.addView(note)
        setContentView(root)
        render()
        if (running) startReminder()
    }

    private fun render() {
        status.text = if (running) "التذكير الصوتي يعمل" else "التذكير متوقف"
        toggle.text = if (running) "إيقاف التذكير" else "تشغيل التذكير"
    }

    private fun changeState() {
        running = !running
        getSharedPreferences("salawat", MODE_PRIVATE).edit().putBoolean("running", running).apply()
        if (running) startReminder() else stopService(Intent(this, ReminderService::class.java))
        render()
    }

    private fun startReminder() {
        val intent = Intent(this, ReminderService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
    }
}
