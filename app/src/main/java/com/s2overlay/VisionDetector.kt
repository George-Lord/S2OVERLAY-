package com.s2overlay

import android.graphics.Bitmap

object VisionDetector {
    data class Box(val x: Int, val y: Int, val w: Int, val h: Int)

    private var prev: IntArray? = null
    private var prevW = 0
    private var prevH = 0

    var minBox = 180
    var diffThreshold = 70

    fun reset() {
        prev = null
    }

    fun detect(bmp: Bitmap, w: Int, h: Int): List<Box> {
        val bw = bmp.width
        val bh = bmp.height
        val px = IntArray(bw * bh)
        bmp.getPixels(px, 0, bw, 0, 0, bw, bh)

        val p = prev
        if (p == null || prevW != bw || prevH != bh) {
            prev = px
            prevW = bw
            prevH = bh
            return emptyList()
        }

        val bottomLimit = (bh * 0.75f).toInt()
        val rightLimit = (bw * 0.82f).toInt()

        var changedTotal = 0
        var sampled = 0
        var y = 0
        while (y < bottomLimit) {
            var x = 0
            while (x < rightLimit) {
                val i = y * bw + x
                val c1 = px[i]
                val c2 = p[i]
                val dr = kotlin.math.abs(((c1 shr 16) and 0xFF) - ((c2 shr 16) and 0xFF))
                val dg = kotlin.math.abs(((c1 shr 8) and 0xFF) - ((c2 shr 8) and 0xFF))
                val db = kotlin.math.abs((c1 and 0xFF) - (c2 and 0xFF))
                if (dr + dg + db > diffThreshold) changedTotal++
                sampled++
                x += 3
            }
            y += 3
        }

        // камера крутится — почти всё «движется», кадр пропускаем
        if (sampled > 0 && changedTotal * 100 / sampled > 22) {
            prev = px
            return emptyList()
        }

        val mask = BooleanArray(bw * bh)
        for (yy in 0 until bottomLimit) {
            val row = yy * bw
            for (xx in 0 until rightLimit) {
                val i = row + xx
                val c1 = px[i]
                val c2 = p[i]
                val dr = kotlin.math.abs(((c1 shr 16) and 0xFF) - ((c2 shr 16) and 0xFF))
                val dg = kotlin.math.abs(((c1 shr 8) and 0xFF) - ((c2 shr 8) and 0xFF))
                val db = kotlin.math.abs((c1 and 0xFF) - (c2 and 0xFF))
                if (dr + dg + db > diffThreshold) mask[i] = true
            }
        }

        val visited = BooleanArray(bw * bh)
        val boxes = ArrayList<Box>()
        val stack = IntArray(bw * bh)

        for (yy in 0 until bottomLimit) {
            for (xx in 0 until rightLimit) {
                val start = yy * bw + xx
                if (!mask[start] || visited[start]) continue
                var sp = 0
                stack[sp++] = start
                visited[start] = true
                var minX = xx; var minY = yy; var maxX = xx; var maxY = yy
                var count = 0

                while (sp > 0) {
                    val q = stack[--sp]
                    val qx = q % bw
                    val qy = q / bw
                    count++
                    if (qx < minX) minX = qx
                    if (qy < minY) minY = qy
                    if (qx > maxX) maxX = qx
                    if (qy > maxY) maxY = qy

                    if (qx > 0) { val n = q - 1; if (mask[n] && !visited[n]) { visited[n] = true; stack[sp++] = n } }
                    if (qx < rightLimit - 1 && qx < bw - 1) { val n = q + 1; if (mask[n] && !visited[n]) { visited[n] = true; stack[sp++] = n } }
                    if (qy > 0) { val n = q - bw; if (mask[n] && !visited[n]) { visited[n] = true; stack[sp++] = n } }
                    if (qy < bottomLimit - 1 && qy < bh - 1) { val n = q + bw; if (mask[n] && !visited[n]) { visited[n] = true; stack[sp++] = n } }
                }

                if (count >= minBox) {
                    val bwBox = maxX - minX
                    val bhBox = maxY - minY
                    if (bhBox >= 16 && bwBox >= 6 && bhBox > bwBox * 1.1 && bhBox < bwBox * 6) {
                        boxes.add(Box(minX, minY, bwBox, bhBox))
                    }
                }
            }
        }

        prev = px
        return boxes
    }
}
