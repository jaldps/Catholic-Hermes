package com.example.screenshots

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.models.AppLanguage
import com.example.data.news.LocalReadingsLoader
import com.example.data.news.ReadingsLoader
import com.example.data.news.VaticanGospelFetcher
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.DailyMissalView
import com.example.ui.screens.SpeechQueue
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Images only: the Mass of 30-nov-2026 (Spanish feed without reading headings) and the Pope's words apart. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class MassPopeWordsShotTest(private val dark: Boolean) {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repository: CatholicDataRepository? = null
    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        repository?.close()
    }

    private fun shot(name: String) = compose.runOnIdle {
        val view = compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val file = File("build/screenshots/mass/${name}_${if (dark) "dark" else "light"}.png")
        file.parentFile!!.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun captureMassWithPopeWords() {
        val xml = javaClass.classLoader!!.getResourceAsStream("vaticangospel_es_20261130.rss.xml")!!.bufferedReader().readText()
        val loader: ReadingsLoader = { _, _ -> VaticanGospelFetcher().parse(xml, "2026-11-30", AppLanguage.ES) }
        val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())
            .apply { applyPersistedLanguage(AppLanguage.ES) }.also { repository = it }
        val date = CalendarDate(2026, 11, 30)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = if (dark) "DARK" else "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true, LocalReadingsLoader provides loader) {
                    DailyMissalView(
                        header = {}, reading = repo.getMassReading(date), date = date,
                        calendarMatches = repo.vaticanCalendarMatches(date, CalendarRules()),
                        currentLanguage = AppLanguage.ES, speech = SpeechQueue(null),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues()
                    )
                }
            }
        }
        compose.waitUntil(15_000) {
            compose.runOnUiThread { Snapshot.sendApplyNotifications() }
            compose.onAllNodesWithTag("mass_pope_words").fetchSemanticsNodes().isNotEmpty() ||
                runCatching { compose.onNodeWithTag("daily_missal_screen").performScrollToNode(hasTestTag("mass_pope_words")); true }.getOrDefault(false)
        }
        compose.onNodeWithTag("daily_missal_screen").performScrollToNode(hasTestTag("lesson_1_anchor").let { hasTestTag("mass_pope_words") })
        compose.waitForIdle()
        shot("pope_words")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "dark={0}")
        fun modes(): List<Array<Any>> = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }
}
