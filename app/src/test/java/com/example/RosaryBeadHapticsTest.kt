package com.example

import com.example.data.prefs.RosaryLargeBeadFeedback
import com.example.ui.components.RosaryBeadHaptics
import org.junit.Assert.assertArrayEquals
import org.junit.Test

class RosaryBeadHapticsTest {
    @Test
    fun thirdGroupGivesThreeSeparatedPulses() {
        assertArrayEquals(
            longArrayOf(0, 45, 70, 45, 70, 45),
            RosaryBeadHaptics.pattern(RosaryLargeBeadFeedback.COUNTED, 3)
        )
    }

    @Test
    fun openingLargeBeadGetsOnePulseInCountedMode() {
        assertArrayEquals(
            longArrayOf(0, 45),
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
