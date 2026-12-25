package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.models.AppLanguage
import com.example.data.news.LocalMassApiLoader
import com.example.data.news.LocalReadingsLoader
import com.example.data.news.ReadingsResult
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.BibleScreen
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** MISA-05 and VIS-01 on the real Leer → Misa page: a Saturday, its Sunday and back. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h914dp-xhdpi")
class MassTomorrowTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repository: CatholicDataRepository? = null
    @After fun close() { compose.runOnUiThread { compose.activity.setContent {} }; compose.waitForIdle(); repository?.close() }

    private fun exists(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun shown(text: String) = compose.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun wait(what: String, c: () -> Boolean) = try { compose.waitUntil(20_000, c) }
        catch (e: androidx.compose.ui.test.ComposeTimeoutException) { throw AssertionError(what, e) }

    @Test fun aSaturdayOffersSundaysReadingsAndReturnsToToday() {
        val saturday = CalendarDate(2026, 10, 24)
        val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>(), dateChanges = flowOf(saturday))
            .apply { applyPersistedLanguage(AppLanguage.ES) }.also { repository = it }
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true,
                    LocalReadingsLoader provides { _, _ -> ReadingsResult.Failure("fixture") },
                    LocalMassApiLoader provides { _, _ -> null }) {
                    BibleScreen(repository = repo, currentLanguage = AppLanguage.ES)
                }
            }
        }
        compose.waitUntil(20_000) { repo.dailyContent.value?.date == saturday }
        compose.onNodeWithText("Misa").performClick()
        wait("guide") { exists("open_mass_beginner_guide") }
        wait("reading bar or list") { exists("mass_anticipated_note") }
        fun list(tag: String) = compose.onNodeWithTag("daily_missal_screen").performScrollToNode(hasTestTag(tag))
        list("mass_show_tomorrow")
        compose.onNodeWithTag("mass_show_tomorrow").performClick()
        wait("Sunday's heading") { shown("Misa del domingo") }
        assertTrue(!exists("mass_anticipated_note"))
        assertTrue(repo.currentDate.value == saturday)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        wait("today again after Back") { shown("Misa de hoy") }
        list("mass_show_tomorrow")
        compose.onNodeWithTag("mass_show_tomorrow").performClick()
        wait("Sunday's heading") { shown("Misa del domingo") }
        list("mass_show_today")
        compose.onNodeWithTag("mass_show_today").performClick()
        wait("today again") { shown("Misa de hoy") }
    }
}
