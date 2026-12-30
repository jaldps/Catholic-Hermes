package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The hue that leads in a bundled picture, looking first at its sides: they are what it melts into. */
object ImageHue {
    private val known = ConcurrentHashMap<String, Float>()

    /** 0–360, or null for a picture with hardly any colour. */
    suspend fun of(context: Context, asset: String): Float? {
        val hue = known[asset] ?: withContext(Dispatchers.Default) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.assets.open(asset).use { BitmapFactory.decodeStream(it, null, bounds) }
                val options = BitmapFactory.Options().apply { inSampleSize = (minOf(bounds.outWidth, bounds.outHeight) / 80).coerceAtLeast(1) }
                val picture = context.assets.open(asset).use { BitmapFactory.decodeStream(it, null, options) } ?: return@runCatching -1f
                lead(picture).also { picture.recycle() } ?: -1f
            }.getOrDefault(-1f)
        }.also { known[asset] = it }
        return hue.takeIf { it >= 0f }?.let(::warmed)
    }

    /** Dark golds and ochres turn olive; they go towards the brown of the flame, and the greens stay green. */
    internal fun warmed(hue: Float): Float = when (hue) {
        in 25f..60f -> 25f + (hue - 25f) * 9f / 35f
        in 60f..100f -> 34f + (hue - 60f) * 66f / 40f
        else -> hue
    }

    internal fun lead(picture: Bitmap): Float? {
        val weight = FloatArray(24); val sum = FloatArray(24)
        val hsv = FloatArray(3); val row = IntArray(picture.width)
        var pixels = 0f
        for (y in 0 until picture.height) {
            picture.getPixels(row, 0, picture.width, 0, y, picture.width, 1)
            for (x in row.indices) {
                Color.colorToHSV(row[x], hsv)
                val side = if (x < row.size / 5 || x >= row.size * 4 / 5) 3f else 1f
                pixels += side
                if (hsv[1] < 0.1f) continue
                val w = hsv[1] * (hsv[2] + 0.15f) * side
                val i = (hsv[0] / 15f).toInt().coerceIn(0, 23)
                weight[i] += w; sum[i] += hsv[0] * w
            }
        }
        val best = weight.indices.maxBy { weight[it] }
        // Black and white, or almost: the candle's own brown.
        return if (weight.sum() < pixels * 0.05f) null else sum[best] / weight[best]
    }
}
