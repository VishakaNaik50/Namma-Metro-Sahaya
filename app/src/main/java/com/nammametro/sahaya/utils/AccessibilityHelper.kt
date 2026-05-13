package com.nammametro.sahaya.utils

import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.edit
import com.nammametro.sahaya.R

object AccessibilityHelper {
    private const val PREFS = "accessibility"
    private const val KEY_LARGE_TEXT = "large_text"
    private const val KEY_HIGH_CONTRAST = "high_contrast"

    fun setLargeText(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putBoolean(KEY_LARGE_TEXT, enabled) }
    }

    fun setHighContrast(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putBoolean(KEY_HIGH_CONTRAST, enabled) }
    }

    fun isLargeText(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_LARGE_TEXT, false)

    fun isHighContrast(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_HIGH_CONTRAST, false)

    fun apply(context: Context, root: View) {
        val largeText = isLargeText(context)
        val highContrast = isHighContrast(context)
        applyRecursive(context, root, largeText, highContrast)
    }

    private fun applyRecursive(context: Context, view: View, largeText: Boolean, highContrast: Boolean) {
        if (highContrast) {
            view.setBackgroundColor(Color.WHITE)
        }
        if (view is TextView) {
            if (largeText) view.textSize = view.textSize / context.resources.displayMetrics.scaledDensity + 3f
            if (highContrast) view.setTextColor(context.getColor(R.color.text_primary))
        }
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                applyRecursive(context, view.getChildAt(index), largeText, highContrast)
            }
        }
    }
}
