package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.news.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.models.AppLanguage
import com.example.data.news.MassReadingOrigin
import com.example.data.news.MassReadingPreference
import com.example.data.news.MassSection
import com.example.data.news.MassSelectionKey
import com.example.data.news.ResolvedGospel
import com.example.data.news.resolveMass
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.PrayerGuideEntries
import com.example.ui.screens.StableGospelReference
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A03 on a narrow phone: «Rezar con el Evangelio» never attributes a sample passage to a date, and «Acompañar una
 * necesidad» reaches a prayer or its place in two decisions from «¿Qué puedo rezar hoy?».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class PrayerAccompanimentUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repository: CatholicDataRepository? = null
    private val opened = mutableListOf<String>()
    private var language by mutableStateOf(AppLanguage.ES)

    @After fun close() { repository?.close() }

    private fun show(
        loader: ReadingsLoader = { _, _ -> ReadingsResult.Failure("offline") },
        api: MassApiLoader = { _, _ -> null }
    ): CatholicDataRepository {
        val repo = CatholicDataRepository(compose.activity.applicationContext, dateProvider = { CalendarDate(2026, 10, 12) }).also { repository = it }
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", fontScale = 1.3f, reduceMotion = true) {
                CompositionLocalProvider(LocalReadingsLoader provides loader, LocalMassApiLoader provides api) {
                    PrayerGuideEntries(
                        repo, language,
                        onOpenOccasion = { opened += "occasion:$it" },
                        onOpenConfession = { opened += "confession" },
                        onOpenTemptationGuides = { opened += "temptations" },
                        onOpenNightRitual = { opened += "night_ritual" }
                    ) { opened += "prayer:$it" }
                }
            }
        }
        return repo
    }

    private fun SemanticsNodeInteraction.tap() {
        try { performScrollTo() } catch (_: AssertionError) { /* already in view, no scroll parent */ }
        performClick()
    }

    private fun tag(tag: String) = compose.onNodeWithTag(tag)

    private fun key(repo: CatholicDataRepository, lang: AppLanguage) = MassSelectionKey(
        repo.currentDate.value, repo.calendarRules.value, lang,
        repo.resolvedEditionId(repo.activeBibleEditionId.value, lang), MassReadingPreference.VATICAN
    )

    private fun awaitStablePassage() {
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText("Cargando lectura…").fetchSemanticsNodes().isEmpty() &&
                compose.onAllNodesWithText("Loading passage…").fetchSemanticsNodes().isEmpty()
        }
    }

    /** Opens the sheet; every count below starts here: two decisions at most to the prayer or its place. */
    private fun openSituations() = tag("prayer_situations_entry").tap()

    @Test fun eachNeedReachesItsPrayerOrPlaceInTwoDecisions() {
        show()
        val expected = mapOf(
            "sick" to listOf("prayer:salus_infirmorum_francis", "prayer:lourdes_jpii", "occasion:health"),
            "family" to listOf("prayer:grace_before_meals", "prayer:evening_prayer", "occasion:family"),
            "returning" to listOf("confession", "temptations", "occasion:forgiveness"),
            "difficult" to listOf("prayer:st_jude_thaddeus", "prayer:memorare", "occasion:difficult")
        )
        expected.forEach { (need, targets) ->
            listOf("prayer_need_main", "prayer_need_alternative", "prayer_need_all").zip(targets).forEach { (step, target) ->
                opened.clear()
                openSituations()
                tag("prayer_need_$need").tap()                 // decision 1
                tag("prayer_need_panel_$need").assertExists()
                tag(step).tap()                                // decision 2
                assertEquals("$need · $step", listOf(target), opened)
                assertTrue("the sheet closes", compose.onAllNodesWithTag("prayer_situations_sheet").fetchSemanticsNodes().isEmpty())
            }
        }
        opened.clear()
        openSituations()
        tag("prayer_need_family").tap()
        tag("prayer_need_night_ritual").tap()
        assertEquals(listOf("night_ritual"), opened)
    }

    @Test fun griefOpensTheDeadWithoutASecondRowAndNeverThePrayerForTheSick() {
        show()
        openSituations()
        assertTrue(compose.onAllNodesWithTag("prayer_need_dead").fetchSemanticsNodes().isEmpty())
        tag("prayer_situation_grief").tap()
        tag("prayer_need_panel_dead").assertExists()
        assertTrue(compose.onAllNodesWithTag("prayer_need_guidance").fetchSemanticsNodes().isEmpty())
        tag("prayer_need_main").tap()
        assertEquals(listOf("prayer:eternal_rest"), opened)
        opened.clear()
        openSituations()
        tag("prayer_situation_grief").tap()
        tag("prayer_need_alternative").tap()
        assertEquals(listOf("prayer:prayer_for_the_dead"), opened)
        // The four entries keep their places.
        opened.clear()
        openSituations()
        tag("prayer_situation_short").tap()
        assertEquals(listOf("prayer:our_father"), opened)
    }

    @Test fun guidanceIsSeparateAndTheListGoesBackWithoutKeepingTheSituation() {
        show()
        openSituations()
        tag("prayer_need_sick").tap()
        tag("prayer_need_guidance").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Orientación").assertExists()
        compose.onNodeWithText("Ver otras formas de rezar").tap()
        tag("prayer_need_sick").assertExists()
        tag("prayer_need_difficult").tap()
        tag("prayer_need_guidance").assertExists()
        assertTrue(opened.isEmpty())
    }

    @Test fun aConfirmedGospelShowsItsCitationDateAndSourceAndTheStablePassageStaysAtHand() {
        val repo = show()
        repo.massGospels.publish(ResolvedGospel(key(repo, AppLanguage.ES), "Lc 1,39-45", "TEXTO DEL DÍA", "Santo Evangelio", MassReadingOrigin.VATICAN))
        openSituations()
        tag("prayer_situation_gospel").tap()
        tag("prayer_gospel_today").assertExists()
        compose.onNodeWithText("Lc 1,39-45").assertExists()
        compose.onNodeWithText("TEXTO DEL DÍA").assertExists()
        tag("prayer_gospel_origin").assertExists()
        compose.onNodeWithText("Origen: Vatican News").assertExists()
        assertTrue(compose.onAllNodesWithTag("prayer_gospel_stable").fetchSemanticsNodes().isEmpty())
        tag("prayer_gospel_use_stable").tap()
        tag("prayer_gospel_stable").assertExists()
        tag("prayer_gospel_stable_label").assertExists()
        awaitStablePassage()
        assertTrue(compose.onAllNodesWithText("TEXTO DEL DÍA").fetchSemanticsNodes().isEmpty())
        tag("prayer_gospel_use_today").tap()
        compose.onNodeWithText("TEXTO DEL DÍA").assertExists()
    }

    @Test fun changingTheLanguageWithThePassageOpenNeverShowsTheOtherLanguagesGospel() {
        val repo = show()
        repo.massGospels.publish(ResolvedGospel(key(repo, AppLanguage.ES), "Lc 1,39-45", "TEXTO DEL DÍA", "Santo Evangelio", MassReadingOrigin.VATICAN))
        openSituations()
        tag("prayer_situation_gospel").tap()
        compose.onNodeWithText("TEXTO DEL DÍA").assertExists()
        language = AppLanguage.EN
        compose.waitForIdle()
        // The sheet stays open on the guide, now in English, with the stable passage clearly identified.
        compose.onNodeWithText("I want to pray with the Gospel").assertExists()
        assertTrue(compose.onAllNodesWithText("TEXTO DEL DÍA").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithText("Lc 1,39-45").fetchSemanticsNodes().isEmpty())
        tag("prayer_gospel_stable").assertExists()
        compose.onNodeWithText("A stable passage for any day. It is not today’s Gospel.").assertExists()
        awaitStablePassage()
        compose.onNodeWithText(repo.studyScriptureLabel(StableGospelReference, AppLanguage.EN)).assertExists()
        // Back in Spanish the confirmed Gospel of that key is offered again.
        language = AppLanguage.ES
        compose.waitForIdle()
        compose.onNodeWithText("TEXTO DEL DÍA").assertExists()
    }

    @Test fun aNetworkErrorLeavesTheStablePassageAndALocalPrayerUsable() {
        val repo = show()
        val key = key(repo, AppLanguage.ES)
        // As when Vatican News and the API fail: only the bundled selection, published without any comparison.
        val included = listOf(MassSection("Santo Evangelio", "Mt 1,18-24", "EVANGELIO INCLUIDO"))
        repo.massGospels.publish(resolveMass(key, null, null, included, calendarMatches = true).gospel
            ?: ResolvedGospel(key, "Mt 1,18-24", "EVANGELIO INCLUIDO", "Santo Evangelio", MassReadingOrigin.INCLUDED))
        openSituations()
        tag("prayer_situation_gospel").tap()
        tag("prayer_gospel_stable").assertExists()
        assertTrue(compose.onAllNodesWithTag("prayer_gospel_today").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithText("EVANGELIO INCLUIDO").fetchSemanticsNodes().isEmpty())
        awaitStablePassage()
        assertTrue("the stable passage is local", compose.onAllNodesWithText("Reintentar la lectura").fetchSemanticsNodes().isEmpty())
        assertFalse(repo.studyScripturePassage(StableGospelReference, AppLanguage.ES).isNullOrBlank())
        compose.onNodeWithText("Ver otras formas de rezar").tap()
        tag("prayer_need_difficult").tap()
        tag("prayer_need_alternative").tap()
        assertEquals(listOf("prayer:memorare"), opened)
        assertTrue(repo.vaticanPrayers.first { it.id == "memorare" }.leaderText.es.isNotBlank())
    }

    @Test fun coldStartDoesNotNeedMassAndALateResultNeverReplacesTheChosenPassage() {
        val ready = kotlinx.coroutines.CompletableDeferred<Unit>()
        val rows = listOf(MassSection("Primera lectura", "Hch 1,1-11", "A"), MassSection("Evangelio", "Jn 1,1-8", "GOSPEL"))
        var calls = 0
        val repo = show({ lang, date ->
            calls++
            ready.await()
            ReadingsResult.Success(VaticanDailyReadings("", "", "", rows, isoDate = date, language = lang))
        }, { _, date -> ApiMassReadings(MassReadingsProvider.LECTURAS_DEL_DIA, "", "", rows, isoDate = date) })
        openSituations()
        assertEquals(0, calls)
        tag("prayer_situation_gospel").tap()
        tag("prayer_gospel_loading").assertExists()
        tag("prayer_gospel_use_stable").tap()
        ready.complete(Unit)
        compose.waitUntil(5000) { compose.onAllNodesWithTag("prayer_gospel_use_today").fetchSemanticsNodes().isNotEmpty() }
        tag("prayer_gospel_stable").assertExists()
        tag("prayer_gospel_use_today").tap()
        compose.onNodeWithText("GOSPEL").assertExists()
        assertEquals(1, calls)
        assertEquals("GOSPEL", repo.massGospels.read(key(repo, AppLanguage.ES))?.text)
    }

    @Test fun aColdStartShowsTheWeekdayGospelAutomaticallyAndReusesIt() {
        var requests = 0
        val rows = listOf(MassSection("Primera lectura", "Hch 1,1-11", "A"), MassSection("Evangelio", "Jn 1,1-8", "GOSPEL"))
        show({ lang, date ->
            requests++
            ReadingsResult.Success(VaticanDailyReadings("", "", "", rows, isoDate = date, language = lang))
        }, { _, date ->
            requests++
            ApiMassReadings(MassReadingsProvider.LECTURAS_DEL_DIA, "", "", rows, isoDate = date)
        })
        openSituations()
        repeat(2) {
            tag("prayer_situation_gospel").tap()
            tag("prayer_gospel_today").assertExists()
            compose.onNodeWithText("GOSPEL").assertExists()
            compose.onNodeWithText("Ver otras formas de rezar").tap()
        }
        assertEquals(2, requests)
    }
}
