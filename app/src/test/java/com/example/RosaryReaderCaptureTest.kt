package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.rosaryMysteryReflection
import com.example.ui.AppDestination
import com.example.ui.screens.MysterySelection
import com.example.ui.screens.RosaryScreen
import com.example.ui.screens.RosarySession
import com.example.ui.screens.RosarySessionStore
import com.example.ui.screens.Said
import com.example.ui.screens.buildMercyGuide
import com.example.ui.screens.buildRosaryGuide
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class RosaryReaderCaptureTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val lang = AppLanguage.ES
    private val mystery = RosaryMysteryType.LUMINOUS

    @Test fun rosaryKeepsBothVoicesInViewAndOffersTheVerifiedAnnouncement() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repo = CatholicDataRepository(context)
        val creed = repo.vaticanPrayers.first { it.id == "creed" }.let { Said(it.leaderText.es, it.responseText?.es.orEmpty()) }
        val guide = buildRosaryGuide(repo.getRosaryMystery(mystery), creed, lang)
        val index = guide.steps.indexOfFirst { it.section == 1 && it.repetition == 3 && it.count == 10 }
        val step = guide.steps[index]
        RosarySessionStore.save(context, RosarySession.opening(0).copy(
            mysterySelection = MysterySelection.Picked(mystery), rosaryStep = index, instructionsOn = true
        ), mystery)
        repo.close()
        landscapeViewport(compose, compose.activity, 411, 891)
        LandscapeRealAppFixture(context, lang).use { fixture ->
            compose.setContent { fixture.Content(AppDestination.ROSARY, DesignLanguage.CATHOLIC1) }
            capture("01-rosario", 411, 891)
            val artwork = compose.onNodeWithTag("rosary_hero_photo", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val title = compose.onNodeWithTag("rosary_hero_title", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val reel = compose.onNodeWithTag("prayer_bead_counter").getUnclippedBoundsInRoot()
            val transport = compose.onNodeWithTag("prayer_transport").getUnclippedBoundsInRoot()
            assertTrue(artwork.right < title.left)
            assertTrue(reel.top >= artwork.bottom && reel.top >= title.bottom)
            assertTrue((transport.bottom - transport.top).value in 48f..85f)
            compose.onNodeWithTag("other_chaplets_segment").assertDoesNotExist()
            compose.onNodeWithText(step.leader, useUnmergedTree = true).assertIsDisplayed()
            val response = compose.onNodeWithText(step.response, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertTrue("Dialogue ends above the transport", response.bottom <= transport.top)
            val announcement = guide.steps.indexOfFirst { it.section == 1 }
            repeat(index - announcement) { compose.onNodeWithTag("prev_bead_button").performClick() }
            assertEquals("Anuncio del misterio", guide.steps[announcement].name)
            val reflection = checkNotNull(rosaryMysteryReflection(mystery, 1))
            compose.onNodeWithTag("rosary_mystery_reflection", useUnmergedTree = true).performScrollTo()
            compose.onNodeWithText(reflection.quote.es, substring = true, useUnmergedTree = true).assertIsDisplayed()
            capture("02-anuncio", 411, 891)
            compose.onNodeWithTag("rosary_options_button").performClick()
            val feedback = compose.onNodeWithTag("rosary_large_bead_feedback", useUnmergedTree = true).performScrollTo()
            feedback.assertIsDisplayed()
            compose.onNodeWithText("Por número").performClick()
            compose.waitUntil(timeoutMillis = 5_000) {
                compose.onAllNodes(hasText("Por número") and isSelected()).fetchSemanticsNodes().isNotEmpty()
            }
            capture("03-vibracion", 411, 891)
        }
    }

    @Test fun mercyDialogueFitsInLandscapeWithCompactControls() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repo = CatholicDataRepository(context)
        val creed = repo.vaticanPrayers.first { it.id == "creed" }.let { Said(it.leaderText.es, it.responseText?.es.orEmpty()) }
        val opening = repo.divineMercySteps.firstOrNull { it.stepIndex == 1 }
            ?.let { Said(it.leaderText.es, it.responseText?.es.orEmpty()) }
        val guide = buildMercyGuide(creed, opening, lang)
        val index = guide.steps.indexOfFirst { it.section == 2 && it.repetition == 3 && it.count == 10 }
        val step = guide.steps[index]
        RosarySessionStore.save(context, RosarySession.opening(1).copy(mercyStep = index, instructionsOn = false), mystery)
        landscapeViewport(compose, compose.activity, 800, 360)
        val voice = LiturgicalTtsManager(context)
        try {
            compose.setContent { SanctaFidesTheme(designLanguage = "CATHOLIC1", reduceMotion = true, darkModeSetting = "DARK") {
                Surface(color = LocalAppDesign.current.palette.canvas) {
                    RosaryScreen(repo, voice, lang, initialTab = 1)
                }
            } }
            compose.runOnUiThread { LandscapeInsetsHarness.dispatch(compose.activity, 360) }
            capture("04-misericordia-horizontal", 800, 360)
            val range = compose.onNodeWithTag("prayer_content_scroll").fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
            assertEquals(0f, range.maxValue(), .5f)
            compose.onNodeWithText(step.response, useUnmergedTree = true).assertIsDisplayed()
            compose.onNodeWithTag("next_mercy_step_button").assertIsDisplayed()
        } finally {
            voice.release()
            repo.close()
        }
    }

    @Test fun narrowPhoneWithLargeTextCanReachTheWholeResponse() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repo = CatholicDataRepository(context)
        val creed = repo.vaticanPrayers.first { it.id == "creed" }.let { Said(it.leaderText.es, it.responseText?.es.orEmpty()) }
        val guide = buildRosaryGuide(repo.getRosaryMystery(mystery), creed, lang)
        val index = guide.steps.indexOfFirst { it.section == 1 && it.repetition == 3 && it.count == 10 }
        RosarySessionStore.save(context, RosarySession.opening(0).copy(
            mysterySelection = MysterySelection.Picked(mystery), rosaryStep = index, instructionsOn = true
        ), mystery)
        repo.close()
        landscapeViewport(compose, compose.activity, 360, 640)
        LandscapeRealAppFixture(context, lang).use { fixture ->
            compose.setContent { fixture.Content(AppDestination.ROSARY, DesignLanguage.CATHOLIC1, scale = 1.3f) }
            val next = compose.onNodeWithTag("next_bead_button").assertIsDisplayed()
            next.assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
            val response = compose.onNodeWithText(guide.steps[index].response, useUnmergedTree = true)
            response.performScrollTo().assertIsDisplayed()
            val transport = compose.onNodeWithTag("prayer_transport").getUnclippedBoundsInRoot()
            assertTrue(response.getUnclippedBoundsInRoot().bottom <= transport.top)
            capture("05-lectura-letra-grande", 360, 640)
        }
    }

    private fun capture(name: String, width: Int, height: Int) {
        val path = System.getenv("CATHOLIC_ROSARY_READER_CAPTURES") ?: return
        landscapeCapture(compose, compose.activity, width, height, File(path, "$name.png"))
    }
}
