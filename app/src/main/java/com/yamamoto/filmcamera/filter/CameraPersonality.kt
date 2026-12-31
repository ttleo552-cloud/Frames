package com.yamamoto.filmcamera.filter

/**
 * 特色相机货架：参数化 CameraPreset，相机决定整套性格
 * （招牌色 + 颗粒 + 暗角 + 边框 + 画幅 + 日期印 + 推荐胶卷），
 * 胶卷决定底色，招牌色可再微调。全部自有中文名与参数。
 */
data class CameraPersonality(
    val id: String,
    val name: String,
    val badge: String,
    val desc: String,
    /** 机身卡配色 */
    val bodyColor: Long,
    /** 默认招牌色 id */
    val signatureId: String = "none",
    /** 切换时自动带上的推荐胶卷 id（null = 不换胶卷） */
    val recommendedFilterId: String?,
    /** 切换时默认画幅（Aspect 枚举名，null = 不改） */
    val aspectName: String? = null,
    /** 切换时默认边框（-1 = 不改，0 无 / 1 白 / 2 黑） */
    val frameDefault: Int = -1,
    val grainMul: Float = 1f,
    val vignetteAdd: Float = 0f,
    val saturation: Float = 1f,
    val fadeAdd: Float = 0f,
    val centerFlash: Float = 0f,
    val softBlur: Boolean = false,
    val pixelate: Float = 0f,
    val rgbShift: Int = 0,
    val hardContrast: Boolean = false,
    val digitalNoise: Boolean = false,
    val fisheye: Boolean = false,
    val halfFrame: Boolean = false,
    val instantFrame: Boolean = false,
    val forceLightLeak: Boolean = false,
    val forceDateStamp: Boolean = false,
    val whiteDateStamp: Boolean = false,
    // 照片感觉层参数（每台相机不同，克制为先）
    /** 感觉总强度 0..1 */
    val feel: Float = 0.7f,
    /** 抬黑位 toe */
    val toe: Float = 0.35f,
    /** 高光软肩 rolloff */
    val shoulder: Float = 0.5f,
    /** 高光扩散 glow */
    val diffusion: Float = 0.4f,
    /** 去锐化柔焦 */
    val softness: Float = 0.3f,
    /** 边缘色散 CA */
    val ca: Float = 0.35f,
    // 减色密度管线 stock 参数（胶片+印相映射）
    val density: DensityParams = DensityParams(),
)

