package com.mouya.LiquidFrame.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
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

@Composable
fun PredictiveDetailLayer(
    visible: Boolean,
    onDismiss: () -> Unit,
    onProgress: (Float) -> Unit,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val currentDismiss by rememberUpdatedState(onDismiss)
    val currentProgress by rememberUpdatedState(onProgress)

    LaunchedEffect(visible) {
        progress.animateTo(
            if (visible) 1f else 0f,
            tween(
                durationMillis = if (visible) 420 else 360,
                easing = FastOutSlowInEasing,
            ),
        )
    }
    LaunchedEffect(progress) {
        snapshotFlow { progress.value }.collect { currentProgress(it) }
    }

    PredictiveBackHandler(enabled = visible && Build.VERSION.SDK_INT >= 34) { events ->
        var cancelled = false
        try {
            events.collect { event -> progress.snapTo(1f - event.progress) }
        } catch (_: CancellationException) {
            cancelled = true
            progress.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
        }
        if (!cancelled) {
            progress.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
            currentDismiss()
        }
    }

    BackHandler(enabled = visible && Build.VERSION.SDK_INT < 34) {
        currentDismiss()
    }

    if (visible || progress.value > 0.001f) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val fraction = progress.value.coerceIn(0f, 1f)
                    translationX = size.width * (1f - fraction) * 0.12f
                    alpha = fraction
                    scaleX = 0.985f + fraction * 0.015f
                    scaleY = scaleX
                },
        ) {
            content()
        }
    }
}
