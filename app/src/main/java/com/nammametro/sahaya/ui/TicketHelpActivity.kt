package com.nammametro.sahaya.ui

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.nammametro.sahaya.R
import com.nammametro.sahaya.utils.LocaleHelper
import java.util.Locale

class TicketHelpActivity : BaseLocalizedActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ready = false
    private lateinit var language: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        language = LocaleHelper.currentLanguage(this)
        tts = TextToSpeech(this, this)
        val kn = language == "kn"
        val purple = ContextCompat.getColor(this, R.color.metro_purple)
        val green = ContextCompat.getColor(this, R.color.metro_green)
        val yellow = ContextCompat.getColor(this, R.color.metro_yellow)

        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.qr_ticket_help))
            featureCard(
                if (kn) "1. ಟಿಕೆಟ್ ಕೌಂಟರ್" else "1. Ticket Counter",
                if (kn) "ಗಮ್ಯಸ್ಥಾನ ನಿಲ್ದಾಣದ ಹೆಸರನ್ನು ಸ್ಪಷ್ಟವಾಗಿ ಹೇಳಿ. ದರ ಪಾವತಿಸಿ ಟೋಕನ್ ಪಡೆಯಿರಿ." else "Say your destination station clearly. Pay the fare and collect the token.",
                purple
            )
            featureCard(
                if (kn) "2. ಎಂಟ್ರಿ ಗೇಟ್" else "2. Entry Gate",
                if (kn) "ಟೋಕನ್ ಅಥವಾ QR ಅನ್ನು ಗೇಟ್‌ನ ಸ್ಕ್ಯಾನರ್ ಬಳಿ ತೋರಿಸಿ. ಗೇಟ್ ತೆರೆದ ನಂತರ ಒಳಗೆ ಹೋಗಿ." else "Show your token or QR near the gate scanner. Enter only after the gate opens.",
                green
            )
            featureCard(
                if (kn) "3. ಟೋಕನ್ vs QR" else "3. Token vs QR",
                if (kn) "ಟೋಕನ್ ಕೌಂಟರ್‌ನಲ್ಲಿ ಸಿಗುತ್ತದೆ. QR ಟಿಕೆಟ್ ಅಧಿಕೃತ Namma Metro/BMRCL ಬೆಂಬಲಿತ ಮಾರ್ಗಗಳಿಂದ ಮಾತ್ರ ಬಳಸಿ." else "Token is collected at the counter. QR ticket should be used only through official Namma Metro/BMRCL-supported channels.",
                yellow
            )
            featureCard(
                if (kn) "4. ನಿರ್ಗಮನ" else "4. Exit",
                if (kn) "ಹೊರಗೆ ಹೋಗುವಾಗ ಟೋಕನ್ ಅನ್ನು ಗೇಟ್‌ನಲ್ಲಿ ಹಾಕಿ ಅಥವಾ QR ಅನ್ನು ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ." else "At exit, drop/tap the token or scan the QR again at the exit gate.",
                purple
            )
            button(if (kn) "ಧ್ವನಿಯಲ್ಲಿ ಕೇಳಿ" else "Speak Instructions") { speakInstructions() }
            button(if (kn) "ನನಗೆ ಗೊಂದಲವಾಗಿದೆ" else "I am confused", outlined = true) {
                Toast.makeText(this@TicketHelpActivity, if (kn) "ಕಸ್ಟಮರ್ ಕೇರ್ ಕೌಂಟರ್‌ನಲ್ಲಿರುವ ಸಿಬ್ಬಂದಿಯನ್ನು ಕೇಳಿ." else "Ask staff at the customer care counter.", Toast.LENGTH_LONG).show()
            }
        })
    }

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        tts?.language = if (language == "kn") Locale("kn", "IN") else Locale.US
    }

    private fun speakInstructions() {
        if (!ready) {
            Toast.makeText(this, R.string.loading, Toast.LENGTH_SHORT).show()
            return
        }
        val text = if (language == "kn") {
            "ಟಿಕೆಟ್ ಕೌಂಟರ್‌ಗೆ ಹೋಗಿ. ಗಮ್ಯಸ್ಥಾನ ಹೇಳಿ. ಟೋಕನ್ ಪಡೆದು ಗೇಟ್‌ನಲ್ಲಿ ಟ್ಯಾಪ್ ಮಾಡಿ. ಹೊರಗೆ ಹೋಗುವಾಗ ಟೋಕನ್ ಬಳಸಿ."
        } else {
            "Go to the ticket counter. Say your destination. Collect token and tap at the gate. Use the token again while exiting."
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ticket_help")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
