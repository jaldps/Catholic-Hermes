package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import org.junit.Assert.*
import org.junit.Test

class NovenaR2PatronageTest {
    @Test fun catalogDistinguishesPrayerIntentionsFromDocumentedPatronage() {
        val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
        assertEquals(264, catalog.allNovenas.size)
        assertEquals(264, catalog.allNovenas.map { it.id }.distinct().size)
        val nativity = catalog.preload("novena-a-la-natividad-de-la-virgen-maria")
        val calungsod = catalog.preload("novena-a-san-pedro-calungsod")
        val bridget = catalog.preload("novena-a-santa-brigida-de-suecia")
        for (lang in AppLanguage.entries) {
            val intent = when (lang.code) {
                "es" -> "Intenciones de oración"
                "en" -> "Prayer intentions"
                "pt" -> "Intenções de oração"
                else -> error("Unexpected language")
            }
            val europe = when (lang.code) {
                "es" -> "Copatrona de Europa;"
                "en" -> "Co-patroness of Europe;"
                "pt" -> "Copadroeira da Europa;"
                else -> error("Unexpected language")
            }
            assertTrue(nativity.patron.get(lang).startsWith(intent + ":"))
            assertTrue(calungsod.patron.get(lang).startsWith(intent + ":"))
            assertTrue(bridget.patron.get(lang).startsWith(europe))
            for (n in listOf(nativity, calungsod, bridget)) {
                assertEquals((1..9).toList(), n.days.map { it.dayNumber })
                assertTrue(n.days.all { it.prayer.get(lang).isNotBlank() })
            }
        }
        println("R2_PATRONAGE,005-122-143,all,9,metadata_only")
    }
}
