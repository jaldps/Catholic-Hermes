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
import com.example.data.xref.CrossReferenceTuning
import com.example.ui.AppDestination
import com.example.ui.MainApp
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Temporary: where the plan steps of CrossReferencesUiTest stop. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class F2bDiagPlanTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var db: SanctaFidesDatabase? = null
    private var repo: CatholicDataRepository? = null
    private var tts: LiturgicalTtsManager? = null
    private val app get() = ApplicationProvider.getApplicationContext<Application>()

    @After fun close() {
        CrossReferenceTuning.restoreDefaults()
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle(); runBlocking { PersonalDataCommands.awaitIdle() }
        tts?.release(); repo?.close(); db?.close()
    }

    private fun launch(plan: String, destination: AppDestination = AppDestination.HOME) {
        val store = UserPreferencesStore(app)
        runBlocking { store.setLanguage(AppLanguage.ES); store.restartPlan("bible_year"); store.restartPlan("catechism_year") }
        val repository = CatholicDataRepository(app).apply { setLanguage(AppLanguage.ES) }.also { repo = it }
        runBlocking { store.setPlanStart(plan, repository.currentDate.value.toEpochDay()) }
        val prefs = runBlocking { store.preferences.first() }
        val database = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { db = it }
        val narrator = LiturgicalTtsManager(app).also { tts = it }
        compose.setContent { SanctaFidesTheme(reduceMotion = true) { CompositionLocalProvider(LocalInspectionMode provides true) {
            MainApp(repository, database.dao(), narrator, store, prefs, initialDestination = destination)
        } } }
    }

    private fun tags(): String = compose.onAllNodes(SemanticsMatcher("tagged") { it.config.contains(SemanticsProperties.TestTag) }, useUnmergedTree = true)
        .fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
        .filter { it.startsWith("plan") || it.startsWith("nav_") || it.contains("screen") || it.contains("sheet") || it.contains("dialog") }
        .distinct().joinToString(",")

    private fun step(name: String, tag: String) {
        try {
            compose.waitUntil(15_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
        } catch (e: Throwable) {
            throw AssertionError("STEP $name waiting $tag; tags=${tags()}")
        }
    }

    private val trail = StringBuilder()
    private fun mark(name: String) { compose.waitForIdle(); trail.append(name).append('[').append(shortTags()).append("] ") }
    private fun shortTags(): String = compose.onAllNodes(SemanticsMatcher("tagged") { it.config.contains(SemanticsProperties.TestTag) }, useUnmergedTree = true)
        .fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }
        .filter { it.endsWith("screen") || it.startsWith("plan") || it == "nav_plans" || it.contains("sheet") || it.contains("dialog") }
        .distinct().joinToString(",")

    private fun throughMore(plan: String) {
        mark("start")
        compose.onNodeWithTag("nav_more").performClick()
        mark("more")
        compose.onNodeWithTag("more_screen").performScrollToNode(hasTestTag("nav_plans"))
        mark("scrolled")
        compose.onNodeWithTag("nav_plans").performClick()
        mark("plans")
        try {
            compose.waitUntil(15_000) { compose.onAllNodesWithTag("plan_card_$plan").fetchSemanticsNodes().isNotEmpty() }
        } catch (e: Throwable) {
            mark("timeout")
            throw AssertionError(trail.toString().replace("nav_home,nav_prayers,nav_bible,nav_my_path,nav_more", "TABS"))
        }
        compose.onNodeWithTag("plan_card_$plan").performClick()
        step("reading", "plan_reading_0")
    }

    @Test fun a_catechismThroughMore() { launch("catechism_year"); throughMore("catechism_year") }

    @Test fun b_catechismThroughMoreSwitchesOff() {
        CrossReferenceTuning.asyncViews = false; CrossReferenceTuning.lightFocus = false; CrossReferenceTuning.reuseChapters = false
        launch("catechism_year"); throughMore("catechism_year")
    }

    @Test fun c_catechismDirect() {
        launch("catechism_year", AppDestination.PLANS)
        step("card", "plan_card_catechism_year")
        compose.onNodeWithTag("plan_card_catechism_year").performClick()
        step("reading", "plan_reading_0")
    }

    @Test fun d_bibleThroughMore() { launch("bible_year"); throughMore("bible_year") }
}
