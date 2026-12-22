package com.example

import androidx.compose.ui.unit.dp
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.models.AppLanguage
import com.example.data.news.LocalReadingsLoader
import com.example.data.news.ReadingsResult
import com.example.data.news.ReadingsLoader
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.PrayerDetailsCatalog
import com.example.ui.screens.DailyMissalView
import com.example.ui.screens.SpeechQueue
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class MassGuideJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val current = mutableStateOf(CalendarDate(2026, 5, 17))
    private var renderedDate: CalendarDate? = null
    private val speech = SpeechQueue(null)
    private lateinit var repo: CatholicDataRepository
    private val rules = CalendarRules(ascensionOnSunday = true)
    private var loader: ReadingsLoader = { _, _ -> ReadingsResult.Failure("offline") }

    private fun start(language: AppLanguage = AppLanguage.ES, dark: Boolean = false, font: Float = 1f) {
        PrayerDetailsCatalog.install(compose.activity)
        repo = CatholicDataRepository(compose.activity.application).apply {
            applyPersistedLanguage(language)
            applyCalendarRules(rules)
        }
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = if (dark) "DARK" else "LIGHT",
                reduceMotion = true, fontScale = font) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalReadingsLoader provides loader) {
                    Surface(Modifier.fillMaxSize(), color = LocalAppDesign.current.palette.canvasTop) {
                        val date = current.value
                        androidx.compose.runtime.SideEffect { renderedDate = date }
                        DailyMissalView(header = {}, reading = repo.getMassReading(date), date = date,
                            calendarMatches = repo.vaticanCalendarMatches(date, rules), currentLanguage = language,
                            speech = speech, contentPadding = PaddingValues(), rules = rules, guidePrayers = { repo.vaticanPrayers })
                    }
                }
            }
        }
    }

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        if (::repo.isInitialized) repo.close()
    }

    private fun node(tag: String) = compose.onNodeWithTag(tag)
    private fun tap(tag: String) {
        node(tag).performClick()
        compose.waitForIdle()
    }

    private fun open() {
        node("daily_missal_screen").performScrollToNode(hasTestTag("open_mass_beginner_guide"))
        tap("open_mass_beginner_guide")
    }

    private fun capture(name: String, sheet: Boolean = true) {
        if (System.getProperty("audit.capture") != "true") return
        compose.waitForIdle()
        compose.runOnIdle {
            val host = compose.activity.window.decorView
            val view = if (sheet) checkNotNull(ShadowDialog.getLatestDialog()?.window).decorView else host
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            try {
                val canvas = Canvas(bitmap)
                if (sheet) host.draw(canvas)
                view.draw(canvas)
                val file = File("build/screenshots/m03/$name.png")
                file.parentFile!!.mkdirs()
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally { bitmap.recycle() }
        }
    }

    @Test fun transferredSundayPsalmAndBackWithoutPlayback() {
        start()
        node("mass_guide_return").assertDoesNotExist()
        open()
        capture("es_summary")
        tap("mass_guide_start")
        node("mass_step_PREPARE").assertIsDisplayed()
        tap("mass_guide_next")
        node("mass_step_OPENING").assertIsDisplayed()
        tap("mass_guide_next")
        node("mass_step_WORD").assertIsDisplayed()
        node("mass_passage_3").assertExists()
        val sheetBottom = node("mass_beginner_guide").fetchSemanticsNode().boundsInRoot.bottom
        val clearance = with(compose.density) { 40.dp.toPx() }
        for (control in listOf("mass_guide_previous", "mass_guide_index", "mass_guide_next")) {
            assertTrue(sheetBottom - node(control).fetchSemanticsNode().boundsInRoot.bottom >= clearance)
        }
        capture("es_word")
        node("mass_passage_1").performScrollTo().performClick()
        compose.waitForIdle()
        node("mass_beginner_guide").assertDoesNotExist()
        compose.onNodeWithText(repo.getMassReading(current.value).responsorialPsalmRef, useUnmergedTree = true).assertIsDisplayed()
        node("mass_guide_return").assertIsDisplayed()
        compose.onNodeWithText("Salmo para la lectura personal").assertIsDisplayed()
        capture("es_psalm", sheet = false)
        tap("mass_guide_return")
        node("mass_step_WORD").assertIsDisplayed()
        tap("mass_guide_previous")
        node("mass_step_OPENING").assertIsDisplayed()
        tap("sheet_close")
        node("mass_beginner_guide").assertDoesNotExist()
        assertNull(speech.owner)
    }

    private fun checkPrayer(id: String, language: AppLanguage) {
        val prayer = repo.vaticanPrayers.single { it.id == id }
        assertTrue(prayer.leaderText.get(language).isNotBlank())
        compose.waitUntil(10_000) {
            compose.runOnUiThread { Snapshot.sendApplyNotifications() }
            compose.onAllNodesWithTag("mass_open_$id").fetchSemanticsNodes().isNotEmpty()
        }
        node("mass_open_$id").performScrollTo().performClick()
        node("mass_prayer_$id").assertIsDisplayed()
        compose.onNodeWithText(prayer.title.get(language), useUnmergedTree = true).assertExists()
        tap("mass_guide_back")
    }

    @Test fun prayerChoicesUseTheActualCatalogAndRemainOptional() {
        start(AppLanguage.PT, dark = true)
        val ids = setOf("ambrose_before_mass", "thomas_after_communion", "act_of_spiritual_communion", "anima_christi")
        for (id in ids) for (lang in AppLanguage.entries) {
            val prayer = repo.vaticanPrayers.single { it.id == id }
            assertTrue(prayer.title.get(lang).isNotBlank() && prayer.leaderText.get(lang).isNotBlank())
        }
        open()
        tap("mass_guide_start")
        checkPrayer("ambrose_before_mass", AppLanguage.PT)
        tap("mass_guide_index")
        capture("pt_index")
        tap("mass_index_2")
        node("mass_open_act_of_spiritual_communion").assertDoesNotExist()
        tap("mass_guide_communion")
        checkPrayer("act_of_spiritual_communion", AppLanguage.PT)
        node("mass_step_EUCHARIST").assertExists()
        tap("mass_guide_next")
        checkPrayer("thomas_after_communion", AppLanguage.PT)
        checkPrayer("anima_christi", AppLanguage.PT)
        tap("mass_guide_finish")
        node("mass_beginner_guide").assertDoesNotExist()
        assertNull(speech.owner)
    }

    @Test fun weekdayOfflineAndChangingDayResetTheGuide() {
        current.value = CalendarDate(2026, 10, 12)
        start(AppLanguage.EN, font = 1.3f)
        open()
        tap("mass_guide_start")
        tap("mass_guide_index")
        tap("mass_index_1")
        node("mass_step_WORD").assertIsDisplayed()
        node("mass_passage_0").assertDoesNotExist()
        tap("mass_guide_next")
        node("mass_step_EUCHARIST").assertIsDisplayed()
        capture("en_eucharist")
        compose.runOnIdle { current.value = CalendarDate(2026, 10, 13) }
        node("mass_beginner_guide").assertDoesNotExist()
        open()
        node("mass_guide_start").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w891dp-h411dp-land-xhdpi")
    fun landscapePsalmUsesTheReaderAndKeepsTheCurrentStep() {
        start()
        node("missal_side").performScrollToNode(hasTestTag("open_mass_beginner_guide"))
        tap("open_mass_beginner_guide")
        tap("mass_guide_start")
        tap("mass_guide_index")
        node("mass_index_1").performScrollTo().performClick()
        node("mass_passage_1").performScrollTo().performClick()
        compose.waitForIdle()
        val psalm = repo.getMassReading(current.value).responsorialPsalmRef
        // The citation appears in both panes. The reader itself must be showing the chosen psalm.
        compose.onNode(hasText(psalm) and hasAnyAncestor(hasTestTag("daily_missal_screen")),
            useUnmergedTree = true).assertIsDisplayed()
        tap("mass_guide_return")
        node("mass_step_WORD").assertIsDisplayed()
        capture("es_landscape")
        for (i in 0..3) {
            val row = node("mass_passage_$i").performScrollTo().assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            val footer = node("mass_guide_index").fetchSemanticsNode().boundsInRoot
            assertTrue("Passage $i overlaps the fixed controls", row.bottom <= footer.top + 1f)
        }
        tap("sheet_close")
    }

    @Test fun delayedSourceCannotSendTheReaderToAProvisionalRow() {
        val pending = kotlinx.coroutines.CompletableDeferred<Unit>()
        loader = { _, _ -> pending.await(); ReadingsResult.Failure("offline") }
        start()
        try {
            open()
            tap("mass_guide_start")
            tap("mass_guide_index")
            tap("mass_index_1")
            node("mass_guide_reading_note").assertIsDisplayed()
            node("mass_passage_1").assertDoesNotExist()
        } finally { pending.complete(Unit) }
        compose.waitUntil(10_000) {
            compose.runOnUiThread { Snapshot.sendApplyNotifications() }
            compose.onAllNodesWithTag("mass_passage_1").fetchSemanticsNodes().isNotEmpty()
        }
        node("mass_guide_reading_note").assertDoesNotExist()
    }

    @Test fun newlyIdentifiedVigilCannotResumeTheOrdinaryGuide() {
        current.value = CalendarDate(2026, 12, 24)
        val pending = kotlinx.coroutines.CompletableDeferred<Unit>()
        loader = { lang, day ->
            pending.await()
            ReadingsResult.Success(com.example.data.news.VaticanDailyReadings(
                "Misa de la Vigilia de Navidad", "", "",
                listOf(com.example.data.news.MassSection("Evangelio", "Mt 1,1-25", "A")),
                isoDate = day, language = lang
            ))
        }
        start()
        try {
            open()
            tap("mass_guide_start")
            tap("mass_guide_next")
            node("mass_step_OPENING").assertIsDisplayed()
        } finally { pending.complete(Unit) }
        compose.waitUntil(10_000) {
            compose.runOnUiThread { Snapshot.sendApplyNotifications() }
            compose.onAllNodesWithTag("mass_beginner_guide").fetchSemanticsNodes().isEmpty()
        }
        open()
        node("mass_guide_special").assertIsDisplayed()
        node("mass_guide_start").assertDoesNotExist()
    }

    @Test fun passionFridayHasItsOwnReadingsAndNoMassAssistant() {
        current.value = CalendarDate(2026, 4, 3)
        start()
        node("liturgical_service_guidance").assertTextContains("no se celebra Misa", substring = true)
        compose.onNodeWithText("Celebración de la Pasión del Señor").assertIsDisplayed()
        compose.onNodeWithText("Misa de hoy").assertDoesNotExist()
        node("mass_source_selector").assertExists()
        node("open_mass_beginner_guide").assertDoesNotExist()
        capture("es_friday", sheet = false)
        val gospel = repo.getMassReading(current.value).gospelRef
        assertTrue(gospel.isNotBlank())
        node("daily_missal_screen").performScrollToNode(hasText(gospel))
        assertNull(speech.owner)
    }

    @Test fun thursdayAndSaturdayOfferOnlyTheSummaryAndSpecificGuidance() {
        current.value = CalendarDate(2026, 4, 2)
        start()
        for (day in listOf(2, 4)) {
            val expected = if (day == 2) "Crismal" else "Vigilia Pascual"
            compose.runOnIdle {
                current.value = CalendarDate(2026, 4, day)
                Snapshot.sendApplyNotifications()
            }
            node("daily_missal_screen").performScrollToNode(hasTestTag("liturgical_service_guidance"))
            compose.runOnIdle { assertEquals(CalendarDate(2026, 4, day), renderedDate) }
            node("liturgical_service_guidance").assertTextContains(expected, substring = true)
            open()
            node("mass_guide_special").assertTextContains(expected, substring = true)
            node("mass_guide_start").assertDoesNotExist()
            tap("sheet_close")
            node("mass_beginner_guide").assertDoesNotExist()
        }
    }
}
