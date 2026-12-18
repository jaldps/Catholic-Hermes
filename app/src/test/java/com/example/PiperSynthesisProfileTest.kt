package com.example

import com.example.data.audio.PiperSynthesisProfile
import com.example.data.audio.PiperVoicePack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * The synthesis profile of an installed pack (performance plan, F1B) is read from its verified
 * configuration with the same parser the speech process uses, only when the pack is marked as
 * verified and the file is the pinned one. A fictitious configuration and its own hash stand in
 * for the real download. Robolectric only for org.json.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PiperSynthesisProfileTest {
    @get:Rule val folder = TemporaryFolder()
    private val pack = PiperVoicePack.SHARVARD
    private val config = """
        {"audio": {"sample_rate": 22050}, "espeak": {"voice": "es"}, "num_speakers": 2,
         "phoneme_id_map": {"_": [0], "a": [14], "ˈa": [15]},
         "inference": {"noise_scale": 0.667, "length_scale": 1.0, "noise_w": 0.8}}
    """.trimIndent()
    private val sha = PiperSynthesisProfile.sha256(config.toByteArray())

    @Before fun forget() = PiperSynthesisProfile.forget()

    private fun installed(marker: Boolean = true): File = folder.newFolder().also { dir ->
        File(dir, "model.json").writeText(config)
        if (marker) File(dir, pack.verificationMarker).createNewFile()
    }

    @Test fun readsTheValuesTheSpeechProcessUses() {
        val profile = PiperSynthesisProfile.load(pack, installed(), expectedConfigSha256 = sha)
        assertEquals(PiperSynthesisProfile("es", 0.667f, 0.8f, 1.0f, 22_050), profile)
    }

    @Test fun nothingWithoutTheVerificationMarkerOrWithAnotherConfiguration() {
        assertNull(PiperSynthesisProfile.load(pack, installed(marker = false), expectedConfigSha256 = sha))
        assertNull(PiperSynthesisProfile.load(pack, installed(), expectedConfigSha256 = "0".repeat(64)))
        // The real pinned hash never matches the fictitious file.
        assertNull(PiperSynthesisProfile.load(pack, installed()))
    }
}
