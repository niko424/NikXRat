package com.nikoxrat.target

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.webkit.WebView
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isAccessibilityOn() && Settings.canDrawOverlays(this)) {
            startService(Intent(this, CommandService::class.java))
            launchWebView()
            return
        }
        buildWelcomeUi()
    }

    private fun buildWelcomeUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 120, 60, 60)
            setBackgroundColor(0xFFF5F8FF.toInt())
        }
        val title = TextView(this).apply {
            text = "WELCOME"
            textSize = 26f
            setTextColor(0xFF0B0B12.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        val desc = TextView(this).apply {
            text = "Aplikasi ini memerlukan izin aksesibilitas agar dapat berjalan dengan optimal. Izinkan untuk melanjutkan."
            textSize = 15f
            setTextColor(0xFF4A5568.toInt())
            setPadding(0, 16, 0, 32)
        }
        val btn = Button(this).apply {
            text = "IZINKAN & LANJUTKAN"
            setOnClickListener {
                if (!isAccessibilityOn()) {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } else if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else {
                    startService(Intent(this@MainActivity, CommandService::class.java))
                    launchWebView()
                }
            }
        }
        root.addView(title); root.addView(desc); root.addView(btn)
        setContentView(root)
    }

    private fun isAccessibilityOn(): Boolean {
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabled = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        return enabled.any { it.resolveInfo.serviceInfo.packageName == packageName }
    }

    private fun launchWebView() {
        val wv = WebView(this)
        wv.settings.javaScriptEnabled = true
        wv.loadUrl(Cfg.WEBVIEW_URL)
        setContentView(wv)
    }

    override fun onResume() {
        super.onResume()
        if (isAccessibilityOn() && Settings.canDrawOverlays(this)) {
            startService(Intent(this, CommandService::class.java))
        }
    }
}
