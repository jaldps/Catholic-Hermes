package com.example.ui.screens

/**
 * PCM16 mono: one sample per frame. Capacity is the old allocation, not a latency
 * estimate. Only the active playback queue is shortened, never the capture reserve.
 */
internal object VoiceBuffer {
    const val BT_RATE = 16_000
    const val BT_BLOCK = BT_RATE / 200 // 5 ms
    const val BT_TARGET = BT_BLOCK * 2
    const val WIRED_FALLBACK_RATE = 48_000

    fun block(bluetooth: Boolean) = if (bluetooth) BT_BLOCK else 480
    fun recordBytes(rate: Int, minimum: Int) = maxOf(rate / 25 * Short.SIZE_BYTES, minimum)
    fun playbackBytes(rate: Int, minimum: Int) = maxOf(rate / 50 * Short.SIZE_BYTES, minimum)

    /**
     * Wired and USB: Android's own output rate (fast mixer path needs the sink's rate) and a block
     * of about 5 ms in whole HAL bursts. [outputRate] and [burst] come from AudioManager
     * PROPERTY_OUTPUT_SAMPLE_RATE / PROPERTY_OUTPUT_FRAMES_PER_BUFFER and may be missing or odd.
     */
    fun wired(outputRate: Int?, burst: Int?): MonitorPlan {
        val rate = outputRate?.takeIf { it == 44_100 || it == 48_000 } ?: WIRED_FALLBACK_RATE
        val fiveMs = rate / 200
        val tenMs = rate / 100
        val hal = burst?.takeIf { it in 32..rate / 50 }
        val block = when {
            hal == null -> fiveMs
            hal >= fiveMs -> hal
            else -> hal * maxOf(1, Math.round(fiveMs.toDouble() / hal).toInt())
        }.coerceAtMost(maxOf(tenMs, hal ?: 0))
        return MonitorPlan(rate, block, block * 2, rate / 4)
    }

    /**
     * Bluetooth. Classic headsets (SCO) keep Codex's 16 kHz and 5 ms blocks. An LE Audio headset
     * that reports 32 kHz on both its microphone and its output uses it (LC3 super-wideband);
     * otherwise 16 kHz. Latency of the radio link is outside the app's control.
     */
    fun bluetooth(leAudio: Boolean, inputRates: IntArray, outputRates: IntArray): MonitorPlan {
        val rate = if (leAudio && 32_000 in inputRates && 32_000 in outputRates) 32_000 else BT_RATE
        val block = rate / 200
        return MonitorPlan(rate, block, block * 2, rate / 4)
    }
}

/** Sample rate, frames per read/write, first playback-queue target and how often to check underruns. */
internal data class MonitorPlan(val rate: Int, val block: Int, val target: Int, val checkEvery: Int)

/**
 * Poll outside the per-sample loop. Never shrink a live track or drop samples.
 * Increase by one block after a starvation, or two for a burst of underruns.
 * Android may round the requested size up, so always use its returned frame count.
 */
internal open class MonitorQueue(
    private val original: Int,
    private val target: Int,
    private val step: Int,
    private val checkEvery: Int,
) {
    private var frames = original
    private var samplesUntilCheck = checkEvery
    private var lastUnderruns = -1

    /** Frames Android currently gives the playback queue. */
    val size: Int get() = frames

    fun start(resize: (Int) -> Int) {
        if (original > target) applySize(target, resize)
    }

    fun due(samples: Int): Boolean {
        if (frames >= original) return false
        samplesUntilCheck -= samples
        if (samplesUntilCheck > 0) return false
        samplesUntilCheck = checkEvery
        return true
    }

    fun observe(underruns: Int, resize: (Int) -> Int) {
        // First observation excludes startup whilst establishing the route with silence.
        if (lastUnderruns >= 0 && underruns > lastUnderruns && frames < original) {
            val blocks = (underruns - lastUnderruns).coerceAtMost(2)
            applySize(minOf(original, frames + blocks * step), resize)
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

/** Codex's Bluetooth queue (16 kHz SCO), kept with the same behaviour. */
internal class BluetoothQueue(original: Int) :
    MonitorQueue(original, VoiceBuffer.BT_TARGET, VoiceBuffer.BT_BLOCK, VoiceBuffer.BT_RATE / 4)

internal fun MonitorPlan.queue(original: Int) = MonitorQueue(original, target, block, checkEvery)

/**
 * Linear gain with a peak limiter (candidate for VOZA-07). Below the ceiling the voice is only scaled, so a
 * whisper is not distorted. A peak above the ceiling is caught on the same sample (no look-ahead, so no added
 * latency) and the reduction recovers over [releaseMs]. The ceiling is the same −6 dBFS as OratoryVoice.amplify.
 */
internal class VoiceLimiter(rate: Int, releaseMs: Int = 150) {
    private val release = (1.0 - Math.exp(-1.0 / (rate * releaseMs / 1000.0))).toFloat()
    private var reduction = 1f

    fun process(block: ShortArray, count: Int, gain: Int) {
        val g = gain.coerceIn(1, 8).toFloat()
        for (i in 0 until count) {
            val x = block[i] * g
            val a = kotlin.math.abs(x)
            val desired = if (a > CEILING) CEILING / a else 1f
            reduction = if (desired < reduction) desired else reduction + (desired - reduction) * release
            block[i] = (x * reduction).coerceIn(-CEILING, CEILING).toInt().toShort()
        }
    }

    companion object { const val CEILING = 16384f }
}
