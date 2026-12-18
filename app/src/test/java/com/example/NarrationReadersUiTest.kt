package com.example

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.NarrationAudio
import com.example.data.audio.NarrationAudioCache
import com.example.data.audio.NarrationFormula
import com.example.data.audio.NarrationRole
import com.example.data.audio.PiperVoicePack
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.ui.components.GeneratedAudioSettings
import com.example.ui.components.GuiCustomizerModal
import com.example.ui.components.NarrationReaderSwitches
import com.example.ui.components.megabytes
import com.example.ui.design.AppReadingBar
import com.example.ui.screens.NarrationFormulaCatalog
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * The readers' controls of the performance plan (F1D): «Preparing voice…» on the listen control,
 * and «Delete generated audio» in Settings › Reading voice, apart from the installed voices.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class NarrationReadersUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val cleanup = mutableListOf<File>()

    @After fun tearDown() {
        NarrationReaderSwitches.generatedAudioControl = true
        NarrationReaderSwitches.installedOncePerState = true
        cleanup.forEach { it.deleteRecursively() }
    }

    // ------------------------------------------------------------------ «Preparing voice…»

    @Test fun theListenControlSaysPreparingVoiceKeepsItsSizeAndStillPauses() {
        var preparing by mutableStateOf(false)
        var presses = 0
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "DARK", fontScale = 1.3f, reduceMotion = true) {
                AppReadingBar(
                    textLabel = "Texto", onText = {}, onListen = { presses++ }, listening = true,
                    listenLabel = "Escuchar el capítulo", pauseLabel = "Pausar la lectura", listenTag = "listen",
                    fadeAbove = false, listenPreparing = if (preparing) "Preparando voz…" else null
                )
            }
        }
        val before = compose.onNodeWithTag("listen").fetchSemanticsNode()
        assertEquals(null, before.config.getOrNull(SemanticsProperties.StateDescription))
        preparing = true
        compose.waitForIdle()
        val during = compose.onNodeWithTag("listen").fetchSemanticsNode()
        assertEquals("same size and place", before.boundsInRoot, during.boundsInRoot)
        assertEquals("the action TalkBack reads is unchanged", listOf("Pausar la lectura"), during.config.getOrNull(SemanticsProperties.ContentDescription))
        assertEquals("Preparando voz…", during.config.getOrNull(SemanticsProperties.StateDescription))
        // The same control cancels at once.
        compose.onNodeWithTag("listen").performClick()
        assertEquals(1, presses)
        preparing = false
        compose.waitForIdle()
        assertEquals(null, compose.onNodeWithTag("listen").fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription))
    }

    // ------------------------------------------------------------------ generated audio

    private fun cache(): NarrationAudioCache {
        val root = File(context.cacheDir, "readers-ui-audio").also { it.deleteRecursively(); cleanup += it }
        return NarrationAudioCache(root, NarrationFormulaCatalog::text, io = Dispatchers.Unconfined, disposer = { it() })
    }

    private fun store(cache: NarrationAudioCache, role: NarrationRole, keep: Boolean = false): NarrationAudio = runBlocking {
        val loan = cache.obtain(CacheFixtures.identity(NarrationFormula.HAIL_MARY, role)) { CacheFixtures.writeWav(it, 1.0) }
        if (!keep) loan.close()
        loan
    }

    private fun showSettings(cache: NarrationAudioCache, language: AppLanguage) {
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", fontScale = 1f, reduceMotion = true) {
                androidx.compose.foundation.layout.Column { GeneratedAudioSettings(cache, language) }
            }
        }
        compose.waitForIdle()
    }

    @Test fun deletingGeneratedAudioKeepsInstalledVoicesAndExplainsWhatIsPlaying() {
        val manager = LiturgicalTtsManager(context)
        manager.useInlineAudio(File(context.cacheDir, "readers-ui-narrator").also { cleanup += it })
        val voice = installFixture(manager.piperVoices, PiperVoicePack.SHARVARD).also { cleanup += it }
        val voiceFiles = voice.walkTopDown().filter { it.isFile }.associate { it.name to it.length() }
        try {
            val cache = cache()
            store(cache, NarrationRole.LEADER)
            val playing = store(cache, NarrationRole.RESPONSE, keep = true)
            val before = runBlocking { cache.usage() }
            assertEquals(2, before.storedFiles)
            showSettings(cache, AppLanguage.ES)
            compose.onNodeWithText("Ocupa " + megabytes(before.storedBytes, AppLanguage.ES)).assertIsDisplayed()
            compose.onNodeWithText("Borrar audio generado").assertIsEnabled().performClick()
            compose.waitForIdle()

            compose.onNodeWithText("Audio generado borrado. Lo que está sonando ahora se borrará al terminar.").assertIsDisplayed()
            val after = runBlocking { cache.usage() }
            assertEquals(0, after.storedFiles)
            assertTrue("the file being heard stays until it ends", playing.file.exists())
            playing.close()
            assertFalse("and goes when it ends", playing.file.exists())
            // The voice is untouched: same files, same sizes, still installed.
            assertTrue(manager.piperVoices.isInstalled(PiperVoicePack.SHARVARD))
            assertEquals(voiceFiles, voice.walkTopDown().filter { it.isFile }.associate { it.name to it.length() })
        } finally {
            manager.release()
        }
    }

    @Test fun withNothingGeneratedTheActionIsOffAndSaysSo() {
        showSettings(cache(), AppLanguage.EN)
        compose.onNodeWithText("No generated audio.").assertIsDisplayed()
        compose.onNodeWithText("Delete generated audio").assertIsNotEnabled()
    }

    @Test fun portugueseAndEnglishSizesUseTheirOwnSeparator() {
        assertEquals("3,2 MB", megabytes(3_200_000, AppLanguage.PT))
        assertEquals("3,2 MB", megabytes(3_200_000, AppLanguage.ES))
        assertEquals("3.2 MB", megabytes(3_200_000, AppLanguage.EN))
        assertEquals("never 0.0 MB for a few bytes", "0.1 MB", megabytes(2_000, AppLanguage.EN))
    }

    @Test fun readingVoiceSettingsShowTheActionApartFromRemovingAVoice() {
        val manager = LiturgicalTtsManager(context)
        manager.useInlineAudio(File(context.cacheDir, "readers-ui-narrator").also { cleanup += it })
        cleanup += installFixture(manager.piperVoices, PiperVoicePack.SHARVARD)
        val prefs = UserPreferences(AppLanguage.ES, "CATHOLIC1", "LITURGICAL_DYNAMIC", "LIGHT", "IDENTITY_DEFAULT", 1f, 1f, "bundled", false, true)
        var control by mutableStateOf(true)
        try {
            manager.setLanguage(AppLanguage.ES)
            compose.setContent {
                SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", fontScale = 1f, reduceMotion = true) {
                    androidx.compose.runtime.key(control) {
                        GuiCustomizerModal(UserPreferencesStore(context), prefs, AppLanguage.ES, manager) {}
                    }
                }
            }
            compose.onNodeWithTag("offline_voice_remove").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("Eliminar descarga").assertIsDisplayed()
            compose.onNodeWithTag("generated_audio_clear").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("Borrar audio generado").assertIsDisplayed()
            // Switched off: Settings as before.
            NarrationReaderSwitches.generatedAudioControl = false
            control = false
            compose.waitForIdle()
            compose.onNodeWithTag("offline_voice_remove").performScrollTo().assertIsDisplayed()
            assertTrue(compose.onAllNodes(androidx.compose.ui.test.hasTestTag("generated_audio_clear")).fetchSemanticsNodes().isEmpty())
        } finally {
            manager.release()
        }
    }
}
