package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.PrayersAndNovenasScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class NovenaFilterRowUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val repo by lazy { CatholicDataRepository(app) }
    private val voice by lazy { LiturgicalTtsManager(app) }
    private val tags = listOf("novena_kind_picker", "novena_intention_picker", "novena_origin_picker")
    private fun chip(index: Int) = compose.onNodeWithTag(tags[index], useUnmergedTree = true)

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        voice.release()
        repo.close()
    }

    private fun checkRow(lang: AppLanguage, scale: Float = 1f) {
        repo.applyPersistedLanguage(lang)
        compose.setContent {
            SanctaFidesTheme {
                CompositionLocalProvider(
                    LocalInspectionMode provides true,
                    LocalDensity provides Density(LocalDensity.current.density, scale)
                ) {
                    PrayersAndNovenasScreen(repo, voice, lang, initialTab = 1)
                }
            }
        }
        compose.waitUntil(20_000) { compose.onAllNodesWithTag("novena_index").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("novena_index").performScrollToNode(hasTestTag("novena_filter_chips"))
        val width = compose.onRoot().fetchSemanticsNode().size.width
        val boxes = tags.indices.map { chip(it).fetchSemanticsNode() }
        boxes.forEach {
            assertEquals(boxes.first().positionInRoot.y, it.positionInRoot.y, 1f)
            assertEquals(boxes.first().size.width.toFloat(), it.size.width.toFloat(), 1f)
            if (scale == 1f) {
                assertTrue(it.positionInRoot.x >= 0 && it.positionInRoot.x + it.size.width <= width)
            }
        }
    }

    @Test fun spanishAndSelection() {
        checkRow(AppLanguage.ES)
        chip(0).assertContentDescriptionEquals("A quién: Todas").performClick()
        compose.onNodeWithTag("novena_filter_mary").performClick()
        chip(0).assertContentDescriptionEquals("A quién: María").assertIsSelected()
        compose.onNode(hasText("María") and hasAnyAncestor(hasTestTag(tags.first())), useUnmergedTree = true).assertExists()
    }

    @Test fun english() = checkRow(AppLanguage.EN)
    @Test fun portuguese() = checkRow(AppLanguage.PT)

    @Test @Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowLargeText() {
        checkRow(AppLanguage.ES, 1.5f)
        chip(2).performScrollTo().assertIsDisplayed()
    }
}
