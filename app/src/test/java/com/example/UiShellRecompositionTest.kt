package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferences
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.MainApp
import com.example.ui.design.UiPerf
import com.example.ui.theme.SanctaFidesTheme
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * F2C measurement: an ordinary save (a habit, a bookmark, a novena day) publishes "saving" and then
 * "saved". The shell only shows failures, yet it read the whole status map, so every save recomposed
 * MainApp. Counts compositions of the shell and of the current screen's slot; no timing is asserted.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class UiShellRecompositionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var database: SanctaFidesDatabase? = null
    private var narration: LiturgicalTtsManager? = null
    private var contentRepository: CatholicDataRepository? = null
    private val cleanup = mutableListOf<File>()

    @After fun close() {
        // Leave no failed key behind for other classes that share this process.
        PersonalDataCommands.submit(FailingKey) {}
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        runBlocking { PersonalDataCommands.awaitIdle() }
        UiPerf.narrowWriteStatusReads = true
        narration?.release()
        contentRepository?.close()
        database?.close()
        cleanup.forEach { it.deleteRecursively() }
    }

    private fun launch() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = CatholicDataRepository(context).apply { setLanguage(AppLanguage.EN) }.also { contentRepository = it }
        val db = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also { database = it }
        val tts = LiturgicalTtsManager(context).also { narration = it }
        tts.useInlineAudio(File(context.cacheDir, "f2c-shell").also { cleanup += it })
        val store = UserPreferencesStore(context)
        val prefs = UserPreferences(AppLanguage.EN, "APPLE", "LITURGICAL_DYNAMIC", "LIGHT", "IDENTITY_DEFAULT", 1f, 1f, "bundled", false, true)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "APPLE", darkModeSetting = "LIGHT") {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    MainApp(repository, db.dao(), tts, store, prefs)
                }
            }
        }
        compose.onNodeWithTag("home_screen").assertIsDisplayed()
        compose.waitForIdle()
    }

    private data class Count(val shell: Int, val screen: Int)

    /** Compositions caused by one save that succeeds, after the screen has settled. */
    private fun oneSave(key: String): Count {
        compose.waitForIdle()
        runBlocking { PersonalDataCommands.awaitIdle() }
        compose.waitForIdle()
        val shell = UiPerf.shellCompositions.get()
        val screen = UiPerf.screenSlotCompositions.get()
        PersonalDataCommands.submit(key) {}
        runBlocking { PersonalDataCommands.awaitIdle() }
        compose.waitForIdle()
        return Count(UiPerf.shellCompositions.get() - shell, UiPerf.screenSlotCompositions.get() - screen)
    }

    @Test fun anOrdinarySaveNoLongerRecomposesTheShellAndAFailureStillShows() {
        // The switch is read while composing: start without it so the shell's first composition reads as before.
        UiPerf.narrowWriteStatusReads = false
        launch()
        val before = listOf(oneSave("f2c-a"), oneSave("f2c-b"), oneSave("f2c-c"))
        UiPerf.narrowWriteStatusReads = true
        // One recomposition (this save, still seen through the whole map) lets the shell take its new reads.
        oneSave("f2c-settle")
        val after = listOf(oneSave("f2c-d"), oneSave("f2c-e"), oneSave("f2c-f"))
        println("F2C-MEDIDA guardado antes=$before despues=$after")

        assertTrue("without the switch every save recomposes the shell: $before", before.all { it.shell >= 1 })
        assertEquals("shell compositions per save with the switch: $after", listOf(0, 0, 0), after.map { it.shell })
        assertEquals("screen slot compositions per save with the switch: $after", listOf(0, 0, 0), after.map { it.screen })

        // A failure still reaches the person: the recovery sheet opens with its retry.
        PersonalDataCommands.submit(FailingKey) { throw java.io.IOException("simulated") }
        runBlocking { PersonalDataCommands.awaitIdle() }
        compose.waitUntil(5_000) { compose.onAllNodesWithTag("retry_preferences_write").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("close_preferences_recovery").performClick()
    }

    private companion object { const val FailingKey = "f2c-failing" }
}
