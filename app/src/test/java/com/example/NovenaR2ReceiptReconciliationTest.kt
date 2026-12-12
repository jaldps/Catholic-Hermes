package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaCompleteEdition
import com.example.ui.screens.novenaNarrationText
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test

class NovenaR2ReceiptReconciliationTest {
    @Test fun sacredHeartPortugueseHistoricalEditionReplacesRestrictedModernSeries() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-al-corazon-sagrado-de-jesus")
        val terms = "https://padrepauloricardo.org/termos-de-uso"
        val witness = "https://archive.org/details/el-caballero-cristiano-devocionario_compress/page/n349/mode/1up"
        val p = n.provenance!!
        assertTrue(p.sources.contains(terms))
        assertTrue(p.origin.pt.contains("Vilariño"))
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val note = n.days.first().editorialNote.pt
        assertTrue(note.contains("Vilariño"))
        assertTrue(note.contains("1923"))
        assertTrue(note.contains("distinta"))
        assertEquals(witness, n.days.first().editorialSourceFor(AppLanguage.PT))
        assertEquals(9, n.days.map { it.prayer.pt }.distinct().size)
        for (d in n.days) {
            val raw = d.prayer.pt
            assertTrue(raw.contains("Oração particular do dia"))
            assertEquals(3, raw.split("\n\n").count { it.startsWith("Pai nosso que estais nos céus,") })
            assertEquals(3, raw.split("\n\n").count { it.startsWith("Ave Maria, cheia de graça,") })
            assertEquals(raw, d.meditation.pt)
            assertNull(novenaCompleteEdition(n, AppLanguage.PT, d.dayNumber))
            assertFalse(novenaNarrationText(n.id, AppLanguage.PT, raw).contains("Termos de Uso"))
        }
        println("R2_OWNER,210,pt,9,historical_replacement")
    }
}
