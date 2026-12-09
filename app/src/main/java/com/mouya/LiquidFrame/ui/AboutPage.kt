package com.mouya.LiquidFrame.ui

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Canvas as NativeCanvas
import android.graphics.Color as NativeColor
import android.graphics.ColorFilter as NativeColorFilter
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.graphics.Typeface
import android.graphics.drawable.Drawable as NativeDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.net.Uri
import android.graphics.Paint as NativePaint
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import com.mouya.LiquidFrame.R
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.floor

private const val HERO_HEIGHT_FRACTION = 0.40f
private val BACKGROUND_FADE_DISTANCE = 280.dp
private const val WORDMARK_FADE_START_FRACTION = 0.20f
private const val WORDMARK_FADE_DISTANCE_FRACTION = 0.42f
private const val WORDMARK_FADE_SHRINK = 0.1f
private const val ANIMATION_FRAME_NANOS = 1_000_000_000L / 60L

@Composable
fun AboutPage(
    versionName: String,
    versionCode: Int,
    deviceModel: String,
    systemVersion: String,
    androidVersion: String,
    cameraVersion: String,
    xposedVersion: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val dark = isDark()
    val isPad = configuration.screenWidthDp >= 600
    val heroHeight = configuration.screenHeightDp.dp * HERO_HEIGHT_FRACTION
    val heroHeightPx = with(density) { heroHeight.toPx() }
    val backgroundFadeDistance = with(density) { BACKGROUND_FADE_DISTANCE.toPx() }
    val wordmarkFadeStart = heroHeightPx * WORDMARK_FADE_START_FRACTION
    val wordmarkFadeDistance = heroHeightPx * WORDMARK_FADE_DISTANCE_FRACTION
    val scrollOffset = scrollState.value.toFloat()
    val reachedListEnd = !scrollState.canScrollForward && scrollState.maxValue > 0
    val backgroundAlpha = if (reachedListEnd) 0f else
        1f - (scrollOffset / backgroundFadeDistance).coerceIn(0f, 1f)
    val wordmarkProgress = if (reachedListEnd) 1f else
        ((scrollOffset - wordmarkFadeStart) / wordmarkFadeDistance).coerceIn(0f, 1f)
    val wordmarkAlpha = 1f - wordmarkProgress
    val wordmarkScale = 1f - wordmarkProgress * WORDMARK_FADE_SHRINK

    val preset = remember(isPad, dark) { miuixOs3Preset(isPad, dark) }
    val colorStage = rememberMiuixColorStage(preset)
    val animationClock = rememberAboutAnimationClock(
        playing = backgroundAlpha > 0f && Build.VERSION.SDK_INT >= 33,
    )
    val pageBackdrop = rememberLayerBackdrop()

    Box(modifier = modifier.fillMaxSize()) {
        AboutBackground(
            dark = dark,
            backdrop = pageBackdrop,
            preset = preset,
            colorStageState = colorStage,
            animationClock = animationClock,
            backgroundAlpha = backgroundAlpha,
        )
        CompositionLocalProvider(LocalLiquidBackdrop provides pageBackdrop) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .align(Alignment.TopCenter)
                    .verticalScroll(scrollState)
                    .padding(start = 18.dp, end = 18.dp, top = 136.dp, bottom = 24.dp + DockContentClearance),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AboutHero(
                    dark = dark,
                    animationTime = animationClock.time,
                    logoAlpha = wordmarkAlpha,
                    logoScale = wordmarkScale,
                    versionName = versionName,
                    versionCode = versionCode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroHeight),
                )

                GlassCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/mouya-q")),
                                    )
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.developer_avatar),
                            contentDescription = "mouya-q",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color.White.copy(alpha = 0.68f), CircleShape),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                "mouya-q",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = textPrimary(),
                            )
                            Text(
                                "github.com/mouya-q",
                                fontSize = 14.sp,
                                color = textSecondary(),
                            )
                        }
                        Icon(
                            Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = textSecondary(),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                GlassCard {
                    AboutInfoRow(deviceModel, "设备型号")
                    SettingDivider()
                    AboutInfoRow(androidVersion, "Android 版本")
                    SettingDivider()
                    AboutInfoRow(systemVersion, "HyperOS 版本")
                    SettingDivider()
                    AboutInfoRow(cameraVersion, "相机版本")
                    SettingDivider()
                    AboutInfoRow(xposedVersion, "LSPosed 管理器")
                }
            }
        }
    }
}

