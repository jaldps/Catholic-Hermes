package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.FaithPathsEntry
import com.example.ui.screens.PrayerGuideEntries
import com.example.ui.screens.WeeklyMercy
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class PrayerAndFormationCaptureTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun hoursAndPrayerSituations() {
        var url = ""
        var prayer = ""
        val repo = CatholicDataRepository(compose.activity.applicationContext)
        val handler = object : UriHandler {
            override fun openUri(uri: String) { url = uri }
        }
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalUriHandler provides handler) {
                    PrayerGuideEntries(repo, AppLanguage.ES) { prayer = it }
                }
            }
        }
        compose.onNodeWithTag("prayer_hours_entry").performClick()
        compose.onNodeWithTag("prayer_hour_lauds").assertIsDisplayed()
        compose.onNodeWithTag("prayer_hour_vespers").assertIsDisplayed()
        compose.onNodeWithTag("prayer_hour_compline").performClick()
        assertTrue(url.startsWith("https://www.ibreviary.com/m2/breviario.php?lang=es&s=compieta&date="))
        capture("horas")
        compose.onNodeWithTag("sheet_scrim").performTouchInput { click(Offset(20f, 20f)) }
        compose.onNodeWithTag("prayer_situations_entry").performClick()
        capture("situaciones")
        compose.onNodeWithTag("prayer_situation_thanks").performClick()
        assertEquals("magnificat", prayer)
    }

    @Test fun weeklyMercyAndStudyAtLargeText() {
        var paragraph: Int? = null
        val repo = CatholicDataRepository(compose.activity.applicationContext)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "DARK", fontScale = 1.3f, reduceMotion = true) {
                Column {
                    WeeklyMercy(AppLanguage.ES, LocalDate.of(2026, 12, 3), onOpenCatechism = { paragraph = it })
                    FaithPathsEntry(repo, AppLanguage.ES, onOpenCatechism = {}, onOpenLesson = {}, onOpenTool = {})
                }
            }
        }
        compose.onNodeWithTag("home_weekly_mercy").performClick()
        compose.onNode(hasText("Visitar a los enfermos") and hasAnyAncestor(hasTestTag("weekly_mercy_sheet")))
            .assertIsDisplayed()
        capture("misericordia")
        compose.onNodeWithText("2447", substring = true).performClick()
        assertEquals(2447, paragraph)
        compose.onNodeWithTag("study_faith_paths").performClick()
        capture("itinerarios")
        compose.onNodeWithTag("faith_pillar_life").performClick()
        compose.onNodeWithTag("faith_topic_conscience").performClick()
        compose.onNodeWithText("Conciencia, dudas y escrúpulos").assertIsDisplayed()
        capture("conciencia")
    }

    private fun capture(name: String) {
        val directory = System.getenv("CATHOLIC_FORMATION_CAPTURES") ?: return
        compose.runOnIdle {
            val view = checkNotNull(ShadowDialog.getLatestDialog()?.window).decorView
            val image = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(image))
            File(directory, "$name.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
            image.recycle()
        }
    }
}
