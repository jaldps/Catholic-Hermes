package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.unit.dp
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
import com.example.data.news.ReadingsLoader
import com.example.data.news.ReadingsResult
import com.example.data.news.massGospelIndex
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.BibleHeaderItems
import com.example.ui.screens.DailyMissalView
import com.example.ui.screens.SpeechQueue
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertEquals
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
 * A01: a welcome suggestion's «Evangelio de hoy» opens the Mass page at the Gospel the page itself shows, once its
 * readings have settled; each request is honoured once, and a day without a Gospel stays at the top of the day.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class SuggestionGospelJumpTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repository: CatholicDataRepository? = null
    private val request = mutableIntStateOf(0)

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        repository?.close()
    }

    private fun long(name: String) = "Texto de prueba de $name. ".repeat(150)
    private val ordinary = listOf(
        MassSection("Primera lectura", "Hch 1, 1-11", long("la primera lectura")),
        MassSection("Salmo responsorial", "Sal 46, 2-3", long("el salmo")),
        MassSection("Segunda lectura", "Ef 1, 17-23", long("la segunda lectura")),
        MassSection("Evangelio", "Mt 28, 16-20", long("el Evangelio"))
    )
    // Palm Sunday's shape: the procession's Gospel comes first and the Passion is the Mass's own Gospel.
    private val palmSunday = listOf(
        MassSection("Evangelio de la procesión", "Lc 19, 28-40", long("la procesión")),
        MassSection("Primera lectura", "Is 50, 4-7", long("la primera lectura")),
        MassSection("Salmo responsorial", "Sal 21, 8-9", long("el salmo")),
        MassSection("Segunda lectura", "Flp 2, 6-11", long("la segunda lectura")),
        MassSection("Evangelio", "Lc 22, 14-23, 56", long("la Pasión"))
    )
    private val withoutGospel = listOf(
        MassSection("Primera lectura", "Hch 1, 1-11", long("la primera lectura")),
        MassSection("Salmo responsorial", "Sal 46, 2-3", long("el salmo"))
    )
    private val vaticanOffline: ReadingsLoader = { _, _ -> ReadingsResult.Failure("fixture: Vatican unavailable") }
    private fun api(sections: List<MassSection>): MassApiLoader = { _, _ ->
        ApiMassReadings(MassReadingsProvider.LECTURAS_DEL_DIA, "Misa de prueba", "https://lecturasdeldia.org/", sections)
    }

    private fun launch(sections: List<MassSection>, initialRequest: Int) {
        request.intValue = initialRequest
        val date = CalendarDate(2026, 5, 17)
        val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())
            .apply { applyPersistedLanguage(AppLanguage.ES) }.also { repository = it }
        val rules = CalendarRules()
        repo.applyCalendarRules(rules)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "LUMEN", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalReadingsLoader provides vaticanOffline,
                    LocalMassApiLoader provides api(sections)) {
                    DailyMissalView(
                        header = {
                            item(key = "bible_title") { Box(Modifier.fillMaxWidth().height(176.dp).testTag("fixture_header")) }
                            item(key = "bible_screen_tabs") { Box(Modifier.fillMaxWidth().height(56.dp)) }
                        },
                        reading = repo.getMassReading(date),
                        date = date,
                        calendarMatches = repo.vaticanCalendarMatches(date, rules),
                        currentLanguage = AppLanguage.ES,
                        speech = SpeechQueue(null),
                        contentPadding = PaddingValues(),
                        headerItems = BibleHeaderItems,
                        gospelRequest = request.intValue
                    )
                }
            }
        }
        await { compose.onAllNodesWithTag("missal_jump_picker").fetchSemanticsNodes().isNotEmpty() ||
            compose.onAllNodesWithTag("missal_lesson_list").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun await(c: () -> Boolean) = compose.waitUntil(15_000) {
        compose.runOnUiThread { Snapshot.sendApplyNotifications() }
        c()
    }

    private fun listBounds() = compose.onAllNodesWithTag("daily_missal_screen").fetchSemanticsNodes().first().boundsInRoot

    private fun visibleTop(text: String): Float? {
        val list = listBounds()
        return compose.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes()
            .map { it.boundsInRoot }
            .filter { it.height > 0f && it.bottom > list.top && it.top < list.bottom }
            .minOfOrNull { it.top }
    }

    private fun assertAtTop(citation: String, previous: String) {
        val nearTop = with(compose.density) { 160.dp.toPx() }
        await { visibleTop(citation)?.let { it - listBounds().top < nearTop } == true }
        assertNull("the page must not stop on the reading before it", visibleTop(previous))
    }

    @Test fun theGospelIsTheLastReadingTheSelectionFilesAsAGospel() {
        assertEquals(3, massGospelIndex(ordinary))
        assertEquals(4, massGospelIndex(palmSunday))
        assertNull(massGospelIndex(withoutGospel))
        assertNull(massGospelIndex(emptyList()))
        // The acclamation names the Gospel but is not one; English and Portuguese headings are read alike.
        assertEquals(3, massGospelIndex(listOf(ordinary[0], ordinary[1], MassSection("Aclamación antes del Evangelio", "Jn 14, 6", "Aleluya."), ordinary[3])))
        assertEquals(2, massGospelIndex(listOf(MassSection("First Reading", "Acts 1:1-11", "a"), MassSection("Responsorial Psalm", "Ps 47", "b"), MassSection("Gospel", "Mt 28:16-20", "c"))))
        assertEquals(2, massGospelIndex(listOf(MassSection("Primeira Leitura", "At 1,1-11", "a"), MassSection("Salmo Responsorial", "Sl 46", "b"), MassSection("Evangelho", "Mt 28,16-20", "c"))))
        // A Gospel heading with neither citation nor text is no passage to open.
        assertNull(massGospelIndex(withoutGospel + MassSection("Evangelio", "", "")))
    }

    @Test fun aRequestOpensTheGospelOnceAndANewRequestOpensItAgain() {
        launch(ordinary, initialRequest = 0)
        // No request: the page of the day, from its top.
        compose.onNodeWithTag("missal_jump_picker").assertTextContains("1.ª lectura", substring = true)
        assertNotNull(visibleTop("Hch 1, 1-11"))

        compose.runOnUiThread { request.intValue = 1 }
        assertAtTop("Mt 28, 16-20", "Ef 1, 17-23")
        compose.onNodeWithTag("missal_jump_picker").assertTextContains("Evangelio", substring = true)

        // The reader moves on; the same request (a recomposition, a return to the page) never jumps again.
        compose.onNodeWithTag("daily_missal_screen").performScrollToKey("lesson_0")
        compose.waitForIdle()
        compose.runOnUiThread { request.intValue = 0 }
        compose.waitForIdle()
        compose.runOnUiThread { request.intValue = 1 }
        compose.waitForIdle()
        compose.onNodeWithTag("missal_jump_picker").assertTextContains("1.ª lectura", substring = true)
        assertNotNull(visibleTop("Hch 1, 1-11"))

        // A new tap on the suggestion is a new request.
        compose.runOnUiThread { request.intValue = 2 }
        assertAtTop("Mt 28, 16-20", "Ef 1, 17-23")
    }

    @Test fun aRequestMadeBeforeTheReadingsArriveWaitsForThemAndPalmSundayOpensThePassion() {
        launch(palmSunday, initialRequest = 7)
        assertAtTop("Lc 22, 14-23, 56", "Flp 2, 6-11")
        compose.onNodeWithTag("missal_jump_picker").assertTextContains("Evangelio", substring = true)
    }

    @Test fun aDayWithoutAGospelStaysAtTheTopOfTheDay() {
        launch(withoutGospel, initialRequest = 3)
        compose.waitForIdle()
        compose.onNodeWithTag("fixture_header").assertExists()
        assertTrue(compose.onNodeWithTag("fixture_header").fetchSemanticsNode().boundsInRoot.top <= listBounds().top + 1f)
        compose.onNodeWithTag("missal_jump_picker").assertTextContains("1.ª lectura", substring = true)
    }

    @Test @Config(qualifiers = "w891dp-h411dp-land-xhdpi")
    fun onALandscapePhoneTheGospelIsTheSelectedReading() {
        launch(ordinary, initialRequest = 1)
        await { runCatching { compose.onNodeWithTag("missal_lesson_row_3").assertIsSelected() }.isSuccess }
        compose.onNodeWithTag("missal_lesson_row_3").assertIsSelected()
    }
}
