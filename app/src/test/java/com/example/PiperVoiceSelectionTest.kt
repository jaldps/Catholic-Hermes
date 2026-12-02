package com.example

import com.example.data.audio.ANDROID_AUTOMATIC
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.choosePiperSpeakers
import org.junit.Assert.assertEquals
import org.junit.Test

class PiperVoiceSelectionTest {
    @Test fun sharvardAlternatesTheTwoSpeakersByDefault() {
        val pack = PiperVoicePack.SHARVARD
        assertEquals(pack.speakers[0] to pack.speakers[1], choosePiperSpeakers(pack, null, null, true))
        val female = pack.speakers[1]
        assertEquals(female to pack.speakers[0], choosePiperSpeakers(pack, female.key, null, true))
    }

    @Test fun aSinglePiperVoiceCanBePairedWithAndroidInEitherOrder() {
        for (pack in listOf(PiperVoicePack.LJ_SPEECH, PiperVoicePack.MIRO)) {
            val speaker = pack.speakers.single()
            assertEquals(speaker to null, choosePiperSpeakers(pack, null, null, true))
            assertEquals(null to speaker, choosePiperSpeakers(pack, ANDROID_AUTOMATIC, null, true))
            assertEquals(speaker to speaker, choosePiperSpeakers(pack, null, "installed-android", false))
        }
    }

    @Test fun explicitSelectionsAndRemovalKeepAndroidAvailable() {
        val piper = PiperVoicePack.SHARVARD.speakers[0]
        assertEquals(piper to null, choosePiperSpeakers(piper.pack, piper.key, "installed-android", true))
        assertEquals(null to null, choosePiperSpeakers(piper.pack, ANDROID_AUTOMATIC, ANDROID_AUTOMATIC, true))
        assertEquals(null to null, choosePiperSpeakers(null, piper.key, null, true))
    }
}
