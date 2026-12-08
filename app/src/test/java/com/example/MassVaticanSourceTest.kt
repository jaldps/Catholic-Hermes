package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.activity.compose.setContent
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.models.AppLanguage
import com.example.data.news.ApiMassReadings
import com.example.data.news.LocalMassApiLoader
import com.example.data.news.LocalReadingsLoader
import com.example.data.news.MassApiLoader
import com.example.data.news.MassReadingsProvider
import com.example.data.news.MassSection
import com.example.data.news.ReadingsResult
import com.example.data.news.ReadingsLoader
import com.example.data.news.VaticanGospelFetcher
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.DailyMissalView
import com.example.ui.screens.SpeechQueue
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class MassVaticanSourceTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repository: CatholicDataRepository? = null
    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        repository?.close()
    }

    private fun feed() = javaClass.classLoader!!.getResourceAsStream("vaticangospel_es.rss.xml")!!
        .bufferedReader().use { it.readText() }

    private fun launch(rules: CalendarRules, loader: ReadingsLoader, api: MassApiLoader? = null, fontScale: Float = 1f) {
        val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())
            .apply { applyPersistedLanguage(AppLanguage.ES) }.also { repository = it }
        val date = CalendarDate(2026, 5, 17)
        repo.applyCalendarRules(rules)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "LUMEN", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = fontScale) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalReadingsLoader provides loader, LocalMassApiLoader provides api) {
                    DailyMissalView(
                        header = {},
                        reading = repo.getMassReading(date),
                        date = date,
                        calendarMatches = repo.vaticanCalendarMatches(date, rules),
                        currentLanguage = AppLanguage.ES,
                        speech = SpeechQueue(null),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues()
                    )
                }
            }
        }
    }

    private fun await(c: () -> Boolean) = compose.waitUntil(15_000) {
        compose.runOnUiThread { Snapshot.sendApplyNotifications() }
        c()
    }

    private val ok: ReadingsLoader = { _, _ -> VaticanGospelFetcher().parse(feed(), "2026-10-31") }

    @Test fun mismatchingTransfersStillShowVaticanReadingsWithLocalNote() {
        launch(CalendarRules(ascensionOnSunday = true), ok)
        await { compose.onAllNodesWithTag("mass_local_note").fetchSemanticsNodes().isNotEmpty() }
        await { compose.onAllNodesWithText("Filipenses 1, 18-26", substring = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("mass_local_selection").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("daily_missal_screen").performScrollToNode(androidx.compose.ui.test.hasTestTag("mass_source_attribution"))
        compose.onNodeWithTag("mass_source_attribution").assertIsDisplayed()
    }

    private val alternate: MassApiLoader = { _, _ ->
        ApiMassReadings(MassReadingsProvider.LECTURAS_DEL_DIA, "Misa de prueba", "https://lecturasdeldia.org/", listOf(
            MassSection("Primera lectura", "Hch 1, 1-11", "Primera lectura de prueba"),
            MassSection("Salmo responsorial", "Sal 46, 2-3", "Salmo de prueba"),
            MassSection("Segunda lectura", "Ef 1, 17-23", "Segunda lectura de prueba"),
            MassSection("Evangelio", "Mt 28, 16-20", "Evangelio de prueba")
        ))
    }

    @Test fun firstSourceFailsAndAlternativeShowsItsOwnCalendar() {
        launch(CalendarRules(), { _, _ -> ReadingsResult.Failure("test offline") }, alternate)
        val mass = compose.onNodeWithTag("daily_missal_screen")
        await { runCatching { mass.performScrollToNode(hasTestTag("mass_source_note")) }.isSuccess }
        compose.onNodeWithText("Calendario de España · Lecturas del Día").assertIsDisplayed()
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        compose.onNodeWithTag("mass_source_selector").assertTextContains("Vaticano", substring = true)
    }

    @Test fun unavailableApiShowsVaticanFallbackWithoutChangingPreference() {
        launch(CalendarRules(), ok, api = { _, _ -> null })
        val mass = compose.onNodeWithTag("daily_missal_screen")
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        compose.onNodeWithTag("mass_source_selector").performClick()
        compose.onNodeWithTag("mass_source_api").performClick()
        await { runCatching { mass.performScrollToNode(hasTestTag("mass_api_fallback")) }.isSuccess }
        compose.onNodeWithTag("mass_api_fallback").assertIsDisplayed()
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        compose.onNodeWithTag("mass_source_selector").assertTextContains("API", substring = true)
    }

    @Test fun aPapalCommentaryForAnotherCelebrationIsLabelled() {
        launch(CalendarRules(ascensionOnSunday = true), ok, alternate)
        val mass = compose.onNodeWithTag("daily_missal_screen")
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        compose.onNodeWithTag("mass_source_selector").performClick()
        compose.onNodeWithTag("mass_source_api").performClick()
        await { runCatching { mass.performScrollToNode(hasTestTag("mass_commentary_celebration")) }.isSuccess }
        compose.onNodeWithTag("mass_commentary_celebration").assertTextContains("El comentario corresponde a", substring = true)
    }

    @Test fun matchingCalendarShowsNoLocalNote() {
        launch(CalendarRules(), ok)
        await { compose.onAllNodesWithText("Filipenses 1, 18-26", substring = true).fetchSemanticsNodes().isNotEmpty() }
        assertTrue(compose.onAllNodesWithTag("mass_local_note").fetchSemanticsNodes().isEmpty())
    }

    private fun verifyJumpSelection(scale: Float) {
        launch(CalendarRules(), { _, _ -> ReadingsResult.Failure("fixture: Vatican unavailable") }, alternate, scale)
        await { compose.onAllNodesWithTag("missal_jump_picker").fetchSemanticsNodes().isNotEmpty() }
        val picker = compose.onNodeWithTag("missal_jump_picker")
        val labels = listOf("1.ª lectura", "Salmo", "2.ª lectura", "Evangelio")
        val citations = listOf("Hch 1, 1-11", "Sal 46, 2-3", "Ef 1, 17-23", "Mt 28, 16-20")
        // Move forward and back, including the short final reading (scroll can clamp).
        for (i in listOf(1, 2, 3, 0)) {
            picker.performClick()
            compose.onNodeWithTag("missal_jump_$i").performClick()
            compose.waitForIdle()
            picker.assertTextContains(labels[i])
                .assertContentDescriptionContains("Ir a la lectura · ${labels[i]}")
            compose.onNodeWithText(citations[i], useUnmergedTree = true).assertIsDisplayed()
            picker.performClick()
            compose.onNodeWithTag("missal_jump_$i").assertIsSelected().performClick()
            compose.waitForIdle()
        }
    }

    @Test fun jumpPickerKeepsTheChosenLessonAtLargeText() = verifyJumpSelection(1.3f)

    @Test fun jumpPickerKeepsTheChosenLessonAtMaximumText() = verifyJumpSelection(2f)
}
