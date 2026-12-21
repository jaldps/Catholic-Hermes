package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.SaintsScreen
import com.example.data.repository.OccasionGroup
import com.example.data.repository.PrayerOccasionsCatalog
import com.example.data.repository.SaintsCatalog
import com.example.data.liturgy.LiturgicalCalendar
import com.example.ui.screens.prayersForSaint
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class SaintPrayerTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val repo by lazy { CatholicDataRepository(compose.activity.applicationContext) }

    @After fun close() = repo.close()

    @Test fun onlyExplicitAssociationsWithAvailableContentInEachLanguage() {
        val prayers = repo.vaticanPrayers
        for (lang in AppLanguage.entries) {
            fun ids(key: String) = prayersForSaint(key, lang, prayers).map { it.id }
            assertEquals(listOf("prayer_to_st_rita"), ids("rita_of_cascia_religious"))
            assertEquals(listOf("st_jude_thaddeus"), ids("simon_and_jude_apostles"))
            assertEquals("st_joseph", ids("joseph_spouse_of_mary").first())
            assertTrue(ids("thomas_aquinas_priest").size > 1)
            assertTrue(ids("rita").isEmpty())
            val occasions = PrayerOccasionsCatalog.default.occasions.filter { it.group == OccasionGroup.SAINT }
            for (occasion in occasions) for (id in occasion.calendar) {
                val key = LiturgicalCalendar.sanctoralAliases[id] ?: id
                assertTrue("Missing profile: $key", key in SaintsCatalog.default.byKey)
                assertTrue("Missing prayers for $key in $lang", ids(key).containsAll(occasion.prayerIds))
            }
            assertTrue(prayersForSaint("rita_of_cascia_religious", lang, prayers.filterNot { it.id == "prayer_to_st_rita" }).isEmpty())
        }
    }

    @Test fun unlinkedSaintHasNoEmptyAction() {
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                SaintsScreen(AppLanguage.EN, initialKey = "agnes_of_rome_virgin", prayers = repo.vaticanPrayers, onOpenPrayer = {})
            }
        }
        compose.onNodeWithTag("saint_detail").assertExists()
        compose.onNodeWithTag("saint_pray").assertDoesNotExist()
    }

    @Test @Config(qualifiers = "w891dp-h411dp-land-xhdpi")
    fun landscapeUsesTheSelectedProfileAndPortugueseLabel() {
        var opened: String? = null
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true, fontScale = 1.3f) {
                SaintsScreen(AppLanguage.PT, initialKey = "simon_and_jude_apostles",
                    prayers = repo.vaticanPrayers, onOpenPrayer = { opened = it })
            }
        }
        compose.onNodeWithTag("saint_pray").performScrollTo().assertIsDisplayed().assertTextContains("Rezar").performClick()
        assertEquals("st_jude_thaddeus", opened)
    }

    @Test fun restoringTheChoosersStateDoesNotOpenAPrayerByItself() {
        val state = androidx.compose.ui.test.junit4.StateRestorationTester(compose)
        val opened = mutableListOf<String>()
        state.setContent {
            SanctaFidesTheme(reduceMotion = true, fontScale = 1.3f) {
                SaintsScreen(AppLanguage.EN, initialKey = "thomas_aquinas_priest",
                    prayers = repo.vaticanPrayers, onOpenPrayer = { opened.add(it) })
            }
        }
        compose.onNodeWithTag("saint_pray").assertTextContains("Pray").performClick()
        compose.onNodeWithTag("saint_prayer_choices").assertExists()
        state.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("saint_prayer_choices").assertExists()
        assertTrue(opened.isEmpty())
        compose.onNodeWithTag("saint_prayer_o_sacrum_convivium").performScrollTo().performClick()
        assertEquals(listOf("o_sacrum_convivium"), opened)
    }
}
