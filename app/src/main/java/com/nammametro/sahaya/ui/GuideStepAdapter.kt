package com.nammametro.sahaya.ui

import android.graphics.Typeface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.GuideStep

class GuideStepAdapter(private val steps: List<GuideStep>) : RecyclerView.Adapter<GuideStepAdapter.StepViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StepViewHolder {
        val context = parent.context
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(12), context.dp(12), context.dp(12), context.dp(12))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.WHITE, Color.rgb(250, 247, 255))
            ).apply {
                cornerRadius = context.dp(8).toFloat()
                setStroke(context.dp(1), Color.rgb(226, 220, 235))
            }
            elevation = context.dp(4).toFloat()
        }
        root.layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            setMargins(context.dp(2), context.dp(6), context.dp(2), context.dp(6))
        }
        return StepViewHolder(root)
    }

    override fun onBindViewHolder(holder: StepViewHolder, position: Int) = holder.bind(steps[position], position)

    override fun getItemCount(): Int = steps.size

    class StepViewHolder(private val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        private val image = ImageView(root.context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        private val title = TextView(root.context).apply {
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(root.context, R.color.metro_purple))
            setPadding(0, root.context.dp(10), 0, root.context.dp(2))
        }
        private val description = TextView(root.context).apply {
            textSize = 18f
            setTextColor(ContextCompat.getColor(root.context, R.color.text_primary))
        }

        init {
            root.addView(image, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, root.context.dp(170)))
            root.addView(title)
            root.addView(description)
        }

        fun bind(step: GuideStep, position: Int) {
            image.setImageResource(step.imageRes)
            title.text = "${position + 1}. ${step.title}"
            description.text = step.description
        }
    }
}
