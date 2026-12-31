package com.yamamoto.filmcamera.filter

/**
 * 0.9.0 光谱实验引擎：15 台相机逐台映射真实胶片 stock + 印相纸/印相光，
 * 用 spectral_film_lut（Jan Lohse，MIT）离线烘焙 33³ LUT，
 * base64 原始 RGB 字节存 assets/spectral/<cameraId>.b64。
 * 烘焙参数（stock/相纸/印相光/饱和/暗部补偿）经样张接触表两轮校准。
 *
 * 红外梦境：Aerochrome 光谱版在无红外通道输入下呈青绿、肤色发死，
 * 明显差于密度版粉红串扰，故该台光谱模式回退密度管线，不硬上。
 */
object SpectralLuts {
    /** 光谱模式下回退密度管线的相机 */
    private val fallback = setOf("infrared")

    /** 相机 -> 烘焙映射说明（设置页/关于展示用） */
    val mapping: Map<String, String> = mapOf(
        "warm35" to "Gold 200 + Endura Premier · 暖印相",
        "green_neg" to "Pro 400H + Fuji CA Super C · 绿调印相",
        "blue_street" to "UltraMax 400 + Supra Endura · 冷印相 + 推一档",
        "summer_classic" to "Ektar 100 + Supra Endura · 高饱和",
        "sunset" to "Portra 800 + Endura Premier · 琥珀印相",
        "disposable" to "Gold 200 + Fuji CA Super C · 暖印相",
        "ccd" to "Agfa Vista 100 + Endura Premier · 冷印相",
        "instant" to "Fuji FP-100c 即时片直出",
        "half" to "Superia X-Tra 400 + Endura Premier · 暖印相",
        "medium67" to "Portra 160 + Portra Endura · 柔和印相",
        "rangefinder" to "Portra 400 + Endura Premier · 暖印相",
        "infrared" to "光谱版效果差，回退密度管线",
        "toy120" to "Kodak 5219 + Endura Premier · 暖印相",
        "panorama" to "Velvia 50 反转片直出",
        "classic" to "Pro 160S + Endura Premier · 中性印相",
    )

    fun isFallback(cameraId: String): Boolean = cameraId in fallback

    /** 该相机光谱 LUT 资产路径；回退相机返回 null */
    fun assetFor(cameraId: String): String? =
        if (isFallback(cameraId)) null else "spectral/$cameraId.b64"

    /**
     * 光谱模式下胶卷 LUT 叠加强度系数：烘焙 LUT 已含完整胶片+印相，
     * 胶卷 LUT 只作轻微调味，避免双重调色发闷（默认 45% -> 约 16%）。
     */
    const val FILM_LUT_FACTOR = 0.35f
}
