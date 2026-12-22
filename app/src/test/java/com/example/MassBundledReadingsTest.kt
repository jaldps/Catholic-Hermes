package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.news.MassReadingsApi
import com.example.data.news.massCitationReference
import com.example.data.news.usesModernSpanishEdition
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

    /** Citations of the Spanish lectionary whose verses the Platense numbers differently, cross a chapter or list parts. */
    @Test
    fun spanishCitationsReadTheVersesTheLectionaryMeans() {
        val repository = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())
        try {
            fun passage(citation: String) = checkNotNull(repository.massPassage(citation, AppLanguage.ES)) { citation }
            fun starts(citation: String, words: String) = assertTrue("$citation: ${passage(citation).take(80)}", passage(citation).startsWith(words))
            starts("Is 9, 1-3. 5-6", "El pueblo que andaba en tinieblas")
            assertTrue("Elías" in passage("Mal 3, 1-4. 23-24"))
            assertTrue("Sión" in passage("Zac 2, 5-9. 14-15c"))
            assertTrue("Josafat" in passage("Jl 4, 12-21"))
            assertTrue("Felipe" in passage("Hch 8, 26-40"))
            // Joel 2 agrees in both editions up to verse 27: it stays in the Platense.
            assertFalse(usesModernSpanishEdition("Jl 2, 12-18"))
            assertTrue(usesModernSpanishEdition("Jl 3, 1-5"))
            // After a chapter span the following verses belong to the second chapter.
            assertEquals(listOf(3 to 4, 4 to 4), checkNotNull(massCitationReference("2 Cor 3, 15 — 4, 1. 3-6", wholeVerses = true))
                .ranges.map { it.chapter to it.endChapter })
            // The response is the opening verse: printed once.
            val hannah = passage("1 Sam 2, 1. 4-5. 6-7. 8abcd (R.: cf. 1a)")
            assertTrue(hannah.startsWith("℟. ") && hannah.split("Exalta mi corazón").size == 2)
            // Psalms the Platense counts differently.
            assertTrue("Jerusalén" in passage("Sal 147, 12-13. 14-15. 19-20 (R.: 12a)"))
            assertTrue("tierra" in passage("Sal 66, 2-3. 5. 6 y 8 (R.: 4)"))
            for (parts in listOf("Dan 3, 52a y c. 53a. 54a. 55a. 56a (R.: 52b)", "Sal 129, 1b-2. 3-4. 5-7ab. (R.: 7cd)",
                "Sal 122, 1b-2b. 2cdefg. 3-4 (R.: cf. 2)", "Sal 113 A, 1-2. 3-4. 5-6", "Cf. Jn 17, 17b. a", "Tob 13, 2. 7. 8abc. 8defg (R.: 1b)")) {
                assertTrue(parts, passage(parts).isNotBlank())
            }
        } finally {
            repository.close()
        }
    }

    @Test
    fun aCanticleInThePsalmsPlaceIsCalledACanticle() {
        val html = """
            <link rel="canonical" href="https://lecturasdeldia.org/2026/12/22/">
            <article data-date="2026-12-22"><h1>Martes</h1><section class="readings">
            <button class="reading-header" aria-controls="text-primera"><span class="reading-label">Primera Lectura</span><span class="reading-cita">1 Sam 1, 24-28</span></button>
            <button class="reading-header" aria-controls="text-salmo"><span class="reading-label">Salmo Responsorial</span><span class="reading-cita">1 Sam 2, 1. 4-5. 6-7. 8abcd (R.: cf. 1a)</span></button>
            <button class="reading-header" aria-controls="text-evangelio"><span class="reading-label">Evangelio</span><span class="reading-cita">Lc 1, 46-56</span></button>
            </section></article>
        """.trimIndent()
        assertEquals(listOf("Primera Lectura", "Cántico", "Evangelio"),
            checkNotNull(MassReadingsApi.spanish(html, LocalDate.of(2026, 12, 22)) { null }).sections.map { it.heading })
    }
}
