package com.example

import android.app.Application
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.VoiceAvailability
import com.example.data.diagnostics.NarrationTrace
import com.example.data.diagnostics.NarrationTrace.Span
import com.example.data.models.AppLanguage
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowTextToSpeech
import java.util.Locale

/**
 * Life cycle of the voice engine (performance plan, F1A): the language is applied once per
 * engine and retried when it has to be, and returning from Android's settings still sees
 * what changed there.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VoiceEngineLifecycleTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val looper get() = shadowOf(Looper.getMainLooper())
    private val engines = mutableListOf<LiturgicalTtsManager>()

    @Before fun setUp() { NarrationTrace.reset() }

    @After fun tearDown() {
        engines.forEach { it.release() }
        NarrationTrace.reset()
    }

    private fun manager() = LiturgicalTtsManager(app).also { engines += it }
    private val applied get() = NarrationTrace.calls(Span.LANGUAGE)
    private val inventories get() = NarrationTrace.calls(Span.INVENTORY)

    @Test fun languageRequestedBeforeInitIsAppliedOnceThereAndNotAgainPerStep() {
        ShadowTextToSpeech.addLanguageAvailability(Locale("es", "ES"))
        val audio = manager()
        audio.setLanguage(AppLanguage.ES)
        assertEquals("nothing to tell an engine that is not ready", 0L, applied)
        audio.onInit(TextToSpeech.SUCCESS)
        assertEquals(1L, applied)
        assertTrue(audio.isReady.value)
        val reads = inventories
        // Every Rosary step asks again: nothing changes, so nothing is redone.
        repeat(14) { audio.setLanguage(AppLanguage.ES) }
        assertEquals(1L, applied)
        assertEquals(reads, inventories)
        // Another language is applied at once.
        ShadowTextToSpeech.addLanguageAvailability(Locale("en", "US"))
        audio.setLanguage(AppLanguage.EN)
        assertEquals(2L, applied)
        assertEquals(Locale("en", "US"), shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance()).currentLanguage)
        audio.setLanguage(AppLanguage.ES)
        assertEquals(3L, applied)
        assertEquals(Locale("es", "ES"), shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance()).currentLanguage)
    }

    @Test fun aLanguageTheEngineRefusedIsRetriedUntilItIsReady() {
        val audio = manager()
        audio.setLanguage(AppLanguage.PT)
        audio.onInit(TextToSpeech.SUCCESS)
        assertEquals(VoiceAvailability.UNSUPPORTED, audio.availability.value)
        assertEquals(1L, applied)
        // Not ready: the next request tries again instead of trusting the failure.
        audio.setLanguage(AppLanguage.PT)
        assertEquals(2L, applied)
        ShadowTextToSpeech.addLanguageAvailability(Locale("pt", "BR"))
        audio.setLanguage(AppLanguage.PT)
        assertEquals(3L, applied)
        assertTrue(audio.isReady.value)
        audio.setLanguage(AppLanguage.PT)
        assertEquals(3L, applied)
    }

    @Test fun aFailedEngineIsRecreatedAndTheNewOneIsToldTheLanguage() {
        ShadowTextToSpeech.addLanguageAvailability(Locale("es", "ES"))
        val audio = manager()
        val first = ShadowTextToSpeech.getLastTextToSpeechInstance()
        audio.setLanguage(AppLanguage.ES)
        audio.onInit(TextToSpeech.ERROR)
        assertEquals(VoiceAvailability.ENGINE_ERROR, audio.availability.value)
        assertEquals(0L, applied)
        // Back from Android's settings: a new engine instance, applied as soon as it is ready.
        audio.refreshAvailability()
        val second = ShadowTextToSpeech.getLastTextToSpeechInstance()
        assertNotSame(first, second)
        audio.setLanguage(AppLanguage.ES)
        assertEquals("the new engine is not ready yet", 0L, applied)
        audio.onInit(TextToSpeech.SUCCESS)
        assertEquals(1L, applied)
        assertEquals(Locale("es", "ES"), shadowOf(second).currentLanguage)
        assertTrue(audio.isReady.value)
        audio.setLanguage(AppLanguage.ES)
        assertEquals(1L, applied)
    }

    @Test fun returningFromSettingsAppliesAgainAndUsesTheVoiceInstalledThere() {
        val es = Locale("es", "ES")
        ShadowTextToSpeech.addLanguageAvailability(es)
        ShadowTextToSpeech.addVoice(Voice("es-old", es, Voice.QUALITY_NORMAL, Voice.LATENCY_NORMAL, false, emptySet()))
        val audio = manager()
        audio.setLanguage(AppLanguage.ES)
        audio.onInit(TextToSpeech.SUCCESS)
        val tts = shadowOf(ShadowTextToSpeech.getLastTextToSpeechInstance())
        audio.speakSingle("Ave María")
        assertEquals("es-old", tts.currentVoice.name)
        looper.idle()
        assertFalse(audio.isPlaying.value)

        // A better voice is installed in Android's settings while the app is away.
        ShadowTextToSpeech.addVoice(Voice("es-new", es, Voice.QUALITY_VERY_HIGH, Voice.LATENCY_NORMAL, false, emptySet()))
        audio.setLanguage(AppLanguage.ES)
        assertTrue(audio.voiceOptions.value.none { it.name == "es-new" })
        val before = applied
        audio.refreshAvailability()
        assertEquals("returning from settings always applies again", before + 1, applied)
        assertEquals("es-new", audio.voiceOptions.value.first { it.name.startsWith("es-") }.name)
        audio.speakSingle("Ave María")
        assertEquals("es-new", tts.currentVoice.name)
        looper.idle()
    }

    @Test fun theSwitchRestoresOneApplicationPerRequest() {
        ShadowTextToSpeech.addLanguageAvailability(Locale("es", "ES"))
        val audio = manager()
        audio.setLanguage(AppLanguage.ES)
        audio.onInit(TextToSpeech.SUCCESS)
        LiturgicalTtsManager.idempotentLanguage = false
        try {
            repeat(3) { audio.setLanguage(AppLanguage.ES) }
            assertEquals(4L, applied)
        } finally {
            LiturgicalTtsManager.idempotentLanguage = true
        }
    }
}
