package com.nammametro.sahaya.ui

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.nammametro.sahaya.R

class SplashActivity : BaseLocalizedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_splash)
            setPadding(dp(24), dp(24), dp(24), dp(24))
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.ic_metro_logo)
            scaleX = 0.82f
            scaleY = 0.82f
        }
        val appName = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 34f
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            alpha = 0f
            setTextColor(ContextCompat.getColor(this@SplashActivity, android.R.color.white))
        }
        val tagline = TextView(this).apply {
            text = getString(R.string.tagline)
            textSize = 22f
            gravity = Gravity.CENTER
            alpha = 0f
            setTextColor(0xFFF8EEFF.toInt())
        }
        root.addView(logo, LinearLayout.LayoutParams(dp(150), dp(120)))
        root.addView(appName)
        root.addView(tagline)
        setContentView(root)

        logo.animate().scaleX(1f).scaleY(1f).setDuration(850).start()
        appName.animate().alpha(1f).setStartDelay(250).setDuration(700).start()
        tagline.animate().alpha(1f).setStartDelay(450).setDuration(700).start()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 1700)
    }
}
