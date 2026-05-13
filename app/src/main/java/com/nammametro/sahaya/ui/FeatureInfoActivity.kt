package com.nammametro.sahaya.ui

import android.os.Bundle
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.nammametro.sahaya.R
import com.nammametro.sahaya.utils.LocaleHelper

class FeatureInfoActivity : BaseLocalizedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mode = intent.getStringExtra(EXTRA_MODE).orEmpty()
        val kn = LocaleHelper.currentLanguage(this) == "kn"
        setContentView(KotlinUi.scrollScreen(this) {
            when (mode) {
                MODE_MAJESTIC -> majestic(kn)
                MODE_ROUTE_PACK -> routePack(kn)
                MODE_CROWD -> crowd(kn)
                MODE_FACILITIES -> facilities(kn)
                MODE_WOMEN -> women(kn)
                MODE_QR_LINK -> officialTicket(kn)
                MODE_ADMIN -> admin(kn)
                else -> {
                    header(getString(R.string.app_name))
                    bodyCard(getString(R.string.tagline))
                }
            }
        })
    }

    private fun android.widget.LinearLayout.majestic(kn: Boolean) {
        header(if (kn) "ಮೆಜೆಸ್ಟಿಕ್ ವಿಶೇಷ" else "Majestic Special")
        val purple = ContextCompat.getColor(context, R.color.metro_purple)
        val green = ContextCompat.getColor(context, R.color.metro_green)
        featureCard(if (kn) "Purple → Green" else "Purple → Green", if (kn) "Interchange / Green Line ಬೋರ್ಡ್ ನೋಡಿ. ಹಸಿರು ಸೂಚನೆಗಳನ್ನು ಅನುಸರಿಸಿ." else "Follow Interchange / Green Line boards and green floor/sign markings.", purple)
        featureCard(if (kn) "Green → Purple" else "Green → Purple", if (kn) "Purple Line ಬೋರ್ಡ್ ನೋಡಿ. Whitefield ಅಥವಾ Challaghatta ದಿಕ್ಕು ಪರಿಶೀಲಿಸಿ." else "Follow Purple Line boards. Check direction: Whitefield or Challaghatta.", green)
        featureCard("Gate 3", if (kn) "KSRTC Bus Stand ಗೆ ಹೋಗಲು Gate 3 ಬಳಸಿ." else "Use Gate 3 for KSRTC Bus Stand.", purple)
        featureCard("Gate 5", if (kn) "BMTC City Bus Stand ಗೆ Gate 5 ಬಳಸಿ." else "Use Gate 5 for BMTC City Bus Stand.", green)
        button(if (kn) "ನಾನು ಮೆಜೆಸ್ಟಿಕ್‌ನಲ್ಲಿ ಕಳೆದುಹೋಗಿದ್ದೇನೆ" else "I am lost at Majestic") {
            Toast.makeText(context, if (kn) "Customer Care ಅಥವಾ ಭದ್ರತಾ ಸಿಬ್ಬಂದಿಯನ್ನು ಕೇಳಿ." else "Ask Customer Care or security staff immediately.", Toast.LENGTH_LONG).show()
        }
    }

    private fun android.widget.LinearLayout.routePack(kn: Boolean) {
        header(if (kn) "ಆಫ್‌ಲೈನ್ ರೂಟ್ ಪ್ಯಾಕ್" else "Offline Route Pack")
        val purple = ContextCompat.getColor(context, R.color.metro_purple)
        featureCard(if (kn) "Route" else "Route", if (kn) "ನಿಲ್ದಾಣಗಳ ಮಾರ್ಗ ಮತ್ತು ಬದಲಾವಣೆ ನಿಲ್ದಾಣಗಳು ಆಫ್‌ಲೈನ್‌ನಲ್ಲಿ ಲಭ್ಯ." else "Station path and interchange information are available offline.", purple)
        featureCard(if (kn) "Fare + Time" else "Fare + Time", if (kn) "ದರ ಮತ್ತು ಪ್ರಯಾಣ ಸಮಯ ಸ್ಥಳೀಯ ಡೇಟಾದಿಂದ ತೋರಿಸಲಾಗುತ್ತದೆ." else "Fare and travel time are shown using local data.", ContextCompat.getColor(context, R.color.metro_green))
        featureCard(if (kn) "Exit Gates" else "Exit Gates", if (kn) "ಗಮ್ಯಸ್ಥಾನ ನಿಲ್ದಾಣದ ಗೇಟ್ ಮತ್ತು landmark ಮಾಹಿತಿ ಉಳಿದಿರುತ್ತದೆ." else "Destination gate and landmark guidance is saved locally.", purple)
        featureCard(if (kn) "Images + Voice" else "Images + Voice", if (kn) "ಚಿತ್ರ ಮಾರ್ಗದರ್ಶಿ ಮತ್ತು ಧ್ವನಿ ಸಹಾಯ ಇಂಟರ್ನೆಟ್ ಇಲ್ಲದಿದ್ದರೂ ಕೆಲಸ ಮಾಡುತ್ತದೆ." else "Visual guide and voice help work without internet.", ContextCompat.getColor(context, R.color.metro_yellow))
    }

    private fun android.widget.LinearLayout.crowd(kn: Boolean) {
        header(if (kn) "ಜನಸಂದಣಿ ಸಲಹೆಗಳು" else "Crowd Tips")
        val red = ContextCompat.getColor(context, R.color.error_red)
        val green = ContextCompat.getColor(context, R.color.metro_green)
        featureCard(if (kn) "Morning Rush" else "Morning Rush", if (kn) "8:00 AM - 10:30 AM: ಹೆಚ್ಚು ಜನ ಇರಬಹುದು." else "8:00 AM - 10:30 AM: Usually crowded.", red)
        featureCard(if (kn) "Best Time" else "Best Time", if (kn) "11:00 AM - 4:00 PM: ಮೊದಲ ಪ್ರಯಾಣಿಕರಿಗೆ ಸುಲಭ ಸಮಯ." else "11:00 AM - 4:00 PM: Easier time for first-time users.", green)
        featureCard(if (kn) "Evening Rush" else "Evening Rush", if (kn) "5:30 PM - 8:30 PM: ಬಾಗಿಲಿನ ಬಳಿ ನಿಲ್ಲಬೇಡಿ." else "5:30 PM - 8:30 PM: Avoid standing near doors.", red)
    }

    private fun android.widget.LinearLayout.facilities(kn: Boolean) {
        header(if (kn) "ನಿಲ್ದಾಣ ಸೌಲಭ್ಯಗಳು" else "Station Facilities")
        val purple = ContextCompat.getColor(context, R.color.metro_purple)
        listOf(
            (if (kn) "Lift" else "Lift") to (if (kn) "ಹಿರಿಯರು ಮತ್ತು ಅಂಗವಿಕಲರಿಗೆ ಉಪಯುಕ್ತ." else "Useful for elderly and differently abled users."),
            (if (kn) "Escalator" else "Escalator") to (if (kn) "ಹಳದಿ ರೇಖೆಯ ಒಳಗೆ ನಿಲ್ಲಿ." else "Stand inside the yellow line."),
            (if (kn) "Ticket Counter" else "Ticket Counter") to (if (kn) "ಗಮ್ಯಸ್ಥಾನ ಹೇಳಿ ಟೋಕನ್ ಪಡೆಯಿರಿ." else "Say destination and collect token."),
            (if (kn) "Customer Care" else "Customer Care") to (if (kn) "ಗೊಂದಲವಾದರೆ ಇಲ್ಲಿ ಸಹಾಯ ಕೇಳಿ." else "Ask here when confused."),
            (if (kn) "Toilet / Parking" else "Toilet / Parking") to (if (kn) "ಕೆಲವು ನಿಲ್ದಾಣಗಳಲ್ಲಿ ಲಭ್ಯ." else "Available at selected stations.")
        ).forEach { featureCard(it.first, it.second, purple) }
    }

    private fun android.widget.LinearLayout.women(kn: Boolean) {
        header(if (kn) "ಮಹಿಳೆ / ಹಿರಿಯರ ಸಹಾಯ" else "Women / Senior Help")
        val green = ContextCompat.getColor(context, R.color.metro_green)
        val red = ContextCompat.getColor(context, R.color.error_red)
        featureCard(if (kn) "Safety Checklist" else "Safety Checklist", if (kn) "ಖಾಲಿ ಬೋಗಿಯಲ್ಲಿ ಒಬ್ಬರೇ ನಿಲ್ಲಬೇಡಿ. ಸಿಬ್ಬಂದಿ ಹತ್ತಿರಿರಿ." else "Avoid standing alone in an empty coach. Stay near staff or families.", green)
        featureCard(if (kn) "Ask Staff" else "Ask Staff", if (kn) "Customer Care, security ಅಥವಾ police help desk ಬಳಸಿ." else "Use Customer Care, security or police help desk.", green)
        featureCard(if (kn) "Emergency" else "Emergency", if (kn) "112 ಅಥವಾ 1091 ತುರ್ತು ಸಂಖ್ಯೆಗೆ ಕರೆ ಮಾಡಿ." else "Call 112 or 1091 in emergency.", red)
    }

    private fun android.widget.LinearLayout.officialTicket(kn: Boolean) {
        header(if (kn) "ಅಧಿಕೃತ ಟಿಕೆಟ್ ಆಯ್ಕೆಗಳು" else "Official Ticket Options")
        val purple = ContextCompat.getColor(context, R.color.metro_purple)
        featureCard(if (kn) "QR Ticket" else "QR Ticket", if (kn) "ಅಧಿಕೃತ Namma Metro/BMRCL ಬೆಂಬಲಿತ ಮಾರ್ಗಗಳಿಂದ ಮಾತ್ರ ಬಳಸಿ." else "Use only official Namma Metro/BMRCL-supported channels.", purple)
        featureCard(if (kn) "Smart Card" else "Smart Card", if (kn) "ಗೇಟ್‌ನಲ್ಲಿ ಕಾರ್ಡ್ ಟ್ಯಾಪ್ ಮಾಡಿ. ಬ್ಯಾಲೆನ್ಸ್ ಪರಿಶೀಲಿಸಿ." else "Tap card at gate. Check balance before travel.", ContextCompat.getColor(context, R.color.metro_green))
        featureCard(if (kn) "Token" else "Token", if (kn) "ಕೌಂಟರ್‌ನಲ್ಲಿ ಗಮ್ಯಸ್ಥಾನ ಹೇಳಿ ಟೋಕನ್ ಪಡೆಯಿರಿ." else "Say destination at counter and collect token.", purple)
    }

    private fun android.widget.LinearLayout.admin(kn: Boolean) {
        header(if (kn) "ಅಡ್ಮಿನ್ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್" else "Admin Dashboard")
        val purple = ContextCompat.getColor(context, R.color.metro_purple)
        featureCard(if (kn) "Stations" else "Stations", if (kn) "ಸ್ಥಳೀಯ JSON ಮೂಲಕ ನಿಲ್ದಾಣ ಮಾಹಿತಿ." else "Station information managed through local JSON.", purple)
        featureCard(if (kn) "Exits" else "Exits", if (kn) "ಗೇಟ್ ಮತ್ತು landmark ಡೇಟಾ ಅಪ್‌ಡೇಟ್ ಮಾಡಬಹುದು." else "Gate and landmark data can be updated.", ContextCompat.getColor(context, R.color.metro_green))
        featureCard(if (kn) "Reports" else "Reports", if (kn) "ಬಳಕೆದಾರರ ತಪ್ಪು ಮಾಹಿತಿ ವರದಿ ಆಫ್‌ಲೈನ್ ಉಳಿಯುತ್ತದೆ." else "User wrong-data reports are stored offline.", purple)
        featureCard(if (kn) "Photos / Fares" else "Photos / Fares", if (kn) "ಚಿತ್ರಗಳು ಮತ್ತು ದರ ಡೇಟಾ ಭವಿಷ್ಯದಲ್ಲಿ ಪರಿಶೀಲಿಸಿ ಅಪ್‌ಡೇಟ್ ಮಾಡಬಹುದು." else "Photos and fare data can be verified and updated in future.", ContextCompat.getColor(context, R.color.metro_yellow))
    }

    companion object {
        const val EXTRA_MODE = "mode"
        const val MODE_MAJESTIC = "majestic"
        const val MODE_ROUTE_PACK = "route_pack"
        const val MODE_CROWD = "crowd"
        const val MODE_FACILITIES = "facilities"
        const val MODE_WOMEN = "women"
        const val MODE_QR_LINK = "qr_link"
        const val MODE_ADMIN = "admin"
    }
}
