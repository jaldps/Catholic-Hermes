package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.*
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaLot65BodiesTest {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)
    private fun parts(raw: String) = raw.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)

    @Test fun writtenCarmenHailsAreExactAndRestoreOnlyMatchingIdentity() {
        val id = "novena-a-la-virgen-del-carmen"
        val lang = AppLanguage.ES
        val n = catalog.preload(id)
        assertEquals((1..9).toList(), n.days.map { it.dayNumber })
        val expected = listOf(NovenaCountBlock(5, List(3) { "Avemaría" }, listOf(6,7,8)))
        val identities = mutableSetOf<String>()
        for (d in n.days) {
            val raw = d.prayer.get(lang)
            val p = parts(raw)
            assertEquals(raw, d.meditation.get(lang))
            assertEquals(16, p.size)
            assertTrue(p[5].endsWith("(rezar tres avemarías)"))
            assertEquals(commonPrayerText(CommonPrayer.HAIL_MARY,lang), p[6])
            assertEquals(listOf(p[6],p[6],p[6]), p.subList(6,9))
            assertEquals(3,p.count { it == p[6] })
            assertEquals(expected, novenaCountBlocks(id,lang,p))
            assertEquals(raw, novenaNarrationText(id,lang,raw))
            val identity = novenaCounterIdentity(id,lang,d.dayNumber,raw,expected)
            assertTrue(identities.add(identity))
            for (k in 0..3) assertArrayEquals(intArrayOf(k), restoreNovenaCounts(listOf(identity,k.toString()),identity,expected))
            for (bad in listOf("-1","4","1.5")) assertNull(restoreNovenaCounts(listOf(identity,bad),identity,expected))
            val saved = listOf(identity,"2")
            assertNull(restoreNovenaCounts(saved+"0",identity,expected))
            assertNull(restoreNovenaCounts(saved,novenaCounterIdentity(id,lang,d.dayNumber+1,raw,expected),expected))
            assertNull(restoreNovenaCounts(saved,novenaCounterIdentity("other",lang,d.dayNumber,raw,expected),expected))
            assertNull(restoreNovenaCounts(saved,novenaCounterIdentity(id,AppLanguage.EN,d.dayNumber,raw,expected),expected))
            assertNull(restoreNovenaCounts(saved,novenaCounterIdentity(id,lang,d.dayNumber,raw,emptyList()),expected))
            fun rejects(changed: List<String>) {
                assertTrue(novenaCountBlocks(id,lang,changed).isEmpty())
                val body = changed.joinToString("\n\n")
                assertEquals(body,novenaNarrationText(id,lang,body))
            }
            for (i in p.indices) rejects(p.toMutableList().apply { set(i,p[i]+"?") })
            for (i in 5..8) rejects(p.toMutableList().apply { add(i,p[i]) })
            rejects(p.dropLast(1))
            assertTrue(novenaCountBlocks("other",lang,p).isEmpty())
            assertTrue(novenaCountBlocks(id,AppLanguage.EN,p).isEmpty())
            assertTrue(novenaCountBlocks(id,AppLanguage.PT,p).isEmpty())
            assertTrue(novenaCountBlocks(id,AppLanguage.PT,parts(d.prayer.get(AppLanguage.PT))).isEmpty())
        }
        println("LOT65_SEQUENCE,015.json,$id,es,9,written_guard")
    }

    @Test fun contextualRosaryGuideRejectsEveryChangedParagraphWithoutAddingRecitations() {
        val id = "novena-a-la-virgen-del-rosario"
        val n = catalog.preload(id)
        assertEquals((1..9).toList(),n.days.map { it.dayNumber })
        for (lang in listOf(AppLanguage.EN,AppLanguage.PT)) {
            val first = parts(n.days.first().prayer.get(lang))
            for (d in n.days) {
                val raw = d.prayer.get(lang)
                val p = parts(raw)
                assertEquals(raw,d.meditation.get(lang))
                assertEquals(31,p.size)
                assertEquals(first.subList(12,31),p.subList(12,31))
                assertEquals(12,novenaRosaryGuideAnchor(id,lang,p))
                assertTrue(novenaCountBlocks(id,lang,p).isEmpty())
                assertEquals(raw,novenaNarrationText(id,lang,raw))
                for (i in p.indices) assertNull(novenaRosaryGuideAnchor(id,lang,p.toMutableList().apply { set(i,p[i]+"?") }))
                assertNull(novenaRosaryGuideAnchor(id,lang,p+"extra"))
                assertNull(novenaRosaryGuideAnchor(id,lang,p.dropLast(1)))
                assertNull(novenaRosaryGuideAnchor("other",lang,p))
                for (other in AppLanguage.entries.filter { it != lang }) assertNull(novenaRosaryGuideAnchor(id,other,p))
                assertNull(novenaRosaryGuideAnchor(id,AppLanguage.ES,parts(d.prayer.get(AppLanguage.ES))))
            }
            println("LOT65_GUIDE,016.json,$id,${lang.code},9,contextual_rosary_link")
        }
    }
}
