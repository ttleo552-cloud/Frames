package com.yamamoto.filmcamera.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.provider.MediaStore
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * 0.5.0 冲洗房与整卷工具：
 * - 可选冲洗模式（即时 / 拍满整卷 / 次日 9 点），冲洗中照片只存 App 私有目录
 * - 双重曝光合成、整卷接触印相长图、机械过片声合成、导入照片解码
 * 全部自研实现，无外部素材。
 */

enum class DevelopMode(val id: String, val label: String, val desc: String) {
    INSTANT("instant", "即时", "拍完立刻进相册（默认）"),
    ROLL("roll", "整卷", "拍满 36 张整卷揭晓"),
    NEXT_DAY("next_day", "次日", "次日早上 9 点揭晓"),
    ;

    companion object {
        fun byId(id: String?): DevelopMode = entries.firstOrNull { it.id == id } ?: INSTANT
    }
}

data class DevelopingPhoto(
    val fileName: String,
    val takenAt: Long,
    /** 揭晓时间戳；0 = 等整卷拍满 */
    val revealAt: Long,
    val rollId: Int,
    val frameNo: Int,
    val filterName: String,
)

/** 冲洗中照片的私有存储：filesDir 下 developing 目录的 jpg + meta.json */
object DevelopStore {
    private fun dir(context: Context): File =
        File(context.filesDir, "developing").apply { mkdirs() }

    private fun metaFile(context: Context): File = File(dir(context), "meta.json")

    @Synchronized
    fun list(context: Context): List<DevelopingPhoto> {
        val f = metaFile(context)
        if (!f.exists()) return emptyList()
        val arr = runCatching { JSONArray(f.readText()) }.getOrNull() ?: return emptyList()
        val out = mutableListOf<DevelopingPhoto>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("file")
            if (name.isBlank() || !File(dir(context), name).exists()) continue
            out += DevelopingPhoto(
                fileName = name,
                takenAt = o.optLong("takenAt"),
                revealAt = o.optLong("revealAt"),
                rollId = o.optInt("rollId"),
                frameNo = o.optInt("frameNo"),
                filterName = o.optString("filterName"),
            )
        }
        return out.sortedBy { it.takenAt }
    }

    @Synchronized
    private fun writeMeta(context: Context, items: List<DevelopingPhoto>) {
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(
                JSONObject()
                    .put("file", p.fileName)
                    .put("takenAt", p.takenAt)
                    .put("revealAt", p.revealAt)
                    .put("rollId", p.rollId)
                    .put("frameNo", p.frameNo)
                    .put("filterName", p.filterName),
            )
        }
        metaFile(context).writeText(arr.toString())
    }

    /** 把成片存进冲洗罐（私有目录，不进系统相册）。成功返回条目。 */
    @Synchronized
    fun enqueue(
        context: Context,
        bitmap: Bitmap,
        mode: DevelopMode,
        rollId: Int,
        frameNo: Int,
        filterName: String,
        seed: Int,
    ): DevelopingPhoto? {
        val now = System.currentTimeMillis()
        val name = "DEV_${now}_s$seed.jpg"
        val file = File(dir(context), name)
        val ok = runCatching {
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        }.isSuccess
        if (!ok) return null
        val item = DevelopingPhoto(
            fileName = name,
            takenAt = now,
            revealAt = if (mode == DevelopMode.NEXT_DAY) nextNineAm(now) else 0L,
            rollId = rollId,
            frameNo = frameNo,
            filterName = filterName,
        )
        writeMeta(context, list(context) + item)
        return item
    }

    fun fileOf(context: Context, item: DevelopingPhoto): File =
        File(dir(context), item.fileName)

    /** 从清单移除并删除文件（揭晓移入相册后调用） */
    @Synchronized
    fun remove(context: Context, items: List<DevelopingPhoto>) {
        val names = items.map { it.fileName }.toSet()
        items.forEach { runCatching { fileOf(context, it).delete() } }
        writeMeta(context, list(context).filter { it.fileName !in names })
    }

    /** 次日早上 9 点（本地时区） */
    fun nextNineAm(from: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = from
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}

