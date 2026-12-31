package com.yamamoto.filmcamera.ui

import android.content.Context
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CaptureRequest
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * 0.8.0 手动对焦 / 直方图 / 水平仪。
 * - MF 走 Camera2Interop CaptureRequestOptions：关 AF + LENS_FOCUS_DISTANCE（屈光度），
 *   不重绑相机、不闪；设备不支持（最小对焦距离为 0/null）时如实返回 null，UI 隐藏并提示。
 * - 直方图从 PreviewView 抽样帧（COMPATIBLE 模式 bitmap）缩到 64 边算亮度分布，
 *   400ms 一次、后台线程，不占预览管线。
 * - 水平仪用加速度计重力方向算横滚角，变化 >0.2° 才更新状态防抖；
 *   0.9.0 横屏适配：不折叠角度（横握时约 ±90°），水平线始终对齐地平线，
 *   变绿/读数按距最近水平方向（竖握 0°/横握 ±90°）的偏差算。
 */

object ManualFocus {
    /** 最小对焦距离（屈光度）；null/0 = 设备不支持手动对焦 */
    @OptIn(ExperimentalCamera2Interop::class)
    fun minFocusDiopters(camera: Camera): Float? = runCatching {
        val info = Camera2CameraInfo.from(camera.cameraInfo)
        val v = info.getCameraCharacteristic(
            CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE,
        )
        if (v == null || v <= 0f) null else v
    }.getOrNull()

    /** 滑杆 0..1（近→远）映射屈光度：近端 = 最大屈光度，远端 0 = 无穷远 */
    fun dioptersFor(slider: Float, minFocusDiopters: Float): Float =
        (1f - slider.coerceIn(0f, 1f)) * minFocusDiopters

    /** 对焦距离文案：屈光度倒数 = 米 */
    fun distanceLabel(slider: Float, minFocusDiopters: Float): String {
        val d = dioptersFor(slider, minFocusDiopters)
        if (d < 0.05f) return "∞"
        val meters = 1f / d
        return if (meters < 1f) {
            "${(meters * 100).toInt()}cm"
        } else {
            String.format(java.util.Locale.US, "%.1fm", meters)
        }
    }

    @OptIn(ExperimentalCamera2Interop::class)
    fun apply(camera: Camera, slider: Float, minFocusDiopters: Float): Boolean =
        runCatching {
            val options = CaptureRequestOptions.Builder()
                .setCaptureRequestOption(
                    CaptureRequest.CONTROL_AF_MODE,
                    CaptureRequest.CONTROL_AF_MODE_OFF,
                )
                .setCaptureRequestOption(
                    CaptureRequest.LENS_FOCUS_DISTANCE,
                    dioptersFor(slider, minFocusDiopters),
                )
                .build()
            Camera2CameraControl.from(camera.cameraControl)
                .setCaptureRequestOptions(options)
            true
        }.getOrDefault(false)

    /** 关 MF：清掉手动选项，恢复 CameraX 自动对焦 */
    @OptIn(ExperimentalCamera2Interop::class)
    fun clear(camera: Camera) {
        runCatching {
            Camera2CameraControl.from(camera.cameraControl).clearCaptureRequestOptions()
        }
    }
}

object Histogram {
    const val BINS = 32

    /** 从抽样帧算亮度直方图（归一化 0..1，sqrt 压缩让暗部可见）。后台线程调用。 */
    fun compute(source: Bitmap): FloatArray {
        val small = Bitmap.createScaledBitmap(source, 64, 64, true)
        val pixels = IntArray(64 * 64)
        small.getPixels(pixels, 0, 64, 0, 0, 64, 64)
        if (small !== source) small.recycle()
        val bins = FloatArray(BINS)
        for (p in pixels) {
            val r = (p shr 16) and 0xFF
            val g = (p shr 8) and 0xFF
            val b = p and 0xFF
            val luma = (0.299f * r + 0.587f * g + 0.114f * b).toInt().coerceIn(0, 255)
            bins[luma * BINS / 256] += 1f
        }
        val max = bins.maxOrNull()?.takeIf { it > 0f } ?: 1f
        for (i in bins.indices) bins[i] = sqrt(bins[i] / max)
        return bins
    }
}

/** 横滚角（度；竖握约 0、横握约 ±90，正 = 向右倾）。enabled=false 时注销传感器省电。 */
@Composable
fun rememberRollDegrees(enabled: Boolean): Float {
    val context = LocalContext.current
    var roll by remember { mutableFloatStateOf(0f) }
    DisposableEffect(enabled) {
        if (!enabled) {
            onDispose { }
        } else {
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val sensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val listener = object : SensorEventListener {
                private var last = Float.NaN
                override fun onSensorChanged(event: SensorEvent) {
                    val gx = event.values[0]
                    val gy = event.values[1]
                    // 竖握 gy≈9.8、gx≈0；横握 gx≈±9.8。横滚 = atan2(gx, gy)，
                    // 不折叠，横竖屏过渡时水平线连续转动不跳变
                    val deg = Math.toDegrees(atan2(gx.toDouble(), gy.toDouble())).toFloat()
                    if (last.isNaN() || kotlin.math.abs(deg - last) > 0.2f) {
                        last = deg
                        roll = deg
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            if (sm != null && sensor != null) {
                sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            }
            onDispose { sm?.unregisterListener(listener) }
        }
    }
    return roll
}

/** 距最近水平方向的偏差（度）：竖握以 0°、横握以 ±90° 为水平。 */
fun levelDeviation(roll: Float): Float {
    val cardinals = floatArrayOf(0f, 90f, -90f, 180f, -180f)
    return cardinals.minByOrNull { kotlin.math.abs(roll - it) }
        ?.let { roll - it } ?: roll
}
