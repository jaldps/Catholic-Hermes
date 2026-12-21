package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.PilgrimageAndHabitsData
import com.example.ui.screens.PILGRIMAGE_TAB_SHRINES
import com.example.ui.screens.PilgrimageAndHabitsScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * F01 of docs/projects/vida-catolica: the shrine list no longer promises an indulgence by its intro, label or icon,
 * and each of the five shrines states the concession documented for it (Enchiridion Indulgentiarum, 4th ed., grant 33)
 * before the general conditions, in three languages, with no internal review notes on screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class PilgrimageAndHabitsF01Test {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repo: CatholicDataRepository? = null
    @After fun close() { repo?.close() }

    private val ids = listOf("rome_vatican", "holy_sepulchre", "fatima_sanctuary", "lourdes_sanctuary", "santiago_compostela")
    private val clause = mapOf(
        "rome_vatican" to "§ 1, 1", "holy_sepulchre" to "§ 1, 2", "fatima_sanctuary" to "§ 1, 2",
        "lourdes_sanctuary" to "§ 1, 2", "santiago_compostela" to "§ 1, 3"
    )

    @Test fun everyShrineStatesItsDocumentedGrantThenTheGeneralConditionsInThreeLanguages() {
        val shrines = PilgrimageAndHabitsData.globalPilgrimages
        assertEquals(ids, shrines.map { it.id })
        for (shrine in shrines) for (language in AppLanguage.entries) {
            val note = shrine.plenaryIndulgenceNote.get(language)
            val where = "${shrine.id}/${language.code}"
            assertTrue(where, note.contains("Enchiridion"))
            assertTrue(where, note.contains("1999"))
            assertTrue(where, note.contains("33"))
            assertTrue(where, note.contains(clause.getValue(shrine.id)))
            assertTrue(where, note.contains("1471"))
            // The documented grant comes first, the general conditions after it.
            assertTrue(where, note.indexOf("Enchiridion") < note.indexOf("1471"))
            // No internal review notes on screen, and nothing that reads as a record of an indulgence obtained.
            for (internal in listOf("Ficha documental", "Documentary record", "Registro documental", "decision:", "decisión:", "q70"))
                assertFalse("$where: $internal", note.contains(internal))
            assertFalse(where, note.lowercase().contains("obtenida") || note.lowercase().contains("obtained") || note.lowercase().contains("obtida"))
        }
        // A temporary jubilee is not made permanent.
        assertTrue(shrines.last().plenaryIndulgenceNote.es.contains("temporal"))
    }

    @Test fun theListIntroAndTheDetailLabelPromiseNothing() {
        val repository = CatholicDataRepository(saintsCatalog = saintsFixtureCatalog("[]")).also { repo = it }
        compose.setContent {
            SanctaFidesTheme(reduceMotion = true) {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    PilgrimageAndHabitsScreen(repository, AppLanguage.ES, initialTab = PILGRIMAGE_TAB_SHRINES)
                }
            }
        }
        fun textShown(text: String) = compose.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        compose.waitUntil(10_000) { textShown("Historia y orientación para tu peregrinación") }
        assertFalse(textShown("Lugares santos, su historia y la indulgencia plenaria que ofrecen."))
        for (id in ids) assertTrue(id, compose.onAllNodesWithTag("shrine_card_$id", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithTag("shrine_card_rome_vatican", useUnmergedTree = true).performClick()
        compose.waitUntil(10_000) { textShown("Sobre las indulgencias") }
        assertFalse(textShown("Indulgencia plenaria"))
    }
}
