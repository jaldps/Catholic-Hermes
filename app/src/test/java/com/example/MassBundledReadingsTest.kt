package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.news.MassReadingsApi
import com.example.data.repository.CatholicDataRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MassBundledReadingsTest {
    private data class Day(val date: String, val first: String, val psalm: String, val gospel: String)

    @Test
    fun spanishApiSuppliesInAppBodiesForActualAdventAndHolyWeekCitations() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = CatholicDataRepository(context)
        try {
            val samples = listOf(
                Day("2026-12-02", "Is 25, 6-10a", "Sal 22, 1b-3a. 3bc-4. 5. 6 (R.: 6cd)", "Mt 15, 29-37"),
                Day("2026-12-03", "Is 26, 1-6", "Sal 117, 1 y 8-9. 19-21. 25-27a (R.: 26a)", "Mt 7, 21. 24-27"),
                Day("2026-12-06", "Is 40, 1-5. 9-11", "Sal 84, 9abc y 10. 11-12. 13-14 (R.: 8)", "Mc 1, 1-8"),
                Day("2027-03-26", "Is 52, 13 — 53, 12", "Sal 30, 2 y 6. 12-13. 15-16. 17 y 25 (R.: Lc 23, 46)", "Jn 18, 1 — 19, 42"),
                Day("2027-03-27", "Bar 3, 9-15. 32 — 4, 4", "Sal 41, 3. 5cdef; 42, 3. 4 (R.: Sal 41, 2)", "Mc 16, 1-7")
            )
            for ((day, first, psalm, gospel) in samples) {
                val headers = listOf(
                    Triple("primera", "Primera Lectura", first),
                    Triple("salmo", "Salmo Responsorial", psalm),
                    Triple("evangelio", "Evangelio", gospel)
                ).joinToString("\n") { (id, label, citation) ->
                    """<button class="reading-header" aria-controls="text-$id"><span class="reading-label">$label</span><span class="reading-cita">$citation</span></button>"""
                }
                val html = """
                    <link rel="canonical" href="https://lecturasdeldia.org/${day.replace('-', '/')}/">
                    <article data-date="$day"><h1>Lecturas</h1><section class="readings">$headers</section></article>
                """.trimIndent()
                val render = checkNotNull(MassReadingsApi.spanish(html, LocalDate.parse(day)) {
                    repository.massPassage(it, AppLanguage.ES)
                })
                assertEquals("Biblia Platense", render.edition)
                assertEquals(listOf(first, psalm, gospel), render.sections.map { it.citation })
                assertTrue(day, render.sections.all { it.text.isNotBlank() })
                assertTrue(day, render.sections[1].text.startsWith("℟. "))
                if (day == "2026-12-02") {
                    val stanza = render.sections[1].text.substringAfter("\n\n").lines()
                    assertEquals(6, stanza.size)
                    assertFalse(stanza[2] == stanza[3])
                }
            }
            assertTrue(checkNotNull(repository.massPassage("2 Pe 3, 8-14", AppLanguage.ES)).isNotBlank())
            assertTrue(checkNotNull(repository.massPassage("Heb 4, 14-16; 5, 7-9", AppLanguage.ES)).isNotBlank())
        } finally {
            repository.close()
        }
    }
}
