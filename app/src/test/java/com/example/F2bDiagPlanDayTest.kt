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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Temporary: the plan-day journey of CrossReferencesUiTest, several times, saying where it stops. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class F2bDiagPlanDayTest {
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

    private fun waitFor(tag: String, timeout: Long = 15_000) = try {
        compose.waitUntil(timeout) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    } catch (e: ComposeTimeoutException) {
        throw AssertionError("$tag did not appear; shown: ${shownTags()}", e)
    }

    /** Screens, sheets and plan or reference rows on screen, to say where a wait stopped. */
    private fun shownTags(): String = compose.onAllNodes(SemanticsMatcher("tagged") { it.config.contains(SemanticsProperties.TestTag) }, useUnmergedTree = true)
        .fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
        .filter { it.endsWith("screen") || it.endsWith("sheet") || it.endsWith("reader") || it.startsWith("plan_") || it.startsWith("passage_xref_0") }
        .distinct().joinToString(",")

    private fun openPlans() {
        compose.onNodeWithTag("more_screen").performScrollToNode(hasTestTag("nav_plans"))
        compose.onNodeWithTag("nav_plans").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
    }

    private fun flow() {
        var where = ""
        try {
            launch { s, now -> s.setPlanStart("bible_year", now) }
            compose.onNodeWithTag("nav_more").performClick()
            openPlans()
            waitFor("plan_card_bible_year")
            compose.onNodeWithTag("plan_card_bible_year").performClick()
            waitFor("plan_reading_0")
            for (i in 0..3) compose.onNodeWithTag("plan_detail_screen").performScrollToNode(hasTestTag("plan_xref_$i"))
            compose.waitForIdle()
            val x = compose.onNodeWithTag("plan_xref_0").fetchSemanticsNode().boundsInRoot
            val dock = compose.onNodeWithTag("nav_home").fetchSemanticsNode().boundsInRoot
            where = "xref0=${x.top.toInt()}-${x.bottom.toInt()} dockTop=${dock.top.toInt()} "
            compose.onNodeWithTag("plan_xref_0").performClick()
            waitFor("passage_xref_sheet")
            waitFor("passage_xref_0_0")
            compose.onNodeWithTag("passage_xref_0_0").performClick()
            waitFor("bible_reader")
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            waitFor("plan_mark_done")
        } catch (e: AssertionError) {
            throw AssertionError(where + e.message)
        } catch (e: IllegalStateException) {
            throw AssertionError(where + e.message)
        }
    }

    @Test fun run1() = flow()
    @Test fun run2() = flow()
    @Test fun run3() = flow()
    @Test fun run4() = flow()
    @Test fun run5() = flow()
    @Test fun run6() = flow()
}
