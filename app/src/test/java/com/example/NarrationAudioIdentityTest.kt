package com.example

import com.example.CacheFixtures.identity
import com.example.data.audio.NarrationAudioCache
import com.example.data.audio.NarrationAudioIdentity
import com.example.data.audio.NarrationFormula
import com.example.data.audio.NarrationRole
import com.example.data.audio.PiperSpeaker
import com.example.data.audio.PiperSynthesisProfile
import com.example.data.audio.PiperVoicePack
import com.example.data.models.AppLanguage
import com.example.ui.screens.NarrationFormulaCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.RandomAccessFile

/**
 * Identity of a generated narration audio (performance plan, F1B): every input that changes
 * the sound changes the key, the description cannot be read two ways, and the constants it
 * records still match the code that synthesises. Pure JVM.
 */
class NarrationAudioIdentityTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun theKeyIsAStableSha256() {
        val a = identity()
        val b = identity()
        assertEquals(a.key, b.key)
        assertEquals(a, b)
        assertTrue(a.key.matches(Regex("[0-9a-f]{64}")))
        assertEquals(PiperSynthesisProfile.sha256(a.canonical), a.key)
    }

    @Test fun everyInputThatChangesTheSoundChangesTheKey() {
        val base = identity()
        val hailMaryV = NarrationFormulaCatalog.text(NarrationFormula.HAIL_MARY, NarrationRole.LEADER, AppLanguage.ES)!!
        val variants = mapOf(
            "speaker" to identity(speaker = CacheFixtures.sharvardFemale),
            "pack and variant (es_ES / es_MX)" to identity(speaker = PiperSpeaker(PiperVoicePack.ALD, 0)),
            "language" to identity(language = AppLanguage.PT, speaker = PiperSpeaker(PiperVoicePack.CADU, 0)),
            "punctuation" to identity(text = hailMaryV.removeSuffix(".")),
            "comma" to identity(text = hailMaryV.replaceFirst(",", "")),
            "accent" to identity(text = hailMaryV.replace("María", "Maria")),
            "space" to identity(text = hailMaryV.replace(" ", "  ")),
            "speed" to identity(speed = 1.1f),
            "speed by one ulp" to identity(speed = Math.nextUp(1f)),
            "role" to identity(role = NarrationRole.RESPONSE, text = hailMaryV),
            "formula" to identity(formula = NarrationFormula.GLORY_BE, text = hailMaryV),
            "noise scale" to identity(profile = CacheFixtures.profileEs.copy(noiseScale = 0.6f)),
            "noise width" to identity(profile = CacheFixtures.profileEs.copy(noiseScaleW = 0.7f)),
            "length scale" to identity(profile = CacheFixtures.profileEs.copy(lengthScale = 1.1f)),
            "espeak voice" to identity(profile = CacheFixtures.profileEs.copy(espeakVoice = "es-419")),
            "sample rate" to identity(profile = CacheFixtures.profileEs.copy(sampleRate = 16_000)),
            "take" to identity(take = 1),
            // Any update or reinstall of the app: new phonemizer binary, phoneme mapping or code.
            "app update" to identity(build = "97/2.6.16/release/1700000000000"),
            "reinstall of the same version" to identity(build = CacheFixtures.BUILD.replaceAfterLast('/', "1700000999000"))
        )
        variants.forEach { (what, other) -> assertNotEquals(what, base.key, other.key) }
        assertEquals("all distinct", variants.size + 1, (variants.values.map { it.key } + base.key).toSet().size)
    }

    @Test fun theDescriptionIsVersionedAndCannotBeReadTwoWays() {
        val tricky = "Amén.\ntake=1:9\nspeaker=1:1\n"
        val fields = parse(identity(text = tricky).canonical)
        assertEquals(NarrationAudioIdentity.SCHEMA, fields.first().second)
        assertEquals(tricky, fields.single { it.first == "text" }.second)
        assertEquals("0", fields.single { it.first == "take" }.second)
        assertEquals("0", fields.single { it.first == "speaker" }.second)
        val names = fields.drop(1).map { it.first }
        assertEquals(
            listOf(
                "formula", "role", "language", "variant", "text", "pack", "model", "modelSha256", "configSha256",
                "speaker", "speed", "espeakVoice", "noiseScale", "noiseScaleW", "lengthScale", "silenceScale",
                "sampleRate", "phonemizer", "engine", "format", "build", "take"
            ),
            names
        )
        val all = fields.toMap()
        assertEquals(PiperVoicePack.SHARVARD.modelSha256, all["modelSha256"])
        assertEquals(PiperVoicePack.SHARVARD.configSha256, all["configSha256"])
        assertEquals("es_ES", all["variant"])
        assertEquals(PiperSynthesisProfile.PHONEMIZER, all["phonemizer"])
        assertEquals(PiperSynthesisProfile.ENGINE, all["engine"])
        assertEquals(NarrationAudioIdentity.FORMAT, all["format"])
        assertEquals(CacheFixtures.BUILD, all["build"])
    }

    @Test fun itNeverPrintsTheTextOrTheKey() {
        val id = identity()
        assertFalse(id.toString().contains(id.text))
        assertFalse(id.toString().contains(id.key))
    }

    @Test fun androidVoicesAndOversizedTextCannotHaveAnIdentity() {
        // Only a PiperSpeaker builds an identity; text over Piper's limit or a foreign pack is refused.
        assertTrue(runCatching { identity(text = "a".repeat(261)) }.isFailure)
        assertTrue(runCatching { identity(speed = 3f) }.isFailure)
        assertTrue(runCatching { identity(speaker = PiperSpeaker(PiperVoicePack.MIRO, 0)) }.isFailure)
        assertTrue(runCatching { identity(build = " ") }.isFailure)
    }

    // ---- the recorded constants still describe the synthesis code ----------------------

    private fun source(path: String): String =
        listOf(File(path), File("app/$path")).first { it.isFile }.readText()

    @Test fun recordedSynthesisConstantsMatchTheSpeechProcess() {
        val native = source("src/main/java/com/example/data/audio/PiperNativeSynthesis.kt")
        // The speech process passes the recorded constant itself (same value, 0.65f, bit for bit).
        assertTrue(native.contains("silenceScale = PiperSynthesisProfile.SILENCE_SCALE"))
        assertEquals(0.65f, PiperSynthesisProfile.SILENCE_SCALE)
        assertTrue("scales come from the model definition", native.contains("noiseScale = definition.noiseScale"))
        assertTrue(native.contains("lengthScale = definition.lengthScale"))

        val phonemes = source("src/main/java/com/example/data/audio/PiperPhonemes.kt")
        val data = Regex("\"(piper-phonemizer-[0-9.]+)\"").find(phonemes)!!.groupValues[1]
        assertTrue(PiperSynthesisProfile.PHONEMIZER.endsWith("/$data"))

        val gradle = source("build.gradle.kts")
        val sherpa = Regex("sherpa-onnx-static-link-onnxruntime:([0-9.]+)").find(gradle)!!.groupValues[1]
        assertTrue(PiperSynthesisProfile.ENGINE.startsWith("sherpa-onnx-$sherpa/"))
    }

    @Test fun theAppsOwnWavIsWhatTheCacheAccepts() {
        val file = folder.newFile("a.wav")
        CacheFixtures.writeWav(file, seconds = 1.0)
        val min = NarrationAudioCache.MIN_DATA_BYTES
        assertTrue(NarrationAudioCache.inspectWav(file, 22_050, min, Long.MAX_VALUE))
        assertTrue(NarrationAudioCache.inspectWav(file, 0, min, Long.MAX_VALUE))
        assertFalse("other sample rate", NarrationAudioCache.inspectWav(file, 16_000, min, Long.MAX_VALUE))
        assertFalse("too long for its text", NarrationAudioCache.inspectWav(file, 22_050, min, 1_000))

        file.appendBytes(ByteArray(10))
        assertFalse("trailing bytes", NarrationAudioCache.inspectWav(file, 22_050, min, Long.MAX_VALUE))
        CacheFixtures.writeWav(file, seconds = 1.0)
        CacheFixtures.truncate(file, 2)
        assertFalse("truncated", NarrationAudioCache.inspectWav(file, 22_050, min, Long.MAX_VALUE))
        CacheFixtures.writeWav(file, seconds = 1.0)
        RandomAccessFile(file, "rw").use { it.seek(22); it.write(2) }
        assertFalse("stereo", NarrationAudioCache.inspectWav(file, 22_050, min, Long.MAX_VALUE))
        file.writeBytes(ByteArray(0))
        assertFalse("empty", NarrationAudioCache.inspectWav(file, 22_050, min, Long.MAX_VALUE))
        assertFalse("missing", NarrationAudioCache.inspectWav(File(folder.root, "none.wav"), 22_050, min, Long.MAX_VALUE))
    }

    /** Reads the canonical description back field by field, trusting only the length prefixes. */
    private fun parse(bytes: ByteArray): List<Pair<String, String>> {
        val out = mutableListOf<Pair<String, String>>()
        var i = bytes.indexOf('\n'.code.toByte())
        out += "schema" to String(bytes, 0, i, Charsets.UTF_8)
        i++
        while (i < bytes.size) {
            val eq = (i until bytes.size).first { bytes[it] == '='.code.toByte() }
            val colon = (eq until bytes.size).first { bytes[it] == ':'.code.toByte() }
            val name = String(bytes, i, eq - i, Charsets.UTF_8)
            val length = String(bytes, eq + 1, colon - eq - 1, Charsets.UTF_8).toInt()
            out += name to String(bytes, colon + 1, length, Charsets.UTF_8)
            check(bytes[colon + 1 + length] == '\n'.code.toByte())
            i = colon + 2 + length
        }
        return out
    }
}
