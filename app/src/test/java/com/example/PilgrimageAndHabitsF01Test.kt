package com.example

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.PilgrimageAndHabitsScreen
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class PilgrimageAndHabitsF01Test {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private lateinit var context: Application
    private lateinit var repository: CatholicDataRepository

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext<Application>()
        repository = CatholicDataRepository(context)
    }

    @After fun tearDown() {
        repository.close()
    }

    @Test fun catalogHasFiveShrinesWithDocumentaryRecord() {
        val shrines = repository.globalPilgrimages
        assertEquals(5, shrines.size)
        assertTrue(shrines.map { it.id }.containsAll(
            listOf("vatican", "holy_sepulchre", "fatima", "lourdes", "santiago")
        ))
        shrines.forEach { shrine ->
            val es = shrine.plenaryIndulgenceNote.get(AppLanguage.ES)
            assertTrue(es.contains("Ficha documental"))
            assertTrue(es.contains("1471"))
            assertTrue(es.contains("pregunta 70"))
            assertFalse(es.lowercase().contains("plenaria que ofrecen"))
            assertFalse(es.lowercase().contains("obtenida"))
        }
    }

    @Test fun introAndIndulgenceLabelDoNotPromiseGuarantee() {
        compose.setContent {
            SanctaFidesTheme {
                PilgrimageAndHabitsScreen(repository, AppLanguage.ES)
            }
        }
        compose.onNodeWithText("Historia y orientación para tu peregrinación").assertIsDisplayed()
        compose.onNodeWithText("Sobre las indulgencias").assertIsDisplayed()
        compose.onNodeWithTag("shrine_card_vatican").performClick()
        compose.onNodeWithText("Sobre las indulgencias").assertIsDisplayed()
    }
}