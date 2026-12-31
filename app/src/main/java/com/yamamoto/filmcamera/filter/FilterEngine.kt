package com.yamamoto.filmcamera.filter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * 成片管线：真实胶片 LUT 查表 → 高光光晕（halation）→ 银盐颗粒 → 暗角 → 日期印。
 * 与预览 AGSL 着色器共用同一份 LUT 数据和参数。
 */
object FilterEngine {

    fun apply(
        context: Context,
        source: Bitmap,
        filter: FilmFilter,
        dateStamp: Boolean = true,
    ): Bitmap {
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        // 1. LUT 查表（无 LUT 时退回色彩矩阵近似）
        val lut = filter.lutAsset?.let { FilmLut.load(context, it) }
        if (lut != null) {
            val out = IntArray(3)
            for (i in pixels.indices) {
                val p = pixels[i]
                val r0 = (p shr 16) and 0xFF
                val g0 = (p shr 8) and 0xFF
                val b0 = p and 0xFF
                lut.lookup(r0, g0, b0, out)
                // 与预览着色器一致的 0.88 强度，保住高光
                val r = (r0 + (out[0] - r0) * 0.88f).toInt()
                val g = (g0 + (out[1] - g0) * 0.88f).toInt()
                val b = (b0 + (out[2] - b0) * 0.88f).toInt()
                pixels[i] = (p and 0xFF000000.toInt()) or (r shl 16) or (g shl 8) or b
            }
        }

        // 2. 光晕：提取高光 → 模糊 → 橙红 screen 叠加
        if (filter.halation > 0f) {
            applyHalation(pixels, w, h, filter.halation)
        }

        // 3. 银盐颗粒 + 暗角（同一遍像素循环）
        val random = Random(System.nanoTime())
        val cx = w / 2f
        val cy = h / 2f
        val maxDist = sqrt(cx * cx + cy * cy)
        for (y in 0 until h) {
            val dy = (y - cy) / maxDist
            for (x in 0 until w) {
                val i = y * w + x
                val p = pixels[i]
                var r = (p shr 16) and 0xFF
                var g = (p shr 8) and 0xFF
                var b = p and 0xFF

                if (filter.grain > 0f) {
                    val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                    // 银盐颗粒：暗部最明显，高光处收细
                    val scale = filter.grain * 26f * (1f - 0.65f * lum)
                    val noise = ((random.nextFloat() + random.nextFloat() +
                        random.nextFloat()) / 1.5f - 1f) * scale
                    r = (r + noise).toInt().coerceIn(0, 255)
                    g = (g + noise).toInt().coerceIn(0, 255)
                    b = (b + noise).toInt().coerceIn(0, 255)
                }

                if (filter.vignette > 0f) {
                    val dx = (x - cx) / maxDist
                    val d = sqrt(dx * dx + dy * dy) * 1.4142f // 0 中心 .. ~1 角落
                    val t = ((d - 0.55f) / 0.45f).coerceIn(0f, 1f)
                    val factor = 1f - filter.vignette * 0.75f * t * t
                    r = (r * factor).toInt()
                    g = (g * factor).toInt()
                    b = (b * factor).toInt()
                }

                pixels[i] = (p and 0xFF000000.toInt()) or (r shl 16) or (g shl 8) or b
            }
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)

        // 4. 日期印
        if (dateStamp) {
            val canvas = Canvas(out)
            val text = SimpleDateFormat("yy MM dd", Locale.US).format(Date())
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(225, 255, 140, 40)
                typeface = Typeface.MONOSPACE
                textSize = max(28f, w * 0.032f)
                setShadowLayer(6f, 0f, 0f, Color.argb(160, 255, 110, 0))
            }
            val margin = w * 0.045f
            canvas.drawText(
                text,
                w - margin - textPaint.measureText(text),
                h - margin,
                textPaint,
            )
        }
        return out
    }

    private fun applyHalation(pixels: IntArray, w: Int, h: Int, amount: Float) {
        // 缩小 8 倍提取高光并模糊，再放大叠加（光晕本来就是软的）
        val sw = max(1, w / 8)
        val sh = max(1, h / 8)
        var glow = FloatArray(sw * sh)
        for (y in 0 until sh) {
            for (x in 0 until sw) {
                val p = pixels[min(h - 1, y * 8 + 4) * w + min(w - 1, x * 8 + 4)]
                val lum = (0.299f * ((p shr 16) and 0xFF) +
                    0.587f * ((p shr 8) and 0xFF) +
                    0.114f * (p and 0xFF)) / 255f
                val hi = ((lum - 0.72f) / 0.28f).coerceIn(0f, 1f)
                glow[y * sw + x] = hi * hi
            }
        }
        // 三遍盒式模糊近似高斯
        repeat(3) {
            val tmp = FloatArray(sw * sh)
            val radius = 6
            for (y in 0 until sh) {
                for (x in 0 until sw) {
                    var sum = 0f
                    var count = 0
                    for (k in -radius..radius) {
                        val xx = (x + k).coerceIn(0, sw - 1)
                        sum += glow[y * sw + xx]
                        count++
                    }
                    tmp[y * sw + x] = sum / count
                }
            }
            for (y in 0 until sh) {
                for (x in 0 until sw) {
                    var sum = 0f
                    var count = 0
                    for (k in -radius..radius) {
                        val yy = (y + k).coerceIn(0, sh - 1)
                        sum += tmp[yy * sw + x]
                        count++
                    }
                    glow[y * sw + x] = sum / count
                }
            }
        }
        // 橙红光晕 screen 叠加
        val strength = amount * 0.85f
        for (y in 0 until h) {
            val gy = min(sh - 1, y / 8)
            for (x in 0 until w) {
                val gx = min(sw - 1, x / 8)
                val gv = glow[gy * sw + gx] * strength
                if (gv <= 0.003f) continue
                val i = y * w + x
                val p = pixels[i]
                val r = (p shr 16) and 0xFF
                val g = (p shr 8) and 0xFF
                val b = p and 0xFF
                val nr = (r + (255 - r) * gv).toInt().coerceIn(0, 255)
                val ng = (g + (255 - g) * gv * 0.32f).toInt().coerceIn(0, 255)
                val nb = (b + (255 - b) * gv * 0.08f).toInt().coerceIn(0, 255)
                pixels[i] = (p and 0xFF000000.toInt()) or (nr shl 16) or (ng shl 8) or nb
            }
        }
    }
}
