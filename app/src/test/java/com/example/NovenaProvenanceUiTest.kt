package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.example.data.models.*
import com.example.ui.screens.NovenaOverviewView
import com.example.ui.screens.NovenaDayView
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w320dp-h640dp-xhdpi")
class NovenaProvenanceUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun lt(s: String) = LocalizedText(s, s, s)
    private val empty = lt("")
    private fun novena(kind: PromiseKind, commercial: String, pastoral: String) = Novena(
        "fixture", lt("Fixture"), lt("Patron"), lt("Cat"), lt("Desc"), empty, empty,
        listOf(NovenaDay(1, lt("D1"), "Jn 1", lt("m"), lt("p"), lt("i")), NovenaDay(2, lt("D2"), "Jn 2", lt("m"), lt("p"), lt("i"))),
        null, emptyList(),
        NovenaProvenance(
            "fixture", NovenaStatus.TRADITIONAL, lt("Origen"), lt("Historia uno\n\nHistoria dos"), lt("Aprobada"),
            NovenaPromise(kind, lt("Texto promesa"), lt("Atribuida"), lt("Fuente"), lt("Condiciones")),
            lt(commercial), lt(pastoral), listOf("Enchiridion 1999")
        )
    )

    @Test fun titlelessPortraitSheetDelegatesItsCloseAction() {
        val open = androidx.compose.runtime.mutableStateOf(true)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                if (open.value) com.example.ui.design.AppSheet(onDismiss = { open.value = false }, tag = "delegated_sheet") {
                    com.example.ui.components.LumenSheetHeader("Contexto", "Cerrar", { open.value = false }, "delegated_close")
                    androidx.compose.material3.Text("Contenido")
                }
            }
        }
        compose.onNodeWithTag("delegated_sheet").assertIsDisplayed()
        compose.onNodeWithTag("sheet_close").assertDoesNotExist()
        compose.onNodeWithTag("delegated_close").assertIsDisplayed().performClick()
        compose.onNodeWithTag("delegated_sheet").assertDoesNotExist()
    }

    private fun render(identity: String, n: Novena, language: AppLanguage = AppLanguage.ES) {
        compose.setContent {
            SanctaFidesTheme(designLanguage = identity, darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize()) {
                    NovenaOverviewView(n, language, emptySet(), null, {}, {}, {}, 0.dp)
                }
            }
        }
    }

    private fun assertHistoryAndPromise(identity: String) {
        render(identity, novena(PromiseKind.SOURCED, "", ""))
        compose.onNodeWithTag("novena_detail_fixture").performScrollToNode(hasTestTag("novena_history"))
        compose.onNodeWithTag("novena_history").assertExists()
        compose.onNodeWithTag("novena_detail_fixture").performScrollToNode(hasTestTag("novena_promise"))
        compose.onNodeWithTag("novena_promise").assertExists()
        compose.onAllNodesWithTag("novena_commercial_warning").assertCountEquals(0)
    }

    @Test fun historyAndPromiseRenderInLumen() = assertHistoryAndPromise("LUMEN")
    @Test fun historyAndPromiseRenderInSanctuary() = assertHistoryAndPromise("SANCTUARY")

    @Test fun missingTranslationShowsAvailableLanguageAndNoPrayerDayActions() {
        val fixture = novena(PromiseKind.NONE, "", "")
        val onlySpanish = fixture.copy(days = fixture.days.map { day ->
            day.copy(prayer = LocalizedText(day.prayer.es, "", ""))
        })
        render("LUMEN", onlySpanish, AppLanguage.PT)
        val list = compose.onNodeWithTag("novena_detail_fixture")
        list.performScrollToNode(hasTestTag("novena_language_notice"))
        compose.onNodeWithTag("novena_language_notice").assertTextContains("Español", substring = true)
        compose.onNodeWithTag("novena_start_button").assertDoesNotExist()
        compose.onNodeWithTag("novena_day_1").assertDoesNotExist()
        compose.onNodeWithTag("novena_day_2").assertDoesNotExist()
    }

    @Test fun warningAndPastoralNoteAppearWhenPresent() {
        render("LUMEN", novena(PromiseKind.NONE, "Cadenas", "Prudencia"))
        val list = compose.onNodeWithTag("novena_detail_fixture")
        list.performScrollToNode(hasTestTag("novena_commercial_warning"))
        compose.onNodeWithTag("novena_commercial_warning").assertExists()
        list.performScrollToNode(hasTestTag("novena_pastoral_note"))
        compose.onNodeWithTag("novena_pastoral_note").assertExists()
    }

    @Test fun dayEditorialNoteIsSeparateFromPrayerAndNarration() {
        val base = novena(PromiseKind.NONE, "", "")
        val fixture = base.copy(days = listOf(base.days.first().copy(
            prayer = lt("Oración histórica."), meditation = lt("Oración histórica."),
            editorialNote = LocalizedText("Ortografía modernizada.", "", ""),
            editorialSourceUrl = "https://idus.us.es/bitstreams/fc7bf0dc-cdd3-4b00-80af-f6793e1f7e7b/download"
        )))
        var narrated = ""
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize()) {
                    NovenaDayView(fixture, AppLanguage.ES, 1, {}, emptySet(), null,
                        { text, _ -> narrated = text }, {}, {})
                }
            }
        }
        val reader = compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithText("Ortografía modernizada.").assertExists()
        compose.onNodeWithTag("novena_day_editorial_source").assertExists()
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.runOnIdle { org.junit.Assert.assertEquals("Oración histórica.", narrated) }
    }

    @Test fun requiredContextIsShownBeforePrayerAndAudioCanBeCancelled() {
        val base = novena(PromiseKind.NONE, "", "")
        val fixture = base.copy(days = listOf(base.days.first().copy(
            prayer = lt("Oración histórica."), meditation = lt("Oración histórica."),
            editorialNote = lt("Contexto pastoral necesario."),
            editorialSourceUrl = "https://www.vatican.va/",
            editorialNoteBeforePrayer = true
        )))
        var narrated = ""
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true, fontScale = 1.3f) {
                Box(Modifier.fillMaxSize()) {
                    NovenaDayView(fixture, AppLanguage.ES, 1, {}, emptySet(), null,
                        { text, _ -> narrated = text }, {}, {})
                }
            }
        }
        val reader = compose.onNodeWithTag("novena_day_reader")
        reader.performScrollToNode(hasTestTag("novena_day_editorial_note"))
        compose.onNodeWithText("Antes de rezar · nota editorial y pastoral").assertExists()
        compose.onAllNodesWithTag("novena_day_editorial_note").assertCountEquals(1)
        val noteScroll = reader.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()
        reader.performScrollToNode(hasText("Oración histórica."))
        val prayer = compose.onNodeWithText("Oración histórica.").fetchSemanticsNode().positionInRoot.y
        // The note precedes the body in the lazy list; the fixture fits both
        // short blocks on the same screen at this test size.
        val noteNodes = compose.onAllNodesWithText("Contexto pastoral necesario.").fetchSemanticsNodes()
        if (noteNodes.isNotEmpty()) org.junit.Assert.assertTrue(noteNodes.single().positionInRoot.y < prayer)
        else org.junit.Assert.assertTrue(reader.fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value() > noteScroll)
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertExists()
        compose.runOnIdle { org.junit.Assert.assertEquals("", narrated) }
        compose.onNodeWithTag("sheet_close").assertIsDisplayed().performClick()
        compose.onNodeWithTag("novena_context_before_audio").assertDoesNotExist()
        compose.runOnIdle { org.junit.Assert.assertEquals("", narrated) }
        compose.onNodeWithTag("novena_listen_button").performClick()
        compose.onNodeWithTag("novena_context_listen").performClick()
        compose.runOnIdle { org.junit.Assert.assertEquals("Oración histórica.", narrated) }
    }

    @Test fun suspendedEditionHasHistoryButNoPrayerActions() {
        val n = novena(PromiseKind.NONE, "", "").copy(tags = listOf("editorial_suspended"))
        render("LUMEN", n)
        compose.onNodeWithTag("novena_detail_fixture").performScrollToNode(hasTestTag("novena_editorial_suspended"))
        compose.onNodeWithTag("novena_editorial_suspended").assertExists()
        compose.onNodeWithText("Registro histórico: 0 de 2 días. No se ha borrado tu progreso.").assertExists()
        compose.onNodeWithTag("novena_start_button").assertDoesNotExist()
        compose.onNodeWithTag("novena_language_notice").assertDoesNotExist()
        compose.runOnIdle {
            val view = compose.activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            try {
                view.draw(Canvas(bitmap))
                val file = File("build/screenshots/novena-editorial/suspended-es-130.png")
                file.parentFile!!.mkdirs()
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally { bitmap.recycle() }
        }
    }

    @Test fun mercyNovenaOpensGuideWithNineIntentionsAndDecree() {
        val id = "novena-a-la-divina-misericordia"
        render("CATHOLIC1", novena(PromiseKind.SOURCED, "", "").copy(id = id))
        val guide = hasTestTag("open_mercy_novena_guide")
        compose.onNodeWithTag("novena_detail_$id").performScrollToNode(guide)
        compose.onNode((guide or hasAnyAncestor(guide)) and hasClickAction(), useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        compose.onNodeWithTag("mercy_novena_guide_sheet").assertIsDisplayed()
        (1..9).forEach { day -> compose.onNodeWithTag("mercy_intention_$day").assertExists() }
        val decree = hasTestTag("mercy_indulgence_decree")
        compose.onNode((decree or hasAnyAncestor(decree)) and hasClickAction(), useUnmergedTree = true)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription,
                listOf("Leer el decreto (2002). Se abre en el navegador")))
        compose.runOnIdle {
            val view = checkNotNull(ShadowDialog.getLatestDialog()?.window).decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            try {
                val canvas = Canvas(bitmap)
                compose.activity.window.decorView.draw(canvas)
                view.draw(canvas)
                val screenshot = File("build/screenshots/fix-four/mercy-novena-es-130.png")
                screenshot.parentFile!!.mkdirs()
                screenshot.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally {
                bitmap.recycle()
            }
        }
    }
}
