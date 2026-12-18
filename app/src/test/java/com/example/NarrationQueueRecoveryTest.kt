package com.example

import android.app.Application
import android.media.AudioAttributes
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.NarrationPhase
import com.example.data.audio.PiperAudioPlayer
import com.example.data.audio.PiperTtsService
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.RecitationVoiceMode
import com.example.data.audio.UpcomingSpeech
import com.example.data.diagnostics.NarrationTrace
import com.example.data.diagnostics.NarrationTrace.Count
import com.example.data.diagnostics.NarrationTrace.Span
import com.example.data.models.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
 * Failures around the audio made ahead (performance plan, F1C fix), on a virtual clock: a
 * failed synthesis never decides the voice of a request it was not made in, nothing made for
 * another step delays the real one, a first chunk that cannot be made is read by Android once,
 * and a pause in the reader's gap leaves nothing to play late.
 *
 * The `:piper` process is [FakePiper]; its times are chosen by each test and are never a phone
 * latency. The player prepares in 0 ms and every WAV lasts [PLAY_MS].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NarrationQueueRecoveryTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val looper get() = shadowOf(Looper.getMainLooper())
    private val engines = mutableListOf<LiturgicalTtsManager>()
    private val installed = mutableListOf<File>()
    private lateinit var piper: FakePiper
    private lateinit var audioRoot: File

    private companion object {
        const val PLAY_MS = 2_000
        const val LEADER = "Primera mitad de la prueba."
        const val RESPONSE = "Segunda mitad de la prueba."
        const val NEXT_LEADER = "Primera mitad del paso siguiente."
        const val NEXT_RESPONSE = "Segunda mitad del paso siguiente."
        const val OTHER_LEADER = "Primera mitad de otro paso."
        const val OTHER_RESPONSE = "Segunda mitad de otro paso."
        val PASSAGES = listOf("En el principio creó Dios.", "La tierra era caos y vacío.", "Dijo Dios: haya luz.")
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
        audioRoot = File(app.cacheDir, "queue-recovery-audio").also { installed += it }
        audio.useInlineAudio(audioRoot)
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
    private fun spokenByAndroid() = shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance()).spokenTextList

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

    /**
     * A first step whose next step is announced, with every answer held: once its response is
     * heard, the announced leader is asked for and left waiting. Returns that request.
     */
    private fun firstStepLeavingTheNextOneBeingMade(audio: LiturgicalTtsManager): FakePiper.Received {
        piper.autoReply = false
        audio.speakDialogue(LEADER, RESPONSE, upcoming = UpcomingSpeech.dialogue(NEXT_LEADER, NEXT_RESPONSE))
        looper.idle()
        piper.reply(piper.synthesized.single(), true)
        advance(350)
        assertEquals("the response is made while the leader is heard", 2, piper.synthesized.size)
        piper.reply(piper.synthesized[1], true)
        advance(PLAY_MS + 900L + 5)
        assertEquals("the next step is asked for once the last chunk is heard", 3, piper.synthesized.size)
        val guess = piper.synthesized[2]
        assertEquals(NEXT_LEADER, guess.text)
        return guess
    }

    // ------------------------------------------------------------------ the first chunk fails

    @Test fun aFirstChunkThatCannotBeMadeDuringTheChimeIsReadByAndroidOnce() {
        piper.autoReply = false
        val audio = narrator(PiperVoicePack.SHARVARD)
        val androidBefore = spokenByAndroid().size
        audio.speakDialogue(LEADER, RESPONSE)
        looper.idle()
        piper.reply(piper.synthesized.single(), false)
        runUntilSilent(audio)
        // Both halves are given their turn (the text shown for an Android utterance lasts 0 virtual
        // ms under Robolectric, so it is checked by its spans, not by sampling what is shown).
        assertEquals(2, at(Span.PART.label, 'B').size)
        // From the failed chunk on, Android reads the step once, as 2.6.15: nothing repeated or skipped.
        assertEquals(listOf(LEADER, RESPONSE), spokenByAndroid().drop(androidBefore))
        assertTrue("no offline audio is heard", starts().isEmpty())
        assertEquals("the response is not asked of the offline voice after it failed", 1, piper.synthesized.size)
        // One per half with an offline voice read by Android (the counter's meaning, as in 2.6.15's queue).
        assertEquals(2L, NarrationTrace.value(Count.ANDROID_FALLBACKS))
        // The chime is kept and not added to; the breath counts from the leader's real end.
        val androidStarts = at(Span.ANDROID_UTTERANCE.label, 'B')
        val androidEnds = at(Span.ANDROID_UTTERANCE.label, 'E')
        assertEquals(350L, androidStarts[0])
        assertEquals(androidEnds[0] + 900, androidStarts[1])
        assertEquals(NarrationPhase.IDLE, audio.phase.value)
    }

    // ------------------------------------------------------------------ the announced step failed

    @Test fun anAnnouncedChunkThatAlreadyFailedIsNotUsedAndTheNextStepIsHeardOffline() {
        val audio = narrator(PiperVoicePack.SHARVARD)
        val guess = firstStepLeavingTheNextOneBeingMade(audio)
        // The guess fails while the response is heard: what is heard goes on.
        piper.reply(guess, false)
        runUntilSilent(audio)
        assertEquals(2, starts().size)

        NarrationTrace.reset()
        piper.autoReply = true
        piper.synthMs = 100
        val androidBefore = spokenByAndroid().size
        audio.speakDialogue(NEXT_LEADER, NEXT_RESPONSE)
        runUntilSilent(audio)
        // The step makes its own audio and is heard with the offline voice, at the usual times.
        assertTrue("nothing read by Android", spokenByAndroid().drop(androidBefore).isEmpty())
        assertEquals(0L, NarrationTrace.value(Count.ANDROID_FALLBACKS))
        assertEquals(listOf(350L, 350L + PLAY_MS + 900), starts())
        assertEquals(listOf(LEADER, RESPONSE, NEXT_LEADER, NEXT_LEADER, NEXT_RESPONSE), piper.synthesized.map { it.text })
        assertOneSynthesisAtATime()
    }

    @Test fun anAdoptedChunkThatFailsIsMadeAgainBeforeAndroidReadsIt() {
        val audio = narrator(PiperVoicePack.SHARVARD)
        firstStepLeavingTheNextOneBeingMade(audio)
        runUntilSilent(audio)

        NarrationTrace.reset()
        val androidBefore = spokenByAndroid().size
        audio.speakDialogue(NEXT_LEADER, NEXT_RESPONSE)
        assertEquals("the announced chunk is used: nothing new is asked", 3, piper.synthesized.size)
        advance(350)
        assertEquals(NarrationPhase.PREPARING, audio.phase.value)
        // `:piper` dies with the announced chunk in it: this request asks once more, on a new connection.
        piper.autoReply = true
        piper.synthMs = 100
        piper.die()
        looper.idle()
        assertEquals(4, piper.synthesized.size)
        assertEquals(NEXT_LEADER, piper.synthesized[3].text)
        assertEquals(2, piper.binds)
        runUntilSilent(audio)
        assertTrue("nothing read by Android", spokenByAndroid().drop(androidBefore).isEmpty())
        assertEquals(0L, NarrationTrace.value(Count.ANDROID_FALLBACKS))
        assertEquals(listOf(450L, 450L + PLAY_MS + 900), starts())
        assertEquals(listOf(LEADER, RESPONSE, NEXT_LEADER, NEXT_LEADER, NEXT_RESPONSE), piper.synthesized.map { it.text })
        assertOneSynthesisAtATime()
    }

    @Test fun aChunkMadeForAnotherStepIsDroppedBeforeTheRealOneIsAskedFor() {
        val audio = narrator(PiperVoicePack.SHARVARD)
        val guess = firstStepLeavingTheNextOneBeingMade(audio)
        runUntilSilent(audio)

        NarrationTrace.reset()
        piper.autoReply = true
        piper.synthMs = 100
        audio.speakDialogue(OTHER_LEADER, OTHER_RESPONSE)
        runUntilSilent(audio)
        val sent = piper.received
        val cancelled = sent.indexOfFirst { it.what == PiperTtsService.CANCEL && it.id == guess.id }
        val asked = sent.indexOfFirst { it.what == PiperTtsService.SYNTHESIZE && it.text == OTHER_LEADER }
        assertTrue("the guess is cancelled ($cancelled) before the real leader is asked for ($asked)", cancelled in 0 until asked)
        assertEquals(1L, NarrationTrace.value(Count.PREPARE_DISCARDED))
        assertEquals(listOf(350L, 350L + PLAY_MS + 900), starts())
        assertOneSynthesisAtATime()
    }

    // ------------------------------------------------------------------ the 2.6.15 order with the cache

    @Test fun withTheCacheAndWithoutPreparingAheadAFailedResponseIsReadByAndroidOnce() {
        LiturgicalTtsManager.prepareAhead = false
        piper.autoReply = false
        val audio = narrator(PiperVoicePack.SHARVARD)
        val androidBefore = spokenByAndroid().size
        audio.speakDialogue(LEADER, RESPONSE)
        advance(350)
        // 2.6.15 order: the leader is asked for after the chime.
        piper.reply(piper.synthesized.single(), true)
        looper.idle()
        assertEquals(listOf(350L), starts())
        advance(PLAY_MS + 900L + 5)
        assertEquals("the response is asked for after the breath", 2, piper.synthesized.size)
        assertEquals(NarrationPhase.PREPARING, audio.phase.value)
        piper.reply(piper.synthesized[1], false)
        runUntilSilent(audio)
        assertEquals(listOf(RESPONSE), spokenByAndroid().drop(androidBefore))
        assertEquals(1, starts().size)
        assertEquals(1L, NarrationTrace.value(Count.ANDROID_FALLBACKS))
        assertEquals(0L, NarrationTrace.calls(Span.PREPARE))
        assertEquals(NarrationPhase.IDLE, audio.phase.value)
        assertTrue("no generated file left", audioRoot.walk().none { it.isFile && it.name.endsWith(".wav") })
    }

    // ------------------------------------------------------------------ the reader's 260 ms

    @Test fun stoppingInTheReadersGapDropsTheNextPassageBeingMade() {
        // Longer than a passage: the next one is still being made during the queue's 260 ms.
        piper.synthMs = 2_500
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakSingle(PASSAGES[0], title = "Génesis 1", upcoming = UpcomingSpeech.single(PASSAGES[1]))
        runUntilSilent(audio)
        advance(100)
        assertEquals("the next passage is being made", 2, piper.synthesized.size)
        assertEquals(NarrationPhase.IDLE, audio.phase.value)
        // The reader's pause in its gap (SpeechQueue.pause stops the narrator).
        audio.stop()
        assertEquals(1L, NarrationTrace.value(Count.PREPARE_DISCARDED))
        // The service is told on its own thread (here, the main looper).
        looper.idle()
        assertTrue(piper.received.any { it.what == PiperTtsService.CANCEL && it.id == piper.synthesized[1].id })
        // The late answer of the engine plays nothing.
        advance(5_000)
        assertEquals(1, starts().size)
        assertFalse(audio.isPlaying.value)
        assertEquals(NarrationPhase.IDLE, audio.phase.value)

        // Listening again from that passage makes it anew, heard with the offline voice.
        NarrationTrace.reset()
        piper.synthMs = 100
        val androidBefore = spokenByAndroid().size
        audio.speakSingle(PASSAGES[1], title = "Génesis 1", upcoming = UpcomingSpeech.single(PASSAGES[2]))
        runUntilSilent(audio)
        assertEquals(listOf(100L), starts())
        assertTrue(spokenByAndroid().drop(androidBefore).isEmpty())
        assertEquals(listOf(PASSAGES[0], PASSAGES[1], PASSAGES[1], PASSAGES[2]), piper.synthesized.map { it.text })
        assertOneSynthesisAtATime()
    }

    @Test fun aPauseFromTheNotificationInTheReadersGapChangesNothingAndTheNextPassageUsesItsAudio() {
        piper.synthMs = 2_500
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakSingle(PASSAGES[0], title = "Génesis 1", upcoming = UpcomingSpeech.single(PASSAGES[1]))
        runUntilSilent(audio)
        advance(100)
        // Nothing is being said, so there is nothing to interrupt (as 2.6.15): the queue goes on.
        audio.pauseNarration()
        assertFalse(audio.interrupted.value)
        assertEquals(NarrationPhase.IDLE, audio.phase.value)
        assertEquals(0L, NarrationTrace.value(Count.PREPARE_DISCARDED))
        advance(160)
        NarrationTrace.reset()
        val androidBefore = spokenByAndroid().size
        audio.speakSingle(PASSAGES[1], title = "Génesis 1")
        runUntilSilent(audio)
        // The passage made in the gap is used: heard once it is ready, sooner than a new synthesis.
        assertEquals(1, starts().size)
        assertTrue("started at ${starts()}", starts().single() < 2_500)
        assertTrue(spokenByAndroid().drop(androidBefore).isEmpty())
        assertEquals(listOf(PASSAGES[0], PASSAGES[1]), piper.synthesized.map { it.text })
        assertEquals(0L, NarrationTrace.value(Count.PREPARE_DISCARDED))
    }

    // ------------------------------------------------------------------ the player's start callback

    @Test fun aFailingStartCallbackNeitherCutsTheAudioNorEscapes() {
        val wav = File(app.cacheDir, "start-callback.wav").apply { writeBytes(ByteArray(64)) }
        installed += wav
        val player = PiperAudioPlayer(AudioAttributes.Builder().build())
        val scope = MainScope()
        try {
            for (failure in listOf(IllegalStateException("callback"), IllegalArgumentException("callback"))) {
                var outcome: Result<Unit>? = null
                scope.launch(Dispatchers.Main.immediate) {
                    outcome = runCatching { player.play(wav) { throw failure } }
                }
                looper.idle()
                advance(PLAY_MS - 1L)
                assertNull("the audio is still heard after its callback failed (${failure.javaClass.simpleName})", outcome)
                advance(1)
                assertTrue("played to its end: $outcome", outcome?.isSuccess == true)
            }
        } finally {
            scope.cancel()
        }
    }

    // ------------------------------------------------------------------ the inventory on resume

    @Test fun returningToTheAppKeepsTheInventoryAndPublishesOnlyAChange() {
        val audio = narrator(PiperVoicePack.SHARVARD)
        val sharvard = PiperVoicePack.SHARVARD.speakers.first().key
        val ald = PiperVoicePack.ALD.speakers.first().key
        assertTrue(sharvard in audio.voiceOptions.value.map { it.name })

        // Nothing changed: the language is applied again (one rebuild, as before) and the
        // background read publishes nothing more.
        NarrationTrace.reset()
        audio.refreshAvailability()
        settle()
        assertEquals(1L, NarrationTrace.calls(Span.VOICE_OPTIONS))

        // A voice installed while away is offered once the background read sees it.
        installed += installFixture(audio.piperVoices, PiperVoicePack.ALD)
        audio.refreshAvailability()
        waitUntil("the new voice is offered") { ald in audio.voiceOptions.value.map { it.name } }
        assertTrue(sharvard in audio.voiceOptions.value.map { it.name })

        // And a voice whose files went away is offered no more.
        File(audio.piperVoices.directory(PiperVoicePack.ALD), "model.onnx").delete()
        audio.refreshAvailability()
        waitUntil("the removed voice is gone") { ald !in audio.voiceOptions.value.map { it.name } }
        audio.speakDialogue(LEADER, RESPONSE)
        runUntilSilent(audio)
        assertTrue(piper.synthesized.none { it.pack == PiperVoicePack.ALD.name })
    }

    private fun settle() {
        repeat(4) { Thread.sleep(50); looper.idle() }
    }

    private fun waitUntil(what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < deadline) { "timed out waiting: $what" }
            Thread.sleep(5)
            looper.idle()
        }
    }
}
