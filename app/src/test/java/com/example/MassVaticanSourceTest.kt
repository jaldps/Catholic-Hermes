package com.example

import android.app.Application
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.example.ui.theme.LocalAppDesign
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.activity.compose.setContent
import androidx.compose.ui.test.onAllNodesWithTag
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

    private fun launch(
        rules: CalendarRules, loader: ReadingsLoader, api: MassApiLoader? = null, fontScale: Float = 1f,
        language: AppLanguage = AppLanguage.ES
    ) {
        val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())
            .apply { applyPersistedLanguage(language) }.also { repository = it }
        val date = CalendarDate(2026, 5, 17)
        repo.applyCalendarRules(rules)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "LUMEN", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = fontScale) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalReadingsLoader provides loader, LocalMassApiLoader provides api) {
                    Surface(Modifier.fillMaxSize(), color = LocalAppDesign.current.palette.canvasTop) {
                        DailyMissalView(
                            header = {},
                            reading = repo.getMassReading(date),
                            date = date,
                            rules = rules,
                            calendarMatches = repo.vaticanCalendarMatches(date, rules),
                            currentLanguage = language,
                            speech = SpeechQueue(null),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues()
                        )
                    }
                }
            }
        }
    }

    private fun await(c: () -> Boolean) = compose.waitUntil(15_000) {
        compose.runOnUiThread { Snapshot.sendApplyNotifications() }
        c()
    }

    // The October RSS fixture belongs to a different day. Use dated test doubles here.
    private val ok: ReadingsLoader = { lang, day ->
        ReadingsResult.Success(com.example.data.news.VaticanDailyReadings(
            "", "", "https://www.vaticannews.va/", listOf(
                MassSection("Primera lectura", "Hch 1,12-14", "A"),
                MassSection("Evangelio", "Jn 17,1-11", "B")
            ), commentary = "Comentario de prueba", isoDate = day, language = lang
        ))
    }

    @Test fun changingLanguageDoesNotPublishALateGospelFromThePreviousRequest() {
        val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>()).also { repository = it }
        val date = CalendarDate(2026, 5, 17)
        val lang = mutableStateOf(AppLanguage.ES)
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val loader: ReadingsLoader = { language, day ->
            if (language == AppLanguage.ES) {
                started.complete(Unit)
                withContext(NonCancellable) { release.await() }
            }
            val body = if (language == AppLanguage.ES) "ES-late" else "EN-current"
            ReadingsResult.Success(com.example.data.news.VaticanDailyReadings(
                "", "", "", listOf(MassSection("First Reading", "Acts 1:12-14", "A"),
                    MassSection("Gospel", "John 17:1-11", body)), isoDate = day, language = language
            ))
        }
        compose.setContent {
            SanctaFidesTheme(designLanguage = "LUMEN", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalReadingsLoader provides loader) {
                    DailyMissalView(header = {}, reading = repo.emptyMassReading(date), date = date,
                        calendarMatches = true, currentLanguage = lang.value, speech = SpeechQueue(null),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(), gospelStore = repo.massGospels)
                }
            }
        }
        val key = com.example.data.news.MassSelectionKey(date, CalendarRules(), AppLanguage.EN, null,
            com.example.data.news.MassReadingPreference.VATICAN)
        try {
            await { started.isCompleted }
            compose.runOnIdle { lang.value = AppLanguage.EN }
            await { repo.massGospels.read(key)?.text == "EN-current" }
        } finally {
            release.complete(Unit)
        }
        compose.waitForIdle()
        org.junit.Assert.assertEquals("EN-current", repo.massGospels.read(key)?.text)
    }

    // Opt-in evidence of the affected part of the reader (no main app navigation in this fixture).
    private fun captureTransfer(language: AppLanguage) {
        if (System.getProperty("audit.capture") != "true") return
        compose.runOnIdle {
            val view = compose.activity.window.decorView
            val bitmap = android.graphics.Bitmap.createBitmap(view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888)
            try {
                view.draw(android.graphics.Canvas(bitmap))
                val file = java.io.File("build/screenshots/m01/${language.code}_transfer.png")
                file.parentFile!!.mkdirs()
                file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            } finally {
                bitmap.recycle()
            }
        }
    }

    @Test fun retryReplacesAnIncompatibleEnglishFeed() = retryTransfer(AppLanguage.EN, "Acts 1:12-14", "John 17:1-11")
    @Test fun retryReplacesAnIncompatiblePortugueseFeed() = retryTransfer(AppLanguage.PT, "At 1,12-14", "Jo 17,1-11")

    private fun retryTransfer(language: AppLanguage, first: String, gospel: String) {
        var calls = 0
        val english = language == AppLanguage.EN
        val loader: ReadingsLoader = { lang, day ->
            calls++
            val sections = listOf(
                MassSection(if (english) "First Reading" else "Primeira Leitura",
                    if (calls == 1) first else if (english) "Acts 1:1-11" else "At 1,1-11", "A"),
                MassSection(if (english) "Gospel" else "Evangelho",
                    if (calls == 1) gospel else if (english) "Mt 28:16-20" else "Mt 28,16-20", "B")
            )
            ReadingsResult.Success(com.example.data.news.VaticanDailyReadings(
                "", "", "", sections, isoDate = day, language = lang))
        }
        launch(CalendarRules(ascensionOnSunday = true), loader, language = language)
        val mass = compose.onNodeWithTag("daily_missal_screen")
        await { runCatching { mass.performScrollToNode(hasTestTag("mass_conflict")) }.isSuccess }
        captureTransfer(language)
        mass.performScrollToNode(hasTestTag("mass_retry"))
        compose.onNodeWithTag("mass_retry").performClick()
        await { calls == 2 }
        mass.performScrollToNode(androidx.compose.ui.test.hasText(if (english) "Mt 28:16-20" else "Mt 28,16-20"))
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        assertTrue(compose.onAllNodesWithTag("mass_conflict").fetchSemanticsNodes().isEmpty())
    }

    @Test fun wrongDayCannotSupplyEitherTheReadingsOrTheCommentary() {
        launch(CalendarRules(), { _, _ -> VaticanGospelFetcher().parse(feed(), "2026-10-31") })
        val mass = compose.onNodeWithTag("daily_missal_screen")
        await { runCatching { mass.performScrollToNode(hasTestTag("mass_conflict")) }.isSuccess }
        mass.performScrollToNode(hasTestTag("mass_pope_words_unavailable"))
        compose.onNodeWithTag("mass_pope_words_unavailable").assertIsDisplayed()
    }

    @Test fun mismatchingTransfersShowTheIncludedSelectionAndKeepTheExternalSource() {
        launch(CalendarRules(ascensionOnSunday = true), ok)
        val mass = compose.onNodeWithTag("daily_missal_screen")
        await { runCatching { mass.performScrollToNode(hasTestTag("mass_conflict")) }.isSuccess }
        captureTransfer(AppLanguage.ES)
        mass.performScrollToNode(hasTestTag("mass_source_note"))
        compose.onNodeWithText("Selecciones bíblicas incluidas", substring = true).assertIsDisplayed()
        mass.performScrollToNode(hasTestTag("missal_open_vatican"))
        compose.onNodeWithTag("missal_open_vatican").assertIsDisplayed()
    }

    private val alternate: MassApiLoader = { _, day ->
        ApiMassReadings(MassReadingsProvider.LECTURAS_DEL_DIA, "Misa de prueba", "https://lecturasdeldia.org/", listOf(
            MassSection("Primera lectura", "Hch 1, 1-11", "Primera lectura de prueba"),
            MassSection("Salmo responsorial", "Sal 46, 2-3", "Salmo de prueba"),
            MassSection("Segunda lectura", "Ef 1, 17-23", "Segunda lectura de prueba"),
            MassSection("Evangelio", "Mt 28, 16-20", "Evangelio de prueba")
        ), isoDate = day)
    }

    @Test fun firstSourceFailsAndAlternativeShowsItsOwnCalendar() {
        launch(CalendarRules(ascensionOnSunday = true), { _, _ -> ReadingsResult.Failure("test offline") }, alternate)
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

    @Test fun mixedShowsVaticanReadingsThePopeAndTheApiPsalm() {
        launch(CalendarRules(), ok, api = { _, day -> ApiMassReadings(MassReadingsProvider.LECTURAS_DEL_DIA, "Misa de prueba",
            "https://lecturasdeldia.org/", listOf(MassSection("Primera lectura", "Hch 1, 12-14", "Texto API"),
                MassSection("Salmo responsorial", "Sal 26, 1. 4", "Salmo de prueba"),
                MassSection("Evangelio", "Jn 17, 1-11a", "Evangelio API")), isoDate = day) })
        val mass = compose.onNodeWithTag("daily_missal_screen")
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        compose.onNodeWithTag("mass_source_selector").performClick()
        compose.onNodeWithTag("mass_source_mixed").performClick()
        await { runCatching { mass.performScrollToNode(androidx.compose.ui.test.hasText("Salmo de prueba", substring = true)) }.isSuccess }
        assertTrue(compose.onAllNodesWithTag("mass_mixed_no_psalm").fetchSemanticsNodes().isEmpty())
        mass.performScrollToNode(hasTestTag("mass_pope_words"))
        compose.onNodeWithText("Comentario de prueba", substring = true).assertExists()
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        compose.onNodeWithTag("mass_source_selector").assertTextContains("Mixta", substring = true)
        compose.captureVida("mixta")
        mass.performScrollToNode(hasTestTag("mass_translation_note"))
        compose.captureVida("mixta_fuentes")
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
        val mass = compose.onNodeWithTag("daily_missal_screen")
        await { runCatching { mass.performScrollToNode(androidx.compose.ui.test.hasText("Hch 1,12-14", substring = true)) }.isSuccess }
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        assertTrue(compose.onAllNodesWithTag("mass_local_note").fetchSemanticsNodes().isEmpty())
    }

    private fun verifyJumpSelection(scale: Float) {
        launch(CalendarRules(ascensionOnSunday = true), { _, _ -> ReadingsResult.Failure("fixture: Vatican unavailable") }, alternate, scale)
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
