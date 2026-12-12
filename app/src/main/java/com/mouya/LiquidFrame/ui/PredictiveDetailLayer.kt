package com.mouya.LiquidFrame.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PredictiveDetailLayer(
    visible: Boolean,
    onDismiss: () -> Unit,
    onProgress: (Float) -> Unit,
    content: @Composable () -> Unit,
) {
    val backProgress = remember { Animatable(1f) }
    val motion = remember { PredictiveBackMotionTracker() }
    val currentDismiss by rememberUpdatedState(onDismiss)
    val currentProgress by rememberUpdatedState(onProgress)

    LaunchedEffect(visible) {
        if (visible) backProgress.snapTo(1f)
        backProgress.animateTo(
            if (visible) 0f else 1f,
            tween(
                durationMillis = if (visible) DETAIL_ENTER_DURATION else DETAIL_EXIT_DURATION,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    LaunchedEffect(backProgress) {
        snapshotFlow { 1f - smootherStep(backProgress.value) }
            .collect { currentProgress(it) }
    }

    PredictiveBackHandler(enabled = visible && Build.VERSION.SDK_INT >= 34) { events ->
        motion.reset()
        var cancelled = false
        try {
            events.collect { event ->
                motion.update(event.progress)
                backProgress.snapTo(event.progress)
            }
        } catch (_: CancellationException) {
            cancelled = true
            backProgress.animateTo(
                0f,
                tween(PREDICTIVE_CANCEL_DURATION, easing = FastOutSlowInEasing),
            )
        }

        if (!cancelled) {
            val current = backProgress.value.coerceIn(0f, 1f)
            val duration = (PREDICTIVE_SETTLE_DURATION * (1f - current))
                .roundToInt()
                .coerceIn(PREDICTIVE_MIN_SETTLE_DURATION, PREDICTIVE_SETTLE_DURATION)
            backProgress.animateTo(
                1f,
                tween(
                    duration,
                    easing = predictiveSettleEasing(
                        releaseVelocity = motion.releaseVelocity(),
                        currentProgress = current,
                        targetProgress = 1f,
                        durationMillis = duration,
                    ),
                ),
            )
            currentDismiss()
        }
    }

    BackHandler(enabled = visible && Build.VERSION.SDK_INT < 34) {
        currentDismiss()
    }

    if (visible || backProgress.value < 0.999f) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val progress = backProgress.value.coerceIn(0f, 1f)
                    val depth = 1f - smootherStep(progress)
                    translationX = size.width * progress * DETAIL_TRANSLATION_FRACTION
                    scaleX = 1f - depth * BACKGROUND_SCALE_REDUCTION
                    scaleY = scaleX
                    alpha = 1f - progress * 0.08f
                },
        ) {
            content()
        }
    }
}

private class PredictiveBackMotionTracker(
    private val timeNanos: () -> Long = System::nanoTime,
) {
    private var lastProgress = 0f
    private var lastSampleNanos = Long.MIN_VALUE
    private var lastMovementNanos = Long.MIN_VALUE
    private var filteredVelocity = 0f

    fun reset() {
        lastProgress = 0f
        lastSampleNanos = timeNanos()
        lastMovementNanos = lastSampleNanos
        filteredVelocity = 0f
    }

    fun update(progress: Float) {
        val now = timeNanos()
        val delta = progress - lastProgress
        val elapsedNanos = now - lastSampleNanos
        if (elapsedNanos in 1..MAX_VELOCITY_SAMPLE_NANOS &&
            abs(delta) >= MOTION_EPSILON
        ) {
            if (delta > 0f) {
                val elapsedSeconds = elapsedNanos / NANOS_PER_SECOND
                val instantVelocity = (delta / elapsedSeconds).coerceIn(0f, MAX_TRACKED_VELOCITY)
                val blend = (elapsedSeconds / VELOCITY_FILTER_SECONDS)
                    .coerceIn(MIN_VELOCITY_BLEND, MAX_VELOCITY_BLEND)
                filteredVelocity += (instantVelocity - filteredVelocity) * blend
            } else {
                filteredVelocity = 0f
            }
            lastMovementNanos = now
        }
        lastProgress = progress
        lastSampleNanos = now
    }

    fun releaseVelocity(): Float {
        val idleNanos = (timeNanos() - lastMovementNanos).coerceAtLeast(0L)
        val retention = when {
            idleNanos <= FULL_MOMENTUM_IDLE_NANOS -> 1f
            idleNanos >= ZERO_MOMENTUM_IDLE_NANOS -> 0f
            else -> smootherStep(
                (ZERO_MOMENTUM_IDLE_NANOS - idleNanos).toFloat() /
                    (ZERO_MOMENTUM_IDLE_NANOS - FULL_MOMENTUM_IDLE_NANOS),
            )
        }
        return filteredVelocity * retention
    }
}

private fun predictiveSettleEasing(
    releaseVelocity: Float,
    currentProgress: Float,
    targetProgress: Float,
    durationMillis: Int,
): Easing {
    val remaining = (targetProgress - currentProgress).coerceAtLeast(MOTION_EPSILON)
    val slope = releaseVelocity * (durationMillis / 1_000f) / remaining
    val initialY = (EASING_INITIAL_X * slope).coerceIn(0f, MAX_INITIAL_EASING_Y)
    return CubicBezierEasing(EASING_INITIAL_X, initialY, 0.35f, 1f)
}

private fun smootherStep(progress: Float): Float {
    val value = progress.coerceIn(0f, 1f)
    return value * value * value * (value * (value * 6f - 15f) + 10f)
}

private const val DETAIL_ENTER_DURATION = 420
private const val DETAIL_EXIT_DURATION = 380
private const val PREDICTIVE_CANCEL_DURATION = 280
private const val PREDICTIVE_SETTLE_DURATION = 480
private const val PREDICTIVE_MIN_SETTLE_DURATION = 24
private const val DETAIL_TRANSLATION_FRACTION = 0.85f
private const val BACKGROUND_SCALE_REDUCTION = 0.035f
private const val MOTION_EPSILON = 0.0005f
private const val MAX_VELOCITY_SAMPLE_NANOS = 120_000_000L
private const val FULL_MOMENTUM_IDLE_NANOS = 40_000_000L
private const val ZERO_MOMENTUM_IDLE_NANOS = 160_000_000L
private const val NANOS_PER_SECOND = 1_000_000_000f
private const val VELOCITY_FILTER_SECONDS = 0.05f
private const val MIN_VELOCITY_BLEND = 0.2f
private const val MAX_VELOCITY_BLEND = 0.65f
private const val MAX_TRACKED_VELOCITY = 6f
private const val EASING_INITIAL_X = 0.30f
private const val MAX_INITIAL_EASING_Y = 0.42f
