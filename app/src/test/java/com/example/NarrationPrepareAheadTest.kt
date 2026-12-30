package com.example

import android.app.Application
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.ANDROID_AUTOMATIC
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.NarrationPhase
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.RecitationVoiceMode
import com.example.data.audio.UpcomingSpeech
import com.example.data.diagnostics.NarrationTrace
import com.example.data.diagnostics.NarrationTrace.Count
import com.example.data.diagnostics.NarrationTrace.Span
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import kotlinx.coroutines.runBlocking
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
 * Preparing offline audio ahead (performance plan, F1C), on a virtual clock.
 *
 * The `:piper` process is [FakePiper]: its synthesis times are chosen by each test and are never
 * a phone latency. The player prepares in 0 ms and every WAV lasts [PLAY_MS], so each figure
 * below is exact: what the queue adds, not what a phone takes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NarrationPrepareAheadTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val looper get() = shadowOf(Looper.getMainLooper())
    private val engines = mutableListOf<LiturgicalTtsManager>()
    private val installed = mutableListOf<File>()
    private lateinit var piper: FakePiper

    private companion object {
        const val PLAY_MS = 2_000
        const val LEADER = "Primera mitad de la prueba."
        const val RESPONSE = "Segunda mitad de la prueba."
    }

    @Before fun setUp() {
        NarrationTrace.reset()
        NarrationTrace.timelineEnabled = true
        ShadowMediaPlayer.setMediaInfoProvider { ShadowMediaPlayer.MediaInfo(PLAY_MS, 0) }
        piper = FakePiper(app)
        ShadowTextToSpeech.addLanguageAvailability(Locale("es", "ES"))
    }

    @After fun tearDown() {
        engines.forEach { it.release() }
        looper.idle()
        installed.forEach { it.deleteRecursively() }
        LiturgicalTtsManager.prepareAhead = true
        LiturgicalTtsManager.audioCache = true
        NarrationTrace.timelineEnabled = false
        NarrationTrace.reset()
    }

    private fun narrator(vararg packs: PiperVoicePack): LiturgicalTtsManager {
        val audio = LiturgicalTtsManager(piper).also { engines += it }
        audio.useInlineAudio(File(app.cacheDir, "prepare-ahead-audio").also { installed += it })
        packs.forEach { installed += installFixture(audio.piperVoices, it) }
        audio.setLanguage(AppLanguage.ES)
        audio.onInit(TextToSpeech.SUCCESS)
        audio.setVoiceMode(RecitationVoiceMode.DUAL_DIALOGUE)
        looper.idle()
        return audio
    }

    private fun advance(ms: Long) = looper.idleFor(Duration.ofMillis(ms))

    private fun runUntilSilent(audio: LiturgicalTtsManager): List<String> {
        val shown = mutableListOf<String>()
        fun look() { audio.currentlySpeaking.value?.let { if (shown.lastOrNull() != it) shown += it } }
        looper.idle(); look()
        var waited = 0L
        while (audio.isPlaying.value && waited < 120_000) { advance(5); waited += 5; look() }
        assertFalse("narration must end", audio.isPlaying.value)
        return shown
    }

    private fun events() = NarrationTrace.timeline()
    /** Milliseconds from the last accepted request. */
    private fun accepted() = events().last { it.name == Count.REQUESTS.label }.atNanos
    private fun at(name: String, phase: Char) = events().filter { it.name == name && it.phase == phase }.map { (it.atNanos - accepted()) / 1_000_000 }
    private fun starts() = at(Span.PLAYBACK.label, 'B')
    private fun ends() = at(Span.PLAYBACK.label, 'E')

    /** Never two syntheses at once: the open preparations and engine requests, over the whole timeline. */
    private fun assertOneSynthesisAtATime() {
        for (span in listOf(Span.PREPARE, Span.PIPER_REQUEST)) {
            var open = 0
            events().filter { it.name == span.label && it.phase != 'C' }.forEach {
                open += if (it.phase == 'B') 1 else -1
                assertTrue("${span.label}: at most one at a time", open <= 1)
            }
        }
    }

    // ------------------------------------------------------------------ the chime

    @Test fun audioReadyDuringTheChimeStartsWhenTheChimeEnds() {
        piper.synthMs = 100
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE)
        assertEquals(NarrationPhase.ACCEPTED, audio.phase.value)
        val shown = runUntilSilent(audio)
        assertEquals(listOf(LEADER, RESPONSE), shown)
        // The leader starts at the chime's 350 ms (base: 350 + 100), the response 900 ms after
        // the leader's real end (base: 900 + 100).
        assertEquals(listOf(350L, 350L + PLAY_MS + 900), starts())
        assertEquals(listOf(350L + PLAY_MS, 350L + PLAY_MS + 900 + PLAY_MS), ends())
        assertEquals(listOf(LEADER, RESPONSE), piper.synthesized.map { it.text })
        assertEquals(0L, NarrationTrace.calls(Span.AUDIO_WAIT))
        assertEquals("chime and breath, both traced", 2L, NarrationTrace.value(Count.PAUSES))
        assertOneSynthesisAtATime()
    }

    @Test fun audioSlowerThanTheChimeStartsWhenReadyWithoutAddingTheChime() {
        piper.synthMs = 600
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE)
        advance(400)
        assertEquals("waiting for the voice after the chime", NarrationPhase.PREPARING, audio.phase.value)
        runUntilSilent(audio)
        // Base: 350 + 600 = 950 ms. The response, made while the leader is heard, keeps 900 ms.
        assertEquals(listOf(600L, 600L + PLAY_MS + 900), starts())
        assertEquals(1L, NarrationTrace.calls(Span.AUDIO_WAIT))
        assertOneSynthesisAtATime()
    }

    /** The engine and player of the baseline (F4a): synthesis 400 ms, player 40 ms, 2 s per WAV. */
    @Test fun theBaselineFiguresWithTheEngineOfF4a() {
        ShadowMediaPlayer.setMediaInfoProvider { ShadowMediaPlayer.MediaInfo(PLAY_MS, 40) }
        piper.synthMs = 400
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE)
        runUntilSilent(audio)
        // Base 2.6.15: V at 790 ms (350 + 400 + 40) and R 1 340 ms after V (900 + 400 + 40).
        val v = starts()[0]
        val breath = starts()[1] - ends()[0]
        assertEquals(440L, v)
        assertEquals(940L, breath)

        // An announcement in three chunks, no chime. Base: first sound and each gap 440 ms.
        NarrationTrace.reset()
        val sentence = "Esta frase de prueba es larga a propósito para que el texto se corte en varios fragmentos sin perder ninguna palabra"
        audio.speakSingle(listOf("Uno", "Dos", "Tres").joinToString(" ") { "$it. $sentence." })
        runUntilSilent(audio)
        val gaps = starts().drop(1).zip(ends()).map { (b, e) -> b - e }
        assertEquals(440L, starts().first())
        assertTrue("several chunks", gaps.isNotEmpty())
        assertTrue("gaps $gaps", gaps.all { it == 40L })
        println("F1C|motor simulado F4a|toque_a_V_ms=$v|fin_V_a_inicio_R_ms=$breath|anuncio_primer_sonido_ms=${starts().first()}|huecos_ms=$gaps")
        assertOneSynthesisAtATime()
    }

    @Test fun aSingleVoiceHasNoChimeAndStartsWhenReady() {
        piper.synthMs = 100
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakSingle("Primer misterio gozoso.")
        runUntilSilent(audio)
        assertEquals(listOf(100L), starts())
        assertEquals(0L, NarrationTrace.calls(Span.CHIME_WAIT))
    }

    // ------------------------------------------------------------------ versicle and response

    /** The Angelus as its page asks for it: the two voices alternate and the repeated prayer is made once. */
    @Test fun theAngelusAlternatesTheTwoVoicesAndHighlightsItsPage() {
        piper.synthMs = 100
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.synthesisProfile = { CacheFixtures.profileEs }
        val angelus = com.example.data.repository.PrayerAndNovenaData.vaticanOfficialPrayers.first { it.id == "angelus" }
        val leader = angelus.leaderText.get(AppLanguage.ES)
        val response = angelus.responseText!!.get(AppLanguage.ES)
        audio.speakDialogue(leader, response)
        assertEquals(listOf(leader, response), runUntilSilent(audio))
        assertEquals("eighteen turns, the long prayer in two chunks", 19, starts().size)
        val made = piper.synthesized
        assertEquals("both voices speak", setOf(0, 1), made.map { it.speaker }.toSet())
        assertEquals(listOf(0, 1, 0, 1), made.take(4).map { it.speaker })
        assertTrue(made.none { Regex("""[VR]/|…""").containsMatchIn(it.text) })
        assertEquals("the Hail Mary's answer is made once", 1, made.count { it.text.startsWith("Santa María, Madre de Dios") })
        assertOneSynthesisAtATime()
    }

    /** «Guía»: only the versicles are heard, with time to answer each one. */
    @Test fun whenOnlyTheLeaderIsVoicedTheAnswersAreSilence() {
        piper.synthMs = 100
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.setVoiceMode(RecitationVoiceMode.MALE)
        audio.speakDialogue("V/. Envía tu Espíritu.\nR/. Y renovarás la faz de la tierra.\nV/. Oremos juntos.", "")
        runUntilSilent(audio)
        assertEquals(listOf("Envía tu Espíritu.", "Oremos juntos."), piper.synthesized.map { it.text })
        assertTrue("time to answer", starts()[1] - ends()[0] > 2_000)

        // You lead: the voice waits for your versicle before its first answer.
        NarrationTrace.reset()
        audio.setVoiceMode(RecitationVoiceMode.FEMALE)
        audio.speakDialogue("V/. Envía tu Espíritu y serán creadas.\nR/. Y renovarás la faz de la tierra.", "")
        runUntilSilent(audio)
        assertTrue("time to lead", starts().single() > 2_000)
    }

    // ------------------------------------------------------------------ the breath

    @Test fun theBreathCountsFromTheRealEndOfTheLeader() {
        piper.autoReply = false
        val audio = narrator(PiperVoicePack.SHARVARD)

        // The response is ready long before the leader ends: exactly 900 ms of breath.
        audio.speakDialogue(LEADER, RESPONSE)
        looper.idle()
        piper.reply(piper.synthesized.single(), true)
        advance(350)
        assertEquals(listOf(350L), starts())
        assertEquals(NarrationPhase.AUDIBLE, audio.phase.value)
        assertEquals("the response is made while the leader is heard", 2, piper.synthesized.size)
        advance(500)
        piper.reply(piper.synthesized[1], true)
        runUntilSilent(audio)
        assertEquals(listOf(350L, 350L + PLAY_MS + 900), starts())

        // The response is ready 1 200 ms after the leader's end: it starts then, not 900 ms later.
        NarrationTrace.reset()
        audio.speakDialogue(LEADER, RESPONSE)
        looper.idle()
        piper.reply(piper.synthesized[2], true)
        advance(350 + PLAY_MS.toLong())
        assertEquals(listOf(350L), starts())
        assertEquals(listOf(350L + PLAY_MS), ends())
        assertEquals("this step's two halves were asked for", 4, piper.synthesized.size)
        advance(900)
        assertEquals("after the breath, waiting for the response", NarrationPhase.PREPARING, audio.phase.value)
        assertEquals(1, starts().size)
        advance(300)
        piper.reply(piper.synthesized[3], true)
        looper.idle()
        assertEquals(listOf(350L, 350L + PLAY_MS + 1_200), starts())
        assertEquals(NarrationPhase.AUDIBLE, audio.phase.value)
        runUntilSilent(audio)
        assertEquals(NarrationPhase.IDLE, audio.phase.value)
        assertOneSynthesisAtATime()
    }

    @Test fun duringTheBreathThePhaseIsAcceptedNotPreparing() {
        piper.synthMs = 100
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE)
        advance(350 + PLAY_MS + 450L)
        assertTrue(audio.isPlaying.value)
        assertEquals(NarrationPhase.ACCEPTED, audio.phase.value)
        runUntilSilent(audio)
    }

    // ------------------------------------------------------------------ interruptions

    @Test fun pausingWhileTheAudioIsMadeDropsItAndItsLateResult() {
        piper.autoReply = false
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE)
        advance(200)
        val first = piper.synthesized.single()
        audio.pauseNarration()
        assertEquals(NarrationPhase.PAUSED, audio.phase.value)
        assertEquals(1L, NarrationTrace.value(Count.PREPARE_DISCARDED))
        // The late answer of the engine plays nothing.
        piper.reply(first, true)
        advance(5_000)
        assertTrue(starts().isEmpty())
        assertTrue(audio.isPlaying.value.not())

        // Continuing says the part again from its start, with a new synthesis.
        piper.autoReply = true
        piper.synthMs = 100
        audio.resume()
        val shown = runUntilSilent(audio)
        assertEquals(listOf(LEADER, RESPONSE), shown)
        assertEquals(listOf(LEADER, LEADER, RESPONSE), piper.synthesized.map { it.text })
        assertEquals(listOf(350L, 350L + PLAY_MS + 900), starts())
    }

    @Test fun fiveQuickSkipsPlayOnlyTheLastStepAndNothingOfTheOthers() {
        piper.synthMs = 300
        val audio = narrator(PiperVoicePack.SHARVARD)
        val shown = mutableListOf<String>()
        for (step in 1..5) {
            audio.speakDialogue("Paso $step, primera mitad.", "Paso $step, segunda mitad.")
            audio.currentlySpeaking.value?.let { shown += it }
            if (step < 5) advance(50)
        }
        val last = events().last { it.name == Count.REQUESTS.label }
        shown += runUntilSilent(audio).drop(1)
        assertEquals((1..5).map { "Paso $it, primera mitad." } + "Paso 5, segunda mitad.", shown)
        // Only the last step is heard, at its own times.
        assertEquals(listOf(350L, 350L + PLAY_MS + 900), starts())
        assertEquals(4L, NarrationTrace.value(Count.PREPARE_DISCARDED))
        // Nothing of a skipped step begins after the last request.
        val stale = events().filter { it.atNanos > last.atNanos && it.phase == 'B' && it.session != NarrationTrace.NONE && it.session < last.session }
        assertTrue("events of skipped steps: $stale", stale.isEmpty())
        assertOneSynthesisAtATime()
    }

    @Test fun stoppingDropsWhatIsBeingMade() {
        piper.synthMs = 600
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE)
        advance(200)
        audio.stop()
        assertEquals(NarrationPhase.IDLE, audio.phase.value)
        advance(5_000)
        assertTrue(starts().isEmpty())
        assertEquals(1L, NarrationTrace.value(Count.PREPARE_DISCARDED))
    }

    // ------------------------------------------------------------------ failures and Android

    @Test fun aChunkThatCannotBeMadeIsReadByAndroidWithoutStoppingTheOneHeard() {
        piper.autoReply = false
        val sentence = "Esta frase de prueba es larga a propósito para que el texto se corte en varios fragmentos sin perder ninguna palabra"
        val text = listOf("Uno", "Dos", "Tres").joinToString(" ") { "$it. $sentence." }
        val audio = narrator(PiperVoicePack.SHARVARD)
        val androidBefore = spokenByAndroid().size
        audio.speakSingle(text)
        looper.idle()
        piper.reply(piper.synthesized.single(), true)
        looper.idle()
        assertEquals(listOf(0L), starts())
        // The next chunk is made while the first is heard, and fails.
        assertEquals(2, piper.synthesized.size)
        piper.reply(piper.synthesized[1], false)
        advance(PLAY_MS - 1L)
        assertTrue("the chunk being heard is not cut", ends().isEmpty())
        runUntilSilent(audio)
        assertEquals(listOf(PLAY_MS.toLong()), ends())
        val android = spokenByAndroid().drop(androidBefore)
        // From the failed chunk on, Android reads the rest once: nothing repeated or skipped.
        assertEquals(piper.synthesized[1].text, android.first())
        val heard = (listOf(piper.synthesized[0].text) + android).joinToString(" ")
        assertEquals(text.replace(Regex("\\s+"), " "), heard.replace(Regex("\\s+"), " "))
        assertEquals(1L, NarrationTrace.value(Count.ANDROID_FALLBACKS))
        assertEquals(2, piper.synthesized.size)
    }

    @Test fun androidOnlyIsTheQueueOf2615() {
        val audio = narrator()
        val androidBefore = spokenByAndroid().size
        audio.speakDialogue(LEADER, RESPONSE)
        runUntilSilent(audio)
        assertEquals(listOf(LEADER, RESPONSE), spokenByAndroid().drop(androidBefore))
        assertEquals(0, piper.binds)
        assertEquals(0L, NarrationTrace.calls(Span.PREPARE))
        assertEquals(0L, NarrationTrace.value(Count.PREPARE_DISCARDED))
    }

    @Test fun piperLeaderWithAndroidResponseAndTheReverseKeepTheBreath() {
        piper.synthMs = 100
        val audio = narrator(PiperVoicePack.ALD)
        audio.speakDialogue(LEADER, RESPONSE)
        runUntilSilent(audio)
        assertEquals(listOf(350L), starts())
        val androidStart = at(Span.ANDROID_UTTERANCE.label, 'B')
        assertEquals(listOf(350L + PLAY_MS + 900), androidStart)
        assertEquals(RESPONSE, spokenByAndroid().last())

        runBlocking { UserPreferencesStore(app).setNarrationVoice("es", "leader", ANDROID_AUTOMATIC) }
        waitUntil("the saved choice reaches the narrator") { audio.savedVoices["es.leader"] == ANDROID_AUTOMATIC }
        try {
            NarrationTrace.reset()
            val androidBefore = spokenByAndroid().size
            val sentBefore = piper.synthesized.size
            audio.speakDialogue(LEADER, RESPONSE)
            runUntilSilent(audio)
            assertEquals(listOf(LEADER), spokenByAndroid().drop(androidBefore))
            assertEquals(listOf(RESPONSE), piper.synthesized.drop(sentBefore).map { it.text })
            // The response is made once the leader is heard on Android and starts 900 ms after its end.
            val leaderEnd = at(Span.ANDROID_UTTERANCE.label, 'E').single()
            assertEquals(listOf(leaderEnd + 900), starts())
            assertEquals(0L, NarrationTrace.calls(Span.AUDIO_WAIT))
        } finally {
            runBlocking { UserPreferencesStore(app).setNarrationVoice("es", "leader", null) }
        }
    }

    // ------------------------------------------------------------------ switches

    @Test fun withBothSwitchesOffTheQueueIsThatOf2615() {
        LiturgicalTtsManager.prepareAhead = false
        LiturgicalTtsManager.audioCache = false
        piper.synthMs = 400
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE)
        runUntilSilent(audio)
        // 2.6.15: chime, then synthesis; breath, then synthesis.
        assertEquals(listOf(350L + 400, 350L + 400 + PLAY_MS + 900 + 400), starts())
        assertEquals(0L, NarrationTrace.calls(Span.PREPARE))
        assertEquals(0L, NarrationTrace.calls(Span.AUDIO_WAIT))
        assertEquals(0L, NarrationTrace.calls(Span.CACHE))
        assertTrue("no temporary file left", app.cacheDir.listFiles().orEmpty().none { it.name.startsWith("piper-") })
    }

    @Test fun withoutPreparingAheadTheCacheKeepsTheOldOrder() {
        LiturgicalTtsManager.prepareAhead = false
        piper.synthMs = 400
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE)
        runUntilSilent(audio)
        assertEquals(listOf(350L + 400, 350L + 400 + PLAY_MS + 900 + 400), starts())
        assertEquals(0L, NarrationTrace.calls(Span.PREPARE))
    }

    // ------------------------------------------------------------------ the next request

    @Test fun theAnnouncedNextStepIsMadeOnceTheLastChunkIsHeardAndUsedAtTheChime() {
        piper.synthMs = 600
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE, upcoming = UpcomingSpeech.dialogue("Tercera mitad.", "Cuarta mitad."))
        advance(600 + PLAY_MS + 900 - 1L)
        assertEquals("nothing of the next step before the last chunk is heard", 2, piper.synthesized.size)
        advance(1)
        assertEquals(3, piper.synthesized.size)
        runUntilSilent(audio)

        NarrationTrace.reset()
        audio.speakDialogue("Tercera mitad.", "Cuarta mitad.")
        runUntilSilent(audio)
        // Its leader was ready: it starts at the chime's end (without: 600 ms).
        assertEquals(listOf(350L, 350L + PLAY_MS + 900), starts())
        assertEquals(listOf(LEADER, RESPONSE, "Tercera mitad.", "Cuarta mitad."), piper.synthesized.map { it.text })
        assertEquals(0L, NarrationTrace.value(Count.PREPARE_DISCARDED))
        assertOneSynthesisAtATime()
    }

    @Test fun anotherNextStepOrAStopDropsWhatWasAnnounced() {
        piper.synthMs = 100
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue(LEADER, RESPONSE, upcoming = UpcomingSpeech.dialogue("Tercera mitad.", "Cuarta mitad."))
        runUntilSilent(audio)
        audio.speakDialogue("Otra mitad.", "Y otra más.")
        assertEquals(1L, NarrationTrace.value(Count.PREPARE_DISCARDED))
        runUntilSilent(audio)
        assertEquals(listOf(LEADER, RESPONSE, "Tercera mitad.", "Otra mitad.", "Y otra más."), piper.synthesized.map { it.text })

        audio.speakSingle("Un anuncio.", upcoming = UpcomingSpeech.single("El siguiente anuncio."))
        runUntilSilent(audio)
        audio.stop()
        assertEquals(2L, NarrationTrace.value(Count.PREPARE_DISCARDED))

        // Asked exactly as announced: used, with no new synthesis.
        audio.speakSingle("Un anuncio.", upcoming = UpcomingSpeech.single("El siguiente anuncio."))
        runUntilSilent(audio)
        val sent = piper.synthesized.size
        audio.speakSingle("El siguiente anuncio.")
        runUntilSilent(audio)
        assertEquals("used as announced", sent, piper.synthesized.size)
    }

    private fun spokenByAndroid() = shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance()).spokenTextList

    private fun waitUntil(what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < deadline) { "timed out waiting: $what" }
            Thread.sleep(5)
            looper.idle()
        }
    }
}
