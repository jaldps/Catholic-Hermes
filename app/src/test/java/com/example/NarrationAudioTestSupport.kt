package com.example

import com.example.data.audio.NarrationAudioIdentity
import com.example.data.audio.NarrationFormula
import com.example.data.audio.NarrationRole
import com.example.data.audio.PiperSpeaker
import com.example.data.audio.PiperSynthesisProfile
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.writeSpeechWave
import com.example.data.models.AppLanguage
import com.example.ui.screens.NarrationFormulaCatalog
import java.io.File
import java.io.RandomAccessFile
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.sin

/** Shared fixtures of the generated-audio cache tests (performance plan, F1B). Fictitious data only. */
internal object CacheFixtures {
    /** Values in the shape of a Piper medium voice; the real ones are read from the installed pack. */
    val profileEs = PiperSynthesisProfile("es", 0.667f, 0.8f, 1f, 22_050)
    val profileEn = PiperSynthesisProfile("en-us", 0.667f, 0.8f, 1f, 22_050)
    val profilePt = PiperSynthesisProfile("pt-br", 0.667f, 0.8f, 1f, 22_050)

    fun profileFor(language: AppLanguage) = when (language) {
        AppLanguage.ES -> profileEs
        AppLanguage.EN -> profileEn
        AppLanguage.PT -> profilePt
    }

    val sharvardMale = PiperSpeaker(PiperVoicePack.SHARVARD, 0)
    val sharvardFemale = PiperSpeaker(PiperVoicePack.SHARVARD, 1)

    fun identity(
        formula: NarrationFormula = NarrationFormula.HAIL_MARY,
        role: NarrationRole = NarrationRole.LEADER,
        language: AppLanguage = AppLanguage.ES,
        speaker: PiperSpeaker = sharvardMale,
        speed: Float = 1f,
        text: String = NarrationFormulaCatalog.text(formula, role, language)!!,
        profile: PiperSynthesisProfile = profileFor(language),
        build: String = BUILD,
        take: Int = 0
    ) = NarrationAudioIdentity.piper(formula, role, language, text, speaker, speed, profile, build, take)

    /** A fictitious installed build of the app (the real one comes from NarrationAppBuild). */
    const val BUILD = "96/2.6.15/debug/1700000000000"

    /** Writes a real Piper-format WAV (the app's own writer) of [seconds] seconds. */
    fun writeWav(file: File, seconds: Double = 1.0, rate: Int = 22_050) {
        val samples = FloatArray((rate * seconds).toInt()) { i -> 0.3f * sin(i / 9f) }
        file.outputStream().use { writeSpeechWave(it, samples, rate) }
    }

    /** A producer that counts its calls and writes a valid WAV. */
    class Producer(private val seconds: Double = 1.0) {
        val calls = AtomicInteger()
        val produce: suspend (File) -> Unit = { file ->
            calls.incrementAndGet()
            writeWav(file, seconds)
        }
    }

    /** Cuts [bytes] off the end, leaving the header promising more. */
    fun truncate(file: File, bytes: Long = 1_000) {
        RandomAccessFile(file, "rw").use { it.setLength(it.length() - bytes) }
    }

    fun filesIn(dir: File): List<String> = dir.listFiles()?.map { it.name }?.sorted().orEmpty()
}
