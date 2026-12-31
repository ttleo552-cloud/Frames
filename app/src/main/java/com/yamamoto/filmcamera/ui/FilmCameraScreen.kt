package com.yamamoto.filmcamera.ui

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.yamamoto.filmcamera.filter.CameraPersonalities
import com.yamamoto.filmcamera.filter.CameraPersonality
import com.yamamoto.filmcamera.filter.DensityModel
import com.yamamoto.filmcamera.filter.FilmFilter
import com.yamamoto.filmcamera.filter.FilmFilters
import com.yamamoto.filmcamera.filter.FilmLut
import com.yamamoto.filmcamera.filter.FilmShader
import com.yamamoto.filmcamera.filter.SignatureColor
import com.yamamoto.filmcamera.filter.SignatureColors
import com.yamamoto.filmcamera.filter.FilterEngine
import com.yamamoto.filmcamera.filter.SpectralLuts
import com.yamamoto.filmcamera.update.InAppUpdateDialog
import com.yamamoto.filmcamera.update.UpdateChecker
import com.yamamoto.filmcamera.update.UpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

// —— 0.4.0 设计系统：四主题 token（A 奶油潮流 / B 黑胶暗房 / C 包装 Y2K / D 极简专业）——
private data class FramesTheme(
    val id: String,
    val label: String,
    val cabin: Color,          // 控制舱 / 弹层底色
    val ink: Color,            // 主文字 / 描边
    val accent: Color,         // 徽章 / 选中 / 贴纸
    val onAccent: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val shutter: List<Color>,
    val shutterRing: Color,
    val shutterDot: Color?,    // D 主题黑快门红点
    val chipBg: Color,
    val chipText: Color,
    val filmBase: Color,       // 胶片条片基
    val edge: Color,           // 边字
    val edgeAccent: Color,
    val grayscaleUnselected: Boolean = false,
)

private val Themes = listOf(
    FramesTheme(
        id = "A", label = "A · 奶油潮流",
        cabin = Color(0xFFFFF6E3), ink = Color(0xFF141310),
        accent = Color(0xFFFFC400), onAccent = Color(0xFF141310),
        badgeBg = Color(0xFFFFC400), badgeText = Color(0xFF141310),
        shutter = listOf(Color(0xFFFF4D00), Color(0xFFFFB300)),
        shutterRing = Color(0xFF141310), shutterDot = null,
        chipBg = Color(0xFF141310), chipText = Color(0xFFFFC400),
        filmBase = Color(0xFF141310), edge = Color(0xFFFFC400),
        edgeAccent = Color(0xFFFF8C28),
    ),
    FramesTheme(
        id = "B", label = "B · 黑胶暗房",
        cabin = Color(0xFF101010), ink = Color(0xFFF5EFE6),
        accent = Color(0xFFFF6A00), onAccent = Color(0xFF141310),
        badgeBg = Color(0xFF1E1E1E), badgeText = Color(0xFFFF6A00),
        shutter = listOf(Color(0xFFFF3D00), Color(0xFFFF7A00)),
        shutterRing = Color(0xFF3A3A3A), shutterDot = null,
        chipBg = Color(0xFFFF6A00), chipText = Color(0xFF141310),
        filmBase = Color(0xFF050505), edge = Color(0xFFFF6A00),
        edgeAccent = Color(0xFFFFB300),
    ),
    FramesTheme(
        id = "C", label = "C · 包装 Y2K",
        cabin = Color(0xFFFFD400), ink = Color(0xFF141310),
        accent = Color(0xFFE2001A), onAccent = Color.White,
        badgeBg = Color(0xFF003DA5), badgeText = Color.White,
        shutter = listOf(Color(0xFFE2001A), Color(0xFFFF2E4D)),
        shutterRing = Color(0xFF003DA5), shutterDot = null,
        chipBg = Color(0xFF003DA5), chipText = Color.White,
        filmBase = Color(0xFF141310), edge = Color(0xFFFFD400),
        edgeAccent = Color(0xFFFF6A00),
    ),
    FramesTheme(
        id = "D", label = "D · 极简专业",
        cabin = Color(0xFFF7F7F5), ink = Color(0xFF141310),
        accent = Color(0xFFE63329), onAccent = Color.White,
        badgeBg = Color(0xFF141310), badgeText = Color.White,
        shutter = listOf(Color(0xFF2A2A2A), Color(0xFF000000)),
        shutterRing = Color(0xFF141310), shutterDot = Color(0xFFE63329),
        chipBg = Color(0xFF141310), chipText = Color.White,
        filmBase = Color(0xFF1A1A1A), edge = Color(0xFFD8D8D8),
        edgeAccent = Color(0xFFE63329),
        grayscaleUnselected = true,
    ),
)

private object ThemeState {
    var current by mutableStateOf(Themes[0])
}

// 语义色别名：读 ThemeState.current，切换主题时全界面自动重组
private val Cream: Color get() = ThemeState.current.cabin
private val CreamDeep: Color get() = ThemeState.current.cabin
private val Ink: Color get() = ThemeState.current.ink
private val KodakYellow: Color get() = ThemeState.current.accent
private val OnAccent: Color get() = ThemeState.current.onAccent
private val ShutterOrange: Color get() = ThemeState.current.shutter.first()
private val HeartRed = Color(0xFFFF2E4D)
private val SprocketCream = Color(0xFFFFF6E3)

/**
 * 内置样张缩略图：sample.jpg.b64 只解码一次，方形裁切主体区域，
 * 每款胶卷懒生成套 LUT 的真实效果图并内存缓存，后台线程生成不卡 UI。
 */
private object SampleThumbs {
    private val cache = ConcurrentHashMap<String, Bitmap>()
    @Volatile private var baseSquare: Bitmap? = null
    @Volatile private var baseLarge: Bitmap? = null

    private fun decode(context: Context): Bitmap? {
        baseSquare?.let { return it }
        synchronized(this) {
            baseSquare?.let { return it }
            val bmp = runCatching {
                val text = context.assets.open("sample/sample.jpg.b64")
                    .bufferedReader().use { it.readText() }
                val bytes = android.util.Base64.decode(text, android.util.Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }.getOrNull() ?: return null
            val side = minOf(bmp.width, bmp.height)
            val top = (bmp.height * 0.16f).toInt().coerceAtMost(bmp.height - side)
            val square = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, top, side, side)
            baseLarge = Bitmap.createScaledBitmap(square, 720, 720, true)
            baseSquare = Bitmap.createScaledBitmap(square, 240, 240, true)
            return baseSquare
        }
    }

    /** 同步查缓存（滚动回访直接命中，不闪占位、不重跑生成） */
    fun peek(filter: FilmFilter, large: Boolean = false): Bitmap? =
        cache[filter.id + if (large) "@large" else ""]

    fun peekCamera(cam: CameraPersonality): Bitmap? =
        cache["dens_" + cam.id + "_" + SignatureColors.byId(cam.signatureId).id]

    fun peekSignature(sig: SignatureColor): Bitmap? =
        cache["dens_warm35_" + sig.id]

    fun original(context: Context, large: Boolean): Bitmap? {
        decode(context)
        return if (large) baseLarge else baseSquare
    }

    /** 印相样张缩略图（样张走密度管线 + 印相滤色） */
    fun signatureThumb(context: Context, sig: SignatureColor): Bitmap? {
        return densityThumb(context, CameraPersonalities.byId("warm35"), sig)
    }

    /** 相机货架样张缩略图（该相机 stock 密度参数 + 默认印相） */
    fun cameraThumb(context: Context, cam: CameraPersonality): Bitmap? {
        return densityThumb(context, cam, SignatureColors.byId(cam.signatureId))
    }

    private fun densityThumb(
        context: Context,
        cam: CameraPersonality,
        sig: SignatureColor,
    ): Bitmap? {
        val key = "dens_" + cam.id + "_" + sig.id
        cache[key]?.let { return it }
        val base = original(context, large = false) ?: return null
        val density = cam.density.copy(
            warmth = cam.density.warmth + sig.printWarmth,
            gamma = cam.density.gamma * sig.printGamma,
            printExposure = cam.density.printExposure * sig.printExposure,
        )
        val w = base.width
        val h = base.height
        val pixels = IntArray(w * h)
        base.getPixels(pixels, 0, w, 0, 0, w, h)
        val out = IntArray(3)
        for (i in pixels.indices) {
            val px = pixels[i]
            DensityModel.applyPixel(
                (px shr 16) and 0xFF, (px shr 8) and 0xFF, px and 0xFF,
                density, 0f, out,
            )
            if (sig.id == "infrared_pink") {
                val tmp = IntArray(3)
                sig.applyToPixel(out[0], out[1], out[2], tmp)
                out[0] = tmp[0]; out[1] = tmp[1]; out[2] = tmp[2]
            }
            pixels[i] = (px and 0xFF000000.toInt()) or
                (out[0] shl 16) or (out[1] shl 8) or out[2]
        }
        val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        result.setPixels(pixels, 0, w, 0, 0, w, h)
        cache[key] = result
        return result
    }

    /** 套 LUT 效果图（强度 = 该胶卷默认强度，与预览一致 + 轻微颗粒），应在后台线程调用 */
    fun thumb(context: Context, filter: FilmFilter, large: Boolean = false): Bitmap? {
        val key = filter.id + if (large) "@large" else ""
        cache[key]?.let { return it }
        val base = original(context, large) ?: return null
        val lut = filter.lutAsset?.let { FilmLut.load(context, it) } ?: return base
        val w = base.width
        val h = base.height
        val pixels = IntArray(w * h)
        base.getPixels(pixels, 0, w, 0, 0, w, h)
        val out = IntArray(3)
        val random = Random(filter.id.hashCode())
        val grainAmt = filter.grain * 9f
        for (i in pixels.indices) {
            val px = pixels[i]
            val r0 = (px shr 16) and 0xFF
            val g0 = (px shr 8) and 0xFF
            val b0 = px and 0xFF
            lut.lookup(r0, g0, b0, out)
            val noise = if (grainAmt > 0f) {
                ((random.nextFloat() + random.nextFloat()) - 1f) * grainAmt
            } else 0f
            val r = (r0 + (out[0] - r0) * filter.defaultStrength + noise).toInt().coerceIn(0, 255)
            val g = (g0 + (out[1] - g0) * filter.defaultStrength + noise).toInt().coerceIn(0, 255)
            val b = (b0 + (out[2] - b0) * filter.defaultStrength + noise).toInt().coerceIn(0, 255)
            pixels[i] = (px and 0xFF000000.toInt()) or (r shl 16) or (g shl 8) or b
        }
        val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        result.setPixels(pixels, 0, w, 0, 0, w, h)
        cache[key] = result
        return result
    }
}

@Composable
private fun rememberCameraThumb(cam: CameraPersonality): Bitmap? {
    val context = LocalContext.current
    var bitmap by remember(cam.id) { mutableStateOf(SampleThumbs.peekCamera(cam)) }
    LaunchedEffect(cam.id) {
        if (bitmap == null) {
            bitmap = withContext(Dispatchers.Default) {
                SampleThumbs.cameraThumb(context, cam)
            }
        }
    }
    return bitmap
}

@Composable
private fun rememberSampleThumbForSignature(sig: SignatureColor): Bitmap? {
    val context = LocalContext.current
    var bitmap by remember(sig.id) { mutableStateOf(SampleThumbs.peekSignature(sig)) }
    LaunchedEffect(sig.id) {
        if (bitmap == null) {
            bitmap = withContext(Dispatchers.Default) {
                SampleThumbs.signatureThumb(context, sig)
            }
        }
    }
    return bitmap
}

@Composable
private fun rememberSampleThumb(filter: FilmFilter, large: Boolean = false): Bitmap? {
    val context = LocalContext.current
    var bitmap by remember(filter.id, large) {
        mutableStateOf(SampleThumbs.peek(filter, large))
    }
    LaunchedEffect(filter.id, large) {
        if (bitmap == null) {
            bitmap = withContext(Dispatchers.Default) {
                SampleThumbs.thumb(context, filter, large)
            }
        }
    }
    return bitmap
}

/** 我的配方：胶卷 + 六轴 + 光漏/边框/日期印，JSON 存 SharedPreferences */
private data class SavedRecipe(
    val name: String,
    val filterId: String,
    val strength: Float,
    val grain: Float,
    val halation: Float,
    val vignette: Float,
    val warmth: Float,
    val fade: Float,
    val lightLeak: Boolean,
    val frame: Int,
    val dateStamp: Boolean,
    val signatureId: String = "none",
    val cameraId: String = "classic",
    val feel: Float = 1f,
)

private val Categories = listOf(
    "全部" to null,
    "收藏" to "FAVORITES",
    "彩负" to "COLOR NEGATIVE",
    "反转" to "COLOR SLIDE",
    "黑白" to "BLACK AND WHITE",
    "特色" to "SPECIAL",
)

private fun categoryLabel(englishName: String): String = when (englishName) {
    "COLOR NEGATIVE" -> "彩负"
    "COLOR SLIDE" -> "反转"
    "BLACK AND WHITE" -> "黑白"
    "CUSTOM" -> "自定义"
    "SPECIAL" -> "特色"
    else -> englishName
}

/** 品牌色系统：Kodak 黄→橙红 / Fuji 绿→青 / Ilford 黑→灰 / Agfa 红→钴蓝 */
private data class BrandStyle(val gradient: List<Color>, val text: Color, val brand: String)

private fun brandStyle(filter: FilmFilter): BrandStyle {
    val name = filter.name
    val bw = filter.englishName == "BLACK AND WHITE"
    return when {
        name.startsWith("Polaroid") -> BrandStyle(
            listOf(
                Color(0xFFE2001A), Color(0xFFFF7A00), Color(0xFFFFC400),
                Color(0xFF00A651), Color(0xFF003DA5),
            ),
            Color.White, "POLAROID",
        )
        name.startsWith("Lomography") -> BrandStyle(
            listOf(Color(0xFF1A1A1A), Color(0xFFE2001A)), Color.White, "LOMOGRAPHY",
        )
        name.startsWith("Rollei") -> BrandStyle(
            listOf(Color(0xFF5B7A99), Color(0xFF2E4057)), Color.White, "ROLLEI",
        )
        name.contains("CreativePack") -> BrandStyle(
            listOf(Color(0xFF7A1FA2), Color(0xFF00A9CE), Color(0xFFFF7A00)),
            Color.White, "CREATIVE",
        )
        name.startsWith("Kodak") -> BrandStyle(
            if (bw) listOf(Color(0xFF2B2B2B), Color(0xFF000000))
            else listOf(KodakYellow, Color(0xFFFF7A00), Color(0xFFE63E00)),
            if (bw) KodakYellow else Ink, "KODAK",
        )
        name.startsWith("Fuji") -> BrandStyle(
            if (bw) listOf(Color(0xFF0B3D2E), Color(0xFF06231B))
            else listOf(Color(0xFF00A651), Color(0xFF00907A), Color(0xFF00A9CE)),
            Color.White, "FUJIFILM",
        )
        name.startsWith("Ilford") -> BrandStyle(
            listOf(Color(0xFF3A3A3A), Color(0xFF111111)), Color.White, "ILFORD",
        )
        else -> BrandStyle( // Agfa
            if (bw) listOf(Color(0xFFB00020), Color(0xFF1A1A1A))
            else listOf(Color(0xFFE2001A), Color(0xFF7A1FA2), Color(0xFF003DA5)),
            Color.White, "AGFA",
        )
    }
}

private fun isoOf(filter: FilmFilter): String =
    Regex("""\d{2,4}""").findAll(filter.name).lastOrNull()?.value ?: "35"

private fun seriesOf(filter: FilmFilter): String {
    val brandWords = setOf("Kodak", "Fuji", "Ilford", "Agfa", "AGFA")
    val words = filter.name.split(" ").filter { word ->
        word !in brandWords && !word.matches(Regex("""\d+[A-Za-z]*""")) &&
            !word.matches(Regex("""[A-Za-z]?\d+"""))
    }
    return words.take(2).joinToString(" ").ifBlank { "FILM" }
}

private fun isoInt(filter: FilmFilter): Int = isoOf(filter).toIntOrNull() ?: 400

/** 胶卷信息卡内容：按类型 + ISO + 品牌规则生成，不逐卷编造参数 */
private fun filmAdvice(filter: FilmFilter): Pair<String, String> {
    val iso = isoInt(filter)
    val brandNote = when {
        filter.name.startsWith("Polaroid") -> "即时片奶油感"
        filter.name.startsWith("Lomography") -> "Lomo 随意感"
        filter.name.startsWith("Rollei") -> "禄来灰阶"
        filter.name.contains("CreativePack") -> "创意强风格"
        filter.name.startsWith("Kodak") -> "柯达暖调"
        filter.name.startsWith("Fuji") -> "富士青绿"
        filter.name.startsWith("Ilford") -> "伊尔福高反差"
        else -> "爱克发复古味"
    }
    return when {
        filter.englishName == "SPECIAL" -> when {
            filter.name.contains("XPRO") || filter.name.contains("X-Pro") ->
                "街头、夜景、想要意外色彩时" to
                "交叉冲洗偏色和高反差是特色；曝光宁欠勿过，颜色会自己发挥。$brandNote。"
            filter.name.contains("Redscale") ->
                "夕阳、逆光、暖色场景" to
                "红鳞片把世界染成火红；强光下最出片，阴天会偏暗。$brandNote。"
            filter.name.contains("CreativePack") ->
                "想要强风格直出时" to
                "创意包效果偏强，默认强度已调低；可在设置六轴里再收。$brandNote。"
            else ->
                "人像、日常、派对氛围" to
                "即时/撕拉片柔和褪色是招牌；光线充足时肤色最润。$brandNote。"
        }
        filter.englishName == "BLACK AND WHITE" -> when {
            iso >= 1600 -> "夜景街头、livehouse、粗颗粒纪实" to
                "高感黑白颗粒粗是特色；按中间调测光，保住高光别死白。$brandNote。"
            iso <= 125 -> "晴天建筑、静物、细腻光影" to
                "低感细腻，适合强光下拍层次；阴影别压太死。$brandNote。"
            else -> "街头、纪实、人文日常" to
                "万能黑白感光度；注意光影对比，宁欠勿过。$brandNote。"
        }
        filter.englishName == "COLOR SLIDE" ->
            "风光、建筑、色彩浓烈的场景" to
                "反转片宽容度低，曝光要准；宁欠 1/3 档保高光，避开大光比。$brandNote。"
        iso >= 800 -> "夜景、室内、氛围感抓拍" to
            "高感彩负颗粒明显；注意快门速度防抖，灯光下色彩最出片。$brandNote。"
        iso <= 160 -> "人像、晴天、柔和肤色" to
            "低感彩负可过曝 1 档更通透，肤色最润；阴天慎用。$brandNote。"
        else -> "日常、旅行、阴天街景" to
            "万能日常卷；过曝半档到一档色彩更饱满。$brandNote。"
    }
}

/** 画幅：long:short，竖拍自动取倒数 */
private enum class Aspect(val label: String, val longShort: Float?) {
    FULL("FULL", null),
    R32("3:2", 1.5f),
    R11("1:1", 1f),
    R169("16:9", 16f / 9f),
}

@Composable
fun FilmCameraScreen() {
    val context = LocalContext.current
    // 1.0.0 新手引导：首次打开三屏胶片条引导，可跳过；设置可重看
    val onboardPrefs = remember {
        context.getSharedPreferences("frames_prefs", Context.MODE_PRIVATE)
    }
    var onboarded by remember {
        mutableStateOf(onboardPrefs.getBoolean("onboarded", false))
    }
    if (!onboarded) {
        OnboardingOverlay(onDone = {
            onboardPrefs.edit().putBoolean("onboarded", true).apply()
            onboarded = true
        })
        return
    }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    if (hasPermission) {
        CameraContent()
    } else {
        PermissionContent(onRequest = { launcher.launch(Manifest.permission.CAMERA) })
    }
}

