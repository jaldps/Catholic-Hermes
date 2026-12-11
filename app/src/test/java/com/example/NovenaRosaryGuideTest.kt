package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaRosaryGuideAnchor
import org.junit.Assert.*
import org.junit.Test

class NovenaRosaryGuideTest {
    @Test fun onlyReviewedRubricAndExactGuideShapeOfferContextualLink() {
        val id = "novena-a-la-virgen-del-rosario"
        val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
        val novena = catalog.preload(id)
        for (day in novena.days) for (language in AppLanguage.entries) {
            val p = day.prayer.get(language).split(Regex("\\n\\s*\\n"))
                .map(String::trim).filter(String::isNotEmpty)
            if (language == AppLanguage.ES) {
                assertNull(novenaRosaryGuideAnchor(id, language, p))
            } else {
                assertEquals(12, novenaRosaryGuideAnchor(id, language, p))
                assertNull(novenaRosaryGuideAnchor("unrelated", language, p))
                for (index in listOf(12, 13, 17, 24, 25, 26, 27, 28)) {
                    val changed = p.toMutableList().apply { this[index] = "changed " + this[index] }
                    assertNull(novenaRosaryGuideAnchor(id, language, changed))
                }
                assertNull(novenaRosaryGuideAnchor(id, language, p + "extra"))
            }
        }
    }
}
