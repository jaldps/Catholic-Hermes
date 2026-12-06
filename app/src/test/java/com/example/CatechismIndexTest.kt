package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatechismStructureCatalog
import com.example.data.repository.CatholicDataRepository
import com.example.ui.design.LocalPreferencesStore
import com.example.ui.screens.CatechismScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.FileNotFoundException

/** The reviewed hierarchy remains navigable; article headings open the official viewer at their first number. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class CatechismIndexTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context get() = ApplicationProvider.getApplicationContext<Application>()
    private lateinit var repository: CatholicDataRepository

    @Before fun reset() { context.getSharedPreferences("catechism_reader", 0).edit().clear().commit() }
    @After fun cleanUp() {
        compose.runOnUiThread { compose.activity.setContent {} }; compose.waitForIdle()
        CatechismStructureCatalog.override = null
        if (::repository.isInitialized) repository.close()
    }

    private fun show(language: AppLanguage = AppLanguage.ES, initialParagraph: Int? = null) {
        repository = CatholicDataRepository(context).apply { setLanguage(language) }
        val store = UserPreferencesStore(context)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "APPLE", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalPreferencesStore provides store) {
                    CatechismScreen(repository, language, initialParagraph)
                }
            }
        }
        compose.waitForIdle()
    }

    private fun tag(t: String) = compose.onNodeWithTag(t, useUnmergedTree = true)
    private fun exists(t: String) = compose.onAllNodesWithTag(t, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun waitForTag(t: String) = compose.waitUntil(10_000) { exists(t) }
    private fun click(t: String) {
        if (!exists(t)) compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag(t))
        runCatching { tag(t).performScrollTo() }
        tag(t).performClick(); compose.waitForIdle()
    }

    private fun viewer(n: Int, articleTitle: String) {
        waitForTag("catechism_viewer_offline")
        tag("catechism_viewer_title").assertTextEquals("Párrafo $n")
        compose.onNodeWithText(articleTitle, useUnmergedTree = true).assertExists()
    }

    @Test fun indexUnfoldsToBaptismAndOpensItsFirstParagraph() {
        show()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("ccc_index"))
        listOf("prologue", "p1", "p2", "p3", "p4").forEach { tag("ccc_node_$it").assertExists() }
        click("catechism_part_2")
        click("ccc_node_p2s2")
        click("ccc_node_p2s2c1")
        click("ccc_node_p2s2c1a1")
        viewer(1213, "El sacramento del Bautismo")
    }

    @Test fun chapterReadOpensItsOpeningParagraphNotItsFirstArticle() {
        show()
        click("catechism_part_2")
        click("ccc_node_p2s2")
        click("ccc_node_p2s2c1")
        click("ccc_read_p2s2c1")
        waitForTag("catechism_viewer_offline")
        tag("catechism_viewer_title").assertTextEquals("Párrafo 1212")
    }

    @Test fun deepLinkUsesExactNumberAndArticleTitle() {
        show(initialParagraph = 2746)
        viewer(2746, "La oración de la Hora de Jesús")
    }

    @Test fun labelsAndRangesAreLocalised() {
        show(AppLanguage.EN)
        click("catechism_part_2")
        click("ccc_node_p2s2")
        waitForTag("ccc_read_p2s2")
        compose.onNodeWithText("Section Two · CCC\u00A01210–1690", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Part Two · CCC\u00A01066–1690", useUnmergedTree = true).assertExists()
    }

    @Test fun withoutTheAssetTheOutlineStillBrowsesAndOpens() {
        CatechismStructureCatalog.override = CatechismStructureCatalog { throw FileNotFoundException("no asset") }
        show()
        click("catechism_part_1")
        click("ccc_node_outline_26")
        waitForTag("catechism_viewer_offline")
        tag("catechism_viewer_title").assertTextEquals("Párrafo 26")
    }
}
