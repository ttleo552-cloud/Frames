package com.yamamoto.filmcamera.ui

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.yamamoto.filmcamera.filter.FilmFilter
import com.yamamoto.filmcamera.filter.FilmFilters
import com.yamamoto.filmcamera.filter.FilmLut
import com.yamamoto.filmcamera.filter.FilmShader
import com.yamamoto.filmcamera.filter.FilterEngine
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.random.Random

private val Cream = Color(0xFFF3EAD8)
private val Orange = Color(0xFFE86A2C)
private val Ink = Color(0xFF111110)

@Composable
fun FilmCameraScreen() {
    val context = LocalContext.current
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
            .statusBarsPadding()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = Orange, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(20.dp))
        Text("一卷需要相机权限", color = Cream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(
            "照片只会保存在你的相册里，不会上传到任何地方。",
            color = Cream.copy(alpha = 0.65f),
            fontSize = 14.sp,
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRequest) { Text("允许使用相机") }
    }
}

@Composable
private fun CameraContent() {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val haptics = LocalHapticFeedback.current

    var filterIndex by remember { mutableIntStateOf(0) }
    val filter = FilmFilters.all[filterIndex]
    var category by remember { mutableStateOf("全部") }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var lastPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var exposuresLeft by remember { mutableIntStateOf(36) }
    var message by remember { mutableStateOf<String?>(null) }
    var shutterFlash by remember { mutableStateOf(false) }
    val flashAlpha by animateFloatAsState(
        targetValue = if (shutterFlash) 0.85f else 0f,
        label = "shutterFlash",
    )

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            // TextureView 模式才能让 AGSL LUT 着色器作用在预览上
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) { onDispose { cameraExecutor.shutdown() } }

    LaunchedEffect(lensFacing, flashMode) {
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
                provider.bindToLifecycle(activity, selector, preview, capture)
                imageCapture = capture
            } catch (e: Exception) {
                message = "相机启动失败，换个镜头试试"
            }
        }, ContextCompat.getMainExecutor(context))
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

    fun takePhoto() {
        val capture = imageCapture ?: return
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        shutterFlash = true
        val currentFilter = filter
        val isFront = lensFacing == CameraSelector.LENS_FACING_FRONT
        capture.takePicture(
            cameraExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val bitmap = imageProxyToBitmap(image, mirror = isFront)
                        // 先把原图缩略图立刻显示到左下角，滤镜处理完再换成成片
                        val quickThumb = Bitmap.createScaledBitmap(
                            bitmap,
                            240,
                            (240f * bitmap.height / bitmap.width).toInt().coerceAtLeast(1),
                            true,
                        )
                        Handler(Looper.getMainLooper()).post { lastPhoto = quickThumb }
                        val filtered = FilterEngine.apply(context, bitmap, currentFilter)
                        val saved = saveToGallery(context, filtered)
                        val thumb = Bitmap.createScaledBitmap(
                            filtered,
                            240,
                            (240f * filtered.height / filtered.width).toInt().coerceAtLeast(1),
                            true,
                        )
                        Handler(Looper.getMainLooper()).post {
                            lastPhoto = thumb
                            exposuresLeft = if (exposuresLeft <= 1) 36 else exposuresLeft - 1
                            message = if (saved) {
                                "已保存到相册 · ${currentFilter.name}"
                            } else {
                                "保存失败，再拍一张试试"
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("一卷", color = Cream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "FRAMES",
                    color = Cream.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    letterSpacing = 3.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = {
                    flashMode = when (flashMode) {
                        ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_ON
                        ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_AUTO
                        else -> ImageCapture.FLASH_MODE_OFF
                    }
                },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f)),
            ) {
                Icon(
                    imageVector = when (flashMode) {
                        ImageCapture.FLASH_MODE_ON -> Icons.Filled.FlashOn
                        ImageCapture.FLASH_MODE_AUTO -> Icons.Filled.FlashAuto
                        else -> Icons.Filled.FlashOff
                    },
                    contentDescription = "闪光灯",
                    tint = if (flashMode == ImageCapture.FLASH_MODE_OFF) Cream.copy(alpha = 0.6f) else Orange,
                )
            }
        }

        // Viewfinder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                .background(Color.Black),
        ) {
            // 预览与成片同一套 LUT 管线：API 33+ 用 AGSL 着色器实时查表，
            // 低版本退回色罩近似，成片始终走完整 LUT。
            var viewSize by remember { mutableStateOf(IntSize.Zero) }
            val lut = remember(filter.id) {
                filter.lutAsset?.let { FilmLut.load(context, it) }
            }
            val filmEffect = remember(filter.id, viewSize) {
                if (Build.VERSION.SDK_INT >= 33 && lut != null && viewSize != IntSize.Zero) {
                    runCatching {
                        val shader = RuntimeShader(FilmShader.AGSL)
                        shader.setInputShader(
                            "lut",
                            BitmapShader(
                                lut.toStripBitmap(),
                                Shader.TileMode.CLAMP,
                                Shader.TileMode.CLAMP,
                            ),
                        )
                        shader.setFloatUniform(
                            "resolution",
                            viewSize.width.toFloat(),
                            viewSize.height.toFloat(),
                        )
                        shader.setFloatUniform("grainAmount", filter.grain)
                        shader.setFloatUniform("vignetteAmount", filter.vignette)
                        shader.setFloatUniform("halationAmount", filter.halation)
                        RenderEffect.createRuntimeShaderEffect(shader, "content")
                            .asComposeRenderEffect()
                    }.getOrNull()
                } else {
                    null
                }
            }
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { viewSize = it }
                    .graphicsLayer { renderEffect = filmEffect },
            )
            if (filmEffect == null) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(filter.tint.copy(alpha = filter.tintAlpha))
                )
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = filter.vignette * 0.55f)),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.maxDimension * 0.72f,
                        )
                    )
                }
                GrainOverlay(filter = filter)
            }

            Text(
                text = filter.englishName,
                color = Cream,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.38f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
            Text(
                text = "$exposuresLeft / 36",
                color = Cream.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.38f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
            Text(
                text = SimpleDateFormat("''yy MM dd", Locale.US).format(Date()),
                color = Orange,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
            )
            if (flashAlpha > 0f) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = flashAlpha))
                )
            }
        }

        AnimatedVisibility(visible = message != null) {
            Text(
                text = message ?: "",
                color = Orange,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
            )
        }

        // 分类：全部 / 彩负 / 反转 / 黑白（对应社区 LUT 的原始分类）
        val categories = listOf(
            "全部" to null,
            "彩负" to "COLOR NEGATIVE",
            "反转" to "COLOR SLIDE",
            "黑白" to "BLACK AND WHITE",
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            categories.forEach { (label, _) ->
                val selected = category == label
                Text(
                    text = label,
                    color = if (selected) Ink else Cream.copy(alpha = 0.65f),
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) Orange else Color.White.copy(alpha = 0.08f))
                        .clickable { category = label }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = filter.name,
                color = Cream.copy(alpha = 0.85f),
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        // Film strip filter picker
        val visibleFilters = FilmFilters.all.withIndex().filter { (_, item) ->
            val cat = categories.firstOrNull { it.first == category }?.second
            cat == null || item.englishName == cat
        }
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(visibleFilters) { _, indexed ->
                val (index, item) = indexed
                FilmFrame(
                    filter = item,
                    selected = index == filterIndex,
                    onClick = {
                        filterIndex = index
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                )
            }
        }

        Text(
            text = "照 片 · 胶 片",
            color = Cream.copy(alpha = 0.55f),
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 10.dp),
        )

        // Bottom controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center,
            ) {
                val thumb = lastPhoto
                if (thumb != null) {
                    Image(
                        bitmap = thumb.asImageBitmap(),
                        contentDescription = "上一张照片",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        Icons.Filled.PhotoLibrary,
                        contentDescription = "相册",
                        tint = Cream.copy(alpha = 0.6f),
                    )
                }
            }

            ShutterButton(onClick = { takePhoto() })

            IconButton(
                onClick = {
                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                        CameraSelector.LENS_FACING_FRONT
                    } else {
                        CameraSelector.LENS_FACING_BACK
                    }
                },
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f)),
            ) {
                Icon(Icons.Filled.FlipCameraAndroid, contentDescription = "切换镜头", tint = Cream)
            }
        }
    }
}

