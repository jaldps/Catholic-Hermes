package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaCompleteEdition
import com.example.ui.screens.novenaNarrationText
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test

class NovenaR2ReceiptReconciliationTest {
    @Test fun sacredHeartPortugueseSourceIsAConsultationWitnessNotPermission() {
        val n = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-al-corazon-sagrado-de-jesus")
        val terms = "https://padrepauloricardo.org/termos-de-uso"
        val witness = "https://padrepauloricardo.org/blog/novena-em-honra-ao-sagrado-coracao-de-jesus"
        val p = n.provenance!!
        assertTrue(p.sources.contains(terms))
        assertTrue(p.origin.pt.contains("reserva expressa"))
        assertTrue(p.origin.pt.contains("não prova de licença"))
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val note = n.days.first().editorialNote.pt
        assertTrue(note.contains("Faltam oito meditações"))
        assertTrue(note.contains("5.5 e 5.9"))
        assertTrue(note.contains("não comprova autorização"))
        assertEquals(witness, n.days.first().editorialSourceFor(AppLanguage.PT))
        for (d in n.days) {
            val raw = d.prayer.pt
            val sha = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it.toInt() and 255) }
            assertEquals("be17902e365b96acc78a1709b5edb1ff27e3e9fea3c0cab92758b3ece5fedf91", sha)
            assertEquals(raw, d.meditation.pt)
            assertEquals(witness, novenaCompleteEdition(n, AppLanguage.PT, d.dayNumber)?.url)
            assertFalse(novenaNarrationText(n.id, AppLanguage.PT, raw).contains("Termos de Uso"))
        }
        println("R2_RECEIPT,210,pt,9,source_restriction")
    }
}
