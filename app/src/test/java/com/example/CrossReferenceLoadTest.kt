package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.repository.BibleEditionCatalog
import com.example.data.repository.CatholicDataRepository
import com.example.data.xref.CrossReferenceTuning
import com.example.data.xref.VerseRef
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * How many Bible chapters the cross-reference views open, before and after the light reads, with the very
 * same references, order, numbering, votes, labels and previews. The "before" figures are the shipped
 * behaviour of the base, reproduced by turning the switches of [CrossReferenceTuning] off.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CrossReferenceLoadTest {
    private val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext())

    @Before fun defaults() = CrossReferenceTuning.restoreDefaults()
    @After fun close() { CrossReferenceTuning.restoreDefaults(); repo.close() }

    private fun base() {
        CrossReferenceTuning.lightFocus = false
        CrossReferenceTuning.reuseChapters = false
    }

    private fun <T> reads(block: () -> T): Pair<T, Int> {
        CrossReferenceTuning.resetCounters()
        val value = block()
        return value to CrossReferenceTuning.chapterReads.get()
    }

    private fun report(case: String, before: Int, after: Int) = println("F2B-MEDIDA $case: capitulos abiertos antes=$before despues=$after")

    /** Long chapters of each bundled language, in that edition's own numbering (Ps 118 is the Vulgate's 119). */
    private val chapters = listOf(
        Triple(AppLanguage.ES, "psa", 118), Triple(AppLanguage.ES, "joh", 3), Triple(AppLanguage.EN, "mat", 5),
        Triple(AppLanguage.PT, "rom", 8), Triple(AppLanguage.ES, "isa", 53)
    )

    @Test fun theStudyChapterWebOpensNoChapterToDrawItsArcs() {
        for ((language, book, chapter) in chapters) {
            val edition = BibleEditionCatalog.initialDefault(language)
            base()
            val (before, readsBefore) = reads { repo.chapterCrossReferenceFocus(book, chapter, language, edition) }
            CrossReferenceTuning.restoreDefaults()
            val (after, readsAfter) = reads { repo.chapterCrossReferenceFocus(book, chapter, language, edition) }
            report("red del capitulo $language $book $chapter (${before.size} arcos)", readsBefore, readsAfter)
            assertTrue("$book $chapter has a web", before.isNotEmpty())
            // The same arcs, in the same order: each verse's three strongest links, verse by verse.
            assertEquals("$book $chapter", before, after)
            assertEquals(0, readsAfter)
            assertEquals(before.size, readsBefore)
            val perVerse = after.groupBy { it.first.verse }
            assertTrue(perVerse.values.all { it.size in 1..3 })
            assertEquals(perVerse.keys.sorted(), perVerse.keys.toList())
        }
        assertEquals(0, CrossReferenceTuning.atlasReads.get())
    }

    @Test fun oneVerseOpensEachTargetChapterOnceWithIdenticalReferences() {
        var totalBefore = 0
        var totalAfter = 0
        val cases = listOf(
            Triple(AppLanguage.ES, "bundled", VerseRef("joh", 3, 16)),
            Triple(AppLanguage.EN, "bundled", VerseRef("gen", 1, 1)),
            Triple(AppLanguage.PT, "bundled", VerseRef("rom", 8, 28)),
            Triple(AppLanguage.ES, "es.lbl", VerseRef("joh", 1, 1)),
            Triple(AppLanguage.EN, "en.drbcr", VerseRef("joh", 14, 6)),
            Triple(AppLanguage.PT, "pt.bs", VerseRef("mat", 5, 3))
        )
        for ((language, edition, v) in cases) {
            base()
            val (before, readsBefore) = reads { repo.crossReferences(v.bookId, v.chapter, v.verse, language, 60, edition) }
            CrossReferenceTuning.restoreDefaults()
            val (after, readsAfter) = reads { repo.crossReferences(v.bookId, v.chapter, v.verse, language, 60, edition) }
            report("lista de $language $edition ${v.bookId} ${v.chapter}:${v.verse} (${after.size} lugares)", readsBefore, readsAfter)
            assertTrue("$edition $v", after.isNotEmpty())
            // Same references, order, votes, destinations, labels and quoted text.
            assertEquals("$edition $v", before, after)
            assertEquals(before.size, readsBefore)
            assertEquals(after.map { it.reference.target.bookId to it.reference.target.chapter }.distinct().size, readsAfter)
            totalBefore += readsBefore; totalAfter += readsAfter
        }
        report("lista, seis versiculos", totalBefore, totalAfter)
        assertTrue(totalAfter < totalBefore)
    }

    @Test fun bareTargetsKeepTheOrderAndLimitOfTheResolvedList() {
        for (language in AppLanguage.entries) for (edition in listOf("bundled", BibleEditionCatalog.initialDefault(language))) {
            for (v in listOf(VerseRef("joh", 3, 16), VerseRef("gen", 1, 1), VerseRef("rom", 5, 8))) for (limit in listOf(3, 12, 60)) {
                val (targets, readsTargets) = reads { repo.crossReferenceTargets(v.bookId, v.chapter, v.verse, language, limit, edition) }
                val resolved = repo.crossReferences(v.bookId, v.chapter, v.verse, language, limit, edition)
                assertEquals("$language $edition $v $limit", resolved.map { it.reference }, targets)
                assertEquals(0, readsTargets)
                assertTrue(targets.size <= limit)
            }
        }
    }

    @Test fun passageSheetsAreIdenticalWithFewerChapterReads() {
        for ((raw, language) in listOf("psa 23" to AppLanguage.ES, "joh 3:16-21" to AppLanguage.EN, "rom 8" to AppLanguage.PT, "gen 1" to AppLanguage.ES)) {
            val edition = BibleEditionCatalog.initialDefault(language)
            base()
            val (before, readsBefore) = reads { repo.passageCrossReferences(raw, language, edition) }
            CrossReferenceTuning.restoreDefaults()
            val (after, readsAfter) = reads { repo.passageCrossReferences(raw, language, edition) }
            report("pasaje $language $raw (${after.verses.sumOf { it.references.size }} lugares)", readsBefore, readsAfter)
            assertEquals(raw, before, after)
            assertTrue(raw, readsAfter <= readsBefore)
        }
    }

    @Test fun theLineIsSharedAcrossReadersAndOnlyAFewAreKept() {
        val pool = Executors.newFixedThreadPool(8)
        try {
            val start = CountDownLatch(1)
            val lines = (1..8).map { pool.submit<Any?> { start.await(); repo.bibleLine(AppLanguage.ES, "bundled") } }
            start.countDown()
            val got = lines.map { it.get(30, TimeUnit.SECONDS) }
            assertTrue(got.all { it != null })
            got.forEach { assertSame(got.first(), it) }
        } finally {
            pool.shutdown()
        }
        val first = repo.bibleLine(AppLanguage.ES, "bundled")
        // Four more editions or languages push the first one out; it is laid again, equal, when asked.
        for ((language, edition) in listOf(AppLanguage.EN to "bundled", AppLanguage.PT to "bundled", AppLanguage.ES to "es.lbl", AppLanguage.EN to "en.drbcr")) {
            repo.bibleLine(language, edition)
        }
        val again = repo.bibleLine(AppLanguage.ES, "bundled")
        assertNotSame(first, again)
        assertEquals(first!!.total, again!!.total)
        assertSame(again, repo.bibleLine(AppLanguage.ES, "bundled"))
    }
}
