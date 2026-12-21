package com.example

import android.content.ActivityNotFoundException
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.data.repository.CatechismWebPolicy
import com.example.data.repository.CatholicDataRepository
import com.example.ui.screens.LocalLifecycleClockNowForTests
import com.example.ui.screens.PrayerGuideEntries
import com.example.ui.screens.PrayerHour
import com.example.ui.screens.hoursDateLabel
import com.example.ui.screens.laudsUrl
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
import java.net.URI
import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * F04 · the Liturgy of the Hours links: each language, the hour and the date sent, the Brazilian edition, a phone
 * with no browser. Nothing is downloaded; the link is only handed to the browser.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class HoursLinksTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var repo: CatholicDataRepository? = null
    private val opened = mutableListOf<String>()
    private var noBrowser = false
    private val language = mutableStateOf(AppLanguage.ES)
    private val handler = object : UriHandler {
        override fun openUri(uri: String) {
            if (noBrowser) throw ActivityNotFoundException("No browser")
            opened += uri
        }
    }

    @After fun close() {
        compose.runOnUiThread { compose.activity.setContent {} }
        compose.waitForIdle(); repo?.close()
    }

    private fun show(now: String) {
        val repository = CatholicDataRepository(compose.activity.applicationContext).also { repo = it }
        compose.setContent {
            SanctaFidesTheme(designLanguage = "CATHOLIC1", darkModeSetting = "LIGHT", reduceMotion = true) {
                CompositionLocalProvider(
                    LocalUriHandler provides handler,
                    LocalLifecycleClockNowForTests provides ZonedDateTime.parse(now)
                ) {
                    PrayerGuideEntries(repository, language.value) {}
                }
            }
        }
        compose.onNodeWithTag("prayer_hours_entry").performClick()
        compose.waitForIdle()
    }

    private fun tap(tag: String) {
        runCatching { compose.onNodeWithTag(tag).performScrollTo() }
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun ibreviary(language: AppLanguage, hour: String, date: String) =
        "https://www.ibreviary.com/m2/breviario.php?lang=${language.code}&s=$hour&date=$date"

    @Test fun eachLanguageSendsItsCodeTheHourAndThePhonesDateAndSaysSoBeforeLeaving() {
        show("2026-12-24T23:30:00-03:00")
        val dateLine = mapOf(
            AppLanguage.ES to "Texto del 24 de diciembre, según la fecha del teléfono. Necesita conexión.",
            AppLanguage.EN to "Text for December 24, by the phone’s date. Needs a connection.",
            AppLanguage.PT to "Texto de 24 de dezembro, pela data do celular, na edição de Portugal. Precisa de conexão."
        )
        for (lang in AppLanguage.entries) {
            language.value = lang
            compose.waitForIdle()
            compose.onNodeWithTag("prayer_hours_date").assertTextEquals(dateLine.getValue(lang))
            for ((tag, slug) in listOf("lauds" to "lodi", "vespers" to "vespri", "compline" to "compieta")) {
                val before = opened.size
                tap("prayer_hour_$tag")
                assertEquals("one link per tap", before + 1, opened.size)
                assertEquals(ibreviary(lang, slug, "2026-12-24"), opened.last())
            }
        }
    }

    @Test fun afterMidnightTheNewDayIsSentAndNamed() {
        show("2026-12-25T00:30:00-03:00")
        compose.onNodeWithTag("prayer_hours_date")
            .assertTextEquals("Texto del 25 de diciembre, según la fecha del teléfono. Necesita conexión.")
        tap("prayer_hour_compline")
        assertEquals(ibreviary(AppLanguage.ES, "compieta", "2026-12-25"), opened.last())
    }

    @Test fun onlyPortugueseOffersTheBrazilianEditionWhichReceivesNoDate() {
        show("2026-12-21T08:00:00-03:00")
        listOf("lauds", "vespers", "compline").forEach { compose.onNodeWithTag("prayer_hour_br_$it").assertDoesNotExist() }
        language.value = AppLanguage.EN
        compose.waitForIdle()
        compose.onNodeWithTag("prayer_hour_br_lauds").assertDoesNotExist()
        language.value = AppLanguage.PT
        compose.waitForIdle()
        compose.onNodeWithText("Edição brasileira em Vigília da Fé, disponível no Brasil. Abre o dia indicado no próprio site, sem receber a data.")
            .assertExists()
        for ((tag, slug) in listOf("lauds" to "laudes", "vespers" to "vesperas", "compline" to "completas")) {
            tap("prayer_hour_br_$tag")
            assertEquals("https://www.vigiliadafe.com.br/liturgia-das-horas?hora=$slug", opened.last())
        }
    }

    @Test fun withoutABrowserTheSheetSaysSoAndTheNextTapStillWorks() {
        show("2026-12-21T08:00:00-03:00")
        noBrowser = true
        tap("prayer_hour_lauds")
        assertTrue(opened.isEmpty())
        compose.onNodeWithText("No se pudo abrir el navegador. Comprueba si tienes uno disponible.").assertExists()
        compose.onNodeWithTag("prayer_hours_sheet").assertExists()
        noBrowser = false
        tap("prayer_hour_vespers")
        assertEquals(ibreviary(AppLanguage.ES, "vespri", "2026-12-21"), opened.single())
        compose.onNodeWithText("No se pudo abrir el navegador. Comprueba si tienes uno disponible.").assertDoesNotExist()
    }

    @Test fun everyLinkIsAPlainHttpsPageWithOnlyItsOwnParameters() {
        val date = LocalDate.of(2026, 12, 24)
        for (lang in AppLanguage.entries) {
            assertEquals(PrayerHour.LAUDS.url(lang, date), laudsUrl(lang, date))
            for (hour in PrayerHour.entries) {
                val url = hour.url(lang, date)
                val uri = URI(url)
                assertTrue(url, CatechismWebPolicy.isBrowserLink(url))
                assertEquals("https", uri.scheme)
                assertEquals("www.ibreviary.com", uri.host)
                assertEquals(-1, uri.port)
                assertEquals(mapOf("lang" to lang.code, "s" to hour.slug, "date" to "2026-12-24"), query(uri))
            }
        }
        for (hour in PrayerHour.entries) {
            val uri = URI(hour.brazilUrl)
            assertTrue(CatechismWebPolicy.isBrowserLink(hour.brazilUrl))
            assertEquals("www.vigiliadafe.com.br", uri.host)
            assertEquals(mapOf("hora" to hour.brazilSlug), query(uri))
            assertFalse(hour.brazilUrl.contains("date"))
        }
        assertEquals("December 24", hoursDateLabel(AppLanguage.EN, date))
        assertEquals("1 de janeiro", hoursDateLabel(AppLanguage.PT, LocalDate.of(2027, 1, 1)))
    }

    private fun query(uri: URI): Map<String, String> =
        uri.rawQuery.split('&').associate { it.substringBefore('=') to it.substringAfter('=') }
}
