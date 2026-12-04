package com.example

import com.example.data.prefs.RosaryLargeBeadFeedback
import com.example.ui.components.RosaryBeadHaptics
import org.junit.Assert.assertArrayEquals
import org.junit.Test

class RosaryBeadHapticsTest {
    @Test
    fun thirdGroupGivesThreeSeparatedLongPulses() {
        assertArrayEquals(
            longArrayOf(0, 145, 180, 145, 180, 145),
            RosaryBeadHaptics.pattern(RosaryLargeBeadFeedback.COUNTED, 3)
        )
    }

    @Test
    fun openingLargeBeadGetsOneLongPulseInCountedMode() {
        assertArrayEquals(
            longArrayOf(0, 145),
            RosaryBeadHaptics.pattern(RosaryLargeBeadFeedback.COUNTED, 0)
        )
    }

    @Test
    fun longModeIsOneContinuousPulse() {
        assertArrayEquals(
            longArrayOf(0, 145),
            RosaryBeadHaptics.pattern(RosaryLargeBeadFeedback.LONG, 3)
        )
    }
}
