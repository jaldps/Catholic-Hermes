package com.example

import com.example.ui.screens.MonitorQueue
import com.example.ui.screens.VoiceBuffer
import com.example.ui.screens.queue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Candidate ext/critico-272-oratorio-bt: buffer planning of the voice amplifier (no hardware involved). */
class VoicePlanTest {
    @Test fun wiredUsesTheDeviceRateAndWholeBurstsNearFiveMilliseconds() {
        assertEquals(48_000, VoiceBuffer.wired(48_000, 192).rate)
        assertEquals(192, VoiceBuffer.wired(48_000, 192).block)   // 4 ms, one burst
        assertEquals(240, VoiceBuffer.wired(48_000, 240).block)   // 5 ms
        assertEquals(288, VoiceBuffer.wired(48_000, 96).block)    // 3 bursts, 6 ms
        assertEquals(256, VoiceBuffer.wired(48_000, 128).block)   // 2 bursts, 5.3 ms
        assertEquals(512, VoiceBuffer.wired(48_000, 512).block)   // large HAL burst kept whole
        assertEquals(44_100, VoiceBuffer.wired(44_100, 441).rate)
        assertEquals(441, VoiceBuffer.wired(44_100, 441).block)   // 10 ms burst
        for (burst in listOf(96, 128, 192, 240, 256, 441, 480, 512)) {
            val rate = if (burst == 441) 44_100 else 48_000
            val plan = VoiceBuffer.wired(rate, burst)
            assertEquals("whole bursts for $burst", 0, plan.block % burst)
            assertEquals(plan.block * 2, plan.target)
        }
    }

    @Test fun missingOrOddPropertiesFallBackSafely() {
        assertEquals(48_000, VoiceBuffer.wired(null, null).rate)
        assertEquals(240, VoiceBuffer.wired(null, null).block)
        assertEquals(48_000, VoiceBuffer.wired(96_000, 0).rate)
        assertEquals(240, VoiceBuffer.wired(48_000, 4096).block)  // implausible burst ignored
        assertEquals(220, VoiceBuffer.wired(44_100, null).block)
        assertTrue(VoiceBuffer.wired(48_000, 31).block == 240)
    }

    @Test fun bluetoothKeepsSixteenKilohertzUnlessLeAudioOffersThirtyTwoBothWays() {
        val sco = VoiceBuffer.bluetooth(false, intArrayOf(16_000), intArrayOf(16_000))
        assertEquals(16_000, sco.rate); assertEquals(80, sco.block); assertEquals(160, sco.target)
        assertEquals(VoiceBuffer.BT_BLOCK, sco.block)
        val le = VoiceBuffer.bluetooth(true, intArrayOf(16_000, 32_000), intArrayOf(32_000, 48_000))
        assertEquals(32_000, le.rate); assertEquals(160, le.block)
        assertEquals(16_000, VoiceBuffer.bluetooth(true, intArrayOf(), intArrayOf()).rate)
        assertEquals(16_000, VoiceBuffer.bluetooth(true, intArrayOf(32_000), intArrayOf(16_000)).rate)
        assertEquals(16_000, VoiceBuffer.bluetooth(false, intArrayOf(32_000), intArrayOf(32_000)).rate)
    }

    @Test fun wiredQueueStartsAtTwoBlocksAndGrowsOnlyOnUnderruns() {
        val plan = VoiceBuffer.wired(48_000, 192)
        val requests = mutableListOf<Int>()
        val resize: (Int) -> Int = { requests += it; it }
        val q: MonitorQueue = plan.queue(1920)
        q.start(resize)
        assertEquals(listOf(384), requests)
        q.observe(3, resize)                 // startup baseline
        q.observe(3, resize)
        assertEquals(384, q.size)
        q.observe(4, resize)
        assertEquals(576, q.size)
        q.observe(9, resize)                 // burst of underruns: at most two blocks
        assertEquals(960, q.size)
        repeat(10) { q.observe(20 + it * 5, resize) }
        assertEquals(1920, q.size)           // never above the device's own allocation
        assertTrue(!q.due(1_000_000))
    }
}
