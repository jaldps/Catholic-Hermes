package com.example.screenshots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.bookmarks.ReadingReference
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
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
 * Renders every state of the Prayers area inside the real app chrome
 * (MainApp, dock, glass back), reached by tapping through it the way a
 * person would: the landing, novenas grid, novena overview and day, prayer
 * detail, How to pray, the chaplet, the night overview and its three readers.
 *
 * Output: build/screenshots/prayers/<state>_<light|dark>[_<lang>].png
 * Narrow with -Pshots.only=novenas,novena_detail and -Pshots.mode=dark. Add -Pshots.width=320 -Pshots.scale=1.3 for a narrow phone with large text.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class PrayersScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val previousTimeZone = TimeZone.getDefault()
    private val heightDp = System.getProperty("shots.height")?.toIntOrNull()?.coerceIn(640, 1600) ?: 891
    private val widthDp = System.getProperty("shots.width")?.toIntOrNull()?.coerceIn(320, 1280) ?: 411

    @Before fun setUp() {
        if (heightDp != 891 || widthDp != 411) org.robolectric.RuntimeEnvironment.setQualifiers("w${widthDp}dp-h${heightDp}dp-xhdpi")
        TimeZone.setDefault(TimeZone.getTimeZone(System.getProperty("shots.zone", "America/Sao_Paulo")))
    }

    @After fun tearDown() { TimeZone.setDefault(previousTimeZone) }

    private val outputDir = File("build/screenshots/prayers").also { it.mkdirs() }
    private val context get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val only: Set<String>? = System.getProperty("shots.only")
        ?.split(',')?.map { it.trim().lowercase() }?.filter { it.isNotEmpty() }?.toSet()
    private val language: AppLanguage = System.getProperty("shots.lang")
        ?.let { AppLanguage.fromCode(it.trim().lowercase()) } ?: AppLanguage.ES
    private val modeFilter = System.getProperty("shots.mode")?.trim()?.lowercase()

    private fun scrollTo(tag: String) {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag(tag))
        compose.waitForIdle()
    }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag, useUnmergedTree = true).performClick()
        compose.waitForIdle()
    }

    private fun tapText(text: String) {
        compose.onAllNodesWithText(text).onFirst().performClick()
        compose.waitForIdle()
    }

    private fun openIntentions() {
        scrollTo("prayer_category_tile_all")
        tap("prayer_category_tile_all")
        compose.onNodeWithTag("prayer_category_page_all").assertIsDisplayed()
    }

    private val segNovenas get() = when (language) { AppLanguage.EN -> "Novenas"; else -> "Novenas" }
    private val segMorning get() = when (language) { AppLanguage.ES -> "Mañana"; AppLanguage.EN -> "Morning"; AppLanguage.PT -> "Manhã" }
    private val segNight get() = when (language) { AppLanguage.ES -> "Noche"; AppLanguage.EN -> "Night"; AppLanguage.PT -> "Noite" }

    /** State name → how to get there from the Prayers tab. */
    private val scenarios: List<Pair<String, () -> Unit>> = listOf(
        "prayers" to {},
        "morning" to { tapText(segMorning) },
        "morning_ritual" to {
            tapText(segMorning)
            scrollTo("morning_ritual_9")
        },
        "morning_laudes" to {
            tapText(segMorning)
            scrollTo("morning_segment_laudes_ibreviary")
        },
        "prayers_scrolled" to { scrollTo("prayer_devotion_angelus") },
        "prayer_detail" to { scrollTo("prayer_row_hail_mary"); tap("prayer_row_hail_mary") },
        "t076c_prayer_notice" to {
            scrollTo("prayer_row_hail_mary")
            tap("prayer_row_hail_mary")
            captureBookmarkNotice("prayer_text_settings")
        },
        "prayer_history" to { scrollTo("prayer_row_hail_mary"); tap("prayer_row_hail_mary"); scrollTo("prayer_history") },
        "prayer_extra" to { scrollTo("prayer_row_litany_of_st_joseph"); tap("prayer_row_litany_of_st_joseph"); scrollTo("prayer_instructions") },
        "category" to { openIntentions() },
        "category_difficult" to {
            openIntentions()
            tap("prayer_intention_picker")
            tap("prayer_intention_difficult_causes")
            compose.onNodeWithTag("prayer_row_creed").assertDoesNotExist()
            scrollTo("prayer_row_st_jude_thaddeus")
            compose.onNodeWithTag("prayer_row_st_jude_thaddeus").assertIsDisplayed()
            compose.onNodeWithTag("prayer_category_page_all").performScrollToIndex(0)
        },
        "how_to_pray" to { scrollTo("how_to_pray_toggle"); tap("how_to_pray_toggle") },
        "chaplet" to { scrollTo("open_chaplet_row"); tap("open_chaplet_row") },
        "mercy_promise" to {
            scrollTo("open_chaplet_row"); tap("open_chaplet_row")
            compose.onNodeWithTag("prayer_content_scroll").performScrollToNode(hasTestTag("mercy_hour_promise_source"))
            compose.waitForIdle()
        },
        "novenas" to { tapText(segNovenas) },
        "novena_detail" to {
            tapText(segNovenas)
            scrollTo("novena_card_novena-a-la-divina-misericordia")
            tap("novena_card_novena-a-la-divina-misericordia")
        },
        "novena_history" to {
            tapText(segNovenas)
            scrollTo("novena_card_novena-a-la-divina-misericordia")
            tap("novena_card_novena-a-la-divina-misericordia")
            scrollTo("novena_history")
        },
        "novena_promise" to {
            tapText(segNovenas)
            scrollTo("novena_card_novena-a-la-divina-misericordia")
            tap("novena_card_novena-a-la-divina-misericordia")
            scrollTo("novena_promise")
        },
        "novena_day" to {
            tapText(segNovenas)
            scrollTo("novena_card_novena-a-la-divina-misericordia")
            tap("novena_card_novena-a-la-divina-misericordia")
            tap("novena_start_button")
        },
        "t076c_novena_notice" to {
            tapText(segNovenas)
            val id = "novena-a-la-divina-misericordia"
            scrollTo("novena_card_$id")
            compose.onNodeWithTag("novena_card_$id", useUnmergedTree = true).performSemanticsAction(SemanticsActions.OnClick)
            val detail = "novena_detail_$id"
            compose.waitUntil(15_000) { compose.onAllNodesWithTag(detail).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag(detail).performScrollToNode(hasTestTag("novena_start_button"))
            compose.onNodeWithTag("novena_start_button", useUnmergedTree = true).performSemanticsAction(SemanticsActions.OnClick)
            captureBookmarkNotice("novena_text_settings")
        },
        "night" to { tapText(segNight) },
        "compline" to { tapText(segNight); scrollTo("night_office_compline"); tap("night_office_compline") },
        "examen" to { tapText(segNight); scrollTo("night_office_examen"); tap("night_office_examen") },
        "traditional" to { tapText(segNight); scrollTo("night_office_traditional"); tap("night_office_traditional") }
    )

    private fun appComposeView(): ComposeView =
        compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ComposeView

    private fun render(dark: Boolean) {
        if (modeFilter != null && modeFilter != (if (dark) "dark" else "light")) return
        val chosen = scenarios.filter { if (only == null) !it.first.startsWith("t076c_") else it.first in only }
        if (chosen.isEmpty()) return

        var renderApp by mutableStateOf(false)
        var generation by mutableIntStateOf(0)
        val repository = CatholicDataRepository(context).apply { setLanguage(language) }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val tts = LiturgicalTtsManager(context)
        val store = UserPreferencesStore(context)
        val prefs = UserPreferences(
            language = language,
            designLanguage = DesignLanguage.APPLE.id,
            themePreset = UserPreferences.DEFAULT_THEME_PRESET,
            darkModeSetting = if (dark) "DARK" else "LIGHT",
            fontFamilyChoice = UserPreferences.DEFAULT_FONT_FAMILY,
            fontSizeScale = System.getProperty("shots.scale")?.toFloatOrNull()?.coerceIn(0.8f, 1.6f) ?: 1f,
            audioNarrationSpeed = 1f,
            activeBibleTranslationId = "",
            isFullCccDownloaded = false,
            hasChosenLanguage = true
        )
        try {
            compose.setContent {
                if (renderApp) {
                    SanctaFidesTheme(
                        designLanguage = prefs.designLanguage,
                        themePreset = prefs.themePreset,
                        darkModeSetting = prefs.darkModeSetting,
                        fontFamilyChoice = prefs.fontFamilyChoice,
                        fontScale = prefs.fontSizeScale
                    ) {
                        CompositionLocalProvider(LocalInspectionMode provides true) {
                            key(generation) {
                                MainApp(
                                    repository = repository,
                                    dao = db.dao(),
                                    ttsManager = tts,
                                    preferencesStore = store,
                                    preferences = prefs,
                                    initialDestination = AppDestination.PRAYERS
                                )
                            }
                        }
                    }
                }
            }
            val w = widthDp * 2
            val h = heightDp * 2
            for ((name, go) in chosen) {
                compose.runOnUiThread { renderApp = false }
                compose.waitForIdle()
                compose.runOnUiThread {
                    generation++
                    renderApp = true
                }
                compose.waitForIdle()
                if (name.startsWith("t076c_") || name == "category" || name == "category_difficult") go()
                else runCatching { go() }.onFailure { println("SCENARIO $name failed: ${it.message}") }
                compose.waitForIdle()
                compose.runOnIdle {
                    val view = appComposeView()
                    view.layoutParams = view.layoutParams.apply {
                        width = w
                        height = h
                    }
                    view.measure(
                        View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
                    )
                    view.layout(0, 0, w, h)
                }
                compose.mainClock.advanceTimeBy(800)
                compose.waitForIdle()
                val bitmap = compose.runOnIdle {
                    val view = appComposeView()
                    Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
                }
                val suffix = (if (language == AppLanguage.ES) "" else "_${language.code}") +
                    (if (widthDp == 411) "" else "_w$widthDp") +
                    (if (heightDp == 891) "" else "_h$heightDp")
                val file = File(outputDir, "${name}_${if (dark) "dark" else "light"}$suffix.png")
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                bitmap.recycle()
                println("WROTE ${file.absolutePath}")
                when (name) {
                    "t076c_prayer_notice" -> verifyBookmarkNotice(store, ReadingReference.Prayer("hail_mary"), "prayer_text_settings")
                    "t076c_novena_notice" -> verifyBookmarkNotice(
                        store, ReadingReference.Novena("novena-a-la-divina-misericordia", 1), "novena_text_settings"
                    )
                }
            }
        } finally {
            try {
                compose.runOnUiThread { renderApp = false }
                compose.waitForIdle()
            } finally {
                try {
                    tts.release()
                } finally {
                    db.close()
                }
            }
        }
    }

    private fun captureBookmarkNotice(readerTag: String) {
        compose.waitUntil(15_000) { compose.onAllNodesWithTag(readerTag).fetchSemanticsNodes().isNotEmpty() }
        toggleBookmark()
        compose.waitUntil(15_000) { compose.onAllNodesWithTag("bookmark_notice").fetchSemanticsNodes().isNotEmpty() }
        val notice = compose.onNodeWithTag("bookmark_notice").getUnclippedBoundsInRoot()
        val reader = compose.onNodeWithTag(readerTag).getUnclippedBoundsInRoot()
        check(notice.bottom <= reader.top)
    }

    private fun toggleBookmark() {
        val tag = "reader_bookmark_toggle"
        compose.waitUntil(15_000) {
            compose.onAllNodes(hasTestTag(tag) and isEnabled(), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag(tag, useUnmergedTree = true).performSemanticsAction(SemanticsActions.OnClick)
    }

    private fun verifyBookmarkNotice(store: UserPreferencesStore, reference: ReadingReference, readerTag: String) {
        val (view, undo) = when (language) {
            AppLanguage.ES -> "Ver" to "Deshacer"
            AppLanguage.EN -> "View" to "Undo"
            AppLanguage.PT -> "Ver" to "Desfazer"
        }
        fun currentBookmark() = runBlocking { store.readingBookmarks.first().entries.firstOrNull { it.reference == reference } }
        val original = checkNotNull(currentBookmark())
        tapText(view)
        tap("open_bookmark_${reference.key}")
        compose.waitUntil(15_000) { compose.onAllNodesWithTag(readerTag).fetchSemanticsNodes().isNotEmpty() }
        toggleBookmark()
        compose.waitUntil(15_000) { currentBookmark() == null }
        compose.waitUntil(15_000) { compose.onAllNodesWithText(undo).fetchSemanticsNodes().isNotEmpty() }
        tapText(undo)
        compose.waitUntil(15_000) { currentBookmark() == original }
        compose.onNodeWithText("Marcador restaurado").assertDoesNotExist()
        repeat(2) {
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            compose.waitForIdle()
        }
        compose.onNodeWithTag(readerTag).assertIsDisplayed()
    }

    @Test fun light() = render(false)
    @Test fun dark() = render(true)
}
