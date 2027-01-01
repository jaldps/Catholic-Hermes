package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.AmbienceChannel
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.OratoryAmbience
import com.example.data.audio.OratoryCompany
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.models.RosaryMysteryType
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.AppDestination
import com.example.ui.MainApp
import com.example.ui.screens.Devotion
import com.example.ui.screens.RosarySession
import com.example.ui.screens.RosarySessionStore
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The whole app as a phone has it, with its motion and a finger: by candlelight «Siguiente» goes on. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class CandlelightStepsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()

    @After fun silence() { OratoryAmbience.off(); OratoryAmbience.chooseCompany(OratoryCompany.HEADER) }

    private fun pass(millis: Long) { repeat((millis / 100).toInt().coerceAtLeast(1)) { compose.mainClock.advanceTimeBy(100); org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); Thread.sleep(5) } }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun until(tag: String) { repeat(100) { if (has(tag)) return; pass(200) }; fail("no $tag") }
    private fun title() = compose.onAllNodesWithTag("candlelight_title", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.config?.getOrNull(SemanticsProperties.Text)?.joinToString("")
        .let { it + " / " + compose.onAllNodesWithTag("candlelight_count", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.config?.getOrNull(SemanticsProperties.Text)?.joinToString("") }
    private fun press(key: String) {
        compose.onNodeWithTag(key).performTouchInput { down(center) }; pass(100)
        compose.onNodeWithTag(key).performTouchInput { up() }; pass(1200)
    }

    /** Goes on until [steps] other pages have been seen, then back, to the start and back again. */
    private fun go(steps: Int) {
        until("candlelight"); pass(1500)
        val first = title()
        val seen = mutableListOf(first)
        repeat(steps * 3) { if (seen.size <= steps) { press("candlelight_step_next"); title().let { if (it != seen.last()) seen += it } } }
        println("SEEN $seen")
        assertEquals("«Siguiente» goes on: $seen", steps + 1, seen.size)
        press("candlelight_step_previous"); if (title() == seen.last()) press("candlelight_step_previous")
        assertEquals("«Anterior» goes back", seen[seen.size - 2], title())
        // The candle's own controls have the same step in hand.
        press("candlelight_candle"); press("candlelight_next")
        assertEquals("and so do the candle's controls", seen.last(), title())
        pass(8_000)
        press("candlelight_step_restart")
        assertEquals("«Volver al inicio» goes to the start", first, title())
        press("candlelight_step_undo")
        assertEquals("and «Deshacer» returns", seen.last(), title())
    }

    private fun light() {
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread {
            OratoryAmbience.chooseCompany(OratoryCompany.CANDLELIGHT)
            OratoryAmbience.set("candle", AmbienceChannel("candle", 60, true)); OratoryAmbience.resume()
        }
    }

    private fun launch(destination: AppDestination, lit: Boolean = true) {
        val store = UserPreferencesStore(app)
        val repository = CatholicDataRepository(app).apply { setLanguage(AppLanguage.ES) }
        val database = Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build()
        val prefs = runBlocking { store.setLanguage(AppLanguage.ES); store.preferences.first() }.copy(language = AppLanguage.ES, hasChosenLanguage = true)
        OratoryAmbience.audible = false
        if (lit) light()
        compose.runOnUiThread { compose.activity.setContent { SanctaFidesTheme(reduceMotion = false) {
            MainApp(repository, database.dao(), LiturgicalTtsManager(app), store, prefs, initialDestination = destination)
        } } }
        pass(1000)
    }

    private fun chaplet(devotion: Devotion, id: String? = null) {
        RosarySessionStore.save(app, RosarySession(devotion = devotion, chapletId = id), RosaryMysteryType.JOYFUL)
        launch(AppDestination.ROSARY)
    }

    /** Completing the day is a toggle: if it did not show, a second tap would undo it. */
    @Test fun aNovenaDayCompletedByCandlelightShowsIt() {
        // Until the day is open nothing burns, and the clock may run by itself: a list cannot be searched with it stopped.
        launch(AppDestination.PRAYERS, lit = false)
        fun act(what: SemanticsMatcher) { compose.onAllNodes(what)[0].performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); pass(1000) }
        act(hasTestTag("prayers_segment_novenas")); until("novena_index")
        val card = hasTestTag("novena_card_novena-a-san-jose")
        compose.onNodeWithTag("novena_index").performScrollToNode(card)
        act(hasClickAction() and (card or hasAnyAncestor(card))); until("novena_start_button"); act(hasTestTag("novena_start_button"))
        light(); until("candlelight")
        var taps = 0
        while (taps++ < 60 && !(has("candlelight_complete_day") && compose.onNodeWithTag("candlelight_complete_day").getUnclippedBoundsInRoot().top < 500.dp)) {
            compose.onNodeWithTag("candlelight").performTouchInput { down(androidx.compose.ui.geometry.Offset(centerX, height * 0.4f)); up() }; pass(700)
        }
        println("TAPS $taps")
        act(hasTestTag("candlelight_complete_day"))
        repeat(20) { if (has("candlelight_complete_day")) pass(200) }
        compose.onNodeWithTag("candlelight_complete_day").assertDoesNotExist()
        compose.onNode(hasText("Día 1 rezado") and hasAnyAncestor(hasTestTag("candlelight"))).assertExists()
    }

    @Test fun theRosaryGoesOn() { launch(AppDestination.ROSARY); go(5) }
    @Test fun soDoesTheDivineMercyChaplet() { chaplet(Devotion.MERCY); go(5) }
    @Test fun andAnyOtherChaplet() { chaplet(Devotion.OTHER, "guadalupe-coronilla"); go(4) }
}
