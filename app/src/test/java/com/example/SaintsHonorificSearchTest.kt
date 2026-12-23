// Critic 2.7.2 (docs/review/catholic1-2.7.2): proposed by the audit to reproduce a finding; expected to fail on bb112e6.
package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.SaintsCatalog
import com.example.data.search.SearchSection
import com.example.data.search.SearchSources
import com.example.data.search.SearchType
import com.example.ui.screens.SaintsSearchScope
import com.example.ui.screens.saintCelebrations
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CAL-03: a different honorific (Santo/São/San/Saint) must not hide the saint the other words name. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SaintsHonorificSearchTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val repos = ArrayList<CatholicDataRepository>()
    @After fun close() { repos.forEach { it.close() } }

    private fun first(query: String, language: AppLanguage): Pair<String?, String?> {
        val repo = CatholicDataRepository(app).apply { setLanguage(language) }.also { repos += it }
        val catalog = SaintsCatalog.default
        val scope = SaintsSearchScope(language, saintCelebrations(), catalog.byKey, catalog.world)
        val index = SearchSources.build(repo, language, listOf(SearchSection("SAINTS", "Santos")))
        val global = index.search(query).firstOrNull { it.type == SearchType.SAINT }?.results?.firstOrNull()?.id
        val santos = scope.general(query).map { it.key }.firstOrNull { it == "thomas_aquinas_priest" || it == "rita_of_cascia_religious" || it == "simon_and_jude_apostles" }
        return santos to global
    }

    @Test fun honorificsInAnotherFormStillFindTheSaint() {
        assertEquals("thomas_aquinas_priest" to "thomas_aquinas_priest", first("Santo Tomás de Aquino", AppLanguage.PT))
        assertEquals("thomas_aquinas_priest" to "thomas_aquinas_priest", first("San Tomas de Aquino", AppLanguage.PT))
        assertEquals("simon_and_jude_apostles" to "simon_and_jude_apostles", first("São Judas Tadeu", AppLanguage.ES))
        assertEquals("rita_of_cascia_religious" to "rita_of_cascia_religious", first("Santo Rita", AppLanguage.ES))
        // Unchanged today:
        assertEquals("rita_of_cascia_religious" to "rita_of_cascia_religious", first("Santa Rita", AppLanguage.ES))
    }
}
