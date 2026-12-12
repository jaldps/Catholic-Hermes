package com.example

import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaEditorialLanguageTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)

    @Test fun localizedLinksMatchTheWitnessAndNeverFallBackToAnotherEdition() {
        val cases = listOf(
            "novena-a-la-virgen-del-carmen" to listOf(
                "https://www.ewtn.com/es/oracion/novena-a-la-virgen-del-carmen",
                "https://catholicnovenaapp.com/novenas/our-lady-of-mt-carmel-novena/",
                "https://bibliotecacatolica.com.br/blog/novenas/novena-a-nossa-senhora-do-carmo/"),
            "novena-a-san-benito-de-nursia" to listOf(
                "https://www.ewtn.com/es/oracion/novena-a-san-benito-2022",
                "https://catholicnovenaapp.com/novenas/st-benedict-novena/",
                "https://sercatolico.es/devocionario/devociones-varias/estampas-de-santos-y-santas/san-benito-abad/novena-san-benito-abad/novena-19/"),
            "novena-a-san-francisco-de-asis" to listOf(
                "https://catholicnovenaapp.com/es/novenas/novena-a-san-francisco-de-asis/",
                "https://archive.org/download/prayerbookreligi00lasauoft/page/n1043.jpg",
                "https://catholicnovenaapp.com/pt/novenas/novena-a-sao-francisco-de-assis/"),
            "novena-a-santa-teresita-del-nino-jesus" to listOf(
                "https://es.catholic.net/plugins/convertpdf/docs/articulos.php?id=63359",
                "https://catholicnovenaapp.com/novenas/st-therese-of-lisieux-novena/", null),
            "novena-a-san-juan-bosco" to listOf(
                "https://caballerosdelavirgen.org/wp-content/uploads/2025/01/NOVENA-A-SAN-JUAN-BOSCO.pdf",
                "https://www.ewtn.com/catholicism/devotions/novena-in-honor-of-st-john-bosco-289",
                "https://www.ewtn.com/catholicism/devotions/novena-in-honor-of-st-john-bosco-289"),
            "novena-a-san-sebastian" to listOf(
                "https://idus.us.es/items/3bb179bd-e034-44d2-a160-d1f0d9cf1206",
                "https://idus.us.es/items/3bb179bd-e034-44d2-a160-d1f0d9cf1206",
                "https://idus.us.es/items/3bb179bd-e034-44d2-a160-d1f0d9cf1206"),
            "novena-al-corazon-sagrado-de-jesus" to listOf(
                "https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up",
                "https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up",
                "https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up"),
            "novena-al-inmaculado-corazon-de-maria" to listOf(
                "https://www.ewtn.com/es/oracion/novena-al-inmaculado-corazon-de-maria",
                "https://catholicnovenaapp.com/novenas/immaculate-heart-of-mary-novena/",
                "https://catholicnovenaapp.com/pt/novenas/novena-ao-imaculado-coracao-de-maria/")
        )
        for ((id, urls) in cases) {
            val n = catalog.preload(id)
            for (d in n.days) {
                AppLanguage.entries.forEachIndexed { i, lang ->
                    val daily = (id == "novena-a-la-virgen-del-carmen" && lang == AppLanguage.PT) ||
                        (id == "novena-al-inmaculado-corazon-de-maria" && lang == AppLanguage.ES) ||
                        (id in setOf("novena-a-san-sebastian", "novena-al-corazon-sagrado-de-jesus") && lang != AppLanguage.PT)
                    val expected = if (d.dayNumber == 1 || daily) urls[i] else null
                    assertEquals("$id ${d.dayNumber} $lang", expected, d.editorialSourceFor(lang))
                }
            }
        }
    }

    @Test fun benedictPortugueseContextIsRequiredWithoutChangingOtherLanguages() {
        val n = catalog.preload("novena-a-san-benito-de-nursia")
        n.days.forEach {
            assertTrue(it.requiresEditorialContext(AppLanguage.PT))
            assertFalse(it.requiresEditorialContext(AppLanguage.ES))
            assertFalse(it.requiresEditorialContext(AppLanguage.EN))
        }
    }

    @Test fun oldAssetsRetainLegacyBehaviorAndExplicitBlanksSuppressLinks() {
        val base = catalog.preload("novena-a-san-benito-de-nursia").days.first().copy(
            editorialSourceUrls = null, editorialNoteBeforePrayerLanguages = null,
            editorialNoteBeforePrayer = true)
        assertEquals(base.editorialSourceUrl, base.editorialSourceFor(AppLanguage.EN))
        assertTrue(base.requiresEditorialContext(AppLanguage.EN))
        val localized = base.copy(editorialSourceUrls = LocalizedText("https://example.org/es", "", "http://example.org/pt"))
        assertEquals("https://example.org/es", localized.editorialSourceFor(AppLanguage.ES))
        assertNull(localized.editorialSourceFor(AppLanguage.EN))
        assertNull(localized.editorialSourceFor(AppLanguage.PT))
        val empty = localized.copy(editorialNote = LocalizedText("", "", ""))
        assertNull(empty.editorialSourceFor(AppLanguage.ES))
        assertFalse(empty.requiresEditorialContext(AppLanguage.ES))
    }
}
