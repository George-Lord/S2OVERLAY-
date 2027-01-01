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
    }
    private val crossPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }

    fun setBoxes(b: List<VisionDetector.Box>) {
        boxes = b
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f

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
            val left = b.x.toFloat()
            val top = b.y.toFloat()
            canvas.drawRect(left, top, left + b.w, top + b.h, boxPaint)
        }
        canvas.restore()
    }
}
