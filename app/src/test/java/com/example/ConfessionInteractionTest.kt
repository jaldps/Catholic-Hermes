package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.backup.BackupPreferences
import com.example.data.backup.BackupService
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.prefs.UserPreferencesStore
import com.example.data.persistence.PersonalDataCommands
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.ConfessionCatalog
import com.example.ui.AppDestination
import com.example.ui.MainApp
import com.example.ui.confession.ConfessionScreen
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=[34],qualifiers="w411dp-h891dp-xhdpi")
class ConfessionInteractionTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()
    private var db: SanctaFidesDatabase? = null
    private var repo: CatholicDataRepository? = null
    private var tts: LiturgicalTtsManager? = null
    private val app get()=ApplicationProvider.getApplicationContext<Application>()
    @After fun close() {
        compose.runOnUiThread {compose.activity.setContent {}}
        compose.waitForIdle();runBlocking {PersonalDataCommands.awaitIdle()}
        tts?.release();repo?.close();db?.close();ConfessionCatalog.override=null
    }
    private fun waitForContent() {
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_privacy_ok"))
        compose.onNodeWithTag("confession_privacy_ok").performClick()
        compose.waitUntil(15_000) {runCatching {
            compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_profile_button")); true
        }.getOrDefault(false)}
    }
    private fun tab(label: String) {
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_tabs"))
        compose.onNode(hasText(label) and hasAnyAncestor(hasTestTag("confession_tabs")), useUnmergedTree=true).performScrollTo().performClick()
    }
    private fun mark(id: String) {
        val list = compose.onNodeWithTag("confession_screen")
        list.performScrollToNode(hasTestTag("confession_section_c1"))
        if (compose.onAllNodesWithTag("confession_question_$id").fetchSemanticsNodes().isEmpty())
            compose.onNodeWithTag("confession_section_c1").performClick()
        list.performScrollToNode(hasTestTag("confession_question_$id"))
        compose.onNodeWithTag("confession_question_$id").performClick()
    }
    private fun openConfessionFromMyPath() {
        compose.onNodeWithTag("nav_my_path").performClick()
        compose.onNodeWithTag("my_path_screen").performScrollToNode(hasTestTag("my_path_confession_entry"))
        val row = hasTestTag("my_path_confession_entry")
        compose.onNode(hasClickAction() and (row or hasAnyAncestor(row)))
            .performScrollTo()
            .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
    }

    private fun assertSecureWindow(expected: Boolean) {
        compose.runOnIdle {
            val flags = compose.activity.window.attributes.flags
            assertEquals(expected, flags and android.view.WindowManager.LayoutParams.FLAG_SECURE != 0)
        }
    }

    @Test fun navigationProfilePrivateListNotesAndEraseNeverPersistTheDraft() {
        val store=UserPreferencesStore(app)
        runBlocking { store.setLanguage(AppLanguage.ES) }
        val prefs=runBlocking {store.preferences.first()}
        val database=Room.inMemoryDatabaseBuilder(app,SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also {db=it}
        val repository=CatholicDataRepository(app).apply {setLanguage(AppLanguage.ES)}.also {repo=it}
        val narrator=LiturgicalTtsManager(app).also {tts=it}
        compose.setContent {SanctaFidesTheme(reduceMotion=true) {CompositionLocalProvider(LocalInspectionMode provides true) {
            MainApp(repository,database.dao(),narrator,store,prefs)
        }}}
        openConfessionFromMyPath()
        waitForContent()
        assertSecureWindow(true)
        tab("Mi lista")
        compose.onNodeWithTag("confession_finish_erase").assertDoesNotExist()
        tab("Prepararme")
        compose.onNodeWithTag("confession_profile_button").performScrollTo().performClick()
        compose.onNodeWithTag("confession_profile_married").performClick()
        compose.waitUntil(10_000) {runBlocking {store.preferences.first().confessionProfileId=="married"}}
        runBlocking {PersonalDataCommands.awaitIdle()}
        val beforePreferences=runBlocking {store.backupDataStore.data.first().asMap()}
        val backup=BackupService(app,database,BackupPreferences(app,store))
        val before=runBlocking {backup.snapshot()}.copy(createdAt=0)
        mark("married:c1:0")
        tab("Mi lista")
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_selected_married:c1:0"))
        compose.onNodeWithTag("confession_selected_married:c1:0").performScrollTo().assertExists()
        val secret="PRIVATE-NOTE-T028-sentinel"
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_notes"))
        compose.onNodeWithTag("confession_notes").performScrollTo().performTextInput(secret + "\n" + "Nota temporal larga.\n".repeat(40))
        val viewport = compose.onNodeWithTag("confession_screen").fetchSemanticsNode().boundsInRoot
        val erase = compose.onNodeWithTag("confession_finish_erase").fetchSemanticsNode().boundsInRoot
        assertTrue("The editor viewport ends above the erase action", viewport.bottom <= erase.top)
        runBlocking {PersonalDataCommands.awaitIdle()}
        assertEquals(beforePreferences,runBlocking {store.backupDataStore.data.first().asMap()})
        assertEquals(before,runBlocking {backup.snapshot()}.copy(createdAt=0)) // Reads every personal Room table and all exported preference stores.
        compose.onNodeWithTag("confession_finish_erase").performClick()
        compose.onNodeWithTag("confession_erase_dialog").assertIsDisplayed()
        compose.runOnIdle {
            val dialog = checkNotNull(org.robolectric.shadows.ShadowDialog.getLatestDialog())
            val flags = checkNotNull(dialog.window).attributes.flags
            assertTrue(flags and android.view.WindowManager.LayoutParams.FLAG_SECURE != 0)
        }
        compose.onNodeWithTag("confession_erase_dialog_confirm").performClick()
        compose.onNodeWithTag("confession_finish_erase").assertDoesNotExist()
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_empty_list"))
        compose.onNodeWithTag("confession_empty_list").assertIsDisplayed()
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_notes"))
        compose.onNodeWithTag("confession_notes").assertTextEquals("")
        // Mark again, then leave via the dock and return. SaveableStateHolder must not restore private data.
        tab("Prepararme");mark("married:c1:0");tab("Mi lista")
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_notes"))
        compose.onNodeWithTag("confession_notes").performScrollTo().performTextInput(secret)
        compose.onNodeWithTag("nav_home").performClick()
        assertSecureWindow(false)
        openConfessionFromMyPath()
        tab("Mi lista")
        compose.waitUntil(10_000) {compose.onAllNodesWithTag("confession_empty_list").fetchSemanticsNodes().isNotEmpty()}
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_notes"))
        compose.onNodeWithTag("confession_notes").performScrollTo().assertTextEquals("")
        assertEquals(before,runBlocking {backup.snapshot()}.copy(createdAt=0))
    }
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi")
    fun notesWithoutMarkedQuestionsExplainTheListAtLargeText() {
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true, fontScale = 1.3f) { ConfessionScreen(AppLanguage.ES) }
        }
        tab("Mi lista")
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("confession_empty_list").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("confession_empty_list").assertIsDisplayed()
        compose.onNodeWithText("Tu lista está vacía").assertExists()
        compose.onNodeWithTag("confession_privacy_notice").assertExists()

        val screen = compose.onNodeWithTag("confession_screen")
        screen.performScrollToNode(hasTestTag("confession_notes"))
        compose.onNodeWithTag("confession_notes").performTextInput("Nota personal")
        screen.performScrollToNode(hasTestTag("confession_empty_list"))
        compose.onNodeWithText("Aún no hay preguntas marcadas").assertExists()
        compose.onNodeWithText("Tu lista está vacía").assertDoesNotExist()
        compose.onNodeWithTag("confession_finish_erase").assertExists()
    }

    @Test fun androidStateRestorationDropsBothQuestionIdsAndNotes() {
        val restorer=StateRestorationTester(compose)
        var registry: androidx.compose.runtime.saveable.SaveableStateRegistry? = null
        restorer.setContent {
            val current = androidx.compose.runtime.saveable.LocalSaveableStateRegistry.current
            SideEffect { registry = current }
            SanctaFidesTheme(reduceMotion=true) {ConfessionScreen(AppLanguage.ES)}
        }
        waitForContent();mark("single:c1:0");tab("Mi lista")
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_notes"))
        compose.onNodeWithTag("confession_notes").performScrollTo().performTextInput("RESTORATION-SECRET")
        val saved = compose.runOnIdle { requireNotNull(registry).performSave().toString() }
        assertFalse(saved.contains("RESTORATION-SECRET")); assertFalse(saved.contains("single:c1:0"))
        restorer.emulateSavedInstanceStateRestore()
        compose.waitUntil(10_000) {compose.onAllNodesWithTag("confession_empty_list").fetchSemanticsNodes().isNotEmpty()}
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_notes"))
        compose.onNodeWithTag("confession_notes").performScrollTo().assertTextEquals("")
    }
    @Test fun spiritualLifeProvidesTheSameConfessionEntryAndGuideShowsRealPrayerSources() {
        val store=UserPreferencesStore(app);val prefs=runBlocking {store.preferences.first()}.copy(language=AppLanguage.ES,hasChosenLanguage=true)
        val database=Room.inMemoryDatabaseBuilder(app,SanctaFidesDatabase::class.java).allowMainThreadQueries().build().also {db=it}
        val repository=CatholicDataRepository(app).apply {setLanguage(AppLanguage.ES)}.also {repo=it}
        val narrator=LiturgicalTtsManager(app).also {tts=it}
        compose.setContent {SanctaFidesTheme(reduceMotion=true) {CompositionLocalProvider(LocalInspectionMode provides true) {
            MainApp(repository,database.dao(),narrator,store,prefs,initialDestination=AppDestination.SPIRITUAL_LIFE)
        }}}
        compose.onNodeWithTag("spiritual_confession_entry").performScrollTo().assertHasClickAction()
            .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        waitForContent();tab("Sacramento")
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_guide"))
        compose.onNodeWithTag("confession_guide").assertExists()
        compose.onNodeWithTag("confession_screen").performScrollToNode(hasTestTag("confession_prayer_source_senor_mio_jesucristo"))
        compose.onNodeWithTag("confession_prayer_source_senor_mio_jesucristo").assertTextContains("Arquidiócesis de Monterrey",substring=true)
    }
}
