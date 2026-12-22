package com.example.ui.screens

import android.media.AudioDeviceInfo
import android.media.AudioRecord
import android.media.AudioTrack
import java.util.Collections
import java.util.concurrent.atomic.AtomicInteger
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.RealObject
import org.robolectric.shadows.ShadowAudioTrack

/**
 * Critic's audit shadows (docs/review/catholic1-2.7.2/AUDIO-LATENCY.md). They replace the hardware
 * with a synthetic microphone and a recording loudspeaker so the routing and safety rules of
 * OratoryVoice can be exercised on the JVM. They do not model physical latency, Bluetooth codecs or
 * the behaviour of a real audio HAL.
 */
@Implements(AudioRecord::class)
class CriticoShadowAudioRecord {
    @RealObject lateinit var real: AudioRecord

    companion object {
        /** Fills [size] samples at [offset] and returns the count (<= 0 simulates a failure). */
        @Volatile var source: (ShortArray, Int, Int) -> Int = { data, offset, size ->
            java.util.Arrays.fill(data, offset, offset + size, 0.toShort()); Thread.sleep(5); size
        }
        @Volatile var routed: AudioDeviceInfo? = null
        @Volatile var lastSampleRate = 0
        val started = AtomicInteger()
        val released = AtomicInteger()
        val reads = AtomicInteger()

        fun reset() {
            source = { data, offset, size -> java.util.Arrays.fill(data, offset, offset + size, 0.toShort()); Thread.sleep(5); size }
            routed = null; lastSampleRate = 0
            started.set(0); released.set(0); reads.set(0)
        }

        @JvmStatic @Implementation
        protected fun native_get_min_buff_size(sampleRateInHz: Int, channelCount: Int, audioFormat: Int): Int =
            sampleRateInHz / 50 * 2 * channelCount // 20 ms, a common order of magnitude; not a device value
    }

    @Implementation protected fun native_start(syncEvent: Int, sessionId: Int): Int {
        started.incrementAndGet(); lastSampleRate = real.sampleRate; return 0
    }

    @Implementation protected fun native_read_in_short_array(audioData: ShortArray, offsetInShorts: Int, sizeInShorts: Int, isBlocking: Boolean): Int {
        reads.incrementAndGet()
        return source(audioData, offsetInShorts, sizeInShorts)
    }

    @Implementation protected fun native_setInputDevice(deviceId: Int): Boolean = true

    @Implementation fun getRoutedDevice(): AudioDeviceInfo? = routed

    @Implementation protected fun native_stop() {}

    @Implementation protected fun native_release() { released.incrementAndGet() }
}

/** One AudioTrack write as the loudspeaker saw it. */
data class CriticoWrite(
    val atNanos: Long,
    val routedId: Int?,
    val playState: Int,
    val samples: ShortArray,
) {
    val peak: Int get() = samples.maxOfOrNull { kotlin.math.abs(it.toInt()) } ?: 0
}

@Implements(AudioTrack::class)
class CriticoShadowAudioTrack : ShadowAudioTrack() {
    @RealObject lateinit var track: AudioTrack

    companion object {
        val writes: MutableList<CriticoWrite> = Collections.synchronizedList(mutableListOf())
        @Volatile var routedNow: AudioDeviceInfo? = null
        @Volatile var bufferFrames = 0
        @Volatile var underruns = 0
        val resizeRequests: MutableList<Int> = Collections.synchronizedList(mutableListOf())
        @Volatile var acceptResize = false
        @Volatile var lastSampleRate = 0

        fun route(device: AudioDeviceInfo?) { routedNow = device; ShadowAudioTrack.setRoutedDevice(device) }

        fun reset() {
            writes.clear(); routedNow = null; bufferFrames = 0; underruns = 0
            resizeRequests.clear(); acceptResize = false; lastSampleRate = 0
            ShadowAudioTrack.resetTest()
        }
    }

    @Implementation protected fun native_write_short(audioData: ShortArray, offsetInShorts: Int, sizeInShorts: Int, format: Int, isBlocking: Boolean): Int {
        lastSampleRate = track.sampleRate
        writes.add(CriticoWrite(System.nanoTime(), routedNow?.id, track.playState, audioData.copyOfRange(offsetInShorts, offsetInShorts + sizeInShorts)))
        // A blocking write of 1 block takes about the block's duration on a real device.
        if (isBlocking && track.sampleRate > 0) Thread.sleep(maxOf(1L, sizeInShorts * 1000L / track.sampleRate / 2))
        return sizeInShorts
    }

    @Implementation protected fun native_setOutputDevice(deviceId: Int): Boolean = true

    @Implementation protected fun native_set_buffer_size_frames(bufferSizeInFrames: Int): Int {
        resizeRequests.add(bufferSizeInFrames)
        return if (acceptResize) { bufferFrames = bufferSizeInFrames; bufferSizeInFrames } else 0
    }

    @Implementation protected fun native_get_underrun_count(): Int = underruns
}