@Composable
private fun PermissionContent(onRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(ThemeState.current.badgeBg)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("一卷 FRAMES", color = ThemeState.current.badgeText, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(28.dp))
        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = Ink, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(20.dp))
        Text("一卷需要相机权限", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(10.dp))
        Text(
            "照片只会保存在你的相册里，不会上传到任何地方。",
            color = Ink.copy(alpha = 0.7f),
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRequest) { Text("允许使用相机") }
        Spacer(Modifier.height(14.dp))
        val ctx = androidx.compose.ui.platform.LocalContext.current
        Text(
            "如果点允许没反应，去系统设置里打开相机权限",
            color = Ink.copy(alpha = 0.55f), fontSize = 13.sp,
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .clickable {
                    runCatching {
                        ctx.startActivity(
                            Intent(
                                android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:" + ctx.packageName),
                            )
                        )
                    }
                }
                .padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun CameraContent() {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("frames_prefs", Context.MODE_PRIVATE) }

    // —— 状态（带持久化恢复） ——
    var filterIndex by remember {
        val savedId = prefs.getString("filterId", null)
        var idx = FilmFilters.all.indexOfFirst { it.id == savedId }
        if (idx < 0 && savedId != null && savedId.startsWith("custom_")) {
            val arr = runCatching {
                org.json.JSONArray(prefs.getString("customLuts", "[]"))
            }.getOrNull()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    if ("custom_" + arr.getJSONObject(i).optString("id") == savedId) {
                        idx = FilmFilters.all.size + i
                    }
                }
            }
        }
        mutableIntStateOf(if (idx >= 0) idx else 14) // 默认 Kodak Gold 200
    }
    var category by remember { mutableStateOf(prefs.getString("category", "全部") ?: "全部") }
    var favorites by remember {
        mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet())
    }
    var gridOn by remember { mutableStateOf(prefs.getBoolean("grid", false)) }
    var dateStamp by remember { mutableStateOf(prefs.getBoolean("dateStamp", true)) }
    var aspect by remember {
        mutableStateOf(
            runCatching { Aspect.valueOf(prefs.getString("aspect", "FULL") ?: "FULL") }
                .getOrDefault(Aspect.FULL)
        )
    }
    var flashMode by remember {
        mutableIntStateOf(prefs.getInt("flashMode", ImageCapture.FLASH_MODE_OFF))
    }
    var strength by remember {
        // 0.4.1 颜色重校：旧版持久化的 0.82 强度会继续双重调色，首次升级重置为新默认
        mutableFloatStateOf(
            if (prefs.getBoolean("strengthV41", false)) prefs.getFloat("strength", 0.45f)
            else 0.45f
        )
    }
    var grainScale by remember { mutableFloatStateOf(prefs.getFloat("grainScale", 1f)) }
    var lightLeak by remember { mutableStateOf(prefs.getBoolean("lightLeak", false)) }
    var frameStyle by remember { mutableIntStateOf(prefs.getInt("frameStyle", 0)) } // 0无 1白 2黑
    var themeId by remember {
        val saved = prefs.getString("theme", "A")
        ThemeState.current = Themes.firstOrNull { it.id == saved } ?: Themes[0]
        mutableStateOf(ThemeState.current.id)
    }
    var hapticsOn by remember { mutableStateOf(prefs.getBoolean("haptics", true)) }
    var halationScale by remember { mutableFloatStateOf(prefs.getFloat("halationScale", 1f)) }
    var vignetteScale by remember { mutableFloatStateOf(prefs.getFloat("vignetteScale", 1f)) }
    var warmth by remember { mutableFloatStateOf(prefs.getFloat("warmth", 0f)) }
    var fade by remember { mutableFloatStateOf(prefs.getFloat("fade", 0f)) }
    var cameraId by remember {
        mutableStateOf(prefs.getString("cameraId", "warm35") ?: "warm35")
    }
    val cameraPersonality = CameraPersonalities.byId(cameraId)
    var starOn by remember { mutableStateOf(prefs.getBoolean("star", false)) }
    var dustOn by remember { mutableStateOf(prefs.getBoolean("dust", false)) }
    var prismOn by remember { mutableStateOf(prefs.getBoolean("prism", false)) }
    var fisheyeOn by remember { mutableStateOf(prefs.getBoolean("fisheye", false)) }
    var feelScale by remember { mutableFloatStateOf(prefs.getFloat("feelScale", 1f)) }
    var pendingHalf by remember { mutableStateOf<Bitmap?>(null) }
    var signatureId by remember {
        mutableStateOf(prefs.getString("signatureId", "warm_daily") ?: "warm_daily")
    }
    val signature = SignatureColors.byId(signatureId)
    var recipes by remember {
        mutableStateOf(
            runCatching {
                val arr = org.json.JSONArray(prefs.getString("recipes", "[]"))
                List(arr.length()) { i ->
                    val o = arr.getJSONObject(i)
                    SavedRecipe(
                        name = o.optString("name"),
                        filterId = o.optString("filterId"),
                        strength = o.optDouble("strength", 0.45).toFloat(),
                        grain = o.optDouble("grain", 1.0).toFloat(),
                        halation = o.optDouble("halation", 1.0).toFloat(),
                        vignette = o.optDouble("vignette", 1.0).toFloat(),
                        warmth = o.optDouble("warmth", 0.0).toFloat(),
                        fade = o.optDouble("fade", 0.0).toFloat(),
                        lightLeak = o.optBoolean("lightLeak"),
                        frame = o.optInt("frame"),
                        dateStamp = o.optBoolean("dateStamp", true),
                        signatureId = o.optString("signatureId", "none"),
                        cameraId = o.optString("cameraId", "classic"),
                        feel = o.optDouble("feel", 1.0).toFloat(),
                    )
                }
            }.getOrDefault(emptyList())
        )
    }
    var customFilters by remember {
        mutableStateOf(
            runCatching {
                val arr = org.json.JSONArray(prefs.getString("customLuts", "[]"))
                List(arr.length()) { i ->
                    val o = arr.getJSONObject(i)
                    val id = o.optString("id")
                    FilmFilter(
                        id = "custom_$id",
                        name = o.optString("name").ifBlank { "自定义 LUT" },
                        englishName = "CUSTOM",
                        matrix = floatArrayOf(
                            1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f,
                            0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f,
                        ),
                        tint = Color.Black, tintAlpha = 0f,
                        grain = 0.35f, vignette = 0.35f,
                        lutAsset = "custom:$id",
                        halation = 0.45f,
                        swatch = listOf(Color(0xFF7A1FA2), Color(0xFF003DA5)),
                    )
                }
            }.getOrDefault(emptyList())
        )
    }
    val allFilters = remember(customFilters) { FilmFilters.all + customFilters }
    val filter = allFilters.getOrElse(filterIndex) { FilmFilters.all[0] }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var lastPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var lastPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var exposuresLeft by remember {
        mutableIntStateOf(prefs.getInt("exposuresLeft", 36).coerceIn(1, 36))
    }
    var rollId by remember { mutableIntStateOf(prefs.getInt("rollId", 1)) }
    var message by remember { mutableStateOf<String?>(null) }
    var shutterFlash by remember { mutableStateOf(false) }
    val flashAlpha by animateFloatAsState(
        targetValue = if (shutterFlash) 0.85f else 0f, label = "shutterFlash",
    )
    var timerSec by remember { mutableIntStateOf(0) }
    var countdown by remember { mutableStateOf<Int?>(null) }
    var countdownJob by remember { mutableStateOf<Job?>(null) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var minZoom by remember { mutableFloatStateOf(1f) }
    var maxZoom by remember { mutableFloatStateOf(1f) }
    var zoomVisible by remember { mutableStateOf(false) }
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var focusStamp by remember { mutableStateOf(0L) }
    var evIndex by remember { mutableIntStateOf(0) }
    var evVisible by remember { mutableStateOf(false) }
    var compareOriginal by remember { mutableStateOf(false) }
    var showLibrary by remember { mutableStateOf(false) }
    var showRecipe by remember { mutableStateOf(false) }
    var namePop by remember { mutableIntStateOf(0) }
    var infoFilter by remember { mutableStateOf<FilmFilter?>(null) }
    var advanceTick by remember { mutableIntStateOf(0) }
    var curtainTick by remember { mutableIntStateOf(0) }
    // 胶片条程序滚动请求（与用户拖动严格区分，0.4.1 修回弹）
    var stripScrollTick by remember { mutableIntStateOf(0) }
    var stripScrollTarget by remember { mutableIntStateOf(-1) }
    var stripScrollAnimate by remember { mutableStateOf(true) }
    var rewindTick by remember { mutableIntStateOf(0) }
    // —— 0.5.0：冲洗模式 / 双重曝光 / 过片声 / 导入编辑 / 我的胶卷 ——
    var developMode by remember {
        mutableStateOf(DevelopMode.byId(prefs.getString("developMode", "instant")))
    }
    var developingCount by remember { mutableIntStateOf(0) }
    var lastShotDeveloping by remember { mutableStateOf(false) }
    var doubleOn by remember { mutableStateOf(prefs.getBoolean("doubleExposure", false)) }
    var pendingDouble by remember { mutableStateOf<Bitmap?>(null) }
    var soundOn by remember { mutableStateOf(prefs.getBoolean("advanceSound", false)) }
    var showRollSheet by remember { mutableStateOf(false) }
    var revealThumbs by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var editSource by remember { mutableStateOf<Bitmap?>(null) }
    // —— 0.6.0：过曝标红 / 配方二维码 ——
    var zebraOn by remember { mutableStateOf(prefs.getBoolean("zebra", false)) }
    // —— 0.7.0：对焦峰值 / 存负片 / 黑柔·柔焦·偏振配件 / 负片重印 ——
    var peakingOn by remember { mutableStateOf(prefs.getBoolean("peaking", false)) }
    var blackMistOn by remember { mutableStateOf(prefs.getBoolean("blackMist", false)) }
    var softFocusOn by remember { mutableStateOf(prefs.getBoolean("softFocus", false)) }
    var polarizerOn by remember { mutableStateOf(prefs.getBoolean("polarizer", false)) }
    var saveNegativeOn by remember {
        mutableStateOf(prefs.getBoolean("saveNegative", true))
    }
    var reprintEntry by remember { mutableStateOf<NegativeEntry?>(null) }
    // —— 0.8.0：手动对焦 / 直方图 / 水平仪 ——
    var mfOn by remember { mutableStateOf(prefs.getBoolean("manualFocus", false)) }
    var mfSlider by remember { mutableFloatStateOf(prefs.getFloat("mfSlider", 0.85f)) }
    var mfMinDiopters by remember { mutableStateOf<Float?>(null) }
    var mfChecked by remember { mutableStateOf(false) }
    var histogramOn by remember { mutableStateOf(prefs.getBoolean("histogram", false)) }
    // —— 0.9.0：光谱实验引擎（默认关，密度为默认）/ 手动检查更新 ——
    var spectralOn by remember { mutableStateOf(prefs.getBoolean("spectralEngine", false)) }
    var manualUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    // —— 1.0.0：重看引导 / 备份恢复 ——
    var showOnboarding by remember { mutableStateOf(false) }
    val backupExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val ok = BackupManager.writeTo(context, uri)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                message = if (ok) "备份已导出，换机时在设置里导入恢复"
                else "备份导出失败，换个位置再试"
            }
        }
    }
    val backupImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val (ok, tip) = BackupManager.readFrom(context, uri)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                message = tip
                if (ok) {
                    // 状态都在 prefs 里，重启 Activity 全量重读
                    showRecipe = false
                    activity.recreate()
                }
            }
        }
    }
    var updateChecking by remember { mutableStateOf(false) }
    var levelOn by remember { mutableStateOf(prefs.getBoolean("level", false)) }
    var histogramBins by remember { mutableStateOf<FloatArray?>(null) }
    var qrRecipe by remember { mutableStateOf<SavedRecipe?>(null) }
    var deleteTarget by remember { mutableStateOf<FilmFilter?>(null) }

    // 持久化
    LaunchedEffect(
        filterIndex, category, favorites, gridOn, dateStamp, aspect,
        flashMode, strength, grainScale, lightLeak, frameStyle, themeId, hapticsOn,
        halationScale, vignetteScale, warmth, fade, cameraId, starOn, dustOn, prismOn, signatureId, fisheyeOn, feelScale,
        developMode, doubleOn, soundOn, exposuresLeft, rollId, zebraOn,
        peakingOn, blackMistOn, softFocusOn, polarizerOn, saveNegativeOn,
        mfOn, mfSlider, histogramOn, levelOn, spectralOn,
    ) {
        prefs.edit()
            .putString("filterId", filter.id)
            .putString("category", category)
            .putStringSet("favorites", favorites)
            .putBoolean("grid", gridOn)
            .putBoolean("dateStamp", dateStamp)
            .putString("aspect", aspect.name)
            .putInt("flashMode", flashMode)
            .putFloat("strength", strength)
            .putBoolean("strengthV41", true)
            .putFloat("grainScale", grainScale)
            .putBoolean("lightLeak", lightLeak)
            .putInt("frameStyle", frameStyle)
            .putString("theme", themeId)
            .putBoolean("haptics", hapticsOn)
            .putFloat("halationScale", halationScale)
            .putFloat("vignetteScale", vignetteScale)
            .putFloat("warmth", warmth)
            .putFloat("fade", fade)
            .putString("cameraId", cameraId)
            .putBoolean("star", starOn)
            .putBoolean("dust", dustOn)
            .putBoolean("prism", prismOn)
            .putString("signatureId", signatureId)
            .putBoolean("fisheye", fisheyeOn)
            .putFloat("feelScale", feelScale)
            .putString("developMode", developMode.id)
            .putBoolean("doubleExposure", doubleOn)
            .putBoolean("advanceSound", soundOn)
            .putInt("exposuresLeft", exposuresLeft)
            .putInt("rollId", rollId)
            .putBoolean("zebra", zebraOn)
            .putBoolean("peaking", peakingOn)
            .putBoolean("blackMist", blackMistOn)
            .putBoolean("softFocus", softFocusOn)
            .putBoolean("polarizer", polarizerOn)
            .putBoolean("saveNegative", saveNegativeOn)
            .putBoolean("manualFocus", mfOn)
            .putFloat("mfSlider", mfSlider)
            .putBoolean("histogram", histogramOn)
            .putBoolean("level", levelOn)
            .putBoolean("spectralEngine", spectralOn)
            .apply()
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) { onDispose { cameraExecutor.shutdown() } }

    // 启动时载入相册最新一张作缩略图
    LaunchedEffect(Unit) {
        runCatching {
            val cursor = context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Images.Media._ID),
                "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?",
                arrayOf("%FilmCamera%"),
                "${MediaStore.Images.Media.DATE_ADDED} DESC",
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    val uri = ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, it.getLong(0)
                    )
                    lastPhotoUri = uri
                    lastPhoto = context.contentResolver.loadThumbnail(uri, android.util.Size(240, 240), null)
                }
            }
        }
    }

    LaunchedEffect(lensFacing) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setFlashMode(flashMode)
                .build()
            val selector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
            try {
                provider.unbindAll()
                val cam = provider.bindToLifecycle(activity, selector, preview, capture)
                camera = cam
                imageCapture = capture
                zoomRatio = 1f
                cam.cameraControl.setZoomRatio(1f)
                cam.cameraInfo.zoomState.value?.let {
                    minZoom = it.minZoomRatio
                    maxZoom = it.maxZoomRatio
                }
                evIndex = cam.cameraInfo.exposureState.exposureCompensationIndex
                // 0.8.0 手动对焦支持检测（切镜头后重新检测并应用）
                mfMinDiopters = ManualFocus.minFocusDiopters(cam)
                mfChecked = true
                if (mfOn) {
                    val minD = mfMinDiopters
                    if (minD == null) {
                        mfOn = false
                        message = "这个镜头不支持手动对焦"
                    } else {
                        ManualFocus.apply(cam, mfSlider, minD)
                    }
                }
            } catch (e: Exception) {
                message = "相机启动失败，换个镜头试试"
            }
        }, ContextCompat.getMainExecutor(context))
    }
    LaunchedEffect(flashMode, imageCapture) {
        imageCapture?.flashMode = flashMode
    }
    // 0.8.0 手动对焦：滑杆/开关变化只更新 CaptureRequest，不重绑不闪
    LaunchedEffect(mfOn, mfSlider, camera) {
        val cam = camera ?: return@LaunchedEffect
        val minD = mfMinDiopters
        if (mfOn && minD != null) {
            ManualFocus.apply(cam, mfSlider, minD)
        } else if (!mfOn) {
            ManualFocus.clear(cam)
        }
    }
    // 0.8.0 直方图：抽样预览帧后台计算，400ms 一次
    LaunchedEffect(histogramOn) {
        if (!histogramOn) {
            histogramBins = null
            return@LaunchedEffect
        }
        while (true) {
            val bmp = runCatching { previewView.bitmap }.getOrNull()
            if (bmp != null) {
                histogramBins = withContext(Dispatchers.Default) {
                    Histogram.compute(bmp)
                }
            }
            delay(400)
        }
    }
    LaunchedEffect(message) {
        if (message != null) {
            delay(2400)
            message = null
        }
    }
    LaunchedEffect(shutterFlash) {
        if (shutterFlash) {
            delay(130)
            shutterFlash = false
        }
    }
    LaunchedEffect(focusStamp) {
        if (focusStamp > 0) {
            delay(1400)
            focusPoint = null
        }
    }
    LaunchedEffect(evVisible, evIndex) {
        if (evVisible) {
            delay(4000)
            evVisible = false
        }
    }
    LaunchedEffect(zoomRatio) {
        if (zoomRatio != 1f) {
            zoomVisible = true
            delay(2000)
            zoomVisible = false
        } else {
            zoomVisible = false
        }
    }

    fun buzz(type: HapticFeedbackType) {
        if (hapticsOn) haptics.performHapticFeedback(type)
    }

    val visibleFilters = remember(category, favorites, allFilters) {
        allFilters.withIndex().filter { (_, item) ->
            when (category) {
                "全部" -> true
                "收藏" -> item.id in favorites
                else -> item.englishName ==
                    Categories.firstOrNull { it.first == category }?.second
            }
        }
    }

    fun requestStripCenter(index: Int, animate: Boolean = true) {
        stripScrollTarget = index
        stripScrollAnimate = animate
        stripScrollTick++
    }

    /**
     * 选卷（0.4.1）：默认不播帘幕、不自动滚条——
     * 帘幕只在切相机时播，滚条只在明确 center 时程序滚动，
     * 用户拖动停下由 settle 收集器选中一次，互不打架、不回弹。
     */
    fun selectFilter(index: Int, center: Boolean = false) {
        if (index != filterIndex) {
            filterIndex = index
            strength = allFilters.getOrElse(index) { filter }.defaultStrength
            namePop++
            buzz(HapticFeedbackType.TextHandleMove)
        }
        if (center) requestStripCenter(index)
    }

    fun switchCamera(id: String) {
        if (id == cameraId) return
        cameraId = id
        pendingHalf = null
        pendingDouble = null
        val cam = CameraPersonalities.byId(id)
        signatureId = cam.signatureId
        cam.aspectName?.let { name ->
            aspect = runCatching { Aspect.valueOf(name) }.getOrDefault(aspect)
        }
        if (cam.frameDefault >= 0) frameStyle = cam.frameDefault
        if (cam.forceDateStamp) dateStamp = true
        curtainTick++ // 帘幕只在切相机时播，选卷不播（修镜头闪）
        cam.recommendedFilterId?.let { recId ->
            val idx = allFilters.indexOfFirst { it.id == recId }
            if (idx >= 0) selectFilter(idx, center = true)
        }
        buzz(HapticFeedbackType.LongPress)
        message = "${cam.name} · ${cam.desc}"
    }

    fun swipeFilter(direction: Int) {
        val pool = if (visibleFilters.any { it.index == filterIndex }) {
            visibleFilters.map { it.index }
        } else {
            allFilters.indices.toList()
        }
        if (pool.isEmpty()) return
        val pos = pool.indexOf(filterIndex).coerceAtLeast(0)
        val next = pool[(pos + direction + pool.size) % pool.size]
        selectFilter(next, center = true)
        buzz(HapticFeedbackType.LongPress)
    }

    /** 随机一卷：老虎机式翻牌后落定；favoritesOnly 时只在收藏里抽 */
    fun randomRoll(favoritesOnly: Boolean) {
        val pool = if (favoritesOnly && favorites.isNotEmpty()) {
            allFilters.indices.filter { allFilters[it].id in favorites }
        } else {
            allFilters.indices.toList()
        }
        if (pool.isEmpty()) return
        scope.launch {
            repeat(9) { i ->
                filterIndex = pool[Random.nextInt(pool.size)]
                buzz(HapticFeedbackType.TextHandleMove)
                delay(55L + i * 22L)
            }
            strength = allFilters[filterIndex].defaultStrength
            namePop++
            curtainTick++
            requestStripCenter(filterIndex)
            buzz(HapticFeedbackType.LongPress)
            message = "随机一卷 · ${allFilters[filterIndex].name}"
        }
    }

    /** 过片仪式：连震两下（机械声默认不做，保持安静） */
    fun advanceHaptics() {
        if (!hapticsOn) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= 31) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager)
                    .defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            vibrator.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 45, 70, 45), -1)
            )
        }
    }

    fun persistRecipes(list: List<SavedRecipe>) {
        val arr = org.json.JSONArray()
        list.forEach { r ->
            arr.put(
                org.json.JSONObject()
                    .put("name", r.name).put("filterId", r.filterId)
                    .put("strength", r.strength.toDouble())
                    .put("grain", r.grain.toDouble())
                    .put("halation", r.halation.toDouble())
                    .put("vignette", r.vignette.toDouble())
                    .put("warmth", r.warmth.toDouble())
                    .put("fade", r.fade.toDouble())
                    .put("lightLeak", r.lightLeak)
                    .put("frame", r.frame)
                    .put("dateStamp", r.dateStamp)
                    .put("signatureId", r.signatureId)
                    .put("cameraId", r.cameraId)
                    .put("feel", r.feel.toDouble())
            )
        }
        prefs.edit().putString("recipes", arr.toString()).apply()
    }

    fun applyRecipe(recipe: SavedRecipe) {
        val idx = allFilters.indexOfFirst { it.id == recipe.filterId }
        if (idx >= 0) selectFilter(idx, center = true)
        strength = recipe.strength
        grainScale = recipe.grain
        halationScale = recipe.halation
        vignetteScale = recipe.vignette
        warmth = recipe.warmth
        fade = recipe.fade
        lightLeak = recipe.lightLeak
        frameStyle = recipe.frame
        dateStamp = recipe.dateStamp
        signatureId = recipe.signatureId
        cameraId = recipe.cameraId
        feelScale = recipe.feel
        pendingHalf = null
        pendingDouble = null
        message = "已套用配方 · ${recipe.name}"
    }

    fun recipeToJson(r: SavedRecipe): org.json.JSONObject = org.json.JSONObject()
        .put("v", 1).put("name", r.name).put("filterId", r.filterId)
        .put("strength", r.strength.toDouble()).put("grain", r.grain.toDouble())
        .put("halation", r.halation.toDouble()).put("vignette", r.vignette.toDouble())
        .put("warmth", r.warmth.toDouble()).put("fade", r.fade.toDouble())
        .put("lightLeak", r.lightLeak).put("frame", r.frame)
        .put("dateStamp", r.dateStamp).put("signatureId", r.signatureId)
        .put("cameraId", r.cameraId).put("feel", r.feel.toDouble())

    fun recipeFromJson(o: org.json.JSONObject): SavedRecipe? {
        val name = o.optString("name").ifBlank { return null }
        fun f(key: String, def: Double, lo: Double, hi: Double) =
            o.optDouble(key, def).coerceIn(lo, hi).toFloat()
        return SavedRecipe(
            name = name.take(24),
            filterId = o.optString("filterId"),
            strength = f("strength", 0.45, 0.0, 1.0),
            grain = f("grain", 1.0, 0.0, 2.0),
            halation = f("halation", 1.0, 0.0, 2.0),
            vignette = f("vignette", 1.0, 0.0, 2.0),
            warmth = f("warmth", 0.0, -1.0, 1.0),
            fade = f("fade", 0.0, 0.0, 1.0),
            lightLeak = o.optBoolean("lightLeak"),
            frame = o.optInt("frame").coerceIn(0, 2),
            dateStamp = o.optBoolean("dateStamp", true),
            signatureId = o.optString("signatureId", "none"),
            cameraId = o.optString("cameraId", "classic"),
            feel = f("feel", 1.0, 0.0, 1.5),
        )
    }

    // 导入自定义 .cube LUT
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()?.use { it.readText() }
                        ?: error("read failed")
                    val lut = FilmLut.parseCube(text) ?: error("parse failed")
                    var displayName: String? = null
                    context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                        val nameIdx = c.getColumnIndex(
                            android.provider.OpenableColumns.DISPLAY_NAME
                        )
                        if (nameIdx >= 0 && c.moveToFirst()) {
                            displayName = c.getString(nameIdx)
                        }
                    }
                    val name = FilmLut.cubeTitle(text)
                        ?: displayName?.removeSuffix(".cube")
                        ?: "自定义 LUT"
                    val id = System.currentTimeMillis().toString(36)
                    val dir = java.io.File(context.filesDir, "luts").apply { mkdirs() }
                    java.io.File(dir, "$id.cube").writeText(text)
                    id to name
                }
            }
            result.onSuccess { (id, name) ->
                val item = FilmFilter(
                    id = "custom_$id",
                    name = name,
                    englishName = "CUSTOM",
                    matrix = floatArrayOf(
                        1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f,
                        0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f,
                    ),
                    tint = Color.Black, tintAlpha = 0f,
                    grain = 0.35f, vignette = 0.35f,
                    lutAsset = "custom:$id",
                    halation = 0.45f,
                    swatch = listOf(Color(0xFF7A1FA2), Color(0xFF003DA5)),
                )
                customFilters = customFilters + item
                val arr = org.json.JSONArray()
                (customFilters).forEach { f ->
                    arr.put(
                        org.json.JSONObject()
                            .put("id", f.id.removePrefix("custom_"))
                            .put("name", f.name)
                    )
                }
                prefs.edit().putString("customLuts", arr.toString()).apply()
                message = "已导入自定义 LUT · $name"
            }.onFailure {
                message = "导入失败：不是有效的 .cube 文件"
            }
        }
    }


    // —— 0.5.0 冲洗房：揭晓 = 私有目录移入系统相册 + 逐张显影动画 ——
    fun refreshDeveloping() {
        developingCount = DevelopStore.list(context).size
    }

    fun revealPhotos(items: List<DevelopingPhoto>) {
        if (items.isEmpty()) return
        scope.launch {
            val thumbs = mutableListOf<Bitmap>()
            var lastUri: Uri? = null
            var moved = 0
            withContext(Dispatchers.IO) {
                items.forEach { item ->
                    val bmp = BitmapFactory.decodeFile(
                        DevelopStore.fileOf(context, item).absolutePath
                    )
                    if (bmp != null) {
                        val uri = saveBitmapToGallery(context, bmp)
                        if (uri != null) {
                            lastUri = uri
                            moved++
                            thumbs += Bitmap.createScaledBitmap(
                                bmp, 360,
                                (360f * bmp.height / bmp.width).toInt().coerceAtLeast(1), true,
                            )
                        }
                    }
                }
                DevelopStore.remove(context, items)
            }
            refreshDeveloping()
            RevealNotifier.schedule(context)
            FramesWidgetProvider.refresh(context)
            if (moved > 0) {
                lastShotDeveloping = false
                thumbs.lastOrNull()?.let { lastPhoto = it }
                lastUri?.let { lastPhotoUri = it }
                revealThumbs = thumbs
                advanceHaptics()
                message = "冲洗完成 · $moved 张已进相册"
            }
        }
    }

    fun revealAllDeveloping() = revealPhotos(DevelopStore.list(context))

    /** 次日 9 点到期的自动揭晓；启动时 + 每分钟检查 */
    LaunchedEffect(Unit) {
        RevealNotifier.schedule(context)
        FramesWidgetProvider.refresh(context)
        refreshDeveloping()
        while (true) {
            val now = System.currentTimeMillis()
            val due = DevelopStore.list(context)
                .filter { it.revealAt in 1..now }
            if (due.isNotEmpty()) revealPhotos(due)
            delay(60_000)
        }
    }

    // 0.6.0 通知权限：切到次日模式时请求，拒绝不崩、打开 App 仍揭晓
    val notifyLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        message = if (granted) "次日 9 点会通知你揭晓"
        else "没开通知也没关系，打开 App 一样揭晓"
    }
    fun ensureNotifyPermission() {
        if (Build.VERSION.SDK_INT >= 33 && !RevealNotifier.hasPermission(context)) {
            notifyLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // 导入照片编辑：相册选图 → 解码（限边长+EXIF）→ 编辑弹层
    val importPhotoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val bmp = withContext(Dispatchers.IO) { decodeImportedBitmap(context, uri) }
            if (bmp != null) {
                editSource = bmp
            } else {
                message = "这张照片读不出来，换一张试试"
            }
        }
    }

    /** 删除自定义 LUT：文件 + 清单 + 收藏一并清，选中被删则回第一卷 */
    fun deleteCustomFilter(item: FilmFilter) {
        val id = item.id.removePrefix("custom_")
        val deletedIndex = allFilters.indexOf(item)
        customFilters = customFilters.filter { it.id != item.id }
        favorites = favorites - item.id
        runCatching { java.io.File(context.filesDir, "luts/$id.cube").delete() }
        val arr = org.json.JSONArray()
        customFilters.forEach { f ->
            arr.put(
                org.json.JSONObject()
                    .put("id", f.id.removePrefix("custom_"))
                    .put("name", f.name)
            )
        }
        prefs.edit().putString("customLuts", arr.toString()).apply()
        if (deletedIndex == filterIndex) {
            filterIndex = 0
            category = "全部"
            requestStripCenter(0)
        } else if (deletedIndex in 0 until filterIndex) {
            filterIndex -= 1
        }
        infoFilter = null
        message = "已删除自定义 LUT · ${item.name}"
    }

    fun takePhoto() {
        val capture = imageCapture ?: return
        if (StorageGuard.lowStorage(context)) {
            message = "存储空间不足，先清理一下再拍（冲洗/负片也要占地方）"
            return
        }
        buzz(HapticFeedbackType.LongPress)
        shutterFlash = true
        val currentFilter = filter
        val isFront = lensFacing == CameraSelector.LENS_FACING_FRONT
        val currentAspect = aspect
        val currentStrength = strength
        val currentGrain = grainScale
        val currentLeak = lightLeak
        val currentFrame = frameStyle
        val currentDate = dateStamp
        val currentHalation = halationScale
        val currentVignette = vignetteScale
        val currentWarmth = warmth
        val currentFade = fade
        val currentCamera = cameraPersonality.copy(
            fisheye = cameraPersonality.fisheye || fisheyeOn
        )
        val currentSignature = signature
        val currentStar = starOn
        val currentDust = dustOn
        val currentPrism = prismOn
        val currentFeel = feelScale
        val currentFlash = flashMode != ImageCapture.FLASH_MODE_OFF
        val currentPending = pendingHalf
        val currentMode = developMode
        val currentDouble = if (doubleOn && !currentCamera.halfFrame) pendingDouble else null
        val doubleArmed = doubleOn && !currentCamera.halfFrame
        val currentRollId = rollId
        val currentFrameNo = 37 - exposuresLeft
        val currentSound = soundOn
        val currentBlackMist = blackMistOn
        val currentSoftFocus = softFocusOn
        val currentPolarizer = polarizerOn
        val currentSaveNegative = saveNegativeOn
        val currentSpectral = spectralOn
        val seed = Random.nextInt(1000, 10000)
        val frameLabel = "${currentFilter.name} · ${37 - exposuresLeft}/36 · " +
            SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
        capture.takePicture(
            cameraExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        var bitmap = imageProxyToBitmap(image, mirror = isFront)
                        bitmap = cropToAspect(bitmap, currentAspect)
                        val quickThumb = Bitmap.createScaledBitmap(
                            bitmap, 240,
                            (240f * bitmap.height / bitmap.width).toInt().coerceAtLeast(1), true,
                        )
                        Handler(Looper.getMainLooper()).post { lastPhoto = quickThumb }
                        val filtered = FilterEngine.apply(
                            context, bitmap, currentFilter,
                            dateStamp = currentDate,
                            strength = currentStrength,
                            grainScale = currentGrain,
                            lightLeak = currentLeak,
                            frameStyle = currentFrame,
                            frameLabel = frameLabel,
                            seed = seed,
                            halationScale = currentHalation,
                            vignetteScale = currentVignette,
                            warmth = currentWarmth,
                            fade = currentFade,
                            camera = currentCamera,
                            starFilter = currentStar,
                            dustScratches = currentDust,
                            prism = currentPrism,
                            signature = currentSignature,
                            feelScale = currentFeel,
                            flashFired = currentFlash,
                            blackMist = currentBlackMist,
                            softFocus = currentSoftFocus,
                            polarizer = currentPolarizer,
                            spectral = currentSpectral,
                        )
                        if (currentCamera.halfFrame && currentPending == null) {
                            val halfThumb = Bitmap.createScaledBitmap(
                                filtered, 240,
                                (240f * filtered.height / filtered.width)
                                    .toInt().coerceAtLeast(1), true,
                            )
                            Handler(Looper.getMainLooper()).post {
                                pendingHalf = filtered
                                lastPhoto = halfThumb
                                message = "半格 1/2 · 再拍第二张拼成双联"
                            }
                            return
                        }
                        // 双重曝光第一张：存待叠加，不计数、不保存
                        if (doubleArmed && currentDouble == null) {
                            val firstThumb = Bitmap.createScaledBitmap(
                                filtered, 240,
                                (240f * filtered.height / filtered.width)
                                    .toInt().coerceAtLeast(1), true,
                            )
                            Handler(Looper.getMainLooper()).post {
                                pendingDouble = filtered
                                lastPhoto = firstThumb
                                message = "双重曝光 1/2 · 叠第二张"
                            }
                            return
                        }
                        val finalBitmap = when {
                            currentCamera.halfFrame && currentPending != null ->
                                combineHalfFrame(currentPending, filtered)
                            doubleArmed && currentDouble != null ->
                                blendDoubleExposure(currentDouble, filtered)
                            else -> filtered
                        }
                        // 存负片（0.7.0）：原图 + 参数进私有目录，可重印；
                        // 半格/双重曝光是两张合成，不存单张负片避免重印对不上
                        if (currentSaveNegative && !currentCamera.halfFrame &&
                            !doubleArmed
                        ) {
                            val nowMs = System.currentTimeMillis()
                            NegativeStore.save(
                                context, bitmap,
                                NegativeEntry(
                                    id = "neg_$nowMs",
                                    fileName = "NEG_${nowMs}_s$seed.jpg",
                                    takenAt = nowMs,
                                    rollId = currentRollId,
                                    frameNo = currentFrameNo,
                                    cameraId = currentCamera.id,
                                    cameraName = currentCamera.name,
                                    filterId = currentFilter.id,
                                    filterName = currentFilter.name,
                                    signatureId = currentSignature.id,
                                    strength = currentStrength,
                                    grain = currentGrain,
                                    halation = currentHalation,
                                    vignette = currentVignette,
                                    warmth = currentWarmth,
                                    fade = currentFade,
                                    feel = currentFeel,
                                    lightLeak = currentLeak,
                                    frameStyle = currentFrame,
                                    dateStamp = currentDate,
                                    star = currentStar,
                                    dust = currentDust,
                                    prism = currentPrism,
                                    fisheye = currentCamera.fisheye,
                                    blackMist = currentBlackMist,
                                    softFocus = currentSoftFocus,
                                    polarizer = currentPolarizer,
                                    flashFired = currentFlash,
                                    seed = seed,
                                ),
                            )
                        }
                        // 冲洗模式：即时进相册；整卷/次日只存私有冲洗罐
                        val developing = currentMode != DevelopMode.INSTANT
                        val savedUri = if (developing) {
                            DevelopStore.enqueue(
                                context, finalBitmap, currentMode,
                                currentRollId, currentFrameNo, currentFilter.name, seed,
                            )?.let { Uri.EMPTY }
                        } else {
                            saveToGallery(context, finalBitmap, seed)
                        }
                        val thumb = Bitmap.createScaledBitmap(
                            finalBitmap, 240,
                            (240f * finalBitmap.height / finalBitmap.width)
                                .toInt().coerceAtLeast(1), true,
                        )
                        Handler(Looper.getMainLooper()).post {
                            lastPhoto = thumb
                            if (currentCamera.halfFrame) pendingHalf = null
                            if (doubleArmed) pendingDouble = null
                            if (!developing && savedUri != null) lastPhotoUri = savedUri
                            lastShotDeveloping = developing && savedUri != null
                            refreshDeveloping()
                            val freshDeveloping = DevelopStore.list(context).size
                            if (savedUri != null) {
                                ShotLog.record(
                                    context, currentCamera.name, currentFilter.name,
                                    rollId = currentRollId,
                                    frameNo = currentFrameNo,
                                    seed = seed,
                                )
                            }
                            RevealNotifier.schedule(context)
                            FramesWidgetProvider.refresh(context)
                            val rollDone = exposuresLeft <= 1
                            exposuresLeft = if (rollDone) 36 else exposuresLeft - 1
                            advanceTick++
                            if (rollDone) {
                                rewindTick++
                                rollId += 1
                            }
                            advanceHaptics()
                            if (currentSound) AdvanceSound.play()
                            message = when {
                                savedUri == null -> "保存失败，再拍一张试试"
                                rollDone && currentMode == DevelopMode.ROLL ->
                                    "这一卷拍完了 · 正在冲洗整卷"
                                rollDone -> "这一卷拍完了 · 已换新卷"
                                developing && currentMode == DevelopMode.NEXT_DAY ->
                                    "已装入冲洗罐 · 次日 9 点揭晓（$freshDeveloping 张）"
                                developing ->
                                    "已装入冲洗罐 · 拍满整卷揭晓（$freshDeveloping 张）"
                                else -> "已保存到相册 · ${currentFilter.name}"
                            }
                            // 整卷模式拍满：整卷揭晓
                            if (rollDone && currentMode == DevelopMode.ROLL &&
                                savedUri != null
                            ) {
                                revealPhotos(
                                    DevelopStore.list(context)
                                        .filter { it.rollId == currentRollId }
                                )
                            }
                        }
                    } catch (e: Exception) {
                        Handler(Looper.getMainLooper()).post { message = "处理照片失败，再试一次" }
                    } finally {
                        image.close()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Handler(Looper.getMainLooper()).post { message = "拍照失败，再试一次" }
                }
            },
        )
    }

    fun shutterPressed() {
        if (countdown != null) return
        if (timerSec == 0) {
            takePhoto()
        } else {
            countdownJob = scope.launch {
                for (i in timerSec downTo 1) {
                    countdown = i
                    buzz(HapticFeedbackType.TextHandleMove)
                    delay(1000)
                }
                countdown = null
                takePhoto()
            }
        }
    }

    fun onTapFocus(point: Offset) {
        buzz(HapticFeedbackType.TextHandleMove)
        focusPoint = point
        focusStamp = System.currentTimeMillis()
        val cam = camera ?: return
        if (!mfOn) {
            runCatching {
                val meteringPoint = previewView.meteringPointFactory.createPoint(point.x, point.y)
                val action = FocusMeteringAction.Builder(
                    meteringPoint,
                    FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE,
                ).setAutoCancelDuration(3, TimeUnit.SECONDS).build()
                cam.cameraControl.startFocusAndMetering(action)
            }
        }
        if (cam.cameraInfo.exposureState.isExposureCompensationSupported) {
            evVisible = true
        }
    }

    fun onPinch(factor: Float) {
        val cam = camera ?: return
        val target = (zoomRatio * factor).coerceIn(minZoom.coerceAtLeast(0.1f), maxZoom.coerceAtLeast(1f))
        if (target != zoomRatio) {
            zoomRatio = target
            cam.cameraControl.setZoomRatio(target)
        }
    }

    val tapFocusState by rememberUpdatedState(::onTapFocus)
    val swipeState by rememberUpdatedState(::swipeFilter)
    val pinchState by rememberUpdatedState(::onPinch)
    val compareState by rememberUpdatedState { value: Boolean -> compareOriginal = value }

    val stripState = rememberLazyListState()
    // 最新值引用，避免收集器捕获旧 filterIndex/visibleFilters（0.4.0 回弹根源）
    val latestFilterIndex by rememberUpdatedState(filterIndex)
    val latestVisible by rememberUpdatedState(visibleFilters)
    val latestSelect by rememberUpdatedState(::selectFilter)
    val stripDragged by stripState.interactionSource.collectIsDraggedAsState()

    // 程序滚动：只响应明确请求（点击/切分类/切相机/随机/滑动换卷/首次定位），
    // 选中变化本身不再触发滚动，与用户拖动互不打架。
    LaunchedEffect(stripScrollTick) {
        if (stripScrollTick == 0) return@LaunchedEffect
        delay(16) // 等分类切换后的列表重组
        // 首次进入时等布局完成再定位，避免 viewport=0 算错偏移
        var waited = 0
        while (stripState.layoutInfo.viewportSize.width == 0 && waited < 40) {
            delay(16); waited++
        }
        val visible = latestVisible
        val pos = visible.indexOfFirst { it.index == stripScrollTarget }
        runCatching {
            if (pos >= 0) {
                val viewport = stripState.layoutInfo.viewportSize.width
                val itemW = stripState.layoutInfo.visibleItemsInfo
                    .firstOrNull { it.index == pos }?.size
                    ?: stripState.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 280
                val offset = -(viewport / 2 - itemW / 2)
                if (stripScrollAnimate) stripState.animateScrollToItem(pos, offset)
                else stripState.scrollToItem(pos, offset)
            } else if (visible.isNotEmpty()) {
                // 当前胶卷不在该分类：回到分类开头展示，但不改变选中
                if (stripScrollAnimate) stripState.animateScrollToItem(0)
                else stripState.scrollToItem(0)
            }
        }
    }
    // 首次进入：定位到当前胶卷（无动画，不回第一个）
    LaunchedEffect(Unit) { requestStripCenter(latestFilterIndex, animate = false) }

    // 用户拖动（含惯性）停下后，居中帧选中一次；程序滚动不触发
    LaunchedEffect(Unit) {
        var userScrolling = false
        snapshotFlow { stripState.isScrollInProgress to stripDragged }
            .collect { (scrolling, dragged) ->
            if (scrolling) {
                if (dragged) userScrolling = true
            } else if (userScrolling) {
                userScrolling = false
                val info = stripState.layoutInfo
                val center = info.viewportStartOffset + info.viewportSize.width / 2
                val nearest = info.visibleItemsInfo.minByOrNull {
                    abs(it.offset + it.size / 2 - center)
                }
                val item = nearest?.let { latestVisible.getOrNull(it.index) }
                if (item != null && item.index != latestFilterIndex) {
                    latestSelect(item.index, false)
                }
            }
        }
    }
    // 相邻胶卷 LUT 预加载，滑到时命中缓存不闪
    LaunchedEffect(filterIndex, category) {
        val visible = latestVisible
        val pos = visible.indexOfFirst { it.index == filterIndex }
        if (pos >= 0) {
            for (d in -2..2) {
                visible.getOrNull(pos + d)?.value?.lutAsset?.let {
                    FilmLut.preload(context, it)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink),
    ) {
        // ============ 全屏沉浸取景 ============
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black)
                .pointerInput(Unit) {
                    filmGestures(
                        onTap = { tapFocusState(it) },
                        onSwipe = { swipeState(it) },
                        onPinch = { pinchState(it) },
                        onCompare = { compareState(it) },
                    )
                },
        ) {
            var viewSize by remember { mutableStateOf(IntSize.Zero) }
            // LUT 异步加载 + 保留旧效果：换卷不黑闪、不在主线程同步解码（0.4.1）
            var lut by remember { mutableStateOf<FilmLut?>(null) }
            LaunchedEffect(filter.id) {
                val asset = filter.lutAsset
                if (asset == null) {
                    lut = null
                } else {
                    val hit = FilmLut.cached(asset)
                    if (hit != null) {
                        lut = hit
                    } else {
                        val loaded = withContext(Dispatchers.IO) {
                            FilmLut.load(context, asset)
                        }
                        if (loaded != null) lut = loaded // 加载完成前保留上一款效果
                    }
                }
            }
            // 0.9.0 光谱 LUT 同样异步加载+保留旧效果，切换引擎/相机不闪
            val specAsset = if (spectralOn) {
                SpectralLuts.assetFor(cameraPersonality.id)
            } else {
                null
            }
            var specLut by remember { mutableStateOf<FilmLut?>(null) }
            LaunchedEffect(specAsset) {
                if (specAsset == null) {
                    specLut = null
                } else {
                    val hit = FilmLut.cached(specAsset)
                    if (hit != null) {
                        specLut = hit
                    } else {
                        val loaded = withContext(Dispatchers.IO) {
                            FilmLut.load(context, specAsset)
                        }
                        if (loaded != null) specLut = loaded
                    }
                }
            }
            // RuntimeShader 与 RenderEffect 只创建一次，参数变化只更新 uniform
            val runtimeShader = remember {
                if (Build.VERSION.SDK_INT >= 33) {
                    runCatching { RuntimeShader(FilmShader.AGSL) }.getOrNull()
                } else {
                    null
                }
            }
            val shaderEffect = remember(runtimeShader) {
                runtimeShader?.let {
                    runCatching {
                        RenderEffect.createRuntimeShaderEffect(it, "content")
                            .asComposeRenderEffect()
                    }.getOrNull()
                }
            }
            val specLutShader = remember(specLut) {
                specLut?.let {
                    BitmapShader(
                        it.toStripBitmap(),
                        Shader.TileMode.CLAMP,
                        Shader.TileMode.CLAMP,
                    )
                }
            }
            val lutShader = remember(lut) {
                lut?.let {
                    BitmapShader(
                        it.toStripBitmap(),
                        Shader.TileMode.CLAMP,
                        Shader.TileMode.CLAMP,
                    )
                }
            }
            SideEffect {
                val shader = runtimeShader
                if (shader != null && lutShader != null && viewSize != IntSize.Zero) {
                    runCatching {
                        shader.setInputShader("lut", lutShader)
                        // 光谱 LUT 未就绪时占位用胶卷 LUT 且 spectral=0，不黑闪
                        shader.setInputShader("specLut", specLutShader ?: lutShader)
                        val useSpectral = spectralOn && specLutShader != null &&
                            !SpectralLuts.isFallback(cameraPersonality.id)
                        shader.setFloatUniform(
                            "spectral", if (useSpectral) 1f else 0f
                        )
                        shader.setFloatUniform(
                            "resolution", viewSize.width.toFloat(), viewSize.height.toFloat(),
                        )
                        shader.setFloatUniform(
                            "strength",
                            strength * if (useSpectral) {
                                SpectralLuts.FILM_LUT_FACTOR
                            } else {
                                1f
                            },
                        )
                        shader.setFloatUniform("grainAmount", filter.grain * grainScale * cameraPersonality.grainMul)
                        shader.setFloatUniform("vignetteAmount", filter.vignette * vignetteScale + cameraPersonality.vignetteAdd)
                        shader.setFloatUniform("halationAmount", filter.halation * halationScale)
                        shader.setFloatUniform("warmth", warmth)
                        shader.setFloatUniform(
                            "fade", (fade + cameraPersonality.fadeAdd + signature.fade).coerceIn(0f, 1f)
                        )
                        shader.setFloatUniform(
                            "fisheye", if (cameraPersonality.fisheye || fisheyeOn) 1f else 0f
                        )
                        shader.setFloatUniform("prism", if (prismOn) 1f else 0f)
                        shader.setFloatUniform(
                            "ccd", if (cameraPersonality.pixelate > 0f) 1f else 0f
                        )
                        shader.setFloatUniform(
                            // 性格轴：感觉强度同时推饱和（feel=1 时与 0.5 一致）
                            "saturation",
                            cameraPersonality.saturation * (0.7f + 0.3f * feelScale),
                        )
                        shader.setFloatUniform("zebra", if (zebraOn) 1f else 0f)
                        shader.setFloatUniform("peaking", if (peakingOn) 1f else 0f)
                        shader.setFloatUniform(
                            "blackMist", if (blackMistOn) 1f else 0f
                        )
                        shader.setFloatUniform(
                            "softFocus", if (softFocusOn) 1f else 0f
                        )
                        shader.setFloatUniform(
                            "polarizer", if (polarizerOn) 1f else 0f
                        )
                        val dens = cameraPersonality.density
                        shader.setFloatUniform("dExposure", dens.exposure)
                        shader.setFloatUniform(
                            "dWarmth", dens.warmth + signature.printWarmth
                        )
                        shader.setFloatUniform(
                            "dGamma", dens.gamma * signature.printGamma
                        )
                        shader.setFloatUniform("dDir", dens.dirK)
                        shader.setFloatUniform("dDmax", dens.dmaxScale)
                        shader.setFloatUniform("dMask", dens.mask)
                        shader.setFloatUniform(
                            "dPrintExp",
                            dens.printExposure * signature.printExposure,
                        )
                        shader.setFloatUniform(
                            "infrared",
                            if (signature.id == "infrared_pink") 1f else 0f,
                        )
                        shader.setFloatUniform("centerFlash", cameraPersonality.centerFlash)
                        val feel = cameraPersonality.feel * feelScale
                        shader.setFloatUniform("feelToe", cameraPersonality.toe * feel)
                        shader.setFloatUniform(
                            "feelShoulder", cameraPersonality.shoulder * feel
                        )
                        shader.setFloatUniform(
                            "feelSoft", cameraPersonality.softness * feel
                        )
                        shader.setFloatUniform("feelCA", cameraPersonality.ca * feel)
                        shader.setFloatUniform(
                            "feelDiffusion", cameraPersonality.diffusion * feel
                        )
                    }
                }
            }
            val filmEffect = if (!compareOriginal && lut != null &&
                viewSize != IntSize.Zero
            ) {
                shaderEffect
            } else {
                null
            }
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { viewSize = it }
                    .graphicsLayer { renderEffect = filmEffect },
            )
            if (filmEffect == null && !compareOriginal) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(filter.tint.copy(alpha = filter.tintAlpha * strength))
                )
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = filter.vignette * 0.55f),
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.maxDimension * 0.72f,
                        )
                    )
                }
                GrainOverlay(filter = filter, grainScale = grainScale)
            }
            // 光漏预览近似：右上暖色溢出
            if (lightLeak && !compareOriginal) {
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFF7A1A).copy(alpha = 0.42f),
                                Color(0xFFFF3D00).copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 1.02f, size.height * -0.05f),
                            radius = size.maxDimension * 0.75f,
                        )
                    )
                }
            }
            // 星芒/灰尘配件预览近似（成片全效）
            if ((starOn || dustOn) && !compareOriginal) {
                Canvas(Modifier.fillMaxSize()) {
                    val rnd = Random(42)
                    if (dustOn) {
                        repeat(70) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.10f + rnd.nextFloat() * 0.16f),
                                radius = 1f + rnd.nextFloat() * 3f,
                                center = Offset(
                                    rnd.nextFloat() * size.width,
                                    rnd.nextFloat() * size.height,
                                ),
                            )
                        }
                        repeat(3) {
                            val x = rnd.nextFloat() * size.width
                            drawLine(
                                Color.White.copy(alpha = 0.14f),
                                Offset(x, size.height * 0.1f),
                                Offset(x + 14f, size.height * 0.9f),
                                strokeWidth = 1.4f,
                            )
                        }
                    }
                    if (starOn) {
                        repeat(7) {
                            val cxS = (0.12f + rnd.nextFloat() * 0.76f) * size.width
                            val cyS = (0.10f + rnd.nextFloat() * 0.55f) * size.height
                            val len = 26f + rnd.nextFloat() * 30f
                            val c = Color(0xFFFFF0C8).copy(alpha = 0.75f)
                            drawLine(c, Offset(cxS - len, cyS), Offset(cxS + len, cyS), 3f)
                            drawLine(c, Offset(cxS, cyS - len), Offset(cxS, cyS + len), 3f)
                            drawCircle(c, 4f, Offset(cxS, cyS))
                        }
                    }
                }
            }
            // 半格引导：中线 + 已拍半幅预览
            if (cameraPersonality.halfFrame) {
                Canvas(Modifier.fillMaxSize()) {
                    drawLine(
                        Color.White.copy(alpha = 0.65f),
                        Offset(size.width / 2f, 0f),
                        Offset(size.width / 2f, size.height),
                        strokeWidth = 3f,
                    )
                }
                val pending = pendingHalf
                if (pending != null) {
                    Image(
                        bitmap = pending.asImageBitmap(),
                        contentDescription = "已拍半幅",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.5f)
                            .fillMaxHeight(),
                    )
                    Text(
                        "半格 1/2 · 拍第二张",
                        color = OnAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 64.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(ThemeState.current.accent)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
            // 双重曝光引导：第一张半透明叠在取景上对位第二张
            val pendingD = pendingDouble
            if (doubleOn && pendingD != null) {
                Image(
                    bitmap = pendingD.asImageBitmap(),
                    contentDescription = "双重曝光第一张",
                    contentScale = ContentScale.Crop,
                    alpha = 0.45f,
                    modifier = Modifier.fillMaxSize(),
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 64.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "双重曝光 1/2 · 叠第二张",
                        color = OnAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(ThemeState.current.accent)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "取消",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                            .clickable {
                                pendingDouble = null
                                message = "已取消双重曝光"
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
            // 相框预览提示
            if (frameStyle != 0) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .border(
                            12.dp,
                            if (frameStyle == 1) Color.White.copy(alpha = 0.92f)
                            else Color.Black.copy(alpha = 0.92f),
                        )
                )
            }
            // 顶部渐变暗罩
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)
                        )
                    )
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                        )
                    )
            )
            // 网格线
            if (gridOn) {
                Canvas(Modifier.fillMaxSize()) {
                    val c = Color.White.copy(alpha = 0.35f)
                    for (i in 1..2) {
                        drawLine(c, Offset(size.width * i / 3f, 0f), Offset(size.width * i / 3f, size.height), 1.5f)
                        drawLine(c, Offset(0f, size.height * i / 3f), Offset(size.width, size.height * i / 3f), 1.5f)
                    }
                }
            }
            // 画幅框线
            if (aspect != Aspect.FULL && viewSize != IntSize.Zero) {
                AspectFrame(viewSize = viewSize, aspect = aspect)
            }
            // 对焦框
            focusPoint?.let { point ->
                FocusBox(point = point, stamp = focusStamp)
            }
            // —— 0.8.0 直方图（左上小窗，克制不挡画面）——
            if (histogramOn) {
                val bins = histogramBins
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = 16.dp, top = 64.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(6.dp),
                ) {
                    Canvas(Modifier.size(width = 96.dp, height = 48.dp)) {
                        if (bins != null) {
                            val bw = size.width / bins.size
                            for (i in bins.indices) {
                                val h = (bins[i] * size.height).coerceAtLeast(1f)
                                drawRect(
                                    color = when {
                                        i == 0 || i == bins.lastIndex ->
                                            Color(0xFFFF5252).copy(alpha = 0.9f)
                                        else -> Color.White.copy(alpha = 0.85f)
                                    },
                                    topLeft = Offset(i * bw, size.height - h),
                                    size = androidx.compose.ui.geometry.Size(bw - 1f, h),
                                )
                            }
                        }
                    }
                }
            }
            // —— 0.8.0 水平仪（中心线，水平变绿）——
            if (levelOn) {
                val roll = rememberRollDegrees(true)
                // 横屏适配：偏差按最近水平方向算，横握约 ±90° 也能变绿
                val deviation = levelDeviation(roll)
                val level = kotlin.math.abs(deviation) < 1f
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(width = 150.dp, height = 44.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .graphicsLayer(rotationZ = -roll),
                    ) {
                        drawLine(
                            color = if (level) Color(0xFF69F0AE)
                            else Color.White.copy(alpha = 0.8f),
                            start = Offset(0f, size.height / 2),
                            end = Offset(size.width * 0.38f, size.height / 2),
                            strokeWidth = 2.5f,
                        )
                        drawLine(
                            color = if (level) Color(0xFF69F0AE)
                            else Color.White.copy(alpha = 0.8f),
                            start = Offset(size.width * 0.62f, size.height / 2),
                            end = Offset(size.width, size.height / 2),
                            strokeWidth = 2.5f,
                        )
                    }
                    Text(
                        String.format(Locale.US, "%+.1f°", deviation),
                        color = if (level) Color(0xFF69F0AE) else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            // —— 0.8.0 手动对焦滑杆（近→远，与峰值配合）——
            val mfMin = mfMinDiopters
            if (mfOn && mfMin != null) {
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(0.78f)
                        .padding(bottom = 178.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "MF 手动对焦", color = KodakYellow, fontSize = 11.sp,
                            fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            ManualFocus.distanceLabel(mfSlider, mfMin),
                            color = Color.White, fontSize = 12.sp,
                            fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace,
                        )
                    }
                    Slider(
                        value = mfSlider,
                        onValueChange = { mfSlider = it },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = KodakYellow,
                            activeTrackColor = KodakYellow,
                            inactiveTrackColor = Color.White.copy(alpha = 0.4f),
                        ),
                    )
                    Row {
                        Text(
                            "近 ${ManualFocus.distanceLabel(0f, mfMin)}",
                            color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            ManualFocus.distanceLabel(0.5f, mfMin),
                            color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            ManualFocus.distanceLabel(0.8f, mfMin),
                            color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp,
                        )
                        Spacer(Modifier.weight(1f))
                        Text("远 ∞", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                    }
                    Text(
                        "距离为估算标定，配合峰值高亮确认合焦",
                        color = Color.White.copy(alpha = 0.45f), fontSize = 9.sp,
                    )
                }
            }

            // —— 顶部：品牌徽章 + 玻璃钮 ——
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .graphicsLayer(rotationZ = -3f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ThemeState.current.badgeBg)
                        .border(2.dp, Ink, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "一卷 FRAMES",
                        color = ThemeState.current.badgeText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                    )
                }
                Spacer(Modifier.weight(1f))
                GlassButton(
                    active = flashMode != ImageCapture.FLASH_MODE_OFF,
                    onClick = {
                        flashMode = when (flashMode) {
                            ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_ON
                            ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_AUTO
                            else -> ImageCapture.FLASH_MODE_OFF
                        }
                    },
                ) {
                    Icon(
                        imageVector = when (flashMode) {
                            ImageCapture.FLASH_MODE_ON -> Icons.Filled.FlashOn
                            ImageCapture.FLASH_MODE_AUTO -> Icons.Filled.FlashAuto
                            else -> Icons.Filled.FlashOff
                        },
                        contentDescription = "闪光灯",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                GlassButton(active = gridOn, onClick = { gridOn = !gridOn }) {
                    Icon(
                        Icons.Filled.GridOn, contentDescription = "网格线",
                        tint = Color.White, modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                GlassButton(
                    active = timerSec != 0,
                    onClick = {
                        timerSec = when (timerSec) {
                            0 -> 3
                            3 -> 10
                            else -> 0
                        }
                    },
                ) {
                    if (timerSec == 0) {
                        Icon(
                            Icons.Filled.Timer, contentDescription = "定时拍摄",
                            tint = Color.White, modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Text(
                            "${timerSec}s", color = KodakYellow,
                            fontSize = 13.sp, fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                GlassButton(
                    active = aspect != Aspect.FULL,
                    onClick = {
                        val all = Aspect.entries
                        aspect = all[(all.indexOf(aspect) + 1) % all.size]
                    },
                ) {
                    if (aspect == Aspect.FULL) {
                        Icon(
                            Icons.Filled.AspectRatio, contentDescription = "画幅",
                            tint = Color.White, modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Text(
                            aspect.label, color = KodakYellow,
                            fontSize = 12.sp, fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }

            // —— 取景左下：大号胶卷名 ——
            val popScale = remember { Animatable(1f) }
            LaunchedEffect(namePop) {
                if (namePop > 0) {
                    popScale.snapTo(1.18f)
                    popScale.animateTo(1f, tween(260))
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 18.dp, bottom = 18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(brandStyle(filter).gradient.first())
                            .border(1.5.dp, Ink, RoundedCornerShape(5.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "${categoryLabel(filter.englishName)} · ISO ${isoOf(filter)}",
                            color = brandStyle(filter).text,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "$exposuresLeft / 36 EXP",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = filter.name.uppercase(Locale.US),
                    color = Color.White,
                    fontSize = 27.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.graphicsLayer(
                        scaleX = popScale.value, scaleY = popScale.value,
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f),
                    ),
                )
            }
            // 日期印预览
            if (dateStamp) {
                Text(
                    text = SimpleDateFormat("''yy MM dd", Locale.US).format(Date()),
                    color = Color(0xFFFF8C28),
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 20.dp),
                )
            }
            // 变焦指示
            if (zoomVisible) {
              Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 86.dp)) {
                Text(
                    text = String.format(Locale.US, "%.1f×", zoomRatio),
                    color = OnAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(KodakYellow)
                        .border(2.dp, Ink, RoundedCornerShape(999.dp))
                        .clickable {
                            zoomRatio = 1f
                            camera?.cameraControl?.setZoomRatio(1f)
                        }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
              }
            }
            // 长按原图对比标记
            if (compareOriginal) {
                Text(
                    "原图 ORIGINAL",
                    color = Ink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 64.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White)
                        .border(2.dp, Ink, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            // 曝光补偿滑杆
            val exposureState = camera?.cameraInfo?.exposureState
            if (evVisible && exposureState?.isExposureCompensationSupported == true) {
              Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 128.dp, start = 40.dp, end = 40.dp)
              ) {
                if (exposureState != null) {
                    val range = exposureState.exposureCompensationRange
                    val step = exposureState.exposureCompensationStep.toFloat()
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.WbSunny, contentDescription = "曝光补偿",
                            tint = KodakYellow, modifier = Modifier.size(18.dp),
                        )
                        Slider(
                            value = evIndex.toFloat(),
                            onValueChange = { value ->
                                val idx = value.roundToInt()
                                    .coerceIn(range.lower, range.upper)
                                if (idx != evIndex) {
                                    evIndex = idx
                                    camera?.cameraControl?.setExposureCompensationIndex(idx)
                                }
                            },
                            valueRange = range.lower.toFloat()..range.upper.toFloat(),
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = KodakYellow,
                                activeTrackColor = KodakYellow,
                                inactiveTrackColor = Color.White.copy(alpha = 0.35f),
                            ),
                        )
                        Text(
                            String.format(Locale.US, "%+.1f", evIndex * step),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
              }
            }
            // 消息提示
            if (message != null) {
              Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp)
              ) {
                Text(
                    text = message ?: "",
                    color = Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Cream)
                        .border(2.dp, Ink, RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                )
              }
            }
            // 倒计时覆盖层
            countdown?.let { remain ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "$remain",
                            color = KodakYellow,
                            fontSize = 120.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White)
                                .border(2.dp, Ink, RoundedCornerShape(999.dp))
                                .clickable {
                                    countdownJob?.cancel()
                                    countdown = null
                                }
                                .padding(horizontal = 18.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.Close, contentDescription = "取消倒计时",
                                tint = Ink, modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("取消", color = Ink, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }
                    }
                }
            }
            // 换卷帘幕：黑幕上下合拢再打开（约 290ms），新 LUT 随之生效
            val curtain = remember { Animatable(0f) }
            LaunchedEffect(curtainTick) {
                if (curtainTick > 0) {
                    curtain.animateTo(1f, tween(130))
                    curtain.animateTo(0f, tween(170))
                }
            }
            if (curtain.value > 0f) {
                Canvas(Modifier.fillMaxSize()) {
                    val h = size.height * 0.5f * curtain.value
                    drawRect(Color.Black, Offset(0f, 0f), androidx.compose.ui.geometry.Size(size.width, h))
                    drawRect(
                        Color.Black, Offset(0f, size.height - h),
                        androidx.compose.ui.geometry.Size(size.width, h),
                    )
                }
            }
            // 开机片头抽出：黑胶片 leader 从左侧卷入落位（约 650ms）
            val leader = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay(80)
                leader.animateTo(1f, tween(650))
            }
            if (leader.value < 1f && viewSize != IntSize.Zero) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = (1f - leader.value) * 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer(
                                translationX = (leader.value - 1f) * viewSize.width * 0.85f,
                            )
                            .background(Color(0xFF0A0A0A))
                            .padding(vertical = 10.dp),
                    ) {
                        SprocketRow(count = 14)
                        Text(
                            "一卷 FRAMES · LEADER · 35MM",
                            color = KodakYellow,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        )
                        SprocketRow(count = 14)
                    }
                }
            }
            if (flashAlpha > 0f) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = flashAlpha))
                )
            }
        }

        // ============ 奶油白控制舱 ============
        val cabinColor by animateColorAsState(Cream, label = "cabinColor")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                .background(cabinColor)
                .navigationBarsPadding()
                .padding(top = 14.dp, bottom = 12.dp),
        ) {
            // 特色相机选择（主角）：机身徽章 + 名字，选中放大；右侧骰子/设置
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(CameraPersonalities.all) { _, cam ->
                        val selected = cam.id == cameraId
                        val camScale by animateFloatAsState(
                            if (selected) 1.06f else 0.97f, label = "camScale"
                        )
                        val camThumb = rememberCameraThumb(cam)
                        Column(
                            modifier = Modifier
                                .width(88.dp)
                                .graphicsLayer(scaleX = camScale, scaleY = camScale)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(cam.bodyColor))
                                .border(
                                    if (selected) 3.dp else 1.5.dp,
                                    if (selected) Ink else Ink.copy(alpha = 0.3f),
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable { switchCamera(cam.id) }
                                .padding(6.dp),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color.Black.copy(alpha = 0.25f)),
                            ) {
                                if (camThumb != null) {
                                    Image(
                                        bitmap = camThumb.asImageBitmap(),
                                        contentDescription = cam.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Text(
                                    cam.badge,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(5.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color.Black.copy(alpha = 0.55f))
                                        .padding(horizontal = 5.dp, vertical = 2.dp),
                                )
                            }
                            Text(
                                cam.name,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                modifier = Modifier.padding(top = 5.dp),
                            )
                            Text(
                                cam.desc,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                maxLines = 2,
                            )
                        }
                    }
                }
                // 随机一卷：点按全库随机，长按只在收藏里抽
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Ink.copy(alpha = 0.07f))
                        .border(1.5.dp, Ink.copy(alpha = 0.25f), CircleShape)
                        .combinedClickable(
                            onClick = { randomRoll(favoritesOnly = false) },
                            onLongClick = { randomRoll(favoritesOnly = true) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Casino, contentDescription = "随机一卷",
                        tint = Ink, modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                CabinIconButton(onClick = { showRecipe = true }) {
                    Icon(
                        Icons.Filled.Settings, contentDescription = "设置",
                        tint = Ink, modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
            }
            Spacer(Modifier.height(10.dp))
            // 印相滤色：样张走密度管线的大色块
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "印相",
                    color = Ink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                )
                Spacer(Modifier.width(10.dp))
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(SignatureColors.all) { _, sig ->
                        val selected = sig.id == signatureId
                        val sigThumb = rememberSampleThumbForSignature(sig)
                        Box(
                            Modifier
                                .size(width = 74.dp, height = 42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Ink.copy(alpha = 0.1f))
                                .border(
                                    if (selected) 3.dp else 1.5.dp,
                                    if (selected) ThemeState.current.accent
                                    else Ink.copy(alpha = 0.3f),
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable {
                                    signatureId = sig.id
                                    buzz(HapticFeedbackType.TextHandleMove)
                                },
                        ) {
                            if (sigThumb != null) {
                                Image(
                                    bitmap = sigThumb.asImageBitmap(),
                                    contentDescription = sig.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(vertical = 2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    sig.name,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            // —— 0.6.0 双轴快捷：性格 Character（=感觉强度+饱和）/ 冷暖 Warmth，
            // 与设置六轴共用同一状态，互不打架 ——
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "性格", color = Ink, fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "CHARACTER ${(feelScale * 100).roundToInt()}%",
                            color = Ink.copy(alpha = 0.45f), fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                    Slider(
                        value = feelScale,
                        onValueChange = { feelScale = it },
                        valueRange = 0f..1.5f,
                        modifier = Modifier.height(26.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = ThemeState.current.accent,
                            activeTrackColor = ThemeState.current.accent,
                            inactiveTrackColor = Ink.copy(alpha = 0.18f),
                        ),
                    )
                }
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "冷暖", color = Ink, fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "WARMTH " + String.format(
                                Locale.US, "%+d", (warmth * 100).roundToInt(),
                            ),
                            color = Ink.copy(alpha = 0.45f), fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                    Slider(
                        value = warmth,
                        onValueChange = { warmth = it },
                        valueRange = -1f..1f,
                        modifier = Modifier.height(26.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = KodakYellow,
                            activeTrackColor = KodakYellow,
                            inactiveTrackColor = Ink.copy(alpha = 0.18f),
                        ),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            // 分类 + 胶卷库
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                // 分类可横滑，窄屏不溢出、不挤掉「特色」/胶卷库按钮
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    itemsIndexed(Categories) { _, (label, _) ->
                        val selected = category == label
                        Text(
                            text = label,
                            color = if (selected) ThemeState.current.chipText else Ink.copy(alpha = 0.62f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) ThemeState.current.chipBg else Ink.copy(alpha = 0.07f))
                                .clickable {
                                    category = label
                                    requestStripCenter(filterIndex)
                                }
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(KodakYellow)
                        .border(2.dp, Ink, RoundedCornerShape(999.dp))
                        .clickable { showLibrary = true }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("胶卷库", color = OnAccent, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "89", color = OnAccent.copy(alpha = 0.75f), fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                    )
                }
            }

            // 135 胶片条选择器：黑片基 + 双排齿孔 + 边字 + 帧格，滑动吸附居中
            if (visibleFilters.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .background(ThemeState.current.filmBase)
                        .height(128.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "还没有收藏 · 点下方心形收藏当前胶卷",
                        color = SprocketCream.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                val advanceOffset = remember { Animatable(0f) }
                LaunchedEffect(advanceTick) {
                    if (advanceTick > 0) {
                        advanceOffset.snapTo(-44f)
                        advanceOffset.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 320f))
                    }
                }
                val rewindOffset = remember { Animatable(0f) }
                LaunchedEffect(rewindTick) {
                    if (rewindTick > 0) {
                        rewindOffset.animateTo(320f, tween(380))
                        rewindOffset.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 260f))
                    }
                }
                BoxWithConstraints(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .background(ThemeState.current.filmBase)
                        .padding(vertical = 6.dp)
                ) {
                    // 首尾帧也能居中：左右 padding = 半屏 - 半帧宽（帧宽 96dp）
                    val stripPad = ((maxWidth - 96.dp) / 2).coerceAtLeast(0.dp)
                    LazyRow(
                        state = stripState,
                        flingBehavior = rememberSnapFlingBehavior(stripState),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset {
                                IntOffset(
                                    (advanceOffset.value + rewindOffset.value).roundToInt(), 0
                                )
                            },
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = stripPad
                        ),
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        itemsIndexed(
                            visibleFilters, key = { _, item -> item.value.id }
                        ) { position, indexed ->
                            val (index, item) = indexed
                            FilmFrameCell(
                                filter = item,
                                selected = index == filterIndex,
                                favorite = item.id in favorites,
                                frameNumber = position + 1,
                                onClick = { selectFilter(index, center = true) },
                                onLongClick = { infoFilter = item },
                            )
                        }
                    }
                }
            }

            // 胶卷名 + 收藏 + 剩余贴纸
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = filter.name,
                        color = Ink,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${filter.englishName} · ISO ${isoOf(filter)} · 35MM",
                        color = Ink.copy(alpha = 0.5f),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp,
                    )
                }
                val isFavorite = filter.id in favorites
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (isFavorite) HeartRed else Ink.copy(alpha = 0.07f))
                        .border(2.dp, Ink, CircleShape)
                        .clickable {
                            favorites = if (isFavorite) favorites - filter.id
                            else favorites + filter.id
                            buzz(HapticFeedbackType.TextHandleMove)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "收藏胶卷",
                        tint = if (isFavorite) Color.White else Ink,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                val flip = remember { Animatable(0f) }
                LaunchedEffect(advanceTick) {
                    if (advanceTick > 0) {
                        flip.snapTo(0f)
                        flip.animateTo(360f, tween(420))
                    }
                }
                Box(
                    Modifier
                        .graphicsLayer(rotationZ = 4f, rotationX = flip.value)
                        .clip(RoundedCornerShape(8.dp))
                        .background(KodakYellow)
                        .border(2.dp, Ink, RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        "$exposuresLeft LEFT",
                        color = OnAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }

            // 底部：相册 / 快门 / 翻转
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 26.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val thumbSlide = remember { Animatable(1f) }
                LaunchedEffect(advanceTick) {
                    if (advanceTick > 0) {
                        thumbSlide.snapTo(0f)
                        thumbSlide.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 300f))
                    }
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .graphicsLayer(
                            translationX = (1f - thumbSlide.value) * 130f,
                            translationY = (1f - thumbSlide.value) * -46f,
                            alpha = 0.25f + thumbSlide.value * 0.75f,
                            rotationZ = (1f - thumbSlide.value) * -8f,
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .border(2.5.dp, Ink, RoundedCornerShape(14.dp))
                        .background(CreamDeep)
                        .clickable { showRollSheet = true },
                    contentAlignment = Alignment.Center,
                ) {
                    val thumb = lastPhoto
                    if (lastShotDeveloping && developingCount > 0) {
                        // 冲洗罐：看不见照片，只有罐身与张数
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF141310)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(KodakYellow)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "冲洗中", color = Ink, fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                            Text(
                                "$developingCount 张",
                                color = SprocketCream, fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    } else if (thumb != null) {
                        Image(
                            bitmap = thumb.asImageBitmap(),
                            contentDescription = "上一张照片，点开相册",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            Icons.Filled.PhotoLibrary,
                            contentDescription = "相册",
                            tint = Ink.copy(alpha = 0.65f),
                        )
                    }
                }

                ShutterButton(onClick = { shutterPressed() })

                Box(
                    Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Ink)
                        .clickable {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                CameraSelector.LENS_FACING_FRONT
                            } else {
                                CameraSelector.LENS_FACING_BACK
                            }
                            buzz(HapticFeedbackType.TextHandleMove)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.FlipCameraAndroid,
                        contentDescription = "切换镜头",
                        tint = KodakYellow,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Text(
                "滑胶片条选卷 · 左右滑取景换卷 · 长按看原图",
                color = Ink.copy(alpha = 0.42f),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 9.dp),
            )
        }
    }

    // ============ 胶卷库弹层 ============
    if (showLibrary) {
        var query by remember { mutableStateOf("") }
        var scene by remember { mutableStateOf("全部") }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLibrary = false },
            sheetState = sheetState,
            containerColor = Cream,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .navigationBarsPadding()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("胶卷库", color = OnAccent, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(KodakYellow)
                            .border(1.5.dp, Ink, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            "89 ROLLS", color = OnAccent, fontSize = 11.sp,
                            fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace,
                        )
                    }
                }
                Text(
                    "89 款社区公开胶片 LUT · 全原名 · 特色相机与招牌色在控制舱",
                    color = Ink.copy(alpha = 0.55f), fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
                )
                // 今日三卷：日期种子确定性轮换，少选择、多拍摄
                val todayThree = remember {
                    val cal = java.util.Calendar.getInstance()
                    val seed = cal.get(java.util.Calendar.YEAR) * 1000 +
                        cal.get(java.util.Calendar.DAY_OF_YEAR)
                    val rng = Random(seed)
                    allFilters.indices.shuffled(rng).take(3)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("今日三卷", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "TODAY'S 3", color = Ink.copy(alpha = 0.45f), fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace, letterSpacing = 1.sp,
                    )
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(ThemeState.current.chipBg)
                            .clickable {
                                randomRoll(favoritesOnly = false)
                                showLibrary = false
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.Casino, contentDescription = "随机一卷",
                            tint = ThemeState.current.chipText, modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("随机一卷", color = ThemeState.current.chipText, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ThemeState.current.filmBase)
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    todayThree.forEachIndexed { pos, index ->
                        val item = allFilters[index]
                        FilmFrameCell(
                            filter = item,
                            selected = index == filterIndex,
                            favorite = item.id in favorites,
                            frameNumber = pos + 1,
                            width = 104.dp,
                            caption = true,
                            onClick = {
                                selectFilter(index, center = true)
                                showLibrary = false
                            },
                            onLongClick = { infoFilter = item },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                // 场景快捷筛选
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("全部", "夜景", "人像", "街头", "特色", "自定义").forEach { label ->
                        val selected = scene == label
                        Text(
                            label,
                            color = if (selected) ThemeState.current.chipText else Ink.copy(alpha = 0.62f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) ThemeState.current.chipBg else Ink.copy(alpha = 0.07f))
                                .clickable { scene = label }
                                .padding(horizontal = 13.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "长按胶卷看信息卡",
                        color = Ink.copy(alpha = 0.45f), fontSize = 11.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(ThemeState.current.chipBg)
                            .clickable {
                                importLauncher.launch(arrayOf("*/*"))
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            "导入 .cube LUT",
                            color = ThemeState.current.chipText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(KodakYellow)
                            .border(1.5.dp, Ink, RoundedCornerShape(999.dp))
                            .clickable {
                                showLibrary = false
                                importPhotoLauncher.launch("image/*")
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            "导入照片编辑",
                            color = OnAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "自定义 LUT 存本机，出现在「自定义」分类，长按信息卡可删除",
                        color = Ink.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                    )
                }
                if (recipes.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "我的配方", color = Ink,
                        fontSize = 14.sp, fontWeight = FontWeight.Black,
                    )
                    Spacer(Modifier.height(7.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(recipes) { _, recipe ->
                            Text(
                                recipe.name,
                                color = OnAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(ThemeState.current.accent)
                                    .clickable {
                                        applyRecipe(recipe)
                                        showLibrary = false
                                    }
                                    .padding(horizontal = 13.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("搜胶卷，如 Portra / Velvia / HP5", color = Ink.copy(alpha = 0.45f)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "搜索") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Ink,
                        unfocusedTextColor = Ink,
                        cursorColor = ThemeState.current.accent,
                        focusedBorderColor = Ink,
                        unfocusedBorderColor = Ink.copy(alpha = 0.35f),
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                    ),
                )
                Spacer(Modifier.height(14.dp))
                val results = allFilters.withIndex().filter { (_, item) ->
                    val sceneOk = when (scene) {
                        "夜景" -> isoInt(item) >= 800
                        "人像" -> item.englishName == "COLOR NEGATIVE" && isoInt(item) <= 400
                        "街头" -> item.englishName == "BLACK AND WHITE" ||
                            (item.englishName == "COLOR NEGATIVE" && isoInt(item) >= 400)
                        "特色" -> item.englishName == "SPECIAL"
                        "自定义" -> item.englishName == "CUSTOM"
                        else -> true
                    }
                    sceneOk && (query.isBlank() ||
                        item.name.contains(query.trim(), ignoreCase = true))
                }
                if (results.isEmpty()) {
                    Text(
                        "没找到这款胶卷",
                        color = Ink.copy(alpha = 0.55f),
                        modifier = Modifier.padding(vertical = 30.dp),
                    )
                } else {
                    // 接触印相：黑片基网格，每格一帧胶片
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ThemeState.current.filmBase)
                            .padding(6.dp)
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement = Arrangement.spacedBy(0.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(372.dp),
                        ) {
                            items(results, key = { it.value.id }) { indexed ->
                                val (index, item) = indexed
                                FilmFrameCell(
                                    filter = item,
                                    selected = index == filterIndex,
                                    favorite = item.id in favorites,
                                    frameNumber = index + 1,
                                    width = 108.dp,
                                    caption = true,
                                    onClick = {
                                        selectFilter(index, center = true)
                                        showLibrary = false
                                    },
                                    onLongClick = { infoFilter = item },
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // ============ 设置弹层（主题 + 配方调节 + 开关 + 关于） ============
    if (showRecipe) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showRecipe = false },
            sheetState = sheetState,
            containerColor = Cream,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("设置", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "SETTINGS",
                        color = Ink.copy(alpha = 0.45f), fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace, letterSpacing = 2.sp,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("主题", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(10.dp))
                // 四主题迷你预览卡：2x2，点选即时切换
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Themes.chunked(2).forEach { rowThemes ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowThemes.forEach { theme ->
                                ThemePreviewCard(
                                    theme = theme,
                                    selected = theme.id == themeId,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        themeId = theme.id
                                        ThemeState.current = theme
                                        buzz(HapticFeedbackType.TextHandleMove)
                                    },
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text("冲洗模式", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(
                    "拍完这一卷，再看——也可以立刻看。冲洗中的照片只存在 App 里，不进相册；随时切回即时全部揭晓。",
                    color = Ink.copy(alpha = 0.55f), fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DevelopMode.entries.forEach { mode ->
                        val selected = mode == developMode
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) ThemeState.current.chipBg
                                    else Ink.copy(alpha = 0.07f)
                                )
                                .border(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) Ink else Ink.copy(alpha = 0.2f),
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable {
                                    developMode = mode
                                    buzz(HapticFeedbackType.TextHandleMove)
                                    if (mode == DevelopMode.NEXT_DAY) {
                                        ensureNotifyPermission()
                                    }
                                    FramesWidgetProvider.refresh(context)
                                    if (mode == DevelopMode.INSTANT &&
                                        developingCount > 0
                                    ) {
                                        revealAllDeveloping()
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                mode.label,
                                color = if (selected) ThemeState.current.chipText else Ink,
                                fontSize = 15.sp, fontWeight = FontWeight.Black,
                            )
                            Text(
                                mode.desc,
                                color = if (selected) {
                                    ThemeState.current.chipText.copy(alpha = 0.8f)
                                } else Ink.copy(alpha = 0.55f),
                                fontSize = 11.sp, lineHeight = 14.sp,
                            )
                        }
                    }
                }
                if (developingCount > 0) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Ink)
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "冲洗罐里有 $developingCount 张",
                            color = SprocketCream, fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "立即冲洗全部",
                            color = OnAccent, fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(KodakYellow)
                                .clickable { revealAllDeveloping() }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KodakYellow)
                            .border(2.dp, Ink, RoundedCornerShape(14.dp))
                            .clickable {
                                showRecipe = false
                                importPhotoLauncher.launch("image/*")
                            }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "导入照片编辑", color = OnAccent,
                            fontSize = 14.sp, fontWeight = FontWeight.Black,
                        )
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Ink.copy(alpha = 0.07f))
                            .border(1.5.dp, Ink.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                            .clickable {
                                showRecipe = false
                                showRollSheet = true
                            }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "我的胶卷 · 整卷长图", color = Ink,
                            fontSize = 14.sp, fontWeight = FontWeight.Black,
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text("配方调节", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                // 当前胶卷信息卡
                val style = brandStyle(filter)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(style.gradient))
                        .border(2.dp, Ink, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            filter.name, color = style.text,
                            fontSize = 19.sp, fontWeight = FontWeight.Black,
                        )
                        Text(
                            "${categoryLabel(filter.englishName)} · ${filter.englishName}",
                            color = style.text.copy(alpha = 0.8f),
                            fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                        )
                        Spacer(Modifier.height(10.dp))
                        RecipeBar("颗粒 GRAIN", filter.grain, style.text)
                        Spacer(Modifier.height(6.dp))
                        RecipeBar("光晕 HALATION", filter.halation, style.text)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "ISO", color = style.text.copy(alpha = 0.8f),
                            fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            isoOf(filter), color = style.text,
                            fontSize = 40.sp, fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                RecipeSlider(
                    label = "滤镜强度",
                    valueText = "${(strength * 100).roundToInt()}%",
                    value = strength,
                    range = 0f..1f,
                    onChange = { strength = it },
                )
                RecipeSlider(
                    label = "颗粒强度",
                    valueText = "${(grainScale * 100).roundToInt()}%",
                    value = grainScale,
                    range = 0f..2f,
                    onChange = { grainScale = it },
                )
                RecipeSlider(
                    label = "光晕强度",
                    valueText = "${(halationScale * 100).roundToInt()}%",
                    value = halationScale,
                    range = 0f..2f,
                    onChange = { halationScale = it },
                )
                RecipeSlider(
                    label = "暗角强度",
                    valueText = "${(vignetteScale * 100).roundToInt()}%",
                    value = vignetteScale,
                    range = 0f..2f,
                    onChange = { vignetteScale = it },
                )
                RecipeSlider(
                    label = "冷暖 Warmth",
                    valueText = String.format(Locale.US, "%+d", (warmth * 100).roundToInt()),
                    value = warmth,
                    range = -1f..1f,
                    onChange = { warmth = it },
                )
                RecipeSlider(
                    label = "感觉强度",
                    valueText = "${(feelScale * 100).roundToInt()}%",
                    value = feelScale,
                    range = 0f..1.5f,
                    onChange = { feelScale = it },
                )
                RecipeSlider(
                    label = "褪色 Fade",
                    valueText = "${(fade * 100).roundToInt()}%",
                    value = fade,
                    range = 0f..1f,
                    onChange = { fade = it },
                )

                Spacer(Modifier.height(8.dp))
                RecipeToggle("随机光漏", "边缘暖色漏光，每张略有不同", lightLeak) { lightLeak = it }
                RecipeToggle("星芒配件", "高光十字星芒", starOn) { starOn = it }
                RecipeToggle("灰尘划痕", "随机灰尘与划痕，每张不同", dustOn) { dustOn = it }
                RecipeToggle("棱镜配件", "RGB 分离彩虹边", prismOn) { prismOn = it }
                RecipeToggle("鱼眼镜头", "桶形畸变圆形画幅（配件）", fisheyeOn) { fisheyeOn = it }
                RecipeToggle("双重曝光", "拍两张叠成一张，第一张半透明引导对位（半格相机不叠加）", doubleOn) {
                    doubleOn = it
                    if (!it) pendingDouble = null
                }
                RecipeToggle("日期印", "右下角橙色日期，胶片机同款", dateStamp) { dateStamp = it }
                RecipeToggle("网格线", "三分法构图辅助", gridOn) { gridOn = it }
                RecipeToggle(
                    "过曝标红", "取景里过曝区域红色斜纹警告（成片不带，Android 13+ 预览）",
                    zebraOn,
                ) { zebraOn = it }
                RecipeToggle(
                    "对焦峰值", "合焦边缘黄绿高亮，可与过曝标红同开（成片不带，Android 13+ 预览）",
                    peakingOn,
                ) { peakingOn = it }
                RecipeToggle(
                    "手动对焦 MF",
                    if (mfChecked && mfMinDiopters == null) {
                        "这个镜头不支持手动对焦"
                    } else {
                        "取景底部滑杆调对焦距离，自动带峰值辅助（点按不再自动对焦）"
                    },
                    mfOn,
                ) { on ->
                    if (on && mfChecked && mfMinDiopters == null) {
                        message = "这个镜头不支持手动对焦"
                    } else {
                        mfOn = on
                        if (on) peakingOn = true
                    }
                }
                RecipeToggle(
                    "直方图", "取景左上亮度分布小窗，红柱为死黑/过曝溢出",
                    histogramOn,
                ) { histogramOn = it }
                RecipeToggle(
                    "水平仪", "取景中心水平线，水平时变绿（横竖屏都准）",
                    levelOn,
                ) { levelOn = it }
                RecipeToggle(
                    "颜色引擎 · 光谱（实验）",
                    if (spectralOn) {
                        "光谱烘焙 LUT（真实胶片+印相，spectral_film_lut MIT）· " +
                            (SpectralLuts.mapping[cameraPersonality.id] ?: "") +
                            "；胶卷 LUT 强度自动降低防双重调色"
                    } else {
                        "关 = 密度引擎（默认）；开 = 逐台烘焙的光谱实验引擎"
                    },
                    spectralOn,
                ) { on ->
                    spectralOn = on
                    if (on) {
                        // 预加载全部光谱 LUT，之后切相机不闪
                        CameraPersonalities.all.forEach { cam ->
                            SpectralLuts.assetFor(cam.id)?.let { asset ->
                                FilmLut.preload(context, asset)
                            }
                        }
                        message = if (SpectralLuts.isFallback(cameraPersonality.id)) {
                            "光谱引擎开 · 红外梦境回退密度"
                        } else {
                            "光谱引擎开（实验）"
                        }
                    } else {
                        message = "密度引擎（默认）"
                    }
                }
                RecipeToggle("黑柔配件", "高光柔光扩散，夜景灯光晕开", blackMistOn) {
                    blackMistOn = it
                }
                RecipeToggle("柔焦镜配件", "整体柔化，去数码锐利感", softFocusOn) {
                    softFocusOn = it
                }
                RecipeToggle("偏振配件", "蓝天压暗、色彩更饱和", polarizerOn) {
                    polarizerOn = it
                }
                RecipeToggle(
                    "存负片重印",
                    "拍照时存原图+参数到 App 私有目录（最近 36 张），我的胶卷里可换相机/胶卷/印相整套重印",
                    saveNegativeOn,
                ) { saveNegativeOn = it }
                var negativeInfo by remember { mutableStateOf("") }
                LaunchedEffect(showRecipe, saveNegativeOn) {
                    negativeInfo = withContext(Dispatchers.IO) {
                        val n = NegativeStore.list(context).size
                        val mb = NegativeStore.sizeBytes(context) / 1024.0 / 1024.0
                        "负片 $n 张 · 约 ${String.format(Locale.US, "%.1f", mb)} MB"
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    Text(
                        negativeInfo, color = Ink.copy(alpha = 0.55f),
                        fontSize = 12.sp, modifier = Modifier.weight(1f),
                    )
                    Text(
                        "清理负片", color = ThemeState.current.accent,
                        fontSize = 13.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Ink.copy(alpha = 0.07f))
                            .clickable {
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        NegativeStore.clear(context)
                                    }
                                    negativeInfo = "负片 0 张 · 约 0.0 MB"
                                    message = "负片已清理"
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text("相框边框", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("无边框", "白边", "黑边").forEachIndexed { idx, label ->
                        val selected = frameStyle == idx
                        Text(
                            label,
                            color = if (selected) ThemeState.current.chipText else Ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) ThemeState.current.chipBg else Ink.copy(alpha = 0.07f))
                                .clickable { frameStyle = idx }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("我的配方", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                var recipeName by remember { mutableStateOf("") }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = recipeName,
                        onValueChange = { recipeName = it },
                        placeholder = {
                            Text("给当前配方起名", color = Ink.copy(alpha = 0.45f))
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Ink,
                            unfocusedTextColor = Ink,
                            cursorColor = ThemeState.current.accent,
                            focusedBorderColor = Ink,
                            unfocusedBorderColor = Ink.copy(alpha = 0.35f),
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                        ),
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ThemeState.current.chipBg)
                            .clickable {
                                val name = recipeName.trim()
                                    .ifBlank { "${filter.name} 配方" }
                                val recipe = SavedRecipe(
                                    name = name,
                                    filterId = filter.id,
                                    strength = strength,
                                    grain = grainScale,
                                    halation = halationScale,
                                    vignette = vignetteScale,
                                    warmth = warmth,
                                    fade = fade,
                                    lightLeak = lightLeak,
                                    frame = frameStyle,
                                    dateStamp = dateStamp,
                                    signatureId = signatureId,
                                    cameraId = cameraId,
                                    feel = feelScale,
                                )
                                recipes = recipes + recipe
                                persistRecipes(recipes)
                                recipeName = ""
                                message = "配方已保存 · $name"
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Text(
                            "保存",
                            color = ThemeState.current.chipText,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                        )
                    }
                }
                if (recipes.isEmpty()) {
                    Text(
                        "还没有配方。调好六轴后保存，下次一键套用。",
                        color = Ink.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                } else {
                    Spacer(Modifier.height(6.dp))
                    recipes.forEach { recipe ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Ink.copy(alpha = 0.06f))
                                .clickable { applyRecipe(recipe) }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    recipe.name, color = Ink,
                                    fontSize = 14.sp, fontWeight = FontWeight.Black,
                                )
                                Text(
                                    allFilters.firstOrNull { it.id == recipe.filterId }
                                        ?.name ?: recipe.filterId,
                                    color = Ink.copy(alpha = 0.55f),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                )
                            }
                            Icon(
                                Icons.Filled.QrCode2,
                                contentDescription = "配方二维码",
                                tint = Ink.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { qrRecipe = recipe },
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "套用", color = ThemeState.current.accent,
                                fontSize = 13.sp, fontWeight = FontWeight.Black,
                            )
                            Spacer(Modifier.width(14.dp))
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "删除配方",
                                tint = Ink.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .size(19.dp)
                                    .clickable {
                                        recipes = recipes - recipe
                                        persistRecipes(recipes)
                                    },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("导入配方码", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(
                    "粘贴朋友分享的 FRAMES1: 配方码（或扫二维码得到的内容），套用并存入我的配方。",
                    color = Ink.copy(alpha = 0.55f), fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
                var importCode by remember { mutableStateOf("") }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = importCode,
                        onValueChange = { importCode = it },
                        placeholder = {
                            Text("FRAMES1:…", color = Ink.copy(alpha = 0.45f))
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Ink,
                            unfocusedTextColor = Ink,
                            cursorColor = ThemeState.current.accent,
                            focusedBorderColor = Ink,
                            unfocusedBorderColor = Ink.copy(alpha = 0.35f),
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                        ),
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(KodakYellow)
                            .border(2.dp, Ink, RoundedCornerShape(12.dp))
                            .clickable {
                                val parsed = RecipeCodec.decode(importCode)
                                    ?.let { recipeFromJson(it) }
                                if (parsed == null) {
                                    message = "配方码不对，检查一下再粘贴"
                                } else {
                                    if (recipes.none { it.name == parsed.name }) {
                                        recipes = recipes + parsed
                                        persistRecipes(recipes)
                                    }
                                    applyRecipe(parsed)
                                    importCode = ""
                                    showRecipe = false
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Text(
                            "导入", color = OnAccent,
                            fontWeight = FontWeight.Black, fontSize = 14.sp,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                RecipeToggle("震动反馈", "对焦轻震、快门重震、过片连震", hapticsOn) { hapticsOn = it }
                RecipeToggle("机械过片声", "合成咔哒声，拍后过片时响（默认关）", soundOn) {
                    soundOn = it
                    if (it) AdvanceSound.play()
                }
                Spacer(Modifier.height(16.dp))
                Text("备份与恢复", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(
                    "全部设置、收藏、我的配方与自定义 LUT 打包成一个 JSON，换机导入即恢复。",
                    color = Ink.copy(alpha = 0.55f), fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("导出备份", "导入恢复", "重看引导").forEach { label ->
                        Text(
                            label, color = Ink, fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Ink.copy(alpha = 0.07f))
                                .clickable {
                                    when (label) {
                                        "导出备份" -> backupExportLauncher.launch(
                                            "frames-backup.json"
                                        )
                                        "导入恢复" -> backupImportLauncher.launch(
                                            arrayOf("application/json", "*/*")
                                        )
                                        else -> {
                                            showRecipe = false
                                            showOnboarding = true
                                        }
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("关于", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                val currentVersionName = remember {
                    runCatching {
                        context.packageManager
                            .getPackageInfo(context.packageName, 0).versionName
                    }.getOrNull() ?: "1.0.0"
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 6.dp),
                ) {
                    Text(
                        "当前版本 $currentVersionName",
                        color = Ink.copy(alpha = 0.75f), fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        if (updateChecking) "检查中…" else "检查更新",
                        color = ThemeState.current.accent,
                        fontSize = 13.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Ink.copy(alpha = 0.07f))
                            .clickable(enabled = !updateChecking) {
                                updateChecking = true
                                scope.launch {
                                    val info = UpdateChecker.check(
                                        currentVersionName, force = true,
                                    )
                                    updateChecking = false
                                    when {
                                        info == null ->
                                            message = "检查更新失败，稍后再试"
                                        !info.isNewer ->
                                            message = "已是最新版本 $currentVersionName"
                                        else -> manualUpdate = info
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
                Text(
                    "一卷 Frames 1.0.0 稳定版 · 89 款社区公开胶片 LUT 全原名\n" +
                        "备份/恢复 · 新手引导 · App 内更新下载安装（不跳浏览器）\n" +
                        "颜色引擎默认密度；光谱为实验开关（默认关，逐台烘焙，红外回退密度），真机对比后再定默认\n" +
                        "对焦峰值 · 存负片重印 · 黑柔/柔焦/偏振配件 · 整卷按卷号切分\n" +
                        "次日揭晓通知 · 配方二维码 · 月度 Recap · 桌面小组件 · 双轴微调 · 过曝标红\n" +
                        "可选冲洗模式（即时/整卷/次日 9 点）· 导入照片编辑 · 双重曝光 · 整卷长图\n" +
                        "二维码生成：ZXing（Apache-2.0）\n" +
                        "光谱烘焙：spectral_film_lut（Jan Lohse，MIT）离线烘焙 LUT\n" +
                        "来源：t3mujinpack（MIT）51 款 + RawTherapee Film Simulation " +
                        "Collection 精选 38 款（Pat David 等，CC BY-SA 4.0，" +
                        "https://creativecommons.org/licenses/by-sa/4.0/ ，" +
                        "重采样为 Hald-6 打包，LUT 文件同许可分享）\n" +
                        "拍完这一卷，再看。",
                    color = Ink.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 5.dp),
                )
                Spacer(Modifier.height(26.dp))
            }
        }
    }

    // ============ 1.0.0 重看新手引导 ============
    if (showOnboarding) {
        OnboardingOverlay(onDone = { showOnboarding = false })
    }

    // ============ 0.9.0 设置页手动检查更新（App 内下载安装） ============
    manualUpdate?.let { info ->
        InAppUpdateDialog(info) { manualUpdate = null }
    }

    // ============ 0.6.0 配方二维码弹窗 ============
    qrRecipe?.let { recipe ->
        val clipboard = LocalClipboardManager.current
        val code = remember(recipe) { RecipeCodec.encode(recipeToJson(recipe)) }
        val qrBmp = remember(code) { RecipeCodec.qrBitmap(code, 640) }
        val filmName = allFilters.firstOrNull { it.id == recipe.filterId }?.name
            ?: recipe.filterId
        AlertDialog(
            onDismissRequest = { qrRecipe = null },
            containerColor = Cream,
            title = {
                Text(
                    recipe.name, color = Ink,
                    fontSize = 20.sp, fontWeight = FontWeight.Black,
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "$filmName · ${CameraPersonalities.byId(recipe.cameraId).name}",
                        color = Ink.copy(alpha = 0.6f), fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                    Spacer(Modifier.height(12.dp))
                    if (qrBmp != null) {
                        Image(
                            bitmap = qrBmp.asImageBitmap(),
                            contentDescription = "配方二维码",
                            modifier = Modifier
                                .size(230.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(2.dp, Ink, RoundedCornerShape(14.dp)),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "朋友扫码或复制配方码，在设置「导入配方码」粘贴即可套用",
                        color = Ink.copy(alpha = 0.55f), fontSize = 12.sp,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        val uri = withContext(Dispatchers.IO) {
                            RecipeCodec.shareCard(
                                recipe.name, "$filmName · FRAMES RECIPE", code,
                            )?.let { saveBitmapToGallery(context, it, prefix = "RECIPE") }
                        }
                        if (uri != null) {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(Intent.EXTRA_TEXT, code)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            runCatching {
                                context.startActivity(
                                    Intent.createChooser(share, "分享配方卡")
                                )
                            }
                        } else {
                            message = "配方卡生成失败，再试一次"
                        }
                    }
                }) { Text("分享配方卡", color = ThemeState.current.accent, fontWeight = FontWeight.Black) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        clipboard.setText(AnnotatedString(code))
                        message = "配方码已复制"
                    }) { Text("复制配方码", color = Ink, fontWeight = FontWeight.Black) }
                    TextButton(onClick = { qrRecipe = null }) {
                        Text("关闭", color = Ink.copy(alpha = 0.6f))
                    }
                }
            },
        )
    }

    // ============ 我的胶卷（冲洗罐 + 最近照片 + 整卷长图） ============
    if (showRollSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var recent by remember { mutableStateOf<List<Pair<Uri, Bitmap>>>(emptyList()) }
        var exporting by remember { mutableStateOf(false) }
        var recapExporting by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            refreshDeveloping()
            recent = withContext(Dispatchers.IO) {
                val out = mutableListOf<Pair<Uri, Bitmap>>()
                runCatching {
                    val cursor = context.contentResolver.query(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        arrayOf(MediaStore.Images.Media._ID),
                        "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ? AND " +
                            "${MediaStore.Images.Media.DISPLAY_NAME} NOT LIKE ?",
                        arrayOf("%FilmCamera%", "ROLL_%"),
                        "${MediaStore.Images.Media.DATE_ADDED} DESC",
                    )
                    cursor?.use {
                        while (it.moveToNext() && out.size < 36) {
                            val uri = ContentUris.withAppendedId(
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, it.getLong(0)
                            )
                            val thumb = runCatching {
                                context.contentResolver.loadThumbnail(
                                    uri, android.util.Size(360, 360), null
                                )
                            }.getOrNull()
                            if (thumb != null) out += uri to thumb
                        }
                    }
                }
                out
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showRollSheet = false },
            sheetState = sheetState,
            containerColor = Cream,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .navigationBarsPadding()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("我的胶卷", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "MY ROLL · 第 $rollId 卷 · 还剩 $exposuresLeft 张",
                        color = Ink.copy(alpha = 0.45f), fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace, letterSpacing = 1.sp,
                    )
                }
                Spacer(Modifier.height(14.dp))
                // 冲洗罐区
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Ink)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (developingCount > 0) "冲洗罐 · $developingCount 张待揭晓"
                            else "冲洗罐是空的",
                            color = SprocketCream, fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                        )
                        Text(
                            when (developMode) {
                                DevelopMode.INSTANT -> "当前即时模式，拍完直接进相册"
                                DevelopMode.ROLL -> "整卷模式：拍满 36 张整卷揭晓"
                                DevelopMode.NEXT_DAY -> "次日模式：次日早上 9 点揭晓"
                            },
                            color = SprocketCream.copy(alpha = 0.7f), fontSize = 12.sp,
                        )
                    }
                    if (developingCount > 0) {
                        Text(
                            "立即冲洗",
                            color = OnAccent, fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(KodakYellow)
                                .clickable {
                                    showRollSheet = false
                                    revealAllDeveloping()
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .weight(1.2f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KodakYellow)
                            .border(2.dp, Ink, RoundedCornerShape(14.dp))
                            .clickable(enabled = !exporting && recent.isNotEmpty()) {
                                exporting = true
                                scope.launch {
                                    val uri = withContext(Dispatchers.IO) {
                                        // 0.7.0 按卷号严格切分：拍摄日志卷号+帧号+种子
                                        // 对相册照片；当前卷有帧用当前卷，否则最近一卷。
                                        // 无日志（0.7 前照片）退回最近 36 张近似。
                                        val bySeed = galleryUrisBySeed(context)
                                        val log = ShotLog.all(context)
                                            .filter { it.rollId > 0 && it.seed in bySeed }
                                        val useRoll = when {
                                            log.any { it.rollId == rollId } -> rollId
                                            log.isNotEmpty() ->
                                                log.maxOf { it.rollId }
                                            else -> 0
                                        }
                                        val strictUris = if (useRoll > 0) {
                                            log.filter { it.rollId == useRoll }
                                                .sortedBy { it.frameNo }
                                                .mapNotNull { bySeed[it.seed] }
                                        } else {
                                            emptyList()
                                        }
                                        val sourceUris = strictUris.ifEmpty {
                                            recent.reversed().map { it.first }
                                        }
                                        val frames = sourceUris.mapNotNull { u ->
                                            decodeImportedBitmap(context, u, maxSide = 720)
                                        }
                                        if (frames.isEmpty()) null else {
                                            val sheet = buildContactSheet(
                                                frames,
                                                "第 ${if (useRoll > 0) useRoll else rollId} 卷 · CONTACT SHEET",
                                            )
                                            saveBitmapToGallery(context, sheet, prefix = "ROLL")
                                        }
                                    }
                                    exporting = false
                                    if (uri != null) {
                                        message = "整卷长图已保存到相册"
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "image/jpeg"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        runCatching {
                                            context.startActivity(
                                                Intent.createChooser(share, "分享整卷长图")
                                            )
                                        }
                                    } else {
                                        message = "还没有照片可拼长图"
                                    }
                                }
                            }
                            .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.Share, contentDescription = null,
                            tint = OnAccent, modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (exporting) "正在拼长图…" else "整卷长图导出",
                            color = OnAccent, fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Ink.copy(alpha = 0.07f))
                            .border(1.5.dp, Ink.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                            .clickable {
                                showRollSheet = false
                                importPhotoLauncher.launch("image/*")
                            }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "导入照片编辑", color = Ink,
                            fontSize = 14.sp, fontWeight = FontWeight.Black,
                        )
                    }
                    Box(
                        Modifier
                            .weight(0.8f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Ink.copy(alpha = 0.07f))
                            .border(1.5.dp, Ink.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                            .clickable {
                                openGallery(context, lastPhotoUri) {
                                    message = "打不开相册，再试一次"
                                }
                            }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "系统相册", color = Ink,
                            fontSize = 14.sp, fontWeight = FontWeight.Black,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                // 0.6.0 月度 Recap：本月张数/最常用相机胶卷/精选帧拼贴海报
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Ink)
                        .clickable(enabled = !recapExporting) {
                            recapExporting = true
                            scope.launch {
                                val uri = withContext(Dispatchers.IO) {
                                    val cal = java.util.Calendar.getInstance()
                                    val monthStart = java.util.Calendar.getInstance()
                                        .apply {
                                            set(java.util.Calendar.DAY_OF_MONTH, 1)
                                            set(java.util.Calendar.HOUR_OF_DAY, 0)
                                            set(java.util.Calendar.MINUTE, 0)
                                            set(java.util.Calendar.SECOND, 0)
                                            set(java.util.Calendar.MILLISECOND, 0)
                                        }.timeInMillis / 1000
                                    val uris = mutableListOf<Uri>()
                                    runCatching {
                                        val cursor = context.contentResolver.query(
                                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                            arrayOf(MediaStore.Images.Media._ID),
                                            "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ? AND " +
                                                "${MediaStore.Images.Media.DISPLAY_NAME} NOT LIKE ? AND " +
                                                "${MediaStore.Images.Media.DISPLAY_NAME} NOT LIKE ? AND " +
                                                "${MediaStore.Images.Media.DISPLAY_NAME} NOT LIKE ? AND " +
                                                "${MediaStore.Images.Media.DATE_ADDED} >= ?",
                                            arrayOf(
                                                "%FilmCamera%", "ROLL_%", "RECAP_%",
                                                "RECIPE_%", monthStart.toString(),
                                            ),
                                            "${MediaStore.Images.Media.DATE_ADDED} ASC",
                                        )
                                        cursor?.use {
                                            while (it.moveToNext()) {
                                                uris += ContentUris.withAppendedId(
                                                    MediaStore.Images.Media
                                                        .EXTERNAL_CONTENT_URI,
                                                    it.getLong(0),
                                                )
                                            }
                                        }
                                    }
                                    // 0.7.0 Recap 按日志严格取本月帧（卷号/种子对相册），
                                    // 无日志匹配时退回按日期查询结果
                                    val monthLog = ShotLog.thisMonth(context)
                                    val bySeed = galleryUrisBySeed(context)
                                    val strictUris = monthLog
                                        .filter { it.seed in bySeed }
                                        .sortedWith(
                                            compareBy({ it.rollId }, { it.frameNo })
                                        )
                                        .mapNotNull { bySeed[it.seed] }
                                    val monthUris = strictUris.ifEmpty { uris }
                                    // 精选帧：均匀抽样最多 12 张
                                    val picks = if (monthUris.size <= 12) {
                                        monthUris
                                    } else {
                                        (0 until 12).map { i ->
                                            monthUris[i * monthUris.size / 12]
                                        }
                                    }
                                    val frames = picks.mapNotNull {
                                        decodeImportedBitmap(context, it, maxSide = 540)
                                    }
                                    val log = ShotLog.thisMonth(context)
                                    val topCam = log.groupingBy { it.cameraName }
                                        .eachCount().maxByOrNull { it.value }?.key
                                    val topFilm = log.groupingBy { it.filterName }
                                        .eachCount().maxByOrNull { it.value }?.key
                                    val rollCount = monthLog
                                        .map { it.rollId }.filter { it > 0 }
                                        .distinct().size
                                    val stats = mutableListOf(
                                        "本月拍了 ${monthUris.size} 张" +
                                            if (rollCount > 0) " · $rollCount 卷" else "",
                                    )
                                    if (topCam != null) stats += "最常用相机 · $topCam"
                                    if (topFilm != null) stats += "最常用胶卷 · $topFilm"
                                    if (log.isEmpty()) {
                                        stats += "相机/胶卷统计从 0.6.0 起记录"
                                    }
                                    val poster = buildRecapPoster(
                                        "${cal.get(java.util.Calendar.YEAR)}年" +
                                            "${cal.get(java.util.Calendar.MONTH) + 1}月 · RECAP",
                                        stats, frames,
                                    )
                                    saveBitmapToGallery(context, poster, prefix = "RECAP")
                                }
                                recapExporting = false
                                if (uri != null) {
                                    message = "月度 Recap 已保存到相册"
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "image/jpeg"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(share, "分享月度 Recap")
                                        )
                                    }
                                } else {
                                    message = "Recap 生成失败，再试一次"
                                }
                            }
                        }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (recapExporting) "正在拼 Recap…" else "月度 Recap 海报导出",
                        color = SprocketCream, fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                // 0.7.0 负片重印：最近 36 张负片，点开换印相/曝光/冷暖重印
                var negatives by remember {
                    mutableStateOf<List<Pair<NegativeEntry, Bitmap?>>>(emptyList())
                }
                LaunchedEffect(showRollSheet) {
                    negatives = withContext(Dispatchers.IO) {
                        NegativeStore.list(context).reversed().map { e ->
                            e to NegativeStore.thumb(context, e, 300)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "负片重印（最近 ${negatives.size} 张）",
                    color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black,
                )
                Text(
                    if (negatives.isEmpty()) {
                        "还没有负片。设置里开「存负片重印」后，拍的照片可换印相重印。"
                    } else {
                        "点一张负片，换相机 / 胶卷 / 印相 / 六轴整套重新出图，不用重拍。"
                    },
                    color = Ink.copy(alpha = 0.55f), fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
                if (negatives.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(negatives, key = { _, it -> it.first.id }) { _, pair ->
                            val (entry, thumb) = pair
                            Column(
                                modifier = Modifier
                                    .width(92.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Ink)
                                    .clickable {
                                        showRollSheet = false
                                        reprintEntry = entry
                                    }
                                    .padding(5.dp),
                            ) {
                                if (thumb != null) {
                                    Image(
                                        bitmap = thumb.asImageBitmap(),
                                        contentDescription = "负片，点开重印",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(6.dp)),
                                    )
                                } else {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Ink.copy(alpha = 0.2f)),
                                    )
                                }
                                Text(
                                    "第${entry.rollId}卷 ${entry.frameNo}A",
                                    color = KodakYellow, fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                                Text(
                                    entry.filterName, color = SprocketCream,
                                    fontSize = 10.sp, maxLines = 1,
                                )
                                Text(
                                    "重印 →", color = SprocketCream.copy(alpha = 0.75f),
                                    fontSize = 10.sp, fontWeight = FontWeight.Black,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "最近拍的（最新在前，长图按卷号严格拼）",
                    color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black,
                )
                Spacer(Modifier.height(10.dp))
                if (recent.isEmpty()) {
                    Text(
                        "还没有照片。拍完这一卷，再看。",
                        color = Ink.copy(alpha = 0.55f), fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                    // 接触印相网格：黑片基 + 齿孔
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ThemeState.current.filmBase)
                            .padding(8.dp),
                    ) {
                        recent.chunked(3).forEach { rowItems ->
                            SprocketRow(count = 12)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(vertical = 5.dp),
                            ) {
                                rowItems.forEach { (uri, thumb) ->
                                    Image(
                                        bitmap = thumb.asImageBitmap(),
                                        contentDescription = "照片，点开查看",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .clickable {
                                                openGallery(context, uri) {
                                                    message = "打不开这张照片"
                                                }
                                            },
                                    )
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        SprocketRow(count = 12)
                    }
                }
                Spacer(Modifier.height(26.dp))
            }
        }
    }


    // ============ 负片重印（0.8.0：换相机+胶卷+印相+六轴整套） ============
    reprintEntry?.let { entry ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var original by remember(entry.id) { mutableStateOf<Bitmap?>(null) }
        var reSignatureId by remember(entry.id) { mutableStateOf(entry.signatureId) }
        var reExposure by remember(entry.id) { mutableFloatStateOf(0f) } // EV -1..1
        var reWarmth by remember(entry.id) { mutableFloatStateOf(entry.warmth) }
        // 0.8.0 整套重印：初始值 = 拍摄时参数，可全换
        var reCameraId by remember(entry.id) { mutableStateOf(entry.cameraId) }
        var reFilterIndex by remember(entry.id) {
            mutableIntStateOf(
                allFilters.indexOfFirst { it.id == entry.filterId }.coerceAtLeast(0)
            )
        }
        var reStrength by remember(entry.id) { mutableFloatStateOf(entry.strength) }
        var reGrain by remember(entry.id) { mutableFloatStateOf(entry.grain) }
        var reHalation by remember(entry.id) { mutableFloatStateOf(entry.halation) }
        var reVignette by remember(entry.id) { mutableFloatStateOf(entry.vignette) }
        var reFade by remember(entry.id) { mutableFloatStateOf(entry.fade) }
        var reFeel by remember(entry.id) { mutableFloatStateOf(entry.feel) }
        var reLeak by remember(entry.id) { mutableStateOf(entry.lightLeak) }
        var reDate by remember(entry.id) { mutableStateOf(entry.dateStamp) }
        var reFrame by remember(entry.id) { mutableIntStateOf(entry.frameStyle) }
        var preview by remember(entry.id) { mutableStateOf<Bitmap?>(null) }
        var saving by remember(entry.id) { mutableStateOf(false) }
        LaunchedEffect(entry.id) {
            original = withContext(Dispatchers.IO) {
                NegativeStore.loadOriginal(context, entry)
            }
            if (original == null) {
                message = "这张负片读不出来了"
                reprintEntry = null
            }
        }
        val reFilter = allFilters.getOrElse(reFilterIndex) { FilmFilters.all[0] }
        val reCameraBase = CameraPersonalities.byId(reCameraId)
        val reCamera = reCameraBase.copy(
            fisheye = entry.fisheye || reCameraBase.fisheye,
        )
        fun renderReprint(source: Bitmap, maxSide: Int): Bitmap {
            val longest = maxOf(source.width, source.height)
            val input = if (longest > maxSide) {
                val sc = maxSide.toFloat() / longest
                Bitmap.createScaledBitmap(
                    source,
                    (source.width * sc).roundToInt().coerceAtLeast(1),
                    (source.height * sc).roundToInt().coerceAtLeast(1),
                    true,
                )
            } else {
                source
            }
            return FilterEngine.apply(
                context, input, reFilter,
                dateStamp = reDate,
                strength = reStrength,
                grainScale = reGrain,
                lightLeak = reLeak,
                frameStyle = reFrame,
                frameLabel = "${reFilter.name} · 第${entry.rollId}卷 ${entry.frameNo}/36 · 重印",
                seed = entry.seed,
                halationScale = reHalation,
                vignetteScale = reVignette,
                warmth = reWarmth,
                fade = reFade,
                camera = reCamera,
                starFilter = entry.star,
                dustScratches = entry.dust,
                prism = entry.prism,
                signature = SignatureColors.byId(reSignatureId),
                feelScale = reFeel,
                flashFired = entry.flashFired,
                blackMist = entry.blackMist,
                softFocus = entry.softFocus,
                polarizer = entry.polarizer,
                printExposureScale = Math.pow(2.0, reExposure.toDouble()).toFloat(),
                spectral = spectralOn,
            )
        }
        LaunchedEffect(
            original, reCameraId, reFilterIndex, reSignatureId, reExposure,
            reWarmth, reStrength, reGrain, reHalation, reVignette, reFade,
            reFeel, reLeak, reDate, reFrame,
        ) {
            val src = original ?: return@LaunchedEffect
            delay(140)
            preview = withContext(Dispatchers.Default) { renderReprint(src, 720) }
        }
        ModalBottomSheet(
            onDismissRequest = { reprintEntry = null },
            sheetState = sheetState,
            containerColor = Cream,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .navigationBarsPadding()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("负片重印", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "第${entry.rollId}卷 ${entry.frameNo}A · ${entry.cameraName} · ${entry.filterName}",
                        color = Ink.copy(alpha = 0.5f), fontSize = 12.sp,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .border(2.dp, Ink, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    val shown = preview ?: original
                    if (shown != null) {
                        Image(
                            bitmap = shown.asImageBitmap(),
                            contentDescription = "重印预览",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    if (preview == null) {
                        Text(
                            "显影中…", color = Color.White, fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("相机", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(CameraPersonalities.all) { _, cam ->
                        val selected = cam.id == reCameraId
                        Text(
                            cam.name,
                            color = if (selected) ThemeState.current.chipText else Ink,
                            fontSize = 13.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) ThemeState.current.chipBg
                                    else Ink.copy(alpha = 0.07f)
                                )
                                .clickable {
                                    reCameraId = cam.id
                                    reSignatureId = cam.signatureId
                                    cam.recommendedFilterId?.let { recId ->
                                        val idx = allFilters.indexOfFirst { it.id == recId }
                                        if (idx >= 0) {
                                            reFilterIndex = idx
                                            reStrength = allFilters[idx].defaultStrength
                                        }
                                    }
                                }
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("胶卷", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ThemeState.current.filmBase)
                        .padding(vertical = 5.dp),
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                        itemsIndexed(allFilters, key = { _, item -> item.id }) { index, item ->
                            FilmFrameCell(
                                filter = item,
                                selected = index == reFilterIndex,
                                favorite = item.id in favorites,
                                frameNumber = index + 1,
                                onClick = {
                                    reFilterIndex = index
                                    reStrength = item.defaultStrength
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("印相", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(SignatureColors.all) { _, sig ->
                        val selected = sig.id == reSignatureId
                        Text(
                            sig.name,
                            color = if (selected) ThemeState.current.chipText else Ink,
                            fontSize = 13.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) ThemeState.current.chipBg
                                    else Ink.copy(alpha = 0.07f)
                                )
                                .clickable { reSignatureId = sig.id }
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                RecipeSlider(
                    "印相曝光",
                    String.format(Locale.US, "%+.1f EV", reExposure),
                    reExposure, -1f..1f,
                ) { reExposure = it }
                RecipeSlider(
                    "冷暖 Warmth",
                    String.format(Locale.US, "%+d", (reWarmth * 100).roundToInt()),
                    reWarmth, -1f..1f,
                ) { reWarmth = it }
                RecipeSlider(
                    "滤镜强度", "${(reStrength * 100).roundToInt()}%",
                    reStrength, 0f..1f,
                ) { reStrength = it }
                RecipeSlider(
                    "颗粒强度", "${(reGrain * 100).roundToInt()}%",
                    reGrain, 0f..2f,
                ) { reGrain = it }
                RecipeSlider(
                    "光晕强度", "${(reHalation * 100).roundToInt()}%",
                    reHalation, 0f..2f,
                ) { reHalation = it }
                RecipeSlider(
                    "暗角强度", "${(reVignette * 100).roundToInt()}%",
                    reVignette, 0f..2f,
                ) { reVignette = it }
                RecipeSlider(
                    "褪色 Fade", "${(reFade * 100).roundToInt()}%",
                    reFade, 0f..1f,
                ) { reFade = it }
                RecipeSlider(
                    "感觉强度", "${(reFeel * 100).roundToInt()}%",
                    reFeel, 0f..1.5f,
                ) { reFeel = it }
                RecipeToggle("随机光漏", "边缘暖色漏光（同一种子）", reLeak) { reLeak = it }
                RecipeToggle("日期印", "右下角橙色日期", reDate) { reDate = it }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("无边框", "白边", "黑边").forEachIndexed { idx, label ->
                        val selected = reFrame == idx
                        Text(
                            label,
                            color = if (selected) ThemeState.current.chipText else Ink,
                            fontSize = 13.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) ThemeState.current.chipBg
                                    else Ink.copy(alpha = 0.07f)
                                )
                                .clickable { reFrame = idx }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(KodakYellow)
                        .border(2.dp, Ink, RoundedCornerShape(16.dp))
                        .clickable(enabled = !saving && original != null) {
                            saving = true
                            scope.launch {
                                val src = original
                                val uri = if (src == null) null else {
                                    withContext(Dispatchers.Default) {
                                        val out = renderReprint(src, 3000)
                                        saveBitmapToGallery(
                                            context, out, prefix = "REPRINT",
                                        )
                                    }
                                }
                                saving = false
                                if (uri != null) {
                                    lastPhotoUri = uri
                                    message = "重印已保存到相册 · ${reFilter.name}"
                                    reprintEntry = null
                                } else {
                                    message = "重印保存失败，再试一次"
                                }
                            }
                        }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (saving) "冲洗中…" else "保存重印（原图与负片保留）",
                        color = OnAccent, fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                Spacer(Modifier.height(26.dp))
            }
        }
    }

    // ============ 导入照片编辑（套相机+胶卷+印相+六轴，另存新照片） ============
    editSource?.let { source ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var editCameraId by remember(source) { mutableStateOf(cameraId) }
        var editFilterIndex by remember(source) { mutableIntStateOf(filterIndex) }
        var editSignatureId by remember(source) { mutableStateOf(signatureId) }
        var editStrength by remember(source) { mutableFloatStateOf(strength) }
        var editGrain by remember(source) { mutableFloatStateOf(grainScale) }
        var editHalation by remember(source) { mutableFloatStateOf(halationScale) }
        var editVignette by remember(source) { mutableFloatStateOf(vignetteScale) }
        var editWarmth by remember(source) { mutableFloatStateOf(warmth) }
        var editFade by remember(source) { mutableFloatStateOf(fade) }
        var editFeel by remember(source) { mutableFloatStateOf(feelScale) }
        var editFrame by remember(source) { mutableIntStateOf(frameStyle) }
        var editDate by remember(source) { mutableStateOf(dateStamp) }
        var editLeak by remember(source) { mutableStateOf(lightLeak) }
        var preview by remember(source) { mutableStateOf<Bitmap?>(null) }
        var saving by remember(source) { mutableStateOf(false) }
        val editCamera = CameraPersonalities.byId(editCameraId)
        val editFilter = allFilters.getOrElse(editFilterIndex) { filter }
        val previewSource = remember(source) {
            val longest = maxOf(source.width, source.height)
            if (longest > 720) {
                val sc = 720f / longest
                Bitmap.createScaledBitmap(
                    source,
                    (source.width * sc).roundToInt().coerceAtLeast(1),
                    (source.height * sc).roundToInt().coerceAtLeast(1),
                    true,
                )
            } else source
        }
        // 预览走与成片相同的 CPU 管线，参数变化防抖重渲染
        LaunchedEffect(
            editCameraId, editFilterIndex, editSignatureId, editStrength, editGrain,
            editHalation, editVignette, editWarmth, editFade, editFeel,
            editFrame, editDate, editLeak,
        ) {
            delay(140)
            preview = withContext(Dispatchers.Default) {
                FilterEngine.apply(
                    context, previewSource, editFilter,
                    dateStamp = editDate,
                    strength = editStrength,
                    grainScale = editGrain,
                    lightLeak = editLeak,
                    frameStyle = editFrame,
                    frameLabel = "${editFilter.name} · IMPORT",
                    seed = 2026,
                    halationScale = editHalation,
                    vignetteScale = editVignette,
                    warmth = editWarmth,
                    fade = editFade,
                    camera = editCamera.copy(fisheye = editCamera.fisheye || fisheyeOn),
                    starFilter = starOn,
                    dustScratches = dustOn,
                    prism = prismOn,
                    signature = SignatureColors.byId(editSignatureId),
                    feelScale = editFeel,
                    blackMist = blackMistOn,
                    softFocus = softFocusOn,
                    polarizer = polarizerOn,
                    spectral = spectralOn,
                )
            }
        }
        ModalBottomSheet(
            onDismissRequest = { editSource = null },
            sheetState = sheetState,
            containerColor = Cream,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .navigationBarsPadding()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("导入编辑", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "套一台相机 · 一卷胶卷 · 另存新照片",
                        color = Ink.copy(alpha = 0.5f), fontSize = 12.sp,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .border(2.dp, Ink, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    val shown = preview ?: source
                    Image(
                        bitmap = shown.asImageBitmap(),
                        contentDescription = "编辑预览",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (preview == null) {
                        Text(
                            "显影中…", color = Color.White, fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("相机", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(CameraPersonalities.all) { _, cam ->
                        val selected = cam.id == editCameraId
                        Text(
                            cam.name,
                            color = if (selected) ThemeState.current.chipText else Ink,
                            fontSize = 13.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) ThemeState.current.chipBg
                                    else Ink.copy(alpha = 0.07f)
                                )
                                .clickable {
                                    editCameraId = cam.id
                                    editSignatureId = cam.signatureId
                                    cam.recommendedFilterId?.let { recId ->
                                        val idx = allFilters.indexOfFirst { it.id == recId }
                                        if (idx >= 0) {
                                            editFilterIndex = idx
                                            editStrength = allFilters[idx].defaultStrength
                                        }
                                    }
                                }
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("胶卷", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ThemeState.current.filmBase)
                        .padding(vertical = 5.dp),
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                        itemsIndexed(allFilters, key = { _, item -> item.id }) { index, item ->
                            FilmFrameCell(
                                filter = item,
                                selected = index == editFilterIndex,
                                favorite = item.id in favorites,
                                frameNumber = index + 1,
                                onClick = {
                                    editFilterIndex = index
                                    editStrength = item.defaultStrength
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("印相", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(SignatureColors.all) { _, sig ->
                        val selected = sig.id == editSignatureId
                        Text(
                            sig.name,
                            color = if (selected) ThemeState.current.chipText else Ink,
                            fontSize = 13.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) ThemeState.current.chipBg
                                    else Ink.copy(alpha = 0.07f)
                                )
                                .clickable { editSignatureId = sig.id }
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                RecipeSlider(
                    "滤镜强度", "${(editStrength * 100).roundToInt()}%",
                    editStrength, 0f..1f,
                ) { editStrength = it }
                RecipeSlider(
                    "颗粒强度", "${(editGrain * 100).roundToInt()}%",
                    editGrain, 0f..2f,
                ) { editGrain = it }
                RecipeSlider(
                    "光晕强度", "${(editHalation * 100).roundToInt()}%",
                    editHalation, 0f..2f,
                ) { editHalation = it }
                RecipeSlider(
                    "暗角强度", "${(editVignette * 100).roundToInt()}%",
                    editVignette, 0f..2f,
                ) { editVignette = it }
                RecipeSlider(
                    "冷暖 Warmth",
                    String.format(Locale.US, "%+d", (editWarmth * 100).roundToInt()),
                    editWarmth, -1f..1f,
                ) { editWarmth = it }
                RecipeSlider(
                    "褪色 Fade", "${(editFade * 100).roundToInt()}%",
                    editFade, 0f..1f,
                ) { editFade = it }
                RecipeSlider(
                    "感觉强度", "${(editFeel * 100).roundToInt()}%",
                    editFeel, 0f..1.5f,
                ) { editFeel = it }
                RecipeToggle("随机光漏", "边缘暖色漏光", editLeak) { editLeak = it }
                RecipeToggle("日期印", "右下角橙色日期", editDate) { editDate = it }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("无边框", "白边", "黑边").forEachIndexed { idx, label ->
                        val selected = editFrame == idx
                        Text(
                            label,
                            color = if (selected) ThemeState.current.chipText else Ink,
                            fontSize = 13.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (selected) ThemeState.current.chipBg
                                    else Ink.copy(alpha = 0.07f)
                                )
                                .clickable { editFrame = idx }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(KodakYellow)
                        .border(2.dp, Ink, RoundedCornerShape(16.dp))
                        .clickable(enabled = !saving) {
                            saving = true
                            scope.launch {
                                val uri = withContext(Dispatchers.Default) {
                                    val out = FilterEngine.apply(
                                        context, source, editFilter,
                                        dateStamp = editDate,
                                        strength = editStrength,
                                        grainScale = editGrain,
                                        lightLeak = editLeak,
                                        frameStyle = editFrame,
                                        frameLabel = "${editFilter.name} · IMPORT",
                                        seed = Random.nextInt(1000, 10000),
                                        halationScale = editHalation,
                                        vignetteScale = editVignette,
                                        warmth = editWarmth,
                                        fade = editFade,
                                        camera = editCamera.copy(
                                            fisheye = editCamera.fisheye || fisheyeOn
                                        ),
                                        starFilter = starOn,
                                        dustScratches = dustOn,
                                        prism = prismOn,
                                        signature = SignatureColors.byId(editSignatureId),
                                        feelScale = editFeel,
                                        blackMist = blackMistOn,
                                        softFocus = softFocusOn,
                                        polarizer = polarizerOn,
                                        spectral = spectralOn,
                                    )
                                    saveBitmapToGallery(context, out, prefix = "EDIT")
                                }
                                saving = false
                                if (uri != null) {
                                    lastPhotoUri = uri
                                    message = "已保存为新照片 · ${editFilter.name}"
                                    editSource = null
                                } else {
                                    message = "保存失败，再试一次"
                                }
                            }
                        }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (saving) "冲洗中…" else "保存为新照片（不覆盖原图）",
                        color = OnAccent, fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                Spacer(Modifier.height(26.dp))
            }
        }
    }

    // ============ 显影揭晓：逐张从黑里浮现 ============
    if (revealThumbs.isNotEmpty()) {
        var shown by remember(revealThumbs) { mutableIntStateOf(0) }
        LaunchedEffect(revealThumbs) {
            shown = 0
            while (shown < revealThumbs.size) {
                delay(380)
                shown++
            }
        }
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { revealThumbs = emptyList() },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
            ),
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0A0A))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(20.dp),
            ) {
                Text(
                    "冲洗完成", color = KodakYellow,
                    fontSize = 28.sp, fontWeight = FontWeight.Black,
                )
                Text(
                    "${revealThumbs.size} 张 · 已移入相册 Pictures/FilmCamera",
                    color = SprocketCream.copy(alpha = 0.75f), fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                )
                Spacer(Modifier.height(16.dp))
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    revealThumbs.chunked(3).forEachIndexed { rowIdx, rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 8.dp),
                        ) {
                            rowItems.forEachIndexed { colIdx, bmp ->
                                val index = rowIdx * 3 + colIdx
                                val alpha by animateFloatAsState(
                                    targetValue = if (index < shown) 1f else 0.06f,
                                    animationSpec = tween(900),
                                    label = "developAlpha",
                                )
                                val scale by animateFloatAsState(
                                    targetValue = if (index < shown) 1f else 0.94f,
                                    animationSpec = tween(900),
                                    label = "developScale",
                                )
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "冲洗完成的照片",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.8f)
                                        .graphicsLayer(
                                            alpha = alpha,
                                            scaleX = scale, scaleY = scale,
                                        )
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(
                                            1.5.dp,
                                            SprocketCream.copy(alpha = 0.35f),
                                            RoundedCornerShape(8.dp),
                                        ),
                                )
                            }
                            repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(KodakYellow)
                        .clickable { revealThumbs = emptyList() }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "收好这一卷", color = OnAccent,
                        fontSize = 16.sp, fontWeight = FontWeight.Black,
                    )
                }
            }
        }
    }

    // ============ 删除自定义 LUT 确认 ============
    deleteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除这款自定义 LUT？") },
            text = { Text("「${item.name}」会从胶卷库移除，本机文件一并删除，不能恢复。") },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    deleteCustomFilter(item)
                }) { Text("删除", color = Color(0xFFE2001A)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("取消") }
            },
        )
    }

    // ============ 胶卷信息卡（长按胶卷罐） ============
    infoFilter?.let { item ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val style = brandStyle(item)
        val (sceneText, exposureText) = filmAdvice(item)
        ModalBottomSheet(
            onDismissRequest = { infoFilter = null },
            sheetState = sheetState,
            containerColor = Cream,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(style.gradient))
                        .border(2.dp, Ink, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.name, color = style.text,
                            fontSize = 21.sp, fontWeight = FontWeight.Black,
                        )
                        Text(
                            "${categoryLabel(item.englishName)} · ${item.englishName} · 35MM",
                            color = style.text.copy(alpha = 0.85f),
                            fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                        )
                        Spacer(Modifier.height(10.dp))
                        RecipeBar("颗粒 GRAIN", item.grain, style.text)
                        Spacer(Modifier.height(6.dp))
                        RecipeBar("光晕 HALATION", item.halation, style.text)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "ISO", color = style.text.copy(alpha = 0.85f),
                            fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            isoOf(item), color = style.text,
                            fontSize = 42.sp, fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
                // 样张大图：套当前胶卷效果，长按看原图
                val largeThumb = rememberSampleThumb(item, large = true)
                var showOriginal by remember(item.id) { mutableStateOf(false) }
                val originalThumb = remember(item.id) {
                    SampleThumbs.original(context, large = true)
                }
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(style.gradient))
                        .border(2.dp, Ink, RoundedCornerShape(14.dp))
                        .pointerInput(item.id) {
                            detectTapGestures(onPress = {
                                showOriginal = true
                                tryAwaitRelease()
                                showOriginal = false
                            })
                        },
                ) {
                    val shown = if (showOriginal) originalThumb else largeThumb
                    if (shown != null) {
                        Image(
                            bitmap = shown.asImageBitmap(),
                            contentDescription = "${item.name} 样张效果，长按看原图",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Text(
                        if (showOriginal) "原图 ORIGINAL" else "样张 · 长按看原图",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("适合场景", color = Ink.copy(alpha = 0.5f), fontSize = 11.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
                Text(sceneText, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp))
                Spacer(Modifier.height(12.dp))
                Text("曝光建议", color = Ink.copy(alpha = 0.5f), fontSize = 11.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
                Text(exposureText, color = Ink, fontSize = 15.sp, modifier = Modifier.padding(top = 3.dp))
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val idx = allFilters.indexOf(item)
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ThemeState.current.chipBg)
                            .clickable {
                                selectFilter(idx, center = true)
                                infoFilter = null
                                showLibrary = false
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("装上这一卷", color = ThemeState.current.chipText, fontSize = 15.sp, fontWeight = FontWeight.Black)
                    }
                    val fav = item.id in favorites
                    Box(
                        Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (fav) HeartRed else Ink.copy(alpha = 0.07f))
                            .border(2.dp, Ink, RoundedCornerShape(14.dp))
                            .clickable {
                                favorites = if (fav) favorites - item.id else favorites + item.id
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "收藏这卷",
                            tint = if (fav) Color.White else Ink,
                        )
                    }
                    if (item.englishName == "CUSTOM") {
                        Box(
                            Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFE2001A).copy(alpha = 0.12f))
                                .border(2.dp, Color(0xFFE2001A), RoundedCornerShape(14.dp))
                                .clickable { deleteTarget = item },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "删除自定义 LUT",
                                tint = Color(0xFFE2001A),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(26.dp))
            }
        }
    }
}

/** 取景手势：点按对焦 / 长按看原图 / 横滑换胶卷 / 双指变焦，互不打架 */
private suspend fun PointerInputScope.filmGestures(
    onTap: (Offset) -> Unit,
    onSwipe: (Int) -> Unit,
    onPinch: (Float) -> Unit,
    onCompare: (Boolean) -> Unit,
) {
    awaitPointerEventScope {
        while (true) {
            val down = awaitFirstDown(requireUnconsumed = false)
            val start = down.position
            val downTime = down.uptimeMillis
            var mode = 0 // 0 未定 1 长按对比 2 已横滑 3 双指变焦
            var maxMove = 0f
            var lastPinchDist = 0f
            var stillMs = 0L
            var finished = false
            while (!finished) {
                val event = withTimeoutOrNull(50) { awaitPointerEvent() }
                if (event == null) {
                    stillMs += 50
                    if (mode == 0 && stillMs >= 380 && maxMove < 36f) {
                        mode = 1
                        onCompare(true)
                    }
                    continue
                }
                val pressed = event.changes.filter { it.pressed }
                when {
                    pressed.size >= 2 -> {
                        if (mode == 1) onCompare(false)
                        mode = 3
                        val dist = (pressed[0].position - pressed[1].position).getDistance()
                        if (lastPinchDist > 0f && dist > 0f) onPinch(dist / lastPinchDist)
                        lastPinchDist = dist
                        event.changes.forEach { it.consume() }
                    }
                    pressed.size == 1 -> {
                        val pos = pressed[0].position
                        val dx = pos.x - start.x
                        val dy = pos.y - start.y
                        maxMove = maxOf(maxMove, (pos - start).getDistance())
                        if (mode == 0 && abs(dx) > 130f && abs(dx) > abs(dy) * 1.6f) {
                            mode = 2
                            onSwipe(if (dx < 0) 1 else -1)
                        }
                        if (pressed[0].positionChange() != Offset.Zero) {
                            pressed[0].consume()
                        }
                    }
                    else -> {
                        finished = true
                        val change = event.changes.firstOrNull()
                        val totalTime = (change?.uptimeMillis ?: downTime) - downTime
                        val endPos = change?.position ?: start
                        when (mode) {
                            1 -> onCompare(false)
                            0 -> if (totalTime < 380 && (endPos - start).getDistance() < 48f) {
                                onTap(start)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassButton(active: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
                if (active) ShutterOrange.copy(alpha = 0.85f)
                else Color.Black.copy(alpha = 0.32f)
            )
            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun CabinIconButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Ink.copy(alpha = 0.07f))
            .border(1.5.dp, Ink.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** 齿孔排：135 胶片上下两排 sprocket holes */
@Composable
private fun SprocketRow(count: Int = 4) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        repeat(count) {
            Box(
                Modifier
                    .size(width = 11.dp, height = 7.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(SprocketCream.copy(alpha = 0.92f))
            )
        }
    }
}

/**
 * 一格 135 胶片帧：黑片基 + 双排齿孔 + 黄色边字（edge printing）+
 * 品牌色画面区。选中帧放大抬起、金边亮起，其余略暗略小。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FilmFrameCell(
    filter: FilmFilter,
    selected: Boolean,
    favorite: Boolean,
    frameNumber: Int,
    width: androidx.compose.ui.unit.Dp = 96.dp,
    caption: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val style = brandStyle(filter)
    val scale by animateFloatAsState(if (selected) 1.09f else 0.94f, label = "frameScale")
    val lift by animateFloatAsState(if (selected) -7f else 0f, label = "frameLift")
    val dim by animateFloatAsState(if (selected) 1f else 0.72f, label = "frameDim")
    Column(
        modifier = Modifier
            .width(width)
            .graphicsLayer(
                scaleX = scale, scaleY = scale,
                translationY = lift, alpha = dim,
            )
            .background(ThemeState.current.filmBase)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 4.dp, vertical = 3.dp),
    ) {
        SprocketRow()
        // 顶部边字：品牌 + 帧号
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                style.brand,
                color = ThemeState.current.edge.copy(alpha = 0.9f),
                fontSize = 7.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                maxLines = 1,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${frameNumber}A",
                color = ThemeState.current.edgeAccent,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
            )
        }
        // 画面区：样张套该胶卷 LUT 的真实效果（生成前品牌色占位）
        val thumb = rememberSampleThumb(filter)
        Box(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Brush.verticalGradient(style.gradient))
                .border(
                    width = if (selected) 2.5.dp else 1.5.dp,
                    color = if (selected) ThemeState.current.accent
                    else style.gradient.first().copy(alpha = 0.85f),
                    shape = RoundedCornerShape(3.dp),
                )
        ) {
            if (thumb != null) {
                Image(
                    bitmap = thumb.asImageBitmap(),
                    contentDescription = "${filter.name} 样张效果",
                    contentScale = ContentScale.Crop,
                    colorFilter = if (ThemeState.current.grayscaleUnselected && !selected) {
                        ColorFilter.colorMatrix(
                            ColorMatrix().apply { setToSaturation(0f) }
                        )
                    } else null,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            // 品牌色角标
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .size(width = 22.dp, height = 7.dp)
                    .background(style.gradient.first())
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    seriesOf(filter).uppercase(Locale.US),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    isoOf(filter),
                    color = Color.White,
                    fontSize = 17.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                )
            }
            if (favorite) {
                Icon(
                    Icons.Filled.Favorite,
                    contentDescription = "已收藏",
                    tint = HeartRed,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(14.dp),
                )
            }
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(ThemeState.current.accent)
                        .border(1.5.dp, Ink, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✓", color = OnAccent, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        // 底部边字：系列缩写 + ISO + 分类
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${seriesOf(filter).uppercase(Locale.US)} ${isoOf(filter)}",
                color = ThemeState.current.edge.copy(alpha = 0.85f),
                fontSize = 7.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                categoryLabel(filter.englishName),
                color = ThemeState.current.edgeAccent.copy(alpha = 0.9f),
                fontSize = 7.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
            )
        }
        SprocketRow()
        if (caption) {
            Text(
                filter.name,
                color = if (selected) ThemeState.current.edge else SprocketCream.copy(alpha = 0.85f),
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Black else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp, start = 3.dp, end = 3.dp),
            )
        }
    }
}

@Composable
private fun FocusBox(point: Offset, stamp: Long) {
    val scale = remember { Animatable(1.35f) }
    LaunchedEffect(stamp) {
        scale.snapTo(1.35f)
        scale.animateTo(1f, tween(220))
    }
    val density = LocalDensity.current
    val sizePx = with(density) { 76.dp.toPx() }
    Box(
        Modifier
            .offset {
                IntOffset(
                    (point.x - sizePx / 2).roundToInt(),
                    (point.y - sizePx / 2).roundToInt(),
                )
            }
            .size(76.dp)
            .graphicsLayer(scaleX = scale.value, scaleY = scale.value)
            .border(2.5.dp, KodakYellow, RoundedCornerShape(10.dp)),
    ) {
        Box(
            Modifier
                .align(Alignment.Center)
                .size(6.dp)
                .clip(CircleShape)
                .background(KodakYellow)
        )
    }
}

@Composable
private fun AspectFrame(viewSize: IntSize, aspect: Aspect) {
    val ratio = aspect.longShort ?: return
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // 竖屏取景：画幅宽高比取倒数（3:2 → 2:3）
        val target = if (w <= h) 1f / ratio else ratio
        var fw = w
        var fh = w / target
        if (fh > h) {
            fh = h
            fw = h * target
        }
        val left = (w - fw) / 2f
        val top = (h - fh) / 2f
        val dim = Color.Black.copy(alpha = 0.45f)
        drawRect(dim, Offset(0f, 0f), androidx.compose.ui.geometry.Size(w, top))
        drawRect(dim, Offset(0f, top + fh), androidx.compose.ui.geometry.Size(w, h - top - fh))
        drawRect(dim, Offset(0f, top), androidx.compose.ui.geometry.Size(left, fh))
        drawRect(dim, Offset(left + fw, top), androidx.compose.ui.geometry.Size(w - left - fw, fh))
        drawRect(
            color = Color.White.copy(alpha = 0.9f),
            topLeft = Offset(left, top),
            size = androidx.compose.ui.geometry.Size(fw, fh),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f),
        )
    }
}

/** 主题迷你预览卡：取景区 + 控制舱 + 迷你胶片条 */
@Composable
private fun ThemePreviewCard(
    theme: FramesTheme,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(theme.cabin)
            .border(
                width = if (selected) 3.dp else 1.5.dp,
                color = if (selected) theme.accent else theme.ink.copy(alpha = 0.25f),
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        // 迷你取景
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF2E5E8C), Color(0xFFFF9A3D))
                    )
                )
        ) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(theme.badgeBg)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    "一卷", color = theme.badgeText,
                    fontSize = 8.sp, fontWeight = FontWeight.Black,
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        // 迷你胶片条
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(5.dp))
                .background(theme.filmBase)
                .padding(vertical = 4.dp, horizontal = 6.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                repeat(7) {
                    Box(
                        Modifier
                            .size(width = 9.dp, height = 5.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(SprocketCream)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    Color(0xFFFFC400), Color(0xFF00A651),
                    Color(0xFF3A3A3A), Color(0xFFE2001A),
                ).forEachIndexed { i, c ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(20.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (theme.grayscaleUnselected && i != 0) {
                                    Color(0xFF9A9A9A)
                                } else c
                            )
                            .border(
                                if (i == 0) 2.dp else 0.5.dp,
                                if (i == 0) theme.accent else Color.White.copy(alpha = 0.3f),
                                RoundedCornerShape(3.dp),
                            )
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "15A · GOLD 200",
                color = theme.edge, fontSize = 7.sp,
                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                theme.label, color = theme.ink,
                fontSize = 13.sp, fontWeight = FontWeight.Black,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(theme.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✓", color = theme.onAccent, fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }
            Box(
                Modifier
                    .padding(start = 6.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(theme.shutter))
                    .border(2.dp, theme.shutterRing, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                theme.shutterDot?.let { dot ->
                    Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
                }
            }
        }
    }
}

@Composable
private fun RecipeBar(label: String, value: Float, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            label, color = color.copy(alpha = 0.85f), fontSize = 10.sp,
            fontFamily = FontFamily.Monospace, modifier = Modifier.width(96.dp),
        )
        Box(
            Modifier
                .width(110.dp)
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(color.copy(alpha = 0.3f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(value.coerceIn(0f, 1f))
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun RecipeSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.weight(1f))
        Text(
            valueText, color = ShutterOrange, fontSize = 14.sp,
            fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace,
        )
    }
    Slider(
        value = value,
        onValueChange = onChange,
        valueRange = range,
        colors = SliderDefaults.colors(
            thumbColor = Ink,
            activeTrackColor = ShutterOrange,
            inactiveTrackColor = Ink.copy(alpha = 0.15f),
        ),
    )
}

@Composable
private fun RecipeToggle(
    label: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
            Text(subtitle, color = Ink.copy(alpha = 0.55f), fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = KodakYellow,
                checkedTrackColor = Ink,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Ink.copy(alpha = 0.2f),
            ),
        )
    }
}

@Composable
private fun GrainOverlay(filter: FilmFilter, grainScale: Float) {
    val points = remember(filter.id) {
        val random = Random(filter.id.hashCode())
        List(520) { Offset(random.nextFloat(), random.nextFloat()) to random.nextBoolean() }
    }
    Canvas(Modifier.fillMaxSize()) {
        points.forEach { (point, light) ->
            drawCircle(
                color = if (light) {
                    Color.White.copy(alpha = filter.grain * grainScale * 0.16f)
                } else {
                    Color.Black.copy(alpha = filter.grain * grainScale * 0.16f)
                },
                radius = 1.3f,
                center = Offset(point.x * size.width, point.y * size.height),
            )
        }
    }
}

@Composable
private fun ShutterButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, label = "shutterScale")
    val theme = ThemeState.current
    Box(
        modifier = Modifier
            .size(86.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(CircleShape)
            .background(theme.shutterRing)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(3.dp, Color.White, CircleShape)
                .padding(4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Brush.linearGradient(theme.shutter)),
                contentAlignment = Alignment.Center,
            ) {
                theme.shutterDot?.let { dot ->
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(dot)
                    )
                }
            }
        }
    }
}

/** 半格双联：两拍左右拼贴 + 黑边齿孔 */
private fun combineHalfFrame(left: Bitmap, right: Bitmap): Bitmap {
    val h = minOf(left.height, right.height)
    val halfW = (h * 0.72f).toInt().coerceAtLeast(1)
    fun cropHalf(bmp: Bitmap): Bitmap {
        val scaled = Bitmap.createScaledBitmap(
            bmp, (bmp.width.toFloat() * h / bmp.height).toInt().coerceAtLeast(1), h, true
        )
        val x = ((scaled.width - halfW) / 2).coerceIn(0, maxOf(0, scaled.width - halfW))
        return Bitmap.createBitmap(scaled, x, 0, minOf(halfW, scaled.width), h)
    }
    val l = cropHalf(left)
    val r = cropHalf(right)
    val border = (h * 0.045f).toInt().coerceAtLeast(8)
    val sprocketBand = (h * 0.07f).toInt().coerceAtLeast(12)
    val out = Bitmap.createBitmap(
        halfW * 2 + border * 3, h + sprocketBand * 2, Bitmap.Config.ARGB_8888
    )
    val canvas = android.graphics.Canvas(out)
    canvas.drawColor(android.graphics.Color.BLACK)
    canvas.drawBitmap(l, border.toFloat(), sprocketBand.toFloat(), null)
    canvas.drawBitmap(r, (border * 2 + halfW).toFloat(), sprocketBand.toFloat(), null)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 246, 227)
    }
    val holeW = halfW / 6f
    for (bandY in listOf(sprocketBand * 0.28f, out.height - sprocketBand * 0.72f)) {
        var x = border.toFloat()
        while (x < out.width - border - holeW * 0.6f) {
            canvas.drawRoundRect(
                x, bandY, x + holeW * 0.55f, bandY + sprocketBand * 0.42f,
                4f, 4f, paint,
            )
            x += holeW
        }
    }
    return out
}

private fun cropToAspect(bitmap: Bitmap, aspect: Aspect): Bitmap {
    val ratio = aspect.longShort ?: return bitmap
    val w = bitmap.width
    val h = bitmap.height
    val target = if (w <= h) 1f / ratio else ratio
    val current = w.toFloat() / h
    if (abs(current - target) < 0.01f) return bitmap
    return if (current > target) {
        val newW = (h * target).roundToInt().coerceIn(1, w)
        Bitmap.createBitmap(bitmap, (w - newW) / 2, 0, newW, h)
    } else {
        val newH = (w / target).roundToInt().coerceIn(1, h)
        Bitmap.createBitmap(bitmap, 0, (h - newH) / 2, w, newH)
    }
}

private fun openGallery(context: Context, uri: Uri?, onError: () -> Unit) {
    val intents = mutableListOf<Intent>()
    if (uri != null) {
        intents += Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "image/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
    intents += Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
    }
    intents += Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
    for (intent in intents) {
        if (runCatching { context.startActivity(intent) }.isSuccess) return
    }
    onError()
}

private fun imageProxyToBitmap(image: ImageProxy, mirror: Boolean): Bitmap {
    val buffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        ?: throw IllegalStateException("decode failed")
    val matrix = Matrix()
    if (mirror) matrix.postScale(-1f, 1f)
    matrix.postRotate(image.imageInfo.rotationDegrees.toFloat())
    return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
}

/** 相册里 FilmCamera 照片按瑕疵种子索引（文件名 _s<seed>.jpg，0.7 严格分卷用） */
private fun galleryUrisBySeed(context: Context): Map<Int, Uri> {
    val out = mutableMapOf<Int, Uri>()
    runCatching {
        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
            ),
            "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?",
            arrayOf("%FilmCamera%"),
            "${MediaStore.Images.Media.DATE_ADDED} ASC",
        )
        cursor?.use {
            val idIdx = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameIdx = it.getColumnIndexOrThrow(
                MediaStore.Images.Media.DISPLAY_NAME
            )
            while (it.moveToNext()) {
                val name = it.getString(nameIdx) ?: continue
                if (name.startsWith("ROLL_") || name.startsWith("RECAP_") ||
                    name.startsWith("RECIPE_") || name.startsWith("EDIT_")
                ) continue
                val seed = Regex("_s(\\d+)\\.jpg$").find(name)
                    ?.groupValues?.get(1)?.toIntOrNull() ?: continue
                out[seed] = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    it.getLong(idIdx),
                )
            }
        }
    }
    return out
}

private fun saveToGallery(context: Context, bitmap: Bitmap, seed: Int = 0): Uri? {
    val name = "FILM_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) +
        if (seed != 0) "_s$seed.jpg" else ".jpg"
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
