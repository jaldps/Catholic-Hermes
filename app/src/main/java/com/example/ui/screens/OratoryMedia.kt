package com.example.ui.screens

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure rules behind «Mi oratorio»'s own photo and microphone, kept apart from the activity so a
 * plain JVM test can check them.
 */
internal object OratoryMedia {
    /** Longest side of the saved «Mi imagen». Larger photos are scaled down before saving. */
    const val MAX_SIDE = 2048

    /** The scene's only origin. Nothing else is ever granted the microphone. */
    const val SCENE_HOST = "oratory.invalid"

    /** WebView's name for the microphone (PermissionRequest.RESOURCE_AUDIO_CAPTURE). */
    const val AUDIO_CAPTURE = "android.webkit.resource.AUDIO_CAPTURE"

    /** Width and height that fit [w]×[h] inside [limit] on the long side, keeping the shape. */
    fun targetSize(w: Int, h: Int, limit: Int = MAX_SIDE): Pair<Int, Int> {
        require(w > 0 && h > 0) { "empty image" }
        val long = max(w, h)
        if (long <= limit) return w to h
        val scale = limit.toDouble() / long
        return (w * scale).roundToInt().coerceIn(1, limit) to (h * scale).roundToInt().coerceIn(1, limit)
    }

    /** Largest power-of-two subsampling that still leaves the long side at least [limit]. */
    fun sampleSize(w: Int, h: Int, limit: Int = MAX_SIDE): Int {
        val long = max(w, h)
        var sample = 1
        while (long / (sample * 2) >= limit) sample *= 2
        return sample
    }

    /** Only the scene, over https, asking for the microphone ([audio]) alone. */
    fun allowsCapture(scheme: String?, host: String?, resources: Array<String>, audio: String = AUDIO_CAPTURE): Boolean =
        scheme == "https" && host == SCENE_HOST && resources.isNotEmpty() && resources.all { it == audio }
}
