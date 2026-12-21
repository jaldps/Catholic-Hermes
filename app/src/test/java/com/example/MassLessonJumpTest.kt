package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.LiturgicalServiceGuidance
import com.example.data.models.AppLanguage
import com.example.data.news.ApiMassReadings
import com.example.data.news.LocalMassApiLoader
import com.example.data.news.LocalReadingsLoader
import com.example.data.news.MassApiLoader
import com.example.data.news.MassReadingsProvider
import com.example.data.news.MassSection
import com.example.data.news.ReadingsLoader
import com.example.data.news.ReadingsResult
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.BibleHeaderItems
import com.example.ui.screens.DailyMissalView
import com.example.ui.screens.SpeechQueue
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * M02: in portrait the jump chips must bring the chosen reading itself to the top of the page, and the chip
 * marked while scrolling must be the reading at the top. The list carries the real two header rows, and the
 * readings are long enough that the previous one fills the screen, so a one-row error is visible.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class MassLessonJumpTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repository: CatholicDataRepository? = null

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        repository?.close()
    }

    private val labels = listOf("1.ª lectura", "Salmo", "2.ª lectura", "Evangelio")
    private var citations = listOf("Hch 1, 1-11", "Sal 46, 2-3", "Ef 1, 17-23", "Mt 28, 16-20")

    // Long first three readings; a short Gospel that cannot reach the top (the scroll clamps at the end).
    private val longReadings: MassApiLoader = { _, day ->
        ApiMassReadings(MassReadingsProvider.LECTURAS_DEL_DIA, "Misa de prueba", "https://lecturasdeldia.org/", listOf(
            MassSection("Primera lectura", citations[0], "Texto de prueba de la primera lectura. ".repeat(150)),
            MassSection("Salmo responsorial", citations[1], "Texto de prueba del salmo. ".repeat(150)),
            MassSection("Segunda lectura", citations[2], "Texto de prueba de la segunda lectura. ".repeat(150)),
            MassSection("Evangelio", citations[3], "Evangelio de prueba.")
        ), isoDate = day)
    }
    private val vaticanOffline: ReadingsLoader = { _, _ -> ReadingsResult.Failure("fixture: Vatican unavailable") }

    private fun launch(date: CalendarDate) {
        val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())
            .apply { applyPersistedLanguage(AppLanguage.ES) }.also { repository = it }
        val rules = CalendarRules(ascensionOnSunday = true)
        if (date.month == 4) citations = listOf("Ex 12, 1-8.11-14", "Sal 115, 12-13", "1 Cor 11, 23-26", "Jn 13, 1-15")
        repo.applyCalendarRules(rules)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "LUMEN", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalReadingsLoader provides vaticanOffline,
                    LocalMassApiLoader provides longReadings) {
                    DailyMissalView(
                        // The Bible tab's two header rows, as BibleScreen paints them in portrait.
                        header = {
                            item(key = "bible_title") { Box(Modifier.fillMaxWidth().height(176.dp)) }
                            item(key = "bible_screen_tabs") { Box(Modifier.fillMaxWidth().height(56.dp)) }
                        },
                        reading = repo.getMassReading(date),
                        date = date,
                        calendarMatches = repo.vaticanCalendarMatches(date, rules),
                        rules = rules,
                        currentLanguage = AppLanguage.ES,
                        speech = SpeechQueue(null),
                        contentPadding = PaddingValues(),
                        headerItems = BibleHeaderItems
                    )
                }
            }
        }
        await { compose.onAllNodesWithTag("missal_jump_picker").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun await(c: () -> Boolean) = compose.waitUntil(15_000) {
        compose.runOnUiThread { Snapshot.sendApplyNotifications() }
        c()
    }

    private fun listBounds() = compose.onNodeWithTag("daily_missal_screen").fetchSemanticsNode().boundsInRoot

    /** Top of the first node showing [text] inside the list's viewport, or null when none is on screen. */
    private fun visibleTop(text: String, substring: Boolean = false): Float? {
        val list = listBounds()
        return compose.onAllNodesWithText(text, substring = substring, useUnmergedTree = true).fetchSemanticsNodes()
            .map { it.boundsInRoot }
            .filter { it.height > 0f && it.bottom > list.top && it.top < list.bottom }
            .minOfOrNull { it.top }
    }

    private fun verifyJumpsAndTracking() {
        val picker = compose.onNodeWithTag("missal_jump_picker")
        val nearTop = with(compose.density) { 160.dp.toPx() }
        for (i in listOf(1, 2, 0, 3)) {
            picker.performClick()
            compose.onNodeWithTag("missal_jump_$i").performClick()
            compose.waitForIdle()
            picker.assertTextContains(labels[i], substring = true)
            val top = visibleTop(citations[i])
            assertNotNull("${labels[i]}: its citation must be on screen after the jump", top)
            // The reading's own rectangle is at the top, unless the list clamps the short final reading.
            if (i < labels.lastIndex) assertTrue("${labels[i]} must open at the top", top!! - listBounds().top < nearTop)
            if (i > 0) assertNull("${labels[i]}: the jump must not stop on ${labels[i - 1]}", visibleTop(citations[i - 1]))
            else assertNull("1.ª lectura: the jump must not stop on the source row", visibleTop("Fuente ·", substring = true))
        }
        // Scrolling by hand: the marked chip is the reading at the top of the page.
        val mass = compose.onNodeWithTag("daily_missal_screen")
        for (i in listOf(1, 2, 0)) {
            mass.performScrollToKey("lesson_$i")
            compose.waitForIdle()
            picker.assertTextContains(labels[i], substring = true)
        }
    }

    @Test fun portraitJumpsLandOnTheChosenReadingWithoutGuidance() {
        val date = CalendarDate(2026, 5, 17)
        assertNull(LiturgicalServiceGuidance.forDate(date))
        launch(date)
        verifyJumpsAndTracking()
    }

    @Test fun portraitJumpsLandOnTheChosenReadingWithGuidance() {
        val date = CalendarDate(2026, 4, 2)
        assertNotNull(LiturgicalServiceGuidance.forDate(date))
        launch(date)
        assertFalse(compose.onAllNodesWithTag("liturgical_service_guidance").fetchSemanticsNodes().isEmpty())
        verifyJumpsAndTracking()
    }
}
