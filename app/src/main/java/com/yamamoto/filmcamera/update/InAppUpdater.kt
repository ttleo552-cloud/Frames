package com.yamamoto.filmcamera.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * 0.9.0 真·App 内更新：App 内下载 APK（进度/取消/重试）→ 校验大小与
 * APK 可解析性 → FileProvider 拉起系统安装器。不再跳浏览器。
 * 未授权「安装未知应用」时引导去系统设置，回来后继续安装。
 */
object InAppUpdater {

    sealed interface DownloadResult {
        data class Success(val file: File) : DownloadResult
        data class Failure(val reason: String) : DownloadResult
        data object Cancelled : DownloadResult
    }

    /**
     * 下载 APK 到 cacheDir/updates/。expectedSize>0 时校验字节数一致；
     * 另用 PackageManager 解析校验是完整 APK，失败删文件不拉安装器。
     * onProgress(已下载, 总量)；总量未知为 -1。协程取消即中止并删半成品。
     */
    suspend fun download(
        context: Context,
        info: UpdateInfo,
        onProgress: (downloaded: Long, total: Long) -> Unit,
    ): DownloadResult = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, "Frames-${info.version}.apk")
        val tmp = File(dir, "Frames-${info.version}.apk.part")
        try {
            val conn = (URL(info.downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Frames-Android")
            }
            if (conn.responseCode !in 200..299) {
                return@withContext DownloadResult.Failure("下载失败（HTTP ${conn.responseCode}）")
            }
            val total = when {
                info.sizeBytes > 0 -> info.sizeBytes
                conn.contentLengthLong > 0 -> conn.contentLengthLong
                else -> -1L
            }
            var downloaded = 0L
            conn.inputStream.use { input ->
                FileOutputStream(tmp).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress(downloaded, total)
                    }
                }
            }
            // 完整性校验 1：大小与 Release 资产一致（已知时）
            if (info.sizeBytes > 0 && downloaded != info.sizeBytes) {
                tmp.delete()
                return@withContext DownloadResult.Failure(
                    "下载不完整（$downloaded/${info.sizeBytes} 字节），请重试"
                )
            }
            if (downloaded < 100_000) {
                tmp.delete()
                return@withContext DownloadResult.Failure("下载文件异常过小，请重试")
            }
            // 完整性校验 2：能被系统解析为 APK（包名一致）
            val parsed = runCatching {
                context.packageManager.getPackageArchiveInfo(tmp.absolutePath, 0)
            }.getOrNull()
            if (parsed == null || parsed.packageName != context.packageName) {
                tmp.delete()
                return@withContext DownloadResult.Failure("安装包校验失败，请重试")
            }
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            DownloadResult.Success(target)
        } catch (e: CancellationException) {
            tmp.delete()
            DownloadResult.Cancelled
        } catch (e: Exception) {
            tmp.delete()
            DownloadResult.Failure("下载失败：${e.message ?: "网络异常"}")
        }
    }

    /** 是否已授权安装未知应用（Android 8+ 按 App 授权） */
    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            context.packageManager.canRequestPackageInstalls()

    /** 去系统设置授权「安装未知应用」，回来后由 UI 继续安装 */
    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    /** FileProvider 拉起系统安装器 */
    fun install(context: Context, apk: File): Boolean = runCatching {
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", apk,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
