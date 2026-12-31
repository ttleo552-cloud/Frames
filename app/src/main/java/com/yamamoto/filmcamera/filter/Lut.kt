package com.yamamoto.filmcamera.filter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlin.math.floor

/**
 * 真实胶片 LUT：资产是 t3mujinpack（MIT）的 HaldCLUT PNG，
 * 加载后重采样为 33^3 网格。预览（AGSL 着色器）和成片（CPU 三线性插值）
 * 共用同一份 LUT 数据与同一组参数，所见即所得。
 */
class FilmLut private constructor(
    /** 33*33*33 个 RGB 三元组，0..255，索引 (b*33+g)*33+r */
    val data: ByteArray,
) {
    @Volatile private var stripBitmap: Bitmap? = null

    /** 给 AGSL 着色器用的 LUT 条带图：宽 33*33，高 33，蓝切片横向排列。结果缓存，换卷不重复生成。 */
    fun toStripBitmap(): Bitmap {
        stripBitmap?.let { return it }
        val bmp = Bitmap.createBitmap(SIZE * SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(SIZE * SIZE * SIZE)
        for (b in 0 until SIZE) {
            for (g in 0 until SIZE) {
                for (r in 0 until SIZE) {
                    val src = ((b * SIZE + g) * SIZE + r) * 3
                    val dst = g * (SIZE * SIZE) + b * SIZE + r
                    pixels[dst] = (0xFF shl 24) or
                        ((data[src].toInt() and 0xFF) shl 16) or
                        ((data[src + 1].toInt() and 0xFF) shl 8) or
                        (data[src + 2].toInt() and 0xFF)
                }
            }
        }
        bmp.setPixels(pixels, 0, SIZE * SIZE, 0, 0, SIZE * SIZE, SIZE)
        stripBitmap = bmp
        return bmp
    }

    /** 三线性插值查表，输入输出均为 0..255。 */
    fun lookup(r: Int, g: Int, b: Int, out: IntArray) {
        val scale = (SIZE - 1) / 255f
        val fr = r * scale; val fg = g * scale; val fb = b * scale
        val r0 = floor(fr).toInt().coerceAtMost(SIZE - 2)
        val g0 = floor(fg).toInt().coerceAtMost(SIZE - 2)
        val b0 = floor(fb).toInt().coerceAtMost(SIZE - 2)
        val tr = fr - r0; val tg = fg - g0; val tb = fb - b0
        for (c in 0..2) {
            fun v(rr: Int, gg: Int, bb: Int) =
                data[((bb * SIZE + gg) * SIZE + rr) * 3 + c].toInt() and 0xFF
            val c00 = v(r0, g0, b0) * (1 - tr) + v(r0 + 1, g0, b0) * tr
            val c10 = v(r0, g0 + 1, b0) * (1 - tr) + v(r0 + 1, g0 + 1, b0) * tr
            val c01 = v(r0, g0, b0 + 1) * (1 - tr) + v(r0 + 1, g0, b0 + 1) * tr
            val c11 = v(r0, g0 + 1, b0 + 1) * (1 - tr) + v(r0 + 1, g0 + 1, b0 + 1) * tr
            val c0 = c00 * (1 - tg) + c10 * tg
            val c1 = c01 * (1 - tg) + c11 * tg
            out[c] = (c0 * (1 - tb) + c1 * tb).toInt().coerceIn(0, 255)
        }
    }

    companion object {
        const val SIZE = 33
        // 0.4.1：并发安全缓存，预加载/成片/缩略图多线程共用不打架
        private val cache = java.util.concurrent.ConcurrentHashMap<String, FilmLut>()

        fun load(context: Context, assetPath: String): FilmLut? {
            cache[assetPath]?.let { return it }
            // 自定义 LUT：custom:<id> 存在内部存储 luts/<id>.cube
            if (assetPath.startsWith("custom:")) {
                val id = assetPath.removePrefix("custom:")
                val file = java.io.File(context.filesDir, "luts/$id.cube")
                val lut = runCatching { parseCube(file.readText()) }.getOrNull()
                    ?: return null
                cache[assetPath] = lut
                return lut
            }
            // 0.9.0 光谱烘焙 LUT：base64 原始 RGB 字节（33³×3，索引 (b*33+g)*33+r）
            if (assetPath.startsWith("spectral/")) {
                val raw = runCatching {
                    val text = context.assets.open(assetPath).bufferedReader()
                        .use { it.readText() }
                    android.util.Base64.decode(text, android.util.Base64.DEFAULT)
                }.getOrNull() ?: return null
                if (raw.size != SIZE * SIZE * SIZE * 3) return null
                val lut = FilmLut(raw)
                cache[assetPath] = lut
                return lut
            }
            // LUT 以 base64 文本存放在 assets（便于纯文本仓库同步），加载时解码为 PNG
            val bmp = runCatching {
                val text = context.assets.open(assetPath).bufferedReader().use { it.readText() }
                val bytes = android.util.Base64.decode(text, android.util.Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }.getOrNull() ?: return null
            val lut = fromHald(bmp)
            cache[assetPath] = lut
            return lut
        }

        /** 只查缓存不加载（主线程用，避免同步解码卡顿/闪烁） */
        fun cached(assetPath: String): FilmLut? = cache[assetPath]

        /** 后台预加载（相邻胶卷提前解码，滑到时直接命中缓存） */
        fun preload(context: Context, assetPath: String?) {
            if (assetPath == null || cache.containsKey(assetPath)) return
            Thread { runCatching { load(context.applicationContext, assetPath) } }
                .apply { isDaemon = true }.start()
        }

        /** 解析 .cube 文本（LUT_3D_SIZE + RGB 数据，红最快），重采样到 33^3 */
        fun parseCube(text: String): FilmLut? {
            var size = 0
            val values = ArrayList<Float>(33 * 33 * 33 * 3)
            for (raw in text.lineSequence()) {
                val line = raw.trim()
                when {
                    line.isEmpty() || line.startsWith("#") -> Unit
                    line.startsWith("LUT_3D_SIZE") ->
                        size = line.split(Regex("\\s+")).getOrNull(1)?.toIntOrNull() ?: 0
                    line.startsWith("TITLE") || line.startsWith("DOMAIN") ||
                        line.startsWith("LUT_1D") -> Unit
                    else -> {
                        val parts = line.split(Regex("\\s+"))
                        if (parts.size >= 3) {
                            val r = parts[0].toFloatOrNull()
                            val g = parts[1].toFloatOrNull()
                            val b = parts[2].toFloatOrNull()
                            if (r != null && g != null && b != null) {
                                values.add(r); values.add(g); values.add(b)
                            }
                        }
                    }
                }
            }
            if (size < 2 || values.size < size * size * size * 3) return null
            val data = ByteArray(SIZE * SIZE * SIZE * 3)
            val maxIn = (size - 1).toFloat()
            for (b in 0 until SIZE) {
                for (g in 0 until SIZE) {
                    for (r in 0 until SIZE) {
                        val sr = Math.round(r / (SIZE - 1f) * maxIn)
                        val sg = Math.round(g / (SIZE - 1f) * maxIn)
                        val sb = Math.round(b / (SIZE - 1f) * maxIn)
                        val src = ((sb * size + sg) * size + sr) * 3
                        val dst = ((b * SIZE + g) * SIZE + r) * 3
                        for (c in 0..2) {
                            data[dst + c] = (values[src + c].coerceIn(0f, 1f) * 255f)
                                .toInt().toByte()
                        }
                    }
                }
            }
            return FilmLut(data)
        }

        /** .cube 的 TITLE（没有则 null） */
        fun cubeTitle(text: String): String? {
            for (raw in text.lineSequence()) {
                val line = raw.trim()
                if (line.startsWith("TITLE")) {
                    return line.substringAfter("TITLE").trim().trim('"')
                        .ifBlank { null }
                }
            }
            return null
        }

        /** HaldCLUT：等级 L 的图边长 L^3，网格 L^2，像素序 r 最快、g 次之、b 最慢。 */
        private fun fromHald(bmp: Bitmap): FilmLut {
            val side = bmp.width
            val level = Math.round(Math.cbrt(side.toDouble())).toInt()
            val n = level * level // 网格边长
            val pixels = IntArray(side * side)
            bmp.getPixels(pixels, 0, side, 0, 0, side, side)
            fun hald(r: Int, g: Int, b: Int): Int {
                val idx = (b * n + g) * n + r
                return pixels[idx]
            }
            val data = ByteArray(SIZE * SIZE * SIZE * 3)
            val maxIn = (n - 1).toFloat()
            for (b in 0 until SIZE) {
                for (g in 0 until SIZE) {
                    for (r in 0 until SIZE) {
                        // 最近邻重采样到 33 网格（源网格通常 64 或 144，足够密）
                        val sr = Math.round(r / (SIZE - 1f) * maxIn)
                        val sg = Math.round(g / (SIZE - 1f) * maxIn)
                        val sb = Math.round(b / (SIZE - 1f) * maxIn)
                        val px = hald(sr, sg, sb)
                        val dst = ((b * SIZE + g) * SIZE + r) * 3
                        data[dst] = ((px shr 16) and 0xFF).toByte()
                        data[dst + 1] = ((px shr 8) and 0xFF).toByte()
                        data[dst + 2] = (px and 0xFF).toByte()
                    }
                }
            }
            return FilmLut(data)
        }
    }
}
