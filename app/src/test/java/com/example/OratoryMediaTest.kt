package com.example

import com.example.ui.screens.OratoryMedia
import com.example.ui.screens.OratoryVoice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** «Mi imagen» is scaled to 2048 px on its long side; only the scene may use the microphone. */
class OratoryMediaTest {
    @Test
    fun smallPhotosKeepTheirSize() {
        assertEquals(1200 to 900, OratoryMedia.targetSize(1200, 900))
        assertEquals(2048 to 2048, OratoryMedia.targetSize(2048, 2048))
    }

    @Test
    fun largePhotosFitTheLongSideAndKeepTheirShape() {
        assertEquals(2048 to 1536, OratoryMedia.targetSize(4000, 3000))
        assertEquals(1536 to 2048, OratoryMedia.targetSize(3000, 4000))
        assertEquals(2048 to 1, OratoryMedia.targetSize(20000, 3))
        val (w, h) = OratoryMedia.targetSize(12000, 9000)
        assertEquals(2048, maxOf(w, h))
        assertEquals(12000.0 / 9000, w.toDouble() / h, 0.01)
    }

    @Test
    fun subsamplingNeverDropsBelowTheLimit() {
        assertEquals(1, OratoryMedia.sampleSize(3000, 2000))
        assertEquals(2, OratoryMedia.sampleSize(4096, 3072))
        assertEquals(4, OratoryMedia.sampleSize(9000, 6000))
        for (long in listOf(2049, 4095, 4096, 8191, 8192, 30000)) {
            val sample = OratoryMedia.sampleSize(long, long / 2)
            assertTrue("$long / $sample", long / sample >= OratoryMedia.MAX_SIDE)
            assertTrue("$long / ${sample * 2}", long / (sample * 2) < OratoryMedia.MAX_SIDE)
        }
    }

    @Test
    fun microphoneOnlyForTheSceneAndOnlyAudio() {
        val audio = arrayOf(OratoryMedia.AUDIO_CAPTURE)
        assertTrue(OratoryMedia.allowsCapture("https", "oratory.invalid", audio))
        assertFalse(OratoryMedia.allowsCapture("http", "oratory.invalid", audio))
        assertFalse(OratoryMedia.allowsCapture("https", "example.com", audio))
        assertFalse(OratoryMedia.allowsCapture("https", "oratory.invalid.example.com", audio))
        assertFalse(OratoryMedia.allowsCapture(null, null, audio))
        assertFalse(OratoryMedia.allowsCapture("https", "oratory.invalid", emptyArray()))
        assertFalse(OratoryMedia.allowsCapture("https", "oratory.invalid", arrayOf(OratoryMedia.AUDIO_CAPTURE, "android.webkit.resource.VIDEO_CAPTURE")))
        assertFalse(OratoryMedia.allowsCapture("https", "oratory.invalid", arrayOf("android.webkit.resource.PROTECTED_MEDIA_ID")))
    }

    @Test fun whispersAreAmplifiedAndSuddenPeaksAreBounded() {
        fun sample(x: Int, gain: Int) = OratoryVoice.amplify(x.toShort(), gain).toInt()
        assertEquals(0, sample(0, 8))
        assertTrue(sample(100, 2) in 190..200)
        assertTrue(sample(100, 8) > sample(100, 2))
        assertEquals(sample(100, 8), sample(100, 99))
        assertEquals(sample(100, 1), sample(100, 0))
        for (level in 1..8) {
            var previous = -16384
            for (x in -32768..32767) {
                val value = sample(x, level)
                assertTrue(value in previous..16384)
                if (x >= 0) assertEquals(value, -sample(-x, level))
                previous = value
            }
        }
    }

    @Test fun speakerAndHeadphonesWithoutAMicAreNeverWiredHeadsets() {
        assertTrue(OratoryVoice.wired(android.media.AudioDeviceInfo.TYPE_WIRED_HEADSET))
        assertFalse(OratoryVoice.wired(android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
        assertFalse(OratoryVoice.wired(android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
        assertFalse(OratoryVoice.wired(android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP))
    }

    @Test fun phoneMicPlaysOnlyOnTheEarsAndPrefersTheCable() {
        listOf(android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, android.media.AudioDeviceInfo.TYPE_BUILTIN_EARPIECE,
            android.media.AudioDeviceInfo.TYPE_HDMI, android.media.AudioDeviceInfo.TYPE_BLUETOOTH_SCO, 27 /* BLE speaker */)
            .forEach { assertNull("$it", OratoryVoice.phonesRank(it)) }
        val cable = OratoryVoice.phonesRank(android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES)!!
        assertTrue(cable < OratoryVoice.phonesRank(android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)!!)
        assertEquals(android.media.AudioDeviceInfo.TYPE_USB_HEADSET, 22)
        assertEquals(android.media.AudioDeviceInfo.TYPE_HEARING_AID, 23)
        assertEquals(android.media.AudioDeviceInfo.TYPE_BLE_HEADSET, 26)
    }
}
