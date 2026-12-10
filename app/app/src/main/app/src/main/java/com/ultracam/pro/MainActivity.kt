```kotlin
/**
 * ============================================================================
 * ULTRACAM PRO — "Capture Beyond Limits."
 * Flagship Android Camera Application (Kotlin + Jetpack Compose + CameraX/Camera2)
 * ============================================================================
 *
 * PANDUAN KOMPILASI ANDROID STUDIO (APK):
 * 1. Buat proyek baru di Android Studio: "Empty Activity" (Jetpack Compose, Kotlin).
 * 2. Pastikan `minSdk = 28` (Android 9+) dan `targetSdk = 35` (Android 15).
 * 3. Tambahkan dependensi berikut di `app/build.gradle.kts`:
 *
 *    dependencies {
 *        val cameraxVersion = "1.4.1"
 *        implementation("androidx.camera:camera-core:$cameraxVersion")
 *        implementation("androidx.camera:camera-camera2:$cameraxVersion")
 *        implementation("androidx.camera:camera-lifecycle:$cameraxVersion")
 *        implementation("androidx.camera:camera-video:$cameraxVersion")
 *        implementation("androidx.camera:camera-view:$cameraxVersion")
 *        implementation("androidx.camera:camera-extensions:$cameraxVersion")
 *        implementation("androidx.compose.material:material-icons-extended:1.7.6")
 *        implementation("androidx.exifinterface:exifinterface:1.3.7")
 *        implementation("com.google.mlkit:barcode-scanning:17.3.0")
 *        implementation("com.google.mlkit:face-detection:16.1.7")
 *        implementation("com.google.mlkit:image-labeling:17.0.9")
 *    }
 *
 * 4. Tambahkan izin berikut di `AndroidManifest.xml`:
 *    <uses-feature android:name="android.hardware.camera.any" />
 *    <uses-permission android:name="android.permission.CAMERA" />
 *    <uses-permission android:name="android.permission.RECORD_AUDIO" />
 *    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
 *    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
 *    <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />
 *    <uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
 *    <uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
 *
 * ============================================================================
 */

package com.ultracam.pro

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.YuvImage
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.hardware.camera2.CaptureRequest
import android.location.LocationManager
import android.media.AudioAction
import android.media.MediaActionSound
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Range
import android.util.Size
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.extensions.ExtensionMode
import androidx.camera.extensions.ExtensionsManager
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropRotate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.HdrOn
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MotionPhotosOn
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// ============================================================================
// 1. TEMA & DESAIN FLAGSHIP (TITANIUM OBSIDIAN & PURE WHITE)
// ============================================================================

private val ObsidianBlack = Color(0xFF070709)
private val TitaniumDark = Color(0xFF141519)
private val TitaniumElevated = Color(0xFF22242B)
private val UltraGoldAccent = Color(0xFFE6C27A)
private val PureWhite = Color(0xFFF8F9FA)
private val MutedSilver = Color(0xFF9EA3B0)

private val UltraCamDarkColors = darkColorScheme(
    primary = PureWhite,
    onPrimary = ObsidianBlack,
    secondary = UltraGoldAccent,
    background = ObsidianBlack,
    surface = TitaniumDark,
    surfaceVariant = TitaniumElevated,
    onBackground = PureWhite,
    onSurface = PureWhite
)

private val UltraCamLightColors = lightColorScheme(
    primary = ObsidianBlack,
    onPrimary = PureWhite,
    secondary = Color(0xFFB38B3F),
    background = Color(0xFFF4F5F7),
    surface = PureWhite,
    surfaceVariant = Color(0xFFE4E6EB),
    onBackground = ObsidianBlack,
    onSurface = ObsidianBlack
)

// ============================================================================
// 2. MODEL DATA & KAPABILITAS HARDWARE NYATA
// ============================================================================

enum class CameraMode(val label: String, val isVideo: Boolean = false) {
    PRO("PRO"),
    EXPERT_RAW("EXPERT RAW"),
    PORTRAIT("PORTRAIT"),
    PHOTO("PHOTO"),
    VIDEO("VIDEO", isVideo = true),
    NIGHT("NIGHT"),
    FOOD("FOOD"),
    MACRO("MACRO"),
    PANORAMA("PANO"),
    SLOW_MO("SLOW-MO", isVideo = true),
    HYPERLAPSE("HYPERLAPSE", isVideo = true),
    SINGLE_TAKE("SINGLE TAKE")
}

enum class AspectRatioOption(val label: String, val ratio: Int, val floatVal: Float) {
    RATIO_3_4("3:4", AspectRatio.RATIO_4_3, 3f / 4f),
    RATIO_9_16("9:16", AspectRatio.RATIO_16_9, 9f / 16f),
    RATIO_FULL("FULL", AspectRatio.RATIO_16_9, 9f / 20f)
}

enum class VideoResolutionOption(val label: String, val quality: Quality) {
    FHD("FHD 1080p", Quality.FHD),
    UHD_4K("UHD 4K", Quality.UHD),
    HD("HD 720p", Quality.HD)
}

data class HardwareCapabilities(
    val minZoom: Float = 1.0f,
    val maxZoom: Float = 10.0f,
    val hasUltraWide: Boolean = false,
    val hasTelephoto3x: Boolean = false,
    val hasTelephoto5x: Boolean = false,
    val supportsRaw: Boolean = false,
    val supportsNightExtension: Boolean = false,
    val supportsHdrExtension: Boolean = false,
    val supportsBokehExtension: Boolean = false,
    val supportedQualities: List<VideoResolutionOption> = listOf(VideoResolutionOption.FHD),
    val supportedFpsRanges: List<Int> = listOf(30),
    val isoRange: Range<Int> = Range(100, 3200),
    val exposureTimeRange: Range<Long> = Range(1_000_000L, 1_000_000_000L),
    val minFocusDistance: Float = 0f
)

data class CameraSettingsState(
    val gridLines: Boolean = true,
    val horizonLevel: Boolean = true,
    val autoHdr: Boolean = true,
    val aiSceneOptimizer: Boolean = true,
    val livePhotoEnabled: Boolean = false,
    val watermarkEnabled: Boolean = false,
    val locationTag: Boolean = false,
    val shutterSound: Boolean = true,
    val voiceShutter: Boolean = false,
    val palmGesture: Boolean = false,
    val focusPeaking: Boolean = false,
    val saveRawInPro: Boolean = false,
    val videoStabilization: Boolean = true,
    val darkThemeOverride: Boolean? = true, // Default flagship gelap, bisa diubah ke terang/sistem
    val timerSeconds: Int = 0, // 0, 3, 5, 10
    val flashMode: Int = ImageCapture.FLASH_MODE_OFF,
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_3_4,
    val videoResolution: VideoResolutionOption = VideoResolutionOption.UHD_4K,
    val videoFps: Int = 30
)

data class ManualProState(
    val iso: Int = 0, // 0 = Auto
    val shutterSpeedNs: Long = 0L, // 0 = Auto
    val evIndex: Int = 0,
    val focusDistance: Float = -1f, // -1 = Auto Focus
    val whiteBalanceMode: Int = CameraMetadata.CONTROL_AWB_MODE_AUTO
)

data class MediaItem(
    val id: Long,
    val uri: Uri,
    val displayName: String,
    val isVideo: Boolean,
    val dateAdded: Long,
    val isRaw: Boolean = false,
    val hasLiveClip: Boolean = false
)

// ============================================================================
// 3. MAIN ACTIVITY & HARDWARE INSPECTOR
// ============================================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Tingkatkan kecerahan layar saat menggunakan viewfinder seperti kamera flagship
        window.attributes = window.attributes.apply {
            screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        }
        setContent {
            UltraCamAppRoot()
        }
    }
}

/**
 * Menginspeksi kemampuan perangkat keras kamera secara jujur melalui Camera2 API.
 * Tidak memalsukan lensa atau resolusi yang tidak didukung perangkat.
 */
fun inspectCameraHardware(context: Context, lensFacing: Int): HardwareCapabilities {
    val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    val targetFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
        CameraCharacteristics.LENS_FACING_BACK
    } else {
        CameraCharacteristics.LENS_FACING_FRONT
    }

    var minZoom = 1.0f
    var maxZoom = 8.0f
    var hasUltraWide = false
    var hasTele3x = false
    var hasTele5x = false
    var supportsRaw = false
    var isoRange = Range(100, 3200)
    var expRange = Range(1_000_000L, 1_000_000_000L)
    var minFocus = 0f
    val fpsSet = mutableSetOf(24, 30)

    try {
        for (id in manager.cameraIdList) {
            val chars = manager.getCameraCharacteristics(id)
            val facing = chars.get(CameraCharacteristics.LENS_FACING) ?: continue
            if (facing != targetFacing) continue

            // Periksa Zoom Ratio Range (Android 11+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                chars.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE)?.let { range ->
                    if (range.lower < minZoom) minZoom = range.lower
                    if (range.upper > maxZoom) maxZoom = range.upper
                    if (range.lower <= 0.65f) hasUltraWide = true
                }
            } else {
                val maxDigital = chars.get(CameraCharacteristics.SCALER_AVAILABLE_MAX_DIGITAL_ZOOM) ?: 4f
                if (maxDigital > maxZoom) maxZoom = maxDigital
            }

            // Periksa Focal Length fisik untuk mendeteksi lensa telefoto asli
            val focalLengths = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
            focalLengths?.forEach { fl ->
                if (fl < 2.2f) hasUltraWide = true
                if (fl in 6.5f..11.0f) hasTele3x = true
                if (fl > 11.0f) hasTele5x = true
            }

            // Periksa dukungan RAW (DNG)
            val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABL
