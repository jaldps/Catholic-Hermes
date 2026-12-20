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
import com.example.data.local.SanctaFidesDatabase
import com.example.data.local.UserPrayerStatsEntity
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.NovenaCatalog
import com.example.data.repository.dayNumbers
import com.example.ui.screens.PrayersAndNovenasScreen
import com.example.ui.theme.SanctaFidesTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class NovenaFinishTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val db by lazy { Room.inMemoryDatabaseBuilder(app, SanctaFidesDatabase::class.java).allowMainThreadQueries().build() }
    private val dao get() = db.dao()
    private val repo by lazy { CatholicDataRepository(app) }
    private val voice by lazy { LiturgicalTtsManager(app) }
    private val id = "novena-a-la-divina-misericordia"
    private val required by lazy { NovenaCatalog.default.allNovenas.first { it.id == id }.dayNumbers().toSet() }
    private val stats = UserPrayerStatsEntity(rosariesPrayed = 5, novenasCompleted = 2)

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        runBlocking { PersonalDataCommands.awaitIdle() }
        voice.release()
        repo.close()
        db.close()
    }

    private fun open(count: Int) {
        runBlocking {
            dao.saveUserStats(stats)
            required.take(count).forEach { dao.setNovenaDay(id, it, true, required) }
        }
        compose.setContent {
            SanctaFidesTheme {
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    PrayersAndNovenasScreen(repo, voice, AppLanguage.ES, dao = dao, initialNovenaId = id)
                }
            }
        }
        val tag = if (count > 0) "finish_novena_button" else "novena_start_button"
        compose.waitUntil(20_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
        if (count > 0) {
            compose.onNodeWithTag(tag).performScrollTo().performClick()
            compose.onNodeWithTag("finish_novena_dialog").assertExists()
        }
    }

    private fun confirm() {
        compose.onNodeWithTag("finish_novena_dialog_confirm").performClick()
        runBlocking { PersonalDataCommands.awaitIdle() }
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Comenzar novena").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("finish_novena_button").assertDoesNotExist()
        runBlocking {
            assertTrue(dao.novenaDaysOnce(id).isEmpty())
            assertEquals(0, dao.getNovenaProgress(id)?.currentDay)
        }
    }

    @Test fun partialLeavesProgressWithoutCounting() {
        open(3)
        confirm()
        assertEquals(stats, runBlocking { dao.getUserStats().first() })
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("novena_index").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("En curso").assertDoesNotExist()
    }

    @Test fun completeCountsOnlyOnce() {
        open(required.size)
        confirm()
        runBlocking {
            dao.finishNovena(id, required)
            assertEquals(stats.copy(novenasCompleted = 3), dao.getUserStats().first())
        }
    }

    @Test fun cancelKeepsProgress() {
        open(3)
        compose.onNodeWithTag("finish_novena_dialog_dismiss").performClick()
        compose.onNodeWithTag("finish_novena_dialog").assertDoesNotExist()
        runBlocking {
            PersonalDataCommands.awaitIdle()
            assertEquals(3, dao.novenaDaysOnce(id).size)
            assertEquals(stats, dao.getUserStats().first())
        }
    }

    @Test fun noButtonBeforeStarting() {
        open(0)
        compose.onNodeWithTag("finish_novena_button").assertDoesNotExist()
    }
}
