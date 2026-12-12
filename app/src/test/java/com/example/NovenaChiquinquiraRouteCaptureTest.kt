package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.dp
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

/** Verify the historical credit in the actual MainApp bookmark route. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaChiquinquiraRouteCaptureTest {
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

    @Test fun chiquinquiraNinthDayRealRouteKeepsCreditAboveDock() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val file = File.createTempFile("chiquinquira-route", ".preferences_pb", app.cacheDir).apply { delete() }
        val store = UserPreferencesStore(app, PreferenceDataStoreFactory.create(scope = prefsScope, produceFile = { file }))
        val id = "novena-a-nuestra-senora-de-chiquinquira"
        val reference = ReadingReference.Novena(id, 9)
        runBlocking {
            store.setLanguage(AppLanguage.ES)
            store.saveReadingBookmark(ReadingBookmark(reference, "Nuestra Señora de Chiquinquirá", 123L))
        }
        val repository = CatholicDataRepository(app, store).also { repo = it; it.applyPersistedLanguage(AppLanguage.ES) }
        val database = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java)
            .allowMainThreadQueries().build().also { db = it }
        runBlocking { database.dao().setNovenaDay(id, 2, true, (1..9).toSet()) }
        val narration = LiturgicalTtsManager(app).also { tts = it }
        val initial = runBlocking { store.preferences.first() }
        compose.setContent {
            val preferences by store.preferences.collectAsState(initial = initial)
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    MainApp(repository, database.dao(), narration, store, preferences.copy(fontSizeScale = 1.3f),
                        initialDestination = AppDestination.BOOKMARKS)
                }
            }
        }
        fun await(tag: String) = compose.waitUntil(15_000) {
            compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        val row = "open_bookmark_${reference.key}"
        await(row)
        compose.onNodeWithTag("reading_bookmarks_screen").performScrollToKey(reference.key)
        compose.onNodeWithTag(row).performClick()
        await("novena_day_reader")
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_strip"))
        compose.onNodeWithTag("novena_day_strip").performScrollToNode(hasTestTag("novena_day_pill_9"))
        compose.onNodeWithTag("novena_day_pill_9").assertIsSelected()
        val credit = "Beato Juan Pablo II, México, 1979."
        val reader = compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasText(credit))
        val node = compose.onNodeWithText(credit)
        node.performScrollTo().assertIsDisplayed()
        val top = node.getUnclippedBoundsInRoot().top
        val offset = with(compose.density) { (top - 180.dp).toPx() }
        reader.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, offset) }
        compose.waitForIdle()
        node.assertIsDisplayed()
        val bounds = node.getUnclippedBoundsInRoot()
        val root = compose.onRoot().getUnclippedBoundsInRoot()
        org.junit.Assert.assertTrue("Entire credit must clear header: $bounds", bounds.top > 100.dp)
        org.junit.Assert.assertTrue("Entire credit must clear dock: $bounds", bounds.bottom < root.bottom - 140.dp)
        capture("chiquinquira-route-d9-credit-es-130")
        assertEquals(setOf(2), runBlocking { database.dao().novenaDaysOnce(id).map { it.dayNumber }.toSet() })
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        await("reading_bookmarks_screen")
        compose.onNodeWithTag(row).assertExists()
        assertEquals(setOf(2), runBlocking { database.dao().novenaDaysOnce(id).map { it.dayNumber }.toSet() })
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
