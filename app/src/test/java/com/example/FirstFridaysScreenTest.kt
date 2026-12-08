package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.data.practices.*
import com.example.ui.screens.FirstFridaysScreen
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class FirstFridaysScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val folder = TemporaryFolder()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var store: UserPreferencesStore
    private var today = LocalDate.of(2026, 12, 6)
    private val friday = FirstMonthPractice.FIRST_FRIDAYS
    private val saturday = FirstMonthPractice.FIRST_SATURDAYS

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        runBlocking { PersonalDataCommands.awaitIdle() }
        scope.cancel()
    }

    private fun launch(vararg seeds: Pair<FirstMonthPractice, String>) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val data = PreferenceDataStoreFactory.create(scope = scope) {
            File(folder.root, "monthly.preferences_pb")
        }
        runBlocking { data.edit { prefs ->
            seeds.forEach { (practice, raw) -> prefs[stringPreferencesKey(FirstMonthSeriesCodec.key(practice))] = raw }
        } }
        store = UserPreferencesStore(app, data)
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    FirstFridaysScreen(store, AppLanguage.ES, todayProvider = { today }, onOpenReminders = {})
                }
            }
        }
        waitFor("first_month_" + friday.name)
    }

    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true)
    private fun exists(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun waitFor(tag: String) = compose.waitUntil(30_000) { exists(tag) }
    private fun reveal(tag: String) {
        compose.onNodeWithTag("first_month_list").performScrollToNode(hasTestTag(tag))
        waitFor(tag)
    }
    private fun click(tag: String) {
        reveal(tag)
        node(tag).performSemanticsAction(SemanticsActions.OnClick)
    }
    private fun state(practice: FirstMonthPractice) = runBlocking { store.firstMonthSeries.first()[practice] }
    private fun seed(practice: FirstMonthPractice, first: YearMonth, count: Int): Pair<FirstMonthPractice, String> {
        val series = FirstMonthSeries(practice.dateIn(first), (0 until count).map { first.plusMonths(it.toLong()) }.toSet())
        return practice to FirstMonthSeriesCodec.encode(practice, series)
    }

    @Test fun initialSegmentsHaveIndependentActionsAndDates() {
        launch()
        reveal("first_month_start_${friday.name}")
        // The clickable capsule merges its Text child in the accessible tree.
        compose.onNodeWithTag("first_month_start_${friday.name}").assertTextContains("Empezar en enero")
        node("first_month_state_${friday.name}").assertTextEquals("Todavía no has empezado.")
        node("first_month_progress_${friday.name}").assertContentDescriptionEquals("0 de 9 meses registrados")
        click("first_month_saturday_tab")
        reveal("first_month_start_${saturday.name}")
        node("first_month_progress_${saturday.name}").assertContentDescriptionEquals("0 de 5 meses registrados")
        node("first_month_start_${friday.name}").assertDoesNotExist()
        click("first_month_start_done_${saturday.name}")
        compose.waitUntil(15_000) { state(saturday).completedCount(saturday, today) == 1 }
        assertNull(state(friday).startedOn)
        click("first_month_friday_tab")
        reveal("first_month_start_${friday.name}")
        node("first_month_progress_${friday.name}").assertContentDescriptionEquals("0 de 9 meses registrados")
    }

    @Test fun eligibleActiveSeriesRecordsAndThenWaits() {
        launch(seed(friday, YearMonth.of(2026, 11), 1))
        click("first_month_mark_${friday.name}")
        compose.waitUntil(15_000) { state(friday).completedCount(friday, today) == 2 }
        compose.waitUntil(15_000) { !exists("first_month_mark_${friday.name}") }
        reveal("first_month_date_${friday.name}")
        node("first_month_date_${friday.name}").assertTextContains("Próximo:", substring = true)
    }

    @Test fun futureFirstDateIsScheduledNotInProgress() {
        val planned = FirstMonthSeries.start(friday, today)
        launch(friday to FirstMonthSeriesCodec.encode(friday, planned))
        reveal("first_month_state_${friday.name}")
        node("first_month_state_${friday.name}").assertTextEquals("Inicio programado.")
        node("first_month_mark_${friday.name}").assertDoesNotExist()
        reveal("first_month_date_${friday.name}")
        node("first_month_date_${friday.name}").assertTextContains("enero", substring = true)
    }

    @Test fun brokenAndCompleteSeriesOfferOnlyAnotherSeries() {
        launch(seed(friday, YearMonth.of(2026, 10), 0), seed(saturday, YearMonth.of(2026, 8), 5))
        reveal("first_month_restart_${friday.name}")
        node("first_month_state_${friday.name}").assertTextContains("puedes empezar otra serie", substring = true)
        node("first_month_mark_${friday.name}").assertDoesNotExist()
        click("first_month_restart_${friday.name}")
        waitFor("first_month_restart_dialog")
        node("first_month_restart_dialog_dismiss").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals(FirstMonthSeriesStatus.BROKEN, state(friday).status(friday, today))
        click("first_month_saturday_tab")
        reveal("first_month_restart_${saturday.name}")
        node("first_month_progress_${saturday.name}").assertContentDescriptionEquals("5 de 5 meses registrados")
        node("first_month_mark_${saturday.name}").assertDoesNotExist()
    }

    @Test fun futureClockSeriesCanBeReplacedAfterConfirmation() {
        launch(seed(friday, YearMonth.of(2027, 1), 0))
        reveal("first_month_restart_${friday.name}")
        node("first_month_mark_${friday.name}").assertDoesNotExist()
        assertEquals(FirstMonthSeriesStatus.CLOCK_BEFORE_START, state(friday).status(friday, today))
        click("first_month_restart_${friday.name}")
        waitFor("first_month_restart_dialog")
        node("first_month_restart_dialog_confirm").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitUntil(15_000) { state(friday).startedOn == today }
        assertEquals(FirstMonthSeriesStatus.ACTIVE, state(friday).status(friday, today))
    }

    @Test fun damagedSeriesCanBeReplacedByExplicitCurrentMonth() {
        launch(friday to "invalid")
        reveal("first_month_corrupt")
        click("first_month_saturday_tab")
        reveal("first_month_start_${saturday.name}")
        node("first_month_corrupt").assertDoesNotExist()
        click("first_month_friday_tab")
        click("first_month_restart_${friday.name}")
        waitFor("first_month_restart_count_current")
        node("first_month_restart_count_current").performSemanticsAction(SemanticsActions.OnClick)
        node("first_month_restart_dialog_confirm").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitUntil(15_000) {
            runBlocking { store.firstMonthSeries.first() }.let {
                it.available(friday) && it[friday].completedCount(friday, today) == 1
            }
        }
    }
}
