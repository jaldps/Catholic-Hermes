package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.SeasonalMarianPrayer
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.MainApp
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.RobolectricTestRunner
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.TimeZone

/**
 * «Oración del momento» in the whole app: each row lands on its prayer (the Angelus reader, the morning
 * ritual in Orar › Mañana, the traditional night ritual in Orar › Noche), also on a second tap, and the
 * morning ritual opened today moves the next Angelus up. The hour is set through the default time zone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class HomePrayerMomentNavigationTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val previousZone = TimeZone.getDefault()
    private var database: SanctaFidesDatabase? = null
    private var narration: LiturgicalTtsManager? = null
    private var contentRepository: CatholicDataRepository? = null
    private val context get() = ApplicationProvider.getApplicationContext<Application>()

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        narration?.release()
        contentRepository?.close()
        database?.close()
        TimeZone.setDefault(previousZone)
    }

    /** A fixed-offset zone whose local hour is [hour] now (offsets −12…+14 cover every hour). */
    private fun atLocalHour(hour: Int) {
        val utcHour = Instant.now().atZone(ZoneOffset.UTC).hour
        var offset = Math.floorMod(hour - utcHour, 24)
        if (offset > 14) offset -= 24
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneOffset.ofHours(offset)))
    }

    private fun start(hour: Int) {
        atLocalHour(hour)
        context.getSharedPreferences("morning_ritual", Application.MODE_PRIVATE).edit().clear().commit()
        val repository = CatholicDataRepository(context).apply { setLanguage(AppLanguage.ES) }.also { contentRepository = it }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java)
            .allowMainThreadQueries().build().also { database = it }
        val tts = LiturgicalTtsManager(context).also { narration = it; it.useInlineAudio(java.io.File(context.cacheDir, "moment-audio")) }
        val preferences = UserPreferences(
            language = AppLanguage.ES, designLanguage = DesignLanguage.CATHOLIC1.id,
            themePreset = UserPreferences.DEFAULT_THEME_PRESET, darkModeSetting = "LIGHT",
            fontFamilyChoice = UserPreferences.DEFAULT_FONT_FAMILY, fontSizeScale = 1f,
            audioNarrationSpeed = 1f, activeBibleTranslationId = "bundled",
            isFullCccDownloaded = false, hasChosenLanguage = true, reduceMotion = true
        )
        compose.setContent {
            SanctaFidesTheme(designLanguage = DesignLanguage.CATHOLIC1.id, darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    MainApp(repository, db.dao(), tts, UserPreferencesStore(context), preferences)
                }
            }
        }
        compose.waitForIdle()
    }

    private fun tapHomeRow(tag: String) {
        compose.onNodeWithTag("home_screen").performScrollToNode(hasTestTag(tag))
        compose.onNodeWithTag(tag).assertIsDisplayed().performClick()
        compose.waitForIdle()
    }

    /** The row's title and caption live in its children. */
    private fun rowSays(tag: String, text: String) {
        compose.onNode(hasTestTag(tag) and hasAnyDescendant(hasText(text, substring = true))).assertExists()
    }

    private fun back() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    @Test fun nearbyParishesInChurchTodayOpensTheExistingFinder() {
        start(13)
        tapHomeRow("home_nearby_parishes")
        compose.onNodeWithTag("parish_finder_screen").assertIsDisplayed()
        back()
        compose.onNodeWithTag("home_screen").assertExists()
    }

    @Test fun angelusRowOpensTheSeasonalPrayerReaderEveryTime() {
        start(13)
        val today = LocalDate.now()
        val id = SeasonalMarianPrayer.forDate(CalendarDate(today.year, today.monthValue, today.dayOfMonth)).id
        rowSays("home_angelus_tile", "Ahora")
        rowSays("home_chaplet_tile", "Después")
        tapHomeRow("home_angelus_tile")
        compose.onNodeWithTag("prayer_detail_$id").assertIsDisplayed()
        // Back to the list, Home again, the same row: the reader opens again, never the list.
        back()
        compose.onNodeWithTag("nav_home").performClick()
        compose.waitForIdle()
        tapHomeRow("home_angelus_tile")
        compose.onNodeWithTag("prayer_detail_$id").assertIsDisplayed()
    }

    @Test fun nightRowOpensTheTraditionalNightRitual() {
        start(21)
        rowSays("home_night_prayers_tile", "Ritual de la noche")
        rowSays("home_morning_prayers_tile", "Después")
        tapHomeRow("home_night_prayers_tile")
        compose.onNodeWithTag("prayers_segment_night").assertIsSelected()
        compose.onNodeWithTag("night_traditional_reader").assertIsDisplayed()
        compose.onNodeWithTag("night_office_traditional").assertIsSelected()
    }

    @Test fun openingTheMorningRitualMovesTheNextAngelusUp() {
        start(8)
        rowSays("home_angelus_tile", "Ahora")
        rowSays("home_morning_prayers_tile", "Pendiente hoy")
        compose.onNode(hasTestTag("home_morning_prayers_tile") and hasAnyDescendant(hasText("04:00", substring = true))).assertDoesNotExist()
        tapHomeRow("home_morning_prayers_tile")
        compose.onNodeWithTag("prayers_segment_morning").assertIsSelected()
        compose.onNodeWithTag("morning_ritual").assertIsDisplayed()
        compose.onNodeWithTag("morning_ritual_1").assertIsDisplayed()
        compose.onNodeWithTag("prayers_morning").performScrollToNode(hasTestTag("morning_segment_laudes"))
        // The row can stop behind the dock; one more swipe lifts it clear, as a finger would.
        compose.onNodeWithTag("prayers_morning").performTouchInput { swipeUp() }
        compose.onNodeWithTag("morning_segment_laudes").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("prayer_detail_laudes").assertIsDisplayed()
        back()
        compose.onNodeWithTag("prayers_segment_morning").assertIsSelected()
        assertTrue(compose.runOnIdle {
            context.getSharedPreferences("morning_ritual", Application.MODE_PRIVATE).getString("opened_on", null) == LocalDate.now().toString()
        })
        compose.onNodeWithTag("nav_home").performClick()
        compose.waitForIdle()
        rowSays("home_angelus_tile", "Ahora")
        rowSays("home_angelus_tile_next", "Después · 12:00")
    }
}
