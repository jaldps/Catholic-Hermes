package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.CelebrationRank
import com.example.data.liturgy.GeneralRomanSanctoral
import com.example.data.liturgy.LiturgicalCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * C04 of docs/projects/vida-catolica: liturgical QA cases taken from the sample of evidencia.md (consulted
 * 20-XII-2026), each with its source and the editorial expectation it protects, and the effective date of the
 * decrees of the C01 inventory. Pure JVM, no network: the external contrast lives in tools/litcal-contrast/.
 * Repeat when the importer changes and before each new liturgical year (see informes/C04.md).
 */
class LiturgicalQaCasesTest {

    private fun d(y: Int, m: Int, day: Int) = CalendarDate(y, m, day)
    private fun info(date: CalendarDate, rules: CalendarRules = CalendarRules()) = LiturgicalCalendar.dayInfo(date, rules)
    private fun ids(date: CalendarDate, rules: CalendarRules = CalendarRules()) = LiturgicalCalendar.celebrationIdsOf(info(date, rules))

    /** One case of the sample: what the engine must say on a date, why, and on whose authority. */
    private data class Case(
        val date: CalendarDate,
        val celebrationId: String,
        val rank: CelebrationRank,
        val source: String,
        val expectation: String,
        val optionIds: List<String> = emptyList(),
        val transferredFrom: CalendarDate? = null,
        val rules: CalendarRules = CalendarRules()
    )

    private val cases = listOf(
        Case(d(2024, 3, 25), "holy_week_0_day1", CelebrationRank.FERIAL,
            "Normas universales del año litúrgico (NUALC) 16 y 60; rúbrica del 25-III en el Misal",
            "Lunes Santo: la Anunciación no se celebra el 25-III de 2024"),
        Case(d(2024, 4, 8), "annunciation", CelebrationRank.SOLEMNITY,
            "NUALC 60: traslado al lunes después de la octava de Pascua",
            "Anunciación una sola vez, el 8-IV, con su fecha habitual", transferredFrom = d(2024, 3, 25)),
        Case(d(2024, 12, 8), "advent_2_sunday", CelebrationRank.SUNDAY,
            "NUALC 5 y tabla de precedencia: el domingo de Adviento prevalece",
            "Domingo II de Adviento, no la Inmaculada"),
        Case(d(2024, 12, 9), "immaculate_conception", CelebrationRank.SOLEMNITY,
            "NUALC 60", "Inmaculada trasladada al lunes 9-XII; el traslado no decide por sí solo el precepto",
            transferredFrom = d(2024, 12, 8)),
        Case(d(2026, 1, 20), "ot_2_day2", CelebrationRank.OPTIONAL_MEMORIAL,
            "Calendario Romano General, 20-I", "Feria con dos memorias libres; se conservan las dos alternativas",
            optionIds = listOf("fabian_i_pope", "sebastian_of_milan_martyr")),
        Case(d(2026, 1, 28), "thomas_aquinas_priest", CelebrationRank.MEMORIAL,
            "Calendario Romano General, 28-I; lecturas de USCCB solo para cotejar el título",
            "Memoria de Tomás de Aquino, presbítero, identificada por clave y no por las lecturas feriales"),
        Case(d(2026, 2, 18), "ash_wednesday", CelebrationRank.FERIAL,
            "CIC 1251–1252", "Miércoles de Ceniza con ayuno y abstinencia"),
        Case(d(2026, 3, 6), "lent_2_day5", CelebrationRank.FERIAL,
            "CIC 1250–1251", "Viernes de Cuaresma: abstinencia sin ayuno"),
        Case(d(2026, 4, 2), "holy_thursday_evening", CelebrationRank.SOLEMNITY,
            "NUALC 19", "Misa vespertina de la Cena del Señor, distinta de los otros tres días"),
        Case(d(2026, 4, 3), "good_friday", CelebrationRank.SOLEMNITY, "NUALC 19–20", "Viernes Santo"),
        Case(d(2026, 4, 4), "holy_saturday_no_daytime_mass", CelebrationRank.SOLEMNITY,
            "NUALC 20", "Sábado Santo sin Misa durante el día"),
        Case(d(2026, 4, 5), "easter_sunday", CelebrationRank.SOLEMNITY, "NUALC 19 y 21", "Domingo de Pascua"),
        Case(d(2026, 4, 12), "divine_mercy", CelebrationRank.SUNDAY,
            "Misal Romano, II domingo de Pascua o de la Divina Misericordia",
            "Fecha de cierre de la preparación devocional del 3 al 11 de abril"),
        Case(d(2026, 5, 14), "ascension", CelebrationRank.SOLEMNITY,
            "NUALC 25 y 7", "Ascensión en jueves con las reglas predeterminadas"),
        Case(d(2026, 5, 17), "ascension", CelebrationRank.SOLEMNITY,
            "NUALC 7: traslado al domingo donde no es de precepto", "Con la regla explícita de domingo, una sola vez",
            transferredFrom = d(2026, 5, 14), rules = CalendarRules(ascensionOnSunday = true)),
        Case(d(2026, 6, 12), "sacred_heart", CelebrationRank.SOLEMNITY,
            "CIC 1251: no hay abstinencia en una solemnidad", "Solemnidad en viernes sin abstinencia"),
        Case(d(2026, 7, 22), "mary_magdalene", CelebrationRank.FEAST,
            "Decreto de la Congregación para el Culto Divino de 3-VI-2016",
            "Fiesta, no memoria: prevalece el decreto frente al proveedor de contraste"),
        Case(d(2026, 10, 12), "ot_28_day1", CelebrationRank.FERIAL,
            "Calendario Romano General: Aparecida es propia de Brasil",
            "Feria; Aparecida conserva su oración sin anunciarse como fiesta general"),
        Case(d(2026, 12, 12), "advent_2_day6", CelebrationRank.OPTIONAL_MEMORIAL,
            "Calendario Romano General, 12-XII", "Nuestra Señora de Guadalupe como opción, sin excluir un nombre geográfico",
            optionIds = listOf("our_lady_of_guadalupe"))
    )

