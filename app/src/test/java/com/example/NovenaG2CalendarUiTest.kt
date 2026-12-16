package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.reminders.NovenaState
import com.example.ui.screens.ActiveNovena
import com.example.ui.screens.LocalLifecycleClockNowForTests
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.SanctaFidesTheme
import java.io.File
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaG2CalendarUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun datesAreNotPrayerCompletionsAndDayNineRemainsActive() {
        val start = ZonedDateTime.parse("2026-12-01T12:00:00Z")
        val now = mutableStateOf(start.minusDays(1))
        val n = NovenaState("San Judas", start.toLocalDate().toEpochDay())
        var finishCalls = 0
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                CompositionLocalProvider(LocalLifecycleClockNowForTests provides now.value) {
                    Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                        ActiveNovena(n, AppLanguage.ES) { finishCalls++ }
                    }
                }
            }
        }
        fun verify(label: String, elapsed: Int) {
            compose.onNodeWithText(label).assertIsDisplayed()
            compose.onNodeWithTag("novena_elapsed_days")
                .assertContentDescriptionEquals("$elapsed de 9 días transcurridos")
            compose.onNodeWithText("El calendario no registra si has rezado.").assertIsDisplayed()
            compose.runOnIdle { assertEquals(0, finishCalls) }
        }
        verify("Aún no iniciado", 0)
        compose.runOnIdle { now.value = start }
        verify("Día 1 de 9", 0)
        compose.runOnIdle { now.value = start.plusDays(8) }
        verify("Día 9 de 9", 8)
        capture("calendar-day9-es-130")
        compose.runOnIdle { now.value = start.plusDays(9) }
        verify("Período concluido", 9)
        capture("calendar-ended-es-130")
        compose.onNodeWithTag("novena_finish").performClick()
        compose.runOnIdle { assertEquals(1, finishCalls) }
    }

    private fun capture(name: String) = compose.runOnIdle {
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        try {
            view.draw(Canvas(bitmap))
            val file = File("build/screenshots/novena-r2/$name.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        } finally { bitmap.recycle() }
    }
}
