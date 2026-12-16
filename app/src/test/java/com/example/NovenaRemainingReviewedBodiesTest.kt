package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaRemainingReviewedBodiesTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    private data class Case(val file: String, val id: String, val lang: AppLanguage,
        val sizes: String, val anchors: String, val steps: String, val written: String,
        val form: String, val labels: String, val verse: String, val med: String, val kind: String)
    private val cases = listOf(
        Case("001.json", "novena-a-la-beata-chiara-badano", AppLanguage.ES, "13,13,13,13,13,13,13,13,15", "end-10", "FHG", "", "packed", "Padre nuestro.\\nDios te salve, María.\\nGloria al Padre.", "", "equal", "legacy_guard"),
        Case("001.json", "novena-a-la-beata-chiara-badano", AppLanguage.EN, "13,13,13,13,13,13,13,13,15", "end-10", "FHG", "", "packed", "Our Father\\nHail Mary\\nGlory Be", "", "equal", "legacy_guard"),
        Case("001.json", "novena-a-la-beata-chiara-badano", AppLanguage.PT, "13,13,13,13,13,13,13,13,15", "end-10", "FHG", "", "packed", "Pai-Nosso.\\nAve-Maria.\\nGlória ao Pai.", "", "equal", "legacy_guard"),
        Case("004.json", "novena-a-la-medalla-milagrosa", AppLanguage.ES, "26", "7,23", "III;III", "", "dialog", "R. Ruega por nosotros que recurrimos a ti. (3 veces)", "V. Oh María, sin pecado concebida,", "equal", "legacy_guard"),
        Case("004.json", "novena-a-la-medalla-milagrosa", AppLanguage.EN, "26", "7,23", "III;III", "", "dialog", "R. Pray for us who have recourse to thee. (3 times)", "V. O Mary, conceived without sin,", "equal", "legacy_guard"),
        Case("004.json", "novena-a-la-medalla-milagrosa", AppLanguage.PT, "26", "7,23", "III;III", "", "dialog", "R. Rogai por nós que recorremos a vós. (3 vezes)", "V. Ó Maria concebida sem pecado,", "equal", "legacy_guard"),
        Case("006.json", "novena-a-la-preciosa-sangre", AppLanguage.EN, "19", "15", "FHG", "", "triplet", "Our Father|Hail Mary|Glory be", "", "equal", "legacy_guard"),
        Case("011.json", "novena-a-la-virgen-de-la-caridad-de-cobre", AppLanguage.EN, "18", "11", "FHG", "12,13,14", "written", "", "", "equal", "written_guard"),
        Case("011.json", "novena-a-la-virgen-de-la-caridad-de-cobre", AppLanguage.PT, "18", "11", "FHG", "12,13,14", "written", "", "", "equal", "written_guard"),
        Case("016.json", "novena-a-la-virgen-del-rosario", AppLanguage.ES, "26", "9", "FFFHHHGGG", "10,11,12,13,14,15,16,17,18", "written", "", "", "equal", "written_guard"),
        Case("031.json", "novena-a-nuestra-senora-de-la-esperanza", AppLanguage.ES, "63", "60", "HHH", "", "simple", "Dios te salve, María. (3 veces)", "", "equal", "legacy_guard"),
        Case("031.json", "novena-a-nuestra-senora-de-la-esperanza", AppLanguage.EN, "63", "60", "HHH", "", "simple", "Hail Mary x3", "", "equal", "legacy_guard"),
        Case("031.json", "novena-a-nuestra-senora-de-la-esperanza", AppLanguage.PT, "63", "60", "HHH", "", "simple", "Ave-Maria (3 vezes)", "", "equal", "legacy_guard"),
        Case("055.json", "novena-a-san-benito-de-nursia", AppLanguage.ES, "16", "5,10", "HHH;FHG", "6,7,8;11,12,13", "written", "", "", "equal", "written_guard"),
        Case("074.json", "novena-a-san-francisco-de-asis", AppLanguage.ES, "13", "7", "FHG", "8,9,10", "written", "", "", "equal", "written_guard"),
        Case("074.json", "novena-a-san-francisco-de-asis", AppLanguage.EN, "17", "9", "GGG", "10,12,14", "written", "", "", "equal", "written_guard"),
        Case("074.json", "novena-a-san-francisco-de-asis", AppLanguage.PT, "39", "27", "FFFHHHGGG", "28,29,30,31,32,33,34,35,36", "written", "", "", "equal", "written_guard"),
        Case("079.json", "novena-a-san-gerardo-mayela", AppLanguage.ES, "9", "6", "HHH", "", "simple", "Dios te salve, María. (3 veces)", "", "equal", "legacy_guard"),
        Case("079.json", "novena-a-san-gerardo-mayela", AppLanguage.EN, "9", "6", "HHH", "", "simple", "Hail Mary x3", "", "equal", "legacy_guard"),
        Case("079.json", "novena-a-san-gerardo-mayela", AppLanguage.PT, "9", "6", "HHH", "", "simple", "Ave-Maria (3 vezes)", "", "equal", "legacy_guard"),
        Case("104.json", "novena-a-san-judas-tadeo", AppLanguage.ES, "52", "32,33", "III;III", "", "invocation", "¡Oh Apóstol Bendito con confianza te invocamos! (decir 3 veces)|¡Oh San Judas, esperanza del desesperado, ayúdame en mi aflicción! (decir 3 veces)", "", "equal", "legacy_guard"),
        Case("131.json", "novena-a-san-roque", AppLanguage.ES, "10", "7", "III", "", "invocation", "San Roque, ruega por nosotros. (3 veces)", "", "equal", "legacy_guard"),
        Case("131.json", "novena-a-san-roque", AppLanguage.EN, "10", "7", "III", "", "invocation", "St. Rocco, pray for us – 3 times.", "", "equal", "legacy_guard"),
        Case("131.json", "novena-a-san-roque", AppLanguage.PT, "10", "7", "III", "", "invocation", "São Roque, rogai por nós (3 vezes).", "", "equal", "legacy_guard"),
        Case("141.json", "novena-a-santa-bernardita", AppLanguage.ES, "18", "15", "III", "", "invocation", "Oh María, sin pecado concebida, ruega por nosotros que recurrimos a ti. (3 veces)", "", "equal", "legacy_guard"),
        Case("141.json", "novena-a-santa-bernardita", AppLanguage.EN, "18", "15", "III", "", "invocation", "O Mary conceived without sin, pray for us who have recourse to Thee. (Repeat three times)", "", "equal", "legacy_guard"),
        Case("141.json", "novena-a-santa-bernardita", AppLanguage.PT, "18", "15", "III", "", "invocation", "Ó Maria concebida sem pecado, rogai por nós que recorremos a vós. (3 vezes)", "", "equal", "legacy_guard"),
        Case("195.json", "novena-a-santa-teresita-del-nino-jesus", AppLanguage.ES, "27", "8", "HHH", "9,10,11", "written", "", "", "equal", "written_guard"),
        Case("195.json", "novena-a-santa-teresita-del-nino-jesus", AppLanguage.PT, "14", "9", "FHG", "", "simple", "Pai-Nosso e Ave-Maria e Glória ao Pai.", "", "equal", "legacy_guard"),
        Case("221.json", "novena-de-abandono", AppLanguage.ES, "10,11,12,11,10,11,11,11,12", "end-5", "IIIIIIIIII", "", "invocation", "¡Oh Jesús, me abandono en Ti, ocúpate Tú de todo! (10 veces)", "", "equal", "legacy_guard"),
        Case("221.json", "novena-de-abandono", AppLanguage.EN, "10,11,12,11,10,11,11,11,12", "end-5", "IIIIIIIIII", "", "invocation", "O Jesus, I surrender myself to You, take care of everything! (10 times)", "", "equal", "legacy_guard"),
        Case("221.json", "novena-de-abandono", AppLanguage.PT, "10,11,12,11,10,11,11,11,12", "end-5", "IIIIIIIIII", "", "invocation", "Ó Jesus, eu me abandono em Ti, cuida de tudo! (10 vezes)", "", "equal", "legacy_guard"),
        Case("243.json", "novena-por-las-almas-del-purgatorio", AppLanguage.EN, "29", "6", "FH", "7,8", "written", "", "", "equal", "written_guard"),
        Case("243.json", "novena-por-las-almas-del-purgatorio", AppLanguage.PT, "29", "6", "FH", "7,8", "written", "", "", "equal", "written_guard"),
        Case("270.json", "novena-a-nuestra-senora-de-suyapa", AppLanguage.ES, "35,35,36,35,35,36,35,35,37", "end-12", "FHG", "", "simple", "Padre Nuestro, Ave María, Gloria.", "Oraciones Marianas", "empty", "legacy_guard"),
        Case("270.json", "novena-a-nuestra-senora-de-suyapa", AppLanguage.EN, "35,35,36,35,35,36,35,35,37", "end-12", "FHG", "", "simple", "Our Father, Hail Mary, Glory Be.", "Marian Prayers", "empty", "legacy_guard"),
        Case("270.json", "novena-a-nuestra-senora-de-suyapa", AppLanguage.PT, "35,35,36,35,35,36,35,35,37", "end-12", "FHG", "", "simple", "Pai-Nosso, Ave-Maria, Glória.", "Orações Marianas", "empty", "legacy_guard"),
    )
    @Test fun allReviewedDaysKeepExactRitualOrderAndRejectUnknownBodies() {
        var checked = 0
        for (c in cases) {
            val lang = c.lang
            val n = catalog.preload(c.id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            val names = when (lang) {
                AppLanguage.ES -> mapOf('F' to "Padre nuestro", 'H' to "Avemaría", 'G' to "Gloria", 'I' to "Invocación")
                AppLanguage.EN -> mapOf('F' to "Our Father", 'H' to "Hail Mary", 'G' to "Glory Be", 'I' to "Invocation")
                AppLanguage.PT -> mapOf('F' to "Pai-Nosso", 'H' to "Ave-Maria", 'G' to "Glória", 'I' to "Invocação")
            }
            val formulas = mapOf('F' to CommonPrayer.OUR_FATHER, 'H' to CommonPrayer.HAIL_MARY, 'G' to CommonPrayer.GLORY_BE)
                .mapValues { commonPrayerText(it.value, lang) }
            val identities = mutableSetOf<String>()
            for (day in n.days) {
                val key = c.file + " " + lang.code + " D" + day.dayNumber
                val raw = day.prayer.get(lang)
                val p = parts(raw)
                val sizes = c.sizes.split(',').map(String::toInt)
                val size = if (sizes.size == 1) sizes.single() else sizes[day.dayNumber - 1]
                assertEquals(key, size, p.size)
                assertEquals(key, if (c.med == "empty") "" else raw, day.meditation.get(lang))
                val anchors = c.anchors.split(',').map { if (it.startsWith("end-")) size - it.substring(4).toInt() else it.toInt() }
                val seqs = c.steps.split(';')
                val written = if (c.written.isEmpty()) List(anchors.size) { emptyList<Int>() }
                    else c.written.split(';').map { group -> group.split(',').map(String::toInt) }
                val expected = anchors.zip(seqs).mapIndexed { j, (at, seq) ->
                    NovenaCountBlock(at, seq.map { names.getValue(it) }, written[j])
                }
                val blocks = novenaCountBlocks(c.id, lang, p)
                assertEquals(key, expected, blocks)
                val audio = novenaNarrationText(c.id, lang, raw)
                if (c.form == "written") {
                    val positions = written.flatten()
                    val prayers = seqs.joinToString("").map { formulas.getValue(it) }
                    assertEquals(key, prayers, positions.map { p[it] })
                    assertEquals(key, positions, p.indices.filter { p[it] in formulas.values })
                    assertEquals(key, raw, audio)
                } else {
                    assertTrue(key, p.none { it in formulas.values })
                    val edits = mutableMapOf<Int, List<String>>()
                    val labels = c.labels.split('|').map { it.replace("\\n", "\n") }
                    for ((j, at) in anchors.withIndex()) {
                        if (c.form == "triplet") {
                            assertEquals(key, labels, p.subList(at - 2, at + 1))
                            edits[at - 2] = seqs[j].map { formulas.getValue(it) }
                            edits[at - 1] = emptyList()
                            edits[at] = emptyList()
                        } else {
                            val label = if (labels.size == 1) labels.single() else labels[j]
                            assertEquals(key, label, if(c.form == "packed") p[at].lines().map(String::trim).joinToString("\n") else p[at])
                            if (c.form == "dialog" || c.form == "invocation") {
                                val invocation = label.substringBefore(" (").substringBefore(" – 3 times.")
                                assertNotEquals(key, label, invocation)
                                if (c.form == "dialog") {
                                    assertEquals(key, c.verse, p[at - 1])
                                    edits[at - 1] = List(seqs[j].length) { c.verse.removePrefix("V. ") + " " + invocation.removePrefix("R. ") }
                                    edits[at] = emptyList()
                                } else edits[at] = List(seqs[j].length) { invocation }
                            } else {
                                if (c.file == "270.json") assertEquals(key, c.verse, p[at + 1])
                                edits[at] = seqs[j].map { formulas.getValue(it) }
                            }
                        }
                    }
                    assertEquals(key, p.flatMapIndexed { i, paragraph -> edits[i] ?: listOf(paragraph) }, parts(audio))
                }
                val note = day.editorialNote.get(lang)
                if (note.isNotBlank()) assertFalse(key, audio.contains(note))
                val identity = novenaCounterIdentity(c.id, lang, day.dayNumber, raw, blocks)
                assertTrue(key, identities.add(identity))
                val saved = listOf(identity) + blocks.map { it.steps.size.toString() }
                assertArrayEquals(key, blocks.map { it.steps.size }.toIntArray(), restoreNovenaCounts(saved, identity, blocks))
                assertNull(key, restoreNovenaCounts(saved + "0", identity, blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, lang, day.dayNumber + 1, raw, blocks), blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity("other", lang, day.dayNumber, raw, blocks), blocks))
                assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, lang, day.dayNumber, raw, blocks.dropLast(1)), blocks))
                for ((j, block) in blocks.withIndex()) {
                    for (count in 0..block.steps.size) {
                        val value = saved.toMutableList().apply { set(j + 1, count.toString()) }
                        assertEquals(key, count, restoreNovenaCounts(value, identity, blocks)!![j])
                    }
                    for (bad in listOf("-1", (block.steps.size + 1).toString(), "1.5")) {
                        assertNull(key, restoreNovenaCounts(saved.toMutableList().apply { set(j + 1, bad) }, identity, blocks))
                    }
                    val at = block.paragraph
                    val changedBodies = listOf(
                        p.toMutableList().apply { set(0, p[0] + "?") },
                        p.toMutableList().apply { set(at, p[at] + "?") },
                        p.toMutableList().apply { add(at, p[at]) },
                        p.toMutableList().apply { removeAt(at); add(at - 1, p[at]) },
                        p.toMutableList().apply { add(at + 1, formulas.getValue('H')) },
                        p.toMutableList().apply { set(at + 1, p[at + 1] + "?") }
                    )
                    for (changed in changedBodies) {
                        assertTrue(key, novenaCountBlocks(c.id, lang, changed).isEmpty())
                        val changedRaw = changed.joinToString("\n\n")
                        assertEquals(key, changedRaw, novenaNarrationText(c.id, lang, changedRaw))
                    }
                }
                assertTrue(key, novenaCountBlocks("unreviewed", lang, p).isEmpty())
                for (other in AppLanguage.entries.filter { it != lang }) {
                    assertTrue(key, novenaCountBlocks(c.id, other, p).isEmpty())
                    assertNull(key, restoreNovenaCounts(saved, novenaCounterIdentity(c.id, other, day.dayNumber, raw, blocks), blocks))
                }
                checked++
            }
            println(listOf("REMAINING_GUARD", c.file, c.id, lang.code, "9", c.kind).joinToString(","))
        }
        assertEquals(333, checked)
    }
}
