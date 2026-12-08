package com.mouya.LiquidFrame

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton as MaterialTextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mouya.LiquidFrame.glass.GlassParams
import com.mouya.LiquidFrame.glass.GlassSceneTuner
import com.mouya.LiquidFrame.glass.CapsuleRenderer
import com.mouya.LiquidFrame.glass.LiquidGlassOptics
import com.mouya.LiquidFrame.glass.LogoPreset
import com.mouya.LiquidFrame.glass.LogoPosition
import com.mouya.LiquidFrame.glass.LogoBitmapFactory
import com.mouya.LiquidFrame.glass.PanelRect
import com.mouya.LiquidFrame.ui.AboutPage
import com.mouya.LiquidFrame.ui.GlassBottomBar
import com.mouya.LiquidFrame.ui.GlassSettingsTabRow
import com.mouya.LiquidFrame.ui.DockContentClearance
import com.mouya.LiquidFrame.ui.DockHostHeight
import com.mouya.LiquidFrame.ui.GlassCard
import com.mouya.LiquidFrame.ui.LiquidBackdropProvider
import com.mouya.LiquidFrame.ui.LiquidColors
import com.mouya.LiquidFrame.ui.LiquidPage
import com.mouya.LiquidFrame.ui.LiquidPageTransition
import com.mouya.LiquidFrame.ui.LiquidSliderRow
import com.mouya.LiquidFrame.ui.LiquidDropdownRow
import com.mouya.LiquidFrame.ui.LiquidToggleRow
import com.mouya.LiquidFrame.ui.LogFilterChip
import com.mouya.LiquidFrame.ui.SettingDivider
import com.mouya.LiquidFrame.ui.SettingDropdownRow
import com.mouya.LiquidFrame.ui.SettingRow
import com.mouya.LiquidFrame.ui.SettingSection
import com.mouya.LiquidFrame.ui.WorkspaceHeader
import com.mouya.LiquidFrame.ui.StatusPill
import com.mouya.LiquidFrame.ui.bgPrimary
import com.mouya.LiquidFrame.ui.isDark
import com.mouya.LiquidFrame.ui.textPrimary
import com.mouya.LiquidFrame.ui.surfaceColor
import com.mouya.LiquidFrame.ui.textSecondary
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class ConfigActivity : ComponentActivity() {

    private companion object {
        const val TAG = "LiquidFrame"

        const val PREVIEW_W = 900
        const val PREVIEW_H = 560

        const val PREVIEW_PANEL_H_FRACTION = 0.12f

        const val PREVIEW_SIDE_FRACTION = 0.045f

        const val PREVIEW_BOTTOM_FRACTION = 0.0167f
        const val PREVIEW_WIDTH_FRACTION = 0.91f
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val previewExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "LiquidFrame-Preview").apply { isDaemon = true }
    }
    private val previewGeneration = AtomicLong(0L)
    private val backdropLoadGeneration = AtomicLong(0L)
    private var previewRunnable: Runnable? = null
    private var previewSourcePhoto: Bitmap? = null
    private var displayedPreviewBitmap: Bitmap? = null
    private var previewSourceRevision = mutableIntStateOf(0)

    private val pickBackdrop = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) loadBackdrop(uri)
    }

    @Suppress("DEPRECATION")
    private fun installedPackageVersion(packageName: String): String = runCatching {
        val info = packageManager.getPackageInfo(packageName, 0)
        val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
        "${info.versionName?.takeIf { it.isNotBlank() } ?: "未知"} ($code)"
    }.getOrDefault("未检测到")

    private fun xposedManagerVersion(): String {
        val managers = listOf(
            "org.lsposed.manager" to "LSPosed",
            "org.meowcat.edxposed.manager" to "EdXposed",
            "de.robv.android.xposed.installer" to "Xposed",
        )
        for ((packageName, label) in managers) {
            val version = installedPackageVersion(packageName)
            if (version != "未检测到") return "$label $version"
        }
        return "未检测到管理器"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ConfigStore.init(this)
        ConfigStore.load()
        LFLogger.i("Settings activity initialized")

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.navigationBarDividerColor = android.graphics.Color.TRANSPARENT
        }
        val darkUi = (resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkUi
            isAppearanceLightNavigationBars = !darkUi
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }

        previewSourcePhoto = loadAssetPreviewPhoto() ?: buildSamplePhoto(PREVIEW_W, PREVIEW_H)
        setContent {
            val dark = isDark()
            val colors = if (dark) darkColorScheme(
                primary = LiquidColors.blue,
                background = LiquidColors.darkBg,
                surface = LiquidColors.darkSurface,
                onBackground = LiquidColors.darkTextPrimary,
                onSurface = LiquidColors.darkTextPrimary,
            ) else lightColorScheme(
                primary = LiquidColors.blue,
                background = LiquidColors.lightBg,
                surface = LiquidColors.lightSurface,
                onBackground = LiquidColors.lightTextPrimary,
                onSurface = LiquidColors.lightTextPrimary,
            )
            val miuixColors = if (dark) {
                miuixDarkColorScheme(primary = LiquidColors.blue)
            } else {
                miuixLightColorScheme(primary = LiquidColors.blue)
            }
            MaterialTheme(colorScheme = colors) {
                MiuixTheme(colors = miuixColors) {
                    LiquidFrameDashboard()
                }
            }
        }
    }

    override fun onDestroy() {
        previewGeneration.incrementAndGet()
        previewRunnable?.let(mainHandler::removeCallbacks)
        mainHandler.removeCallbacksAndMessages(null)
        previewExecutor.shutdownNow()
        displayedPreviewBitmap?.let { if (!it.isRecycled) it.recycle() }
        displayedPreviewBitmap = null
        previewSourcePhoto?.let { if (!it.isRecycled) it.recycle() }
        previewSourcePhoto = null
        super.onDestroy()
    }

    private fun choosePreviewPhoto() {
        pickBackdrop.launch(arrayOf("image/*"))
    }

    private fun loadBackdrop(uri: Uri) {

        val generation = backdropLoadGeneration.incrementAndGet()
        previewExecutor.execute {
            val decoded = try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null else {
                    var sample = 1
                    while (bounds.outWidth / (sample * 2) >= PREVIEW_W &&
                        bounds.outHeight / (sample * 2) >= PREVIEW_H
                    ) {
                        sample *= 2
                    }
                    val options = BitmapFactory.Options().apply {
                        inSampleSize = sample
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, options)
                    }
                }
            } catch (t: Throwable) {
                Log.w(TAG, "loadBackdrop decode failed: ${t.javaClass.simpleName}: ${t.message}")
                null
            }
            val cropped = decoded?.let { centreCrop(it, PREVIEW_W, PREVIEW_H) }
            mainHandler.post {
                if (generation != backdropLoadGeneration.get() || isFinishing || isDestroyed) {
                    cropped?.recycle()
                    return@post
                }
                if (cropped == null) {
                    Toast.makeText(this, "无法读取这张图片", Toast.LENGTH_SHORT).show()
                    return@post
                }

                previewSourcePhoto = cropped
                previewSourceRevision.intValue++
            }
        }
    }

    private fun centreCrop(source: Bitmap, targetW: Int, targetH: Int): Bitmap {
        if (source.width == targetW && source.height == targetH) return source
        val scale = maxOf(targetW.toFloat() / source.width, targetH.toFloat() / source.height)
        val matrix = Matrix().apply { postScale(scale, scale) }
        val scaled = try {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        } catch (t: Throwable) {
            Log.w(TAG, "centreCrop scale failed: ${t.javaClass.simpleName}")
            source
        }
        if (scaled !== source) source.recycle()
        val x = ((scaled.width - targetW) / 2).coerceAtLeast(0)
        val y = ((scaled.height - targetH) / 2).coerceAtLeast(0)
        if (x == 0 && y == 0 && scaled.width == targetW && scaled.height == targetH) return scaled
        return try {
            Bitmap.createBitmap(scaled, x, y, targetW, targetH).also {
                if (it !== scaled) scaled.recycle()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "centreCrop crop failed: ${t.javaClass.simpleName}")
            scaled
        }
    }

    @Composable
    private fun LiquidFrameDashboard() {
        val context = LocalContext.current
        val cameraVersion = remember { installedPackageVersion("com.android.camera") }
        val xposedVersion = remember { xposedManagerVersion() }
        var systemVersion by remember {
            mutableStateOf(Build.VERSION.INCREMENTAL.orEmpty().ifBlank { "读取中…" })
        }
        var deviceModel by remember { mutableStateOf(Build.MODEL.orEmpty()) }
        val appVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

        LaunchedEffect(Unit) {
            val details = withContext(Dispatchers.IO) { DeviceInfoProvider.load() }
            systemVersion = details.systemVersion
            deviceModel = details.deviceModel
        }
        val homeScroll = rememberScrollState()
        val glassScroll = rememberScrollState()
        val capsuleScroll = rememberScrollState()

        var currentPage by remember { mutableStateOf(LiquidPage.Home) }

        var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
        var writeStatus by remember { mutableStateOf(ConfigStore.lastWriteStatus().let { if (it == "尚未写入") "配置状态待确认" else it }) }
        val initial = remember { ConfigStore.glassParams() }
        var savePresetDialog by remember { mutableStateOf(false) }
        var overwritePresetName by remember { mutableStateOf<String?>(null) }
        var resetDefaultsDialog by remember { mutableStateOf(false) }
        var clearConfigDialog by remember { mutableStateOf(false) }
        val presetNameState = rememberTextFieldState()
        var presetLabel by remember { mutableStateOf("Softglass") }
        var presetRevision by remember { mutableIntStateOf(0) }
        val customPresetNames = remember(presetRevision) { ConfigStore.presetNames() }

        var enabled by remember { mutableStateOf(ConfigStore.isEnabled()) }
        var capsuleEnabled by remember { mutableStateOf(ConfigStore.capsuleEnabled()) }
        var capsulePos by remember { mutableStateOf(ConfigStore.capsulePos()) }
        val capsuleModelState = rememberTextFieldState(initialText = ConfigStore.capsuleModel())
        val capsuleModel = capsuleModelState.text.toString()
        var capsuleModelEnabled by remember { mutableStateOf(capsuleModel.isNotEmpty()) }
        var capsuleShowDatetime by remember { mutableStateOf(ConfigStore.capsuleShowDatetime()) }
        var capsuleShowExif by remember { mutableStateOf(ConfigStore.capsuleShowExif()) }
        var capsuleShowGps by remember { mutableStateOf(ConfigStore.capsuleShowGps()) }
        var capsuleShowLogo by remember { mutableStateOf(ConfigStore.capsuleShowLogo()) }
        var capsuleLogoPreset by remember { mutableStateOf(ConfigStore.capsuleLogoPreset()) }
        var capsuleLogoPosition by remember { mutableStateOf(ConfigStore.capsuleLogoPosition()) }
        var capsuleScale by remember { mutableStateOf(ConfigStore.capsuleScale()) }
        var adaptive by remember { mutableStateOf(initial.adaptive) }
        var preserveContent by remember { mutableStateOf(initial.preserveContent) }
        var dispersion by remember { mutableStateOf(initial.chromaticAberration) }
        var band by remember { mutableFloatStateOf(initial.refractionHeightFraction) }
        var amount by remember { mutableFloatStateOf(initial.refractionAmountFraction) }
        var blur by remember { mutableFloatStateOf(initial.blurFraction) }
        var lift by remember { mutableFloatStateOf(initial.interiorLift) }
        var tint by remember { mutableFloatStateOf(initial.tintAlpha) }
        var rim by remember { mutableFloatStateOf(initial.rimAlpha) }
        var angle by remember { mutableFloatStateOf(initial.highlightAngleDeg) }
        var depth by remember { mutableFloatStateOf(initial.depthEffect) }

        val currentPreviewSourceRevision = previewSourceRevision.intValue
        LaunchedEffect(currentPreviewSourceRevision) {
            schedulePreview { bitmap ->
                replaceDisplayedPreview(bitmap)
                previewBitmap = bitmap
            }
        }

        LaunchedEffect(
            enabled, adaptive, preserveContent, dispersion,
            band, amount, blur, lift, tint, rim, angle, depth,
            capsuleEnabled, capsulePos, capsuleModel, capsuleModelEnabled,
            capsuleShowDatetime, capsuleShowExif, capsuleShowGps, capsuleShowLogo,
            capsuleLogoPreset, capsuleLogoPosition, capsuleScale,
        ) {
            // Miuix sliders emit values continuously while dragging. Persist through Root and
            // render the CPU preview only after the gesture has settled.
            writeStatus = "等待同步"
            kotlinx.coroutines.delay(360)
            val values = ConfigStore.snapshot().apply {
                this[ConfigStore.KEY_ENABLED] = enabled.toString()
                this[ConfigStore.KEY_ADAPTIVE] = adaptive.toString()
                this[ConfigStore.KEY_PRESERVE] = preserveContent.toString()
                this[ConfigStore.KEY_DISPERSION] = dispersion.toString()
                this[ConfigStore.KEY_BAND] = band.toString()
                this[ConfigStore.KEY_AMOUNT] = amount.toString()
                this[ConfigStore.KEY_BLUR] = blur.toString()
                this[ConfigStore.KEY_LIFT] = lift.toString()
                this[ConfigStore.KEY_TINT] = tint.toString()
                this[ConfigStore.KEY_RIM] = rim.toString()
                this[ConfigStore.KEY_ANGLE] = angle.toString()
                this[ConfigStore.KEY_DEPTH] = depth.toString()
                this[ConfigStore.KEY_CAPSULE_ENABLED] = capsuleEnabled.toString()
                this[ConfigStore.KEY_CAPSULE_POS] = capsulePos
                this[ConfigStore.KEY_CAPSULE_MODEL] = if (capsuleModelEnabled) capsuleModel else ""
                this[ConfigStore.KEY_CAPSULE_DATETIME] = capsuleShowDatetime.toString()
                this[ConfigStore.KEY_CAPSULE_EXIF] = capsuleShowExif.toString()
                this[ConfigStore.KEY_CAPSULE_GPS] = capsuleShowGps.toString()
                this[ConfigStore.KEY_CAPSULE_LOGO] = capsuleShowLogo.toString()
                this[ConfigStore.KEY_CAPSULE_LOGO_PRESET] = capsuleLogoPreset
                this[ConfigStore.KEY_CAPSULE_LOGO_POSITION] = capsuleLogoPosition
                this[ConfigStore.KEY_CAPSULE_SCALE] = capsuleScale.toString()
            }
            writeStatus = withContext(Dispatchers.IO) {
                ConfigStore.save(values)
                ConfigStore.lastWriteStatus()
            }
            schedulePreview { bitmap ->
                replaceDisplayedPreview(bitmap)
                previewBitmap = bitmap
            }
        }

        fun applyPresetValues(values: Map<String, String>) {
            band = values[ConfigStore.KEY_BAND]?.toFloatOrNull() ?: band
            amount = values[ConfigStore.KEY_AMOUNT]?.toFloatOrNull() ?: amount
            blur = values[ConfigStore.KEY_BLUR]?.toFloatOrNull() ?: blur
            lift = values[ConfigStore.KEY_LIFT]?.toFloatOrNull() ?: lift
            tint = values[ConfigStore.KEY_TINT]?.toFloatOrNull() ?: tint
            rim = values[ConfigStore.KEY_RIM]?.toFloatOrNull() ?: rim
            angle = values[ConfigStore.KEY_ANGLE]?.toFloatOrNull() ?: angle
            depth = values[ConfigStore.KEY_DEPTH]?.toFloatOrNull() ?: depth
            adaptive = values[ConfigStore.KEY_ADAPTIVE]?.toBooleanStrictOrNull() ?: adaptive
            preserveContent = values[ConfigStore.KEY_PRESERVE]?.toBooleanStrictOrNull() ?: preserveContent
            dispersion = values[ConfigStore.KEY_DISPERSION]?.toBooleanStrictOrNull() ?: dispersion
        }

        fun applyBuiltInPreset(name: String) {
            // "Edge Clear" preserves the pre-Softglass defaults so the old look
            // stays one tap away.
            val d = GlassParams.Default
            val p = when (name) {
                "Edge Clear" -> GlassParams(
                    refractionHeightFraction = 0.20f,
                    refractionAmountFraction = 0.34f,
                    blurFraction = 0.08f,
                    tintAlpha = 0.018f,
                    interiorLift = 0f,
                    rimAlpha = 0.22f,
                )
                "Edge Soft" -> d.copy(refractionHeightFraction = 0.16f, refractionAmountFraction = 0.22f, blurFraction = 0.04f, tintAlpha = 0.012f, surfaceAlpha = 0.012f, rimAlpha = 0.16f, rimAmbient = 0.12f)
                "Night Clear" -> d.copy(refractionHeightFraction = 0.22f, refractionAmountFraction = 0.38f, blurFraction = 0.10f, tintAlpha = 0.026f, surfaceAlpha = 0.03f, rimAlpha = 0.24f, rimAmbient = 0.2f)
                else -> d
            }
            applyPresetValues(mapOf(
                ConfigStore.KEY_BAND to p.refractionHeightFraction.toString(),
                ConfigStore.KEY_AMOUNT to p.refractionAmountFraction.toString(),
                ConfigStore.KEY_BLUR to p.blurFraction.toString(),
                ConfigStore.KEY_LIFT to p.interiorLift.toString(),
                ConfigStore.KEY_TINT to p.tintAlpha.toString(),
                ConfigStore.KEY_RIM to p.rimAlpha.toString(),
                ConfigStore.KEY_ANGLE to p.highlightAngleDeg.toString(),
                ConfigStore.KEY_DEPTH to p.depthEffect.toString(),
                ConfigStore.KEY_ADAPTIVE to p.adaptive.toString(),
                ConfigStore.KEY_PRESERVE to p.preserveContent.toString(),
                ConfigStore.KEY_DISPERSION to p.chromaticAberration.toString(),
            ))
            presetLabel = name
        }

        fun markMaterialEdited() {
            presetLabel = "自定义"
        }

        fun persistPreset(name: String) {
            val values = ConfigStore.snapshot().apply {
                this[ConfigStore.KEY_BAND] = band.toString()
                this[ConfigStore.KEY_AMOUNT] = amount.toString()
                this[ConfigStore.KEY_BLUR] = blur.toString()
                this[ConfigStore.KEY_LIFT] = lift.toString()
                this[ConfigStore.KEY_TINT] = tint.toString()
                this[ConfigStore.KEY_RIM] = rim.toString()
                this[ConfigStore.KEY_ANGLE] = angle.toString()
                this[ConfigStore.KEY_DEPTH] = depth.toString()
                this[ConfigStore.KEY_ADAPTIVE] = adaptive.toString()
                this[ConfigStore.KEY_PRESERVE] = preserveContent.toString()
                this[ConfigStore.KEY_DISPERSION] = dispersion.toString()
            }
            val ok = ConfigStore.savePreset(name, values)
            Toast.makeText(
                context,
                if (ok) "预设已保存" else "保存失败，请检查 Root 权限",
                Toast.LENGTH_SHORT,
            ).show()
            if (ok) {
                presetLabel = name
                presetRevision++
                savePresetDialog = false
                overwritePresetName = null
            } else {
                savePresetDialog = true
            }
        }

        fun requestSavePreset() {
            val cleanName = presetNameState.text.toString().trim()
            if (cleanName.isBlank()) {
                Toast.makeText(context, "请先输入预设名称", Toast.LENGTH_SHORT).show()
                return
            }
            if (cleanName.lowercase(Locale.ROOT) in setOf("softglass", "edge clear", "edge soft", "night clear")) {
                Toast.makeText(context, "这个名称属于内置预设，请换一个名称", Toast.LENGTH_SHORT).show()
                return
            }
            val existingName = customPresetNames.firstOrNull {
                it.equals(cleanName, ignoreCase = true)
            }
            if (existingName != null) {
                overwritePresetName = existingName
                savePresetDialog = false
            } else {
                persistPreset(cleanName)
            }
        }

        fun refreshDashboard() {
            ConfigStore.load()
            val p = ConfigStore.glassParams()
            enabled = ConfigStore.isEnabled()
            adaptive = p.adaptive
            preserveContent = p.preserveContent
            dispersion = p.chromaticAberration
            band = p.refractionHeightFraction
            amount = p.refractionAmountFraction
            blur = p.blurFraction
            lift = p.interiorLift
            tint = p.tintAlpha
            rim = p.rimAlpha
            angle = p.highlightAngleDeg
            depth = p.depthEffect
            capsuleEnabled = ConfigStore.capsuleEnabled()
            capsulePos = ConfigStore.capsulePos()
            val model = ConfigStore.capsuleModel()
            capsuleModelState.edit { replace(0, length, model) }
            capsuleModelEnabled = model.isNotBlank()
            capsuleShowDatetime = ConfigStore.capsuleShowDatetime()
            capsuleShowExif = ConfigStore.capsuleShowExif()
            capsuleShowGps = ConfigStore.capsuleShowGps()
            capsuleShowLogo = ConfigStore.capsuleShowLogo()
            capsuleLogoPreset = ConfigStore.capsuleLogoPreset()
            capsuleLogoPosition = ConfigStore.capsuleLogoPosition()
            capsuleScale = ConfigStore.capsuleScale()
            writeStatus = ConfigStore.lastWriteStatus()
            previewSourceRevision.intValue++
            Toast.makeText(context, "已重新读取配置", Toast.LENGTH_SHORT).show()
        }

        fun resetDefaults() {
            val d = GlassParams.Default
            enabled = true
            adaptive = d.adaptive
            preserveContent = d.preserveContent
            dispersion = d.chromaticAberration
            band = d.refractionHeightFraction
            amount = d.refractionAmountFraction
            blur = d.blurFraction
            lift = d.interiorLift
            tint = d.tintAlpha
            rim = d.rimAlpha
            angle = d.highlightAngleDeg
            depth = d.depthEffect
            capsuleEnabled = true
            capsulePos = "left"
            capsuleModelState.edit { replace(0, length, "") }
            capsuleModelEnabled = false
            capsuleShowDatetime = true
            capsuleShowExif = true
            capsuleShowGps = true
            capsuleShowLogo = true
            capsuleLogoPreset = "Apple"
            capsuleLogoPosition = "MIDDLE"
            capsuleScale = 1f
            presetLabel = "Softglass"
        }

        Box(Modifier.fillMaxSize()) {
            LiquidBackdropProvider(
                Modifier.fillMaxSize(),
                overlay = {
                    Box(
                        modifier = Modifier.align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .height(DockHostHeight),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        GlassBottomBar(
                            currentPage = if (currentPage == LiquidPage.Log) LiquidPage.About else currentPage,
                            onPageSelected = { currentPage = it },
                            modifier = Modifier.widthIn(max = 620.dp)
                                .fillMaxWidth()
                                .padding(start = 24.dp, end = 24.dp, bottom = 5.dp),
                        )
                    }
                },
            ) {
                // Miuix hosts dropdown popups in its Scaffold's popup host; without one
                // the glass panels would be composed but never drawn.
                MiuixScaffold(
                    containerColor = ComposeColor.Transparent,
                    contentWindowInsets = WindowInsets.statusBars,
                ) { paddingValues ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = paddingValues.calculateBottomPadding())
                        .consumeWindowInsets(paddingValues),
                ) {
                    OverlayDialog(
                            show = resetDefaultsDialog,
                            title = "恢复全部默认值？",
                            summary = "将重置模块开关、材质参数与胶囊布局。已保存的自定义预设不会被删除。",
                            onDismissRequest = { resetDefaultsDialog = false },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MiuixTextButton(
                                    text = "取消",
                                    onClick = { resetDefaultsDialog = false },
                                    modifier = Modifier.weight(1f),
                                )
                                MiuixTextButton(
                                    text = "恢复默认值",
                                    onClick = {
                                        resetDefaults()
                                        resetDefaultsDialog = false
                                        Toast.makeText(context, "已恢复默认配置", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = MiuixButtonDefaults.textButtonColorsPrimary(),
                                )
                            }
                        }

                    OverlayDialog(
                            show = clearConfigDialog,
                            title = "清除所有配置？",
                            summary = "将删除应用内配置、/data/local/tmp/lf_config.txt 以及自定义预设。此操作不可撤销。",
                            onDismissRequest = { clearConfigDialog = false },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MiuixTextButton(
                                    text = "取消",
                                    onClick = { clearConfigDialog = false },
                                    modifier = Modifier.weight(1f),
                                )
                                MiuixTextButton(
                                    text = "清除",
                                    onClick = {
                                        val ok = ConfigStore.clearPersistentData()
                                        writeStatus = ConfigStore.lastWriteStatus()
                                        Toast.makeText(
                                            context,
                                            if (ok) "配置已清除" else "清除不完整，请检查 Root 授权",
                                            Toast.LENGTH_LONG,
                                        ).show()
                                        clearConfigDialog = false
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = MiuixButtonDefaults.textButtonColors(textColor = LiquidColors.error),
                                )
                            }
                        }

                    OverlayDialog(
                            show = savePresetDialog,
                            title = "保存材质预设",
                            onDismissRequest = { savePresetDialog = false },
                        ) {
                            MiuixTextField(
                                state = presetNameState,
                                lineLimits = TextFieldLineLimits.SingleLine,
                                inputTransformation = InputTransformation {
                                    if (length > 32) revertAllChanges()
                                },
                                label = "预设名称",
                                useLabelAsPlaceholder = true,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MiuixTextButton(
                                    text = "取消",
                                    onClick = { savePresetDialog = false },
                                    modifier = Modifier.weight(1f),
                                )
                                MiuixTextButton(
                                    text = "保存",
                                    onClick = ::requestSavePreset,
                                    modifier = Modifier.weight(1f),
                                    colors = MiuixButtonDefaults.textButtonColorsPrimary(),
                                )
                            }
                        }

                    OverlayDialog(
                            show = overwritePresetName != null,
                            title = "覆盖已有预设？",
                            summary = "“$overwritePresetName”已经存在。覆盖后会替换它保存的材质参数。",
                            onDismissRequest = {
                                overwritePresetName = null
                                savePresetDialog = true
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MiuixTextButton(
                                    text = "返回修改",
                                    onClick = {
                                        overwritePresetName = null
                                        savePresetDialog = true
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                MiuixTextButton(
                                    text = "覆盖",
                                    onClick = {
                                        overwritePresetName?.let { persistPreset(it) }
                                        overwritePresetName = null
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = MiuixButtonDefaults.textButtonColorsPrimary(),
                                )
                            }
                        }

                    LiquidPageTransition(
                        page = currentPage,
                    ) { page ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                        when (page) {

                        LiquidPage.Home -> Column(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .verticalScroll(homeScroll)
                                .padding(PaddingValues(start = 12.dp, end = 12.dp, top = paddingValues.calculateTopPadding() + 50.dp, bottom = 16.dp + DockContentClearance)),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "LiquidFrame",
                                    modifier = Modifier.weight(1f),
                                    color = textPrimary(),
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Normal,
                                    letterSpacing = (-0.9).sp,
                                )
                                IconButton(onClick = ::restartCamera) {
                                    Icon(
                                        Icons.Outlined.CameraAlt,
                                        contentDescription = "重启相机",
                                        tint = textPrimary(),
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }

                            val captureInfoCount = listOf(capsuleShowDatetime, capsuleShowExif, capsuleShowGps).count { it }
                            val logoCount = if (capsuleEnabled && capsuleShowLogo) 1 else 0
                            val statusBg = if (isDark()) {
                                if (enabled) ComposeColor(0xFF173A27) else ComposeColor(0xFF29292B)
                            } else {
                                if (enabled) ComposeColor(0xFFDDF8E4) else ComposeColor(0xFFF0F0F2)
                            }
                            val statusTint = if (enabled) {
                                if (isDark()) ComposeColor(0xFF62D58A) else ComposeColor(0xFF56D47D)
                            } else textSecondary()

                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                if (maxWidth >= 600.dp) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        HomeStatusCard(
                                            enabled = enabled,
                                            version = BuildConfig.VERSION_NAME,
                                            background = statusBg,
                                            markColor = statusTint,
                                            onClick = { enabled = !enabled },
                                            modifier = Modifier.weight(1f).height(144.dp),
                                        )
                                        HomeStatCard(
                                            title = "已启用拍摄信息",
                                            value = captureInfoCount.toString(),
                                            modifier = Modifier.weight(1f).height(144.dp),
                                        )
                                        HomeStatCard(
                                            title = "已启用 Logo",
                                            value = logoCount.toString(),
                                            modifier = Modifier.weight(1f).height(144.dp),
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        HomeStatusCard(
                                            enabled = enabled,
                                            version = BuildConfig.VERSION_NAME,
                                            background = statusBg,
                                            markColor = statusTint,
                                            onClick = { enabled = !enabled },
                                            modifier = Modifier.weight(1f).aspectRatio(1f),
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f).aspectRatio(1f),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            HomeStatCard(
                                                title = "已启用拍摄信息",
                                                value = captureInfoCount.toString(),
                                                modifier = Modifier.weight(1f),
                                            )
                                            HomeStatCard(
                                                title = "已启用 Logo",
                                                value = logoCount.toString(),
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }

                            GlassCard {
                                HomeInfoRow("系统版本", systemVersion)
                                HomeInfoRow("Android 版本", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                                HomeInfoRow("应用版本", appVersion)
                                HomeInfoRow("LSPosed 管理器", xposedVersion)
                                HomeInfoRow("相机版本", cameraVersion)
                                HomeInfoRow("设备型号", deviceModel, bottom = false)
                            }

                            GlassCard {
                                SettingRow(
                                    title = "支持开发",
                                    subtitle = "LiquidFrame 是一个开源项目",
                                    trailing = {
                                        Icon(
                                            Icons.Outlined.ChevronRight,
                                            contentDescription = null,
                                            tint = textSecondary(),
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/mouya-q/LiquidFrame")))
                                        }.onFailure {
                                            Toast.makeText(context, "无法打开链接", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                )
                                SettingDivider()
                                SettingRow(
                                    title = "使用说明",
                                    subtitle = "查看设置方法和相机适配说明",
                                    trailing = {
                                        Icon(
                                            Icons.Outlined.ChevronRight,
                                            contentDescription = null,
                                            tint = textSecondary(),
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/mouya-q/LiquidFrame#readme")))
                                        }.onFailure {
                                            Toast.makeText(context, "无法打开链接", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                )
                                SettingDivider()
                                SettingRow(
                                    title = "问题反馈",
                                    subtitle = "提交问题或相机兼容性报告",
                                    trailing = {
                                        Icon(
                                            Icons.Outlined.ChevronRight,
                                            contentDescription = null,
                                            tint = textSecondary(),
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/mouya-q/LiquidFrame/issues")))
                                        }.onFailure {
                                            Toast.makeText(context, "无法打开链接", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                )
                            }
                        }

                        LiquidPage.Glass -> {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 760.dp)
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .verticalScroll(glassScroll)
                                    .padding(PaddingValues(start = 18.dp, end = 18.dp, top = paddingValues.calculateTopPadding() + 30.dp, bottom = 24.dp + DockContentClearance)),
                                verticalArrangement = Arrangement.spacedBy(18.dp),
                            ) {
                                WorkspaceHeader(
                                    title = "材质",
                                    subtitle = "预览水印效果，调整玻璃参数",
                                )
                                GlassSettingsTabRow(
                                    selectedIndex = 0,
                                    onSelect = { currentPage = if (it == 0) LiquidPage.Glass else LiquidPage.Capsule },
                                )

                                GlassCard {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(PREVIEW_W.toFloat() / PREVIEW_H.toFloat())
                                            .clip(RoundedCornerShape(16.dp)),
                                    ) {
                                        val bmp = previewBitmap
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "LiquidFrame 水印预览",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        Box(
                                            Modifier
                                                .align(Alignment.TopStart)
                                                .padding(10.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(ComposeColor.Black.copy(alpha = 0.42f))
                                                .padding(horizontal = 9.dp, vertical = 6.dp),
                                        ) {
                                            Text("实时预览", color = ComposeColor.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        }
                                        Box(
                                            Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(10.dp)
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(ComposeColor.Black.copy(alpha = 0.42f))
                                                .clickable(onClick = ::choosePreviewPhoto),
                                        ) {
                                            Icon(
                                                Icons.Outlined.Image,
                                                contentDescription = "更换预览照片",
                                                tint = ComposeColor.White,
                                                modifier = Modifier.align(Alignment.Center).size(17.dp),
                                            )
                                        }
                                    }
                                }

                                SettingSection("材质预设", collapsible = true, initiallyExpanded = true) {
                                    val presetOptions = listOf("Softglass", "Edge Clear", "Edge Soft", "Night Clear") + customPresetNames
                                    LiquidDropdownRow(
                                        label = "当前材质",
                                        subtitle = "选择内置样式或已保存的预设",
                                        options = presetOptions,
                                        selectedIndex = presetOptions.indexOf(presetLabel).coerceAtLeast(0),
                                        onSelected = { index ->
                                            val name = presetOptions[index]
                                            when (name) {
                                                "Softglass", "Edge Clear", "Edge Soft", "Night Clear" -> applyBuiltInPreset(name)
                                                else -> ConfigStore.loadPreset(name)?.let {
                                                    applyPresetValues(it)
                                                    presetLabel = name
                                                }
                                            }
                                        },
                                    )
                                    SettingDivider()
                                    SettingRow(
                                        title = "保存当前预设",
                                        subtitle = "保存当前材质参数",
                                        trailing = { Text("保存", color = LiquidColors.blue, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                                        onClick = {
                                            presetNameState.edit { replace(0, length, "") }
                                            savePresetDialog = true
                                        },
                                    )
                                }

                                SettingSection("渲染策略", collapsible = true, initiallyExpanded = true) {
                                    LiquidToggleRow("自适应明暗", adaptive, { adaptive = !adaptive; markMaterialEdited() }, "随画面亮度调整")
                                    SettingDivider()
                                    LiquidToggleRow("保留原始内容", preserveContent, { preserveContent = !preserveContent; markMaterialEdited() }, "保留原水印细节")
                                    SettingDivider()
                                    LiquidToggleRow("边缘色散", dispersion, { dispersion = !dispersion; markMaterialEdited() }, "在边缘增加色彩分离")
                                }

                                SettingSection("折射", collapsible = true, initiallyExpanded = true) {
                                    LiquidSliderRow("折射带", band, 0f..0.45f, "") { band = it; markMaterialEdited() }
                                    SettingDivider()
                                    LiquidSliderRow(
                                        "折射强度", amount, 0f..4f, "",
                                        valueLabel = String.format(java.util.Locale.ROOT, "%.1f×", amount),
                                    ) { amount = it; markMaterialEdited() }
                                }

                                SettingSection("表面", collapsible = true, initiallyExpanded = false) {
                                    LiquidSliderRow("背景模糊", blur, 0f..1.5f, "") { blur = it; markMaterialEdited() }
                                    SettingDivider()
                                    LiquidSliderRow("内部提亮", lift, 0f..48f, "") { lift = it; markMaterialEdited() }
                                    SettingDivider()
                                    LiquidSliderRow("着色", tint, 0f..0.6f, "") { tint = it; markMaterialEdited() }
                                }

                                SettingSection("边缘光效", collapsible = true, initiallyExpanded = false) {
                                    LiquidSliderRow("边缘高光", rim, 0f..1.2f, "") { rim = it; markMaterialEdited() }
                                }

                                SettingSection("光线与空间", collapsible = true, initiallyExpanded = false) {
                                    LiquidSliderRow("高光方向", angle, 0f..360f, "°", valueLabel = angle.roundToInt().toString() + "°") {
                                        angle = it
                                        markMaterialEdited()
                                    }
                                    SettingDivider()
                                    LiquidSliderRow("立体感", depth, 0f..1f, "") { depth = it; markMaterialEdited() }
                                }
                            }
                        }

                        LiquidPage.Capsule -> {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 760.dp)
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .verticalScroll(capsuleScroll)
                                    .padding(PaddingValues(start = 18.dp, end = 18.dp, top = paddingValues.calculateTopPadding() + 30.dp, bottom = 24.dp + DockContentClearance)),
                                verticalArrangement = Arrangement.spacedBy(18.dp),
                            ) {
                                WorkspaceHeader(
                                    title = "胶囊水印",
                                    subtitle = "设置拍摄信息、Logo 和位置",
                                )
                                GlassSettingsTabRow(
                                    selectedIndex = 1,
                                    onSelect = { currentPage = if (it == 0) LiquidPage.Glass else LiquidPage.Capsule },
                                )

                                GlassCard {
                                    Box(
                                        modifier = Modifier.fillMaxWidth()
                                            .aspectRatio(PREVIEW_W.toFloat() / PREVIEW_H.toFloat())
                                            .clip(RoundedCornerShape(16.dp)),
                                    ) {
                                        val bmp = previewBitmap
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "胶囊水印预览",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        } else {
                                            Text("预览生成中", color = textSecondary(), modifier = Modifier.align(Alignment.Center))
                                        }
                                    }
                                }

                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("水印胶囊", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = textPrimary())
                                            Text("相机水印输出阶段替换原水印", fontSize = 12.sp, color = textSecondary())
                                        }
                                        StatusPill(
                                            text = if (capsuleEnabled) "已启用" else "已停用",
                                            color = if (capsuleEnabled) LiquidColors.success else LiquidColors.warning,
                                        )
                                    }
                                    SettingDivider(Modifier.padding(vertical = 8.dp))
                                    LiquidToggleRow("启用胶囊", capsuleEnabled, { capsuleEnabled = !capsuleEnabled })
                                }

                                SettingSection("拍摄信息", collapsible = true, initiallyExpanded = true) {
                                    LiquidToggleRow(
                                        "日期与时间",
                                        capsuleShowDatetime,
                                        { capsuleShowDatetime = !capsuleShowDatetime },
                                        "使用照片的拍摄时间",
                                    )
                                    SettingDivider()
                                    LiquidToggleRow(
                                        "相机参数",
                                        capsuleShowExif,
                                        { capsuleShowExif = !capsuleShowExif },
                                        "显示焦距、光圈、快门和 ISO",
                                    )
                                    SettingDivider()
                                    LiquidToggleRow(
                                        "拍摄位置",
                                        capsuleShowGps,
                                        { capsuleShowGps = !capsuleShowGps },
                                        "显示拍摄时记录的位置",
                                    )
                                }

                                SettingSection("品牌标识", collapsible = true, initiallyExpanded = true) {
                                    LiquidToggleRow("显示 Logo", capsuleShowLogo, { capsuleShowLogo = !capsuleShowLogo }, "在胶囊中显示 Logo")
                                    AnimatedVisibility(visible = capsuleShowLogo) {
                                        Column {
                                            SettingDivider()
                                            SettingDropdownRow(
                                                title = "品牌图形",
                                                subtitle = "选择胶囊中显示的标识",
                                                selected = LogoPreset.fromName(capsuleLogoPreset).displayName,
                                                options = LogoPreset.entries.map { it.name to it.displayName },
                                                onSelected = { capsuleLogoPreset = it },
                                            )
                                            SettingDivider()
                                            SettingDropdownRow(
                                                title = "标识位置",
                                                subtitle = "调整 Logo 在胶囊中的位置",
                                                selected = LogoPosition.fromName(capsuleLogoPosition).displayName,
                                                options = LogoPosition.entries.map { it.name to it.displayName },
                                                onSelected = { capsuleLogoPosition = it },
                                            )
                                            Text(
                                                "当前：${LogoPreset.fromName(capsuleLogoPreset).displayName} · ${LogoPosition.fromName(capsuleLogoPosition).displayName}",
                                                color = textSecondary(),
                                                fontSize = 12.sp,
                                                modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 10.dp),
                                            )
                                        }
                                    }
                                }

                                SettingSection("设备与布局", collapsible = true, initiallyExpanded = true) {
                                    LiquidToggleRow(
                                        "自定义设备名称",
                                        capsuleModelEnabled,
                                        { capsuleModelEnabled = !capsuleModelEnabled },
                                        "替换默认机型名称",
                                    )
                                    AnimatedVisibility(
                                        visible = capsuleModelEnabled,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut(),
                                    ) {
                                        MiuixTextField(
                                            state = capsuleModelState,
                                            lineLimits = TextFieldLineLimits.SingleLine,
                                            inputTransformation = InputTransformation {
                                                if (length > 32) revertAllChanges()
                                            },
                                            label = "设备名称",
                                            useLabelAsPlaceholder = true,
                                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                                        )
                                    }
                                    SettingDivider()
                                    LiquidSliderRow(
                                        "胶囊大小",
                                        capsuleScale,
                                        0.6f..2.0f,
                                        "",
                                        valueLabel = String.format(java.util.Locale.ROOT, "%.2f×", capsuleScale),
                                    ) { capsuleScale = it }
                                    SettingDivider()
                                    SettingDropdownRow(
                                        title = "胶囊位置",
                                        subtitle = "选择水印在照片底部的位置",
                                        selected = when (capsulePos) {
                                            "center" -> "居中"
                                            "right" -> "靠右"
                                            else -> "靠左"
                                        },
                                        options = listOf("left" to "靠左", "center" to "居中", "right" to "靠右"),
                                        onSelected = { capsulePos = it },
                                    )
                                }
                            }
                        }

                        LiquidPage.Log -> {
                            val logScroll = rememberScrollState()
                            var logText by remember { mutableStateOf<List<String>>(emptyList()) }
                            var logRefreshId by remember { mutableIntStateOf(0) }
                            var logFilter by remember { mutableStateOf("ALL") }
                            var clearLogsDialog by remember { mutableStateOf(false) }
                            val logScope = rememberCoroutineScope()

                            fun isErrorLog(line: String) =
                                line.contains("ERROR", ignoreCase = true) || line.contains("E/LiquidFrame")

                            fun isWarningLog(line: String) =
                                line.contains("WARN", ignoreCase = true) || line.contains("W/LiquidFrame")

                            fun isInfoLog(line: String) =
                                line.contains("INFO", ignoreCase = true) || line.contains("I/LiquidFrame")

                            val logCounts = remember(logText) {
                                mapOf(
                                    "ALL" to logText.size,
                                    "INFO" to logText.count(::isInfoLog),
                                    "WARN" to logText.count(::isWarningLog),
                                    "ERROR" to logText.count(::isErrorLog),
                                )
                            }
                            val visibleLogText = remember(logText, logFilter) {
                                when (logFilter) {
                                    "INFO" -> logText.filter(::isInfoLog)
                                    "WARN" -> logText.filter(::isWarningLog)
                                    "ERROR" -> logText.filter(::isErrorLog)
                                    else -> logText
                                }
                            }
                            LaunchedEffect(logRefreshId) {
                                while (true) {
                                    logText = withContext(Dispatchers.IO) { LFLogger.readTail(200) }
                                    kotlinx.coroutines.delay(3_000)
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 760.dp)
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .verticalScroll(logScroll)
                                    .padding(PaddingValues(start = 18.dp, end = 18.dp, top = paddingValues.calculateTopPadding() + 30.dp, bottom = 24.dp + DockContentClearance)),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                OverlayDialog(
                                    show = clearLogsDialog,
                                    title = "清空运行日志？",
                                    summary = "清空当前缓存，并隐藏清理时间点之前的日志记录。不会更改模块配置或自定义预设。",
                                    onDismissRequest = { clearLogsDialog = false },
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        MiuixTextButton(
                                            text = "取消",
                                            onClick = { clearLogsDialog = false },
                                            modifier = Modifier.weight(1f),
                                        )
                                        MiuixTextButton(
                                            text = "清空日志",
                                            onClick = {
                                                logScope.launch {
                                                    val cleared = runCatching {
                                                        withContext(Dispatchers.IO) { LFLogger.clear() }
                                                    }.isSuccess
                                                    if (cleared) {
                                                        logText = emptyList()
                                                        logRefreshId++
                                                    }
                                                    Toast.makeText(
                                                        this@ConfigActivity,
                                                        if (cleared) "日志已清空" else "清空失败，请重试",
                                                        Toast.LENGTH_SHORT,
                                                    ).show()
                                                    clearLogsDialog = false
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = MiuixButtonDefaults.textButtonColors(textColor = LiquidColors.error),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    WorkspaceHeader(
                                        title = "运行日志",
                                        subtitle = "跟踪 Hook、渲染与 Root 配置写入",
                                        eyebrow = "DIAGNOSTICS",
                                        modifier = Modifier.weight(1f),
                                    )
                                    MaterialTextButton(onClick = { logRefreshId++ }) {
                                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Text("刷新", modifier = Modifier.padding(start = 6.dp))
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    LogFilterChip(
                                        label = "全部",
                                        count = logCounts["ALL"] ?: 0,
                                        selected = logFilter == "ALL",
                                        tint = LiquidColors.blue,
                                        modifier = Modifier.weight(1f),
                                        onClick = { logFilter = "ALL" },
                                    )
                                    LogFilterChip(
                                        label = "信息",
                                        count = logCounts["INFO"] ?: 0,
                                        selected = logFilter == "INFO",
                                        tint = LiquidColors.blue,
                                        modifier = Modifier.weight(1f),
                                        onClick = { logFilter = "INFO" },
                                    )
                                    LogFilterChip(
                                        label = "警告",
                                        count = logCounts["WARN"] ?: 0,
                                        selected = logFilter == "WARN",
                                        tint = LiquidColors.warning,
                                        modifier = Modifier.weight(1f),
                                        onClick = { logFilter = "WARN" },
                                    )
                                    LogFilterChip(
                                        label = "错误",
                                        count = logCounts["ERROR"] ?: 0,
                                        selected = logFilter == "ERROR",
                                        tint = LiquidColors.error,
                                        modifier = Modifier.weight(1f),
                                        onClick = { logFilter = "ERROR" },
                                    )
                                }
                                GlassCard {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        if (logText.isEmpty()) {
                                            Text(
                                                "等待日志…启动相机并触发一次拍摄后，这里会显示模块运行记录。",
                                                fontSize = 13.sp,
                                                color = textSecondary(),
                                            )
                                        } else if (visibleLogText.isEmpty()) {
                                            Text(
                                                "当前级别没有日志",
                                                fontSize = 13.sp,
                                                color = textSecondary(),
                                            )
                                        } else {
                                            visibleLogText.forEach { line ->
                                                Text(
                                                    line,
                                                    fontSize = 11.sp,
                                                    color = when {
                                                        isErrorLog(line) -> LiquidColors.error
                                                        isWarningLog(line) -> LiquidColors.warning
                                                        isInfoLog(line) -> LiquidColors.blue
                                                        else -> textSecondary()
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }
                                }
                                GlassCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("日志来源", fontSize = 14.sp, color = textPrimary(), fontWeight = FontWeight.Medium)
                                            Text("logcat -s LiquidFrame", fontSize = 11.sp, color = textSecondary())
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            MaterialTextButton(onClick = {
                                                val content = visibleLogText.takeLast(500).joinToString("\n")
                                                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("LiquidFrame Log", content))
                                                Toast.makeText(this@ConfigActivity, "日志已复制", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Text("复制")
                                            }
                                            MaterialTextButton(onClick = { clearLogsDialog = true }) {
                                                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Text("清空")
                                            }
                                        }
                                    }
                                }

                                SettingSection("维护与诊断", collapsible = true, initiallyExpanded = false) {
                                    SettingRow(
                                        title = "恢复全部默认值",
                                        subtitle = "重置模块开关、材质参数与胶囊布局",
                                        trailing = {
                                            Icon(Icons.Outlined.Refresh, contentDescription = null, tint = LiquidColors.blue, modifier = Modifier.size(20.dp))
                                        },
                                        onClick = { resetDefaultsDialog = true },
                                    )
                                    SettingDivider()
                                    SettingRow(
                                        title = "清除持久化配置",
                                        subtitle = "删除 Root 配置文件与自定义预设，此操作不可撤销",
                                        trailing = { Text("清除", color = LiquidColors.error, fontSize = 14.sp, fontWeight = FontWeight.Medium) },
                                        onClick = { clearConfigDialog = true },
                                    )
                                    SettingDivider()
                                    SettingRow(
                                        title = "复制完整诊断信息",
                                        subtitle = "包含版本、配置值与当前写入状态",
                                        trailing = {
                                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = LiquidColors.blue, modifier = Modifier.size(20.dp))
                                        },
                                        onClick = {
                                            val diagnostic = buildString {
                                                appendLine("LiquidFrame Diagnostic Log")
                                                appendLine("Version: " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")")
                                                appendLine("写入状态: " + writeStatus)
                                                appendLine()
                                                appendLine("--- 材质 ---")
                                                appendLine("enabled=" + enabled)
                                                appendLine("adaptive=" + adaptive)
                                                appendLine("preserveContent=" + preserveContent)
                                                appendLine("band=" + band)
                                                appendLine("amount=" + amount)
                                                appendLine("blur=" + blur)
                                                appendLine("lift=" + lift)
                                                appendLine("tint=" + tint)
                                                appendLine("rim=" + rim)
                                                appendLine("angle=" + angle)
                                                appendLine("depth=" + depth)
                                                appendLine("dispersion=" + dispersion)
                                                appendLine("--- 胶囊 ---")
                                                appendLine("capsuleEnabled=" + capsuleEnabled)
                                                appendLine("capsulePos=" + capsulePos)
                                                appendLine("capsuleModel=" + if (capsuleModelEnabled) capsuleModel else "(disabled)")
                                                appendLine("capsuleDatetime=" + capsuleShowDatetime)
                                                appendLine("capsuleExif=" + capsuleShowExif)
                                                appendLine("capsuleGps=" + capsuleShowGps)
                                                appendLine("capsuleLogo=" + capsuleShowLogo)
                                                appendLine("capsuleLogoPreset=" + capsuleLogoPreset)
                                                appendLine("capsuleLogoPosition=" + capsuleLogoPosition)
                                                appendLine("capsuleScale=" + capsuleScale)
                                            }
                                            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("LiquidFrame Diagnostic", diagnostic))
                                            Toast.makeText(context, "诊断信息已复制", Toast.LENGTH_SHORT).show()
                                        },
                                    )
                                }
                            }
                        }

                        LiquidPage.About -> AboutPage(
                            versionName = BuildConfig.VERSION_NAME,
                            versionCode = BuildConfig.VERSION_CODE,
                            onOpenLogs = { currentPage = LiquidPage.Log },
                            onRestartCamera = ::restartCamera,
                            modifier = Modifier.fillMaxSize(),
                        )
                     }
                        }
                    }
                }
                }
            }
        }
    }

    private fun restartCamera() {
        val restart = Intent("com.mouya.LiquidFrame.ACTION_RESTART_CAMERA")
            .setPackage("com.android.camera")
        try {
            sendBroadcast(restart)
        } catch (t: Exception) {
            Log.w(TAG, "restart broadcast failed: " + t.javaClass.simpleName)
        }
        for (pkg in arrayOf("com.android.camera", "com.miui.camera")) {
            try {
                packageManager.getApplicationInfo(pkg, 0)
                packageManager.javaClass
                    .getMethod("forceStopPackage", String::class.java)
                    .invoke(packageManager, pkg)
            } catch (t: Exception) {
                Log.w(TAG, "forceStopPackage $pkg failed: " + t.javaClass.simpleName)
            }
        }
        Toast.makeText(this, "已发送相机重启请求", Toast.LENGTH_SHORT).show()
    }

    private fun replaceDisplayedPreview(bitmap: Bitmap) {
        val previous = displayedPreviewBitmap
        displayedPreviewBitmap = bitmap
        if (previous != null && previous !== bitmap && !previous.isRecycled) {
            previous.recycle()
        }
    }

    private fun schedulePreview(callback: (Bitmap) -> Unit) {
        previewRunnable?.let(mainHandler::removeCallbacks)
        val scheduled = Runnable {
            val generation = previewGeneration.incrementAndGet()
            val source = previewSourcePhoto
            if (source == null || source.isRecycled) return@Runnable
            val copy = try { source.copy(Bitmap.Config.ARGB_8888, true) } catch (t: Throwable) {
                Log.w(TAG, "schedulePreview copy failed: ${t.javaClass.simpleName}: ${t.message}")
                null
            } ?: return@Runnable
            if (copy.width <= 0 || copy.height <= 0) {
                copy.recycle()
                return@Runnable
            }
            val params = ConfigStore.glassParams()
            val settings = ConfigStore.snapshot().toMap()
            previewExecutor.execute {

                if (generation != previewGeneration.get()) {
                    copy.recycle()
                    return@execute
                }
                renderPreview(copy, params, settings)
                mainHandler.post {
                    if (generation != previewGeneration.get() || isFinishing || isDestroyed) {
                        copy.recycle()
                        return@post
                    }
                    callback(copy)
                }
            }
        }
        previewRunnable = scheduled
        mainHandler.postDelayed(scheduled, 60L)
    }

    private fun settingBoolean(values: Map<String, String>, key: String, default: Boolean): Boolean =
        when (values[key]?.lowercase(Locale.US)) {
            "true", "1", "yes" -> true
            "false", "0", "no" -> false
            else -> default
        }

    private fun settingFloat(values: Map<String, String>, key: String, default: Float): Float =
        values[key]?.toFloatOrNull()?.takeIf { it.isFinite() } ?: default

    private fun renderPreview(bitmap: Bitmap, params: GlassParams, settings: Map<String, String>) {
        val width = bitmap.width
        val height = bitmap.height
        val shortSide = minOf(width, height)
        if (width < 160 || height < 160) return
        if (!settingBoolean(settings, ConfigStore.KEY_CAPSULE_ENABLED, true)) return

        val previewMeta = CapsuleRenderer.CaptureMeta(
            captureMillis = 1_792_657_488_000L,
            location = Location("preview").apply { latitude = 27.925; longitude = 118.549 },
            exif = CapsuleRenderer.ExifBits(100.0, 2.8, 1.0 / 461.0, 50),
        )
        val showLogo = settingBoolean(settings, ConfigStore.KEY_CAPSULE_LOGO, true)
        val logoPreset = LogoPreset.fromName(settings[ConfigStore.KEY_CAPSULE_LOGO_PRESET] ?: "Apple").name
        val logo = if (showLogo && logoPreset != "None") loadPreviewLogo(logoPreset) else null
        val options = CapsuleRenderer.Options(
            modelOverride = settings[ConfigStore.KEY_CAPSULE_MODEL]?.trim().orEmpty(),
            position = when (settings[ConfigStore.KEY_CAPSULE_POS]?.lowercase(Locale.US)) {
                "center" -> "center"
                "right" -> "right"
                else -> "left"
            },
            showDateTime = settingBoolean(settings, ConfigStore.KEY_CAPSULE_DATETIME, true),
            showExif = settingBoolean(settings, ConfigStore.KEY_CAPSULE_EXIF, true),
            showGps = settingBoolean(settings, ConfigStore.KEY_CAPSULE_GPS, true),
            scale = settingFloat(settings, ConfigStore.KEY_CAPSULE_SCALE, 1f).coerceIn(0.6f, 2f),
            showLogo = showLogo,
            logo = logo,
            logoPreset = logoPreset,
            logoPosition = settings[ConfigStore.KEY_CAPSULE_LOGO_POSITION]?.trim()?.uppercase(Locale.US) ?: "MIDDLE",
        )
        try {
            val lines = CapsuleRenderer.buildLines(options, previewMeta, shortSide)
            val metrics = CapsuleRenderer.measureCapsule(width, shortSide, options.scale, lines, options) ?: return
            val leftInset = (width * CapsuleRenderer.HORIZONTAL_EDGE_INSET_FRACTION).coerceAtLeast(1f)
            val left = when (options.position) {
                "right" -> width - leftInset - metrics.capsuleWidth
                "center" -> (width - metrics.capsuleWidth) * 0.5f
                else -> leftInset
            }.coerceIn(0f, (width - metrics.capsuleWidth).coerceAtLeast(0f))
            val bottomMargin = (shortSide * 0.016f).coerceIn(4f, shortSide * 0.06f)
            val top = height - bottomMargin - metrics.capsuleHeight
            val panel = PanelRect(left, top, metrics.capsuleWidth, metrics.capsuleHeight, metrics.capsuleHeight * 0.5f)
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

            if (settingBoolean(settings, ConfigStore.KEY_ENABLED, true)) {
                val tuned = GlassSceneTuner.resolveParams(pixels, width, height, panel, params).copy(preserveContent = false)
                val glassResult = LiquidGlassOptics.renderPanel(pixels, width, height, panel, tuned, panelIsOpaquePlate = false)
                if (glassResult.startsWith("skip")) {
                    Log.w(TAG, "preview render skipped: $glassResult")
                    return
                }
            }

            val textLayer = CapsuleRenderer.drawTextLayer(width, height, panel, metrics, CapsuleRenderer.TEXT_COLOR_WHITE)
                ?: return
            CapsuleRenderer.blendTextOver(pixels, textLayer)
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
            Log.d(TAG, "preview rendered: logo=$logoPreset, enabled=${settings[ConfigStore.KEY_ENABLED]}, panel=${metrics.capsuleWidth.toInt()}x${metrics.capsuleHeight.toInt()}")
        } catch (t: Throwable) {
            Log.w(TAG, "preview render failed: ${t.javaClass.simpleName}: ${t.message}")
        } finally {
            logo?.takeIf { !it.isRecycled }?.recycle()
        }
    }

    private fun loadPreviewLogo(name: String): Bitmap? {
        return try {
            val preset = LogoPreset.fromName(name)
            val source = when (preset) {
                LogoPreset.None -> return null
                LogoPreset.Apple -> {
                    val drawable = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.logo_apple)
                        ?: return LogoBitmapFactory.wordmark("Apple")
                    val w = drawable.intrinsicWidth.coerceAtLeast(64)
                    val h = drawable.intrinsicHeight.coerceAtLeast(64)
                    Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { bmp ->
                        val canvas = Canvas(bmp)
                        drawable.setBounds(0, 0, w, h)
                        drawable.draw(canvas)
                    }
                }
                LogoPreset.Leica -> assets.open("leica_logo.png").use { BitmapFactory.decodeStream(it) }
                LogoPreset.LeicaWhite -> assets.open("leica_wordmark_white.png").use { BitmapFactory.decodeStream(it) }
                LogoPreset.Xiaomi -> LogoBitmapFactory.wordmark("xiaomi")
                LogoPreset.Hasselblad -> LogoBitmapFactory.wordmark("HASSELBLAD")
                LogoPreset.Zeiss -> LogoBitmapFactory.wordmark("ZEISS")
            } ?: return null
            val normalized = LogoBitmapFactory.whiteSilhouette(source)
            if (normalized !== source) source.recycle()
            normalized
        } catch (_: Throwable) { null }
    }

    private fun loadAssetPreviewPhoto(): Bitmap? {
        return try {
            assets.open("background-a.jpg").use { stream ->
                val decoded = BitmapFactory.decodeStream(stream)
                if (decoded != null) {
                    val cropped = centreCrop(decoded, PREVIEW_W, PREVIEW_H)
                    if (decoded !== cropped) decoded.recycle()
                    cropped
                } else null
            }
        } catch (t: Throwable) {
            Log.w(TAG, "loadAssetPreviewPhoto failed: ${t.javaClass.simpleName}: ${t.message}")
            null
        }
    }

    private fun buildSamplePhoto(w: Int, h: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (y in 0 until h) {
            val t = y.toFloat() / h
            paint.color = Color.rgb((58 + 96 * t).toInt(), (110 + 66 * t).toInt(), (168 - 40 * t).toInt())
            canvas.drawRect(0f, y.toFloat(), w.toFloat(), y + 1f, paint)
        }
        paint.color = Color.rgb(255, 226, 158)
        canvas.drawCircle(w * 0.74f, h * 0.24f, h * 0.075f, paint)
        paint.strokeWidth = 1f
        for (i in -h until w step 11) {
            paint.color = if ((i / 11) % 2 == 0) Color.argb(46, 255, 255, 255) else Color.argb(30, 12, 18, 34)
            canvas.drawLine(i.toFloat(), 0f, (i + h).toFloat(), h.toFloat(), paint)
        }
        return bitmap
    }
}

@Composable
private fun HomeStatusCard(
    enabled: Boolean,
    version: String,
    background: ComposeColor,
    markColor: ComposeColor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = if (enabled) Icons.Outlined.CheckCircle else Icons.Outlined.Info,
            contentDescription = null,
            tint = markColor.copy(alpha = 0.82f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 20.dp, y = 22.dp)
                .size(112.dp),
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Top,
        ) {
            Text(
                if (enabled) "已启用" else "已关闭",
                color = textPrimary(),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "软件版本：$version",
                color = textPrimary(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun HomeStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(surfaceColor())
            .padding(14.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, color = textSecondary(), fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Text(
            value,
            color = textPrimary(),
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun HomeInfoRow(
    title: String,
    value: String,
    bottom: Boolean = true,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = if (bottom) 18.dp else 0.dp)) {
        Text(
            title,
            color = textPrimary(),
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            value.ifBlank { "未知" },
            color = textSecondary(),
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
