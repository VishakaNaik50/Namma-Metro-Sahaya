package com.nammametro.sahaya.ui

import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.nammametro.sahaya.R

class KotlinDropdownAdapter(context: Context, items: List<String>) : ArrayAdapter<String>(context, 0, items) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return row(position, convertView)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return row(position, convertView)
    }

    private fun row(position: Int, convertView: View?): TextView {
        return (convertView as? TextView ?: TextView(context).apply {
            minHeight = context.dp(58)
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(context.dp(18), context.dp(12), context.dp(18), context.dp(12))
            textSize = 20f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(24, 24, 28))
            setBackgroundColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }).apply {
            text = getItem(position).orEmpty()
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        }
    }
}
