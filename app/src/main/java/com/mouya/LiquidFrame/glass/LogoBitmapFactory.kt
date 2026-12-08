package com.mouya.LiquidFrame.glass

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface

object LogoBitmapFactory {
    fun wordmark(label: String): Bitmap {
        val bitmap = Bitmap.createBitmap(512, 128, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(
                if (label == "HASSELBLAD") "sans-serif" else "sans-serif-medium",
                Typeface.NORMAL,
            )
            textSize = when {
                label.length > 8 -> 43f
                label.length > 5 -> 54f
                else -> 68f
            }
            if (label == "ZEISS") letterSpacing = 0.06f
        }
        val metrics = paint.fontMetrics
        Canvas(bitmap).drawText(
            label,
            bitmap.width * 0.5f,
            bitmap.height * 0.5f - (metrics.ascent + metrics.descent) * 0.5f,
            paint,
        )
        return bitmap
    }

    fun whiteSilhouette(source: Bitmap): Bitmap {
        if (source.isRecycled || source.width <= 0 || source.height <= 0) return source
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels, 0, width, 0, 0, width, height)
        var changed = false
        for (i in pixels.indices) {
            val alpha = pixels[i] ushr 24
            val next = (alpha shl 24) or 0x00FFFFFF
            if (pixels[i] != next) changed = true
            pixels[i] = next
        }
        if (!changed) return source
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
            it.setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }
}
