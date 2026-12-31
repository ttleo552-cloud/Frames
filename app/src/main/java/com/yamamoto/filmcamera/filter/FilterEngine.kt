package com.yamamoto.filmcamera.filter

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.random.Random

/**
 * Applies a [FilmFilter] to a full-resolution bitmap.
 * MVP runs on CPU with ColorMatrix; the next step is an OpenGL ES pipeline
 * so preview and capture share one shader (see README roadmap).
 */
object FilterEngine {

    fun apply(source: Bitmap, filter: FilmFilter, dateStamp: Boolean = true): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        // 1. Color grade
        val gradePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(filter.matrix))
        }
        canvas.drawBitmap(source, 0f, 0f, gradePaint)

        // 2. Soft color wash
        if (filter.tintAlpha > 0f) {
            val tintPaint = Paint().apply {
                color = Color.argb(
                    (filter.tintAlpha * 255).toInt(),
                    (filter.tint.red * 255).toInt(),
                    (filter.tint.green * 255).toInt(),
                    (filter.tint.blue * 255).toInt(),
                )
            }
            canvas.drawRect(0f, 0f, out.width.toFloat(), out.height.toFloat(), tintPaint)
        }

        // 3. Vignette
        if (filter.vignette > 0f) {
            val radius = max(out.width, out.height) * 0.78f
            val vignettePaint = Paint().apply {
                shader = RadialGradient(
                    out.width / 2f, out.height / 2f, radius,
                    intArrayOf(Color.TRANSPARENT, Color.argb((filter.vignette * 190).toInt(), 0, 0, 0)),
                    floatArrayOf(0.55f, 1f),
                    Shader.TileMode.CLAMP,
                )
            }
            canvas.drawRect(0f, 0f, out.width.toFloat(), out.height.toFloat(), vignettePaint)
        }

        // 4. Grain
        if (filter.grain > 0f) {
            val random = Random(System.nanoTime())
            val count = (9000 * filter.grain).toInt().coerceAtLeast(600)
            val grainPaint = Paint().apply { strokeWidth = max(1f, out.width / 900f) }
            repeat(count) {
                val shade = random.nextInt(256)
                grainPaint.color = Color.argb((filter.grain * 70).toInt(), shade, shade, shade)
                val x = random.nextFloat() * out.width
                val y = random.nextFloat() * out.height
                canvas.drawPoint(x, y, grainPaint)
            }
        }

        // 5. Date stamp, the little orange print in the corner
        if (dateStamp) {
            val text = SimpleDateFormat("yy MM dd", Locale.US).format(Date())
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(225, 255, 140, 40)
                typeface = Typeface.MONOSPACE
                textSize = max(28f, out.width * 0.032f)
                setShadowLayer(6f, 0f, 0f, Color.argb(160, 255, 110, 0))
            }
            val margin = out.width * 0.045f
            canvas.drawText(
                text,
                out.width - margin - textPaint.measureText(text),
                out.height - margin,
                textPaint,
            )
        }
        return out
    }
}
