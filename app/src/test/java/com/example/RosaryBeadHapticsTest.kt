package com.example

import com.example.data.prefs.RosaryLargeBeadFeedback
import com.example.ui.components.RosaryBeadHaptics
import com.example.ui.components.BeadKind
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RosaryBeadHapticsTest {
    @Test fun defaultIsCountedWithoutOverwritingAnExplicitChoice() {
        assertEquals(RosaryLargeBeadFeedback.COUNTED, RosaryLargeBeadFeedback.Default)
        assertEquals(RosaryLargeBeadFeedback.COUNTED, RosaryLargeBeadFeedback.fromStored(null))
        assertEquals(RosaryLargeBeadFeedback.COUNTED, RosaryLargeBeadFeedback.fromStored("unknown"))
        assertEquals(RosaryLargeBeadFeedback.LONG, RosaryLargeBeadFeedback.fromStored("LONG"))
        assertEquals(RosaryLargeBeadFeedback.COUNTED, RosaryLargeBeadFeedback.fromStored("COUNTED"))
    }

    @Test fun prayersSharingOpeningCrossClosingMedalOrLastBeadStillGetFeedback() {
        assertEquals(false, RosaryBeadHaptics.feedbackFor(0, 0, 1, 0, BeadKind.CRUCIFIX))
        assertEquals(false, RosaryBeadHaptics.feedbackFor(77, 60, 78, 60, BeadKind.MEDAL))
        assertEquals(false, RosaryBeadHaptics.feedbackFor(83, 60, 84, 60, BeadKind.MEDAL))
        assertEquals(false, RosaryBeadHaptics.feedbackFor(11, 9, 12, 9, BeadKind.SMALL))
        assertEquals(false, RosaryBeadHaptics.feedbackFor(2, -1, 3, -1, null))
    }

    @Test fun longPatternIsPlayedOnlyWhenEnteringAnotherLargeBead() {
        assertEquals(true, RosaryBeadHaptics.feedbackFor(6, 4, 7, 5, BeadKind.LARGE))
        assertEquals(false, RosaryBeadHaptics.feedbackFor(7, 5, 8, 5, BeadKind.LARGE))
        assertEquals(true, RosaryBeadHaptics.feedbackFor(9, 6, 8, 5, BeadKind.LARGE))
        assertNull(RosaryBeadHaptics.feedbackFor(8, 5, 8, 5, BeadKind.LARGE))
    }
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
