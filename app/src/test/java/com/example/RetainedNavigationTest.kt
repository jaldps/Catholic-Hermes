package com.example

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
import com.example.data.bookmarks.ReadingBookmark
import com.example.data.bookmarks.ReadingReference
import com.example.data.liturgy.FoundationRef
import com.example.data.liturgy.parseFoundation
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.MainApp
import com.example.ui.AppDestination
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Real cross-tab and contextual-reference journeys through the application scaffold. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class RetainedNavigationTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var database: SanctaFidesDatabase? = null
    private var narration: LiturgicalTtsManager? = null
    private var contentRepository: CatholicDataRepository? = null
    private lateinit var store: UserPreferencesStore

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        runBlocking { PersonalDataCommands.awaitIdle() }
        narration?.release()
        contentRepository?.close()
        database?.close()
    }

    private fun launch(destination: AppDestination? = null, seed: suspend (UserPreferencesStore) -> Unit = {}): CatholicDataRepository {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = CatholicDataRepository(context).apply { setLanguage(AppLanguage.EN) }.also { contentRepository = it }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { database = it }
        val tts = LiturgicalTtsManager(context).also { narration = it }
        store = UserPreferencesStore(context)
        runBlocking { seed(store) }
        val prefs = UserPreferences(AppLanguage.EN, "APPLE", "LITURGICAL_DYNAMIC", "LIGHT", "IDENTITY_DEFAULT", 1f, 1f, "bundled", false, true)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "APPLE", darkModeSetting = "LIGHT") {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    if (destination == null) MainApp(repository, db.dao(), tts, store, prefs)
                    else MainApp(repository, db.dao(), tts, store, prefs, initialDestination = destination)
                }
            }
        }
        return repository
    }

    @Test fun ordinaryPrayerReaderHidesDockAndRestoresItOnBack() {
        launch()
        compose.onNodeWithTag("nav_prayers").performClick()
        compose.onNodeWithTag("prayers_landing").performScrollToNode(hasTestTag("prayer_row_our_father"))
        compose.onNodeWithTag("prayer_row_our_father").performClick()
        compose.onNodeWithTag("prayer_detail_our_father").assertIsDisplayed()
        compose.onNodeWithTag("nav_bible").assertDoesNotExist()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithTag("prayer_detail_our_father").assertDoesNotExist()
        compose.onNodeWithTag("nav_bible").performClick()
        compose.onNodeWithTag("bible_screen").assertIsDisplayed()
        compose.onNodeWithTag("nav_prayers").performClick()
        compose.onNodeWithTag("prayers_landing").assertIsDisplayed()
    }

    @Test fun questionReferenceReturnsToSameExpandedExplanation() {
        val repository = launch()
        val question = repository.catholicQuestions.first { q -> parseFoundation(q.foundation.get(AppLanguage.EN), AppLanguage.EN, repository.catholicBooks).any { it is FoundationRef.BibleRef } }
        val ref = (parseFoundation(question.foundation.get(AppLanguage.EN), AppLanguage.EN, repository.catholicBooks).first { it is FoundationRef.BibleRef } as FoundationRef.BibleRef).reference
        val key = "bible_${ref.bookId}_${ref.chapter}_${ref.verseStart ?: "all"}_${ref.verseEnd ?: ""}"
        compose.onNodeWithTag("nav_more").performClick()
        compose.onNodeWithTag("more_screen").performScrollToNode(hasTestTag("nav_questions"))
        compose.revealAboveDock("nav_questions").performClick()
        compose.onNodeWithTag("qa_search_input").performScrollTo().performTextInput(question.question.get(AppLanguage.EN))
        compose.onNodeWithTag("catholic_question_${question.number}").performScrollTo().performClick()
        compose.onNodeWithTag("doctrine_entry_page").performScrollToNode(hasTestTag("foundation_ref_picker"))
        compose.onNodeWithTag("foundation_ref_picker").performClick()
        compose.onNodeWithTag("foundation_ref_$key", useUnmergedTree = true).performClick()
        compose.onNodeWithTag("doctrine_entry_page").performScrollToNode(hasTestTag("foundation_ref_open_$key"))
        compose.revealAboveDock("foundation_ref_open_$key").performClick()
        compose.onNodeWithTag("bible_screen").assertIsDisplayed()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithTag("doctrine_entry_page").assertIsDisplayed()
        compose.onNodeWithTag("foundation_ref_open_$key").assertIsDisplayed()
    }

    @Test fun catechismQuestionReferenceOpensExactNumberAndReturnsToQuestion() {
        val repository = launch(AppDestination.QUESTIONS)
        val language = AppLanguage.EN
        val question = repository.catholicQuestions.first { q ->
            parseFoundation(q.foundation.get(language), language, repository.catholicBooks).any { it is FoundationRef.CatechismRef }
        }
        val ref = parseFoundation(question.foundation.get(language), language, repository.catholicBooks)
            .filterIsInstance<FoundationRef.CatechismRef>().first()
        val key = "ccc_${ref.startParagraph}_${ref.endParagraph ?: ""}"
        compose.onNodeWithTag("qa_search_input").performScrollTo().performTextInput(question.question.get(language))
        compose.onNodeWithTag("catholic_question_${question.number}").performScrollTo().performClick()
        compose.onNodeWithTag("doctrine_entry_page").performScrollToNode(hasTestTag("foundation_ref_picker"))
        compose.onNodeWithTag("foundation_ref_picker").performClick()
        compose.onNodeWithTag("foundation_ref_$key", useUnmergedTree = true).performClick()
        compose.onNodeWithTag("doctrine_entry_page").performScrollToNode(hasTestTag("foundation_ref_open_$key"))
        compose.onNodeWithTag("foundation_ref_text_$key", useUnmergedTree = true).assertDoesNotExist()
        compose.revealAboveDock("foundation_ref_open_$key").performClick()
        awaitOffline(ref.startParagraph)
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithTag("doctrine_entry_page").assertIsDisplayed()
        compose.onNodeWithTag("foundation_ref_open_$key").assertIsDisplayed()
    }

    @Test fun catechismBookmarkOpensExactParagraphAndCanSaveAnotherNumber() {
        val reference = ReadingReference.Catechism(1324)
        launch(AppDestination.BOOKMARKS) { prefs ->
            prefs.readingBookmarks.first().entries.forEach { prefs.removeReadingBookmark(it.reference) }
            prefs.saveReadingBookmark(ReadingBookmark(reference, "CCC 1324", 123L))
        }
        val row = "open_bookmark_${reference.key}"
        compose.waitUntil(10_000) { compose.onAllNodesWithTag(row).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("reading_bookmarks_screen").performScrollToNode(hasTestTag(row))
        compose.revealAboveDock(row).performClick()
        awaitOffline(1324)
        compose.waitUntil(10_000) {
            runCatching { compose.onNodeWithTag("reader_bookmark_toggle", useUnmergedTree = true).assertIsOn().assertIsEnabled() }.isSuccess
        }
        compose.onNodeWithTag("reader_bookmark_toggle", useUnmergedTree = true).assertIsOn()
        val context = ApplicationProvider.getApplicationContext<Application>()
        val next = com.example.data.repository.CatechismSourceCatalog.bundled(context)
            .adjacent(AppLanguage.EN, 1324, true)!!.from
        compose.onNodeWithTag("catechism_viewer_next", useUnmergedTree = true).performClick()
        awaitOffline(next)
        compose.waitUntil(10_000) {
            runCatching { compose.onNodeWithTag("reader_bookmark_toggle", useUnmergedTree = true).assertIsOff().assertIsEnabled() }.isSuccess
        }
        compose.onNodeWithTag("reader_bookmark_toggle", useUnmergedTree = true).assertIsOff().performClick()
        compose.waitUntil(10_000) {
            runBlocking { store.readingBookmarks.first().entries.any { it.reference == ReadingReference.Catechism(next) } }
        }
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithTag("reading_bookmarks_screen").assertExists()
    }

    private fun awaitOffline(number: Int) {
        compose.waitUntil(15_000) {
            compose.onAllNodesWithTag("catechism_viewer_offline", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("catechism_viewer_title", useUnmergedTree = true).assertTextEquals("Paragraph $number")
    }
}