@Composable
private fun GrainOverlay(filter: FilmFilter) {
    val points = remember(filter.id) {
        val random = Random(filter.id.hashCode())
        List(520) { Offset(random.nextFloat(), random.nextFloat()) to random.nextBoolean() }
    }
    Canvas(Modifier.fillMaxSize()) {
        points.forEach { (point, light) ->
            drawCircle(
                color = if (light) {
                    Color.White.copy(alpha = filter.grain * 0.16f)
                } else {
                    Color.Black.copy(alpha = filter.grain * 0.16f)
                },
                radius = 1.3f,
                center = Offset(point.x * size.width, point.y * size.height),
            )
        }
    }
}

@Composable
private fun FilmFrame(filter: FilmFilter, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(84.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1A1917))
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) Orange else Color.White.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(8.dp),
                )
                .clickable(onClick = onClick)
                .padding(vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Perforations()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.verticalGradient(filter.swatch))
            )
            Perforations()
        }
        Text(
            text = filter.name,
            color = if (selected) Cream else Cream.copy(alpha = 0.5f),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun Perforations() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        repeat(6) {
            Box(
                Modifier
                    .size(width = 7.dp, height = 4.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(Cream.copy(alpha = 0.75f))
            )
        }
    }
}

@Composable
private fun ShutterButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.92f else 1f, label = "shutterScale")
    Box(
        modifier = Modifier
            .size(78.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(CircleShape)
            .border(3.dp, Cream, CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Orange)
        )
    }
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

private fun saveToGallery(context: Context, bitmap: Bitmap): Boolean {
    val name = "FILM_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".jpg"
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, name)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/FilmCamera")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
    return try {
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        } ?: return false
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        true
    } catch (e: Exception) {
        resolver.delete(uri, null, null)
        false
    }
}
