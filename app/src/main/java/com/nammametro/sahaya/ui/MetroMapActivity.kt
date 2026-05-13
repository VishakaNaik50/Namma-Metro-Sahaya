package com.nammametro.sahaya.ui

import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import com.nammametro.sahaya.R
import com.nammametro.sahaya.utils.LocaleHelper

class MetroMapActivity : BaseLocalizedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val language = LocaleHelper.currentLanguage(this)
        val body = if (language == "kn") """
            ನೇರಳೆ ಲೈನ್
            Whitefield (Kadugodi) → KR Pura → Baiyappanahalli → Indiranagar → MG Road → Cubbon Park → Majestic → Vijayanagar → Mysore Road → Kengeri → Challaghatta

            ಹಸಿರು ಲೈನ್
            Madavara → Yeshwanthpur → Mantri Square → Majestic → KR Market → Lalbagh → Jayanagar → RV Road → Banashankari → Silk Institute

            ಹಳದಿ ಲೈನ್
            RV Road → Ragigudda → Jayadeva Hospital → BTM Layout → Central Silk Board → Electronic City → Bommasandra

            ಬದಲಾವಣೆ ನಿಲ್ದಾಣಗಳು
            Majestic: Purple ↔ Green
            RV Road: Green ↔ Yellow
        """.trimIndent() else """
            PURPLE LINE
            Whitefield (Kadugodi) → KR Pura → Baiyappanahalli → Indiranagar → MG Road → Cubbon Park → Majestic → Vijayanagar → Mysore Road → Kengeri → Challaghatta

            GREEN LINE
            Madavara → Yeshwanthpur → Mantri Square → Majestic → KR Market → Lalbagh → Jayanagar → RV Road → Banashankari → Silk Institute

            YELLOW LINE
            RV Road → Ragigudda → Jayadeva Hospital → BTM Layout → Central Silk Board → Electronic City → Bommasandra

            INTERCHANGE
            Majestic: Purple ↔ Green
            RV Road: Green ↔ Yellow
        """.trimIndent()

        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.offline_map))
            addView(MetroMapView(this@MetroMapActivity).apply {
                setBackgroundResource(R.drawable.bg_card)
                elevation = dp(4).toFloat()
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(760)).apply {
                topMargin = dp(16)
            })
            bodyCard(body, 18f)
        })
    }
}
