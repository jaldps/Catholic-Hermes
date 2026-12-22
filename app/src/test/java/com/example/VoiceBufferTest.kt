package com.example

import com.example.ui.screens.BluetoothQueue
import com.example.ui.screens.OratoryVoice
import com.example.ui.screens.VoiceBuffer
import org.junit.Assert.*
import org.junit.Test

class VoiceBufferTest {
    @Test fun smallerBluetoothBlocksKeepTheOriginalSafetyReserveAndWiredFormat() {
        assertEquals(80, VoiceBuffer.block(true))
        assertEquals(480, VoiceBuffer.block(false))
        assertEquals(160, VoiceBuffer.BT_TARGET)
        for (rate in listOf(16_000, 48_000)) {
            val oldBlock = rate / 100
            for (minimum in listOf(0, 512, 4096, 8192)) {
                assertEquals(maxOf(minimum, oldBlock * 8), VoiceBuffer.recordBytes(rate, minimum))
                assertEquals(maxOf(minimum, oldBlock * 4), VoiceBuffer.playbackBytes(rate, minimum))
            }
        }
    }

    @Test fun outputIsBitIdenticalAcrossBlockBoundariesAtAllGains() {
        // All possible PCM16 samples, including a partial last buffer.
        val signal = ShortArray(65536) { (it - 32768).toShort() }
        for (gain in 1..8) {
            val out = signal.copyOf()
            val block = VoiceBuffer.block(true)
            for (start in signal.indices step block) {
                for (i in start until minOf(start + block, signal.size)) out[i] = OratoryVoice.amplify(signal[i], gain)
            }
            val expected = ShortArray(signal.size) {
                val x = signal[it].toInt() * gain
                (x * 16384L / (16384 + kotlin.math.abs(x))).toShort()
            }
            assertArrayEquals(expected, out)
        }
    }

    @Test fun stablePlaybackDoesNotGrowAndUnderrunsRestoreSlack() {
        val requests = mutableListOf<Int>()
        val resize: (Int) -> Int = { requests.add(it); it }
        val queue = BluetoothQueue(320)
        queue.start(resize)
        queue.observe(7, resize) // startup
        repeat(49) { assertFalse(queue.due(80)) }
        assertTrue(queue.due(80))
        queue.observe(7, resize)
        assertEquals(listOf(160), requests)
        queue.observe(8, resize)
        queue.observe(8, resize)
        queue.observe(12, resize)
        assertEquals(listOf(160, 240, 320), requests)
        assertFalse(queue.due(4000))
    }

    @Test fun honorsHardwareRoundingAndNeverEnlargesASmallerQueue() {
        val queue = BluetoothQueue(512)
        queue.start { 192 }
        queue.observe(0) { error("unexpected change") }
        queue.observe(3) { assertEquals(352, it); it }
        BluetoothQueue(128).start { error("unnecessary resize") }
    }

    @Test fun deviceRejectingTuneFallsBackWithoutRetryLoop() {
        val queue = BluetoothQueue(640)
        val requests = mutableListOf<Int>()
        queue.start { requests.add(it); -3 }
        assertEquals(listOf(160, 640), requests)
        assertFalse(queue.due(4000))
    }
}
