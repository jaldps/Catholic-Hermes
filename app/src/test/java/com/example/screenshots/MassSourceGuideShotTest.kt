package com.example.screenshots

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.inspector.WindowInspector
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.news.ApiMassReadings
import com.example.data.news.LocalMassApiLoader
import com.example.data.news.LocalReadingsLoader
import com.example.data.news.MassApiLoader
import com.example.data.news.MassReadingsProvider
import com.example.data.news.MassSection
import com.example.data.news.ReadingsLoader
import com.example.data.news.ReadingsResult
import com.example.data.news.VaticanGospelFetcher
import com.example.data.repository.CatholicDataRepository
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppSegmentedTabs
import com.example.ui.screens.DailyMissalView
import com.example.ui.screens.SpeechQueue
import com.example.ui.theme.SanctaFidesTheme
import com.example.ui.theme.LocalAppDesign
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class MassSourceGuideShotTest(private val language: AppLanguage, private val dark: Boolean) {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repository: CatholicDataRepository? = null

    @After
    fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle()
        repository?.close()
    }

    @Test
    fun captureAndVerifySourceAndGuide() {
        val isoDate = "2026-11-30"
        val date = CalendarDate(2026, 11, 30)
        val xml = checkNotNull(javaClass.getResourceAsStream("/vaticangospel_${language.code}_20261130.rss.xml"))
            .bufferedReader().use { it.readText() }
        val vatican = VaticanGospelFetcher().parse(xml, isoDate, language) as ReadingsResult.Success
        check(!vatican.readings.commentary.isNullOrBlank())
        val vaticanLoader: ReadingsLoader = { requestedLanguage, requestedDay ->
            check(requestedLanguage == language && requestedDay == isoDate)
            vatican
        }
        val api = fixtureApi()
        val apiLoader: MassApiLoader = { requestedLanguage, requestedDay ->
            check(requestedLanguage == language && requestedDay == isoDate)
            api
        }
        val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())
            .apply { applyPersistedLanguage(language) }.also { repository = it }
        val reading = repo.getMassReading(date)
        val speech = SpeechQueue(null)

        compose.setContent {
            SanctaFidesTheme(
                designLanguage = "CATHOLIC1",
                darkModeSetting = if (dark) "DARK" else "LIGHT",
                reduceMotion = true
            ) {
                CompositionLocalProvider(
                    LocalInspectionMode provides true,
                    LocalReadingsLoader provides vaticanLoader,
                    LocalMassApiLoader provides apiLoader
                ) {
                    Surface(Modifier.fillMaxSize(), color = LocalAppDesign.current.palette.canvasTop) {
                        DailyMissalView(
                            header = {
                                item("bible_title") {
                                    AppDetailHeader(
                                        title = tr("Leer", "Read", "Ler"),
                                        assetPath = "heroes/lumen/bible.jpg",
                                        root = true
                                    )
                                }
                                item("bible_screen_tabs") {
                                    AppSegmentedTabs(
                                        options = listOf(tr("Biblia", "Bible", "Bíblia"), tr("Misa", "Mass", "Missa"), tr("Estudio", "Study", "Estudo")),
                                        selectedIndex = 1,
                                        onSelect = {},
                                        modifier = Modifier.padding(bottom = 24.dp)
                                    )
                                }
                            },
                            reading = reading,
                            date = date,
                            calendarMatches = true,
                            currentLanguage = language,
                            speech = speech,
                            contentPadding = PaddingValues(bottom = 32.dp),
                            headerItems = 2
                        )
                    }
                }
            }
        }

        val mass = compose.onNodeWithTag("daily_missal_screen")
        compose.waitForIdle()
        capture("initial")
        val selector = compose.onNodeWithTag("mass_source_selector")
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        selector.assertTextContains(tr("Fuente · Vaticano", "Source · Vatican", "Fonte · Vaticano")).performClick()
        val apiOption = compose.onNodeWithTag("mass_source_api")
        apiOption.assertIsDisplayed()
        capture("picker", popup = true)
        apiOption.performClick()

        mass.performScrollToNode(hasTestTag("mass_source_note"))
        val attribution = hasAnyAncestor(hasTestTag("mass_source_note"))
        compose.onNode(attribution and hasText(tr("Lecturas del Día", "Ave", "Liturgia Diária"), substring = true))
            .assertIsDisplayed()
        capture("api")
        mass.performScrollToNode(hasTestTag("mass_source_selector"))
        selector.assertTextContains("API", substring = true)
        val apiText = api.sections.first().text
        mass.performScrollToNode(hasText(apiText))
        compose.onNodeWithText(apiText).assertIsDisplayed()

        mass.performScrollToNode(hasTestTag("mass_pope_words_source"))
        compose.onNodeWithTag("mass_pope_words").assertIsDisplayed()
        compose.onNodeWithTag("mass_pope_words_source").assertTextContains(
            tr("Papa", "Pope", "Papa"),
            substring = true
        )
        capture("pope")

        mass.performScrollToIndex(0)
        mass.performScrollToNode(hasTestTag("open_mass_beginner_guide"))
        compose.onNodeWithTag("open_mass_beginner_guide").performClick()
        compose.onNodeWithTag("mass_beginner_guide").assertIsDisplayed()
        compose.onNodeWithText(tr("Antes de la Misa", "Before Mass", "Antes da Missa")).assertIsDisplayed()
        capture("guide", dialog = true)
    }

    private fun fixtureApi(): ApiMassReadings {
        val provider = when (language) {
            AppLanguage.ES -> MassReadingsProvider.LECTURAS_DEL_DIA
            AppLanguage.EN -> MassReadingsProvider.AVE
            AppLanguage.PT -> MassReadingsProvider.LITURGIA_DIARIA
        }
        val sections = listOf(
            MassSection(tr("Primera lectura", "First Reading", "Primeira Leitura"), tr("Rom 10, 9-18", "Romans 10:9–18", "Rm 10,9-18"),
                tr("Texto de prueba para la primera lectura de la fuente API.", "Fixture text for the first reading from the API source.", "Texto de teste para a primeira leitura da fonte API.")),
            MassSection(tr("Salmo responsorial", "Responsorial Psalm", "Salmo responsorial"), tr("Sal 18, 2-5", "Psalm 19:1–4", "Sl 18,2-5"),
                tr("Texto de prueba para el salmo.", "Fixture text for the psalm.", "Texto de teste para o salmo.")),
            MassSection(tr("Evangelio", "Gospel", "Evangelho"), tr("Mt 4, 18-22", "Matthew 4:18–22", "Mt 4,18-22"),
                tr("Texto de prueba para el Evangelio.", "Fixture text for the Gospel.", "Texto de teste para o Evangelho."))
        )
        return ApiMassReadings(
            provider = provider,
            title = tr("San Andrés, apóstol", "Saint Andrew, Apostle", "Santo André, apóstolo"),
            link = tr("https://lecturasdeldia.org/2026/11/30/", "https://bible.usccb.org/bible/readings/113026.cfm", "https://liturgia.up.railway.app/v2/?dia=30&mes=11&ano=2026"),
            sections = sections,
            edition = "World English Bible".takeIf { language == AppLanguage.EN }
        )
    }

    private fun tr(es: String, en: String, pt: String): String = LocalizedText(es, en, pt).get(language)

    private fun capture(name: String, dialog: Boolean = false, popup: Boolean = false) {
        compose.waitForIdle()
        compose.runOnIdle {
            val view = if (dialog) checkNotNull(ShadowDialog.getLatestDialog()?.window).decorView
            else compose.activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            try {
                val canvas = Canvas(bitmap)
                // The dialog window has a transparent scrim over the activity.
                if (dialog) compose.activity.window.decorView.draw(canvas)
                view.draw(canvas)
                if (popup) {
                    val popupView = WindowInspector.getGlobalWindowViews().last {
                        it.javaClass.name.contains("PopupLayout") && it.isAttachedToWindow && it.width > 0 && it.height > 0
                    }
                    val origin = IntArray(2).also(view::getLocationOnScreen)
                    val position = IntArray(2).also(popupView::getLocationOnScreen)
                    canvas.translate((position[0] - origin[0]).toFloat(), (position[1] - origin[1]).toFloat())
                    popupView.draw(canvas)
                }
                val mode = if (dark) "night" else "day"
                val file = File("build/screenshots/mass_source_guide/${language.code}_${mode}_$name.png")
                file.parentFile!!.mkdirs()
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally {
                bitmap.recycle()
            }
        }
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_dark={1}")
        fun modes(): List<Array<Any>> = listOf(
            arrayOf<Any>(AppLanguage.ES, false),
            arrayOf<Any>(AppLanguage.EN, true),
            arrayOf<Any>(AppLanguage.PT, false)
        )
    }
}
