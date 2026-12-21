package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import com.example.data.liturgy.CalendarDate
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.PilgrimageAndHabitsScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C03: the calendar opens a chosen date with the picker and only then offers a way back to today. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class CalendarDateControlsUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repo: CatholicDataRepository? = null
    @After fun close() { repo?.close() }

    private fun exists(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test fun choosingTodayKeepsTodayAndThePickerOpensFromTheCalendar() {
        val repository = CatholicDataRepository(dateProvider = { CalendarDate(2026, 3, 5) }, saintsCatalog = saintsFixtureCatalog("[]")).also { repo = it }
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    PilgrimageAndHabitsScreen(repository, AppLanguage.ES)
                }
            }
        }
        compose.waitUntil(10_000) { exists("calendar_choose_date") }
        assertTrue(!exists("calendar_back_to_today"))
        compose.onNodeWithTag("calendar_choose_date", useUnmergedTree = true).performClick()
        compose.waitUntil(10_000) { exists("calendar_date_picker") }
        // The picker opens on the first day shown; confirming it is today again, so no «Volver a hoy» appears.
        compose.onNodeWithTag("calendar_date_confirm", useUnmergedTree = true).performClick()
        compose.waitUntil(10_000) { !exists("calendar_date_picker") }
        assertTrue(!exists("calendar_back_to_today"))
    }
}
