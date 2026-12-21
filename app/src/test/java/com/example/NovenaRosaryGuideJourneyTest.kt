package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.bookmarks.ReadingBookmark
import com.example.data.bookmarks.ReadingReference
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.MainApp
import com.example.ui.AppDestination
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class NovenaRosaryGuideJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var db: SanctaFidesDatabase? = null
    private var repo: CatholicDataRepository? = null
    private var tts: LiturgicalTtsManager? = null
    private val prefsScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        runBlocking { PersonalDataCommands.awaitIdle() }
        tts?.release(); repo?.close(); db?.close(); prefsScope.cancel()
    }

    @Test fun rosaryLinkReturnsToSamePendingDayWithoutMarkingItPrayed() = exercise(AppLanguage.EN, false)

    @Test fun bookmarkRoutePreservesPortugueseDayAndReturnsToOrigin() = exercise(AppLanguage.PT, true)

    @Test fun prayBothResumesPendingIntentionAndReturnsFromMercyWithoutCompletingIt() =
        exercise(AppLanguage.ES, false, mercy = true)

    private fun exercise(language: AppLanguage, bookmark: Boolean, mercy: Boolean = false) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val file = File.createTempFile("novena-rosary", ".preferences_pb", app.cacheDir).apply { delete() }
        val store = UserPreferencesStore(app, PreferenceDataStoreFactory.create(scope = prefsScope, produceFile = { file }))
        val id = if (mercy) com.example.data.notices.MercyNovenaInvitation.NOVENA_ID else "novena-a-la-virgen-del-rosario"
        val reference = ReadingReference.Novena(id, 5)
        runBlocking {
            store.setLanguage(language)
            if (bookmark) store.saveReadingBookmark(ReadingBookmark(reference, "Rosary novena", 123L))
        }
        val repository = CatholicDataRepository(app, store).also { repo = it; it.applyPersistedLanguage(language) }
        val database = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { db = it }
        runBlocking { database.dao().setNovenaDay(id, 2, true, (1..9).toSet()) }
        val narration = LiturgicalTtsManager(app).also { tts = it }
        val initial = runBlocking { store.preferences.first() }
        compose.setContent {
            val preferences by store.preferences.collectAsState(initial = initial)
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT") {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    MainApp(repository, database.dao(), narration, store, preferences,
                        initialDestination = if (bookmark) AppDestination.BOOKMARKS else AppDestination.HOME)
                }
            }
        }
        fun await(tag: String) = compose.waitUntil(15_000) {
            compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        if (mercy) {
            fun open(list: String, tag: String) {
                await(list)
                compose.onNodeWithTag(list).performScrollToNode(hasTestTag(tag))
                val action = compose.revealAboveDock(tag)
                if (tag == "mercy_continue_chaplet") compose.runOnIdle { compose.activity.captureMercy("continuar-es") }
                action.performClick()
            }
            compose.onNodeWithTag("nav_prayers").performClick()
            open("prayers_landing", "prayer_occasions_all")
            open("prayer_occasions_page", "prayer_occasion_divine_mercy")
            open("prayer_occasion_page_divine_mercy", "mercy_invitation_both")
            await("novena_day_reader")
            compose.onNodeWithTag("novena_day_pill_1").assertIsSelected()
            compose.onNodeWithTag("novena_day_pill_3").performClick()
            open("novena_day_reader", "mercy_continue_chaplet")
            await("next_mercy_step_button")
            compose.waitForIdle()
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            await("novena_day_reader")
            compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_strip"))
            compose.onNodeWithTag("novena_day_pill_3").assertIsSelected()
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            await("prayer_occasion_page_divine_mercy")
            assertEquals(setOf(2), runBlocking { database.dao().novenaDaysOnce(id).map { it.dayNumber }.toSet() })
            return
        }
        if (bookmark) {
            val row = "open_bookmark_${reference.key}"
            await(row)
            compose.onNodeWithTag("reading_bookmarks_screen").performScrollToKey(reference.key)
            compose.onNodeWithTag(row).performClick()
        } else {
            compose.onNodeWithTag("nav_prayers").performClick()
            compose.onNodeWithText("Novenas", useUnmergedTree = true).performClick()
            await("novena_index")
            compose.onNodeWithTag("novena_index").performScrollToNode(hasTestTag("novena_card_$id"))
            compose.onNodeWithTag("novena_card_$id").performClick()
            await("novena_detail_$id")
            compose.onNodeWithTag("novena_detail_$id").performScrollToNode(hasTestTag("novena_start_button"))
            compose.onNodeWithTag("novena_start_button").performClick()
        }
        await("novena_day_reader")
        compose.onNodeWithTag("novena_day_strip").performScrollToNode(hasTestTag("novena_day_pill_5"))
        if (!bookmark) compose.onNodeWithTag("novena_day_pill_5").performClick()
        compose.onNodeWithTag("novena_day_pill_5").assertIsSelected()
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_open_guided_rosary"))
        // The reader has a floating dock; a minimally scrolled node can be
        // present in semantics while its touch target is below the dock.
        compose.revealAboveDock("novena_open_guided_rosary").assertIsDisplayed().assertHasClickAction().performClick()
        await("rosary_screen")
        compose.waitForIdle()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        await("novena_day_reader")
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_strip"))
        compose.onNodeWithTag("novena_day_strip").performScrollToNode(hasTestTag("novena_day_pill_5"))
        compose.onNodeWithTag("novena_day_pill_5").assertIsSelected()
            .assert(androidx.compose.ui.test.SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.StateDescription,
                if (language == AppLanguage.EN) "Pending" else "Pendente"))
        assertEquals(setOf(2), runBlocking { database.dao().novenaDaysOnce(id).map { it.dayNumber }.toSet() })
        if (bookmark) {
            compose.waitForIdle()
            compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
            await("reading_bookmarks_screen")
        }
    }
}