object CameraPersonalities {
    val all: List<CameraPersonality> = listOf(
        CameraPersonality(
            id = "warm35", name = "暖黄35", badge = "35",
            desc = "暖黄褪色 · 日常招牌",
            density = DensityParams(exposure = 0.46f, warmth = 0.05f, gamma = 1.0f, dirK = 0.11f),
            bodyColor = 0xFFFFC400, signatureId = "warm_daily",
            recommendedFilterId = "kodak_gold_200",
            grainMul = 0.9f, vignetteAdd = 0.12f, saturation = 0.99f,
            fadeAdd = 0.06f,
        ),
        CameraPersonality(
            id = "green_neg", name = "绿调负片", badge = "NEG",
            desc = "土黄明亮 · 桃粉高光",
            density = DensityParams(exposure = 0.48f, warmth = -0.03f, gamma = 0.94f, dirK = 0.09f, dmaxScale = 0.96f),
            bodyColor = 0xFF00A651, signatureId = "green_earth",
            recommendedFilterId = "fuji_pro_400h",
            grainMul = 0.8f, vignetteAdd = 0.08f, saturation = 0.97f,
        ),
        CameraPersonality(
            id = "blue_street", name = "蓝绿街头", badge = "ST",
            desc = "冷调深黑 · 街头夜闪",
            density = DensityParams(exposure = 0.46f, warmth = -0.10f, gamma = 1.05f, dirK = 0.12f),
            bodyColor = 0xFF003DA5, signatureId = "blue_teal",
            recommendedFilterId = "kodak_ultra_max_400",
            grainMul = 1.1f, vignetteAdd = 0.22f, saturation = 1.0f,
            centerFlash = 0.3f,
        ),
        CameraPersonality(
            id = "summer_classic", name = "夏日经典", badge = "SUM",
            desc = "最浓饱和 · 夏日旅行",
            density = DensityParams(exposure = 0.45f, warmth = 0.04f, gamma = 1.06f, dirK = 0.16f, dmaxScale = 1.05f),
            bodyColor = 0xFFFF7A00, signatureId = "summer_pop",
            recommendedFilterId = "kodak_ektar_100",
            grainMul = 0.8f, vignetteAdd = 0.1f, saturation = 1.05f,
        ),
        CameraPersonality(
            id = "sunset", name = "日落夜景", badge = "DUSK",
            desc = "偏暗偏浓 · 日落氛围",
            density = DensityParams(exposure = 0.44f, warmth = 0.07f, gamma = 1.03f, dirK = 0.12f, printExposure = 1.05f),
            feel = 0.85f, diffusion = 0.65f,
            bodyColor = 0xFF7A1FA2, signatureId = "amber_night",
            recommendedFilterId = "kodak_portra_800",
            grainMul = 1.15f, vignetteAdd = 0.26f, saturation = 1.03f,
            fadeAdd = 0.04f,
        ),
        CameraPersonality(
            id = "disposable", name = "一次性98", badge = "98",
            desc = "强暗角光漏 · 日期印",
            density = DensityParams(exposure = 0.50f, warmth = 0.06f, gamma = 1.04f, dirK = 0.10f),
            feel = 1f, toe = 0.5f, shoulder = 0.55f, diffusion = 0.6f, softness = 0.5f, ca = 0.6f,
            bodyColor = 0xFFE63E00, signatureId = "warm_daily",
            recommendedFilterId = "kodak_gold_200",
            grainMul = 1.35f, vignetteAdd = 0.30f, saturation = 1.08f,
            centerFlash = 0.55f, forceLightLeak = true, forceDateStamp = true,
        ),
        CameraPersonality(
            id = "ccd", name = "CCD千禧", badge = "CCD",
            desc = "干净数码色 · 白时间戳",
            density = DensityParams(exposure = 0.50f, warmth = -0.02f, gamma = 0.99f, dirK = 0.04f, mask = 0.4f),
            feel = 0.35f, toe = 0.1f, shoulder = 0.25f, diffusion = 0.25f, softness = 0.1f, ca = 0.2f,
            bodyColor = 0xFF9AA5B1, signatureId = "cold_street",
            recommendedFilterId = "kodak_colorplus_200",
            grainMul = 0.5f, saturation = 1.04f,
            pixelate = 0.45f, rgbShift = 3,
            hardContrast = true, digitalNoise = true,
            forceDateStamp = true, whiteDateStamp = true,
        ),
        CameraPersonality(
            id = "instant", name = "即时白边", badge = "INST",
            desc = "桃粉褪黑 · 暖白厚边",
            density = DensityParams(exposure = 0.50f, warmth = 0.04f, gamma = 0.92f, dirK = 0.07f, dmaxScale = 0.93f),
            feel = 0.9f, toe = 0.55f, shoulder = 0.6f, diffusion = 0.8f, softness = 0.7f, ca = 0.3f,
            bodyColor = 0xFFFF8FA3, signatureId = "peach_instant",
            recommendedFilterId = "fuji_fp100c", // 0.4.1：PX-70 LUT 发灰绿，FP-100c 更干净
            grainMul = 0.8f, fadeAdd = 0.08f, saturation = 0.96f,
            softBlur = true, instantFrame = true,
        ),
        CameraPersonality(
            id = "half", name = "半格双联", badge = "1/2",
            desc = "两拍拼一张 · 齿孔黑边",
            density = DensityParams(exposure = 0.46f, warmth = 0.05f, gamma = 1.0f, dirK = 0.11f),
            bodyColor = 0xFF141310, signatureId = "warm_daily",
            recommendedFilterId = "fuji_superia_400",
            halfFrame = true,
        ),
        CameraPersonality(
            id = "medium67", name = "中画幅67", badge = "67",
            desc = "方形安静 · 食物人像",
            density = DensityParams(exposure = 0.47f, warmth = 0.03f, gamma = 0.92f, dirK = 0.10f, dmaxScale = 0.97f),
            feel = 0.8f, toe = 0.4f, shoulder = 0.65f, diffusion = 0.6f, softness = 0.5f, ca = 0.25f,
            bodyColor = 0xFF5B7A99, signatureId = "peach_instant",
            recommendedFilterId = "kodak_portra_160",
            aspectName = "R11",
            grainMul = 0.65f, vignetteAdd = 0.18f, saturation = 0.96f,
            fadeAdd = 0.03f, softBlur = true,
        ),
        CameraPersonality(
            id = "rangefinder", name = "旁轴暖调", badge = "RF",
            desc = "暖色锐利 · 肤色好",
            density = DensityParams(exposure = 0.47f, warmth = 0.04f, gamma = 0.96f, dirK = 0.11f),
            bodyColor = 0xFFB08D57, signatureId = "warm_daily",
            recommendedFilterId = "kodak_portra_400",
            grainMul = 0.6f, vignetteAdd = 0.14f, saturation = 1.0f,
        ),
        CameraPersonality(
            id = "infrared", name = "红外梦境", badge = "IR",
            desc = "粉红植被 · 梦幻色",
            density = DensityParams(exposure = 0.46f, warmth = 0.02f, gamma = 0.95f, dirK = 0.08f),
            feel = 0.85f, diffusion = 0.6f, softness = 0.45f,
            bodyColor = 0xFFFF5C8A, signatureId = "infrared_pink",
            recommendedFilterId = "kodak_hie_infrared",
            grainMul = 1.2f, vignetteAdd = 0.18f, saturation = 1.02f,
            fadeAdd = 0.08f,
        ),
        CameraPersonality(
            id = "toy120", name = "玩具120", badge = "120",
            desc = "重暗角漏光 · 边缘柔焦",
            density = DensityParams(exposure = 0.48f, warmth = 0.06f, gamma = 1.02f, dirK = 0.09f),
            feel = 1f, toe = 0.45f, shoulder = 0.5f, diffusion = 0.55f, softness = 0.8f, ca = 0.7f,
            bodyColor = 0xFF2E7D6B, signatureId = "warm_daily",
            recommendedFilterId = "lomography_redscale_100",
            grainMul = 1.3f, vignetteAdd = 0.42f, saturation = 1.05f,
            softBlur = true, forceLightLeak = true,
        ),
        CameraPersonality(
            id = "panorama", name = "齿孔全景", badge = "PANO",
            desc = "16:9 全景 · 黑边齿孔感",
            density = DensityParams(exposure = 0.45f, warmth = 0.03f, gamma = 1.07f, dirK = 0.15f, dmaxScale = 1.04f),
            bodyColor = 0xFF37474F, signatureId = "summer_pop",
            recommendedFilterId = "fuji_velvia_50",
            aspectName = "R169", frameDefault = 2,
            grainMul = 0.9f, vignetteAdd = 0.16f, saturation = 1.02f,
        ),
        CameraPersonality(
            id = "classic", name = "经典135", badge = "135",
            desc = "无额外效果 · 纯胶卷",
            density = DensityParams(exposure = 0.45f, warmth = 0.01f, gamma = 0.98f, dirK = 0.10f),
            feel = 0.25f, toe = 0.2f, shoulder = 0.35f, diffusion = 0.2f, softness = 0.15f, ca = 0.15f,
            bodyColor = 0xFF3A3A3A, signatureId = "none",
            recommendedFilterId = null,
        ),
    )

    fun byId(id: String?): CameraPersonality =
        all.firstOrNull { it.id == id } ?: all[0] // 默认暖黄35
}
