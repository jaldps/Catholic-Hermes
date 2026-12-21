package com.example

import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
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
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.news.LocalReadingsLoader
import com.example.data.news.MassSection
import com.example.data.news.ReadingsLoader
import com.example.data.news.ReadingsResult
import com.example.data.news.VaticanDailyReadings
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.OnboardingCatalog
import com.example.ui.MainApp
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The welcome profile personalizes Home («Para ti hoy») and can be changed again from Settings → «Tu camino». */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class WelcomePersonalizationTest(private val identity: DesignLanguage, private val mode: String) {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var database: SanctaFidesDatabase? = null
    private var narration: LiturgicalTtsManager? = null
    private var contentRepository: CatholicDataRepository? = null
    private val context get() = ApplicationProvider.getApplicationContext<Application>()
    private val profiles = requireNotNull(OnboardingCatalog { javaClass.classLoader!!.getResourceAsStream(OnboardingCatalog.FILE)!! }.load())

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        narration?.release(); contentRepository?.close(); database?.close()
    }

    private fun journeyPrefs() = context.getSharedPreferences("beginner_journey", 0)

    // The day's Mass as a fixture: «Evangelio de hoy» is then deterministic and never waits for the network.
    private fun long(name: String) = "Texto de prueba de $name. ".repeat(120)
    private val readings: ReadingsLoader = { _, _ ->
        ReadingsResult.Success(VaticanDailyReadings("Misa de prueba", "", "https://www.vaticannews.va/es/evangelio-de-hoy.html", listOf(
            MassSection("Primera lectura", "Hch 1, 1-11", long("la primera lectura")),
            MassSection("Salmo responsorial", "Sal 46, 2-3", long("el salmo")),
            MassSection("Segunda lectura", "Ef 1, 17-23", long("la segunda lectura")),
            MassSection("Evangelio", "Mt 28, 16-20", long("el Evangelio"))
        )))
    }

    /** [welcomedAs] is written with the keys an older version stored (welcomed, profile, minutes) and nothing else. */
    private fun start(welcomedAs: Pair<Int, Int>? = null, firstStepsCompleted: Boolean = false) {
        check(journeyPrefs().edit().clear().commit())
        welcomedAs?.let { (profile, minutes) -> check(journeyPrefs().edit().putBoolean("welcomed", true).putInt("profile", profile).putInt("minutes", minutes).commit()) }
        if (firstStepsCompleted) check(journeyPrefs().edit().putBoolean("completed", true).commit())
        val repository = CatholicDataRepository(context).apply { setLanguage(AppLanguage.ES) }.also { contentRepository = it }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { database = it }
        val tts = LiturgicalTtsManager(context).also { narration = it }
        val preferences = UserPreferences(
            language = AppLanguage.ES, designLanguage = identity.id, themePreset = UserPreferences.DEFAULT_THEME_PRESET, darkModeSetting = mode,
            fontFamilyChoice = UserPreferences.DEFAULT_FONT_FAMILY, fontSizeScale = 1f, audioNarrationSpeed = 1f, activeBibleTranslationId = "bundled",
            isFullCccDownloaded = false, hasChosenLanguage = true, reduceMotion = true
        )
        val store = UserPreferencesStore(context)
        compose.setContent {
            SanctaFidesTheme(designLanguage = identity.id, darkModeSetting = mode, reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalReadingsLoader provides readings) { MainApp(repository, db.dao(), tts, store, preferences) }
            }
        }
    }

    private fun waitForTag(tag: String) = compose.waitUntil(20_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }

    private fun scrollHomeTo(tag: String) {
        compose.waitUntil(20_000) { runCatching { compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag(tag)) }.isSuccess }
    }

    private fun top(tag: String) = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot().top

    @Test fun welcomeReturningTenMinutesFillsForYouInOrderAndATapNavigates() {
        start()
        compose.onAllNodesWithTag("home_for_you").assertCountEquals(0)
        compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("today_more_toggle"))
        compose.onNodeWithTag("today_more_toggle").performClick()
        compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("welcome_personalize"))
        compose.onNodeWithTag("welcome_personalize").performClick()
        waitForTag("welcome_dialog")
        // The profile line appears once a profile is picked, and it is the reviewed text of that profile.
        compose.onAllNodesWithTag("welcome_profile_line").assertCountEquals(0)
        compose.onNodeWithTag("welcome_profile_1").performClick().assertIsSelected()
        waitForTag("welcome_profile_line")
        compose.onNodeWithTag("welcome_profile_line").assertTextEquals(profiles.single { it.index == 1 }.welcome.es)
        compose.onNodeWithTag("welcome_profile_2").performClick()
        compose.onNodeWithTag("welcome_profile_line").assertTextEquals(profiles.single { it.index == 2 }.welcome.es)
        compose.onNodeWithTag("welcome_profile_1").performClick()
        compose.onNodeWithTag("welcome_minutes_10").performClick()
        compose.onNodeWithTag("welcome_language").assertExists()
        compose.onNodeWithTag("welcome_begin").performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("welcome_dialog").fetchSemanticsNodes().isEmpty() }
        assertEquals(1, journeyPrefs().getInt("profile", -1)); assertEquals(10, journeyPrefs().getInt("minutes", -1))

        scrollHomeTo("for_you_all")
        compose.onNodeWithTag("home_for_you").assertIsDisplayed()
        // Ten minutes first, then the five-minute ones; the pointer to Home itself and the shortest two stay out of the three.
        val order = listOf("returning_saint", "returning_confession", "returning_rosary")
        val tops = order.map { top("for_you_$it") }
        assertEquals(tops.sorted(), tops)
        assertTrue(top("for_you_all") > tops.last())
        val saint = profiles.single { it.index == 1 }.suggestions.single { it.id == "returning_saint" }
        compose.onNode(hasText(saint.title.es) and hasAnyAncestor(hasTestTag("for_you_returning_saint")), useUnmergedTree = true).assertExists()
        compose.onNode(hasText(saint.why.es) and hasAnyAncestor(hasTestTag("for_you_returning_saint")), useUnmergedTree = true).assertExists()
        listOf("returning_home", "returning_gospel", "returning_our_father").forEach { compose.onAllNodesWithTag("for_you_$it").assertCountEquals(0) }

        compose.onNodeWithTag("for_you_returning_confession").performClick()
        waitForTag("confession_screen")
        compose.onNodeWithTag("confession_screen").assertIsDisplayed()
    }

    @Test fun settingsChangesTheProfileHomeUpdatesAndSeeAllOpensTheWholeList() {
        start(welcomedAs = 1 to 10)
        scrollHomeTo("for_you_returning_saint")
        compose.onNodeWithTag("for_you_returning_saint").assertIsDisplayed()

        compose.onNodeWithTag("nav_more").performClick()
        compose.onNodeWithTag("more_screen").performScrollToNode(hasTestTag("settings_welcome_profile"))
        compose.onNode(hasText("Regresando") and hasAnyAncestor(hasTestTag("settings_welcome_profile")), useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("settings_welcome_profile").performScrollTo()
        // A minimal scroll can leave the row on the bottom edge, under the floating dock of the glass
        // identities; nudge the list so the row clears it (if the list cannot move, the row is genuinely
        // covered and the tap below fails, as it should).
        val clearance = with(compose.density) { 160.dp.toPx() }
        compose.onNodeWithTag("more_screen").performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, clearance) }
        compose.onNodeWithTag("settings_welcome_profile").performClick()
        waitForTag("welcome_profile_sheet")
        compose.onNodeWithTag("welcome_profile_1").assertIsSelected()
        compose.onNodeWithTag("welcome_minutes_10").assertExists()
        compose.onNodeWithTag("welcome_profile_2").performClick().assertIsSelected()
        compose.onNodeWithTag("welcome_minutes_5").performClick()
        compose.onNodeWithTag("welcome_profile_line").assertTextEquals(profiles.single { it.index == 2 }.welcome.es)
        // Saved at once, before the sheet closes.
        assertEquals(2, journeyPrefs().getInt("profile", -1)); assertEquals(5, journeyPrefs().getInt("minutes", -1))
        compose.onNodeWithTag("welcome_profile_done").performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("welcome_profile_sheet").fetchSemanticsNodes().isEmpty() }
        compose.onNode(hasText("Practicando") and hasAnyAncestor(hasTestTag("settings_welcome_profile")), useUnmergedTree = true).assertExists()

        compose.onNodeWithTag("nav_home").performClick()
        scrollHomeTo("for_you_all")
        // Practicing with five minutes: the three five-minute suggestions lead.
        val tops = listOf("practicing_rosary", "practicing_catechism", "practicing_habits").map { top("for_you_$it") }
        assertEquals(tops.sorted(), tops)
        listOf("returning_saint", "practicing_gospel", "practicing_saints").forEach { compose.onAllNodesWithTag("for_you_$it").assertCountEquals(0) }

        compose.onNodeWithTag("for_you_all").performClick()
        waitForTag("for_you_sheet")
        val practicing = profiles.single { it.index == 2 }
        practicing.suggestions.forEach { compose.onNodeWithTag("for_you_sheet_${it.id}").assertExists() }
        // The returning profile's own suggestions, the Our Father among them, are gone with it.
        listOf("returning_our_father", "returning_gospel", "exploring_our_father").forEach { compose.onAllNodesWithTag("for_you_sheet_$it").assertCountEquals(0) }
        // «Vida espiritual» is a section of «Mi camino» now.
        compose.onNodeWithTag("for_you_sheet_practicing_spiritual").performScrollTo().performClick()
        waitForTag("spiritual_confession_entry")
        compose.onAllNodesWithTag("for_you_sheet").assertCountEquals(0)
    }

    private fun back() = compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    @Test fun theDailyGospelSuggestionOpensTheDailyLiturgy() {
        start(welcomedAs = 2 to 2)
        scrollHomeTo("for_you_practicing_gospel")
        compose.onNodeWithTag("for_you_practicing_gospel").performClick()
        waitForTag("daily_missal_screen")
        // A01: at the day's Gospel, not at the top of the Mass page; Back returns to Home.
        compose.waitUntil(20_000) { runCatching { compose.onNodeWithTag("missal_jump_picker").assertTextContains("Evangelio", substring = true) }.isSuccess }
        back()
        compose.waitUntil(20_000) { has("home_screen") && !has("daily_missal_screen") }
        // Nothing stays pending: «Leer» from the dock opens the Bible, not the Mass at its Gospel.
        compose.onNodeWithTag("nav_bible").performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("daily_missal_screen").assertCountEquals(0)
    }

    @Test fun theOurFatherSuggestionOpensThatPrayerBackReturnsHomeAndOrarOpensItsList() {
        start(welcomedAs = 1 to 2)
        scrollHomeTo("for_you_all")
        // Returning, two minutes: the Gospel and the Our Father lead, then the five-minute ones.
        val tops = listOf("returning_gospel", "returning_our_father", "returning_confession").map { top("for_you_$it") }
        assertEquals(tops.sorted(), tops)
        compose.onNodeWithTag("for_you_returning_our_father").performClick()
        waitForTag("prayer_detail_our_father")
        compose.onAllNodesWithTag("prayers_landing").assertCountEquals(0)
        back()
        compose.waitUntil(20_000) { has("home_screen") && !has("prayer_detail_our_father") }
        compose.onNodeWithTag("home_screen").assertIsDisplayed()
        // The link is not left pending: «Orar» from the dock opens its list, not the Our Father again.
        compose.onNodeWithTag("nav_prayers").performClick()
        waitForTag("prayers_landing")
        compose.onAllNodesWithTag("prayer_detail_our_father").assertCountEquals(0)
    }

    @Test fun anOldStoredChoiceWithFinishedFirstStepsKeepsItsSuggestionsAsRecommendationsNeverAsPending() {
        // Stored by an older version (welcomed, profile, minutes) and the first steps already finished.
        start(welcomedAs = 0 to 2, firstStepsCompleted = true)
        // Finished first steps: Home no longer invites to them (performScrollToNode searches the whole list).
        fun invitationIsGone() = assertTrue(runCatching { compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("today_begin")) }.isFailure)
        scrollHomeTo("for_you_all")
        invitationIsGone()
        scrollHomeTo("for_you_all")
        val ourFather = profiles.single { it.index == 0 }.suggestions.single { it.id == "exploring_our_father" }
        fun rowShowsOnlyItsRecommendation() {
            compose.onNode(hasText(ourFather.title.es) and hasAnyAncestor(hasTestTag("for_you_exploring_our_father")), useUnmergedTree = true).assertExists()
            compose.onNode(hasText(ourFather.why.es) and hasAnyAncestor(hasTestTag("for_you_exploring_our_father")), useUnmergedTree = true).assertExists()
            compose.onAllNodes(hasText("Pendiente", substring = true) and hasAnyAncestor(hasTestTag("home_for_you")), useUnmergedTree = true).assertCountEquals(0)
        }
        rowShowsOnlyItsRecommendation()
        compose.onNodeWithTag("for_you_exploring_our_father").performClick()
        waitForTag("prayer_detail_our_father")
        back()
        compose.waitUntil(20_000) { has("home_screen") && !has("prayer_detail_our_father") }
        scrollHomeTo("for_you_all")
        // Having prayed it changes neither the recommendation nor the stored choice.
        rowShowsOnlyItsRecommendation()
        invitationIsGone()
        assertEquals(0, journeyPrefs().getInt("profile", -1)); assertEquals(2, journeyPrefs().getInt("minutes", -1))
        assertTrue(journeyPrefs().getBoolean("completed", false))
    }

    @Test fun anUnwelcomedReaderSeesNoForYouAndSkipStillPersonalizesWithTheDefaults() {
        start()
        compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("today_more_toggle"))
        compose.onNodeWithTag("today_more_toggle").performClick()
        compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("welcome_skip"))
        compose.onNodeWithTag("welcome_skip").performClick()
        scrollHomeTo("for_you_all")
        // «Ahora no»: exploring, five minutes.
        compose.onNodeWithTag("for_you_exploring_rosary").assertExists()
        // The Our Father is in «Ver todo» and opens that prayer; Back returns to Home with the sheet closed.
        compose.onNodeWithTag("for_you_all").performClick()
        waitForTag("for_you_sheet")
        compose.onNodeWithTag("for_you_sheet_exploring_our_father").performScrollTo().performClick()
        waitForTag("prayer_detail_our_father")
        back()
        compose.waitUntil(20_000) { has("home_screen") && !has("prayer_detail_our_father") }
        compose.onAllNodesWithTag("for_you_sheet").assertCountEquals(0)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}-{1}")
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>(DesignLanguage.APPLE, "LIGHT"), arrayOf<Any>(DesignLanguage.SANCTUARY, "DARK"),
            arrayOf<Any>(DesignLanguage.GLASS, "LIGHT"), arrayOf<Any>(DesignLanguage.CLASSIC, "DARK"))
    }
}
