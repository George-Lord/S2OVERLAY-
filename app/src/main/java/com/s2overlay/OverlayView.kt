package com.s2overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

class OverlayView(context: Context) : View(context) {
    private var boxes: List<VisionDetector.Box> = emptyList()
    private val paint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    fun setBoxes(b: List<VisionDetector.Box>) {
        boxes = b
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (b in boxes) {
            canvas.drawRect(
                b.x.toFloat(), b.y.toFloat(),
                (b.x + b.w).toFloat(), (b.y + b.h).toFloat(),
                paint
            )
        }
    }
}
