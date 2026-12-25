package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.backup.OratoryBackup
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.LiturgicalServiceGuidance
import com.example.data.models.AppLanguage
import com.example.data.notices.MercyNovenaInvitation
import com.example.data.search.SearchText
import com.example.ui.design.AppSheet
import com.example.ui.screens.SpeechQueue
import com.example.ui.screens.rememberSpeechQueue
import com.example.ui.theme.SanctaFidesTheme
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The audit corrections of 2.7.8, one or two checks each. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class Corrections278Test {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var engine: LiturgicalTtsManager? = null
    @After fun close() { compose.runOnUiThread { compose.activity.setContent {} }; compose.waitForIdle(); engine?.release() }

    // ---- PRIV-02
    private lateinit var queue: SpeechQueue
    @Composable private fun Reader(tts: LiturgicalTtsManager) { val q = rememberSpeechQueue(tts); SideEffect { queue = q } }

    @Test fun aRecreatedScreenKeepsReadingTheSamePassageWithoutStartingAgain() {
        val tts = readyNarrator(ApplicationProvider.getApplicationContext<Application>(), AppLanguage.ES).also { engine = it }
        compose.runOnUiThread { compose.activity.setContent { Reader(tts) } }
        compose.waitForIdle()
        compose.runOnUiThread { queue.play("bible:1", listOf("Primero", "Segundo"), title = "Génesis 1"); Snapshot.sendApplyNotifications() }
        compose.waitUntil(10_000) { tts.isPlaying.value }
        val playing = queue
        val stops = tts.stopCount.value
        // The rotation: the old screen goes away, the new one is composed against the same voice.
        compose.runOnUiThread { tts.recreating = { true }; compose.activity.setContent {} }
        compose.waitForIdle()
        assertTrue(tts.isPlaying.value)
        compose.runOnUiThread { tts.recreating = { false }; compose.activity.setContent { Reader(tts) } }
        compose.waitForIdle()
        assertSame(playing, queue)
        assertTrue(queue.isPlaying("bible:1")); assertEquals(0, queue.index)
        assertTrue(tts.isPlaying.value); assertEquals(stops, tts.stopCount.value)
        // Really leaving still silences it.
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        assertFalse(tts.isPlaying.value)
    }

    @Test fun theSessionGivesARecreatedActivityTheSameVoiceAndANewOneAfterRestoring() {
        val session = AppSession(ApplicationProvider.getApplicationContext<Application>())
        val voice = session.ttsManager; val repository = session.repository
        assertSame(voice, session.ttsManager); assertSame(repository, session.repository)
        session.renew()
        assertTrue(voice !== session.ttsManager); assertTrue(repository !== session.repository)
        session.renew()
    }

    // ---- MISA-05
    @Test fun saturdaysAndEvesOfHolyDaysAnnounceTheEveningMass() {
        fun note(y: Int, m: Int, d: Int) = LiturgicalServiceGuidance.anticipatedMass(CalendarDate(y, m, d))
        assertTrue(note(2026, 10, 24)!!.es.contains("la del domingo"))
        assertFalse(note(2026, 10, 24)!!.es.contains("vigilia"))
        assertTrue(note(2026, 12, 24)!!.es.contains("lecturas propias"))
        assertTrue(note(2028, 12, 24)!!.es.contains("de mañana")) // a Sunday, but Christmas Eve
        assertTrue(note(2026, 5, 23)!!.en.contains("Vigil Mass")) // Pentecost
        assertTrue(note(2026, 12, 7)!!.es.contains("Si es día de precepto en tu país"))
        assertTrue(note(2027, 6, 28)!!.es.contains("lecturas propias")) // Saints Peter and Paul
        assertFalse(note(2026, 5, 13)!!.es.contains("lecturas propias")) // the Ascension
        assertNotNull(note(2026, 4, 11)) // Saturday of the Easter octave
        assertNull(note(2026, 4, 3)); assertNull(note(2026, 4, 4)) // Good Friday, Holy Saturday
        assertNull(note(2026, 10, 21)); assertNull(note(2026, 10, 25)) // a Wednesday, a Sunday
        assertNull(note(2026, 8, 15)) // the Assumption on a Saturday
    }

    // ---- CAL-01
    @Test fun anUnfinishedNovenaOfAnotherSeasonDoesNotSilenceTheReminder() {
        val now = 1_800_000_000_000L; val day = 86_400_000L
        assertFalse(MercyNovenaInvitation.isRecent(now - 200 * day, now - 195 * day, now))
        assertTrue(MercyNovenaInvitation.isRecent(now - 200 * day, now - 2 * day, now))
        assertTrue(MercyNovenaInvitation.isRecent(now - 3 * day, null, now))
        assertFalse(MercyNovenaInvitation.isRecent(0L, null, now))
    }

    // ---- CAL-03
    @Test fun onlyTheFormOfAddressIsOptional() {
        assertEquals(listOf("rita"), SearchText.withoutHonorifics(listOf("santa", "rita")))
        assertNull(SearchText.withoutHonorifics(listOf("santa")))
        assertNull(SearchText.withoutHonorifics(listOf("rita", "casia")))
    }

    // ---- PRIV-07
    @Test fun combiningKeepsThisPhonesOratoryAndAddsTheAmbiencesItLacks() {
        val merged = JSONObject(OratoryBackup.merge(
            """{"v":2,"kind":1,"favs":["a"],"ambiences":[{"name":"Noche","kind":1}]}""",
            """{"v":2,"kind":3,"favs":["a","b"],"ambiences":[{"name":"noché","kind":3},{"name":"Alba","kind":2}]}"""))
        assertEquals(1, merged.getInt("kind"))
        assertEquals(2, merged.getJSONArray("ambiences").length())
        assertEquals(1, merged.getJSONArray("ambiences").getJSONObject(0).getInt("kind"))
        assertEquals("""["a","b"]""", merged.getJSONArray("favs").toString())
        assertTrue(JSONObject(OratoryBackup.markToJoin("""{"kind":2}""")).getBoolean("join"))
        assertEquals("{}", OratoryBackup.merge("roto", "{}")); assertEquals("{}", OratoryBackup.merge("{}", "roto"))
    }

    // ---- UI-02
    @Test fun aPortraitSheetStandsOnTheKeyboard() {
        compose.runOnUiThread {
            compose.activity.setContent {
                SanctaFidesTheme(reduceMotion = true) {
                    CompositionLocalProvider(LocalInspectionMode provides true) {
                        AppSheet(onDismiss = {}, title = "Victoria", tag = "sheet", footer = { Text("Guardar", Modifier.testTag("save")) }) {
                            BasicTextField("nota", {}, Modifier.testTag("note"))
                            Box(Modifier.fillMaxWidth().height(500.dp))
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        val closed = compose.onNodeWithTag("save").fetchSemanticsNode().boundsInRoot
        compose.runOnUiThread { LandscapeInsetsHarness.dispatch(compose.activity, 891, ime = true) }
        compose.waitForIdle()
        val density = compose.activity.resources.displayMetrics.density
        val keyboardTop = (891 - 891 * 0.56f) * density
        val save = compose.onNodeWithTag("save").fetchSemanticsNode().boundsInRoot
        assertTrue("$closed → $save, keyboard at $keyboardTop", save.bottom <= keyboardTop && keyboardTop - save.bottom < 24 * density)
        compose.onNodeWithTag("note").assertIsDisplayed()
        assertTrue(compose.onNodeWithTag("sheet").fetchSemanticsNode().boundsInRoot.top >= 24 * density)
    }
}
