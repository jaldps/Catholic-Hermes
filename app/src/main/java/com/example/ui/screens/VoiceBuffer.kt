package com.example.ui.screens

/**
 * PCM16 mono: one sample per frame. Capacity is the old allocation, not a latency
 * estimate. Only the active playback queue is shortened, never the capture reserve.
 */
internal object VoiceBuffer {
    const val BT_RATE = 16_000
    const val BT_BLOCK = BT_RATE / 200 // 5 ms
    const val BT_TARGET = BT_BLOCK * 2

    fun block(bluetooth: Boolean) = if (bluetooth) BT_BLOCK else 480
    fun recordBytes(rate: Int, minimum: Int) = maxOf(rate / 25 * Short.SIZE_BYTES, minimum)
    fun playbackBytes(rate: Int, minimum: Int) = maxOf(rate / 50 * Short.SIZE_BYTES, minimum)
}

/**
 * Poll outside the per-sample loop. Never shrink a live track or drop samples.
 * Increase by one block after a starvation, or two for a burst of underruns.
 * Android may round the requested size up, so always use its returned frame count.
 */
internal class BluetoothQueue(private val original: Int) {
    private var frames = original
    private var samplesUntilCheck = VoiceBuffer.BT_RATE / 4
    private var lastUnderruns = -1

    fun start(resize: (Int) -> Int) {
        if (original > VoiceBuffer.BT_TARGET) applySize(VoiceBuffer.BT_TARGET, resize)
    }

    fun due(samples: Int): Boolean {
        if (frames >= original) return false
        samplesUntilCheck -= samples
        if (samplesUntilCheck > 0) return false
        samplesUntilCheck = VoiceBuffer.BT_RATE / 4
        return true
    }

    fun observe(underruns: Int, resize: (Int) -> Int) {
        // First observation excludes startup whilst establishing the route with silence.
        if (lastUnderruns >= 0 && underruns > lastUnderruns && frames < original) {
            val blocks = (underruns - lastUnderruns).coerceAtMost(2)
            applySize(minOf(original, frames + blocks * VoiceBuffer.BT_BLOCK), resize)
        }
        lastUnderruns = underruns
    }

    private fun applySize(request: Int, resize: (Int) -> Int) {
        val actual = resize(request)
        frames = if (actual > 0) actual else {
            // Unsupported or rejected tuning: restore the conservative device default.
            if (request != original) resize(original)
            original
        }
    }
}
