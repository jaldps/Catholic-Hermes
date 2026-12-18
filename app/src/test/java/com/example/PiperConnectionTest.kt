package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import android.os.Looper
import android.os.RemoteException
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.PiperNarrator
import com.example.data.audio.PiperTtsService
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.RecitationVoiceMode
import com.example.data.diagnostics.NarrationTrace
import com.example.data.diagnostics.NarrationTrace.Count
import com.example.data.diagnostics.NarrationTrace.Span
import com.example.data.models.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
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
 * The shared connection to the speech process (performance plan, F1A step 3), against a
 * simulated `:piper`: one binding per session, joined by whoever waits for it, let go at the
 * end of the session, when idle or under memory pressure (never while a request still waits for
 * it), and never confused by a late answer, a dead process, a refused binding or a timeout. One
 * deadline covers connecting and answering, so a connection that never comes ends in the Android
 * voice, as in 2.6.15.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PiperConnectionTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val looper get() = shadowOf(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var piper: FakePiper
    private val speaker = PiperVoicePack.SHARVARD.speakers[0]
    private val engines = mutableListOf<LiturgicalTtsManager>()
    private val installed = mutableListOf<File>()

    @Before fun setUp() {
        NarrationTrace.reset()
        piper = FakePiper(app)
    }

    @After fun tearDown() {
        engines.forEach { it.release() }
        looper.idle()
        installed.forEach { it.deleteRecursively() }
        NarrationTrace.timelineEnabled = false
        PiperNarrator.sharedConnection = true
        PiperNarrator.sessionEnded()
        looper.idle()
        scope.cancel()
        NarrationTrace.reset()
    }

    private fun wav() = File.createTempFile("piper-test-", ".wav", app.cacheDir).apply { deleteOnExit() }

    private fun synth(text: String = "Dios te salve, María."): Deferred<Result<Unit>> =
        scope.async { runCatching { PiperNarrator.synthesize(piper, speaker, text, 1f, wav()) } }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> finish(request: Deferred<T>): T {
        var waited = 0L
        looper.idle()
        while (!request.isCompleted && waited < 60_000) { looper.idleFor(Duration.ofMillis(10)); waited += 10 }
        assertTrue("request must end", request.isCompleted)
        return request.getCompleted()
    }

    private fun cancels() = piper.received.filter { it.what == PiperTtsService.CANCEL }.map { it.id }

    /** A narrator with Sharvard installed, as in VoiceInventoryTest. */
    private fun narrator(): LiturgicalTtsManager {
        ShadowMediaPlayer.setMediaInfoProvider { ShadowMediaPlayer.MediaInfo(500, 10) }
        ShadowTextToSpeech.addLanguageAvailability(Locale("es", "ES"))
        val audio = LiturgicalTtsManager(piper).also { engines += it }
        installed += installFixture(audio.piperVoices, PiperVoicePack.SHARVARD)
        audio.setLanguage(AppLanguage.ES)
        audio.onInit(TextToSpeech.SUCCESS)
        audio.setVoiceMode(RecitationVoiceMode.DUAL_DIALOGUE)
        looper.idle()
        return audio
    }

    private fun runUntilSilent(audio: LiturgicalTtsManager) {
        var waited = 0L
        looper.idle()
        while (audio.isPlaying.value && waited < 60_000) { looper.idleFor(Duration.ofMillis(5)); waited += 5 }
        assertFalse("narration must end: waited=$waited phase=${audio.phase.value} android=${spokenByAndroid()} binds=${piper.binds} unbinds=${piper.unbinds} received=${piper.received.size} fallbacks=${NarrationTrace.value(Count.ANDROID_FALLBACKS)} queued=${NarrationTrace.value(Count.ANDROID_QUEUED)} t=${SystemClock.uptimeMillis()} tl=${NarrationTrace.timeline().joinToString(" ") { "${it.name}:${it.phase}" }}", audio.isPlaying.value)
    }

    private fun spokenByAndroid() = shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance()).spokenTextList

    private fun assertWithinDeadline(started: Long) {
        val took = SystemClock.uptimeMillis() - started
        assertTrue("fails at the deadline, took $took ms", took in PiperNarrator.REQUEST_TIMEOUT_MS..PiperNarrator.REQUEST_TIMEOUT_MS + 50)
    }

    @Test fun oneConnectionServesTheSessionAndGoesWhenItEnds() {
        repeat(3) { assertTrue(finish(synth("Parte $it")).isSuccess) }
        assertEquals(1, piper.binds)
        assertEquals(1L, NarrationTrace.calls(Span.CONNECT))
        val ids = piper.synthesized.map { it.id }
        assertEquals(listOf("Parte 0", "Parte 1", "Parte 2"), piper.synthesized.map { it.text })
        assertEquals(3, ids.toSet().size)
        assertTrue(ids.all { it != 0 })
        assertEquals(0, piper.unbinds)

        PiperNarrator.sessionEnded()
        looper.idle()
        assertEquals(1, piper.unbinds)
        assertTrue(finish(synth()).isSuccess)
        assertEquals(2, piper.binds)
    }

    @Test fun anIdleConnectionIsLetGoAfterItsTime() {
        assertTrue(finish(synth()).isSuccess)
        looper.idleFor(Duration.ofMillis(PiperNarrator.CONNECTION_IDLE_MS - 1_000))
        assertEquals(0, piper.unbinds)
        looper.idleFor(Duration.ofMillis(2_000))
        assertEquals(1, piper.unbinds)
    }

    @Test fun waitingCallersJoinTheConnectionBeingMade() {
        piper.connectMs = 200
        // Two requests at once: the second waits its turn and uses the same connection.
        val first = synth("V")
        val second = synth("R")
        assertTrue(finish(first).isSuccess)
        assertTrue(finish(second).isSuccess)
        assertEquals(1, piper.binds)
        PiperNarrator.sessionEnded()
        looper.idle()

        // A request cancelled while connecting leaves the connection to the next one.
        val cancelled = scope.launch { PiperNarrator.synthesize(piper, speaker, "V", 1f, wav()) }
        looper.idleFor(Duration.ofMillis(50))
        cancelled.cancel()
        looper.idle()
        assertTrue(finish(synth("R")).isSuccess)
        assertEquals(2, piper.binds)
        assertEquals(listOf("V", "R", "R"), piper.synthesized.map { it.text })
    }

    @Test fun preparingAndSpeakingAtOnceShareOneConnection() {
        piper.connectMs = 200
        val prepared = scope.async { runCatching { PiperNarrator.prepare(piper, PiperVoicePack.SHARVARD) } }
        val spoken = synth("V")
        assertTrue(finish(prepared).isSuccess)
        assertTrue(finish(spoken).isSuccess)
        assertEquals(1, piper.binds)
        assertEquals(listOf(PiperTtsService.PREPARE, PiperTtsService.SYNTHESIZE), piper.received.map { it.what })
        assertEquals("SHARVARD", piper.received.first().pack)
    }

    @Test fun theProcessDyingDuringGenerationFailsThatRequestOnlyAndTheNextBindsAgain() {
        piper.autoReply = false
        val request = synth()
        looper.idle()
        assertEquals(1, piper.synthesized.size)
        piper.die()
        assertTrue(finish(request).isFailure)
        assertEquals(1, piper.unbinds)
        piper.autoReply = true
        assertTrue(finish(synth()).isSuccess)
        assertEquals(2, piper.binds)
    }

    @Test fun aTimeoutLetsTheConnectionGoAndItsLateAnswerIsDropped() {
        piper.autoReply = false
        val late = synth("V")
        looper.idle()
        val lost = piper.synthesized.single()
        looper.idleFor(Duration.ofMillis(PiperNarrator.REQUEST_TIMEOUT_MS + 10))
        assertTrue(finish(late).isFailure)
        assertEquals(1, piper.unbinds)
        assertTrue("the service is told to drop it", lost.id in cancels())

        val next = synth("R")
        looper.idle()
        assertEquals(2, piper.binds)
        val current = piper.synthesized.last()
        piper.reply(lost, ok = true)
        looper.idle()
        assertFalse("another request's answer is not this one's", next.isCompleted)
        assertEquals(1L, NarrationTrace.value(Count.DISCARDED))
        piper.reply(current, ok = true)
        assertTrue(finish(next).isSuccess)
    }

    @Test fun aCancelledRequestIsDroppedByTheService() {
        piper.autoReply = false
        val job = scope.launch { PiperNarrator.synthesize(piper, speaker, "V", 1f, wav()) }
        looper.idle()
        val sent = piper.synthesized.single()
        job.cancel()
        looper.idle()
        assertEquals(listOf(sent.id), cancels())
        // The connection stays for the next part of the session.
        piper.autoReply = true
        assertTrue(finish(synth()).isSuccess)
        assertEquals(1, piper.binds)
    }

    @Test fun aRefusedBindingFailsAtOnceAndIsUndone() {
        piper.refuseBind = true
        assertTrue(finish(synth()).isFailure)
        assertEquals(1, piper.unbinds)
        piper.refuseBind = false
        assertTrue(finish(synth()).isSuccess)
        assertEquals(2, piper.binds)
    }

    @Test fun removingAVoiceWaitsForTheRequestInFlight() {
        piper.autoReply = false
        val request = synth()
        looper.idle()
        var removed = false
        scope.launch { PiperNarrator.remove { removed = true } }
        looper.idle()
        assertFalse(removed)
        piper.reply(piper.synthesized.single(), ok = true)
        assertTrue(finish(request).isSuccess)
        looper.idle()
        assertTrue(removed)
    }

    @Test fun memoryPressureLetsAnIdleConnectionGoButLeavingTheScreenDoesNot() {
        assertTrue(finish(synth()).isSuccess)
        app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN)
        looper.idle()
        assertEquals(0, piper.unbinds)
        @Suppress("DEPRECATION")
        app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
        looper.idle()
        assertEquals(1, piper.unbinds)
    }

    @Test fun theSwitchBindsForEveryRequestAsBefore() {
        PiperNarrator.sharedConnection = false
        repeat(3) { assertTrue(finish(synth()).isSuccess) }
        assertEquals(3, piper.binds)
        assertEquals(3, piper.unbinds)
    }

    @Test fun aConnectionThatNeverComesFailsAtTheDeadlineAndIsUndone() {
        NarrationTrace.timelineEnabled = true
        piper.neverConnect = true
        val started = SystemClock.uptimeMillis()
        val request = synth()
        looper.idleFor(Duration.ofMillis(PiperNarrator.REQUEST_TIMEOUT_MS - 10))
        assertFalse("still within its time", request.isCompleted)
        val failure = finish(request).exceptionOrNull()
        assertWithinDeadline(started)
        // An ordinary failure, which the narrator answers with the Android voice (not a cancellation).
        assertTrue("got $failure", failure is IllegalStateException)
        assertEquals(1, piper.binds)
        assertEquals(1, piper.unbinds)
        // The connection span is closed even though the service never connected.
        assertEquals(listOf('B', 'E'), NarrationTrace.timeline().filter { it.name == Span.CONNECT.label }.map { it.phase })

        piper.neverConnect = false
        assertTrue(finish(synth()).isSuccess)
        assertEquals(2, piper.binds)
    }

    @Test fun theTimeSpentConnectingIsTakenFromTheTimeToAnswer() {
        piper.connectMs = 20_000
        piper.synthMs = 15_000
        val started = SystemClock.uptimeMillis()
        val slow = synth("V")
        val failure = finish(slow).exceptionOrNull()
        assertWithinDeadline(started)
        assertTrue("got $failure", failure is IllegalStateException)
        assertTrue("the service is told to drop it", piper.synthesized.single().id in cancels())
        assertEquals(1, piper.unbinds)

        // 20 s to connect and 9 s to answer still fit in one deadline.
        piper.synthMs = 9_000
        assertTrue(finish(synth("R")).isSuccess)
        assertEquals(2, piper.binds)
    }

    @Test fun aConnectionThatNeverComesLeavesThePrayerToTheAndroidVoice() {
        NarrationTrace.timelineEnabled = true
        val audio = narrator()
        piper.neverConnect = true
        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertTrue(piper.received.isEmpty())
        assertEquals(listOf("Dios te salve, María.", "Santa María, Madre de Dios."), spokenByAndroid().takeLast(2))
        assertTrue(NarrationTrace.value(Count.ANDROID_FALLBACKS) >= 1)
    }

    @Test fun lettingGoWhileARequestIsConnectingWaitsForIt() {
        piper.connectMs = 200
        val request = synth("V")
        looper.idleFor(Duration.ofMillis(50))
        // The end of the previous session (or of another narrator's) and memory pressure, all
        // while the request waits for its connection: none of them may fail it.
        PiperNarrator.sessionEnded()
        @Suppress("DEPRECATION")
        app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
        @Suppress("DEPRECATION")
        app.onLowMemory()
        looper.idleFor(Duration.ofMillis(10))
        assertEquals(0, piper.unbinds)
        assertTrue(finish(request).isSuccess)
        assertEquals(listOf("V"), piper.synthesized.map { it.text })
        assertEquals(1, piper.binds)

        // With nothing in flight the same request lets the connection go.
        PiperNarrator.sessionEnded()
        looper.idle()
        assertEquals(1, piper.unbinds)
    }

    @Test fun stoppingAndListeningAgainAtOnceKeepsTheOfflineVoice() {
        val audio = narrator()
        piper.connectMs = 200
        val androidBefore = spokenByAndroid().size
        audio.stop()
        audio.speakSingle("Primer misterio gozoso.")
        runUntilSilent(audio)
        assertEquals(listOf("Primer misterio gozoso."), piper.synthesized.map { it.text })
        assertEquals(androidBefore, spokenByAndroid().size)
        assertEquals(0L, NarrationTrace.value(Count.ANDROID_FALLBACKS))
    }

    @Test fun aProcessThatDiedUnnoticedIsBoundAgainOnceForTheSameRequest() {
        piper.gateway = true
        assertTrue(finish(synth("V")).isSuccess)
        // :piper died between requests and its disconnection has not arrived yet.
        piper.dieQuietly()
        assertTrue(finish(synth("R")).isSuccess)
        assertEquals(listOf("V", "R"), piper.synthesized.map { it.text })
        assertEquals(2, piper.binds)
        assertEquals(1, piper.unbinds)

        // A process that keeps dying gets one new binding only; the part then goes to Android.
        piper.everyBinderDead = true
        val failure = finish(synth("V")).exceptionOrNull()
        assertTrue("got $failure", failure is RemoteException)
        assertEquals(3, piper.binds)
        assertEquals(3, piper.unbinds)

        piper.everyBinderDead = false
        assertTrue(finish(synth("R")).isSuccess)
        assertEquals(4, piper.binds)
        assertEquals(listOf("V", "R", "R"), piper.synthesized.map { it.text })
    }
}