/** 保存到系统相册的 FilmCamera 相册，返回 Uri（供揭晓与长图用） */
fun saveBitmapToGallery(context: Context, bitmap: Bitmap, prefix: String = "FILM"): Uri? {
    val name = prefix + "_" +
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".jpg"
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, name)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/FilmCamera")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
    return try {
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        } ?: return null
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        uri
    } catch (e: Exception) {
        resolver.delete(uri, null, null)
        null
    }
}

/**
 * 双重曝光合成：两张各按约半档曝光（sRGB 域 ×0.70 ≈ 线性减半）后 screen 加色混合，
 * 暗部叠出第二层、高光不过曝成白板。第二张中心裁切对齐第一张尺寸。
 */
fun blendDoubleExposure(first: Bitmap, second: Bitmap): Bitmap {
    val w = first.width
    val h = first.height
    val aligned = centerCropTo(second, w, h)
    val a = IntArray(w * h)
    val b = IntArray(w * h)
    first.getPixels(a, 0, w, 0, 0, w, h)
    aligned.getPixels(b, 0, w, 0, 0, w, h)
    val dim = 0.70f
    for (i in a.indices) {
        val pa = a[i]
        val pb = b[i]
        var outPx = pa and 0xFF000000.toInt()
        for (shift in intArrayOf(16, 8, 0)) {
            val ca = ((pa shr shift) and 0xFF) * dim
            val cb = ((pb shr shift) and 0xFF) * dim
            val mixed = (255f - (255f - ca) * (255f - cb) / 255f).roundToInt()
                .coerceIn(0, 255)
            outPx = outPx or (mixed shl shift)
        }
        a[i] = outPx
    }
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(a, 0, w, 0, 0, w, h)
    return out
}

private fun centerCropTo(src: Bitmap, w: Int, h: Int): Bitmap {
    if (src.width == w && src.height == h) return src
    val scale = maxOf(w.toFloat() / src.width, h.toFloat() / src.height)
    val sw = (src.width * scale).roundToInt().coerceAtLeast(w)
    val sh = (src.height * scale).roundToInt().coerceAtLeast(h)
    val scaled = Bitmap.createScaledBitmap(src, sw, sh, true)
    return Bitmap.createBitmap(scaled, (sw - w) / 2, (sh - h) / 2, w, h)
}

/** 导入照片解码：限边长 + EXIF 方向校正，避免大图 OOM */
fun decodeImportedBitmap(context: Context, uri: Uri, maxSide: Int = 3000): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSide) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    var bmp = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opts)
    } ?: return null
    // EXIF 方向
    val orientation = runCatching {
        resolver.openInputStream(uri)?.use { input ->
            androidx.exifinterface.media.ExifInterface(input)
                .getAttributeInt(
                    androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION,
                    androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL,
                )
        } ?: androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
    }.getOrDefault(androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL)
    val matrix = android.graphics.Matrix()
    when (orientation) {
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_90 ->
            matrix.postRotate(90f)
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_180 ->
            matrix.postRotate(180f)
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_270 ->
            matrix.postRotate(270f)
        androidx.exifinterface.media.ExifInterface.ORIENTATION_FLIP_HORIZONTAL ->
            matrix.postScale(-1f, 1f)
        else -> Unit
    }
    if (!matrix.isIdentity) {
        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
    }
    val longest = maxOf(bmp.width, bmp.height)
    if (longest > maxSide) {
        val s = maxSide.toFloat() / longest
        bmp = Bitmap.createScaledBitmap(
            bmp,
            (bmp.width * s).roundToInt().coerceAtLeast(1),
            (bmp.height * s).roundToInt().coerceAtLeast(1),
            true,
        )
    }
    return bmp
}

/**
 * 整卷接触印相长图：黑片基 + 双排齿孔 + 黄色边字 + 帧号，
 * 每行 6 帧的 135 胶片条拼成长图。frames 为已按拍摄顺序排好的位图。
 */
