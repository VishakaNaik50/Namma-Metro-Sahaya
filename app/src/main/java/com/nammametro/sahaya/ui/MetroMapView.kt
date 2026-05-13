package com.nammametro.sahaya.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import kotlin.math.max
import kotlin.math.min
import com.nammametro.sahaya.R

class MetroMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 16f
        strokeCap = Paint.Cap.ROUND
    }
    private val stationPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val stationBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.text_primary)
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.text_primary)
        textSize = 24f
        typeface = Typeface.DEFAULT_BOLD
    }
    private val smallTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.text_primary)
        textSize = 21f
        typeface = Typeface.DEFAULT_BOLD
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val scale = min(w / 720f, h / 760f).coerceIn(0.80f, 1.15f)
        textPaint.textSize = 24f * scale
        smallTextPaint.textSize = 20f * scale
        linePaint.strokeWidth = 14f * scale
        stationBorderPaint.strokeWidth = 3f * scale

        val purpleY = 170f * scale
        val greenX = w * 0.50f
        val yellowY = 485f * scale
        val left = max(70f, w * 0.10f)
        val right = w - left
        val top = 78f * scale
        val bottom = h - (130f * scale)

        canvas.drawColor(context.getColor(R.color.surface_warm))

        linePaint.color = context.getColor(R.color.metro_purple)
        canvas.drawLine(left, purpleY, right, purpleY, linePaint)
        drawStations(canvas, listOf(
            left to purpleY, w * 0.22f to purpleY, w * 0.36f to purpleY, greenX to purpleY,
            w * 0.64f to purpleY, w * 0.78f to purpleY, right to purpleY
        ))
        drawLabel(canvas, "Whitefield", left, purpleY - 46f * scale, Paint.Align.LEFT)
        drawLabel(canvas, "MG Road", w * 0.36f, purpleY - 46f * scale, Paint.Align.CENTER)
        drawLabel(canvas, "Majestic", greenX + 18f * scale, purpleY - 46f * scale, Paint.Align.LEFT)
        drawLabel(canvas, "Challaghatta", right, purpleY - 46f * scale, Paint.Align.RIGHT)

        linePaint.color = context.getColor(R.color.metro_green)
        canvas.drawLine(greenX, top, greenX, bottom, linePaint)
        drawStations(canvas, listOf(
            greenX to top, greenX to purpleY, greenX to 305f * scale, greenX to 400f * scale, greenX to yellowY, greenX to bottom
        ))
        drawLabel(canvas, "Madavara", greenX + 32f * scale, top + 12f * scale, Paint.Align.LEFT)
        drawLabel(canvas, "Lalbagh", greenX + 32f * scale, 400f * scale, Paint.Align.LEFT)
        drawLabel(canvas, "RV Road", greenX + 32f * scale, yellowY - 28f * scale, Paint.Align.LEFT)
        drawLabel(canvas, "Silk Institute", greenX + 32f * scale, bottom + 5f * scale, Paint.Align.LEFT)

        linePaint.color = context.getColor(R.color.metro_yellow)
        canvas.drawLine(greenX, yellowY, right, yellowY, linePaint)
        val jayadevaX = w * 0.64f
        val electronicX = w * 0.79f
        val bommasandraX = right
        drawStations(canvas, listOf(
            greenX to yellowY, jayadevaX to yellowY, electronicX to yellowY, w * 0.90f to yellowY, bommasandraX to yellowY
        ))
        drawLabel(canvas, "Jayadeva", jayadevaX, yellowY - 34f * scale, Paint.Align.CENTER)
        drawTwoLineLabel(canvas, "Electronic", "City", electronicX, yellowY + 54f * scale)
        drawLabel(canvas, "Bommasandra", bommasandraX, yellowY - 34f * scale, Paint.Align.RIGHT)

        drawLegend(canvas, left, h - 42f * scale, right)
    }

    private fun drawStations(canvas: Canvas, stations: List<Pair<Float, Float>>) {
        val radius = max(10f, 13f * min(width / 720f, height / 760f))
        stations.forEach { (x, y) ->
            canvas.drawCircle(x, y, radius, stationPaint)
            canvas.drawCircle(x, y, radius, stationBorderPaint)
        }
    }

    private fun drawLabel(canvas: Canvas, text: String, x: Float, y: Float, align: Paint.Align = Paint.Align.LEFT) {
        textPaint.textAlign = align
        canvas.drawText(text, x, y, textPaint)
    }

    private fun drawTwoLineLabel(canvas: Canvas, line1: String, line2: String, x: Float, y: Float) {
        smallTextPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(line1, x, y, smallTextPaint)
        canvas.drawText(line2, x, y + smallTextPaint.textSize + 3f, smallTextPaint)
    }

    private fun drawLegend(canvas: Canvas, x: Float, y: Float, right: Float) {
        val labels = listOf(
            context.getColor(R.color.metro_purple) to "Purple Line",
            context.getColor(R.color.metro_green) to "Green Line",
            context.getColor(R.color.metro_yellow) to "Yellow Line"
        )
        val itemWidth = (right - x) / labels.size
        var cursor = x
        smallTextPaint.textAlign = Paint.Align.LEFT
        labels.forEach { (color, label) ->
            linePaint.color = color
            canvas.drawLine(cursor, y, cursor + 48f, y, linePaint)
            canvas.drawText(label, cursor + 60f, y + 8f, smallTextPaint)
            cursor += itemWidth
        }
    }
}