@Composable
private fun AboutInfoRow(value: String, label: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            value.ifBlank { "未检测到" },
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            color = textPrimary(),
        )
        Text(
            label,
            fontSize = 13.sp,
            color = textSecondary(),
        )
    }
}

@Composable
private fun AboutBackground(
    dark: Boolean,
    backdrop: com.kyant.backdrop.backdrops.LayerBackdrop,
    preset: MiuixOs3Preset,
    colorStageState: State<Float>,
    animationClock: AboutAnimationClock,
    backgroundAlpha: Float,
) {
    val colorStage = colorStageState.value
    val animationTime = animationClock.time
    val renderer = remember { MiuixOs3BackgroundRenderer() }
    Canvas(Modifier.layerBackdrop(backdrop).fillMaxSize()) {
        drawRect(if (dark) Color(0xFF0B0B0D) else Color(0xFFF8F8FC))
        if (Build.VERSION.SDK_INT >= 33 && backgroundAlpha > 0f) {
            drawIntoCanvas { canvas ->
                renderer.draw(
                    canvas = canvas.nativeCanvas,
                    width = size.width,
                    height = size.height,
                    animationTime = animationTime,
                    preset = preset,
                    colorStage = colorStage,
                    alpha = backgroundAlpha,
                )
            }
        }
    }
}

@Composable
private fun AboutHero(
    dark: Boolean,
    animationTime: Float,
    logoAlpha: Float,
    logoScale: Float,
    versionName: String,
    versionCode: Int,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { BrandHeaderView(it) },
        update = { it.configure(dark, "$versionName ($versionCode)", animationTime) },
        modifier = modifier.graphicsLayer {
            alpha = logoAlpha
            scaleX = logoScale
            scaleY = logoScale
        },
    )
}

private class BrandHeaderView(context: Context) : FrameLayout(context) {
    private val logo = BrandBlendImageView(context)
    private val wordmark = BrandBlendImageView(context)
    private val version = TextView(context).apply {
        gravity = Gravity.CENTER
        textSize = 14f
        typeface = Typeface.create(typeface, Typeface.BOLD)
        includeFontPadding = false
    }

    private var rootBlurReady = false
    private var lastVersionText = ""

    private val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        clipChildren = false
        clipToPadding = false

        val iconTile = FrameLayout(context).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF7064C8.toInt(), 0xFFAE73BD.toInt()),
            ).apply {
                cornerRadius = dp(28f).toFloat()
            }
            clipToOutline = true
            addView(
                logo,
                LayoutParams(dp(112f), dp(112f), Gravity.CENTER),
            )
        }
        addView(iconTile, LinearLayout.LayoutParams(dp(112f), dp(112f)))

        val availableWidth = resources.displayMetrics.widthPixels - dp(36f)
        val wordmarkWidth = minOf(dp(280f), (availableWidth * .78f).toInt())
        addView(
            wordmark,
            LinearLayout.LayoutParams(wordmarkWidth, dp(52f)).apply {
                topMargin = dp(14f)
            },
        )
        addView(
            version,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply {
                topMargin = dp(18f)
            },
        )
    }

    init {
        alpha = .85f
        clipChildren = false
        clipToPadding = false
        addView(
            content,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER,
            ),
        )

        logo.setBlendDrawable(
            context.getDrawable(R.drawable.ic_liquidframe_foreground)!!.mutate().apply {
                setTint(NativeColor.WHITE)
            },
            false,
        )
        wordmark.setBlendDrawable(BrandWordmarkDrawable(context), false)
    }

    fun configure(dark: Boolean, versionText: String, animationTime: Float) {
        if (!rootBlurReady) {
            enableRootBlur()
            rootBlurReady = true
        }
        logo.setThemeDark(dark)
        wordmark.setThemeDark(dark)
        if (lastVersionText != versionText) {
            version.text = versionText
            lastVersionText = versionText
        }
        version.setTextColor(
            if (dark) NativeColor.argb(198, 255, 255, 255)
            else NativeColor.argb(198, 17, 17, 19),
        )
        logo.refreshBlendFrame(animationTime)
        wordmark.refreshBlendFrame(animationTime)
    }

    private fun enableRootBlur() {
        runCatching {
            View::class.java.getMethod("setMiBackgroundBlurMode", Int::class.javaPrimitiveType)
                .invoke(this, 1)
            View::class.java.getMethod("setMiBackgroundBlurRadius", Int::class.javaPrimitiveType)
                .invoke(this, dp(50f))
            View::class.java.getMethod("setMiViewBlurMode", Int::class.javaPrimitiveType)
                .invoke(this, 0)
        }
    }

    private fun dp(value: Float): Int =
        (value * resources.displayMetrics.density + .5f).toInt()
}

