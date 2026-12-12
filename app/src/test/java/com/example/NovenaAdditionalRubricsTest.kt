package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaAdditionalRubricsTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private data class Case(
        val file: String, val id: String, val lang: AppLanguage, val anchors: List<String>,
        val groups: List<String>, val positions: List<Int>, val style: String = "replace",
        val following: List<String> = emptyList()
    )
    private val es = AppLanguage.ES
    private val en = AppLanguage.EN
    private val pt = AppLanguage.PT

    @Test fun fourteenReviewedCombinationsKeepExactOrderAndRejectUnknownBodies() {
        val cases = listOf(
            Case("009.json", "novena-a-la-virgen-de-fatima", pt,
                listOf("(Reza-se uma dezena de Ave-Marias em saudação a Nossa Senhora de Fátima)"),
                listOf("HHHHHHHHHH"), listOf(6), "retain"),
            Case("208.json", "novena-al-beato-miguel-pro", en,
                listOf("(Pray the Glory Be here.)", "(Pray the Our Father here.)", "(Pray the Hail Mary here.)"),
                listOf("G", "F", "H"), listOf(6, 9, 11)),
            Case("037.json", "novena-a-nuestra-senora-de-lourdes", es,
                listOf("Tres Avemarías y un Gloria. Pedir la gracia que se desea obtener con esta novena."),
                listOf("HHHG"), listOf(5), "petition"),
            Case("037.json", "novena-a-nuestra-senora-de-lourdes", pt,
                listOf("Três Ave-Marias e um Glória. Pedir a graça que se deseja obter com esta novena."),
                listOf("HHHG"), listOf(5), "petition"),
            Case("042.json", "novena-a-nuestra-senora-del-buen-suceso", es,
                List(3) { "Reza un Padre nuestro, un Dios te salve, María y un Gloria al Padre" },
                List(3) { "FHG" }, listOf(4, 8, 12), following =
                listOf("San Miguel, ruega por nosotros.", "San Gabriel, ruega por nosotros.", "San Rafael, ruega por nosotros.")),
            Case("042.json", "novena-a-nuestra-senora-del-buen-suceso", en,
                List(3) { "Pray one Our Father, one Hail Mary, and one Glory Be" },
                List(3) { "FHG" }, listOf(4, 8, 12), following =
                listOf("Saint Michael, pray for us.", "Saint Gabriel, pray for us.", "Saint Raphael, pray for us.")),
            Case("042.json", "novena-a-nuestra-senora-del-buen-suceso", pt,
                List(3) { "Reze um Pai-Nosso, uma Ave-Maria e um Glória ao Pai" },
                List(3) { "FHG" }, listOf(4, 8, 12), following =
                listOf("São Miguel, rogai por nós.", "São Gabriel, rogai por nós.", "São Rafael, rogai por nós.")),
            Case("072.json", "novena-a-san-expedito", en,
                listOf("(Now pray three Our Fathers in honor of the Most Holy Trinity.)"),
                listOf("FFF"), listOf(8), "retain"),
            Case("072.json", "novena-a-san-expedito", pt,
                listOf("(Agora reze três Pai-Nossos em honra da Santíssima Trindade.)"),
                listOf("FFF"), listOf(10), "retain"),
            Case("118.json", "novena-a-san-miguel-arcangel", es,
                listOf("Rezar un Padrenuestro, tres Avemarías y Gloria."), listOf("FHHHG"), listOf(9)),
            Case("213.json", "novena-al-inmaculado-corazon-de-maria", es,
                listOf("Para alcanzarlas, rezar cinco Avemarías al Inmaculado Corazón de María."),
                listOf("HHHHH"), listOf(7), "retain"),
            Case("214.json", "novena-al-nino-jesus-de-praga", pt,
                listOf("Em união com Jesus, rezar um pai-nosso a Deus e, em seguida, três ave-marias pedindo a intercessão de Nossa Senhora junto a Seu Filho, o Menino Jesus."),
                listOf("FHHH"), listOf(7), "retain"),
            Case("222.json", "novena-de-alguinaldos", en,
                listOf("(Say the Glory Be three times.)", "(Say the Hail Mary nine times.)", "(Say the Our Father, Hail Mary and Glory Be.)"),
                listOf("GGG", "HHHHHHHHH", "FHG"), listOf(2, 10, 13), following =
                listOf("Meditation for the day", "Prayer to Saint Joseph", "Songs of Joy")),
            Case("222.json", "novena-de-alguinaldos", pt,
                listOf("(Rezar três vezes o Glória ao Pai.)", "(Rezar nove vezes a Ave-Maria.)", "(Rezar um Pai-Nosso, uma Ave-Maria e um Glória ao Pai.)"),
                listOf("GGG", "HHHHHHHHH", "FHG"), listOf(2, 10, 13), following =
                listOf("Consideração do dia", "Oração a São José", "Alegrias"))
        )
        var checked = 0
        for (c in cases) {
            val n = catalog.preload(c.id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            val formulas = mapOf('F' to CommonPrayer.OUR_FATHER, 'H' to CommonPrayer.HAIL_MARY, 'G' to CommonPrayer.GLORY_BE)
                .mapValues { commonPrayerText(it.value, c.lang) }
            val names = when (c.lang) {
                es -> mapOf('F' to "Padre nuestro", 'H' to "Avemaría", 'G' to "Gloria")
                en -> mapOf('F' to "Our Father", 'H' to "Hail Mary", 'G' to "Glory Be")
                else -> mapOf('F' to "Pai-Nosso", 'H' to "Ave-Maria", 'G' to "Glória")
            }
            val identities = mutableSetOf<String>()
            for (day in n.days) {
                val key = "${c.file} ${c.lang} D${day.dayNumber}"
                val raw = day.prayer.get(c.lang)
                val p = parts(raw)
                val positions = when {
                    c.file == "072.json" && c.lang == pt && day.dayNumber == 7 -> listOf(9)
                    c.file == "222.json" && day.dayNumber == 1 -> listOf(2, 9, 12)
                    c.file == "222.json" && day.dayNumber == 5 -> listOf(2, 11, 14)
                    else -> c.positions
                }
                assertEquals(key, c.file != "222.json", raw == day.meditation.get(c.lang))
                assertEquals(key, positions, p.indices.filter { p[it] in c.anchors })
                assertEquals(key, c.anchors, positions.map { p[it] })
                if (c.following.isNotEmpty()) assertEquals(key, c.following, positions.map { p[it + 1] })
                assertTrue(key, formulas.values.none { it in p })
                val groups = c.groups.map { group -> group.map { names.getValue(it) } }
                val expectedBlocks = positions.zip(groups).map { (at, steps) -> NovenaCountBlock(at, steps) }
                val blocks = novenaCountBlocks(c.id, c.lang, p)
                assertEquals(key, expectedBlocks, blocks)
                val developed = c.groups.map { group -> group.map { formulas.getValue(it) } }
                val expected = p.flatMapIndexed { i, paragraph ->
                    val g = positions.indexOf(i)
                    if (g == -1) listOf(paragraph) else when (c.style) {
                        "retain" -> listOf(paragraph) + developed[g]
                        "petition" -> developed[g] + paragraph.substringAfter(". ")
                        else -> developed[g]
                    }
                }
                val audio = parts(novenaNarrationText(c.id, c.lang, raw))
                assertEquals(key, expected, audio)
                for (formula in formulas.values) {
                    assertEquals(key, developed.flatten().count { it == formula }, audio.count { it == formula })
                }
                if (day.editorialNote.get(c.lang).isNotBlank())
                    assertFalse(key, audio.contains(day.editorialNote.get(c.lang)))
                val identity = novenaCounterIdentity(c.id, c.lang, day.dayNumber, raw, blocks)
                assertTrue(key, identities.add(identity))
                val full = groups.map { it.size.toString() }
                val saved = listOf(identity) + full
                assertArrayEquals(key, groups.map { it.size }.toIntArray(), restoreNovenaCounts(saved, identity, blocks))
                assertNull(key, restoreNovenaCounts(saved + "0", identity, blocks))
                for (j in groups.indices) {
                    for (bad in listOf("-1", (groups[j].size + 1).toString(), "1.5")) {
                        val values = saved.toMutableList().apply { set(j + 1, bad) }
                        assertNull(key, restoreNovenaCounts(values, identity, blocks))
                    }
                    val at = positions[j]
                    val anchor = p[at]
                    val alterations = listOf(
                        p.toMutableList().apply { set(at, anchor + "?") },
                        p.toMutableList().apply { set(0, p[0] + "?") },
                        p.toMutableList().apply { add(at, developed[j].first()) },
                        p.toMutableList().apply { add(at + 1, developed[j].first()) },
                        p.toMutableList().apply { add(at, anchor) },
                        p.toMutableList().apply { removeAt(at); add(at - 1, anchor) }
                    )
                    for (changed in alterations) {
                        assertTrue(key, novenaCountBlocks(c.id, c.lang, changed).isEmpty())
                        val altered = changed.joinToString("\n\n")
                        assertEquals(key, altered, novenaNarrationText(c.id, c.lang, altered))
                    }
                }
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, c.lang, day.dayNumber + 1, raw, blocks), blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity("unknown", c.lang, day.dayNumber, raw, blocks), blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, c.lang, day.dayNumber, raw, blocks.dropLast(1)), blocks))
                assertTrue(key, novenaCountBlocks("unknown", c.lang, p).isEmpty())
                assertEquals(key, raw, novenaNarrationText("unknown", c.lang, raw))
                for (other in AppLanguage.entries.filter { it != c.lang }) {
                    assertTrue(key, novenaCountBlocks(c.id, other, p).isEmpty())
                    assertEquals(key, raw, novenaNarrationText(c.id, other, raw))
                    assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, other, day.dayNumber, raw, blocks), blocks))
                }
                checked++
            }
            println("ADDITIONAL_RUBRIC,${c.file},${c.id},${c.lang.code},9,${if (c.file in listOf("009.json", "208.json")) "new_explicit" else "legacy_guard"}")
        }
        assertEquals(126, checked)
    }

    @Test fun fatimaAndProOtherFamiliesAreNotExpandedByAnalogy() {
        for ((id, selected) in listOf("novena-a-la-virgen-de-fatima" to pt, "novena-al-beato-miguel-pro" to en)) {
            for (day in catalog.preload(id).days) for (lang in AppLanguage.entries.filter { it != selected }) {
                val raw = day.prayer.get(lang)
                if (id == "novena-al-beato-miguel-pro") {
                    // Lot 58 independently reviewed these exact local rubrics;
                    // never import the EN repeat-introduction rubric by analogy.
                    val p = parts(raw)
                    val formulas = listOf(CommonPrayer.GLORY_BE, CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY)
                        .map { commonPrayerText(it, lang) }
                    assertEquals(listOf(6, 9, 11), novenaCountBlocks(id, lang, p).map { it.paragraph })
                    assertEquals(p.mapIndexed { i, s -> listOf(6, 9, 11).indexOf(i).let { if (it < 0) s else formulas[it] } }.joinToString("\n\n"),
                        novenaNarrationText(id, lang, raw))
                    continue
                }
                assertTrue(novenaCountBlocks(id, lang, parts(raw)).isEmpty())
                assertEquals(raw, novenaNarrationText(id, lang, raw))
            }
        }
    }

    @Test fun becketEditorialGrammarPreservesHistoricalRestorationAndFatimaContextIsSeparate() {
        val becket = catalog.preload("novena-a-santo-tomas-becket")
        val old = mapOf(es to "63e161bb6e59b75d7e6358a42631057f6e6d5ec131eb41340aad3234ca898d27",
            en to "03ea0ded1373b740dde40c510598da29dec5b2b28276f69bcba2531ab958c200",
            pt to "596fa7d29e0bf28868486519653ddb4a4f3e6ae3d471a322e73552dace73baa2")
        for (day in becket.days) for (lang in AppLanguage.entries) {
            val raw = day.prayer.get(lang)
            assertEquals(raw, day.meditation.get(lang))
            val p = parts(raw)
            if (lang == en) {
                assertEquals(1, Regex("to live according").findAll(raw).count())
                assertFalse(raw.contains("to living according"))
                assertTrue(day.editorialNote.en.contains("the 2025 witness reads to living according"))
                val prior = parts(raw.replace("to live according", "to living according"))
                assertEquals(old.getValue(lang), reviewedBodyFingerprint(prior))
                assertTrue(novenaCountBlocks(becket.id, lang, prior).isEmpty())
            } else assertEquals(old.getValue(lang), reviewedBodyFingerprint(p))
            assertEquals(14, novenaCountBlocks(becket.id, lang, p).single().paragraph)
            assertFalse(novenaNarrationText(becket.id, lang, raw).contains(day.editorialNote.get(lang)))
        }
        val fatima = catalog.preload("novena-a-la-virgen-de-fatima")
        for (day in fatima.days) for (lang in AppLanguage.entries) {
            val raw = day.prayer.get(lang)
            assertEquals(raw, day.meditation.get(lang))
            assertTrue(day.requiresEditorialContext(lang))
            assertTrue(day.editorialSourceFor(lang)?.contains("20000626_message-fatima_") == true)
            val note = day.editorialNote.get(lang)
            assertTrue(note.contains("1508"))
            assertTrue(note.contains("2735"))
            assertTrue(note.contains(when (lang) { es -> "no garantiza"; en -> "does not guarantee"; else -> "não garante" }))
            assertFalse(novenaNarrationText(fatima.id, lang, raw).contains(note))
        }
    }
}
