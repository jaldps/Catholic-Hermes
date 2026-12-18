package com.example

import android.app.Application
import android.os.Looper
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.NarrationPhase
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.RecitationVoiceMode
import com.example.data.audio.UpcomingSpeech
import com.example.data.diagnostics.NarrationTrace
import com.example.data.diagnostics.NarrationTrace.Count
import com.example.data.diagnostics.NarrationTrace.Span
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.data.repository.PrayerAndNovenaData
import com.example.ui.components.NarrationReaderSwitches
import com.example.ui.components.PREPARING_VISIBLE_AFTER_MS
import com.example.ui.components.preparingVisible
import com.example.ui.components.preparingVoiceLabel
import com.example.ui.screens.GuideStep
import com.example.ui.screens.Said
import com.example.ui.screens.StepSpeech
import com.example.ui.screens.buildRosaryGuide
import com.example.ui.screens.speakStep
import com.example.ui.screens.stepSpeech
import com.example.ui.screens.upcomingPassage
import com.example.ui.screens.upcomingStepSpeech
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
 * The readers' part of the performance plan (F1D): the Rosary and the chaplets, the Bible and the
 * Mass give the narrator the next request they will make, only while narrating, and never move
 * ahead; «Preparing voice…» appears only after 250 ms of real waiting.
 *
 * The `:piper` process is [FakePiper] and the clock is virtual: the figures are what the readers
 * add or save, never a phone latency.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NarrationReadersTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val looper get() = shadowOf(Looper.getMainLooper())
    private val engines = mutableListOf<LiturgicalTtsManager>()
    private val installed = mutableListOf<File>()
    private lateinit var piper: FakePiper

    private companion object {
        const val PLAY_MS = 2_000
        val ONE = step("Primera mitad del paso uno.", "Segunda mitad del paso uno.")
        val TWO = step("Primera mitad del paso dos.", "Segunda mitad del paso dos.")
        val THREE = step("Primera mitad del paso tres.", "Segunda mitad del paso tres.")

        /** A fictitious step said as leader and response. */
        fun step(leader: String, response: String) = GuideStep(name = "Prueba", rubric = "", leader = leader, response = response, bead = 0, section = 0)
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
        NarrationReaderSwitches.rosaryUpcoming = true
        NarrationReaderSwitches.readingUpcoming = true
        NarrationReaderSwitches.preparingIndicator = true
        NarrationTrace.timelineEnabled = false
        NarrationTrace.reset()
    }

    private fun narrator(): LiturgicalTtsManager {
        val audio = LiturgicalTtsManager(piper).also { engines += it }
        audio.useInlineAudio(File(app.cacheDir, "readers-audio").also { installed += it })
        installed += installFixture(audio.piperVoices, PiperVoicePack.SHARVARD)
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
    private fun accepted() = events().last { it.name == Count.REQUESTS.label }.atNanos
    /** Milliseconds from the last accepted request to each start of audio. */
    private fun starts() = events().filter { it.name == Span.PLAYBACK.label && it.phase == 'B' }.map { (it.atNanos - accepted()) / 1_000_000 }

    private fun UpcomingSpeech?.words() = this?.let { listOf(it.leader, it.response, it.dialogue.toString(), it.female.toString()) }
    private fun StepSpeech.words() = asUpcoming().words()

    // ------------------------------------------------------------------ what a step says

    @Test fun eachRosaryStepSaysWhat2615SaidAndItsHintIsExactlyTheNextStep() {
        val creed = Said("Creo", "Amén.")
        for (lang in AppLanguage.entries) {
            val steps = buildRosaryGuide(PrayerAndNovenaData.joyfulMysteries, creed, lang).steps
            steps.forEachIndexed { i, s ->
                // 2.6.15: a prayer with a response is a dialogue; any other is read in one voice,
                // an announced mystery with its reflection and meditation.
                val expected = if (s.response.isBlank()) StepSpeech.Single(
                    s.mysteryReflection?.let { r ->
                        listOfNotNull(s.leader, r.author.get(lang) + ". " + r.quote.get(lang), s.meditation).joinToString("\n\n")
                    } ?: s.narration
                ) else StepSpeech.Dialogue(s.leader, s.response)
                assertEquals("$lang $i", expected, stepSpeech(s, lang))
                val next = steps.getOrNull(i + 1)
                val hint = upcomingStepSpeech(next, lang, speaking = true)
                if (next == null) assertNull("no hint after the last step", hint)
                else assertEquals("$lang $i", stepSpeech(next, lang).words(), hint.words())
            }
        }
    }

    @Test fun noRosaryHintWhileSilentOrWithTheSwitchOff() {
        assertNull(upcomingStepSpeech(TWO, AppLanguage.ES, speaking = false))
        assertNull(upcomingStepSpeech(TWO, AppLanguage.ES, speaking = true, enabled = false))
        assertNull(upcomingStepSpeech(null, AppLanguage.ES, speaking = true))
        assertNotNull(upcomingStepSpeech(TWO, AppLanguage.ES, speaking = true))
    }

    @Test fun aPassageHintIsTheQueueOwnNextPassage() {
        val verses = listOf("Primer versículo.", "Segundo versículo.", " ", "Cuarto versículo.")
        assertEquals(listOf("Segundo versículo.", "", "false", "false"), upcomingPassage(verses, 0).words())
        assertNull("a blank passage stops the queue: nothing to make", upcomingPassage(verses, 1))
        assertNull("nothing after the last passage", upcomingPassage(verses, 3))
        assertNull("switch off", upcomingPassage(verses, 0, enabled = false))
    }

    // ------------------------------------------------------------------ the Rosary with the narrator

    @Test fun prayingAloudMakesTheNextStepAheadButNeverSpeaksItOrMovesOn() {
        piper.synthMs = 600
        val audio = narrator()
        audio.speakStep(ONE, TWO, AppLanguage.ES, "Santo Rosario · Prueba", speaking = true)
        val shown = runUntilSilent(audio)
        assertEquals("only the step on screen is heard", listOf(ONE.leader, ONE.response), shown)
        assertEquals("the next step's first half is made ahead", listOf(ONE.leader, ONE.response, TWO.leader), piper.synthesized.map { it.text })
        // Waiting on the step: nothing more is said or asked, the narrator stays silent.
        advance(2_000)
        assertFalse(audio.isPlaying.value)
        assertEquals(1L, NarrationTrace.value(Count.REQUESTS))
        assertEquals(2, starts().size)

        // The person goes to the next step: its leader was ready and starts at the chime's end
        // (without the hint: 600 ms), its response after the usual breath.
        NarrationTrace.reset()
        audio.speakStep(TWO, THREE, AppLanguage.ES, "Santo Rosario · Prueba", speaking = true)
        assertEquals(listOf(TWO.leader, TWO.response), runUntilSilent(audio))
        assertEquals(listOf(350L, 350L + PLAY_MS + 900), starts())
        assertEquals(0L, NarrationTrace.value(Count.PREPARE_DISCARDED))
    }

    @Test fun silentOrSwitchedOffTheStepIsSpokenAsBeforeWithNoHint() {
        piper.synthMs = 600
        val audio = narrator()
        audio.speakStep(ONE, TWO, AppLanguage.ES, "Santo Rosario · Prueba", speaking = false)
        runUntilSilent(audio)
        NarrationReaderSwitches.rosaryUpcoming = false
        NarrationTrace.reset()
        audio.speakStep(TWO, THREE, AppLanguage.ES, "Santo Rosario · Prueba", speaking = true)
        runUntilSilent(audio)
        assertEquals(listOf(ONE.leader, ONE.response, TWO.leader, TWO.response), piper.synthesized.map { it.text })
        // As with F1C alone: the chime, then the leader as soon as it is made.
        assertEquals(listOf(600L, 600L + PLAY_MS + 900), starts())
        assertEquals(0L, NarrationTrace.value(Count.PREPARE_DISCARDED))
    }

    @Test fun goingBackInsteadOfOnDropsTheHintAndSaysTheChosenStep() {
        piper.synthMs = 100
        val audio = narrator()
        audio.speakStep(TWO, THREE, AppLanguage.ES, "Santo Rosario · Prueba", speaking = true)
        runUntilSilent(audio)
        audio.speakStep(ONE, TWO, AppLanguage.ES, "Santo Rosario · Prueba", speaking = true)
        assertEquals("the step after TWO is not the one asked for", 1L, NarrationTrace.value(Count.PREPARE_DISCARDED))
        assertEquals(listOf(ONE.leader, ONE.response), runUntilSilent(audio))
        assertEquals(
            listOf(TWO.leader, TWO.response, THREE.leader, ONE.leader, ONE.response, TWO.leader),
            piper.synthesized.map { it.text }
        )
    }

    // ------------------------------------------------------------------ the Bible and the Mass

    /** What the listening queue does: each passage with the hint of the next, then 260 ms. */
    private fun readLikeTheQueue(audio: LiturgicalTtsManager, passages: List<String>): List<Long> {
        val firstSounds = mutableListOf<Long>()
        passages.indices.forEach { i ->
            NarrationTrace.reset()
            audio.speakSingle(passages[i], title = "Génesis 1", upcoming = upcomingPassage(passages, i))
            assertEquals(listOf(passages[i]), runUntilSilent(audio))
            firstSounds += starts().single()
            advance(260)
        }
        return firstSounds
    }

    @Test fun aChapterMakesTheNextPassageWhileTheCurrentOneIsHeard() {
        piper.synthMs = 600
        val audio = narrator()
        val passages = listOf("En el principio creó Dios.", "La tierra era caos y vacío.", "Dijo Dios: haya luz.")
        // The first passage waits for its synthesis; the next ones were made while the previous was heard.
        assertEquals(listOf(600L, 0L, 0L), readLikeTheQueue(audio, passages))
        assertEquals(passages, piper.synthesized.map { it.text })
        assertEquals(0L, NarrationTrace.value(Count.PREPARE_DISCARDED))
    }

    @Test fun withTheReadingSwitchOffEachPassageWaitsAsBefore() {
        NarrationReaderSwitches.readingUpcoming = false
        piper.synthMs = 600
        val audio = narrator()
        val passages = listOf("En el principio creó Dios.", "La tierra era caos y vacío.")
        assertEquals(listOf(600L, 600L), readLikeTheQueue(audio, passages))
    }

    @Test fun stoppingTheQueueDropsTheNextPassage() {
        piper.synthMs = 100
        val audio = narrator()
        val passages = listOf("En el principio creó Dios.", "La tierra era caos y vacío.")
        audio.speakSingle(passages[0], upcoming = upcomingPassage(passages, 0))
        runUntilSilent(audio)
        // A new chapter, source or day stops the queue (SpeechQueue.stop): the passage made ahead goes.
        audio.stop()
        assertEquals(1L, NarrationTrace.value(Count.PREPARE_DISCARDED))
    }

    // ------------------------------------------------------------------ «Preparing voice…»

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test fun theIndicatorNeeds250msOfPreparingAndNeverShowsForTheChimeOrTheBreath() = runTest {
        val phase = MutableStateFlow(NarrationPhase.IDLE)
        val seen = mutableListOf<Pair<Long, Boolean>>()
        val job = launch { phase.preparingVisible().collect { seen += currentTime to it } }
        fun set(value: NarrationPhase, thenWait: Long) { phase.value = value; runCurrent(); advanceTimeBy(thenWait); runCurrent() }
        runCurrent()
        set(NarrationPhase.ACCEPTED, 350)       // the chime: 0..350
        set(NarrationPhase.PREPARING, 249)      // 350..599: too short to show
        set(NarrationPhase.AUDIBLE, 2_000)      // 599..2599
        set(NarrationPhase.ACCEPTED, 900)       // the breath: 2599..3499
        set(NarrationPhase.PREPARING, 100)      // 3499..3599
        set(NarrationPhase.ACCEPTED, 10)        // 3599..3609: a change resets the wait
        set(NarrationPhase.PREPARING, 200)      // 3609..3809
        set(NarrationPhase.AUDIBLE, 1_000)      // 3809..4809
        set(NarrationPhase.PREPARING, 400)      // 4809..5209: shown at 5059
        set(NarrationPhase.AUDIBLE, 10)         // hidden as soon as the voice is heard
        job.cancel()
        assertEquals(listOf(0L to false, 4809L + PREPARING_VISIBLE_AFTER_MS to true, 5209L to false), seen)
    }

    /** What the indicator would show over a whole dialogue, from the narrator's own phases. */
    private fun indicatorDuringADialogue(synthMs: Long): List<Pair<Long, Boolean>> {
        piper.synthMs = synthMs
        val audio = narrator()
        val seen = mutableListOf<Pair<Long, Boolean>>()
        val scope = MainScope()
        val start = SystemClock.uptimeMillis()
        scope.launch(Dispatchers.Main) { audio.phase.preparingVisible().collect { seen += (SystemClock.uptimeMillis() - start) to it } }
        looper.idle()
        audio.speakDialogue(ONE.leader, ONE.response)
        runUntilSilent(audio)
        advance(1_000)
        scope.cancel()
        return seen
    }

    @Test fun audioReadyDuringTheChimeNeverFlashesTheIndicator() {
        assertEquals(listOf(0L to false), indicatorDuringADialogue(synthMs = 100))
    }

    @Test fun aWaitJustUnder250msAfterTheChimeShowsNothing() {
        // PREPARING from 350 to 590 ms: 240 ms, under the threshold.
        assertEquals(listOf(0L to false), indicatorDuringADialogue(synthMs = 590))
    }

    @Test fun aLongWaitShowsTheIndicatorFrom600msUntilTheVoiceIsHeard() {
        // The chime ends at 350 ms; the leader is ready at 1 000 ms. The response, made while the
        // leader is heard, is ready before the breath ends: shown once, from 600 to 1 000 ms.
        assertEquals(listOf(0L to false, 600L to true, 1_000L to false), indicatorDuringADialogue(synthMs = 1_000))
    }

    @Test fun theIndicatorWordsAreNaturalInEachLanguage() {
        assertEquals("Preparando voz…", preparingVoiceLabel(AppLanguage.ES))
        assertEquals("Preparing voice…", preparingVoiceLabel(AppLanguage.EN))
        assertEquals("Preparando voz…", preparingVoiceLabel(AppLanguage.PT))
    }
}
