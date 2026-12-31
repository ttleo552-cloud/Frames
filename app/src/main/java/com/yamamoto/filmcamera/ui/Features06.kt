package com.yamamoto.filmcamera.ui

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.util.Base64
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.yamamoto.filmcamera.MainActivity
import com.yamamoto.filmcamera.R
import com.yamamoto.filmcamera.filter.FilmFilters
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * 0.6.0 新功能模块：
 * - 次日揭晓后台通知（AlarmManager 非精确闹钟 + 开机重排，拒绝通知权限不崩）
 * - 配方码 + 二维码分享卡（ZXing 生成，Apache-2.0，见 THIRD_PARTY_NOTICES）
 * - 月度 Recap 海报 + 拍摄日志（0.6 起记录相机/胶卷，供统计）
 * - 桌面小组件（今日三卷 / 剩余张数 / 冲洗状态）
 */

// ================= 次日揭晓通知 =================

object RevealNotifier {
    private const val CHANNEL_ID = "develop_reveal"
    private const val NOTIFY_ID = 6001
    private const val ALARM_REQUEST = 6002

    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    private fun alarmIntent(context: Context): PendingIntent {
        val intent = Intent(context, RevealAlarmReceiver::class.java)
            .setAction("com.yamamoto.filmcamera.REVEAL_DUE")
        return PendingIntent.getBroadcast(
            context, ALARM_REQUEST, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /**
     * 按冲洗罐里最近的揭晓时间排一次闹钟；没有待揭晓则取消。
     * 用 setAndAllowWhileIdle 非精确闹钟：不需要精确闹钟权限，
     * 系统可能稍晚几分钟送达，揭晓本身在打开 App 时完成。
     */
    fun schedule(context: Context) {
        runCatching {
            val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val next = DevelopStore.list(context)
                .map { it.revealAt }
                .filter { it > System.currentTimeMillis() }
                .minOrNull()
            if (next == null) {
                alarm.cancel(alarmIntent(context))
            } else {
                alarm.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, next, alarmIntent(context),
                )
            }
        }
    }

    /** 到期且仍有待揭晓照片时发通知；点开进 App 自动揭晓 */
    fun notifyIfDue(context: Context) {
        val now = System.currentTimeMillis()
        val due = DevelopStore.list(context).count { it.revealAt in 1..now }
        if (due == 0) {
            schedule(context)
            return
        }
        if (!hasPermission(context)) return // 拒绝权限：静默，打开 App 仍会揭晓
        runCatching {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
            if (Build.VERSION.SDK_INT >= 26) {
                manager.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID, "冲洗完成", NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply { description = "次日冲洗到期提醒" },
                )
            }
            val openIntent = PendingIntent.getActivity(
                context, NOTIFY_ID,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("你的胶卷冲洗好了")
                .setContentText("$due 张照片已冲洗完成，点开揭晓。拍完这一卷，再看。")
                .setContentIntent(openIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            manager.notify(NOTIFY_ID, notification)
        }
        schedule(context)
    }
}

class RevealAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        RevealNotifier.notifyIfDue(context)
        FramesWidgetProvider.refresh(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            RevealNotifier.schedule(context)
            FramesWidgetProvider.refresh(context)
        }
    }
}

// ================= 拍摄日志（Recap 统计） =================

data class ShotLogEntry(
    val at: Long,
    val cameraName: String,
    val filterName: String,
    /** 0.7 起记录卷号 / 帧号 / 瑕疵种子，整卷长图与 Recap 按卷号严格切分 */
    val rollId: Int = 0,
    val frameNo: Int = 0,
    val seed: Int = 0,
)

/** 0.6 起每拍一张记一条（上限 600 条），供月度 Recap 统计最常用相机/胶卷 */
object ShotLog {
    private const val KEY = "shotLog"

