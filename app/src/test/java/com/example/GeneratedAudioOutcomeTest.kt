package com.example

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.NarrationAudioCache
import com.example.data.audio.NarrationFormula
import com.example.data.audio.NarrationRole
import com.example.data.models.AppLanguage
import com.example.ui.components.GeneratedAudioSettings
import com.example.ui.components.NarrationReaderSwitches
import com.example.ui.screens.NarrationFormulaCatalog
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Critique of phase 2 (F1D). «Delete generated audio» showed nothing when deleting failed, and its
 * «deleted» line stayed after new audio was made. Now a failure says so in a short line, and either
 * line goes away once the size read afterwards changes. The switch off gives the first behaviour back.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class GeneratedAudioOutcomeTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val root = File(context.cacheDir, "generated-audio-outcome")
    private var refreshKey by mutableIntStateOf(0)

    @After fun tearDown() {
        NarrationReaderSwitches.generatedAudioOutcome = true
        root.deleteRecursively()
    }

    private fun cache(): NarrationAudioCache {
        root.deleteRecursively()
        return NarrationAudioCache(root, NarrationFormulaCatalog::text, io = Dispatchers.Unconfined, disposer = { it() })
    }

    private fun store(cache: NarrationAudioCache, role: NarrationRole) = runBlocking {
        cache.obtain(CacheFixtures.identity(NarrationFormula.HAIL_MARY, role)) { CacheFixtures.writeWav(it, 1.0) }.close()
    }

    private fun show(cache: NarrationAudioCache, language: AppLanguage, failing: Boolean) {
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", fontScale = 1f, reduceMotion = true) {
                Column {
                    if (failing) GeneratedAudioSettings(cache, language, refreshKey) { throw java.io.IOException("not deleted") }
                    else GeneratedAudioSettings(cache, language, refreshKey)
                }
            }
        }
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    /** New audio is made and Settings reads the size again (as after a voice operation). */
    private fun newAudioIsMade(cache: NarrationAudioCache) {
        store(cache, NarrationRole.RESPONSE)
        refreshKey++
        compose.waitForIdle()
    }

    @Test fun aFailedDeletionSaysSoAndGoesAwayWhenTheSizeChanges() {
        val cache = cache()
        store(cache, NarrationRole.LEADER)
        show(cache, AppLanguage.ES, failing = true)
        compose.onNodeWithText("Borrar audio generado").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("No se pudo borrar el audio generado. Inténtalo de nuevo.").assertIsDisplayed()
        assertTrue("never claims it was deleted", !shown("generated_audio_cleared"))
        assertEquals("nothing was deleted", 1, runBlocking { cache.usage() }.storedFiles)
        newAudioIsMade(cache)
        assertTrue("the failure line is stale once the size changes", !shown("generated_audio_clear_failed"))
    }

    @Test fun theFailureLineInPortuguese() {
        val cache = cache()
        store(cache, NarrationRole.LEADER)
        show(cache, AppLanguage.PT, failing = true)
        compose.onNodeWithText("Apagar áudio gerado").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Não foi possível apagar o áudio gerado. Tente novamente.").assertIsDisplayed()
    }

    @Test fun theFailureLineInEnglish() {
        val cache = cache()
        store(cache, NarrationRole.LEADER)
        show(cache, AppLanguage.EN, failing = true)
        compose.onNodeWithText("Delete generated audio").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Could not delete the generated audio. Try again.").assertIsDisplayed()
    }

    @Test fun theDeletedLineStaysAfterItsOwnRefreshAndGoesWhenNewAudioIsMade() {
        val cache = cache()
        store(cache, NarrationRole.LEADER)
        show(cache, AppLanguage.ES, failing = false)
        compose.onNodeWithText("Borrar audio generado").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Audio generado borrado.").assertIsDisplayed()
        compose.onNodeWithText("No hay audio generado.").assertIsDisplayed()
        newAudioIsMade(cache)
        assertTrue("the deleted line is stale once new audio is made", !shown("generated_audio_cleared"))
        assertTrue(shown("generated_audio_size"))
    }

    @Test fun switchedOffAFailureShowsNothing() {
        NarrationReaderSwitches.generatedAudioOutcome = false
        val cache = cache()
        store(cache, NarrationRole.LEADER)
        show(cache, AppLanguage.ES, failing = true)
        compose.onNodeWithText("Borrar audio generado").performClick()
        compose.waitForIdle()
        assertTrue(!shown("generated_audio_clear_failed"))
        assertTrue(!shown("generated_audio_cleared"))
    }
}
