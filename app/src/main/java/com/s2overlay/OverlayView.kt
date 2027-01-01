package com.s2overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class OverlayView(context: Context) : View(context) {

    private var boxes: List<VisionDetector.Box> = emptyList()

    private val boxPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }
    private val linePaint = Paint().apply {
        color = Color.argb(180, 0, 255, 0)
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }
    private val textPaint = Paint().apply {
        color = Color.GREEN
        textSize = 24f
        isAntiAlias = true
    }
    private val crossPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }
    private val fovPaint = Paint().apply {
        color = Color.argb(60, 0, 255, 0)
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }

    private var fovRadius = 420f

    fun setBoxes(b: List<VisionDetector.Box>) {
        boxes = b
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // в ландшафте width > height; если пришло наоборот — меняем оси местами
        val w = width.toFloat()
        val h = height.toFloat()
        val landscape = w >= h

        val cx = if (landscape) w / 2f else h / 2f
        val cy = if (landscape) h / 2f else w / 2f

        canvas.drawCircle(cx, cy, fovRadius, fovPaint)

        val gap = 6f
        val len = 18f
        canvas.drawLine(cx - len, cy, cx - gap, cy, crossPaint)
        canvas.drawLine(cx + gap, cy, cx + len, cy, crossPaint)
        canvas.drawLine(cx, cy - len, cx, cy - gap, crossPaint)
        canvas.drawLine(cx, cy + gap, cx, cy + len, crossPaint)
        canvas.drawCircle(cx, cy, 1.5f, crossPaint)

        for (b in boxes) {
            val l = cx + b.x
            val t = cy + b.y
            val r = l + b.w
            val bt = t + b.h

            canvas.drawRect(l, t, r, bt, boxPaint)
            canvas.drawLine(cx, cy, (l + r) / 2f, bt, linePaint)

            val headR = b.w / 4f
            canvas.drawCircle((l + r) / 2f, t + headR, headR, boxPaint)
            canvas.drawLine((l + r) / 2f, t + headR * 2, (l + r) / 2f, bt, linePaint)

            val dist = (14000f / (b.h + 1)).toInt()
            canvas.drawText("${dist}m", l, t - 6f, textPaint)
        }
    }
}
