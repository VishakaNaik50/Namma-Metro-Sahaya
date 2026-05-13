package com.nammametro.sahaya.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.content.ContextCompat
import com.nammametro.sahaya.R
import com.nammametro.sahaya.utils.LocaleHelper

class EmergencyActivity : BaseLocalizedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val kn = LocaleHelper.currentLanguage(this) == "kn"
        val red = ContextCompat.getColor(this, R.color.error_red)
        val green = ContextCompat.getColor(this, R.color.metro_green)
        val purple = ContextCompat.getColor(this, R.color.metro_purple)

        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.emergency_help))
            featureCard(
                if (kn) "ಮೊದಲು ಏನು ಮಾಡಬೇಕು?" else "What to do first?",
                if (kn) "ಗಾಬರಿಯಾಗಬೇಡಿ. ಹಳದಿ ರೇಖೆಯ ಹಿಂದೆ ನಿಲ್ಲಿ. ಹತ್ತಿರದ ಸಿಬ್ಬಂದಿ ಅಥವಾ Customer Care ಕೌಂಟರ್‌ಗೆ ಹೋಗಿ." else "Do not panic. Stand behind the yellow line. Go to the nearest staff member or Customer Care counter.",
                red
            )
            featureCard(
                if (kn) "ಸುರಕ್ಷತಾ ನಿಯಮಗಳು" else "Safety Checklist",
                if (kn) "ಟ್ರ್ಯಾಕ್ ಪ್ರದೇಶಕ್ಕೆ ಹೋಗಬೇಡಿ. ಬಾಗಿಲಿನ ಬಳಿ ನಿಲ್ಲಬೇಡಿ. ಸಾರ್ವಜನಿಕ ಘೋಷಣೆಗಳನ್ನು ಅನುಸರಿಸಿ." else "Do not enter track area. Do not stand near doors. Follow public announcements.",
                purple
            )
            button(if (kn) "Metro Help: 1800-425-12345" else "Metro Help: 1800-425-12345") { dial("180042512345") }
            button(if (kn) "Police / Emergency: 112" else "Police / Emergency: 112", outlined = true) { dial("112") }
            button(if (kn) "Ambulance: 108" else "Ambulance: 108", outlined = true) { dial("108") }
            button(if (kn) "Women Helpline: 1091" else "Women Helpline: 1091", outlined = true) { dial("1091") }
            featureCard(
                if (kn) "ಪ್ಯಾನಿಕ್ ಸಹಾಯ" else "Panic Help",
                if (kn) "ಈ ಬಟನ್ ಒತ್ತಿದಾಗ ಫೋನ್ ಕಂಪಿಸುತ್ತದೆ ಮತ್ತು ತುರ್ತು ಸಂಖ್ಯೆಗಳು ನೆನಪಾಗುತ್ತವೆ." else "This button vibrates the phone and reminds the user of emergency options.",
                green
            )
            button(if (kn) "Help Me" else "Help Me") { vibrate() }
        })
    }

    private fun dial(number: String) {
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    }

    private fun vibrate() {
        val vibrator = getSystemService(Vibrator::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(450, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(450)
        }
    }
}
