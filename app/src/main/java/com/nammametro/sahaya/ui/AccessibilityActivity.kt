package com.nammametro.sahaya.ui

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import com.nammametro.sahaya.R
import com.nammametro.sahaya.utils.AccessibilityHelper
import com.nammametro.sahaya.utils.LocaleHelper

class AccessibilityActivity : BaseLocalizedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        var preview: TextView? = null
        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.accessibility_mode))
            val largeTextSwitch = KotlinUi.switchRow(this@AccessibilityActivity, getString(R.string.extra_large_text))
            val highContrastSwitch = KotlinUi.switchRow(this@AccessibilityActivity, getString(R.string.high_contrast))
            addView(largeTextSwitch)
            addView(highContrastSwitch)
            preview = bodyCard(
                if (LocaleHelper.currentLanguage(this@AccessibilityActivity) == "kn") {
                    "ಪೂರ್ವವೀಕ್ಷಣೆ: ಸರಿಯಾದ ಲೈನ್ ತೆಗೆದುಕೊಳ್ಳಿ ಮತ್ತು ನಿಲ್ದಾಣದ ಫಲಕಗಳನ್ನು ಅನುಸರಿಸಿ."
                } else {
                    "Preview: Take the correct line and follow the station boards."
                }
            )
            largeTextSwitch.isChecked = AccessibilityHelper.isLargeText(this@AccessibilityActivity)
            highContrastSwitch.isChecked = AccessibilityHelper.isHighContrast(this@AccessibilityActivity)
            largeTextSwitch.setOnCheckedChangeListener { _, checked ->
                AccessibilityHelper.setLargeText(this@AccessibilityActivity, checked)
                preview?.textSize = if (checked) 28f else 20f
                refreshAccessibility(this)
            }
            highContrastSwitch.setOnCheckedChangeListener { _, checked ->
                AccessibilityHelper.setHighContrast(this@AccessibilityActivity, checked)
                preview?.setTextColor(if (checked) Color.BLACK else getColor(R.color.text_primary))
                preview?.setBackgroundColor(if (checked) Color.WHITE else getColor(R.color.surface_soft))
                refreshAccessibility(this)
            }
        })
    }
}