    @Synchronized
    fun record(
        context: Context,
        cameraName: String,
        filterName: String,
        rollId: Int = 0,
        frameNo: Int = 0,
        seed: Int = 0,
    ) {
        runCatching {
            val prefs = context.getSharedPreferences("frames_prefs", Context.MODE_PRIVATE)
            val arr = JSONArray(prefs.getString(KEY, "[]"))
            arr.put(
                JSONObject()
                    .put("at", System.currentTimeMillis())
                    .put("cam", cameraName)
                    .put("film", filterName)
                    .put("roll", rollId)
                    .put("frame", frameNo)
                    .put("seed", seed),
            )
            val trimmed = JSONArray()
            val start = maxOf(0, arr.length() - 600)
            for (i in start until arr.length()) trimmed.put(arr.getJSONObject(i))
            prefs.edit().putString(KEY, trimmed.toString()).apply()
        }
    }

    fun all(context: Context): List<ShotLogEntry> {
        val prefs = context.getSharedPreferences("frames_prefs", Context.MODE_PRIVATE)
        val arr = runCatching { JSONArray(prefs.getString(KEY, "[]")) }
            .getOrNull() ?: return emptyList()
        val out = mutableListOf<ShotLogEntry>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out += ShotLogEntry(
                at = o.optLong("at"),
                cameraName = o.optString("cam"),
                filterName = o.optString("film"),
                rollId = o.optInt("roll"),
                frameNo = o.optInt("frame"),
                seed = o.optInt("seed"),
            )
        }
        return out
    }

    fun thisMonth(context: Context): List<ShotLogEntry> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val from = cal.timeInMillis
        return all(context).filter { it.at >= from }
    }
}

// ================= 配方码 + 二维码 =================

object RecipeCodec {
    const val PREFIX = "FRAMES1:"

    fun encode(json: JSONObject): String =
        PREFIX + Base64.encodeToString(
            json.toString().toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP,
        )

    /** 解析配方码；容忍前后空白与换行，非法返回 null */
    fun decode(code: String): JSONObject? {
        val trimmed = code.trim().replace("\\s".toRegex(), "")
        if (!trimmed.startsWith(PREFIX)) return null
        return runCatching {
            val bytes = Base64.decode(
                trimmed.removePrefix(PREFIX),
                Base64.URL_SAFE or Base64.NO_WRAP,
            )
            JSONObject(String(bytes, Charsets.UTF_8))
        }.getOrNull()
    }

    fun qrBitmap(content: String, size: Int = 720): Bitmap? = runCatching {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8",
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                pixels[y * size + x] =
                    if (matrix[x, y]) Color.rgb(20, 19, 16) else Color.WHITE
            }
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        bmp
    }.getOrNull()

    /** 配方分享卡：奶油底 + 黑边 + 二维码 + 配方名，扫码或复制配方码导入 */
    fun shareCard(name: String, subtitle: String, code: String): Bitmap? {
        val qr = qrBitmap(code, 640) ?: return null
        val w = 900
        val h = 1180
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(20, 19, 16) }
        val cream = Paint().apply { color = Color.rgb(255, 246, 227) }
        val yellow = Paint().apply { color = Color.rgb(255, 196, 0) }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), cream)
        canvas.drawRect(0f, 0f, w.toFloat(), 150f, yellow)
        ink.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        ink.textSize = 54f
        canvas.drawText("一卷 FRAMES · 配方", 48f, 98f, ink)
        ink.textSize = 52f
        canvas.drawText(name.take(16), 48f, 248f, ink)
        ink.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        ink.textSize = 30f
        ink.color = Color.rgb(120, 110, 90)
        canvas.drawText(subtitle.take(34), 48f, 302f, ink)
        // 二维码白卡 + 黑边
        val card = RectF(110f, 348f, 790f, 1028f)
        val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(card, 28f, 28f, white)
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.rgb(20, 19, 16)
        }
        canvas.drawRoundRect(card, 28f, 28f, border)
        canvas.drawBitmap(qr, null, Rect(130, 368, 770, 1008), Paint(Paint.FILTER_BITMAP_FLAG))
        ink.color = Color.rgb(20, 19, 16)
        ink.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        ink.textSize = 32f
        val tip = "在一卷 Frames 设置里粘贴配方码导入"
        canvas.drawText(tip, (w - ink.measureText(tip)) / 2f, 1108f, ink)
        return out
    }
}

// ================= 月度 Recap 海报 =================

/**
 * 月度 Recap：黑片基接触印相海报。
 * frames 为本月照片（拍摄顺序，最多取 12 帧拼贴），stats 为统计行文本。
 */