private class BrandBlendImageView(context: Context) : ImageView(context) {
    private var darkTheme = false
    private var lastBlendFrame = -1f

    init {
        scaleType = ScaleType.FIT_CENTER
    }

    fun setBlendDrawable(drawable: NativeDrawable, dark: Boolean) {
        background = drawable
        darkTheme = dark
        applyBlend()
    }

    fun setThemeDark(dark: Boolean) {
        if (darkTheme == dark) return
        darkTheme = dark
        applyBlend()
    }

    fun refreshBlendFrame(frame: Float) {
        if (frame == lastBlendFrame) return
        lastBlendFrame = frame
        background?.invalidateSelf()
        applyBlend()
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        applyBlend()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyBlend()
    }

    private fun applyBlend() {
        val colors = if (darkTheme) {
            intArrayOf(0xE6A1A1A1.toInt(), 0x4DE6E6E6, 0xFF1AF500.toInt())
        } else {
            intArrayOf(0xCC4A4A4A.toInt(), 0xFF4F4F4F.toInt(), 0xFF1AF200.toInt())
        }
        val modes = intArrayOf(if (darkTheme) 18 else 19, 100, 106)
        val applied = runCatching {
            View::class.java.getMethod("setMiViewBlurMode", Int::class.javaPrimitiveType)
                .invoke(this, 3)
            runCatching {
                View::class.java.getMethod("clearMiBackgroundBlendColor").invoke(this)
            }
            val addColor = View::class.java.getMethod(
                "addMiBackgroundBlendColor",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
            )
            colors.indices.forEach { index ->
                addColor.invoke(this, colors[index], modes[index])
            }
        }.isSuccess

        backgroundTintList = if (applied) {
            null
        } else {
            ColorStateList.valueOf(
                if (darkTheme) NativeColor.argb(217, 185, 180, 200)
                else NativeColor.argb(204, 74, 74, 74),
            )
        }
    }
}

private class BrandWordmarkDrawable(context: Context) : NativeDrawable() {
    private val label = "LiquidFrame"
    private val paint = NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
        color = NativeColor.WHITE
        textSize = 38f * context.resources.displayMetrics.scaledDensity
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private val metrics = paint.fontMetrics
    private val contentWidth = paint.measureText(label).coerceAtLeast(1f)
    private val contentHeight = (metrics.descent - metrics.ascent).coerceAtLeast(1f)

