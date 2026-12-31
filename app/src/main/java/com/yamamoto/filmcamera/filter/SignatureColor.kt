package com.yamamoto.filmcamera.filter

/**
 * 招牌色层：叠在胶卷 LUT 之后的色彩性格，一眼可辨。
 * 3x3 色彩矩阵串扰 + 饱和度 + 对比 + lift 黑位 + 分离色调 + 褪色。
 * 预览 AGSL 与成片 FilterEngine 同步实现，参数为自有调校。
 */
data class SignatureColor(
    val id: String,
    val name: String,
    /** 3x3 行优先矩阵 */
    val matrix: FloatArray,
    val saturation: Float = 1f,
    val contrast: Float = 1f,
    /** lift 黑位 0..1 */
    val lift: Float = 0f,
    /** 阴影染色 RGB（-30..30） */
    val shadowTint: FloatArray = floatArrayOf(0f, 0f, 0f),
    /** 高光染色 RGB（-30..30） */
    val highlightTint: FloatArray = floatArrayOf(0f, 0f, 0f),
    val fade: Float = 0f,
    // 印相滤色增量（叠加到相机 density 参数，不再整图染色）
    val printWarmth: Float = 0f,
    val printExposure: Float = 1f,
    val printGamma: Float = 1f,
) {
    /** CPU 版变换，成片与样张缩略图共用；输入输出 0..255 */
    fun applyToPixel(rIn: Int, gIn: Int, bIn: Int, out: IntArray) {
        val m = matrix
        var r = m[0] * rIn + m[1] * gIn + m[2] * bIn
        var g = m[3] * rIn + m[4] * gIn + m[5] * bIn
        var b = m[6] * rIn + m[7] * gIn + m[8] * bIn
        val lum = 0.299f * r + 0.587f * g + 0.114f * b
        r = lum + (r - lum) * saturation
        g = lum + (g - lum) * saturation
        b = lum + (b - lum) * saturation
        r = (r - 128f) * contrast + 128f
        g = (g - 128f) * contrast + 128f
        b = (b - 128f) * contrast + 128f
        if (lift > 0f) {
            val add = lift * 42f
            val keep = 1f - lift * 0.32f
            r = r * keep + add
            g = g * keep + add
            b = b * keep + add
        }
        val lumN = (lum / 255f).coerceIn(0f, 1f)
        val shadowW = (1f - lumN) * (1f - lumN)
        val highW = lumN * lumN
        r += shadowTint[0] * shadowW + highlightTint[0] * highW
        g += shadowTint[1] * shadowW + highlightTint[1] * highW
        b += shadowTint[2] * shadowW + highlightTint[2] * highW
        // 肤色保护：橙色带（肤色色相区）向原图回 blend，避免发黄发脏
        val skinMask = if (rIn > 90 && rIn > gIn && gIn > bIn &&
            (rIn - bIn) in 18..130 && (rIn - gIn) in 8..80
        ) 0.55f else 0f
        if (skinMask > 0f) {
            r = r * (1f - skinMask) + rIn * skinMask
            g = g * (1f - skinMask) + gIn * skinMask
            b = b * (1f - skinMask) + bIn * skinMask
        }
        // 白位保护：高光保持奶油白，不整图染色
        val lumIn = 0.299f * rIn + 0.587f * gIn + 0.114f * bIn
        if (lumIn > 215f) {
            val w = ((lumIn - 215f) / 40f).coerceIn(0f, 1f) * 0.55f
            r = r * (1f - w) + lumIn * w
            g = g * (1f - w) + lumIn * 0.99f * w
            b = b * (1f - w) + lumIn * 0.96f * w
        }
        out[0] = r.toInt().coerceIn(0, 255)
        out[1] = g.toInt().coerceIn(0, 255)
        out[2] = b.toInt().coerceIn(0, 255)
    }
}

object SignatureColors {
    val none = SignatureColor(
        id = "none", name = "无",
        matrix = floatArrayOf(1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f),
    )

