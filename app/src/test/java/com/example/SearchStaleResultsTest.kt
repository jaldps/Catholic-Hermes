package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.persistence.PersonalDataCommands
import com.example.data.repository.CatholicDataRepository
import com.example.data.search.GlobalSearch
import com.example.data.search.SearchAnswer
import com.example.data.search.SearchIndex
import com.example.data.search.SearchRequestGate
import com.example.data.search.SearchSection
import com.example.data.search.SearchSources
import com.example.data.search.SearchTuning
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The global search publishes only the newest query's answer, for the index language and the edition it was
 * asked in, with the same reference, groups, ids and order as the search before the change. An abandoned
 * scan stops early. Timings printed here are of the JVM in CI, not of a phone.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class SearchStaleResultsTest {
    private val repo = CatholicDataRepository(ApplicationProvider.getApplicationContext())
    private val sections = listOf(SearchSection("CONFESSION", "Confesión"), SearchSection("ROSARY", "Rosario"))
    private val search = GlobalSearch(repo, sections)

    @After fun close() {
        SearchTuning.latestOnly = true
        runBlocking { withTimeout(10_000) { PersonalDataCommands.awaitIdle() } }
        repo.close()
    }

    private fun index(language: AppLanguage = AppLanguage.ES) = SearchSources.build(repo, language, sections)

    /** What the screen published before the change, step by step as it did it. */
    private fun base(query: String, language: AppLanguage, index: SearchIndex): List<String> = runBlocking {
        val reference = search.reference(query, language)
        val groups = index.search(query) + listOfNotNull(search.bible(query, language))
        listOfNotNull(reference?.id) + groups.flatMap { g -> listOf("#${g.type}:${g.total}") + g.results.map { it.id } }
    }

    private fun SearchAnswer.ids(): List<String> =
        listOfNotNull(reference?.id) + groups.flatMap { g -> listOf("#${g.type}:${g.total}") + g.results.map { it.id } }

    private val queries = listOf("Inés", "ines", "INÉS", "padre nuestro", "Padre  Nuestro ", "misericordia", "Jn 3,16", "Sal 23", "CIC 1324", "amor", "qqxzvw", "ma")

    @Test fun theNewestAnswerHasTheSameIdsAndOrderAsTheBase() = runBlocking {
        val es = index()
        for (q in queries) {
            val answer = search.answer(q.trim(), AppLanguage.ES, es)
            assertNotNull(q, answer)
            assertEquals(q, base(q.trim(), AppLanguage.ES, es), answer!!.ids())
            assertEquals(AppLanguage.ES, answer.language)
        }
        // Accents and case fold to the same answer.
        assertEquals(search.answer("Inés", AppLanguage.ES, es)!!.ids(), search.answer("ines", AppLanguage.ES, es)!!.ids())
        // No match is an empty answer, not a leftover of the previous query.
        search.answer("misericordia", AppLanguage.ES, es)
        assertEquals(emptyList<String>(), search.answer("qqxzvw", AppLanguage.ES, es)!!.ids())
        // With the switch off the previous path answers the same.
        SearchTuning.latestOnly = false
        for (q in queries) assertEquals(q, base(q.trim(), AppLanguage.ES, es), search.answer(q.trim(), AppLanguage.ES, es)!!.ids())
    }

    @Test fun anIndexOfAnotherLanguageIsNoAnswer() = runBlocking {
        val es = index()
        assertNull(search.answer("misericordia", AppLanguage.EN, es))
        assertNotNull(search.answer("misericordia", AppLanguage.ES, es))
    }

    @Test fun aQuerySupersededWhileRunningPublishesNothing() = runBlocking {
        val es = index()
        val entered = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        search.afterLocal = { entered.complete(Unit); release.await() }
        val first = async { search.answer("misericordia", AppLanguage.ES, es) }
        entered.await()
        search.afterLocal = null
        // The person typed on (or erased and typed again): a newer request starts and answers.
        val second = search.answer("padre nuestro", AppLanguage.ES, es)
        release.complete(Unit)
        assertNull(first.await())
        assertEquals(base("padre nuestro", AppLanguage.ES, es), second!!.ids())
    }

    @Test fun anEditionChangeDuringTheQueryPublishesNothing() = runBlocking {
        val es = index()
        assertEquals("bundled", repo.activeBibleEditionId.value)
        search.afterLocal = { repo.selectBibleEdition("es.lbl") }
        assertNull(search.answer("amor", AppLanguage.ES, es))
        search.afterLocal = null
        assertEquals("es.lbl", repo.activeBibleEditionId.value)
        val again = search.answer("amor", AppLanguage.ES, es)
        assertEquals("es.lbl", again!!.edition)
        assertEquals(base("amor", AppLanguage.ES, es), again.ids())
    }

    @Test fun theCallersOwnCancellationIsNotSwallowed() = runBlocking {
        val es = index()
        val entered = CompletableDeferred<Unit>()
        search.afterLocal = { entered.complete(Unit); CompletableDeferred<Unit>().await() }
        val job = async { search.answer("misericordia", AppLanguage.ES, es) }
        entered.await()
        job.cancel()
        try {
            job.await(); fail("a cancelled caller must not get an answer")
        } catch (_: CancellationException) {
        }
        assertTrue(job.isCancelled)
    }

    @Test fun onlyTheNewestTicketIsTheLatest() {
        val gate = SearchRequestGate()
        val a = gate.begin()
        assertTrue(gate.isLatest(a))
        val b = gate.begin()
        assertFalse(gate.isLatest(a))
        assertTrue(gate.isLatest(b))
    }

    @Test fun anAbandonedScanStopsEarlyAndAWantedOneIsUnchanged() {
        val es = index()
        assertTrue(es.size > 2 * SearchIndex.CHECK_EVERY)
        for (q in queries) assertEquals(q, es.search(q), es.search(q, SearchIndex.DEFAULT_CAP) { true })
        var asked = 0
        try {
            es.search("misericordia", SearchIndex.DEFAULT_CAP) { ++asked < 2 }
            fail("an unwanted scan must stop")
        } catch (_: CancellationException) {
        }
        // Asked at entry 0 and at entry CHECK_EVERY, then stopped: not the whole index.
        assertEquals(2, asked)
    }

    @Test fun buildLocalAndBibleAreMeasuredApart() = runBlocking {
        val es = index()
        val local = (1..5).map { val t = System.nanoTime(); es.search("misericordia"); (System.nanoTime() - t) / 1_000 }.sorted()
        val bible = (1..3).map { val t = System.nanoTime(); search.bible("misericordia", AppLanguage.ES); (System.nanoTime() - t) / 1_000 }.sorted()
        println("F2B-MEDIDA busqueda JVM (no telefono): construccion=${es.buildMillis} ms entradas=${es.size} local_mediana=${local[2]} us biblia_mediana=${bible[1]} us")
        assertTrue(es.size > 0)
    }
}
