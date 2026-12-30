package com.example

import com.example.data.audio.AmbienceChannel
import com.example.data.audio.AmbienceTrack
import com.example.data.audio.LoopSeam
import com.example.data.audio.OratoryAmbience
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OratoryAmbienceTest {
    @After fun silence() = OratoryAmbience.off()

    /** A steady tone cut into two loops keeps its shape across the seam, whatever the size of the decoder's pieces. */
    @Test fun theSeamHasNoClick() {
        val rate = 8000
        for (track in AmbienceTrack.ALL.values.filter { it.period != null }) {
            val period = (track.period!! * rate).toLong()
            // A whole number of cycles per loop, as in the rendered pieces.
            val cycles = period / 40
            val source = ShortArray(((track.offset + track.period + 1) * rate).toInt()) { (8000 * sin(2 * PI * cycles * it / period)).toInt().toShort() }
            val loop = ArrayList<Short>()
            val seam = LoopSeam(track, rate, 1)
            var at = 0
            while (!seam.finished) {
                val piece = source.copyOfRange(at, minOf(source.size, at + 1153)); at += piece.size
                val kept = seam.take(piece, piece.size)
                for (i in 0 until kept) loop += piece[i]
            }
            assertEquals(track.file, period, loop.size.toLong())
            // The largest step of that tone, with room for the louder middle of an equal-power blend.
            val step = 8000 * 2 * PI / 40 * 1.5
            val twice = loop.takeLast(2 * rate) + loop.take(rate)
            twice.zipWithNext { a, b -> assertTrue("${track.file}: $a $b", abs(a - b) < step) }
        }
    }

    @Test fun pausingKeepsTheChoiceAndTurningOffForgetsIt() {
        OratoryAmbience.set("music", AmbienceChannel("vidi", 45, true))
        assertTrue(OratoryAmbience.state.value.sounding)
        OratoryAmbience.pause()
        assertTrue(OratoryAmbience.state.value.active); assertFalse(OratoryAmbience.state.value.sounding)
        // A volume change does not break the pause; a new sound does.
        OratoryAmbience.set("music", AmbienceChannel("vidi", 30, true))
        assertTrue(OratoryAmbience.state.value.paused)
        OratoryAmbience.set("candle", AmbienceChannel("candle", 60, true))
        assertTrue(OratoryAmbience.state.value.sounding)
        OratoryAmbience.off()
        assertFalse(OratoryAmbience.state.value.active)
    }

    /** The phone rings, the call screen covers the app, the call ends and the person comes back. */
    @Test fun aCallNeverLeavesTheSoundMutedWithTheCandleLit() {
        OratoryAmbience.audible = false
        val screen = org.robolectric.Robolectric.buildActivity(android.app.Activity::class.java).setup()
        val sound = { OratoryAmbience.state.value }
        OratoryAmbience.set("music", AmbienceChannel("vidi", 45, true))
        OratoryAmbience.focusListener.onAudioFocusChange(android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        assertFalse(sound().sounding); assertFalse(sound().paused)
        screen.pause().stop()
        org.robolectric.shadows.ShadowLooper.idleMainLooper(2, java.util.concurrent.TimeUnit.SECONDS)
        screen.restart().resume()
        assertTrue(sound().sounding)
        // Another app that keeps the sound pauses the ambience for good.
        OratoryAmbience.focusListener.onAudioFocusChange(android.media.AudioManager.AUDIOFOCUS_LOSS)
        assertTrue(sound().paused)
        // The time for silence ends the sound on any screen.
        OratoryAmbience.resume(); OratoryAmbience.stopIn(60_000)
        org.robolectric.shadows.ShadowLooper.idleMainLooper(61, java.util.concurrent.TimeUnit.SECONDS)
        assertFalse(sound().active)
        screen.pause().stop().destroy()
    }

    @Test fun aSliderTurnsTheSoundOnAndAtZeroOff() {
        OratoryAmbience.setVolume("music", 40, "sicut")
        assertEquals(AmbienceChannel("sicut", 40, true), OratoryAmbience.state.value.music)
        OratoryAmbience.setVolume("music", 0, "vidi")
        assertFalse(OratoryAmbience.state.value.active)
        // It comes back as what it was.
        OratoryAmbience.setVolume("music", 20, "vidi")
        assertEquals("sicut", OratoryAmbience.state.value.music.track)
    }

    @Test fun theCandleIsTheOneChosenInTheOratory() {
        val choice = com.example.data.prefs.OratoryCandleChoice.of("""{"kind":3,"still":true,"music":{"track":"organ","volume":30}}""")
        assertEquals(3, choice.kind); assertTrue(choice.still); assertEquals("organ", choice.musicTrack)
        assertEquals(com.example.data.prefs.OratoryCandleChoice(), com.example.data.prefs.OratoryCandleChoice.of("not json"))
    }
}
