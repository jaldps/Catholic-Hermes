// Regression test from the critic audit of 2.7.2 (docs/review/catholic1-2.7.2): failed on 2.7.2 and 2.7.4; passes with the fix.
package com.example

import com.example.data.models.AppLanguage
import com.example.data.news.MassReadingPreference
import com.example.data.news.MassSection
import com.example.data.news.hasCoreMassReadings
import com.example.data.news.hasMassVariants
import com.example.data.news.selectMassReadings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** MISA-01/03: the ordinal of a book or letter («segunda carta», «Second Book», «Cântico dos Cânticos») is not the reading's role. */
class MassHeadingSlotTest {
    private val psalm = MassSection("Salmo responsorial", "Sal 1, 1-2", "P")
    private val gospel = MassSection("Lectura del santo evangelio según san Marcos", "Marcos 12, 18-27", "G")

    @Test fun aFirstReadingFromASecondLetterIsTheFirstReading() {
        val first = MassSection("Lectura de la segunda carta del apóstol san Pablo a Timoteo", "2 Timoteo 1, 1-3. 6-12", "A")
        assertTrue(hasCoreMassReadings(listOf(first, psalm, gospel), includesSecond = false))
        val api = listOf(first.copy(heading = "Primera Lectura"), psalm, gospel)
        val mixed = selectMassReadings(MassReadingPreference.MIXED, listOf(first, gospel), api, emptyList(),
            AppLanguage.ES, includesSecond = false, calendarMatches = true)
        assertEquals(listOf("A", "P", "G"), mixed.map { it.section.text })
    }

    @Test fun englishSundayWithTheSecondBookOfSamuelIsNotAVariant() {
        val sunday = listOf(
            MassSection("A reading from the Second Book of Samuel 7:1-5, 8b-12, 14a, 16", "", "A"),
            MassSection("A reading from the Letter of St. Paul to the Romans 16:25-27", "", "B"),
            MassSection("From the Gospel according to Luke 1:26-38", "", "C")
        )
        assertFalse(hasMassVariants(sunday))
    }

    @Test fun songOfSongsIsAReadingNotThePsalm() {
        val first = MassSection("Leitura do Cântico dos Cânticos", "2,8-14", "A")
        val g = MassSection("Proclamação do Evangelho de Jesus Cristo segundo Lucas", "1,39-45", "G")
        assertTrue(hasCoreMassReadings(listOf(first, psalm, g), includesSecond = false))
    }

    // Guards for the fix: the reading's own ordinal still decides, and canticles sung as the psalm stay psalms.
    @Test fun explicitSecondReadingHeadingsStaySecond() {
        val first = MassSection("Primera lectura", "Is 7, 10-14", "A")
        listOf("Segunda lectura", "Second Reading", "Segunda Leitura", "Reading II", "2ª lectura").forEach { h ->
            val second = MassSection(h, "Rom 1, 1-7", "B")
            assertTrue(h, hasCoreMassReadings(listOf(first, psalm, second, gospel), includesSecond = true))
            assertFalse(h, hasMassVariants(listOf(first, psalm, second, gospel)))
        }
    }

    @Test fun aSundaySecondReadingFromASecondLetterIsStillTheSecondReading() {
        val first = MassSection("Lectura del libro de Isaías", "Is 7, 10-14", "A")
        val second = MassSection("Lectura de la segunda carta del apóstol san Pablo a los Corintios", "2 Cor 5, 17-21", "B")
        assertTrue(hasCoreMassReadings(listOf(first, psalm, second, gospel), includesSecond = true))
        assertFalse(hasMassVariants(listOf(first, psalm, second, gospel)))
    }

    @Test fun aCanticleSungAsThePsalmIsThePsalm() {
        val first = MassSection("Lectura del libro del Éxodo", "Ex 14, 15-31", "A")
        val canticle = MassSection("Cántico", "Ex 15, 1-6. 17-18", "P")
        assertTrue(hasCoreMassReadings(listOf(first, canticle, gospel), includesSecond = false))
    }

    @Test fun aThirdReadingIsNeitherFirstNorSecond() {
        val sections = listOf(MassSection("Primera lectura", "", "A"), psalm, MassSection("Segunda lectura", "", "B"),
            MassSection("Tercera lectura", "", "C"), gospel)
        assertTrue(hasMassVariants(sections))
    }
}
