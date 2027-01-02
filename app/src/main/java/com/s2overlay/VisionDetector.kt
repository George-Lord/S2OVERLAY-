package com.s2overlay

import android.graphics.Bitmap

object VisionDetector {
    data class Box(val x: Int, val y: Int, val w: Int, val h: Int)

    var minBox = 220
    var maxBox = 90000

    fun detect(bmp: Bitmap, w: Int, h: Int): List<Box> {
        val bw = bmp.width
        val bh = bmp.height
        val px = IntArray(bw * bh)
        bmp.getPixels(px, 0, bw, 0, 0, bw, bh)

        val mask = BooleanArray(bw * bh)
        for (y in 0 until bh) {
            val row = y * bw
            for (x in 0 until bw) {
                val c = px[row + x]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val isTerror = r > 95 && r > g + 22 && r > b + 35 && g > 30
                val isSpec = b > 42 && b > r + 8 && b >= g - 18 && r < 150

                if (isTerror || isSpec) mask[row + x] = true
            }
        }

        val visited = BooleanArray(bw * bh)
        val boxes = ArrayList<Box>()
        val stack = IntArray(bw * bh)

        for (y in 0 until bh) {
            for (x in 0 until bw) {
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

                if (count in minBox..maxBox) {
                    val bwBox = maxX - minX
                    val bhBox = maxY - minY
                    val notAtEdge = minX > 4 && minY > 4 && maxX < bw - 4
                    val touchesBottom = maxY > bh - 6
                    val tooBigAtBottom = touchesBottom && bwBox > 120
                    if (bhBox >= 18 && bwBox >= 5 && bhBox > bwBox * 1.1 && bhBox < bwBox * 6 && notAtEdge && !tooBigAtBottom) {
                        boxes.add(Box(minX, minY, bwBox, bhBox))
                    }
                }
            }
        }
        return boxes
    }
}
