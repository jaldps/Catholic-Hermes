package com.example

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.location.ParishDirectory
import com.example.data.models.AppLanguage
import com.example.ui.screens.LocalLifecycleClockNowForTests
import com.example.ui.screens.LocalParishDirectory
import com.example.ui.screens.ParishFinderContent
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.ZonedDateTime
import java.io.File
import android.graphics.Bitmap

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class ParishDirectoryUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun launch(respond: (String) -> String?, fontScale: Float = 1f) {
        Settings.System.putString(compose.activity.contentResolver, Settings.System.TIME_12_24, "24")
        val directory = ParishDirectory(ParishDirectoryFixture.client(respond))
        compose.setContent {
            SanctaFidesTheme(designLanguage = "LUMEN", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = fontScale) {
                CompositionLocalProvider(
                    LocalInspectionMode provides true,
                    LocalLifecycleClockNowForTests provides ZonedDateTime.parse("2026-12-10T01:00:00Z"),
                    LocalParishDirectory provides directory
                ) {
                    ParishFinderContent(AppLanguage.ES)
                }
            }
        }
    }

    private val screen get() = compose.onNodeWithTag("parish_finder_screen")
    private fun awaitKey(key: String) {
        compose.waitUntil(15_000) {
            compose.runOnUiThread { Snapshot.sendApplyNotifications() }
            runCatching { screen.performScrollToKey(key) }.isSuccess
        }
    }

    @Test fun citySearchAndMassTodayDisplayNativeResultsWithoutOpeningBrowser() {
        launch({ host -> when (host) {
            "geocoding-api.open-meteo.com" -> ParishDirectoryFixture.cities
            "ember-mass-times.dpgu.workers.dev" -> ParishDirectoryFixture.ember
            else -> null
        } })
        screen.performScrollToKey("parish_search")
        compose.onNodeWithTag("parish_place_field").performTextInput("Canoas")
        compose.onNodeWithTag("parish_search_button").performClick()
        awaitKey("choose_city")
        screen.performScrollToKey("-29.92,-51.18,Canoas, Rio Grande do Sul, Brasil")
        compose.onNodeWithTag("parish_city_0").assertIsDisplayed().performClick()
        awaitKey("results_header")
        screen.performScrollToKey("parish_filters")
        compose.onNodeWithTag("parish_filter_mass").performClick()
        awaitKey("availability_USUAL_TODAY")
        compose.onNodeWithText("Horario habitual hoy").assertIsDisplayed()
        screen.performScrollToKey("ember_fixture-one")
        compose.onNodeWithText("Parroquia de prueba").assertIsDisplayed()
        compose.onNodeWithText("18:30").assertIsDisplayed()
        compose.onNodeWithText("Celebración de la Palabra (no Misa)", substring = true).assertIsDisplayed()
        compose.onNodeWithText("07:00").assertDoesNotExist()
        assertNull(shadowOf(compose.activity).nextStartedActivity)
        val file = File("build/screenshots/parish-native/mass-results.png")
        file.parentFile?.mkdirs()
        file.outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun networkFailureLeavesAnInAppMessageAndRetry() {
        launch({ null }, fontScale = 1.3f)
        screen.performScrollToKey("parish_search")
        compose.onNodeWithTag("parish_place_field").performTextInput("Madrid")
        compose.onNodeWithTag("parish_search_button").performClick()
        awaitKey("city_error")
        compose.onNodeWithTag("parish_city_error").assertIsDisplayed()
        assertNull(shadowOf(compose.activity).nextStartedActivity)
        screen.performScrollToKey("parish_search")
        compose.onNodeWithTag("parish_search_button").assertIsEnabled()
    }
}