    @Test
    fun everyCaseOfTheSampleMatchesItsEditorialExpectation() {
        val failures = cases.mapNotNull { c ->
            val x = info(c.date, c.rules)
            val got = listOf(x.celebration.id, x.rank, x.optionalCelebrationIds, x.transferredFrom)
            val want = listOf(c.celebrationId, c.rank, c.optionIds, c.transferredFrom)
            if (got == want) null else "${c.date}: ${c.expectation} [${c.source}] expected $want, got $got"
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun everyCaseNamesItsSourceAndExpectation() {
        cases.forEach { assertTrue("${it.date}", it.source.isNotBlank() && it.expectation.isNotBlank()) }
        assertEquals("no date is listed twice for the same rules", cases.size, cases.map { it.date to it.rules }.toSet().size)
    }

    @Test
    fun penanceOfTheSampleDays() {
        assertTrue(info(d(2026, 2, 18)).isFastDay)
        assertTrue(info(d(2026, 2, 18)).isAbstinenceDay)
        assertFalse(info(d(2026, 3, 6)).isFastDay)
        assertTrue(info(d(2026, 3, 6)).isAbstinenceDay)
        assertFalse("solemnity on a Friday", info(d(2026, 6, 12)).isAbstinenceDay)
    }

    @Test
    fun transferredCelebrationsAppearOnceInTheirYear() {
        fun daysWith(year: Int, id: String, rules: CalendarRules = CalendarRules()) =
            generateSequence(d(year, 1, 1)) { it.plusDays(1) }.takeWhile { it.year == year }
                .filter { info(it, rules).celebration.id == id }.toList()
        assertEquals(listOf(d(2024, 4, 8)), daysWith(2024, "annunciation"))
        assertEquals(listOf(d(2024, 12, 9)), daysWith(2024, "immaculate_conception"))
        assertEquals(listOf(d(2026, 5, 17)), daysWith(2026, "ascension", CalendarRules(ascensionOnSunday = true)))
        assertTrue("Matthias keeps 14-V when Ascension moves", "matthias_apostle" in ids(d(2026, 5, 14), CalendarRules(ascensionOnSunday = true)))
    }

    @Test
    fun correctedTitlesOfTheSampleStayCorrected() {
        val t = GeneralRomanSanctoral.fixed.associateBy { it.key }
        assertTrue(t.getValue("thomas_aquinas_priest").title.es.contains("presbítero"))
        assertFalse(t.getValue("thomas_aquinas_priest").title.es.contains("obispo"))
        assertTrue(t.getValue("fabian_i_pope").title.pt.contains("papa"))
    }

    /** A decree of the Dicastery (C01 inventory) and the first civil year in which the app applies it. */
    private data class Decree(
        val decreeDate: String, val key: String, val rank: CelebrationRank,
        val effectiveFromYear: Int?, val probe: (Int) -> CalendarDate
    )

    private val decrees = listOf(
        Decree("3-VI-2016", "mary_magdalene", CelebrationRank.FEAST, null) { d(it, 7, 22) },
        Decree("11-II-2018", "mary_mother_of_church", CelebrationRank.MEMORIAL, null) {
            LiturgicalCalendar.pentecost(it).plusDays(1)
        },
        Decree("25-I-2019", "paul_vi_pope", CelebrationRank.OPTIONAL_MEMORIAL, null) { d(it, 5, 29) },
        Decree("7-X-2019", "our_lady_of_loreto", CelebrationRank.OPTIONAL_MEMORIAL, null) { d(it, 12, 10) },
        Decree("18-V-2020", "faustina_kowalska_virgin", CelebrationRank.OPTIONAL_MEMORIAL, null) { d(it, 10, 5) },
        Decree("25-I-2021", "gregory_of_narek_abbot", CelebrationRank.OPTIONAL_MEMORIAL, null) { d(it, 2, 27) },
        Decree("25-I-2021", "john_of_avila_priest", CelebrationRank.OPTIONAL_MEMORIAL, null) { d(it, 5, 10) },
        Decree("25-I-2021", "hildegard_of_bingen_abbess", CelebrationRank.OPTIONAL_MEMORIAL, null) { d(it, 9, 17) },
        Decree("26-I-2021", "martha_of_bethany_mary_of_bethany_and_lazarus_of_bethany", CelebrationRank.MEMORIAL, null) { d(it, 7, 29) },
        // Published 11-II-2025 and 3-II-2026; neither decree gives another date of entry into force (C01, step 4).
        Decree("24-XII-2024", "teresa_of_calcutta_virgin", CelebrationRank.OPTIONAL_MEMORIAL, 2025) { d(it, 9, 5) },
        Decree("9-XI-2025", "john_henry_newman_priest", CelebrationRank.OPTIONAL_MEMORIAL, 2026) { d(it, 10, 9) }
    )

    @Test
    fun decreedCelebrationsHaveTheirDecreedRank() {
        val sanctoral = GeneralRomanSanctoral.fixed.associateBy { it.key }
        decrees.forEach { dec ->
            val rank = sanctoral[dec.key]?.rank
                ?: info(dec.probe(2026)).takeIf { it.celebration.id == dec.key }?.rank
            assertEquals("${dec.key} (decree ${dec.decreeDate})", dec.rank, rank)
        }
    }

    @Test
    fun decreedCelebrationsAreAdmittedFromTheirEffectiveYear() {
        decrees.forEach { dec ->
            for (year in 2026..2030) {
                val date = dec.probe(year)
                // A memorial or optional memorial may yield to a Sunday or a higher day: only check the days it can stand.
                val i = info(date)
                if (date.isSunday || i.rank == CelebrationRank.SOLEMNITY ||
                    (i.rank == CelebrationRank.FEAST && i.celebration.id != dec.key)) continue
                assertTrue("${dec.key} on $date (decree ${dec.decreeDate})", dec.key in ids(date))
            }
            dec.effectiveFromYear?.let { from ->
                assertFalse("${dec.key} before $from", dec.key in ids(dec.probe(from - 1)))
                assertTrue("${dec.key} in $from", dec.key in ids(dec.probe(from)))
            }
        }
    }

    @Test
    fun theEffectiveYearsAreThoseOfTheC01Criterion() {
        val gated = decrees.mapNotNull { dec -> dec.effectiveFromYear?.let { dec.key to it } }.toMap()
        assertEquals(gated, mapOf("teresa_of_calcutta_virgin" to 2025, "john_henry_newman_priest" to 2026))
    }

    /** C04 closing condition: the external contrast never enters the APK. */
    @Test
    fun theApkNeverReferencesAnExternalCalendarService() {
        val main = File("src/main")
        assertTrue("run from the app module", main.isDirectory)
        val hosts = listOf("litcal.johnromanodorazio.com", "calapi.inadiutorium.cz")
        val offenders = main.walkTopDown().filter { it.isFile && it.length() < 4_000_000 }
            .filter { f -> f.extension in setOf("kt", "java", "xml", "json", "gradle", "kts", "properties") }
            .filter { f -> val text = f.readText(); hosts.any { it in text } }
            .map { it.path }.toList()
        assertTrue("external calendar hosts referenced: $offenders", offenders.isEmpty())
        assertFalse(File("src/main/java/com/example/tools").resolve("litcal-contrast").exists())
    }
}
