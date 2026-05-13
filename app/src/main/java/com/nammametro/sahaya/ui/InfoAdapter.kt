package com.nammametro.sahaya.ui

import android.graphics.Typeface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.nammametro.sahaya.R

data class InfoItem(val title: String, val body: String)

class InfoAdapter(private var items: List<InfoItem>) : RecyclerView.Adapter<InfoAdapter.InfoViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InfoViewHolder {
        val context = parent.context
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(16), context.dp(16), context.dp(16), context.dp(16))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.WHITE, Color.rgb(250, 247, 255))
            ).apply {
                cornerRadius = context.dp(8).toFloat()
                setStroke(context.dp(1), Color.rgb(226, 220, 235))
            }
            elevation = context.dp(3).toFloat()
        }
        root.layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            setMargins(context.dp(2), context.dp(6), context.dp(2), context.dp(6))
        }
        return InfoViewHolder(root)
    }

    override fun onBindViewHolder(holder: InfoViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<InfoItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class InfoViewHolder(private val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        private val title = TextView(root.context).apply {
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(root.context, R.color.metro_purple))
        }
        private val body = TextView(root.context).apply {
            textSize = 18f
            setTextColor(ContextCompat.getColor(root.context, R.color.text_primary))
        }

        init {
            root.addView(title)
            root.addView(body)
        }

        fun bind(item: InfoItem) {
            title.text = item.title
            body.text = item.body
        }
    }
}
