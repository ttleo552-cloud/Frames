package com.yamamoto.filmcamera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.yamamoto.filmcamera.ui.CrashGuard
import com.yamamoto.filmcamera.ui.FilmCameraScreen
import com.yamamoto.filmcamera.update.UpdateChecker
import com.yamamoto.filmcamera.update.InAppUpdateDialog
import com.yamamoto.filmcamera.update.UpdateInfo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.install(this)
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

                    // 自动更新：启动时静默检查 GitHub Releases，有新版才弹窗，
                    // 点「立即更新」在 App 内下载安装，不跳浏览器（0.9.0）。
                    var update by remember { mutableStateOf<UpdateInfo?>(null) }
                    LaunchedEffect(Unit) {
                        update = UpdateChecker.check(currentVersion)
                    }
                    update?.let { info ->
                        InAppUpdateDialog(info) { update = null }
                    }
                }
            }
        }
    }
}
