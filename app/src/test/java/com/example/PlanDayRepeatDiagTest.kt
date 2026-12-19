package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.MainApp
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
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

/** TEMPORARY diagnosis (to be removed): the plan-day walk of CrossReferencesUiTest, repeated, timing each step. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class PlanDayRepeatDiagTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var db: SanctaFidesDatabase? = null
    private var repo: CatholicDataRepository? = null
    private var tts: LiturgicalTtsManager? = null
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private lateinit var store: UserPreferencesStore

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle(); runBlocking { PersonalDataCommands.awaitIdle() }
        tts?.release(); repo?.close(); db?.close()
    }

    private fun launch(language: AppLanguage = AppLanguage.ES, beforeStart: suspend (UserPreferencesStore, Long) -> Unit = { _, _ -> }) {
        store = UserPreferencesStore(app)
        runBlocking { store.setLanguage(language); store.restartPlan("bible_year"); store.restartPlan("catechism_year") }
        val repository = CatholicDataRepository(app).apply { setLanguage(language) }.also { repo = it }
        runBlocking { beforeStart(store, repository.currentDate.value.toEpochDay()) }
        val prefs = runBlocking { store.preferences.first() }
        val database = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { db = it }
        val narrator = LiturgicalTtsManager(app).also { tts = it }
        compose.setContent { SanctaFidesTheme(reduceMotion = true) { CompositionLocalProvider(LocalInspectionMode provides true) {
            MainApp(repository, database.dao(), narrator, store, prefs)
        } } }
    }

    private fun waitFor(tag: String, timeout: Long = 40_000) = try {
        compose.waitUntil(timeout) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    } catch (e: ComposeTimeoutException) {
        throw AssertionError("$tag did not appear; shown: ${shownTags()}", e)
    }

    /** Screens, sheets and plan or reference rows on screen, to say where a wait stopped. */
    private fun shownTags(): String = compose.onAllNodes(SemanticsMatcher("tagged") { it.config.contains(SemanticsProperties.TestTag) }, useUnmergedTree = true)
        .fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
        .filter { it.endsWith("screen") || it.endsWith("sheet") || it.endsWith("reader") || it.startsWith("plan_") || it.startsWith("passage_xref_0") }
        .distinct().joinToString(",")


    private val steps = ArrayList<String>()
    private var mark = 0L
    private fun step(name: String, block: () -> Unit) {
        mark = System.nanoTime()
        try { block() } catch (t: Throwable) {
            throw AssertionError("DIAG fallo en $name tras ${(System.nanoTime() - mark) / 1_000_000} ms; antes: ${steps.joinToString(" ")}; ${t.message?.take(400)}", t)
        }
        steps += "$name=${(System.nanoTime() - mark) / 1_000_000}"
    }

    private fun openPlans() {
        val list = compose.onNodeWithTag("more_screen")
        list.performScrollToNode(hasTestTag("nav_plans"))
        val barTop = compose.onAllNodesWithTag("bottom_nav_bar", useUnmergedTree = true).fetchSemanticsNodes()
            .minOf { it.boundsInRoot.top }
        val under = compose.onNodeWithTag("nav_plans").fetchSemanticsNode().boundsInRoot.bottom - barTop
        if (under > 0f) list.performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.ScrollBy) { it(0f, under + 24f) }
        compose.waitForIdle()
        val tile = compose.onNodeWithTag("nav_plans").fetchSemanticsNode().boundsInRoot
        assertTrue("the tile $tile stays under the tab bar (top $barTop)", tile.bottom <= barTop && tile.top >= 0f)
        compose.onNodeWithTag("nav_plans").performClick()
    }


    private fun walk(byAction: Boolean = false) {
        step("launch") { launch { s, now -> s.setPlanStart("bible_year", now) } }
        step("more") { compose.onNodeWithTag("nav_more").performClick() }
        step(if (byAction) "plansA" else "plans") {
            if (byAction) {
                compose.onNodeWithTag("more_screen").performScrollToNode(hasTestTag("nav_plans"))
                compose.onNodeWithTag("nav_plans").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            } else openPlans()
        }
        step("card") { waitFor("plan_card_bible_year") }
        step("open") { compose.onNodeWithTag("plan_card_bible_year").performClick() }
        step("reading") { waitFor("plan_reading_0") }
        step("scroll") { for (i in 0..3) compose.onNodeWithTag("plan_detail_screen").performScrollToNode(hasTestTag("plan_xref_$i")) }
        step("xref") { compose.onNodeWithTag("plan_xref_0").performClick() }
        step("sheet") { waitFor("passage_xref_sheet") }
        step("row") { waitFor("passage_xref_0_0") }
        step("follow") { compose.onNodeWithTag("passage_xref_0_0").performClick() }
        step("reader") { waitFor("bible_reader") }
        step("back") { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() } }
        step("mark") { waitFor("plan_mark_done") }
        val slow = steps.filter { !it.startsWith("launch") && it.substringAfter('=').toLong() > 8_000 }
        if (slow.isNotEmpty()) throw AssertionError("DIAG lento: ${steps.joinToString(" ")}")
    }

    @Test fun walk01() = walk(byAction = true)
    @Test fun walk02() = walk(byAction = false)
    @Test fun walk03() = walk(byAction = true)
    @Test fun walk04() = walk(byAction = false)
    @Test fun walk05() = walk(byAction = true)
    @Test fun walk06() = walk(byAction = false)
    @Test fun walk07() = walk(byAction = true)
    @Test fun walk08() = walk(byAction = false)
    @Test fun walk09() = walk(byAction = true)
    @Test fun walk10() = walk(byAction = false)
    @Test fun walk11() = walk(byAction = true)
    @Test fun walk12() = walk(byAction = false)
    @Test fun walk13() = walk(byAction = true)
    @Test fun walk14() = walk(byAction = false)
    @Test fun walk15() = walk(byAction = true)
    @Test fun walk16() = walk(byAction = false)
    @Test fun walk17() = walk(byAction = true)
    @Test fun walk18() = walk(byAction = false)
    @Test fun walk19() = walk(byAction = true)
    @Test fun walk20() = walk(byAction = false)
    @Test fun walk21() = walk(byAction = true)
    @Test fun walk22() = walk(byAction = false)
    @Test fun walk23() = walk(byAction = true)
    @Test fun walk24() = walk(byAction = false)
    @Test fun walk25() = walk(byAction = true)
    @Test fun walk26() = walk(byAction = false)
    @Test fun walk27() = walk(byAction = true)
    @Test fun walk28() = walk(byAction = false)
    @Test fun walk29() = walk(byAction = true)
    @Test fun walk30() = walk(byAction = false)
    @Test fun walk31() = walk(byAction = true)
    @Test fun walk32() = walk(byAction = false)
    @Test fun walk33() = walk(byAction = true)
    @Test fun walk34() = walk(byAction = false)
    @Test fun walk35() = walk(byAction = true)
    @Test fun walk36() = walk(byAction = false)
    @Test fun walk37() = walk(byAction = true)
    @Test fun walk38() = walk(byAction = false)
    @Test fun walk39() = walk(byAction = true)
    @Test fun walk40() = walk(byAction = false)
    @Test fun walk41() = walk(byAction = true)
    @Test fun walk42() = walk(byAction = false)
    @Test fun walk43() = walk(byAction = true)
    @Test fun walk44() = walk(byAction = false)
    @Test fun walk45() = walk(byAction = true)
    @Test fun walk46() = walk(byAction = false)
    @Test fun walk47() = walk(byAction = true)
    @Test fun walk48() = walk(byAction = false)
    @Test fun walk49() = walk(byAction = true)
    @Test fun walk50() = walk(byAction = false)
    @Test fun walk51() = walk(byAction = true)
    @Test fun walk52() = walk(byAction = false)
    @Test fun walk53() = walk(byAction = true)
    @Test fun walk54() = walk(byAction = false)
    @Test fun walk55() = walk(byAction = true)
    @Test fun walk56() = walk(byAction = false)
    @Test fun walk57() = walk(byAction = true)
    @Test fun walk58() = walk(byAction = false)
    @Test fun walk59() = walk(byAction = true)
    @Test fun walk60() = walk(byAction = false)
}
