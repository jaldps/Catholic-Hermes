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
import com.example.data.liturgy.CalendarDate
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.SaintsCatalog
import com.example.ui.MainApp
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Santos › «Santos del mundo», the world saint's page, and «También hoy» on Home. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class SaintsWorldUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var database: SanctaFidesDatabase? = null
    private var narration: LiturgicalTtsManager? = null
    private var repository: CatholicDataRepository? = null

    @After fun close() {
        SaintsCatalog.override = null
        com.example.ui.screens.saintsStartMonthForTests = null
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        runBlocking { com.example.data.persistence.PersonalDataCommands.awaitIdle() }
        narration?.release(); repository?.close(); database?.close()
    }

    private fun start(date: CalendarDate = CalendarDate(2026, 4, 2)) {
        SaintsCatalog.override = worldFixtureCatalog()
        com.example.ui.screens.saintsStartMonthForTests = 0
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repo = CatholicDataRepository(context, dateProvider = { date }).apply { setLanguage(AppLanguage.ES) }.also { repository = it }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { database = it }
        val tts = LiturgicalTtsManager(context).also { narration = it }
        val prefs = UserPreferences(AppLanguage.ES, "CATHOLIC1", "LITURGICAL_DYNAMIC", "LIGHT", "IDENTITY_DEFAULT", 1f, 1f, "bundled", false, true)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT") {
                CompositionLocalProvider(LocalInspectionMode provides true) { MainApp(repo, db.dao(), tts, UserPreferencesStore(context), prefs) }
            }
        }
        compose.waitForIdle()
    }

    /** The saints' search field (the tag sits on its frame). */
    private fun search() = compose.onNode(hasSetTextAction() and hasAnyAncestor(hasTestTag("saints_search")))

    /** The saint of the day, and «También hoy» under it, live in «Más para hoy». */
    private fun openMoreForToday() {
        compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("today_more_toggle"))
        compose.onNodeWithTag("today_more_toggle").performClick()
        compose.waitForIdle()
    }

    private fun openSaints() {
        compose.onNodeWithTag("nav_more").performClick()
        compose.onNodeWithTag("more_screen").performScrollToNode(hasTestTag("nav_saints"))
        compose.onNodeWithTag("nav_saints").performClick()
        // The list fills after its catalogue loads; wait for it as the other journeys do (failed the same way on base 2.6.17).
        compose.waitUntil(10_000) { runCatching { compose.onNodeWithTag("saints_screen").assertIsDisplayed() }.isSuccess }
        compose.onNodeWithTag("saints_screen").assertIsDisplayed()
    }

    @Test fun worldScopeFiltersByRegionAndShowsObservanceAndCanonization() {
        start()
        openSaints()
        compose.onNodeWithTag("saints_scope_general").assertIsDisplayed()
        compose.onNodeWithTag("saints_scope_world").performClick()
        compose.waitForIdle()
        // Grouped by region, each region once; «Otras» holds the entry with an unknown region.
        compose.onNodeWithTag("saints_region_header_americas").assertExists()
        compose.onNodeWithTag("saints_screen").performScrollToNode(hasTestTag("saints_region_header_asia"))
        compose.onNodeWithTag("saints_screen").performScrollToNode(hasTestTag("saints_region_asia"))
        compose.onNodeWithTag("saints_region_asia").performClick()
        compose.waitForIdle()
        // One region chosen: its chip names it, so no heading repeats it.
        compose.onNodeWithTag("saints_region_header_asia").assertDoesNotExist()
        compose.onNodeWithTag("saint_row_w_jose_gregorio_hernandez").assertDoesNotExist()
        compose.onNodeWithTag("saints_screen").performScrollToNode(hasTestTag("saint_row_w_pedro_calungsod"))
        // C02: the list shows the country, not the local date.
        compose.onNode(hasText("Filipinas y Guam", substring = true)).assertExists()
        compose.onNodeWithTag("saint_row_w_pedro_calungsod").performClick()
        compose.onNodeWithTag("saint_detail").assertIsDisplayed()
        compose.onNodeWithTag("saint_observance").assertTextContains("no es memoria universal", substring = true)
        compose.onNodeWithTag("saint_canonized").assertTextEquals("Canonización: papa Benedicto\u00A0XVI, 2012")
        compose.onNodeWithTag("saint_canonized").assertHasClickAction()
        // No borrowed portrait: a world saint has no content image yet.
        compose.onNodeWithTag("saint_content_image_card").assertDoesNotExist()
        compose.onNodeWithTag("nav_back").performClick()
        compose.onNodeWithTag("saints_screen").assertIsDisplayed()
    }

    @Test fun searchCoversBothScopesUnderTheirHeadings() {
        start()
        openSaints()
        search().performTextInput("a")
        compose.waitForIdle()
        compose.onNodeWithTag("saints_scope_tabs").assertDoesNotExist()
        compose.onNodeWithTag("saints_results_general").assertExists()
        compose.onNodeWithTag("saints_screen").performScrollToNode(hasTestTag("saints_results_world"))
        compose.onNodeWithTag("saints_results_world").assertExists()
    }

    @Test fun clearingTheSearchReturnsToTheMonthShown() {
        start()
        openSaints()
        compose.onNodeWithTag("saints_month_picker").performClick()
        compose.onNodeWithTag("saints_month_2").performClick()
        compose.waitForIdle()
        // N3: the month chip names the month, so no section heading repeats it.
        compose.onNodeWithTag("saints_month_header_2").assertDoesNotExist()
        search().performTextInput("Ag")
        compose.waitForIdle()
        search().performTextClearance()
        compose.waitForIdle()
        compose.onNodeWithTag("saints_month_picker").assertTextContains("Febrero", substring = true)
    }

    @Test fun homeDoesNotPromoteALocalDateNorShowAnotherSaintOnHolyThursday() {
        // C02: 2-IV-2026 is Pedro Calungsod's local date and Holy Thursday. Without an accredited general
        // correspondence «También hoy» stays hidden, and with no general saint the saint row is omitted.
        start(CalendarDate(2026, 4, 2))
        openMoreForToday()
        compose.waitForIdle()
        compose.onNodeWithTag("home_also_today").assertDoesNotExist()
        compose.onNodeWithTag("saint_of_the_day_card").assertDoesNotExist()
    }

    @Test fun theListOpensOnTheCurrentMonthWithoutRepeatingIt() {
        start()
        com.example.ui.screens.saintsStartMonthForTests = 2
        openSaints()
        compose.onNodeWithTag("saints_month_picker").assertTextContains("Febrero", substring = true)
        compose.onNodeWithTag("saints_month_header_2").assertDoesNotExist()
        compose.onNodeWithTag("saints_screen").performScrollToNode(hasTestTag("saint_row_agatha_of_sicily_virgin"))
        compose.onNodeWithTag("saint_row_francis_de_sales_bishop").assertDoesNotExist()
    }

    @Test fun homeShowsNothingWhenNoWorldSaintIsKeptToday() {
        // 13-IV-2026 admits the optional memorial of Saint Martin I: the saint row stays, «También hoy» does not appear.
        start(CalendarDate(2026, 4, 13))
        openMoreForToday()
        compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("saint_of_the_day_card"))
        compose.onNodeWithTag("home_also_today").assertDoesNotExist()
    }
}
