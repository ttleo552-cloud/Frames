package com.yamamoto.filmcamera

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.yamamoto.filmcamera.ui.FilmCameraScreen
import com.yamamoto.filmcamera.update.UpdateChecker
import com.yamamoto.filmcamera.update.UpdateInfo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val currentVersion = runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName
        }.getOrNull() ?: "0.1.0"
        setContent {
            MaterialTheme(
                // 0.4.0：奶油白控制舱 + Kodak 黄 + 橙红快门
                colorScheme = darkColorScheme(
                    primary = Color(0xFFFF4D00),
                    secondary = Color(0xFFFFC400),
                    background = Color(0xFF141310),
                    surface = Color(0xFFFFF6E3),
                    onBackground = Color(0xFFFFF6E3),
                    onSurface = Color(0xFF141310),
                    onPrimary = Color.White,
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    FilmCameraScreen()

                    // 自动更新：启动时静默检查 GitHub Releases，有新版才弹窗。
                    val context = LocalContext.current
                    var update by remember { mutableStateOf<UpdateInfo?>(null) }
                    LaunchedEffect(Unit) {
                        update = UpdateChecker.check(currentVersion)
                    }
                    update?.let { info ->
                        AlertDialog(
                            onDismissRequest = { update = null },
                            title = { Text("有新版本 ${info.version}") },
                            text = {
                                Text(
                                    info.notes.ifBlank { "新的一卷已经冲好了，更新后继续拍。" }
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl))
                                    )
                                    update = null
                                }) { Text("立即更新") }
                            },
                            dismissButton = {
                                TextButton(onClick = { update = null }) { Text("稍后") }
                            },
                        )
                    }
                }
            }
        }
    }
}
