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
        val cx = width / 2f
        val cy = height / 2f

        canvas.drawCircle(cx, cy, fovRadius, fovPaint)

        val gap = 6f
        val len = 18f
        canvas.drawLine(cx - len, cy, cx - gap, cy, crossPaint)
        canvas.drawLine(cx + gap, cy, cx + len, cy, crossPaint)
        canvas.drawLine(cx, cy - len, cx, cy - gap, crossPaint)
        canvas.drawLine(cx, cy + gap, cx, cy + len, crossPaint)
        canvas.drawCircle(cx, cy, 1.5f, crossPaint)

        canvas.save()
        canvas.translate(cx, cy)
        for (b in boxes) {
            val l = b.x.toFloat()
            val t = b.y.toFloat()
            val r = l + b.w
            val bt = t + b.h
            canvas.drawRect(l, t, r, bt, boxPaint)
            canvas.drawLine(0f, 0f, (l + r) / 2f, bt, linePaint)

            val headR = b.w / 4f
            canvas.drawCircle((l + r) / 2f, t + headR, headR, boxPaint)
            canvas.drawLine((l + r) / 2f, t + headR * 2, (l + r) / 2f, bt, linePaint)

            val dist = (14000f / (b.h + 1)).toInt()
            canvas.drawText("${dist}m", l, t - 6f, textPaint)
        }
        canvas.restore()
    }
}