fun buildContactSheet(frames: List<Bitmap>, title: String): Bitmap {
    val cols = 6
    val frameW = 280
    val frameH = 210 // 4:3 帧格，照片中心裁切填入
    val gap = 10
    val edgeBand = 48 // 齿孔行 + 边字行，两行不重叠
    val headerH = 92
    val footerH = 56
    val rows = maxOf(1, (frames.size + cols - 1) / cols)
    val width = cols * frameW + (cols + 1) * gap
    val rowH = frameH + edgeBand * 2 + gap
    val height = headerH + rows * rowH + footerH
    val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.drawColor(Color.rgb(12, 12, 12))
    val yellow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 196, 0)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
    val cream = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 246, 227) }
    val orange = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 140, 40)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
    // 头部
    yellow.textSize = 44f
    canvas.drawText("一卷 FRAMES", gap + 6f, 58f, yellow)
    orange.textSize = 26f
    canvas.drawText(title, gap + 6f, 88f, orange)
    val dateText = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
    yellow.textSize = 26f
    val dateW = yellow.measureText(dateText)
    canvas.drawText(dateText, width - gap - dateW, 58f, yellow)

    val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    frames.forEachIndexed { index, bmp ->
        val row = index / cols
        val col = index % cols
        val x = gap + col * (frameW + gap)
        val stripTop = headerH + row * rowH
        val y = stripTop + edgeBand
        // 画面中心裁切填入帧格
        val srcRatio = bmp.width.toFloat() / bmp.height
        val dstRatio = frameW.toFloat() / frameH
        val src = if (srcRatio > dstRatio) {
            val sw = (bmp.height * dstRatio).roundToInt()
            Rect((bmp.width - sw) / 2, 0, (bmp.width + sw) / 2, bmp.height)
        } else {
            val sh = (bmp.width / dstRatio).roundToInt()
            Rect(0, (bmp.height - sh) / 2, bmp.width, (bmp.height + sh) / 2)
        }
        canvas.drawBitmap(bmp, src, Rect(x, y, x + frameW, y + frameH), bitmapPaint)
        // 边字：帧号
        orange.textSize = 22f
        canvas.drawText("${index + 1}A", x + 2f, stripTop + 42f, orange)
        yellow.textSize = 18f
        canvas.drawText("FRAMES 35MM", x + 64f, stripTop + 42f, yellow)
        canvas.drawText("▶ ${index + 1}", x + 2f, y + frameH + 42f, yellow)
    }
    // 齿孔：每条胶片上下两排
    for (row in 0 until rows) {
        val stripTop = headerH + row * rowH
        for (bandY in listOf(stripTop + 5f, stripTop + edgeBand + frameH + 5f)) {
            var x = gap.toFloat()
            while (x < width - gap - 26f) {
                canvas.drawRoundRect(RectF(x, bandY, x + 26f, bandY + 14f), 3f, 3f, cream)
                x += 46f
            }
        }
    }
    // 尾部
    yellow.textSize = 24f
    canvas.drawText(
        "拍完这一卷，再看。 · ${frames.size} EXP",
        gap + 6f, height - 18f, yellow,
    )
    return out
}

/**
 * 机械过片声：纯合成（噪声咔哒 + 低频咚声，两段式过片扳手感），无外部素材。
 * 默认关闭，设置里可选开。
 */
object AdvanceSound {
    @Volatile private var track: AudioTrack? = null
    @Volatile private var playedOnce = false

    @Synchronized
    fun play() {
        runCatching {
            val t = track ?: build().also { track = it }
            if (playedOnce) {
                t.stop()
                t.reloadStaticData()
            }
            playedOnce = true
            t.play()
        }
    }

    private fun build(): AudioTrack {
        val sampleRate = 44100
        val durationMs = 240
        val count = sampleRate * durationMs / 1000
        val pcm = ShortArray(count)
        val random = Random(35)
        // 两次咔哒：t=0 与 t=110ms（过片扳手两段行程）
        for (clickStartMs in listOf(0, 110)) {
            val start = sampleRate * clickStartMs / 1000
            val clickLen = sampleRate * 45 / 1000
            for (i in 0 until clickLen) {
                val idx = start + i
                if (idx >= count) break
                val t = i.toFloat() / sampleRate
                val noise = (random.nextFloat() * 2f - 1f) * exp(-t * 220f)
                val thump = sin(2.0 * Math.PI * 170.0 * t).toFloat() * exp(-t * 90f) * 0.55f
                val v = ((noise * 0.8f + thump) * 0.85f).coerceIn(-1f, 1f)
                val mixed = (pcm[idx] / 32767f + v).coerceIn(-1f, 1f)
                pcm[idx] = (mixed * 32767f).roundToInt().toShort()
            }
        }
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(pcm.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        return track
    }
}
