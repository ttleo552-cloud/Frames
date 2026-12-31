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
        /** LUT 混合强度 0..1，默认 0.45（密度为主、LUT 为辅）与预览一致 */
        strength: Float = 0.45f,
        /** 颗粒倍率 0..2 */
        grainScale: Float = 1f,
        /** 随机光漏（边缘暖色漏光，位置/强度由种子决定） */
        lightLeak: Boolean = false,
        /** 相框边框：0 无 / 1 白边 / 2 黑边 */
        frameStyle: Int = 0,
        /** 边框上印的文字（胶卷名 · 张数 · 日期），Leica Frames 式包装感 */
        frameLabel: String = "",
        /** 瑕疵种子：驱动颗粒、光漏、暗角微差，每张不同且可复现 */
        seed: Int = 0,
        /** 六轴配方：光晕/暗角倍率、冷暖 -1..1、褪色 0..1（默认中性） */
        halationScale: Float = 1f,
        vignetteScale: Float = 1f,
        warmth: Float = 0f,
        fade: Float = 0f,
        /** 特色相机性格（与胶卷叠加）+ 配件开关 */
        camera: CameraPersonality = CameraPersonalities.byId("classic"),
        starFilter: Boolean = false,
        dustScratches: Boolean = false,
        prism: Boolean = false,
        /** 招牌色层（叠在胶卷 LUT 之后） */
        signature: SignatureColor = SignatureColors.none,
        /** 照片感觉强度倍率（配方滑杆） */
        feelScale: Float = 1f,
        /** 是否开闪（直闪性格：中心亮、四周 falloff 压暗） */
        flashFired: Boolean = false,
        /** 0.7.0 配件：黑柔（高光柔光扩散加强）/ 柔焦镜 / 偏振（天空压暗饱和） */
        blackMist: Boolean = false,
        softFocus: Boolean = false,
        polarizer: Boolean = false,
        /** 印相曝光倍率（负片重印用，1 = 原印相曝光） */
        printExposureScale: Float = 1f,
        /** 0.9.0 光谱实验引擎：烘焙 LUT 替代密度管线（红外台自动回退密度） */
        spectral: Boolean = false,
    ): Bitmap {
        val seeded = if (seed != 0) Random(seed.toLong()) else Random(System.nanoTime())
        val vignetteJitter = 0.9f + seeded.nextFloat() * 0.2f
        // 光漏参数（种子驱动）：漏光中心在四边随机位置
        val leakEdge = seeded.nextInt(4)
        val leakPos = 0.15f + seeded.nextFloat() * 0.7f
        val leakIntensity = 0.55f + seeded.nextFloat() * 0.45f
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        // 0. 颜色引擎：光谱烘焙 LUT（实验）或减色密度管线（默认）
        val specAsset = if (spectral) SpectralLuts.assetFor(camera.id) else null
        val specLut = specAsset?.let { FilmLut.load(context, it) }
        val useSpectral = specLut != null
        if (useSpectral) {
            // 烘焙 LUT 已含胶片+印相；印相曝光以入射增益近似（重印用）
            val gain = printExposureScale.coerceIn(0.4f, 2.5f)
            val out = IntArray(3)
            for (j in pixels.indices) {
                val px = pixels[j]
                var r = (px shr 16) and 0xFF
                var g = (px shr 8) and 0xFF
                var b = px and 0xFF
                if (gain != 1f) {
                    r = (r * gain).toInt().coerceIn(0, 255)
                    g = (g * gain).toInt().coerceIn(0, 255)
                    b = (b * gain).toInt().coerceIn(0, 255)
                }
                specLut.lookup(r, g, b, out)
                pixels[j] = (px and 0xFF000000.toInt()) or
                    (out[0] shl 16) or (out[1] shl 8) or out[2]
            }
        } else run {
            var lumSum = 0.0
            var count = 0
            var i = 0
            while (i < pixels.size) {
                val px = pixels[i]
                lumSum += 0.299 * ((px shr 16) and 0xFF) +
                    0.587 * ((px shr 8) and 0xFF) + 0.114 * (px and 0xFF)
                count++
                i += 16
            }
            val meanLum = if (count > 0) (lumSum / count / 255.0) else 0.45
            val autoEv = (kotlin.math.log2(0.45 / meanLum.coerceIn(0.05, 0.95)) * 0.5)
                .coerceIn(-0.7, 0.7).toFloat()
            val density = camera.density.copy(
                warmth = camera.density.warmth + signature.printWarmth,
                gamma = camera.density.gamma * signature.printGamma,
                printExposure = camera.density.printExposure * signature.printExposure *
                    printExposureScale.coerceIn(0.4f, 2.5f),
            )
            val out = IntArray(3)
            for (j in pixels.indices) {
                val px = pixels[j]
                DensityModel.applyPixel(
                    (px shr 16) and 0xFF, (px shr 8) and 0xFF, px and 0xFF,
                    density, autoEv, out,
                )
                pixels[j] = (px and 0xFF000000.toInt()) or
                    (out[0] shl 16) or (out[1] shl 8) or out[2]
            }
        }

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
                // 与预览着色器一致的强度混合，保住高光；
                // 光谱模式胶卷 LUT 自动降强度，避免双重调色
                val mixAmt = (strength *
                    if (useSpectral) SpectralLuts.FILM_LUT_FACTOR else 1f)
                    .coerceIn(0f, 1f)
                val r = (r0 + (out[0] - r0) * mixAmt).toInt()
                val g = (g0 + (out[1] - g0) * mixAmt).toInt()
                val b = (b0 + (out[2] - b0) * mixAmt).toInt()
                pixels[i] = (p and 0xFF000000.toInt()) or (r shl 16) or (g shl 8) or b
            }
        }

        // 2. 光晕：提取高光 → 模糊 → 橙红 screen 叠加
        if (filter.halation > 0f) {
            applyHalation(pixels, w, h, (filter.halation * halationScale).coerceIn(0f, 1.5f))
        }
        // diffusion glow：高光向周围晕开（暖白，夜晚灯光最明显）
        val diffusionAmt = camera.diffusion * camera.feel * feelScale
        if (diffusionAmt > 0.02f) {
            applyGlow(pixels, w, h, diffusionAmt * 0.55f, 1f, 0.95f, 0.88f)
        }
        // 黑柔配件：高光柔光扩散加强（与预览同一暖白溢出方向）
        if (blackMist) {
            applyGlow(pixels, w, h, 0.62f, 1f, 0.96f, 0.90f)
        }

        // 3. 银盐颗粒 + 暗角（同一遍像素循环）
        val random = seeded
        // 成团彩色银盐颗粒：3px 团块网格，每通道独立微差
        val grainCell = 3
        val gridW = w / grainCell + 1
        val gridH = h / grainCell + 1
        val grainGrid = FloatArray(gridW * gridH * 3) {
            (random.nextFloat() + random.nextFloat() + random.nextFloat()) / 1.5f - 1f
        }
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
                    // 成团彩色银盐：暗部粗、高光细
                    val scale = filter.grain * grainScale * camera.grainMul *
                        20f * (1f - 0.65f * lum)
                    val gi = ((y / grainCell) * gridW + (x / grainCell)) * 3
                    r = (r + grainGrid[gi] * scale).toInt().coerceIn(0, 255)
                    g = (g + grainGrid[gi + 1] * scale * 0.92f).toInt().coerceIn(0, 255)
                    b = (b + grainGrid[gi + 2] * scale).toInt().coerceIn(0, 255)
                }

                if (filter.vignette > 0f) {
                    val dx = (x - cx) / maxDist
                    val d = sqrt(dx * dx + dy * dy) * 1.4142f // 0 中心 .. ~1 角落
                    val t = ((d - 0.55f) / 0.45f).coerceIn(0f, 1f)
                    val factor = 1f - (filter.vignette * vignetteScale + camera.vignetteAdd) * vignetteJitter * 0.75f * t * t
                    r = (r * factor).toInt()
                    g = (g * factor).toInt()
                    b = (b * factor).toInt()
                }

                // 性格轴（0.6.0）：感觉强度同时推饱和，feelScale=1 时与旧版一致
                val effSaturation = camera.saturation * (0.7f + 0.3f * feelScale)
                if (effSaturation != 1f || camera.centerFlash > 0f ||
                    camera.hardContrast || camera.digitalNoise
                ) {
                    if (effSaturation != 1f) {
                        val lumS = 0.299f * r + 0.587f * g + 0.114f * b
                        r = (lumS + (r - lumS) * effSaturation).toInt()
                        g = (lumS + (g - lumS) * effSaturation).toInt()
                        b = (lumS + (b - lumS) * effSaturation).toInt()
                    }
                    if (camera.hardContrast) {
                        r = ((r - 128) * 1.10f + 128).toInt()
                        g = ((g - 128) * 1.10f + 128).toInt()
                        b = ((b - 128) * 1.10f + 128).toInt()
                    }
                    if (camera.centerFlash > 0f) {
                        val dxF = (x - cx) / maxDist
                        val dF = sqrt(dxF * dxF + dy * dy) * 1.4142f
                        val fall = (1f - dF * 0.85f).coerceIn(0f, 1f)
                        val boost = camera.centerFlash * 42f * fall * fall
                        r = (r + boost).toInt(); g = (g + boost).toInt()
                        b = (b + boost * 0.92f).toInt()
                    }
                    if (camera.digitalNoise) {
                        r += ((random.nextFloat() - 0.5f) * 22f).toInt()
                        g += ((random.nextFloat() - 0.5f) * 22f).toInt()
                        b += ((random.nextFloat() - 0.5f) * 22f).toInt()
                    }
                    r = r.coerceIn(0, 255); g = g.coerceIn(0, 255); b = b.coerceIn(0, 255)
                }

                // 胶片影调曲线：toe 抬黑 + shoulder 高光软肩
                run {
                    val feel = camera.feel * feelScale
                    if (feel > 0.01f) {
                        val lumT = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                        val toeAdd = camera.toe * feel * 26f *
                            (1f - lumT) * (1f - lumT)
                        r = (r + toeAdd).toInt()
                        g = (g + toeAdd).toInt()
                        b = (b + toeAdd).toInt()
                        val shoulderAmt = camera.shoulder * feel * 0.30f
                        fun shoulder(v: Int): Int {
                            val t = ((v - 158f) / 97f).coerceIn(0f, 1f)
                            return (255f - (255f - v) *
                                (1f - shoulderAmt * t * t)).toInt()
                        }
                        r = shoulder(r); g = shoulder(g); b = shoulder(b)
                        r = r.coerceIn(0, 255); g = g.coerceIn(0, 255)
                        b = b.coerceIn(0, 255)
                    }
                    if (flashFired) {
                        // 直闪性格：中心亮、四周 falloff 压暗
                        val dxF = (x - cx) / maxDist
                        val dF = sqrt(dxF * dxF + dy * dy) * 1.4142f
                        val fall = (1f - dF).coerceIn(0f, 1f)
                        val boost = 30f * fall * fall
                        val darken = 1f - 0.22f * (dF * dF).coerceIn(0f, 1f)
                        r = ((r + boost) * darken).toInt().coerceIn(0, 255)
                        g = ((g + boost) * darken).toInt().coerceIn(0, 255)
                        b = ((b + boost * 0.94f) * darken).toInt().coerceIn(0, 255)
                    }
                }

                if (signature.id == "infrared_pink") {
                    val sigOut = IntArray(3)
                    signature.applyToPixel(r, g, b, sigOut)
                    r = sigOut[0]; g = sigOut[1]; b = sigOut[2]
                }

                // 偏振配件：蓝天压暗 + 饱和提升（与预览同一规则）
                if (polarizer) {
                    val lumPol = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                    val blueDom = (b - maxOf(r, g)) / 255f
                    val skyW = ((blueDom - 0.04f) / 0.18f).coerceIn(0f, 1f) *
                        ((lumPol - 0.25f) / 0.35f).coerceIn(0f, 1f)
                    val darken = 1f - 0.30f * skyW
                    r = (r * darken).toInt(); g = (g * darken).toInt()
                    b = (b * darken).toInt()
                    val lumS2 = 0.299f * r + 0.587f * g + 0.114f * b
                    r = (lumS2 + (r - lumS2) * 1.14f).toInt().coerceIn(0, 255)
                    g = (lumS2 + (g - lumS2) * 1.14f).toInt().coerceIn(0, 255)
                    b = (lumS2 + (b - lumS2) * 1.14f).toInt().coerceIn(0, 255)
                }

                if (warmth != 0f || fade > 0f || camera.fadeAdd > 0f ||
                    signature.fade > 0f
                ) {
                    r = (r + warmth * 20f).toInt()
                    b = (b - warmth * 20f).toInt()
                    val totalFade = (fade + camera.fadeAdd + signature.fade).coerceIn(0f, 1f)
                    if (totalFade > 0f) {
                        val lift = totalFade * 56f
                        val keep = 1f - totalFade * 0.4f
                        r = (r * keep + lift).toInt()
                        g = (g * keep + lift).toInt()
                        b = (b * keep + lift).toInt()
                    }
                    r = r.coerceIn(0, 255); g = g.coerceIn(0, 255); b = b.coerceIn(0, 255)
                }

                if (lightLeak || camera.forceLightLeak) {
                    // 暖色漏光：从种子决定的边缘位置向内衰减
                    val u = x.toFloat() / w
                    val v = y.toFloat() / h
                    val along = when (leakEdge) {
                        0, 1 -> u
                        else -> v
                    }
                    val inward = when (leakEdge) {
                        0 -> v          // 上边
                        1 -> 1f - v     // 下边
                        2 -> u          // 左边
                        else -> 1f - u  // 右边
                    }
                    val da = (along - leakPos) * 1.6f
                    val falloff = kotlin.math.exp(-(da * da + inward * inward * 2.2f) * 3.2f)
                    val gv = (falloff * leakIntensity * 0.85f).coerceIn(0f, 0.9f)
                    if (gv > 0.004f) {
                        r = (r + (255 - r) * gv).toInt().coerceIn(0, 255)
                        g = (g + (255 - g) * gv * 0.38f).toInt().coerceIn(0, 255)
                        b = (b + (255 - b) * gv * 0.10f).toInt().coerceIn(0, 255)
                    }
                }

                pixels[i] = (p and 0xFF000000.toInt()) or (r shl 16) or (g shl 8) or b
            }
        }

        var out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)

        // 3.5 相机后效：柔焦 / 像素感 / 色差 / 棱镜 / 鱼眼 / 星芒 / 灰尘
        if (camera.softBlur) out = scaleRoundTrip(out, 0.5f, filterBitmap = true)
        if (camera.pixelate > 0f) {
            out = scaleRoundTrip(out, 1f - camera.pixelate * 0.55f, filterBitmap = false)
        }
        // 柔焦镜配件：与相机去锐化叠加（预览 feelSoft 同步加强）
        val softAmt = camera.softness * camera.feel * feelScale +
            if (softFocus) 0.85f else 0f
        if (softAmt > 0.03f && !camera.softBlur) {
            // 去锐化：与柔焦版混合，降低数码微对比
            val blurred = scaleRoundTrip(out, 0.45f, filterBitmap = true)
            val canvas = Canvas(out)
            val paint = Paint().apply { alpha = (softAmt * 0.42f * 255).toInt() }
            canvas.drawBitmap(blurred, 0f, 0f, paint)
        }
        val caShift = (camera.ca * camera.feel * feelScale * 7f).toInt()
        if (caShift > 0) out = rgbShift(out, caShift, radial = true)
        if (camera.rgbShift > 0) out = rgbShift(out, camera.rgbShift, radial = false)
        if (prism) out = rgbShift(out, 14, radial = true)
        if (camera.fisheye) out = fisheyeWarp(out)
        if (starFilter) drawStars(out)
        if (dustScratches) drawDust(out, seeded)

        // 4. 日期印
        if (dateStamp || camera.forceDateStamp) {
            val canvas = Canvas(out)
            val text = if (camera.whiteDateStamp) {
                SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date())
            } else {
                SimpleDateFormat("yy MM dd", Locale.US).format(Date())
            }
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (camera.whiteDateStamp) {
                    Color.argb(235, 255, 255, 255)
                } else {
                    Color.argb(225, 255, 140, 40)
                }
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

        // 5. 相框边框（白边/黑边/即时暖白厚边），底边印胶卷名/张数/日期
        val effectiveFrame = if (camera.instantFrame) 3 else frameStyle
        if (effectiveFrame in 1..3) {
            val side = (min(out.width, out.height) *
                if (effectiveFrame == 3) 0.07f else 0.055f).toInt().coerceAtLeast(8)
            val bottom = (min(out.width, out.height) *
                if (effectiveFrame == 3) 0.22f else 0.115f).toInt().coerceAtLeast(side)
            val framed = Bitmap.createBitmap(
                out.width + side * 2, out.height + side + bottom,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(framed)
            canvas.drawColor(
                when (effectiveFrame) {
                    1 -> Color.WHITE
                    3 -> Color.rgb(252, 248, 238)
                    else -> Color.BLACK
                }
            )
            canvas.drawBitmap(out, side.toFloat(), side.toFloat(), null)
            if (frameLabel.isNotBlank()) {
                val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (effectiveFrame != 2) Color.rgb(20, 19, 16)
                    else Color.rgb(255, 246, 227)
                    typeface = Typeface.MONOSPACE
                    textSize = max(24f, min(out.width, out.height) * 0.03f)
                }
                val textWidth = labelPaint.measureText(frameLabel)
                canvas.drawText(
                    frameLabel,
                    (framed.width - textWidth) / 2f,
                    out.height + side + bottom * 0.62f,
                    labelPaint,
                )
            }
            return framed
        }
        return out
    }

    private fun scaleRoundTrip(src: Bitmap, factor: Float, filterBitmap: Boolean): Bitmap {
        val sw = max(1, (src.width * factor).toInt())
        val sh = max(1, (src.height * factor).toInt())
        val small = Bitmap.createScaledBitmap(src, sw, sh, true)
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint().apply { isFilterBitmap = filterBitmap }
        canvas.drawBitmap(
            small, null,
            android.graphics.Rect(0, 0, src.width, src.height), paint,
        )
        return out
    }

    private fun rgbShift(src: Bitmap, maxShift: Int, radial: Boolean): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        val outPixels = IntArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val shift = if (radial) {
                    ((x - w / 2f) / w * maxShift).toInt()
                } else maxShift
                val xr = (x + shift).coerceIn(0, w - 1)
                val xb = (x - shift).coerceIn(0, w - 1)
                val i = y * w + x
                val pr = pixels[y * w + xr]
                val p = pixels[i]
                val pb = pixels[y * w + xb]
                outPixels[i] = (p and 0xFF000000.toInt()) or
                    (pr and 0x00FF0000) or (p and 0x0000FF00) or (pb and 0x000000FF)
            }
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(outPixels, 0, w, 0, 0, w, h)
        return out
    }

    /** 鱼眼桶形畸变 + 圆形画幅（双线性采样，长边先压到 2400 保性能） */
    private fun fisheyeWarp(srcIn: Bitmap): Bitmap {
        var src = srcIn
        val maxDim = max(src.width, src.height)
        if (maxDim > 2400) {
            val f = 2400f / maxDim
            src = Bitmap.createScaledBitmap(
                src, (src.width * f).toInt(), (src.height * f).toInt(), true
            )
        }
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        val outPixels = IntArray(w * h)
        val cx = w / 2f
        val cy = h / 2f
        val radius = min(w, h) / 2f
        for (y in 0 until h) {
            for (x in 0 until w) {
                val dx = (x - cx) / radius
                val dy = (y - cy) / radius
                val r2 = dx * dx + dy * dy
                val i = y * w + x
                if (r2 > 1.04f) {
                    outPixels[i] = Color.BLACK
                    continue
                }
                val factor = 0.68f + 0.32f * r2
                val sx = cx + (x - cx) * factor
                val sy = cy + (y - cy) * factor
                val x0 = sx.toInt().coerceIn(0, w - 2)
                val y0 = sy.toInt().coerceIn(0, h - 2)
                val fx = (sx - x0).coerceIn(0f, 1f)
                val fy = (sy - y0).coerceIn(0f, 1f)
                val p00 = pixels[y0 * w + x0]
                val p10 = pixels[y0 * w + x0 + 1]
                val p01 = pixels[(y0 + 1) * w + x0]
                val p11 = pixels[(y0 + 1) * w + x0 + 1]
                var result = 0xFF shl 24
                for (shift in intArrayOf(16, 8, 0)) {
                    val c00 = (p00 shr shift) and 0xFF
                    val c10 = (p10 shr shift) and 0xFF
                    val c01 = (p01 shr shift) and 0xFF
                    val c11 = (p11 shr shift) and 0xFF
                    val v = (c00 * (1 - fx) * (1 - fy) + c10 * fx * (1 - fy) +
                        c01 * (1 - fx) * fy + c11 * fx * fy).toInt()
                    result = result or (v shl shift)
                }
                outPixels[i] = result
            }
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(outPixels, 0, w, 0, 0, w, h)
        return out
    }

    /** 星芒配件：高光点十字星（成片全效） */
    private fun drawStars(bitmap: Bitmap) {
        val w = bitmap.width
        val h = bitmap.height
        val step = max(16, min(w, h) / 60)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(200, 255, 240, 200)
            strokeWidth = max(2f, min(w, h) * 0.0022f)
            strokeCap = Paint.Cap.ROUND
        }
        var drawn = 0
        var y = step
        while (y < h - step && drawn < 42) {
            var x = step
            while (x < w - step && drawn < 42) {
                val p = bitmap.getPixel(x, y)
                val lum = (0.299f * ((p shr 16) and 0xFF) +
                    0.587f * ((p shr 8) and 0xFF) +
                    0.114f * (p and 0xFF)) / 255f
                if (lum > 0.93f) {
                    val len = min(w, h) * (0.028f + (lum - 0.93f) * 0.35f)
                    canvas.drawLine(x - len, y.toFloat(), x + len, y.toFloat(), paint)
                    canvas.drawLine(x.toFloat(), y - len, x.toFloat(), y + len, paint)
                    canvas.drawCircle(x.toFloat(), y.toFloat(), len * 0.14f, paint)
                    drawn++
                    x += step * 3
                } else {
                    x += step
                }
            }
            y += step
        }
    }

    /** 灰尘划痕配件：种子驱动，每张不同 */
    private fun drawDust(bitmap: Bitmap, random: Random) {
        val w = bitmap.width
        val h = bitmap.height
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(90) {
            val x = random.nextFloat() * w
            val y = random.nextFloat() * h
            val r = 1f + random.nextFloat() * min(w, h) * 0.004f
            paint.color = if (random.nextBoolean()) {
                Color.argb(70 + random.nextInt(90), 255, 250, 240)
            } else {
                Color.argb(60 + random.nextInt(80), 10, 10, 10)
            }
            canvas.drawCircle(x, y, r, paint)
        }
        paint.strokeWidth = max(1.2f, min(w, h) * 0.0012f)
        repeat(3) {
            val x = random.nextFloat() * w
            paint.color = Color.argb(55 + random.nextInt(60), 255, 252, 245)
            canvas.drawLine(x, random.nextFloat() * h * 0.3f, x + (random.nextFloat() - 0.5f) * 30f, h * (0.6f + random.nextFloat() * 0.4f), paint)
        }
    }

    private fun applyHalation(pixels: IntArray, w: Int, h: Int, amount: Float) {
        applyGlow(pixels, w, h, amount, 1f, 0.32f, 0.08f)
    }

    private fun applyGlow(
        pixels: IntArray, w: Int, h: Int, amount: Float,
        rf: Float, gf: Float, bf: Float,
    ) {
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
                val nr = (r + (255 - r) * gv * rf).toInt().coerceIn(0, 255)
                val ng = (g + (255 - g) * gv * gf).toInt().coerceIn(0, 255)
                val nb = (b + (255 - b) * gv * bf).toInt().coerceIn(0, 255)
                pixels[i] = (p and 0xFF000000.toInt()) or (nr shl 16) or (ng shl 8) or nb
            }
        }
    }
}
