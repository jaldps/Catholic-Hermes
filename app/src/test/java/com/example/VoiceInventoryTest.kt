package com.example

import android.app.Application
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.ANDROID_AUTOMATIC
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.PiperInstallState
import com.example.data.audio.PiperNarrator
import com.example.data.audio.PiperTtsService
import com.example.data.audio.PiperVoicePack
import com.example.data.audio.PiperVoiceStore
import com.example.data.audio.Supertonic
import java.io.RandomAccessFile
import com.example.data.audio.RecitationVoiceMode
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
 * The offline voice inventory (performance plan, F1A): read once per language and change of
 * voices, never at every step or download percent, and never offering a voice that is gone or
 * missing one just installed. Also the voice combinations a dialogue can take.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VoiceInventoryTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val looper get() = shadowOf(Looper.getMainLooper())
    private val engines = mutableListOf<LiturgicalTtsManager>()
    private val installed = mutableListOf<File>()
    private lateinit var piper: FakePiper

    @Before fun setUp() {
        NarrationTrace.reset()
        ShadowMediaPlayer.setMediaInfoProvider { ShadowMediaPlayer.MediaInfo(500, 10) }
        piper = FakePiper(app).apply { synthMs = 100 }
        ShadowTextToSpeech.addLanguageAvailability(Locale("es", "ES"))
    }

    @After fun tearDown() {
        engines.forEach { it.release() }
        looper.idle()
        installed.forEach { it.deleteRecursively() }
        NarrationTrace.reset()
    }

    @Test fun sharedDownloadRejectsPartialFilesAndPublishesProgressAcrossLanguages() {
        val store = PiperVoiceStore.get(app)
        val pack = PiperVoicePack.SUPERTONIC_PT
        val files = store.directory(pack).also { installed += it; it.mkdirs() }
        val progress = PiperInstallState.Downloading(37)
        try {
            store.publishForTest(pack, progress)
            pack.sharedPacks.forEach {
                // Robolectric recreates the application directory between tests while the store survives.
                assertEquals(files, store.directory(it))
                assertEquals(PiperVoiceStore.directory(app, pack), PiperVoiceStore.directory(app, it))
                assertEquals(files.name, PiperVoiceStore.directory(app, it).name)
                assertEquals(progress, store.state(it))
            }
            Supertonic.parts.forEach { part ->
                RandomAccessFile(File(files, part.name), "rw").use { it.setLength(part.bytes) }
            }
            assertFalse(store.isInstalled(pack))
            File(files, pack.verificationMarker).createNewFile()
            pack.sharedPacks.forEach { assertTrue(store.isInstalled(it)) }
            File(files, "voice.bin").writeBytes(byteArrayOf(1))
            pack.sharedPacks.forEach { assertFalse(store.isInstalled(it)) }
        } finally {
            store.publishForTest(pack, null)
        }
    }

    private fun narrator(vararg packs: PiperVoicePack): LiturgicalTtsManager {
        val audio = LiturgicalTtsManager(piper).also { engines += it }
        audio.useInlineAudio(File(app.cacheDir, "inventory-audio").also { installed += it })
        packs.forEach { installed += installFixture(audio.piperVoices, it) }
        audio.setLanguage(AppLanguage.ES)
        audio.onInit(TextToSpeech.SUCCESS)
        audio.setVoiceMode(RecitationVoiceMode.DUAL_DIALOGUE)
        looper.idle()
        return audio
    }

    private fun waitUntil(what: String, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < deadline) { "timed out waiting: $what" }
            Thread.sleep(5)
            looper.idle()
        }
    }

    private fun runUntilSilent(audio: LiturgicalTtsManager) {
        var waited = 0L
        looper.idle()
        while (audio.isPlaying.value && waited < 60_000) { looper.idleFor(Duration.ofMillis(5)); waited += 5 }
        assertFalse("narration must end", audio.isPlaying.value)
    }

    private fun spokenByAndroid() = shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance()).spokenTextList
    private fun options(audio: LiturgicalTtsManager) = audio.voiceOptions.value.map { it.name }
    private val sharvard = PiperVoicePack.SHARVARD.speakers

    @Test fun downloadProgressRebuildsNothingAndTheInstalledVoiceIsSeen() {
        val audio = narrator()
        val store = audio.piperVoices
        assertTrue(options(audio).none { it.startsWith("piper:") })
        // A download that starts is a new kind of state: the voices are read once, in the
        // background (F1C: any change of kind refreshes the inventory). Its progress reads nothing.
        NarrationTrace.reset()
        store.publishForTest(PiperVoicePack.SHARVARD, PiperInstallState.Downloading(0))
        looper.idle()
        waitUntil("the start of the download is read once") { NarrationTrace.calls(Span.VOICE_OPTIONS) == 1L }
        Thread.sleep(50); looper.idle()
        assertEquals(1L, NarrationTrace.calls(Span.VOICE_OPTIONS))
        NarrationTrace.reset()
        for (percent in 1..100) {
            store.publishForTest(PiperVoicePack.SHARVARD, PiperInstallState.Downloading(percent))
            looper.idle()
        }
        Thread.sleep(50); looper.idle()
        assertEquals("progress checks no file", 0L, NarrationTrace.calls(Span.INSTALL_CHECK))
        assertEquals("progress rebuilds no option", 0L, NarrationTrace.calls(Span.VOICE_OPTIONS))

        store.publishForTest(PiperVoicePack.SHARVARD, PiperInstallState.Installing)
        installed += installFixture(store, PiperVoicePack.SHARVARD)
        store.publishForTest(PiperVoicePack.SHARVARD, null)
        waitUntil("the new voice is offered") { sharvard[0].key in options(audio) }

        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertEquals(
            listOf("SHARVARD" to 0, "SHARVARD" to 1),
            piper.synthesized.map { it.pack to it.speaker }
        )
    }

    @Test fun aVoiceBeingRemovedOrRemovedIsNeverChosen() {
        val audio = narrator(PiperVoicePack.SHARVARD)
        val store = audio.piperVoices
        assertTrue(sharvard[0].key in options(audio))

        // From the moment its removal starts, before any file is touched, it is not used.
        store.publishForTest(PiperVoicePack.SHARVARD, PiperInstallState.Removing)
        val androidBefore = spokenByAndroid().size
        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertEquals(0, piper.synthesized.size)
        assertEquals(listOf("Dios te salve, María.", "Santa María, Madre de Dios."), spokenByAndroid().drop(androidBefore))

        // A removal that did not happen gives it back.
        store.publishForTest(PiperVoicePack.SHARVARD, null)
        waitUntil("the voice is offered again") { sharvard[0].key in options(audio) }

        // A real removal: offered no more, and the next prayer is read by Android.
        store.remove(PiperVoicePack.SHARVARD)
        waitUntil("the removal ends") { store.operations.value[PiperVoicePack.SHARVARD] == null && sharvard[0].key !in options(audio) }
        assertFalse(File(store.directory(PiperVoicePack.SHARVARD), "model.onnx").exists())
        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertEquals(0, piper.synthesized.size)
    }

    @Test fun aDecadeOfStepsChecksNoFile() {
        val audio = narrator(PiperVoicePack.SHARVARD, PiperVoicePack.ALD)
        NarrationTrace.reset()
        repeat(14) {
            audio.setLanguage(AppLanguage.ES)
            audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
            runUntilSilent(audio)
        }
        assertEquals(0L, NarrationTrace.calls(Span.INSTALL_CHECK))
        assertEquals(0L, NarrationTrace.calls(Span.VOICE_OPTIONS))
        assertEquals(0L, NarrationTrace.calls(Span.LANGUAGE))
        assertEquals(0L, NarrationTrace.calls(Span.INVENTORY))
        assertEquals(28, piper.synthesized.size)
        assertEquals(0L, NarrationTrace.value(Count.ANDROID_FALLBACKS))
        // One shared connection for the 28 requests (base: one per request).
        assertEquals(1, piper.binds)
    }

    @Test fun theSwitchChecksTheFilesAtEveryChoiceAgain() {
        val audio = narrator(PiperVoicePack.SHARVARD)
        LiturgicalTtsManager.inventorySnapshot = false
        try {
            NarrationTrace.reset()
            audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
            runUntilSilent(audio)
            assertEquals(PiperVoicePack.forLanguage(AppLanguage.ES).size.toLong(), NarrationTrace.calls(Span.INSTALL_CHECK))
        } finally {
            LiturgicalTtsManager.inventorySnapshot = true
        }
    }

    // ------------------------------------------------------------ voice combinations

    @Test fun oneAndroidVoiceReadsBothHalves() {
        val audio = narrator()
        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertEquals(0, piper.binds)
        assertEquals(listOf("Dios te salve, María.", "Santa María, Madre de Dios."), spokenByAndroid().takeLast(2))
    }

    @Test fun twoSharvardSpeakersShareOnePack() {
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertEquals(listOf("SHARVARD" to 0, "SHARVARD" to 1), piper.synthesized.map { it.pack to it.speaker })
        assertEquals(listOf("Dios te salve, María.", "Santa María, Madre de Dios."), piper.synthesized.map { it.text })
        assertEquals(1, piper.binds)
    }

    @Test fun preparingDuringTheChimeIsOffByDefaultAndPlaysNothingWhenOn() {
        // The 2.6.15 queue (F1C off): the model is loaded during the chime only with the switch.
        // With F1C on, the first chunk is synthesised during the chime and the PREPARE is never sent.
        LiturgicalTtsManager.prepareAhead = false
        try { preparingDuringTheChimeInTheQueueInTurn() } finally { LiturgicalTtsManager.prepareAhead = true }
        val audio = narrator(PiperVoicePack.SHARVARD)
        PiperNarrator.prepareOnIntent = true
        try {
            val before = piper.received.size
            audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
            runUntilSilent(audio)
            assertEquals(listOf(PiperTtsService.SYNTHESIZE, PiperTtsService.SYNTHESIZE), piper.received.drop(before).map { it.what })
        } finally {
            PiperNarrator.prepareOnIntent = false
        }
    }

    private fun preparingDuringTheChimeInTheQueueInTurn() {
        val audio = narrator(PiperVoicePack.SHARVARD)
        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertTrue("off by default", piper.received.none { it.what == PiperTtsService.PREPARE })

        PiperNarrator.prepareOnIntent = true
        NarrationTrace.timelineEnabled = true
        try {
            NarrationTrace.reset()
            val before = piper.received.size
            audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
            runUntilSilent(audio)
            val sent = piper.received.drop(before)
            assertEquals(listOf(PiperTtsService.PREPARE, PiperTtsService.SYNTHESIZE, PiperTtsService.SYNTHESIZE), sent.map { it.what })
            assertEquals("SHARVARD", sent.first().pack)
            // The chime's wait is kept: the first word never starts before 350 ms.
            val events = NarrationTrace.timeline()
            val accepted = events.first { it.name == Count.REQUESTS.label }.atNanos
            val firstWord = events.first { it.name == Span.PLAYBACK.label && it.phase == 'B' }.atNanos
            assertTrue((firstWord - accepted) / 1_000_000 >= 350)
            assertEquals(1, piper.binds)

            // A single voice has no chime, so nothing is prepared ahead.
            val single = piper.received.size
            audio.speakSingle("Primer misterio gozoso.")
            runUntilSilent(audio)
            assertEquals(listOf(PiperTtsService.SYNTHESIZE), piper.received.drop(single).map { it.what })
        } finally {
            PiperNarrator.prepareOnIntent = false
            NarrationTrace.timelineEnabled = false
        }
    }

    @Test fun twoPacksAlternateLeaderAndResponse() {
        val audio = narrator(PiperVoicePack.ALD, PiperVoicePack.LAURA)
        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertEquals(listOf("ALD" to 0, "LAURA" to 0), piper.synthesized.map { it.pack to it.speaker })
        assertEquals(1, piper.binds)
    }

    @Test fun piperLeaderWithAndroidResponseAndTheReverse() {
        val audio = narrator(PiperVoicePack.ALD)
        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertEquals(listOf("ALD" to "Dios te salve, María."), piper.synthesized.map { it.pack to it.text })
        assertEquals("Santa María, Madre de Dios.", spokenByAndroid().last())

        runBlocking { UserPreferencesStore(app).setNarrationVoice("es", "leader", ANDROID_AUTOMATIC) }
        waitUntil("the saved choice reaches the narrator") { audio.savedVoices["es.leader"] == ANDROID_AUTOMATIC }
        val androidBefore = spokenByAndroid().size
        audio.speakDialogue("Dios te salve, María.", "Santa María, Madre de Dios.")
        runUntilSilent(audio)
        assertEquals(listOf("Dios te salve, María."), spokenByAndroid().drop(androidBefore))
        assertEquals("ALD" to "Santa María, Madre de Dios.", piper.synthesized.last().let { it.pack to it.text })
        runBlocking { UserPreferencesStore(app).setNarrationVoice("es", "leader", null) }
    }
}
