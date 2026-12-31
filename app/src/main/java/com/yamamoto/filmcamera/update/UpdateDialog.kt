package com.yamamoto.filmcamera.update

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private sealed interface UpdateUiState {
    data object Prompt : UpdateUiState
    data class Downloading(val fraction: Float, val label: String) : UpdateUiState
    data class Failed(val reason: String) : UpdateUiState
    data class NeedPermission(val file: File) : UpdateUiState
    data object Installing : UpdateUiState
}

/**
 * App 内更新弹窗：下载进度/百分比、可取消、失败重试；
 * 未授权安装时引导系统设置，授权回来自动继续安装。
 */
@Composable
fun InAppUpdateDialog(info: UpdateInfo, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember(info.version) {
        mutableStateOf<UpdateUiState>(UpdateUiState.Prompt)
    }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }

    fun startInstall(file: File) {
        if (InAppUpdater.canInstall(context)) {
            state = UpdateUiState.Installing
            if (!InAppUpdater.install(context, file)) {
                state = UpdateUiState.Failed("拉起安装器失败，请重试")
            }
        } else {
            state = UpdateUiState.NeedPermission(file)
        }
    }

    fun startDownload() {
        progress = 0f
        state = UpdateUiState.Downloading(0f, "准备下载…")
        downloadJob = scope.launch {
            when (val result = InAppUpdater.download(context, info) { done, total ->
                val fraction = if (total > 0) done.toFloat() / total else 0f
                progress = fraction
                val label = if (total > 0) {
                    String.format(
                        Locale.US, "下载中 %.1f / %.1f MB · %d%%",
                        done / 1048576.0, total / 1048576.0,
                        (fraction * 100).toInt(),
                    )
                } else {
                    String.format(Locale.US, "下载中 %.1f MB", done / 1048576.0)
                }
                state = UpdateUiState.Downloading(fraction, label)
            }) {
                is InAppUpdater.DownloadResult.Success -> startInstall(result.file)
                is InAppUpdater.DownloadResult.Failure ->
                    state = UpdateUiState.Failed(result.reason)
                InAppUpdater.DownloadResult.Cancelled ->
                    state = UpdateUiState.Prompt
            }
        }
    }

    // 从系统设置授权回来：轮询授权状态，授权后自动继续安装
    val needPerm = state as? UpdateUiState.NeedPermission
    LaunchedEffect(needPerm) {
        if (needPerm != null) {
            repeat(150) {
                delay(800)
                if (InAppUpdater.canInstall(context)) {
                    startInstall(needPerm.file)
                    return@LaunchedEffect
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (state !is UpdateUiState.Downloading) onDismiss()
        },
        containerColor = Color(0xFFFFF6E3),
        title = {
            Text(
                "有新版本 ${info.version}",
                color = Color(0xFF141310), fontWeight = FontWeight.Black,
            )
        },
        text = {
            Column {
                when (val s = state) {
                    UpdateUiState.Prompt -> Text(
                        info.notes.ifBlank { "新的一卷已经冲好了，更新后继续拍。" } +
                            "\n\n在 App 内下载安装，不跳浏览器。",
                        color = Color(0xFF141310).copy(alpha = 0.75f),
                        fontSize = 13.sp,
                    )
                    is UpdateUiState.Downloading -> {
                        Text(
                            s.label,
                            color = Color(0xFF141310), fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { s.fraction.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFFFF4D00),
                            trackColor = Color(0xFF141310).copy(alpha = 0.12f),
                        )
                    }
                    is UpdateUiState.Failed -> Text(
                        s.reason,
                        color = Color(0xFFB3261E), fontSize = 13.sp,
                    )
                    is UpdateUiState.NeedPermission -> Text(
                        "下载完成。安装前需要允许一卷 Frames「安装未知应用」，" +
                            "点下面按钮去系统设置打开，回来会自动继续安装。",
                        color = Color(0xFF141310).copy(alpha = 0.75f),
                        fontSize = 13.sp,
                    )
                    UpdateUiState.Installing -> Text(
                        "正在打开系统安装器…",
                        color = Color(0xFF141310).copy(alpha = 0.75f),
                        fontSize = 13.sp,
                    )
                }
            }
        },
        confirmButton = {
            when (state) {
                UpdateUiState.Prompt -> TextButton(onClick = { startDownload() }) {
                    Text("立即更新", color = Color(0xFFFF4D00), fontWeight = FontWeight.Black)
                }
                is UpdateUiState.Downloading -> TextButton(onClick = {
                    downloadJob?.cancel()
                }) { Text("取消下载", color = Color(0xFF141310)) }
                is UpdateUiState.Failed -> TextButton(onClick = { startDownload() }) {
                    Text("重试", color = Color(0xFFFF4D00), fontWeight = FontWeight.Black)
                }
                is UpdateUiState.NeedPermission -> TextButton(onClick = {
                    InAppUpdater.openInstallPermissionSettings(context)
                }) {
                    Text("去设置授权", color = Color(0xFFFF4D00), fontWeight = FontWeight.Black)
                }
                UpdateUiState.Installing -> TextButton(onClick = onDismiss) {
                    Text("完成", color = Color(0xFF141310))
                }
            }
        },
        dismissButton = {
            if (state !is UpdateUiState.Downloading) {
                TextButton(onClick = onDismiss) {
                    Text(
                        if (state is UpdateUiState.NeedPermission) "稍后安装" else "稍后",
                        color = Color(0xFF141310).copy(alpha = 0.6f),
                    )
                }
            }
        },
    )
}
