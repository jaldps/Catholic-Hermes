package com.example

import com.example.ui.components.StrandMotion
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

/** The string of the rosary by candlelight: it lands on its bead, what hangs swings a little, and it comes to rest. */
class StrandMotionTest {
    private class Seen(val seconds: Float, val farthest: Float, val swing: Float, val rock: Float)

    private fun play(motion: StrandMotion, target: Float, frame: Float = 1 / 60f): Seen {
        var t = 0f; var far = motion.at; var swing = 0f; var rock = 0f
        while (motion.step(target, frame)) {
            t += frame; far = maxOf(far, motion.at); swing = maxOf(swing, abs(motion.swing)); rock = maxOf(rock, abs(motion.rock))
            assertTrue("never rests", t < 6f)
        }
        return Seen(t, far, swing, rock)
    }

    @Test fun oneBeadOnLandsExactlyAndSwingsALittle() {
        val motion = StrandMotion(0f)
        val seen = play(motion, 33f)
        println("bead: ${seen.seconds} s, to ${seen.farthest}, swing ${seen.swing}, rock ${seen.rock}")
        assertEquals(33f, motion.at, 0f); assertEquals(0f, motion.swing, 0f); assertEquals(0f, motion.rock, 0f)
        assertTrue("hardly passes its place", seen.farthest < 35f)
        assertTrue("swing ${seen.swing}", seen.swing in 4f..16f)
        assertTrue("rock ${seen.rock}", seen.rock in 2f..12f)
    }

    /** The page draws the string by another spring: however far it goes at once, it never whips. */
    @Test fun followingALongDrawStaysCalmAndALeapIsNoMovement() {
        val motion = StrandMotion(0f); var at = 0f; var swing = 0f; var dip = 0f
        repeat(20) { at += 14f; motion.follow(at, 1 / 60f); swing = maxOf(swing, abs(motion.swing)); dip = maxOf(dip, abs(motion.dip)) }
        println("drawn: swing $swing, dip $dip")
        assertTrue("swing $swing", swing in 3f..StrandMotion.MOST_SWING); assertTrue("dip $dip", dip in 0.5f..StrandMotion.MOST_DIP)
        var frames = 0
        while (motion.follow(at, 1 / 60f)) { frames++; assertTrue("never rests", frames < 400) }
        assertFalse(motion.follow(at + 1800f, 1 / 60f))
        assertEquals(at + 1800f, motion.at, 0f); assertEquals(0f, motion.swing, 0f); assertEquals(0f, motion.dip, 0f)
    }

    @Test fun tellingBeadsFastStaysCalmAtAnyFrameRate() {
        for (frame in listOf(1 / 120f, 1 / 60f, 1 / 20f, 0.4f)) {
            val motion = StrandMotion(0f)
            var worst = 0f
            for (bead in 1..10) repeat(6) { motion.step(bead * 33f, frame); worst = maxOf(worst, abs(motion.swing), abs(motion.rock)) }
            assertTrue("$frame: $worst", worst < 28f)
            play(motion, 330f, minOf(frame, 0.05f))
            assertEquals(330f, motion.at, 0f)
        }
    }
}