fun buildRecapPoster(
    title: String,
    stats: List<String>,
    frames: List<Bitmap>,
): Bitmap {
    val cols = 3
    val frameW = 340
    val frameH = 340
    val gap = 14
    val shown = frames.take(12)
    val rows = maxOf(1, (shown.size + cols - 1) / cols)
    val headerH = 300
    val footerH = 96
    val width = gap + cols * (frameW + gap)
    val height = headerH + rows * (frameH + gap + 34) + footerH
    val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.drawColor(Color.rgb(12, 11, 10))
    val yellow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 196, 0)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val cream = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 246, 227)
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val mono = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 140, 40)
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
    yellow.textSize = 64f
    canvas.drawText(title, gap + 8f, 92f, yellow)
    mono.textSize = 30f
    canvas.drawText("一卷 FRAMES · MONTHLY RECAP", gap + 8f, 142f, mono)
    cream.textSize = 36f
    stats.take(3).forEachIndexed { i, line ->
        canvas.drawText(line.take(30), gap + 8f, 204f + i * 48f, cream)
    }
    val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    shown.forEachIndexed { index, bmp ->
        val row = index / cols
        val col = index % cols
        val x = gap + col * (frameW + gap)
        val y = headerH + row * (frameH + gap + 34)
        val side = minOf(bmp.width, bmp.height)
        val src = Rect(
            (bmp.width - side) / 2, (bmp.height - side) / 2,
            (bmp.width + side) / 2, (bmp.height + side) / 2,
        )
        canvas.drawBitmap(bmp, src, Rect(x, y, x + frameW, y + frameH), bitmapPaint)
        mono.textSize = 24f
        canvas.drawText("${index + 1}A  FRAMES 35MM", x + 4f, y + frameH + 28f, mono)
    }
    if (shown.isEmpty()) {
        cream.textSize = 38f
        canvas.drawText("这个月还没拍，拍完这一卷，再看。", gap + 8f, headerH + 90f, cream)
    }
    // 齿孔行（顶部与底部）
    val hole = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 246, 227)
    }
    for (bandY in listOf(14f, height - 44f)) {
        var x = gap.toFloat()
        while (x < width - gap - 30f) {
            canvas.drawRoundRect(RectF(x, bandY, x + 30f, bandY + 16f), 4f, 4f, hole)
            x += 54f
        }
    }
    yellow.textSize = 30f
    canvas.drawText("拍完这一卷，再看。", gap + 8f, height - 58f, yellow)
    return out
}

// ================= 桌面小组件 =================

class FramesWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray,
    ) {
        ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
    }

    companion object {
        /** 今日三卷：与胶卷库同一日期种子算法 */
        fun todayThreeNames(): List<String> {
            val cal = Calendar.getInstance()
            val seed = cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
            return FilmFilters.all.indices.shuffled(Random(seed)).take(3)
                .map { FilmFilters.all[it].name }
        }

        fun buildViews(context: Context): RemoteViews {
            val prefs = context.getSharedPreferences("frames_prefs", Context.MODE_PRIVATE)
            val left = prefs.getInt("exposuresLeft", 36).coerceIn(1, 36)
            val mode = DevelopMode.byId(prefs.getString("developMode", "instant"))
            val developing = runCatching { DevelopStore.list(context).size }
                .getOrDefault(0)
            val views = RemoteViews(context.packageName, R.layout.widget_frames)
            views.setTextViewText(
                R.id.widget_today,
                "今日三卷 · " + todayThreeNames().joinToString(" / "),
            )
            views.setTextViewText(R.id.widget_left, "还剩 $left 张")
            views.setTextViewText(
                R.id.widget_develop,
                when {
                    developing > 0 -> "冲洗罐 $developing 张 · ${mode.label}模式"
                    mode == DevelopMode.INSTANT -> "即时模式 · 拍完进相册"
                    else -> "${mode.label}模式 · 冲洗罐是空的"
                },
            )
            val open = PendingIntent.getActivity(
                context, 6003,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            return views
        }

        fun refresh(context: Context) {
            runCatching {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, FramesWidgetProvider::class.java),
                )
                ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
            }
        }
    }
}
