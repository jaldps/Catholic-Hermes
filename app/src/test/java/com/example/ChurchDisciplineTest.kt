package com.example

import com.example.ui.screens.ChurchDiscipline
import org.junit.Assert.assertTrue
import org.junit.Test

/** C03: the precept and penance explanation covers cc. 1246–1253 in every language and asks nothing of the reader. */
class ChurchDisciplineTest {
    @Test fun everySectionIsWrittenInThreeLanguagesAndCitesItsCanons() {
        val all = ChurchDiscipline.sections.flatMap { (h, b) -> listOf(h, b) } + ChurchDiscipline.title + ChurchDiscipline.closing
        all.forEach { t -> assertTrue(t.toString(), t.es.isNotBlank() && t.en.isNotBlank() && t.pt.isNotBlank()) }
        val headings = ChurchDiscipline.sections.joinToString(" ") { it.first.es }
        listOf("1246", "1248", "1249", "1251", "1252", "1253").forEach { assertTrue(it, it in headings) }
        assertTrue(ChurchDiscipline.closing.es.contains("párroco"))
        assertTrue(ChurchDiscipline.closing.pt.contains("pároco"))
    }
}
