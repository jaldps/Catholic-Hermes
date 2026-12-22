package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatechismSourceCatalog
import com.example.data.repository.CatholicDataRepository
import com.example.ui.AppDestination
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

/**
 * F04 · plans as spiritual reading: what opens offline and what needs a connection, a pending and a completed
 * reading, the link to a paragraph, coming back to the same point and retrying the network without losing
 * progress. Opening a reading never marks it as read. The Catechism viewer is the deterministic offline one
 * (inspection mode): no network or WebView is created.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class PlanReadingAccessTest {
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

    private fun launch(beforeStart: suspend (UserPreferencesStore, Long) -> Unit) {
        app.getSharedPreferences("catechism_reader", 0).edit().clear().commit()
        store = UserPreferencesStore(app)
        runBlocking { store.setLanguage(AppLanguage.ES); store.restartPlan("bible_year"); store.restartPlan("catechism_year") }
        val repository = CatholicDataRepository(app).apply { setLanguage(AppLanguage.ES) }.also { repo = it }
        val today = repository.currentDate.value.toEpochDay()
        runBlocking { beforeStart(store, today) }
        val prefs = runBlocking { store.preferences.first() }
        val database = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { db = it }
        val narrator = LiturgicalTtsManager(app).also { tts = it }
        compose.setContent { SanctaFidesTheme(reduceMotion = true) { CompositionLocalProvider(LocalInspectionMode provides true) {
            MainApp(repository, database.dao(), narrator, store, prefs, initialDestination = AppDestination.PLANS)
        } } }
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("plan_card_bible_year").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true)
    private fun progress(id: String) = runBlocking { store.planProgress.first()[id] }
    private fun waitFor(tag: String) = compose.waitUntil(15_000) {
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    }
    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }
    private fun openReading() {
        compose.onNodeWithTag("plan_detail_screen").performScrollToKey("readings")
        compose.onNodeWithTag("plan_reading_0").performClick()
        compose.waitForIdle()
    }
    private fun lastCatechismParagraph() = app.getSharedPreferences("catechism_reader", 0).getInt("last_paragraph", 0)

    @Test fun aPendingParagraphLinkNeedsAConnectionRetriesAndComesBackUnreadOnTheSameDay() {
        // Today is day 3; day 1 is read and day 2 is pending.
        launch { s, now -> s.setPlanStart("catechism_year", now - 2); s.setPlanDayDone("catechism_year", 1, true) }
        compose.onNodeWithTag("plan_card_catechism_year").performClick()
        waitFor("plan_catch_up")
        compose.onNodeWithText("Llevas 1 día pendiente", substring = true, useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("plan_view_pending").performClick()
        compose.onNodeWithText("Día 2", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Párrafos 9–16", useUnmergedTree = true).assertExists()
        node("plan_reading_access").assertTextEquals("Abre el texto oficial en vatican.va: necesita conexión.")
        val action = node("plan_mark_done").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val dock = node("bottom_nav_bar").fetchSemanticsNode().boundsInRoot
        check(action.bottom <= dock.top)
        compose.captureVida("pending")

        openReading()
        waitFor("catechism_viewer_offline")
        node("catechism_viewer_title").assertTextEquals("Párrafo 9")
        // The network comes back (or not): retrying keeps the same paragraph and the plan untouched.
        node("catechism_viewer_retry").performClick(); compose.waitForIdle()
        waitFor("catechism_viewer_offline")
        node("catechism_viewer_title").assertTextEquals("Párrafo 9")
        node("catechism_viewer_retry_status").assertExists()
        compose.captureVida("offline")
        assertEquals(9, lastCatechismParagraph())
        assertEquals(setOf(1), progress("catechism_year")!!.done)

        back()
        waitFor("plan_detail_screen")
        compose.onNodeWithText("Día 2", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("plan_detail_screen").performScrollToKey("mark")
        compose.onNodeWithText("Marcar como leído").assertExists()
        assertEquals(setOf(1), progress("catechism_year")!!.done)
    }

    @Test fun aCompletedReadingStaysReadAndTheCatechismRemembersWhereReadingStopped() {
        launch { s, now -> s.setPlanStart("catechism_year", now - 2); s.setPlanDayDone("catechism_year", 1, true) }
        compose.onNodeWithTag("plan_card_catechism_year").performClick()
        waitFor("plan_reading_0")
        compose.onNodeWithTag("plan_detail_screen").performScrollToKey("day_picker")
        compose.onNodeWithTag("plan_day_picker").performScrollToKey(1)
        compose.onNodeWithTag("plan_day_1").performClick()
        compose.onNodeWithText("Día 1", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("plan_detail_screen").performScrollToKey("mark")
        compose.onNodeWithText("Leído · Deshacer").assertExists()
        compose.captureVida("completed")

        openReading()
        waitFor("catechism_viewer_offline")
        node("catechism_viewer_title").assertTextEquals("Párrafo 1")
        val next = CatechismSourceCatalog.bundled(app).adjacent(AppLanguage.ES, 1, true)!!.from
        node("catechism_viewer_next").performClick(); compose.waitForIdle()
        waitFor("catechism_viewer_offline")
        node("catechism_viewer_title").assertTextEquals("Párrafo $next")
        assertEquals(next, lastCatechismParagraph())

        back()
        waitFor("plan_detail_screen")
        compose.onNodeWithText("Día 1", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("plan_detail_screen").performScrollToKey("mark")
        compose.onNodeWithText("Leído · Deshacer").assertExists()
        assertEquals(setOf(1), progress("catechism_year")!!.done)
    }

    @Test fun aBibleReadingOpensOfflineAndOpeningItDoesNotMarkTheDay() {
        launch { s, now -> s.setPlanStart("bible_year", now) }
        compose.onNodeWithTag("plan_card_bible_year").performClick()
        waitFor("plan_reading_0")
        node("plan_reading_access").assertTextEquals("Se abre en la Biblia de la app, sin conexión.")
        compose.captureVida("bible")
        openReading()
        waitFor("bible_screen")
        assertEquals(emptySet<Int>(), progress("bible_year")!!.done)
        back()
        waitFor("plan_detail_screen")
        compose.onNodeWithTag("plan_detail_screen").performScrollToKey("mark")
        compose.onNodeWithText("Marcar como leído").assertExists()
        assertEquals(emptySet<Int>(), progress("bible_year")!!.done)
    }
}