    override fun draw(canvas: NativeCanvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return
        canvas.save()
        canvas.translate(b.left.toFloat(), b.top.toFloat())
        canvas.scale(b.width() / contentWidth, b.height() / contentHeight)
        canvas.drawText(label, 0f, -metrics.ascent, paint)
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: NativeColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Android")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}


private class AboutAnimationClock {
    var time by mutableFloatStateOf(0f)
}

@Composable
private fun rememberAboutAnimationClock(playing: Boolean): AboutAnimationClock {
    val clock = remember { AboutAnimationClock() }
    LaunchedEffect(clock, playing) {
        if (!playing) return@LaunchedEffect
        val startOffset = clock.time
        val origin = withFrameNanos { it }
        var lastEmit = origin
        while (true) {
            withFrameNanos { now ->
                if (now - lastEmit >= ANIMATION_FRAME_NANOS) {
                    clock.time = startOffset + (now - origin) / 1_000_000_000f
                    lastEmit = now
                }
            }
        }
    }
    return clock
}

// HyperOS 3 gradient presets.
private data class MiuixOs3Preset(
    val points: FloatArray,
    val colors1: FloatArray,
    val colors2: FloatArray,
    val colors3: FloatArray,
    val colorInterpPeriod: Float,
    val lightOffset: Float,
    val saturateOffset: Float,
    val pointOffset: Float,
)

private val OS3_PHONE_LIGHT = MiuixOs3Preset(
    points = floatArrayOf(0.8f, 0.2f, 1.0f, 0.8f, 0.9f, 1.0f, 0.2f, 0.9f, 1.0f, 0.2f, 0.2f, 1.0f),
    colors1 = floatArrayOf(1.0f, 0.9f, 0.94f, 1.0f, 1.0f, 0.84f, 0.89f, 1.0f, 0.97f, 0.73f, 0.82f, 1.0f, 0.64f, 0.65f, 0.98f, 1.0f),
    colors2 = floatArrayOf(0.58f, 0.74f, 1.0f, 1.0f, 1.0f, 0.9f, 0.93f, 1.0f, 0.74f, 0.76f, 1.0f, 1.0f, 0.97f, 0.77f, 0.84f, 1.0f),
    colors3 = floatArrayOf(0.98f, 0.86f, 0.9f, 1.0f, 0.6f, 0.73f, 0.98f, 1.0f, 0.92f, 0.93f, 1.0f, 1.0f, 0.56f, 0.69f, 1.0f, 1.0f),
    colorInterpPeriod = 5.0f,
    lightOffset = 0.1f,
    saturateOffset = 0.2f,
    pointOffset = 0.2f,
)

private val OS3_PHONE_DARK = MiuixOs3Preset(
    points = floatArrayOf(0.8f, 0.2f, 1.0f, 0.8f, 0.9f, 1.0f, 0.2f, 0.9f, 1.0f, 0.2f, 0.2f, 1.0f),
    colors1 = floatArrayOf(0.2f, 0.06f, 0.88f, 0.4f, 0.3f, 0.14f, 0.55f, 0.5f, 0.0f, 0.64f, 0.96f, 0.5f, 0.11f, 0.16f, 0.83f, 0.4f),
    colors2 = floatArrayOf(0.07f, 0.15f, 0.79f, 0.5f, 0.62f, 0.21f, 0.67f, 0.5f, 0.06f, 0.25f, 0.84f, 0.5f, 0.0f, 0.2f, 0.78f, 0.5f),
    colors3 = floatArrayOf(0.58f, 0.3f, 0.74f, 0.4f, 0.27f, 0.18f, 0.6f, 0.5f, 0.66f, 0.26f, 0.62f, 0.5f, 0.12f, 0.16f, 0.7f, 0.6f),
    colorInterpPeriod = 8.0f,
    lightOffset = 0.0f,
    saturateOffset = 0.17f,
    pointOffset = 0.4f,
)

private val OS3_PAD_LIGHT = MiuixOs3Preset(
    points = floatArrayOf(0.8f, 0.2f, 1.0f, 0.8f, 0.9f, 1.0f, 0.2f, 0.9f, 1.0f, 0.2f, 0.2f, 1.0f),
    colors1 = floatArrayOf(0.99f, 0.77f, 0.86f, 1.0f, 0.74f, 0.76f, 1.0f, 1.0f, 0.72f, 0.74f, 1.0f, 1.0f, 0.98f, 0.76f, 0.8f, 1.0f),
    colors2 = floatArrayOf(0.66f, 0.75f, 1.0f, 1.0f, 1.0f, 0.86f, 0.91f, 1.0f, 0.74f, 0.76f, 1.0f, 1.0f, 0.97f, 0.77f, 0.84f, 1.0f),
    colors3 = floatArrayOf(0.97f, 0.79f, 0.85f, 1.0f, 0.65f, 0.68f, 0.98f, 1.0f, 0.66f, 0.77f, 1.0f, 1.0f, 0.72f, 0.73f, 0.98f, 1.0f),
    colorInterpPeriod = 7.0f,
    lightOffset = 0.1f,
    saturateOffset = 0.2f,
    pointOffset = 0.2f,
)

private val OS3_PAD_DARK = MiuixOs3Preset(
    points = floatArrayOf(0.8f, 0.2f, 1.0f, 0.8f, 0.9f, 1.0f, 0.2f, 0.9f, 1.0f, 0.2f, 0.2f, 1.0f),
    colors1 = floatArrayOf(0.66f, 0.26f, 0.62f, 0.4f, 0.06f, 0.25f, 0.84f, 0.5f, 0.0f, 0.64f, 0.96f, 0.5f, 0.14f, 0.18f, 0.55f, 0.5f),
    colors2 = floatArrayOf(0.07f, 0.15f, 0.79f, 0.5f, 0.11f, 0.16f, 0.83f, 0.5f, 0.06f, 0.25f, 0.84f, 0.5f, 0.66f, 0.26f, 0.62f, 0.5f),
    colors3 = floatArrayOf(0.58f, 0.3f, 0.74f, 0.5f, 0.11f, 0.16f, 0.83f, 0.5f, 0.66f, 0.26f, 0.62f, 0.5f, 0.27f, 0.18f, 0.6f, 0.6f),
    colorInterpPeriod = 7.0f,
    lightOffset = 0.0f,
    saturateOffset = 0.0f,
    pointOffset = 0.2f,
)

private fun miuixOs3Preset(isPad: Boolean, dark: Boolean): MiuixOs3Preset = when {
    isPad && dark -> OS3_PAD_DARK
    isPad -> OS3_PAD_LIGHT
    dark -> OS3_PHONE_DARK
    else -> OS3_PHONE_LIGHT
}

@Composable
private fun rememberMiuixColorStage(preset: MiuixOs3Preset): State<Float> {
    val stage = remember { Animatable(0f) }
    LaunchedEffect(preset) {
        val animatesColors = preset.colors1 !== preset.colors2 || preset.colors2 !== preset.colors3
        if (!animatesColors) return@LaunchedEffect
        var targetStage = floor(stage.value) + 1f
        while (isActive) {
            delay((preset.colorInterpPeriod * 500f).toLong())
            stage.animateTo(
                targetValue = targetStage,
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 35f),
            )
            targetStage += 1f
        }
    }
    return remember(stage) { derivedStateOf { stage.value } }
}

private fun colorsForCycleIndex(preset: MiuixOs3Preset, index: Int): FloatArray = when (index.mod(4)) {
    1 -> preset.colors1
    3 -> preset.colors3
    else -> preset.colors2
}

private fun interpolateMiuixColors(
    preset: MiuixOs3Preset,
    stage: Float,
    output: FloatArray,
): FloatArray {
    val base = stage.toInt()
    val fraction = stage - base
    val start = colorsForCycleIndex(preset, base)
    val end = colorsForCycleIndex(preset, base + 1)
    for (index in 0 until 16) {
        output[index] = start[index] + (end[index] - start[index]) * fraction
    }
    return output
}

private fun interpolateMiuixColors(preset: MiuixOs3Preset, stage: Float): FloatArray =
    interpolateMiuixColors(preset, stage, FloatArray(16))

private class MiuixOs3BackgroundRenderer {
    private val api33Renderer = if (Build.VERSION.SDK_INT >= 33) {
        runCatching { Api33Renderer() }.getOrNull()
    } else {
        null
    }

