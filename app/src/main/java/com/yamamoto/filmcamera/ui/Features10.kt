package com.yamamoto.filmcamera.ui

import android.content.Context
import android.net.Uri
import android.os.StatFs
import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * 1.0.0 稳定版：备份/恢复、新手引导、存储空间检查、异常兜底。
 * 备份 = frames_prefs 全部键（带类型）+ 自定义 LUT 文件内容（base64），
 * 单个 JSON 文件，换机导入后重启 App 生效。
 */
object BackupManager {
    private const val FORMAT = "frames-backup"
    private const val FORMAT_VERSION = 1
    private const val MAX_LUT_BYTES = 4 * 1024 * 1024

    /** 生成备份 JSON 文本；失败返回 null */
    fun exportJson(context: Context): String? = runCatching {
        val prefs = context.getSharedPreferences("frames_prefs", Context.MODE_PRIVATE)
        val root = JSONObject()
        root.put("format", FORMAT)
        root.put("formatVersion", FORMAT_VERSION)
        root.put("exportedAt", System.currentTimeMillis())
        root.put(
            "appVersion",
            runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            }.getOrNull() ?: "",
        )
        val prefsJson = JSONObject()
        for ((key, value) in prefs.all) {
            val entry = JSONObject()
            when (value) {
                is String -> { entry.put("t", "s"); entry.put("v", value) }
                is Boolean -> { entry.put("t", "b"); entry.put("v", value) }
                is Int -> { entry.put("t", "i"); entry.put("v", value) }
                is Long -> { entry.put("t", "l"); entry.put("v", value) }
                is Float -> { entry.put("t", "f"); entry.put("v", value.toDouble()) }
                is Set<*> -> {
                    entry.put("t", "set")
                    entry.put("v", JSONArray(value.map { it.toString() }))
                }
                else -> continue
            }
            prefsJson.put(key, entry)
        }
        root.put("prefs", prefsJson)
        // 自定义 LUT：清单在 prefs.customLuts 里，这里附文件内容
        val luts = JSONArray()
        val lutDir = File(context.filesDir, "luts")
        lutDir.listFiles()?.filter { it.isFile && it.name.endsWith(".cube") }?.forEach { f ->
            if (f.length() in 1..MAX_LUT_BYTES) {
                val o = JSONObject()
                o.put("name", f.name)
                o.put("data", Base64.encodeToString(f.readBytes(), Base64.NO_WRAP))
                luts.put(o)
            }
        }
        root.put("customLutFiles", luts)
        root.toString(2)
    }.getOrNull()

    /**
     * 导入备份：校验 format 后覆盖 prefs 与自定义 LUT 文件。
     * 返回 (成功, 提示文案)。成功后调用方应重启 Activity 让状态重读。
     */
    fun importJson(context: Context, text: String): Pair<Boolean, String> {
        val root = runCatching { JSONObject(text) }.getOrNull()
            ?: return false to "备份文件读不出来，确认选的是 Frames 备份 JSON"
        if (root.optString("format") != FORMAT) {
            return false to "这不是一卷 Frames 的备份文件"
        }
        if (root.optInt("formatVersion", 0) > FORMAT_VERSION) {
            return false to "备份来自更新版本，先把 App 更新到最新再导入"
        }
        val prefsJson = root.optJSONObject("prefs")
            ?: return false to "备份里没有设置数据"
        return runCatching {
            val prefs = context.getSharedPreferences("frames_prefs", Context.MODE_PRIVATE)
            val editor = prefs.edit().clear()
            val keys = prefsJson.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val entry = prefsJson.optJSONObject(key) ?: continue
                when (entry.optString("t")) {
                    "s" -> editor.putString(key, entry.optString("v"))
                    "b" -> editor.putBoolean(key, entry.optBoolean("v"))
                    "i" -> editor.putInt(key, entry.optInt("v"))
                    "l" -> editor.putLong(key, entry.optLong("v"))
                    "f" -> editor.putFloat(key, entry.optDouble("v").toFloat())
                    "set" -> {
                        val arr = entry.optJSONArray("v") ?: JSONArray()
                        editor.putStringSet(
                            key,
                            (0 until arr.length()).map { arr.optString(it) }.toSet(),
                        )
                    }
                }
            }
            // 导入后不再弹新手引导
            editor.putBoolean("onboarded", true)
            check(editor.commit()) { "写入失败" }
            // 自定义 LUT 文件（只接受 .cube 文件名，防路径穿越）
            val lutDir = File(context.filesDir, "luts").apply { mkdirs() }
            val luts = root.optJSONArray("customLutFiles")
            if (luts != null) {
                for (i in 0 until luts.length()) {
                    val o = luts.optJSONObject(i) ?: continue
                    val name = File(o.optString("name")).name
                    if (!name.endsWith(".cube")) continue
                    val bytes = runCatching {
                        Base64.decode(o.optString("data"), Base64.DEFAULT)
                    }.getOrNull() ?: continue
                    if (bytes.size in 1..MAX_LUT_BYTES) {
                        File(lutDir, name).writeBytes(bytes)
                    }
                }
            }
            true to "恢复完成，正在重新打开一卷…"
        }.getOrElse { false to "恢复失败：${it.message ?: "未知错误"}" }
    }

    fun writeTo(context: Context, uri: Uri): Boolean = runCatching {
        val json = exportJson(context) ?: return false
        context.contentResolver.openOutputStream(uri)?.use {
            it.write(json.toByteArray(Charsets.UTF_8))
        } ?: return false
        true
    }.getOrDefault(false)

    fun readFrom(context: Context, uri: Uri): Pair<Boolean, String> {
        val text = runCatching {
            context.contentResolver.openInputStream(uri)?.use {
                it.readBytes().toString(Charsets.UTF_8)
            }
        }.getOrNull() ?: return false to "备份文件读不出来"
        if (text.length > 32 * 1024 * 1024) return false to "备份文件异常过大"
        return importJson(context, text)
    }
}

