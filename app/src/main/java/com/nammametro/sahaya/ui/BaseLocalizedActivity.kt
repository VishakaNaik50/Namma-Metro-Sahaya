package com.nammametro.sahaya.ui

import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.nammametro.sahaya.utils.AccessibilityHelper
import com.nammametro.sahaya.utils.LocaleHelper

open class BaseLocalizedActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        window.decorView.rootView.findViewById<View?>(com.nammametro.sahaya.R.id.backButton)?.setOnClickListener {
            finish()
        }
        window.decorView.rootView?.let { AccessibilityHelper.apply(this, it) }
    }

    protected fun refreshAccessibility(root: View) {
        AccessibilityHelper.apply(this, root)
    }
}
