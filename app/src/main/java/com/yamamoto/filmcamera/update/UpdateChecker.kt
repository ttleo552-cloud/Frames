package com.yamamoto.filmcamera.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val version: String,
    val notes: String,
    val downloadUrl: String,
    /** Release 资产 APK 字节数（下载完整性校验用，未知为 -1） */
    val sizeBytes: Long = -1L,
    /** 是否比当前版本新（手动检查时为 false 表示已是最新） */
    val isNewer: Boolean = true,
)

/**
 * 自动更新：启动时检查 GitHub Releases 的最新版本，
 * 比当前 versionName 新就弹窗，点「立即更新」在 App 内下载安装（0.9.0）。
 */
object UpdateChecker {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/ttleo552-cloud/Frames/releases/latest"

    suspend fun check(currentVersion: String, force: Boolean = false): UpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Frames-Android")
            }
            if (conn.responseCode != 200) return@runCatching null
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val tag = json.optString("tag_name").removePrefix("v").trim()
            if (tag.isEmpty()) return@runCatching null
            val newer = isNewer(tag, currentVersion)
            if (!newer && !force) return@runCatching null

            var apkUrl = ""
            var apkSize = -1L
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        apkSize = asset.optLong("size", -1L)
                        break
                    }
                }
            }
            if (apkUrl.isEmpty()) return@runCatching null
            UpdateInfo(
                version = tag,
                notes = json.optString("body").take(500),
                downloadUrl = apkUrl,
                sizeBytes = apkSize,
                isNewer = newer,
            )
        }.getOrNull()
    }

    private fun isNewer(remote: String, current: String): Boolean {
        fun parts(v: String) = v.split(".").map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val r = parts(remote)
        val c = parts(current)
        for (i in 0 until maxOf(r.size, c.size)) {
            val rv = r.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (rv != cv) return rv > cv
        }
        return false
    }
}
