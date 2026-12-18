package com.example

import android.app.Application
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.RecitationVoiceMode
import com.example.data.diagnostics.NarrationTrace
import com.example.data.diagnostics.NarrationTrace.Count
import com.example.data.diagnostics.NarrationTrace.Span
import com.example.data.models.AppLanguage
import com.example.data.repository.PrayerAndNovenaData
import com.example.ui.screens.NarrationFormulaCatalog
import com.example.ui.screens.Said
import com.example.ui.screens.buildRosaryGuide
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.ShadowTextToSpeech
import java.io.File
import java.time.Duration
import java.util.Locale

/**
 * The generated-audio cache (F1B) in the real playback flow (F1C): a decade of the Rosary said
 * in dialogue through the manager, with a simulated engine (synthesis [SYNTH_MS], player 0 ms,
 * [PLAY_MS] per WAV; virtual times, never a phone latency) and a fixture synthesis profile (the
 * real one is read from a verified installed pack).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NarrationCachePlaybackTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val looper get() = shadowOf(Looper.getMainLooper())
    private val engines = mutableListOf<LiturgicalTtsManager>()
    private val installed = mutableListOf<File>()
    private lateinit var piper: FakePiper

    private companion object {
        const val SYNTH_MS = 400L
        const val PLAY_MS = 2_000
    }

    @Before fun setUp() {
        NarrationTrace.reset()
        NarrationTrace.timelineEnabled = true
        ShadowMediaPlayer.setMediaInfoProvider { ShadowMediaPlayer.MediaInfo(PLAY_MS, 0) }
        piper = FakePiper(app).apply { synthMs = SYNTH_MS }
        ShadowTextToSpeech.addLanguageAvailability(Locale("es", "ES"))
    }

    @After fun tearDown() {
        engines.forEach { it.release() }
        looper.idle()
        installed.forEach { it.deleteRecursively() }
        LiturgicalTtsManager.audioCache = true
        NarrationTrace.timelineEnabled = false
        NarrationTrace.reset()
    }

    private fun narrator(): LiturgicalTtsManager {
        val audio = LiturgicalTtsManager(piper).also { engines += it }
        audio.useInlineAudio(File(app.cacheDir, "cache-playback-audio").also { installed += it })
        audio.synthesisProfile = { CacheFixtures.profileEs }
        installed += installFixture(audio.piperVoices, PiperVoicePack.SHARVARD)
        audio.setLanguage(AppLanguage.ES)
        audio.onInit(TextToSpeech.SUCCESS)
        audio.setVoiceMode(RecitationVoiceMode.DUAL_DIALOGUE)
        looper.idle()
        return audio
    }

    private fun runUntilSilent(audio: LiturgicalTtsManager): List<String> {
        val shown = mutableListOf<String>()
        fun look() { audio.currentlySpeaking.value?.let { if (shown.lastOrNull() != it) shown += it } }
        looper.idle(); look()
        var waited = 0L
        while (audio.isPlaying.value && waited < 120_000) { looper.idleFor(Duration.ofMillis(5)); waited += 5; look() }
        assertFalse("narration must end", audio.isPlaying.value)
        return shown
    }

    private class Step(val formula: Boolean, val sent: List<String>, val toVoice: Long, val breath: Long, val hits: Long, val misses: Long)

    /** Says the dialogue steps of the first decade; per step, what was synthesised and its two waits. */
    private fun decade(audio: LiturgicalTtsManager): List<Step> {
        val steps = buildRosaryGuide(PrayerAndNovenaData.joyfulMysteries, Said("Creo", "Amén."), AppLanguage.ES)
            .steps.filter { it.section == 1 && it.response.isNotBlank() }
        return steps.map { s ->
            NarrationTrace.reset()
            val before = piper.synthesized.size
            audio.setLanguage(AppLanguage.ES)
            audio.speakDialogue(s.leader, s.response, "Rosario · Década 1")
            val shown = runUntilSilent(audio)
            assertEquals(listOf(s.leader, s.response), shown)
            assertEquals(0L, NarrationTrace.value(Count.ANDROID_FALLBACKS))
            val events = NarrationTrace.timeline()
            val accepted = events.first { it.name == Count.REQUESTS.label }.atNanos
            val play = events.filter { it.name == Span.PLAYBACK.label }
            val starts = play.filter { it.phase == 'B' }.map { it.atNanos }
            val ends = play.filter { it.phase == 'E' }.map { it.atNanos }
            assertEquals(2, starts.size)
            Step(
                NarrationFormulaCatalog.match(s.leader, s.response, AppLanguage.ES) != null,
                piper.synthesized.drop(before).map { it.text },
                (starts[0] - accepted) / 1_000_000,
                (starts[1] - ends[0]) / 1_000_000,
                NarrationTrace.value(Count.CACHE_HITS),
                NarrationTrace.value(Count.CACHE_MISSES)
            )
        }
    }

    @Test fun aDecadeMakesEachFormulaOnceAndStoredHalvesStartAtTheChime() {
        val audio = narrator()
        val first = decade(audio)
        val formulas = first.filter { it.formula }
        // Our Father, ten Hail Marys and Glory Be: 24 halves, 6 made (3 formulas x V/R) and 18 reused.
        assertEquals(12, formulas.size)
        assertEquals(6, formulas.sumOf { it.sent.size })
        assertEquals(6L, first.sumOf { it.misses })
        assertEquals(18L, first.sumOf { it.hits })
        // Each half of a formula is made once; a step whose halves were stored makes nothing.
        val seen = mutableSetOf<String>()
        first.forEach { step ->
            val expected = if (step.formula) step.sent.filter { seen.add(it) } else step.sent
            assertEquals(expected, step.sent)
            if (step.formula && step.sent.isEmpty()) {
                // Stored: the leader at the chime's 350 ms and the response after exactly 900 ms.
                assertEquals(350L, step.toVoice)
                assertEquals(900L, step.breath)
            }
            // Never worse than 2.6.15 (350 + synthesis, 900 + synthesis).
            assertTrue(step.toVoice in 350L..350L + SYNTH_MS)
            assertTrue(step.breath in 900L..900L + SYNTH_MS)
        }
        val hailMary = formulas.groupBy { it.sent.size }
        println("F1C|cache|pasos=${first.size}|formulas=${formulas.size}|sintesis=${first.sumOf { it.sent.size }}" +
            "|toque_a_V_ms=${first.map { it.toVoice }}|fin_V_a_inicio_R_ms=${first.map { it.breath }}|por_sintesis=${hailMary.mapValues { it.value.size }}")

        // Said again (the next decade, or the same one after a restart of the screen): formulas need no synthesis.
        val second = decade(audio)
        assertEquals(0, second.filter { it.formula }.sumOf { it.sent.size })
        assertEquals(24L, second.sumOf { it.hits })
        assertEquals(0L, second.sumOf { it.misses })
        second.forEach { step ->
            if (step.formula) {
                assertTrue(step.sent.isEmpty())
                assertEquals(350L, step.toVoice)
                assertEquals(900L, step.breath)
            }
        }
        println("F1C|cache|segunda_pasada|sintesis=${second.sumOf { it.sent.size }}")
    }

    @Test fun withTheCacheOffEveryHalfIsMadeAgain() {
        LiturgicalTtsManager.audioCache = false
        val audio = narrator()
        val first = decade(audio)
        assertTrue(first.all { it.sent.size == 2 })
        assertEquals(0L, NarrationTrace.value(Count.CACHE_HITS))
    }
}
