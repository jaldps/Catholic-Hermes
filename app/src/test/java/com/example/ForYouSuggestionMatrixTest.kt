package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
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
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A01's matrix: every suggestion of the three welcome profiles, tapped from Home's «Ver todo», lands where its text
 * promises, and one Back returns to Home. The Mass readings are a fixture, so «Evangelio de hoy» is deterministic.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class ForYouSuggestionMatrixTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var database: SanctaFidesDatabase? = null
    private var narration: LiturgicalTtsManager? = null
    private var contentRepository: CatholicDataRepository? = null
    private val context get() = ApplicationProvider.getApplicationContext<Application>()
    private val profiles = requireNotNull(OnboardingCatalog { javaClass.classLoader!!.getResourceAsStream(OnboardingCatalog.FILE)!! }.load())

    /** Where each suggestion lands (the tag of the page it opens); null stays on Home, which scrolls to its top. */
    private val landing = mapOf(
        "exploring_gospel" to "daily_missal_screen",
        "exploring_our_father" to "prayer_detail_our_father",
        "exploring_rosary" to "rosary_screen",
        "exploring_saint" to "saints_screen",
        "exploring_catechism" to "catechism_screen",
        "exploring_questions" to "doctrine_and_history_screen",
        "returning_gospel" to "daily_missal_screen",
        "returning_our_father" to "prayer_detail_our_father",
        "returning_confession" to "confession_screen",
        "returning_rosary" to "rosary_screen",
        "returning_home" to null,
        "returning_saint" to "saints_screen",
        "practicing_gospel" to "daily_missal_screen",
        "practicing_rosary" to "rosary_screen",
        "practicing_catechism" to "catechism_screen",
        "practicing_habits" to "habits_and_virtues_screen",
        "practicing_doctrine" to "doctrine_and_history_screen",
        "practicing_spiritual" to "spiritual_confession_entry",
        "practicing_saints" to "saints_screen"
    )

    private fun long(name: String) = "Texto de prueba de $name. ".repeat(120)
    private val readings: ReadingsLoader = { _, _ ->
        ReadingsResult.Success(VaticanDailyReadings("Misa de prueba", "", "https://www.vaticannews.va/es/evangelio-de-hoy.html", listOf(
            MassSection("Primera lectura", "Hch 1, 1-11", long("la primera lectura")),
            MassSection("Salmo responsorial", "Sal 46, 2-3", long("el salmo")),
            MassSection("Segunda lectura", "Ef 1, 17-23", long("la segunda lectura")),
            MassSection("Evangelio", "Mt 28, 16-20", long("el Evangelio"))
        )))
    }

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        narration?.release(); contentRepository?.close(); database?.close()
    }

    private fun journeyPrefs() = context.getSharedPreferences("beginner_journey", 0)

    private fun app(profile: Int, minutes: Int = 5): @Composable () -> Unit {
        check(journeyPrefs().edit().clear().putBoolean("welcomed", true).putInt("profile", profile).putInt("minutes", minutes).commit())
        val repository = CatholicDataRepository(context).apply { setLanguage(AppLanguage.ES) }.also { contentRepository = it }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { database = it }
        val tts = LiturgicalTtsManager(context).also { narration = it }
        val preferences = UserPreferences(
            language = AppLanguage.ES, designLanguage = "CATHOLIC1", themePreset = UserPreferences.DEFAULT_THEME_PRESET, darkModeSetting = "LIGHT",
            fontFamilyChoice = UserPreferences.DEFAULT_FONT_FAMILY, fontSizeScale = 1f, audioNarrationSpeed = 1f, activeBibleTranslationId = "bundled",
            isFullCccDownloaded = false, hasChosenLanguage = true, reduceMotion = true
        )
        val store = UserPreferencesStore(context)
        return {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalReadingsLoader provides readings) {
                    MainApp(repository, db.dao(), tts, store, preferences)
                }
            }
        }
    }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    private fun waitFor(c: () -> Boolean) = compose.waitUntil(20_000) { c() }
    private fun back() = compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }

    private fun openFromSeeAll(id: String) {
        waitFor { runCatching { compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("for_you_all")) }.isSuccess }
        compose.onNodeWithTag("for_you_all").performClick()
        waitFor { has("for_you_sheet") }
        compose.onNodeWithTag("for_you_sheet_$id").performScrollTo().performClick()
    }

    private fun assertLandsAndBackReturnsHome(id: String) {
        openFromSeeAll(id)
        val page = landing.getValue(id)
        waitFor { !has("for_you_sheet") }
        if (page == null) {
            // A pointer to Home itself: the sheet closes and Home is back at its top.
            waitFor { has("home_screen") }
            return
        }
        waitFor { has(page) }
        // «Evangelio de hoy» is the Gospel itself, not the top of the Mass page.
        if (page == "daily_missal_screen") waitFor {
            runCatching { compose.onNodeWithTag("missal_jump_picker").assertTextContains("Evangelio", substring = true) }.isSuccess
        }
        back()
        waitFor { has("home_screen") && !has(page) }
        compose.onNodeWithTag("home_screen").assertIsDisplayed()
    }

    private fun runProfile(index: Int) {
        compose.setContent(app(index))
        waitFor { has("home_for_you") || runCatching { compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("home_for_you")) }.isSuccess }
        profiles.single { it.index == index }.suggestions.forEach { assertLandsAndBackReturnsHome(it.id) }
    }

    @Test fun theMatrixNamesEverySuggestionOfTheCatalog() {
        assertEquals(profiles.flatMap { it.suggestions }.map { it.id }.toSet(), landing.keys)
    }

    @Test fun exploringEverySuggestionLandsWhereItSaysAndBackReturnsHome() = runProfile(0)

    @Test fun returningEverySuggestionLandsWhereItSaysAndBackReturnsHome() = runProfile(1)

    @Test fun practicingEverySuggestionLandsWhereItSaysAndBackReturnsHome() = runProfile(2)

    @Test fun rotatingNeverOpensTheSameGospelOrPrayerAgain() {
        val restorer = StateRestorationTester(compose)
        restorer.setContent(app(1, minutes = 2))
        // Returning, two minutes: Home lists the Gospel and the Our Father first.
        waitFor { runCatching { compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("for_you_returning_gospel")) }.isSuccess }
        compose.onNodeWithTag("for_you_returning_gospel").performClick()
        waitFor { runCatching { compose.onNodeWithTag("missal_jump_picker").assertTextContains("Evangelio", substring = true) }.isSuccess }
        // The reader goes back up to the first reading; a restore must not jump to the Gospel again.
        compose.onNodeWithTag("daily_missal_screen").performScrollToKey("lesson_0")
        compose.waitForIdle()
        compose.onNodeWithTag("missal_jump_picker").assertTextContains("1.ª lectura", substring = true)
        restorer.emulateSavedInstanceStateRestore()
        waitFor { has("missal_jump_picker") }
        compose.waitForIdle()
        compose.onNodeWithTag("missal_jump_picker").assertTextContains("1.ª lectura", substring = true)
        back()
        waitFor { has("home_screen") && !has("daily_missal_screen") }

        waitFor { runCatching { compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag("for_you_returning_our_father")) }.isSuccess }
        compose.onNodeWithTag("for_you_returning_our_father").performClick()
        waitFor { has("prayer_detail_our_father") }
        restorer.emulateSavedInstanceStateRestore()
        waitFor { has("prayer_detail_our_father") }
        // One Back still leaves to Home: the prayer was not opened a second time over itself.
        back()
        waitFor { has("home_screen") && !has("prayer_detail_our_father") }
        restorer.emulateSavedInstanceStateRestore()
        waitFor { has("home_screen") }
        compose.waitForIdle()
        compose.onAllNodesWithTag("prayer_detail_our_father").assertCountEquals(0)
    }
}
