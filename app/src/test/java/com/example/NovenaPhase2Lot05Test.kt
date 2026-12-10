package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaPhase2Lot05Test {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun johnPaulReadingsDistinguishVerifiedSourcesFromUnverifiedAttributions() {
        val n = catalog.preload("novena-a-san-juan-pablo-ii")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            assertTrue(d.editorialSourceUrl.orEmpty().startsWith("https://"))
            for (lang in AppLanguage.entries) assertTrue(d.editorialNote.get(lang).isNotBlank())
        }
        val d3 = n.days[2]
        assertTrue(d3.prayer.es.contains("atribución no verificada"))
        assertTrue(d3.prayer.en.contains("unverified attribution"))
        assertTrue(d3.prayer.pt.contains("atribuição não verificada"))
        assertFalse(d3.prayer.en.contains("you told us:"))
        assertTrue(d3.editorialNote.en.contains("not proof of authorship"))
        assertTrue(d3.editorialNote.en.contains("nor a guarantee against harm"))
        for (day in listOf(4, 5, 7, 8, 9)) {
            assertTrue(n.days[day - 1].editorialSourceUrl.orEmpty().startsWith("https://www.vatican.va/"))
        }
        assertTrue(n.days[7].prayer.en.contains("“People are made for happiness."))
        assertTrue(n.days[7].editorialNote.en.contains("not a continuous paragraph"))
    }

    @Test fun aquinasReadingsCreditAugustineAndIdentifyPrimaryPassagesWithoutOverclaiming() {
        val n = catalog.preload("novena-a-santo-tomas-de-aquino")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        for (d in n.days) {
            assertEquals(d.prayer, d.meditation)
            for (lang in AppLanguage.entries) assertTrue(d.editorialNote.get(lang).isNotBlank())
        }
        assertTrue(n.days[0].editorialNote.en.contains("theological virtues"))
        assertTrue(n.days[1].editorialNote.en.contains("q. 2, a. 3"))
        assertTrue(n.days[2].editorialNote.en.contains("ch. 95"))
        val d4 = n.days[3]
        assertTrue(d4.editorialNote.en.startsWith("Author of the reading: St Augustine"))
        assertTrue(d4.editorialNote.es.contains("san Agustín"))
        assertTrue(d4.editorialNote.pt.contains("Santo Agostinho"))
        assertTrue(d4.editorialSourceUrl.orEmpty().contains("gutenberg.org"))
        assertTrue(n.days[6].editorialNote.en.contains("not a verbatim quotation"))
        assertTrue(n.days[7].editorialNote.en.contains("has not been established"))
        assertTrue(n.days[8].editorialNote.en.contains("first article"))
    }

    @Test fun verifiedParallelLanguageErrataAreCorrected() {
        val martin = catalog.preload("novena-a-san-martin-de-porres")
        assertTrue(martin.days[7].prayer.en.contains("may be exalted unto everlasting life"))
        assertEquals(martin.days[7].prayer, martin.days[7].meditation)
        val frassati = catalog.preload("novena-a-san-pier-giorgio-frassati")
        assertTrue(frassati.days[1].prayer.pt.contains("é necessária uma contínua renúncia"))
        assertEquals(frassati.days[1].prayer, frassati.days[1].meditation)
    }
}
