package com.nammametro.sahaya.ui

import android.graphics.Typeface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.MetroLine
import com.nammametro.sahaya.data.Station
import com.nammametro.sahaya.utils.ImageResolver

class RouteStationAdapter(
    private val stations: List<Station>,
    private val interchangeIds: Set<String>,
    private val languageCode: String
) : RecyclerView.Adapter<RouteStationAdapter.RouteViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteViewHolder {
        val context = parent.context
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(context.dp(12), context.dp(12), context.dp(12), context.dp(12))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.WHITE, Color.rgb(247, 252, 248))
            ).apply {
                cornerRadius = context.dp(8).toFloat()
                setStroke(context.dp(1), Color.rgb(226, 220, 235))
            }
            elevation = context.dp(3).toFloat()
        }
        root.layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            setMargins(context.dp(2), context.dp(6), context.dp(2), context.dp(6))
        }
        return RouteViewHolder(root)
    }

    override fun onBindViewHolder(holder: RouteViewHolder, position: Int) {
        holder.bind(stations[position], interchangeIds.contains(stations[position].id), languageCode)
    }

    override fun getItemCount(): Int = stations.size

    class RouteViewHolder(private val root: LinearLayout) : RecyclerView.ViewHolder(root) {
        private val image = ImageView(root.context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        private val name = TextView(root.context).apply {
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(root.context, R.color.text_primary))
            maxLines = 3
        }
        private val interchange = TextView(root.context).apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(root.context, android.R.color.white))
            setBackgroundResource(R.drawable.bg_interchange)
            setPadding(root.context.dp(10), root.context.dp(4), root.context.dp(10), root.context.dp(4))
            visibility = View.GONE
        }
        private val lineChip = TextView(root.context).apply {
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(root.context.dp(16), root.context.dp(8), root.context.dp(16), root.context.dp(8))
        }

        init {
            root.addView(image, LinearLayout.LayoutParams(root.context.dp(104), root.context.dp(104)))
            val textColumn = LinearLayout(root.context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(root.context.dp(12), 0, 0, 0)
                addView(name)
                addView(interchange)
                addView(lineChip, LinearLayout.LayoutParams(root.context.dp(150), root.context.dp(48)).apply {
                    topMargin = root.context.dp(8)
                })
            }
            root.addView(textColumn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }

        fun bind(station: Station, isInterchange: Boolean, languageCode: String) {
            val context = root.context
            image.setImageResource(ImageResolver.stationImage(context, station))
            name.text = station.displayName(languageCode)
            interchange.visibility = if (isInterchange) View.VISIBLE else View.GONE
            interchange.text = context.getString(R.string.interchange)
            lineChip.text = if (station.line == MetroLine.INTERCHANGE) {
                if (languageCode == "kn") "ಬದಲಾವಣೆ" else "Change"
            } else {
                station.line.raw.replaceFirstChar { it.uppercase() }
            }
            val background = when (station.line) {
                MetroLine.GREEN -> R.drawable.bg_green_chip
                MetroLine.YELLOW -> R.drawable.bg_yellow_chip
                else -> R.drawable.bg_purple_chip
            }
            lineChip.setBackgroundResource(background)
            lineChip.setTextColor(ContextCompat.getColor(context, if (station.line == MetroLine.YELLOW) R.color.text_primary else android.R.color.white))
        }
    }
}
