package com.example.screenshots

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.SemanticsActions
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

    private fun capture(dark: Boolean, variant: String? = null) {
        val requested = System.getProperty("shots.only") ?: return
        if (variant != null && requested !in setOf("t071revision4", "t071revision5", "t071revision6")) return
        if (requested in setOf("t071revision5", "t071revision6") && variant !in setOf("t071night4tablet", "t071night4compact")) return
        val screen = if (requested in setOf("t071revision4", "t071revision5", "t071revision6")) variant ?: "t071night4" else requested
        if (screen !in setOf("t071prayer", "t071novena", "t071night", "t071novena266", "t071night4", "t071night4tablet", "t071night4compact", "t071novena4")) return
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
        val office = androidx.compose.runtime.mutableIntStateOf(if (screen == "t071night4compact" || requested == "t071revision6") 1 else 0)
        val folder = if (requested == "t071revision6") {
            if (screen == "t071night4tablet") "revision-6/tableta" else "revision-6/estrecho"
        } else if (requested == "t071revision5") {
            if (screen == "t071night4tablet") "revision-5/tableta" else "revision-5/estrecho"
        } else when (screen) {
            "t071prayer" -> "revision-3/lector-oracion"
            "t071novena", "t071novena266" -> "revision-3/dia-novena"
            "t071night4" -> "revision-4/noche"
            "t071night4tablet" -> "revision-4/tableta"
            "t071night4compact" -> "revision-4/estrecho"
            "t071novena4" -> "revision-4/dia-novena"
            else -> "noche"
        }
        val suffix = "${if (dark) "noche" else "dia"}_${(scale * 100).toInt()}"
        val width = when (screen) { "t071night4tablet" -> 800; "t071night4compact" -> 320; else -> 411 }
        val height = when (screen) { "t071novena266", "t071night4" -> 1800; "t071night4tablet" -> 1280; "t071night4compact" -> 740; else -> 891 }
        fun shot(name: String) = landscapeCapture(compose, compose.activity, width, height,
            File("build/screenshots/t071/$folder/${name}_$suffix.png"))
        try {
            landscapeViewport(compose, compose.activity, width, height)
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
                                        "t071novena", "t071novena4" -> "novena-a-cristo-rey"
                                        "t071novena266" -> "novena-a-nuestra-senora-de-chiquinquira"
                                        else -> null
                                    },
                                    initialNovenaDay = if (screen.startsWith("t071novena")) 1 else null,
                                    initialTab = when {
                                        screen.startsWith("t071night") -> com.example.ui.screens.PrayersSegment.NIGHT
                                        screen.startsWith("t071novena") -> 1
                                        else -> 0
                                    },
                                    initialNightOfficeTab = office.intValue)
                            }
                        }
                    }
                }
            }
            compose.waitForIdle()
            if (requested == "t071revision6") {
                fun checkAlignment(title: String, eyebrow: String, intro: String) {
                    val left = compose.onNodeWithText(intro).fetchSemanticsNode().boundsInRoot.left
                    for (label in listOf(title, eyebrow)) {
                        val actual = compose.onNode(hasText(label) and !hasTestTag("app_bar_title"))
                            .fetchSemanticsNode().boundsInRoot.left
                        check(kotlin.math.abs(actual - left) <= 1f) {
                            "Header text '$label' starts at $actual instead of $left"
                        }
                    }
                }
                compose.onNodeWithTag("night_examen_reader").assertExists()
                checkAlignment("Examen ignaciano", "Examen de conciencia",
                    "Cinco pasos de San Ignacio para revisar el día ante Dios.")
                shot("examen")
                compose.runOnIdle { office.intValue = 2 }
                compose.onNodeWithTag("night_traditional_reader").assertExists()
                checkAlignment("Oración tradicional", "Oración de la noche",
                    "Nueve oraciones sencillas antes de dormir, de la señal de la cruz a la acción de gracias por el día.")
                shot("tradicional")
                return
            }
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
                "t071novena4" -> {
                    compose.waitUntil(20_000) { compose.onAllNodesWithTag("novena_day_reader").fetchSemanticsNodes().isNotEmpty() }
                    compose.onNodeWithTag("novena_day_reader").performScrollToIndex(4)
                    Thread.sleep(2500)
                    compose.waitForIdle()
                    shot("encuadre")
                }
                "t071night4", "t071night4tablet", "t071night4compact" -> {
                    if (screen != "t071night4compact") {
                        val compline = compose.onNodeWithTag("night_compline_reader")
                        compline.assertExists()
                        shot("completas")
                        if (screen == "t071night4") {
                            compose.onAllNodesWithContentDescription("Ver Latín").onFirst()
                                .performSemanticsAction(SemanticsActions.OnClick)
                            compose.onNodeWithContentDescription("Ocultar Latín").assertExists()
                            shot("latin")
                            // header, selection note, parts 1 through 8.
                            compline.performScrollToIndex(5)
                            compose.onNodeWithText("Extracto del salmo").assertExists()
                            shot("salmo")
                            compline.performScrollToIndex(9)
                            compose.onNodeWithTag("marian_antiphon_picker").assertExists()
                            shot("antifona")
                        }
                        compose.runOnIdle { office.intValue = 1 }
                    }
                    val examen = compose.onNodeWithTag("night_examen_reader")
                    examen.assertExists()
                    val counter = compose.onNodeWithTag("night_examen_reader_bar_step")
                    counter.assertTextEquals("Paso 1 de 5")
                    shot("examen")
                    if (screen == "t071night4") {
                        examen.performScrollToIndex(2)
                        compose.onNodeWithTag("night_examen_reader_step_5").assertExists()
                        shot("pasos")
                        examen.performScrollToIndex(1)
                        repeat(5) { i ->
                            counter.assertTextEquals("Paso ${i + 1} de 5")
                            examen.performScrollToIndex(1)
                            compose.onNodeWithTag("night_examen_reader_done")
                                .performSemanticsAction(SemanticsActions.OnClick)
                            compose.waitForIdle()
                        }
                        examen.performScrollToIndex(2)
                        compose.onNodeWithTag("night_examen_reader_complete").assertExists()
                        shot("examen_completado")
                    } else if (requested == "t071revision5" && screen == "t071night4tablet") {
                        repeat(5) { i ->
                            counter.assertTextEquals("Paso ${i + 1} de 5")
                            examen.performScrollToIndex(1)
                            compose.onNodeWithTag("night_examen_reader_done")
                                .performSemanticsAction(SemanticsActions.OnClick)
                            compose.waitForIdle()
                        }
                        examen.performScrollToIndex(2)
                        compose.onNodeWithTag("night_examen_reader_complete").assertExists()
                        shot("examen_completado")
                    } else {
                        compose.onNodeWithTag("examen_tts_button_transport_next")
                            .performSemanticsAction(SemanticsActions.OnClick)
                        counter.assertTextEquals("Paso 2 de 5")
                        shot("examen_paso2")
                        if (requested == "t071revision5") {
                            examen.performScrollToIndex(7)
                            val last = compose.onNodeWithTag("night_examen_reader_step_5").assertIsDisplayed()
                            val bar = compose.onNodeWithTag("examen_tts_button").fetchSemanticsNode().boundsInRoot
                            check(last.fetchSemanticsNode().boundsInRoot.bottom <= bar.top) {
                                "The last step must scroll above the measured reading bar"
                            }
                            shot("final_lista")
                        }
                    }
                    compose.runOnIdle { office.intValue = 2 }
                    compose.onNodeWithTag("night_traditional_reader").assertExists()
                    compose.onNodeWithTag("night_traditional_reader_bar_step").assertTextEquals("Paso 1 de 9")
                    shot("tradicional")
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
    @Test fun diaTablet() = capture(false, "t071night4tablet")
    @Test fun nocheTablet() = capture(true, "t071night4tablet")
    @Test fun diaCompacto() = capture(false, "t071night4compact")
    @Test fun nocheCompacto() = capture(true, "t071night4compact")
    @Test fun diaNovena() = capture(false, "t071novena4")
    @Test fun nocheNovena() = capture(true, "t071novena4")
}
