package com.yamamoto.filmcamera.filter

import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.pow

/**
 * 减色密度管线（自研简化模型，原理参考社区公开的负片→印相结构）：
 * linear 输入 → 曝光/滤色增益 → 负片三层 H&D 密度曲线 + DIR 耦合
 * + 染料串扰矩阵 + 橙色遮罩 → 印相 H&D 曲线 → 显示编码。
 * 相机性格 = stock 参数（曝光/伽马/DIR/密度/遮罩）+ 印相滤色，
 * 不是 RGB 整图染色：饱和度随密度走、肤色与白位受遮罩补偿保护。
 * 预览 AGSL 与成片 CPU 共用同一组参数与公式。
 */
data class DensityParams(
    /** 负片曝光增益（linear 域） */
    val exposure: Float = 0.45f,
    /** 印相滤色暖度 -0.2..0.2 */
    val warmth: Float = 0.05f,
    /** H&D 曲线斜率倍率（对比） */
    val gamma: Float = 1f,
    /** DIR 层间耦合强度 */
    val dirK: Float = 0.10f,
    /** 最大密度倍率 */
    val dmaxScale: Float = 1f,
    /** 橙色遮罩量 */
    val mask: Float = 1f,
    /** 印相曝光倍率 */
    val printExposure: Float = 1f,
)

object DensityModel {

    fun srgbToLin(x: Float): Float =
        if (x <= 0.04045f) x / 12.92f else ((x + 0.055f) / 1.055f).pow(2.4f)

    fun linToSrgb(x: Float): Float {
        val c = x.coerceIn(0f, 1f)
        return if (c <= 0.0031308f) c * 12.92f
        else 1.055f * c.pow(1f / 2.4f) - 0.055f
    }

    /**
     * 单像素密度变换。输入输出 sRGB 0..255。
     * [autoPrintEv] 有界 auto-print 曝光偏移（EV，成片端按平均亮度算）。
     */
    fun applyPixel(
        rIn: Int, gIn: Int, bIn: Int,
        p: DensityParams,
        autoPrintEv: Float = 0f,
        out: IntArray,
    ) {
        val gain = p.exposure * 2f.pow(autoPrintEv)
        var lr = srgbToLin(rIn / 255f) * gain
        var lg = srgbToLin(gIn / 255f) * gain
        var lb = srgbToLin(bIn / 255f) * gain
        // 三层光谱灵敏度（含轻微串扰）
        val hr = lr + 0.06f * lg + 0.01f * lb
        val hg = 0.05f * lr + lg + 0.08f * lb
        val hb = 0.01f * lr + 0.10f * lg + lb
        // 负片 H&D
        val dmin = floatArrayOf(0.18f, 0.16f, 0.14f)
        val dmax = floatArrayOf(2.05f, 1.95f, 1.85f)
        val mid = floatArrayOf(-0.62f, -0.60f, -0.58f)
        val slope = floatArrayOf(1.10f, 1.08f, 1.06f)
        val h = floatArrayOf(hr, hg, hb)
        val d = FloatArray(3)
        for (i in 0..2) {
            val logH = log10(h[i].coerceAtLeast(1e-5f))
            val s = slope[i] / p.gamma
            d[i] = dmin[i] + (dmax[i] * p.dmaxScale - dmin[i]) /
                (1f + exp(-(logH - mid[i]) / s * 2.2f))
        }
        // DIR 耦合：邻层抑制，颜色更纯更密
        val sum = d[0] + d[1] + d[2]
        for (i in 0..2) {
            d[i] = (d[i] - p.dirK * (sum - d[i]) / 2f + p.dirK * 0.55f)
                .coerceIn(0.05f, 2.6f)
        }
        // 染料 unwanted absorption 串扰 + 橙色遮罩
        var dr = d[0] + 0.10f * d[1] + 0.04f * d[2] + 0.52f * p.mask
        var dg = 0.16f * d[0] + d[1] + 0.10f * d[2] + 0.30f * p.mask
        var db = 0.05f * d[0] + 0.22f * d[1] + d[2] + 0.10f * p.mask
        // 负片透射 → 放大机印相（滤色平衡遮罩 + 暖度）
        // 印相滤色已按中性灰阶校准（0.4.1）：旧比例 (3.31/1.88/1.26) 让灰阶偏绿青发脏
        val filtR = 3.31f * (1f + p.warmth)
        val filtG = 2.10f
        val filtB = 1.10f * (1f - p.warmth * 1.5f)
        val printGain = 5f * p.printExposure
        val logHp = floatArrayOf(
            log10((10f.pow(-dr) * filtR * printGain).coerceAtLeast(1e-5f)),
            log10((10f.pow(-dg) * filtG * printGain).coerceAtLeast(1e-5f)),
            log10((10f.pow(-db) * filtB * printGain).coerceAtLeast(1e-5f)),
        )
        val pdmin = floatArrayOf(0.03f, 0.035f, 0.045f)
        val pdmax = floatArrayOf(2.15f, 2.10f, 2.05f)
        val pmid = floatArrayOf(0.02f, 0f, -0.02f)
        val pslope = floatArrayOf(0.65f, 0.64f, 0.63f)
        val refl = FloatArray(3)
        for (i in 0..2) {
            val dp = pdmin[i] + (pdmax[i] - pdmin[i]) /
                (1f + exp(-(logHp[i] - pmid[i]) / (pslope[i] / p.gamma) * 2.2f))
            refl[i] = 10f.pow(-dp)
        }
        // 相纸白微暖 + 显示编码
        out[0] = (linToSrgb(refl[0] * 1.02f / 0.92f) * 255f).toInt().coerceIn(0, 255)
        out[1] = (linToSrgb(refl[1] / 0.92f) * 255f).toInt().coerceIn(0, 255)
        out[2] = (linToSrgb(refl[2] * 0.96f / 0.92f) * 255f).toInt().coerceIn(0, 255)
    }
}
