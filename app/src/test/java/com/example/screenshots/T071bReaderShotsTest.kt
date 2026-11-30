package com.example.screenshots

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.landscapeCapture
import com.example.landscapeViewport
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.ui.AppDestination
import com.example.ui.design.AppIcons
import com.example.ui.design.AppNavItem
import com.example.ui.design.AppScaffold
import com.example.ui.design.LocalPreferencesStore
import com.example.ui.screens.PrayersAndNovenasScreen
import com.example.ui.theme.SanctaFidesTheme
import com.example.ui.theme.DesignLanguage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Capture-only fixture using the real deep-link routes, real bundled text and in-memory progress. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class T071bReaderShotsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun capture(dark: Boolean) {
        val screen = System.getProperty("shots.only") ?: return
        if (screen !in setOf("t071prayer", "t071novena", "t071night", "t071novena266")) return
        val scale = System.getProperty("shots.scale")?.toFloatOrNull() ?: 1f
        val lang = AppLanguage.ES
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repo = CatholicDataRepository(context).apply { setLanguage(lang) }
        val database = Room.inMemoryDatabaseBuilder(context, SanctaFidesDatabase::class.java).allowMainThreadQueries().build()
        val narrator = LiturgicalTtsManager(context)
        val store = UserPreferencesStore(context)
        runBlocking {
            store.setLanguage(lang)
            store.setFontSizeScale(scale)
        }
        val office = androidx.compose.runtime.mutableIntStateOf(0)
        val folder = when (screen) {
            "t071prayer" -> "revision-3/lector-oracion"
            "t071novena", "t071novena266" -> "revision-3/dia-novena"
            else -> "noche"
        }
        val suffix = "${if (dark) "noche" else "dia"}_${(scale * 100).toInt()}"
        val height = if (screen == "t071novena266") 1800 else 891
        fun shot(name: String) = landscapeCapture(compose, compose.activity, 411, height,
            File("build/screenshots/t071/$folder/${name}_$suffix.png"))
        try {
            landscapeViewport(compose, compose.activity, 411, height)
            compose.setContent {
                SanctaFidesTheme(designLanguage = DesignLanguage.CATHOLIC1.id, darkModeSetting = if (dark) "DARK" else "LIGHT", fontScale = scale, reduceMotion = true) {
                    CompositionLocalProvider(LocalInspectionMode provides true, LocalPreferencesStore provides store) {
                        val items = AppDestination.tabs.map { d ->
                            val (outline, solid) = AppIcons.pair(d.iconSlot)
                            AppNavItem(d.tabLabel(lang), outline, solid, d.tag, d.compactTabLabel(lang))
                        }
                        AppScaffold("Orar", items, AppDestination.tabs.indexOf(AppDestination.PRAYERS), {}) {
                            key(office.intValue) {
                                PrayersAndNovenasScreen(repo, narrator, lang, dao = database.dao(),
                                    initialPrayerId = if (screen == "t071prayer") "our_father" else null,
                                    initialNovenaId = when (screen) {
                                        "t071novena" -> "novena-a-cristo-rey"
                                        "t071novena266" -> "novena-a-nuestra-senora-de-chiquinquira"
                                        else -> null
                                    },
                                    initialNovenaDay = if (screen.startsWith("t071novena")) 1 else null,
                                    initialTab = when (screen) { "t071night" -> 2; "t071novena", "t071novena266" -> 1; else -> 0 },
                                    initialNightOfficeTab = office.intValue)
                            }
                        }
                    }
                }
            }
            compose.waitForIdle()
            when (screen) {
                "t071prayer" -> {
                    compose.onNodeWithTag("prayer_detail_our_father").assertExists()
                    compose.onNodeWithTag("nav_bible").assertDoesNotExist()
                    shot("padrenuestro")
                    compose.onNodeWithTag("prayer_text_settings").performClick()
                    shot("texto")
                }
                "t071novena" -> {
                    compose.waitUntil(20_000) { compose.onAllNodesWithTag("novena_day_reader").fetchSemanticsNodes().isNotEmpty() }
                    shot("dia")
                    // Christ the King day 1: hero, day strip, reading sheet, completion, art.
                    compose.onNodeWithTag("novena_day_reader").performScrollToIndex(3)
                    compose.onNodeWithTag("complete_novena_day_button").assertIsDisplayed()
                    Thread.sleep(2500) // Bundled art is decoded on the asset dispatcher.
                    compose.waitForIdle()
                    shot("final")
                    compose.onNodeWithTag("complete_novena_day_button").performClick()
                    compose.waitUntil(20_000) { compose.onAllNodesWithText("Deshacer día").fetchSemanticsNodes().isNotEmpty() }
                    compose.onNodeWithTag("novena_day_reader").performScrollToIndex(4)
                    compose.waitForIdle()
                    shot("rezado")
                }
                "t071novena266" -> {
                    compose.waitUntil(20_000) { compose.onAllNodesWithTag("novena_day_reader").fetchSemanticsNodes().isNotEmpty() }
                    shot("chiquinquira")
                }
                else -> {
                    compose.onNodeWithTag("night_compline_reader").assertExists()
                    shot("completas")
                    compose.runOnIdle { office.intValue = 1 }
                    compose.onNodeWithTag("night_examen_reader").assertExists()
                    shot("examen")
                    compose.runOnIdle { office.intValue = 2 }
                    compose.onNodeWithTag("night_traditional_reader").assertExists()
                    shot("tradicional")
                }
            }
        } finally {
            runBlocking { PersonalDataCommands.awaitIdle() }
            narrator.release(); repo.close(); database.close()
        }
    }
    @Test fun dia() = capture(false)
    @Test fun noche() = capture(true)
}
