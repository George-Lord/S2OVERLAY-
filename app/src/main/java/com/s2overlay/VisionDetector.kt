package com.s2overlay

import android.graphics.Bitmap

object VisionDetector {
    data class Box(val x: Int, val y: Int, val w: Int, val h: Int)

    // Оранжевый (террористы)
    var oRMin = 150
    var oRMax = 255
    var oGMin = 60
    var oGMax = 160
    var oBMax = 80

    // Синий/тёмно-синий (спецназ)
    var bRMax = 90
    var bGMax = 140
    var bBMin = 100
    var bBMax = 255

    var minBox = 1500

    fun detect(bmp: Bitmap, w: Int, h: Int): List<Box> {
        val bw = bmp.width
        val bh = bmp.height
        val px = IntArray(bw * bh)
        bmp.getPixels(px, 0, bw, 0, 0, bw, bh)

        val mask = BooleanArray(bw * bh)
        for (y in 0 until minOf(h, bh)) {
            val row = y * bw
            for (x in 0 until minOf(w, bw)) {
                val c = px[row + x]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val isOrange = r in oRMin..oRMax && g in oGMin..oGMax && b <= oBMax && r > g + 30
                val isBlue = r <= bRMax && g <= bGMax && b in bBMin..bBMax && b > r + 40 && b > g

                if (isOrange || isBlue) {
                    mask[row + x] = true
                }
            }
        }

        val visited = BooleanArray(bw * bh)
        val boxes = ArrayList<Box>()
        val stack = IntArray(bw * bh)

        for (y in 0 until minOf(h, bh)) {
            for (x in 0 until minOf(w, bw)) {
                val start = y * bw + x
                if (!mask[start] || visited[start]) continue
                var sp = 0
                stack[sp++] = start
                visited[start] = true
                var minX = x; var minY = y; var maxX = x; var maxY = y
                var count = 0

                while (sp > 0) {
                    val p = stack[--sp]
                    val pxX = p % bw
                    val pxY = p / bw
                    count++
                    if (pxX < minX) minX = pxX
                    if (pxY < minY) minY = pxY
                    if (pxX > maxX) maxX = pxX
                    if (pxY > maxY) maxY = pxY

                    if (pxX > 0) { val n = p - 1; if (mask[n] && !visited[n]) { visited[n] = true; stack[sp++] = n } }
                    if (pxX < bw - 1) { val n = p + 1; if (mask[n] && !visited[n]) { visited[n] = true; stack[sp++] = n } }
                    if (pxY > 0) { val n = p - bw; if (mask[n] && !visited[n]) { visited[n] = true; stack[sp++] = n } }
                    if (pxY < bh - 1) { val n = p + bw; if (mask[n] && !visited[n]) { visited[n] = true; stack[sp++] = n } }
                }

                if (count >= minBox) {
                    val bwBox = maxX - minX
                    val bhBox = maxY - minY
                    if (bhBox >= 25 && bwBox >= 8) {
                        boxes.add(Box(minX, minY, bwBox, bhBox))
                    }
                }
            }
        }
        return boxes
    }
}