    val all: List<SignatureColor> = listOf(
        none,
        SignatureColor(
            id = "warm_daily", name = "暖印",
            printWarmth = 0.05f, printExposure = 1.03f,
            // 黄绿偏色、蓝绿去饱和、肤色偏暖
            matrix = floatArrayOf(
                1.04f, 0.03f, -0.02f,
                0.01f, 1.01f, -0.01f,
                -0.03f, 0.01f, 0.93f,
            ),
            saturation = 0.99f, contrast = 0.99f, lift = 0.15f,
            shadowTint = floatArrayOf(3f, 4f, -2f),
            highlightTint = floatArrayOf(8f, 4f, -5f),
            fade = 0.07f,
        ),
        SignatureColor(
            id = "cold_street", name = "冷印",
            printWarmth = -0.06f, printGamma = 1.05f,
            matrix = floatArrayOf(
                0.94f, 0.02f, 0.04f,
                0.0f, 0.99f, 0.05f,
                0.03f, 0.06f, 1.08f,
            ),
            saturation = 0.86f, contrast = 1.10f, lift = 0f,
            shadowTint = floatArrayOf(-4f, 2f, 7f),
            highlightTint = floatArrayOf(-4f, 2f, 8f),
        ),
        SignatureColor(
            id = "amber_night", name = "琥珀印",
            printWarmth = 0.08f, printExposure = 0.97f,
            matrix = floatArrayOf(
                1.10f, 0.04f, -0.03f,
                0.01f, 0.99f, 0.0f,
                -0.04f, 0.02f, 0.90f,
            ),
            saturation = 1.04f, contrast = 1.04f, lift = 0.08f,
            shadowTint = floatArrayOf(-6f, 0f, 12f),
            highlightTint = floatArrayOf(11f, 5f, -6f),
        ),
        SignatureColor(
            id = "summer_pop", name = "浓印",
            printWarmth = 0.02f, printGamma = 1.07f,
            matrix = floatArrayOf(
                1.10f, -0.02f, 0.0f,
                -0.02f, 1.05f, 0.04f,
                0.0f, 0.08f, 1.04f,
            ),
            saturation = 1.20f, contrast = 1.05f, lift = 0.05f,
            shadowTint = floatArrayOf(-4f, 6f, 10f),
            highlightTint = floatArrayOf(8f, 4f, -4f),
        ),
        SignatureColor(
            id = "peach_instant", name = "桃粉印",
            printWarmth = 0.04f, printExposure = 1.06f, printGamma = 0.92f,
            matrix = floatArrayOf(
                1.06f, 0.05f, 0.02f,
                0.03f, 0.98f, 0.03f,
                0.02f, 0.02f, 0.94f,
            ),
            saturation = 0.95f, contrast = 0.93f, lift = 0.40f,
            shadowTint = floatArrayOf(10f, 2f, 6f),
            highlightTint = floatArrayOf(9f, 2f, 4f),
            fade = 0.15f,
        ),
        SignatureColor(
            id = "tungsten_night", name = "钨丝印",
            printWarmth = -0.02f, printGamma = 1.04f,
            matrix = floatArrayOf(
                1.06f, 0.03f, -0.02f,
                -0.02f, 0.94f, 0.02f,
                0.02f, 0.05f, 1.10f,
            ),
            saturation = 1.0f, contrast = 1.06f, lift = 0.05f,
            shadowTint = floatArrayOf(-5f, 1f, 9f),
            highlightTint = floatArrayOf(10f, 4f, -5f),
        ),
        SignatureColor(
            id = "green_earth", name = "绿调印",
            printWarmth = -0.03f,
            matrix = floatArrayOf(
                1.04f, 0.05f, -0.02f,
                0.01f, 1.04f, 0.0f,
                -0.03f, 0.04f, 0.92f,
            ),
            saturation = 0.99f, contrast = 0.99f, lift = 0.15f,
            shadowTint = floatArrayOf(-2f, 8f, 2f),
            highlightTint = floatArrayOf(14f, 6f, 4f),
            fade = 0.06f,
        ),
        SignatureColor(
            id = "blue_teal", name = "蓝调印",
            printWarmth = -0.07f, printGamma = 1.04f,
            matrix = floatArrayOf(
                0.92f, 0.0f, 0.06f,
                -0.02f, 1.02f, 0.06f,
                0.02f, 0.06f, 1.10f,
            ),
            saturation = 1.02f, contrast = 1.08f, lift = 0f,
            shadowTint = floatArrayOf(-5f, 3f, 8f),
            highlightTint = floatArrayOf(-2f, 4f, 10f),
        ),
        SignatureColor(
            id = "infrared_pink", name = "红外印",
            printWarmth = 0.02f,
            // 绿植转粉红：绿色通道串扰进红色
            matrix = floatArrayOf(
                0.72f, 0.62f, 0.05f,
                0.10f, 0.82f, 0.18f,
                0.28f, 0.10f, 0.86f,
            ),
            saturation = 1.05f, contrast = 0.97f, lift = 0.22f,
            shadowTint = floatArrayOf(12f, -2f, 10f),
            highlightTint = floatArrayOf(18f, 2f, 12f),
            fade = 0.1f,
        ),
    )

    fun byId(id: String?): SignatureColor =
        all.firstOrNull { it.id == id } ?: none

    /** 每台特色相机的默认招牌色 */
    fun defaultForCamera(cameraId: String): String = when (cameraId) {
        "disposable" -> "warm_daily"
        "instant" -> "peach_instant"
        "ccd" -> "cold_street"
        "half" -> "warm_daily"
        "fisheye" -> "summer_pop"
        else -> "none"
    }
}