/** 存储空间：可用 < 60MB 时提醒（拍照/冲洗/负片都要写盘） */
object StorageGuard {
    fun lowStorage(context: Context): Boolean = runCatching {
        val stat = StatFs(context.filesDir.absolutePath)
        stat.availableBytes < 60L * 1024 * 1024
    }.getOrDefault(false)
}

/**
 * 全局异常兜底：未捕获异常先落盘日志，再自动重启一次回取景页，
 * 不白屏卡死；10 秒内二次崩溃则交回系统，避免重启死循环。
 */
object CrashGuard {
    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val prefs = appContext.getSharedPreferences(
                    "frames_crash", Context.MODE_PRIVATE,
                )
                val now = System.currentTimeMillis()
                val last = prefs.getLong("lastCrashAt", 0L)
                File(appContext.filesDir, "crash.log").writeText(
                    "time=$now thread=${thread.name}\n" +
                        error.stackTraceToString().take(8000),
                )
                if (now - last > 10_000) {
                    prefs.edit().putLong("lastCrashAt", now).commit()
                    val intent = appContext.packageManager
                        .getLaunchIntentForPackage(appContext.packageName)
                        ?.apply {
                            addFlags(
                                android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                                    android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK,
                            )
                        }
                    if (intent != null) {
                        appContext.startActivity(intent)
                        android.os.Process.killProcess(android.os.Process.myPid())
                        return@setDefaultUncaughtExceptionHandler
                    }
                }
            }
            previous?.uncaughtException(thread, error)
        }
    }
}

private data class OnboardPage(
    val frameNo: String,
    val title: String,
    val body: String,
    val accent: Color,
)

private val onboardPages = listOf(
    OnboardPage(
        "01A", "先选一台相机",
        "15 台特色相机，每台有自己的性格：暖黄日常、蓝绿街头、一次性 98、半格双联、CCD 千禧……点货架卡片切换，胶卷和印相会自动配好。",
        Color(0xFFFFC400),
    ),
    OnboardPage(
        "02A", "滑胶片条选胶卷",
        "89 款社区公开胶片 LUT 全原名，排成一条 135 胶片条。滑到哪停在哪，居中那帧自动选中；点任意帧也能直接选。长按取景看原图对比。",
        Color(0xFFFF4D00),
    ),
    OnboardPage(
        "03A", "拍完这一卷，再看",
        "冲洗模式可选：即时看、拍满 36 张整卷揭晓、或次日 9 点揭晓。绝不强制等待——随时切回即时，全部立刻冲好。",
        Color(0xFF2E7D32),
    ),
)

/** 新手引导：三屏胶片条式，可跳过；设置里可重看 */
@Composable
fun OnboardingOverlay(onDone: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val current = onboardPages[page]
    val ink = Color(0xFF141310)
    val cream = Color(0xFFFFF6E3)
    Column(
        Modifier
            .fillMaxSize()
            .background(ink)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFC400))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text("一卷 FRAMES", color = ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.weight(1f))
            Text(
                "跳过",
                color = cream.copy(alpha = 0.65f), fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onDone() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
        Spacer(Modifier.height(36.dp))
        // 135 胶片条示意：黑片基 + 双排齿孔 + 黄色边字
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
                .border(1.dp, cream.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                .padding(vertical = 12.dp),
        ) {
            SprocketRow()
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                onboardPages.forEachIndexed { i, p ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(92.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (i == page) p.accent else cream.copy(alpha = 0.14f),
                            )
                            .clickable { page = i },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            p.frameNo,
                            color = if (i == page) ink else Color(0xFFFFC400),
                            fontSize = 15.sp, fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            SprocketRow()
            Spacer(Modifier.height(8.dp))
            Text(
                "FRAMES 135 · ${current.frameNo} · ISO 200",
                color = Color(0xFFFFC400), fontSize = 11.sp,
                fontFamily = FontFamily.Monospace, letterSpacing = 2.sp,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        Spacer(Modifier.height(34.dp))
        Text(current.title, color = cream, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(12.dp))
        Text(
            current.body,
            color = cream.copy(alpha = 0.75f), fontSize = 15.sp, lineHeight = 23.sp,
        )
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                onboardPages.indices.forEach { i ->
                    Box(
                        Modifier
                            .size(if (i == page) 10.dp else 7.dp)
                            .clip(CircleShape)
                            .background(
                                if (i == page) current.accent
                                else cream.copy(alpha = 0.3f),
                            ),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(current.accent)
                    .clickable {
                        if (page < onboardPages.lastIndex) page++ else onDone()
                    }
                    .padding(horizontal = 26.dp, vertical = 13.dp),
            ) {
                Text(
                    if (page < onboardPages.lastIndex) "下一帧" else "开始拍",
                    color = if (page == 2) Color.White else ink,
                    fontSize = 15.sp, fontWeight = FontWeight.Black,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun SprocketRow() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        repeat(9) {
            Box(
                Modifier
                    .width(20.dp)
                    .height(11.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFFFFF6E3).copy(alpha = 0.92f)),
            )
        }
    }
}
