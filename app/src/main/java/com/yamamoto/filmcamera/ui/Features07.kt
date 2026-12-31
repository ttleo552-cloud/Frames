package com.yamamoto.filmcamera.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.roundToInt

/**
 * 0.7.0 存负片重印：
 * 拍照时把原图（限边长 3000 的 JPEG）+ 全部拍摄参数 JSON 存 App 私有目录，
 * 「我的胶卷」里点重印可换印相 / 曝光 / 冷暖重新出图，不用重拍。
 * 只保留最近 36 张（约一卷），超出自动删最旧；设置里可一键清理。
 */

data class NegativeEntry(
    val id: String,
    val fileName: String,
    val takenAt: Long,
    val rollId: Int,
    val frameNo: Int,
    val cameraId: String,
    val cameraName: String,
    val filterId: String,
    val filterName: String,
    val signatureId: String,
    val strength: Float,
    val grain: Float,
    val halation: Float,
    val vignette: Float,
    val warmth: Float,
    val fade: Float,
    val feel: Float,
    val lightLeak: Boolean,
    val frameStyle: Int,
    val dateStamp: Boolean,
    val star: Boolean,
    val dust: Boolean,
    val prism: Boolean,
    val fisheye: Boolean,
    val blackMist: Boolean,
    val softFocus: Boolean,
    val polarizer: Boolean,
    val flashFired: Boolean,
    val seed: Int,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("file", fileName).put("takenAt", takenAt)
        .put("rollId", rollId).put("frameNo", frameNo)
        .put("cameraId", cameraId).put("cameraName", cameraName)
        .put("filterId", filterId).put("filterName", filterName)
        .put("signatureId", signatureId)
        .put("strength", strength.toDouble()).put("grain", grain.toDouble())
        .put("halation", halation.toDouble()).put("vignette", vignette.toDouble())
        .put("warmth", warmth.toDouble()).put("fade", fade.toDouble())
        .put("feel", feel.toDouble())
        .put("lightLeak", lightLeak).put("frameStyle", frameStyle)
        .put("dateStamp", dateStamp)
        .put("star", star).put("dust", dust).put("prism", prism)
        .put("fisheye", fisheye).put("blackMist", blackMist)
        .put("softFocus", softFocus).put("polarizer", polarizer)
        .put("flashFired", flashFired).put("seed", seed)

    companion object {
        fun fromJson(o: JSONObject): NegativeEntry = NegativeEntry(
            id = o.optString("id"),
            fileName = o.optString("file"),
            takenAt = o.optLong("takenAt"),
            rollId = o.optInt("rollId"),
            frameNo = o.optInt("frameNo"),
            cameraId = o.optString("cameraId", "classic"),
            cameraName = o.optString("cameraName"),
            filterId = o.optString("filterId"),
            filterName = o.optString("filterName"),
            signatureId = o.optString("signatureId", "none"),
            strength = o.optDouble("strength", 0.45).toFloat(),
            grain = o.optDouble("grain", 1.0).toFloat(),
            halation = o.optDouble("halation", 1.0).toFloat(),
            vignette = o.optDouble("vignette", 1.0).toFloat(),
            warmth = o.optDouble("warmth", 0.0).toFloat(),
            fade = o.optDouble("fade", 0.0).toFloat(),
            feel = o.optDouble("feel", 1.0).toFloat(),
            lightLeak = o.optBoolean("lightLeak"),
            frameStyle = o.optInt("frameStyle"),
            dateStamp = o.optBoolean("dateStamp", true),
            star = o.optBoolean("star"),
            dust = o.optBoolean("dust"),
            prism = o.optBoolean("prism"),
            fisheye = o.optBoolean("fisheye"),
            blackMist = o.optBoolean("blackMist"),
            softFocus = o.optBoolean("softFocus"),
            polarizer = o.optBoolean("polarizer"),
            flashFired = o.optBoolean("flashFired"),
            seed = o.optInt("seed"),
        )
    }
}

object NegativeStore {
    const val MAX_KEEP = 36
    private const val MAX_SIDE = 3000

    private fun dir(context: Context): File =
        File(context.filesDir, "negatives").apply { mkdirs() }

    private fun metaFile(context: Context): File = File(dir(context), "meta.json")

    @Synchronized
    fun list(context: Context): List<NegativeEntry> {
        val f = metaFile(context)
        if (!f.exists()) return emptyList()
        val arr = runCatching { JSONArray(f.readText()) }.getOrNull() ?: return emptyList()
        val out = mutableListOf<NegativeEntry>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val entry = runCatching { NegativeEntry.fromJson(o) }.getOrNull() ?: continue
            if (entry.fileName.isBlank()) continue
            if (!File(dir(context), entry.fileName).exists()) continue
            out += entry
        }
        return out.sortedBy { it.takenAt }
    }

    @Synchronized
    private fun writeMeta(context: Context, items: List<NegativeEntry>) {
        val arr = JSONArray()
        items.forEach { arr.put(it.toJson()) }
        metaFile(context).writeText(arr.toString())
    }

    /**
     * 保存一张负片。original 为未套滤镜的原图（已按画幅裁切）。
     * 超过 MAX_KEEP 张删最旧，存储有界。应在后台线程调用。
     */
    @Synchronized
    fun save(context: Context, original: Bitmap, entry: NegativeEntry): Boolean {
        val longest = maxOf(original.width, original.height)
        val toSave = if (longest > MAX_SIDE) {
            val s = MAX_SIDE.toFloat() / longest
            Bitmap.createScaledBitmap(
                original,
                (original.width * s).roundToInt().coerceAtLeast(1),
                (original.height * s).roundToInt().coerceAtLeast(1),
                true,
            )
        } else {
            original
        }
        val file = File(dir(context), entry.fileName)
        val ok = runCatching {
            file.outputStream().use { toSave.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        }.isSuccess
        if (!ok) return false
        var items = list(context) + entry
        while (items.size > MAX_KEEP) {
            val oldest = items.first()
            runCatching { File(dir(context), oldest.fileName).delete() }
            items = items.drop(1)
        }
        writeMeta(context, items)
        return true
    }

    fun fileOf(context: Context, entry: NegativeEntry): File =
        File(dir(context), entry.fileName)

    /** 负片缩略图（采样解码，不占内存） */
    fun thumb(context: Context, entry: NegativeEntry, size: Int = 360): Bitmap? {
        val path = fileOf(context, entry).absolutePath
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0) return null
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= size) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return runCatching { BitmapFactory.decodeFile(path, opts) }.getOrNull()
    }

    fun loadOriginal(context: Context, entry: NegativeEntry): Bitmap? =
        runCatching { BitmapFactory.decodeFile(fileOf(context, entry).absolutePath) }
            .getOrNull()

    /** 占用字节数（设置页展示） */
    fun sizeBytes(context: Context): Long =
        dir(context).listFiles()?.sumOf { it.length() } ?: 0L

    @Synchronized
    fun clear(context: Context) {
        dir(context).listFiles()?.forEach { runCatching { it.delete() } }
    }
}
