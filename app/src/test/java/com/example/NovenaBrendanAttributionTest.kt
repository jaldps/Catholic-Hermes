package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.CommonPrayer
import com.example.ui.screens.commonPrayerText
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaCounterIdentity
import com.example.ui.screens.novenaNarrationText
import com.example.ui.screens.novenaSharedPrayerText
import com.example.ui.screens.restoreNovenaCounts
import com.example.ui.screens.reviewedBodyFingerprint
import org.junit.Assert.*
import org.junit.Test

class NovenaBrendanAttributionTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private fun paragraphs(s: String) = s.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun creditRemainsVisibleWithoutEnteringAudioAndEveryPrayerReversesExactly() {
        val n = catalog.preload("novena-a-san-brandan")
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        var checked = 0
        for (lang in AppLanguage.entries) {
            val (credit, oldSha, context) = when (lang) {
                AppLanguage.ES -> Triple("Tomado de St Anthony’s Treasury, 1916", "0ebff3d7cfd1ba608720daac6ae198a96a247ac7ac62fe5ef263646e9b52bae7", "tolerar abusos")
                AppLanguage.EN -> Triple("from St Anthony’s Treasury, 1916", "671eca00d2cd8395ecd728ac19928a5204b5452886f62428bd561a31007c23e3", "enduring abuse")
                AppLanguage.PT -> Triple("Do St Anthony’s Treasury, 1916", "b8dc66850903f8504c6088d429d37f1d0818524328b6cf1ac04bd3caad19752e", "tolerar abusos")
            }
            val full = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE).map { commonPrayerText(it, lang) }
            for (d in n.days) {
                val key = "${lang.code} D${d.dayNumber}"
                val raw = d.prayer.get(lang)
                val p = paragraphs(raw)
                assertEquals(key, raw, d.meditation.get(lang))
                assertEquals(key, 16, p.size)
                val old = p.take(10) + credit + p.drop(10)
                assertEquals(key, oldSha, reviewedBodyFingerprint(old))
                assertTrue(key, d.requiresEditorialContext(lang))
                val note = d.editorialNote.get(lang)
                assertTrue(key, note.startsWith(credit + "."))
                assertTrue(key, note.contains(context))
                assertFalse(key, raw.contains(credit))
                val shared = novenaSharedPrayerText(raw, "Editorial", note, d.editorialSourceFor(lang))
                assertEquals(key, listOfNotNull(raw, "Editorial\n\n$note", d.editorialSourceFor(lang)).joinToString("\n\n"), shared)
                val blocks = novenaCountBlocks(n.id, lang, p)
                assertEquals(key, 1, blocks.size)
                assertEquals(key, 12, blocks.single().paragraph)
                assertEquals(key, 3, blocks.single().steps.size)
                assertTrue(key, blocks.single().writtenParagraphs.isEmpty())
                val audio = novenaNarrationText(n.id, lang, raw)
                assertEquals(key, p.take(10) + full + p.drop(13), paragraphs(audio))
                assertFalse(key, audio.contains(credit))
                assertFalse(key, audio.contains(note))
                val identity = novenaCounterIdentity(n.id, lang, d.dayNumber, raw, blocks)
                assertArrayEquals(intArrayOf(2), restoreNovenaCounts(listOf(identity, "2"), identity, blocks))
                for (changed in listOf(old,
                    p.toMutableList().apply { set(2, p[2] + "?") },
                    p.toMutableList().apply { add(10, full.first()) },
                    p.toMutableList().apply { set(11, p[11] + "?") })) {
                    val text = changed.joinToString("\n\n")
                    val rejected = novenaCountBlocks(n.id, lang, changed)
                    assertTrue(key, rejected.isEmpty())
                    assertEquals(key, text, novenaNarrationText(n.id, lang, text))
                    val rejectedIdentity = novenaCounterIdentity(n.id, lang, d.dayNumber, text, rejected)
                    assertNull(key, restoreNovenaCounts(listOf(identity, "2"), rejectedIdentity, rejected))
                }
                checked++
            }
        }
        assertEquals(27, checked)
    }
}
