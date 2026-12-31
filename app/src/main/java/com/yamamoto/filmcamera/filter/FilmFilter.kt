package com.yamamoto.filmcamera.filter

import androidx.compose.ui.graphics.Color

/**
 * One film stock. [matrix] is a 4x5 color matrix (Android ColorMatrix order),
 * [tint] is a soft color wash, [grain] and [vignette] are 0f..1f strengths.
 * The same definition drives both the preview approximation and the saved photo,
 * so what the user picks is what they get.
 */
data class FilmFilter(
    val id: String,
    val name: String,
    val englishName: String,
    val matrix: FloatArray,
    val tint: Color,
    val tintAlpha: Float,
    val grain: Float,
    val vignette: Float,
    /** 真实胶片 LUT 资产路径（t3mujinpack，MIT），null 时用矩阵近似 */
    val lutAsset: String? = null,
    /** 高光光晕强度 0f..1f */
    val halation: Float = 0.5f,
    val swatch: List<Color>,
)

object FilmFilters {
    val all: List<FilmFilter> = listOf(
        FilmFilter(
            id = "warm_gold",
            lutAsset = "luts/warm_gold.b64", halation = 0.55f,
            name = "暖金日常",
            englishName = "WARM GOLD 200",
            matrix = floatArrayOf(
                1.12f, 0.05f, 0.00f, 0f, 8f,
                0.02f, 1.02f, 0.00f, 0f, 2f,
                0.00f, 0.02f, 0.86f, 0f, -6f,
                0f, 0f, 0f, 1f, 0f,
            ),
            tint = Color(0xFFFFB35C), tintAlpha = 0.10f,
            grain = 0.35f, vignette = 0.35f,
            swatch = listOf(Color(0xFFF2C078), Color(0xFFD9822B), Color(0xFF7A4A21)),
        ),
        FilmFilter(
            id = "portrait",
            lutAsset = "luts/portrait.b64", halation = 0.35f,
            name = "清透人像",
            englishName = "PORTRAIT 400",
            matrix = floatArrayOf(
                1.05f, 0.03f, 0.02f, 0f, 10f,
                0.01f, 1.00f, 0.02f, 0f, 8f,
                0.00f, 0.01f, 0.96f, 0f, 6f,
                0f, 0f, 0f, 1f, 0f,
            ),
            tint = Color(0xFFFFD9C4), tintAlpha = 0.08f,
            grain = 0.22f, vignette = 0.22f,
            swatch = listOf(Color(0xFFF6DCC8), Color(0xFFE3A98F), Color(0xFF9C6B57)),
        ),
        FilmFilter(
            id = "teal_street",
            lutAsset = "luts/teal_street.b64", halation = 0.45f,
            name = "青绿街景",
            englishName = "TEAL STREET",
            matrix = floatArrayOf(
                0.92f, 0.02f, 0.04f, 0f, -4f,
                0.00f, 1.06f, 0.05f, 0f, 0f,
                0.02f, 0.08f, 1.08f, 0f, 2f,
                0f, 0f, 0f, 1f, 0f,
            ),
            tint = Color(0xFF2E8C83), tintAlpha = 0.10f,
            grain = 0.40f, vignette = 0.45f,
            swatch = listOf(Color(0xFF9FD8CF), Color(0xFF2E8C83), Color(0xFF173F3B)),
        ),
        FilmFilter(
            id = "faded",
            lutAsset = "luts/faded.b64", halation = 0.65f,
            name = "复古褪色",
            englishName = "FADED 1986",
            matrix = floatArrayOf(
                0.88f, 0.10f, 0.05f, 0f, 22f,
                0.06f, 0.86f, 0.05f, 0f, 20f,
                0.04f, 0.06f, 0.78f, 0f, 18f,
                0f, 0f, 0f, 1f, 0f,
            ),
            tint = Color(0xFFD8C39A), tintAlpha = 0.12f,
            grain = 0.55f, vignette = 0.50f,
            swatch = listOf(Color(0xFFE8DCC0), Color(0xFFB49B72), Color(0xFF6B5B40)),
        ),
        FilmFilter(
            id = "mono",
            lutAsset = "luts/mono.b64", halation = 0.25f,
            name = "黑白粗颗粒",
            englishName = "MONO HP5",
            matrix = floatArrayOf(
                0.32f, 0.55f, 0.13f, 0f, 0f,
                0.32f, 0.55f, 0.13f, 0f, 0f,
                0.32f, 0.55f, 0.13f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f,
            ),
            tint = Color(0xFF000000), tintAlpha = 0f,
            grain = 0.85f, vignette = 0.55f,
            swatch = listOf(Color(0xFFF2F2F2), Color(0xFF8A8A8A), Color(0xFF1A1A1A)),
        ),
        FilmFilter(
            id = "neon_night",
            lutAsset = "luts/neon_night.b64", halation = 0.85f,
            name = "夜晚霓虹",
            englishName = "NEON 800T",
            matrix = floatArrayOf(
                1.02f, 0.00f, 0.08f, 0f, -6f,
                0.00f, 0.98f, 0.10f, 0f, -2f,
                0.10f, 0.04f, 1.18f, 0f, 6f,
                0f, 0f, 0f, 1f, 0f,
            ),
            tint = Color(0xFF3D5AFE), tintAlpha = 0.10f,
            grain = 0.65f, vignette = 0.60f,
            swatch = listOf(Color(0xFF8FA8FF), Color(0xFF3D5AFE), Color(0xFF141A3D)),
        ),
    )
}
