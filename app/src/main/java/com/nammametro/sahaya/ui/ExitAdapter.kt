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
import com.nammametro.sahaya.data.ExitInfo

class ExitAdapter(
    private var exits: List<ExitInfo>,
    private val languageCode: String
) : RecyclerView.Adapter<ExitAdapter.ExitViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExitViewHolder {
        val context = parent.context
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(16), context.dp(16), context.dp(16), context.dp(16))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.WHITE, Color.rgb(240, 250, 244))
            ).apply {
                cornerRadius = context.dp(8).toFloat()
                setStroke(context.dp(1), Color.rgb(210, 230, 216))
            }
            elevation = context.dp(3).toFloat()
        }
        root.layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            setMargins(context.dp(2), context.dp(6), context.dp(2), context.dp(6))
        }
        return ExitViewHolder(root)
    }

    override fun onBindViewHolder(holder: ExitViewHolder, position: Int) = holder.bind(exits[position], languageCode)

    override fun getItemCount(): Int = exits.size

    fun submitList(newExits: List<ExitInfo>) {
        exits = newExits
        notifyDataSetChanged()
    }

    class ExitViewHolder(private val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        private val gate = TextView(root.context).apply {
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(root.context, R.color.metro_purple))
        }
        private val destination = TextView(root.context).apply {
            textSize = 20f
            setTextColor(ContextCompat.getColor(root.context, R.color.text_primary))
        }

        init {
            root.addView(gate)
            root.addView(destination)
        }

        fun bind(exit: ExitInfo, languageCode: String) {
            gate.text = "${root.context.getString(R.string.gate)} ${exit.gate}"
            destination.text = "→ ${exit.destination(languageCode)}"
        }
    }
}
