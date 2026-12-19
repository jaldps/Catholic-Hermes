package com.example.data.search

import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

/**
 * What the search screen talks to: the shared index, the reference reader and the Bible text search, all
 * bound to one repository. Stateless apart from [SearchIndexHolder] and the identity of the latest query;
 * nothing a person types is kept.
 */
class GlobalSearch(
    private val repository: CatholicDataRepository,
    private val sections: List<SearchSection>
) {
    /** The index for [language], built on IO the first time and reused afterwards. */
    suspend fun index(language: AppLanguage): SearchIndex =
        SearchIndexHolder.get(language) { SearchSources.build(repository, language, sections) }

    /** The edition being read, as chosen (the legacy "bundled" included); results depend on it. */
    val activeEdition: StateFlow<String> get() = repository.activeBibleEditionId

    private fun edition(language: AppLanguage): String {
        val resolved = repository.resolvedEditionId(repository.activeBibleEditionId.value, language)
        return editionHook?.invoke(language, resolved) ?: resolved
    }

    /**
     * Tests only: given the language and the edition resolved from the repository, says which edition a
     * check sees, to stand for an edition that falls back while a query runs. Null in the app.
     */
    @Volatile internal var editionHook: ((AppLanguage, String) -> String)? = null

    /** The query read as a Bible or Catechism reference, or null. */
    fun reference(query: String, language: AppLanguage): SearchResult? =
        SearchSources.reference(query, language, edition(language))

    /** Up to ~50 verses of the edition being read, searched on IO. */
    suspend fun bible(query: String, language: AppLanguage, limit: Int = 50): SearchGroup? = withContext(Dispatchers.IO) {
        SearchSources.bibleText(repository, query, language, edition(language), limit)
    }

    /**
     * Identity of the newest [answer] request of callers that bring no gate of their own; an older one may
     * finish its work but never publishes. A screen brings its own, so two screens never supersede each other.
     */
    private val gate = SearchRequestGate()

    /** Tests only: runs between the local search and the Bible search of [answer]. Null in the app. */
    @Volatile internal var afterLocal: (suspend () -> Unit)? = null

    /**
     * Everything the screen shows for [query]: the reference first, then the index groups and the Bible
     * verses, in exactly the order [reference], [SearchIndex.search] and [bible] give them. Null when the
     * answer is no longer wanted: a newer query on the same [gate] started, [index] is of another language,
     * or the edition changed while it ran. A newer request also stops the scan of an older one.
     */
    suspend fun answer(query: String, language: AppLanguage, index: SearchIndex, gate: SearchRequestGate = this.gate): SearchAnswer? {
        if (!SearchTuning.latestOnly) return answerUnchecked(query, language, index)
        if (index.language != language) return null
        val ticket = gate.begin()
        val edition = edition(language)
        val context = currentCoroutineContext()
        fun wanted() = context.isActive && gate.isLatest(ticket) && edition(language) == edition
        return try {
            val (reference, groups) = withContext(Dispatchers.Default) {
                SearchSources.reference(query, language, edition) to index.search(query, SearchIndex.DEFAULT_CAP, ::wanted)
            }
            afterLocal?.invoke()
            if (!wanted()) return null
            val bible = withContext(Dispatchers.IO) { SearchSources.bibleText(repository, query, language, edition, 50) }
            if (!wanted()) return null
            SearchAnswer(query, language, edition, reference, groups + listOfNotNull(bible))
        } catch (superseded: CancellationException) {
            // The caller's own cancellation goes on; a superseded request just answers nothing.
            if (!context.isActive) throw superseded
            null
        }
    }

    /** The behaviour before the gate, kept behind [SearchTuning.latestOnly]. */
    private suspend fun answerUnchecked(query: String, language: AppLanguage, index: SearchIndex): SearchAnswer {
        val (reference, groups) = withContext(Dispatchers.Default) { reference(query, language) to index.search(query) }
        val bible = bible(query, language)
        return SearchAnswer(query, language, edition(language), reference, groups + listOfNotNull(bible))
    }
}

/** One published answer, with what it was asked for so a screen can check it still applies. */
data class SearchAnswer(
    val query: String,
    val language: AppLanguage,
    val edition: String,
    val reference: SearchResult?,
    val groups: List<SearchGroup>
)

/** Hands out increasing tickets; only the newest one is the latest. */
class SearchRequestGate {
    private val latest = AtomicLong()
    fun begin(): Long = latest.incrementAndGet()
    fun isLatest(ticket: Long): Boolean = latest.get() == ticket
}

/** In-memory switch for the search changes; off returns to the previous behaviour on the next query. */
object SearchTuning {
    /** Publish only the newest query's answer, for the index language and edition it was asked in. */
    @Volatile var latestOnly: Boolean = true
}
