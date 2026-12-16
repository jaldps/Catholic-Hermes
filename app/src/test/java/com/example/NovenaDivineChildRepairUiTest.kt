package com.example

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaDivineChildRepairUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    /**
     * The R2 edition asks for one Our Father, one Hail Mary and one Glory Be
     * (paragraph 5) and writes each out in full (paragraphs 6-8). The reader
     * guides them as a single three-step sequence: one of each, never three.
     */
    @Test fun closingPrayersAreOneOfEachWrittenInFull() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.preload(divineChildRitualId)
        val openings = mapOf(
            AppLanguage.ES to listOf("Padre nuestro, que estás", "Dios te salve, María", "Gloria al Padre"),
            AppLanguage.EN to listOf("Our Father", "Hail Mary", "Glory be to the Father"),
            AppLanguage.PT to listOf("Pai Nosso", "Ave Maria", "Glória ao Pai"),
        )
        assertEquals(9, n.days.size)
        for ((lang, starts) in openings) for ((i, d) in n.days.withIndex()) {
            val paragraphs = d.prayer.get(lang).split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
            for (start in starts) assertEquals("${lang.code} day ${i + 1}: $start",
                1, paragraphs.count { it.startsWith(start, ignoreCase = true) })
            val blocks = novenaCountBlocks(n.id, lang, paragraphs)
            assertEquals("${lang.code} day ${i + 1}", listOf(5), blocks.map { it.paragraph })
            assertEquals(3, blocks.single().steps.size)
            assertEquals(listOf(6, 7, 8), blocks.single().writtenParagraphs)
        }
    }

    @Test fun priorContextAndClosingCycleDoNotCompleteTheDay() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.preload(divineChildRitualId)
        val lang = AppLanguage.EN
        val day = mutableStateOf(4)
        val completed = mutableStateOf(emptySet<Int>())
        var narrated = ""
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize().background(LocalAppDesign.current.palette.canvas)) {
                    NovenaDayView(n, lang, day.value, { day.value = it }, completed.value, null,
                        { text, _ -> narrated = text }, {}, { completed.value = completed.value + it })
                }
            }
        }
        compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithTag("novena_day_editorial_note").assertExists()
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.runOnIdle {
            assertEquals(novenaNarrationText(n.id,lang,n.days[3].prayer.en),narrated)
            assertFalse(narrated.contains(n.days[3].editorialNote.en))
            assertTrue(completed.value.isEmpty())
        }
        fun reveal(tag: String): SemanticsNodeInteraction {
            compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag(tag))
            return compose.revealAboveDock(tag).assertIsDisplayed()
        }
        // One action beside each written prayer: Our Father, Hail Mary, Glory Be.
        fun step(i: Int) = "novena_counter_5_step_$i"
        reveal(step(0)).assertTextContains("Count: Our Father · 1 / 3", substring = true).assertIsEnabled()
        reveal(step(1)).assertIsNotEnabled()
        reveal(step(0)).performClick()
        reveal(step(1)).assertTextContains("Count: Hail Mary · 2 / 3", substring = true).performClick()
        restoration.emulateSavedInstanceStateRestore()
        reveal(step(0)).assertTextContains("Prayed: Our Father", substring = true).assertIsNotEnabled()
        reveal(step(1)).assertTextContains("Prayed: Hail Mary", substring = true)
        reveal(step(2)).assertTextContains("Count: Glory Be · 3 / 3", substring = true).performClick()
        reveal(step(2)).assertTextContains("Prayed: Glory Be", substring = true)
        reveal(step(2)).performClick()
        reveal(step(2)).assertTextContains("Count: Glory Be", substring = true)
        compose.runOnIdle { assertTrue(completed.value.isEmpty()); day.value = 8 }
        reveal(step(0)).assertTextContains("Count: Our Father · 1 / 3", substring = true)
        compose.runOnIdle { assertTrue(completed.value.isEmpty()) }
    }
}
