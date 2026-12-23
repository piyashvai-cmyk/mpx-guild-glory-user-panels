package com.mpx.guildglorybot

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = Color.rgb(7, 12, 10)
    private val panel = Color.rgb(17, 27, 22)
    private val green = Color.rgb(34, 197, 94)
    private lateinit var status: TextView
    private lateinit var console: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 20)
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val brand = text("MPX  /  GUILD GLORY BOT", 13, green)
        content.addView(brand)
        content.addView(text("Control Center", 30, Color.WHITE, true))
        content.addView(text("USER PANEL  •  v1.0.0", 12, Color.LTGRAY))
        content.addView(gap(22))

        val statusCard = card()
        statusCard.addView(text("BOT STATUS", 12, Color.LTGRAY))
        status = text("●  STOPPED", 21, Color.rgb(248, 113, 113), true)
        statusCard.addView(status)
        statusCard.addView(text("Runtime: 00:00:00", 13, Color.LTGRAY))
        content.addView(statusCard)
        content.addView(gap(14))

        val controls = card()
        controls.addView(text("BOT CONTROLS", 13, green, true))
        controls.addView(actionButton("START BOT") { startBot() })
        controls.addView(actionButton("STOP BOT") { stopBot() })
        controls.addView(actionButton("RESTART BOT") { stopBot(); startBot() })
        content.addView(controls)
        content.addView(gap(14))

        val logs = card()
        logs.addView(text("LIVE CONSOLE", 13, green, true))
        console = text("MPX User Panel initialized.\nWaiting for local bot integration...", 12, Color.LTGRAY)
        logs.addView(console)
        content.addView(logs)
        content.addView(gap(14))

        val info = card()
        info.addView(text("DEVICE & CONFIGURATION", 13, green, true))
        info.addView(text("Device binding: Not configured\nLicense: Not verified\nAnnouncements: No new announcements", 13, Color.LTGRAY))
        content.addView(info)
        content.addView(gap(18))
        content.addView(text("This is the initial UI build. Bot engine and Firebase verification are not connected yet.", 11, Color.GRAY))
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun startBot() {
        val intent = Intent(this, BotService::class.java).setAction(BotService.ACTION_START)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        status.text = "●  SERVICE RUNNING"
        status.setTextColor(green)
        console.text = "Foreground service started.\nBot engine is not yet integrated."
    }

    private fun stopBot() {
        stopService(Intent(this, BotService::class.java))
        status.text = "●  STOPPED"
        status.setTextColor(Color.rgb(248, 113, 113))
        console.text = "Service stopped by user."
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 7, 0, 7)
        }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(16, 13, 16, 13)
        setBackgroundColor(panel)
    }

    private fun gap(height: Int) = android.view.View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, height)
    }

    private fun actionButton(label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(22, 101, 52))
            isAllCaps = false
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 52).apply {
                topMargin = 7
            }
        }
}