    fun draw(
        canvas: android.graphics.Canvas,
        width: Float,
        height: Float,
        animationTime: Float,
        preset: MiuixOs3Preset,
        colorStage: Float,
        alpha: Float,
    ) {
        api33Renderer?.draw(canvas, width, height, animationTime, preset, colorStage, alpha)
    }

    @Suppress("NewApi")
    private class Api33Renderer {
        private val shader = RuntimeShader(MIUIX_OS3_FRAGMENT_SHADER)
        private val paint = NativePaint(NativePaint.ANTI_ALIAS_FLAG)
        private val resolution = FloatArray(2)
        private val bounds = FloatArray(4)
        private val animatedPoints = FloatArray(8)
        private val interpolatedColors = FloatArray(16)

        fun draw(
            canvas: android.graphics.Canvas,
            width: Float,
            height: Float,
            animationTime: Float,
            preset: MiuixOs3Preset,
            colorStage: Float,
            alpha: Float,
        ) {
            if (width <= 0f || height <= 0f) return

            resolution[0] = width
            resolution[1] = height
            shader.setFloatUniform("uResolution", resolution)
            shader.setFloatUniform("uTranslateY", 0f)
            shader.setFloatUniform("uNoiseScale", 1.5f)
            shader.setFloatUniform("uPointRadiusMulti", 1f)
            shader.setFloatUniform("uAlphaMulti", 1f)
            shader.setFloatUniform("uAnimTime", animationTime)
            shader.setFloatUniform("uLightOffset", preset.lightOffset)
            shader.setFloatUniform("uSaturateOffset", preset.saturateOffset)
            shader.setFloatUniform("uPoints", preset.points)

            val drawHeight = height * 0.5f
            val heightRatio = drawHeight / height
            bounds[0] = 0f
            bounds[2] = 1f
            if (width <= height) {
                bounds[1] = 1f - heightRatio
                bounds[3] = heightRatio
            } else {
                val aspectRatio = width / height
                val contentCenterY = 1f - heightRatio / 2f
                bounds[1] = contentCenterY - aspectRatio / 2f
                bounds[3] = aspectRatio
            }
            shader.setFloatUniform("uBound", bounds)
            for (i in 0 until 4) {
                val sourceX = preset.points[i * 3]
                val sourceY = preset.points[i * 3 + 1]
                val animatedX = sourceX + kotlin.math.sin(animationTime + sourceY) * preset.pointOffset
                val animatedY = sourceY + kotlin.math.cos(animationTime + animatedX) * preset.pointOffset
                animatedPoints[i * 2] = animatedX
                animatedPoints[i * 2 + 1] = animatedY
            }
            shader.setFloatUniform("uPointsAnim", animatedPoints)
            interpolateMiuixColors(preset, colorStage, interpolatedColors)
            shader.setFloatUniform("uColors", interpolatedColors)

            paint.shader = shader
            paint.alpha = (alpha.coerceIn(0f, 1f) * 255f).toInt()
            canvas.drawRect(0f, 0f, width, height, paint)
        }
    }
}


private val MIUIX_OS3_FRAGMENT_SHADER = """
uniform float2 uResolution;
uniform float uAnimTime;
uniform float4 uBound;
uniform float uTranslateY;
uniform float3 uPoints[4];
uniform float2 uPointsAnim[4];
uniform float4 uColors[4];
uniform float uAlphaMulti;
uniform float uNoiseScale;
uniform float uPointRadiusMulti;
uniform float uSaturateOffset;
uniform float uLightOffset;

float3 rgb2hsv(float3 c) {
    float4 K = float4(0.0, -1.0 / 3.0, 2.0 / 3.0, -1.0);
    float4 p = mix(float4(c.bg, K.wz), float4(c.gb, K.xy), step(c.b, c.g));
    float4 q = mix(float4(p.xyw, c.r), float4(c.r, p.yzx), step(p.x, c.r));
    float d = q.x - min(q.w, q.y);
    float e = 1.0e-10;
    return float3(abs(q.z + (q.w - q.y) / (6.0 * d + e)), d / (q.x + e), q.x);
}

float3 hsv2rgb(float3 c) {
    float4 K = float4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    float3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

float hash2(float2 p) {
    float3 p3 = fract(float3(p.x, p.y, p.x) * 0.13);
    p3 += dot(p3, p3.yzx + 3.333);
    return fract((p3.x + p3.y) * p3.z);
}

float perlin(float2 x) {
    float2 i = floor(x);
    float2 f = fract(x);
    float a = hash2(i);
    float b = hash2(i + float2(1.0, 0.0));
    float c = hash2(i + float2(0.0, 1.0));
    float d = hash2(i + float2(1.0, 1.0));
    float2 u = f * f * (3.0 - 2.0 * f);
    return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;
}

float gradientNoise(float2 uv) {
    return fract(52.9829189 * fract(dot(uv, float2(0.06711056, 0.00583715))));
}

float4 mixBlob(float4 color, float4 source, float2 uv, float2 point, float radius) {
    float4 premultiplied = float4(source.rgb * source.a, source.a);
    float pct = 1.0 - smoothstep(0.0, radius, distance(uv, point));
    color.rgb = mix(color.rgb, premultiplied.rgb, pct);
    color.a = mix(color.a, premultiplied.a, pct);
    return color;
}

half4 main(float2 fragCoord) {
    float2 normalizedUv = float2(fragCoord.x / uResolution.x, 1.0 - fragCoord.y / uResolution.y);
    float2 uv = normalizedUv - float2(0.0, uTranslateY);
    uv = (uv - uBound.xy) / uBound.zw;

    float noiseValue = perlin(normalizedUv * uNoiseScale + float2(-uAnimTime, -uAnimTime));
    float4 color = float4(0.0);
    color = mixBlob(color, uColors[0], uv, uPointsAnim[0], uPoints[0].z * uPointRadiusMulti);
    color = mixBlob(color, uColors[1], uv, uPointsAnim[1], uPoints[1].z * uPointRadiusMulti);
    color = mixBlob(color, uColors[2], uv, uPointsAnim[2], uPoints[2].z * uPointRadiusMulti);
    color = mixBlob(color, uColors[3], uv, uPointsAnim[3], uPoints[3].z * uPointRadiusMulti);

    float oppositeNoise = smoothstep(0.0, 1.0, noiseValue);
    color.rgb /= max(color.a, 0.0001);
    float3 hsv = rgb2hsv(color.rgb);
    hsv.y = mix(hsv.y, 0.0, oppositeNoise * uSaturateOffset);
    color.rgb = hsv2rgb(hsv);
    color.rgb += oppositeNoise * uLightOffset;

    color.a = clamp(color.a, 0.0, 1.0) * uAlphaMulti;
    color += (1.0 / 255.0) * gradientNoise(fragCoord) - (0.5 / 255.0);
    return half4(color.rgb * color.a, color.a);
}
"""