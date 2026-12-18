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
class F2CDiagRetainedOffTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var database: SanctaFidesDatabase? = null
    private var narration: LiturgicalTtsManager? = null
    private var contentRepository: CatholicDataRepository? = null
    private lateinit var store: UserPreferencesStore

    @After fun close() {
        com.example.ui.design.UiPerf.apply { cacheAssetExistence = true; cacheImageCredits = true; narrowWriteStatusReads = true; shareDecodes = true; prefetchNextArt = true }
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

    private fun step(n: Int, block: () -> Unit) = try { block() } catch (e: Throwable) { throw AssertionError("F2C-DIAG apagados paso $n: ${e.message?.take(120)}", e) }

    @Test fun ordinaryPrayerReaderHidesDockAndRestoresItOnBack() {
        com.example.ui.design.UiPerf.apply { cacheAssetExistence = false; cacheImageCredits = false; narrowWriteStatusReads = false; shareDecodes = false; prefetchNextArt = false }
        launch()
        step(1) { compose.onNodeWithTag("nav_prayers").performClick() }
        step(2) { compose.onNodeWithTag("prayers_landing").performScrollToNode(hasTestTag("prayer_row_our_father")) }
        step(3) { compose.onNodeWithTag("prayer_row_our_father").performClick() }
        step(4) { compose.onNodeWithTag("prayer_detail_our_father").assertIsDisplayed() }
        step(5) { compose.onNodeWithTag("nav_bible").assertDoesNotExist() }
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        step(6) { compose.onNodeWithTag("prayer_detail_our_father").assertDoesNotExist() }
        step(7) { compose.onNodeWithTag("nav_bible").performClick() }
        step(8) { compose.onNodeWithTag("bible_screen").assertIsDisplayed() }
        step(9) { compose.onNodeWithTag("nav_prayers").performClick() }
        step(10) { compose.onNodeWithTag("prayers_landing").assertIsDisplayed() }
    }
}
