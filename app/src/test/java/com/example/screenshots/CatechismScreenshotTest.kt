package com.example.screenshots

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.liturgy.FoundationRef
import com.example.data.liturgy.parseFoundation
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.revealAboveDock
import com.example.ui.AppDestination
import com.example.ui.MainApp
import com.example.ui.theme.DesignLanguage
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.TimeZone

/**
 * FIX-5 captures through MainApp. Inspection mode deterministically uses the
 * offline viewer (no WebView or network), and failures never save a wrong screen.
 * Output: app/build/screenshots/catechism/<state>_<mode>_<lang>[_130].png.
 * Select -Pshots.only=index,goto,viewer_offline,question_reference,plan_day.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class CatechismScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context get() = ApplicationProvider.getApplicationContext<Application>()
    private val previousZone = TimeZone.getDefault()
    private val language = System.getProperty("shots.lang")?.let { AppLanguage.fromCode(it.trim().lowercase()) } ?: AppLanguage.ES
    private val mode = System.getProperty("shots.mode")?.lowercase()
    private val scale = System.getProperty("shots.scale")?.toFloatOrNull()?.coerceIn(0.8f, 1.6f) ?: 1f
    private val only = System.getProperty("shots.only")?.split(',')?.map { it.trim().lowercase() }?.toSet()
    private val output = File("build/screenshots/catechism")
    private val width = System.getProperty("shots.width")?.toIntOrNull()?.coerceIn(320, 600) ?: 411
    private val height = System.getProperty("shots.height")?.toIntOrNull()?.coerceIn(640, 1600) ?: 891

    @Before fun setup() {
        TimeZone.setDefault(TimeZone.getTimeZone(System.getProperty("shots.zone", "America/Sao_Paulo")))
        if (width != 411 || height != 891) org.robolectric.RuntimeEnvironment.setQualifiers("w${width}dp-h${height}dp-xhdpi")
    }
    @After fun cleanup() { TimeZone.setDefault(previousZone) }

    private fun waitFor(tag: String) {
        compose.waitUntil(30_000) { compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        compose.waitForIdle()
    }

    private fun scroll(tag: String) {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag(tag))
        compose.waitForIdle()
    }

    private fun tap(tag: String, aboveDock: Boolean = true) {
        if (compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) scroll(tag)
        if (aboveDock) compose.revealAboveDock(tag, useUnmergedTree = true).performClick()
        else compose.onNodeWithTag(tag, useUnmergedTree = true).performClick()
        compose.waitForIdle()
    }

    private fun type(tag: String, value: String) {
        compose.onNodeWithTag(tag, useUnmergedTree = true).performTextInput(value)
        compose.waitForIdle()
    }

    private fun capture(name: String, dark: Boolean) {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        compose.runOnIdle {
            val activityView = compose.activity.window.decorView
            val view = if (name == "goto") {
                val dialog = checkNotNull(org.robolectric.shadows.ShadowDialog.getLatestDialog())
                check(dialog.isShowing)
                checkNotNull(dialog.window).decorView
            } else activityView
            check(view.width > 0 && view.height > 0)
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            if (name == "goto") activityView.draw(canvas)
            view.draw(canvas)
            val suffix = if (scale == 1f) "" else "_${(scale * 100).toInt()}"
            val dimensions = if (width == 411 && height == 891) "" else "_${width}x${height}"
            val file = File(output, "${name}_${if (dark) "dark" else "light"}_${language.code}$suffix$dimensions.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
            println("WROTE ${file.absolutePath}")
        }
    }

    private fun render(dark: Boolean) {
        if (mode != null && mode != (if (dark) "dark" else "light")) return
        val scenarios = listOf("index", "goto", "viewer_offline", "question_reference", "plan_day")
            .filter { only == null || it in only }
        if (scenarios.isEmpty()) return
        context.getSharedPreferences("catechism_reader", 0).edit().clear().commit()
        val repository = CatholicDataRepository(context).apply { setLanguage(language) }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build()
        val tts = LiturgicalTtsManager(context)
        val store = UserPreferencesStore(context)
        val today = repository.currentDate.value.toEpochDay()
        runBlocking {
            store.restartPlan("catechism_year")
            store.setPlanStart("catechism_year", today - 160)
        }
        val prefs = runBlocking { store.preferences.first() }.copy(
            language = language, hasChosenLanguage = true, designLanguage = DesignLanguage.APPLE.id,
            darkModeSetting = if (dark) "DARK" else "LIGHT", fontSizeScale = scale
        )
        var scenario by mutableStateOf<String?>(null)
        try {
            compose.setContent {
                scenario?.let { active ->
                    key(active) {
                        SanctaFidesTheme(
                            designLanguage = prefs.designLanguage, themePreset = prefs.themePreset,
                            darkModeSetting = prefs.darkModeSetting, fontFamilyChoice = prefs.fontFamilyChoice,
                            fontScale = scale, reduceMotion = true
                        ) {
                            CompositionLocalProvider(LocalInspectionMode provides true) {
                                MainApp(repository, db.dao(), tts, store, prefs, initialDestination = when (active) {
                                    "question_reference" -> AppDestination.QUESTIONS
                                    "plan_day" -> AppDestination.PLANS
                                    else -> AppDestination.CATECHISM
                                })
                            }
                        }
                    }
                }
            }
            for (name in scenarios) {
                compose.runOnUiThread { scenario = null }; compose.waitForIdle()
                compose.runOnUiThread { scenario = name }; compose.waitForIdle()
                when (name) {
                    "index" -> { waitFor("catechism_screen"); compose.onNode(hasScrollToNodeAction()).performScrollToKey("contents_group") }
                    "goto" -> { waitFor("catechism_screen"); compose.onNode(hasScrollToNodeAction()).performScrollToKey("catechism_goto_open"); tap("catechism_goto_open"); waitFor("catechism_goto_sheet") }
                    "viewer_offline" -> {
                        waitFor("catechism_screen"); compose.onNode(hasScrollToNodeAction()).performScrollToKey("ccc_search_row"); type("ccc_search_input", "1324")
                        compose.onNode(hasScrollToNodeAction()).performScrollToKey("number_hit")
                        tap("catechism_search_result_1324"); waitFor("catechism_viewer_offline")
                        compose.onNodeWithTag("catechism_viewer_title", useUnmergedTree = true).assertTextEquals(
                            when (language) { AppLanguage.ES -> "Párrafo 1324"; AppLanguage.EN -> "Paragraph 1324"; AppLanguage.PT -> "Parágrafo 1324" }
                        )
                    }
                    "question_reference" -> {
                        val question = repository.catholicQuestions.first { q ->
                            parseFoundation(q.foundation.get(language), language, repository.catholicBooks).any { it is FoundationRef.CatechismRef }
                        }
                        val ref = parseFoundation(question.foundation.get(language), language, repository.catholicBooks)
                            .filterIsInstance<FoundationRef.CatechismRef>().first()
                        val refKey = "ccc_${ref.startParagraph}_${ref.endParagraph ?: ""}"
                        waitFor("qa_search_input"); type("qa_search_input", question.question.get(language))
                        tap("catholic_question_${question.number}"); waitFor("doctrine_entry_page")
                        compose.onNodeWithTag("doctrine_entry_page").performScrollToKey("foundation")
                        tap("foundation_ref_picker")
                        tap("foundation_ref_$refKey", aboveDock = false)
                        compose.onNodeWithTag("doctrine_entry_page").performScrollToKey("foundation")
                        compose.revealAboveDock("foundation_ref_open_$refKey").assertIsDisplayed()
                        compose.onNodeWithTag("foundation_ref_text_$refKey").assertDoesNotExist()
                    }
                    "plan_day" -> {
                        waitFor("plans_screen")
                        waitFor("plan_card_bible_year")
                        compose.onNodeWithTag("plans_screen").performScrollToKey("catechism_year")
                        // PlansScreen already reserves the dock inset. Use the card's semantic click
                        // rather than requiring its entire bounds to clear a second, fixed inset.
                        compose.onNodeWithTag("plan_card_catechism_year").assertIsDisplayed().performClick()
                        waitFor("plan_detail_screen")
                        compose.onNodeWithTag("plan_detail_screen").performScrollToKey("readings")
                        compose.revealAboveDock("plan_reading_0").assertIsDisplayed()
                    }
                }
                capture(name, dark)
            }
        } finally {
            compose.runOnUiThread { scenario = null }; compose.waitForIdle()
            runBlocking { PersonalDataCommands.awaitIdle() }
            tts.release(); repository.close(); db.close()
        }
    }

    @Test fun light() = render(false)
    @Test fun dark() = render(true)
}
