package com.nammametro.sahaya.ui

import android.os.Bundle
import com.nammametro.sahaya.R
import com.nammametro.sahaya.utils.LocaleHelper

class FavoritesActivity : BaseLocalizedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("favorites", MODE_PRIVATE)
        val emptyText = if (LocaleHelper.currentLanguage(this) == "kn") {
            "ಇನ್ನೂ ಯಾವುದೇ ಮೆಚ್ಚಿನ ಮಾರ್ಗವನ್ನು ಉಳಿಸಿಲ್ಲ."
        } else {
            getString(R.string.no_favorites)
        }
        val body = prefs.getStringSet("routes", emptySet())
            .orEmpty()
            .ifEmpty { setOf(emptyText) }
            .joinToString(separator = "\n\n")

        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.favorites))
            bodyCard(body)
        })
    }
}
