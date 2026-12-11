package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.NovenaCompleteEdition
import com.example.ui.screens.label
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCompleteEdition
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test

/** Alternate editions have explicit identities; legitimate repeated prayers are not treated as omissions. */
class NovenaR2AlternativeTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }

    @Test fun frassatiBrazilianEditionRetainsNineParticularsAndSaintInvocations() {
        val n = catalog.preload("novena-a-san-pier-giorgio-frassati")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        assertEquals(9, n.days.map { it.prayer.es }.distinct().size)
        assertEquals(9, n.days.map { it.prayer.en }.distinct().size)
        assertEquals(9, n.days.map { it.prayer.pt }.distinct().size)
        val titles = listOf("San Pier Giorgio", "Saint Pier Giorgio", "São Pier Giorgio")
        val sections = listOf(listOf("Jesús dijo", "Pier Giorgio responde", "Oremos:"), listOf("Jesus said", "Pier Giorgio replies", "Let us pray:"), listOf("Jesus disse", "Pier Giorgio responde", "Oremos:"))
        n.days.forEach { d ->
            assertEquals(d.prayer, d.meditation)
            val texts = listOf(d.prayer.es, d.prayer.en, d.prayer.pt)
            texts.indices.forEach { i ->
                val p = texts[i]
                assertEquals(2, Regex(titles[i]).findAll(p).count())
                assertFalse(Regex("(?:Beato|Bienaventurado|Blessed|Bem-aventurado) Pier Giorgio").containsMatchIn(p))
                val headings = if (d.dayNumber == 9)
                    sections[i].take(2) + listOf("Oración:", "Prayer:", "Oração:")[i]
                else sections[i]
                val positions = headings.map { p.indexOf(it) }
                assertTrue(positions.all { it >= 0 } && positions.zipWithNext().all { it.first < it.second })
                assertFalse(p.contains("https://"))
            }
        }
        assertTrue(n.days.first().editorialNote.pt.contains("Novena ao Beato Pier Giorgio Frassati"))
        assertTrue(n.days.first().editorialNote.en.contains("7 September 2025"))
        assertEquals("https://www.piergiorgio.com.br/?p=167", n.days.first().editorialSourceUrl)
    }

    private fun paragraphs(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private fun sha(raw: String) = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }

    @Test fun completeEditionLabelsIdentifySourceLanguageInEveryReaderLanguage() {
        val expected = listOf(
            listOf("Leer edición completa (en español)", "Read the complete edition (Spanish)", "Ler edição completa (em espanhol)"),
            listOf("Leer edición completa (en inglés)", "Read the complete edition (English)", "Ler edição completa (em inglês)"),
            listOf("Leer edición completa (en portugués)", "Read the complete edition (Portuguese)", "Ler edição completa (em português)")
        )
        AppLanguage.entries.forEachIndexed { sourceIndex, source ->
            AppLanguage.entries.forEachIndexed { readerIndex, reader ->
                assertEquals(expected[sourceIndex][readerIndex], NovenaCompleteEdition("https://example.org", source).label(reader))
            }
        }
    }

    @Test fun originalFamiliesAreRecoveredExactlyWithoutClaimingCompleteRestoration() {
        val cases = listOf(
            Triple("novena-a-san-juan-bosco", AppLanguage.ES, "004a9b0ac101ae77fe2b6d47e9bbdcaaab3aae1c4ba3ae7a719d17dcbe614717"),
            Triple("novena-a-san-sebastian", AppLanguage.PT, "2e4cf4cbe6dcbcd7d9fbfd5b7fe2e49b2bb99eb6ce5c3d71044bc8934ac6208b"),
            Triple("novena-al-corazon-sagrado-de-jesus", AppLanguage.PT, "be17902e365b96acc78a1709b5edb1ff27e3e9fea3c0cab92758b3ece5fedf91")
        )
        for ((id, language, hash) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            assertEquals(1, n.days.map { it.prayer.get(language) }.distinct().size)
            assertTrue(n.description.get(language).contains("faltan") || n.description.get(language).contains("faltam"))
            assertTrue(n.days.first().editorialNote.get(language).contains("abreviada"))
            for (d in n.days) {
                assertEquals(hash, sha(d.prayer.get(language)))
                assertEquals(d.prayer, d.meditation)
                assertEquals(language, novenaCompleteEdition(n, language, d.dayNumber)?.language)
                assertEquals(n.days.first().editorialSourceFor(language), novenaCompleteEdition(n, language, d.dayNumber)?.url)
                for (other in AppLanguage.entries.filter { it != language }) {
                    assertNull(novenaCompleteEdition(n, other, d.dayNumber))
                }
            }
            assertNull(novenaCompleteEdition(n, language, 10))
        }
    }

    @Test fun boscoAmbiguousSpanishRubricIsNeverExpanded() {
        val n = catalog.preload("novena-a-san-juan-bosco")
        assertTrue(n.title.es.contains("salesiana"))
        assertTrue(n.days.first().editorialNote.es.contains("Dios te Salve"))
        for (d in n.days) {
            assertTrue(d.prayer.es.contains("Se reza un Padrenuestro, Avemaría, Dios te Salve y Gloria."))
            assertTrue(novenaCountBlocks(n.id, AppLanguage.ES, paragraphs(d.prayer.es)).isEmpty())
            assertEquals(d.prayer.es, novenaNarrationText(n.id, AppLanguage.ES, d.prayer.es))
            assertEquals(1, n.days.map { it.prayer.en }.distinct().size)
            assertEquals(1, n.days.map { it.prayer.pt }.distinct().size)
        }
    }

    @Test fun boscoShortFormNotesKeepContextWithoutRepeatingTheAudit() {
        val n = catalog.preload("novena-a-san-juan-bosco")
        val hashes = mapOf(
            AppLanguage.EN to "bd581d612ded132bf436cceea510ff10c411a961465bba46799d55c4d7514e0d",
            AppLanguage.PT to "0221f1c4e1909085f14daa3c9d62a806f2a8a8158a5fa72c71265543f136fe00"
        )
        val first = n.days.first()
        assertTrue(first.editorialNote.en.contains("section 2 with nine invocations"))
        assertTrue(first.editorialNote.pt.contains("seção 2 com nove invocações"))
        assertTrue(first.editorialNote.pt.contains("EWTN, em inglês"))
        assertTrue(first.editorialNote.en.contains("reuse rights remain unidentified"))
        assertTrue(first.editorialNote.pt.contains("direitos não identificados"))
        for (d in n.days) {
            for ((lang, hash) in hashes) {
                assertEquals(hash, sha(d.prayer.get(lang)))
                assertEquals(d.prayer, d.meditation)
                val note = d.editorialNote.get(lang)
                if (d.dayNumber > 1) {
                    assertTrue(note.length < 220)
                    assertFalse(note.contains("Intercede"))
                    assertFalse(note.contains("Il Giovane"))
                    assertTrue(note.contains(if (lang == AppLanguage.EN) "accepting abuse or refusing appropriate help" else "aceitar abusos ou recusar ajuda adequada"))
                }
                assertFalse(novenaNarrationText(n.id, lang, d.prayer.get(lang)).contains(note))
                assertNull(novenaCompleteEdition(n, lang, d.dayNumber))
            }
        }
    }

    @Test fun portugueseCommonPrayersExpandOnceAndOnlyAtReviewedPositions() {
        val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
            .map { commonPrayerText(it, AppLanguage.PT) }
        for ((id, at) in listOf("novena-a-san-sebastian" to 11, "novena-al-corazon-sagrado-de-jesus" to 7)) {
            val n = catalog.preload(id)
            for (d in n.days) {
                val raw = d.prayer.pt
                val p = paragraphs(raw)
                val block = novenaCountBlocks(id, AppLanguage.PT, p).single()
                assertEquals(at, block.paragraph)
                assertEquals(3, block.steps.size)
                assertTrue(block.writtenParagraphs.isEmpty())
                val expanded = p.take(at) + cycle + p.drop(at + 1)
                assertEquals(expanded, paragraphs(novenaNarrationText(id, AppLanguage.PT, raw)))
                for (formula in cycle) {
                    val extra = p.toMutableList().apply { add(at + 1, formula) }
                    assertTrue(novenaCountBlocks(id, AppLanguage.PT, extra).isEmpty())
                    val embedded = p.toMutableList().apply { this[at - 1] = formula }
                    assertTrue(novenaCountBlocks(id, AppLanguage.PT, embedded).isEmpty())
                }
                val moved = p.toMutableList().apply { add(at - 1, removeAt(at)) }
                assertTrue(novenaCountBlocks(id, AppLanguage.PT, moved).isEmpty())
                if (id.endsWith("san-sebastian")) assertTrue(d.requiresEditorialContext(AppLanguage.PT))
                else assertTrue(d.editorialNote.pt.contains("Verbo"))
            }
        }
    }
}
