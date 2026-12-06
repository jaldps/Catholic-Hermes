package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.repository.CatechismSourceCatalog
import com.example.data.repository.CatechismStructureCatalog
import com.example.data.repository.CatechismWebPolicy
import com.example.ui.screens.paragraphScrollScript
import com.example.ui.screens.parseParagraphQuery
import com.example.ui.screens.searchCatechismIndex
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream

/** Offline tests of the link-only viewer, its index search, and navigation policy. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CatechismReaderLogicTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    private val sources by lazy { CatechismSourceCatalog.bundled(context) }
    private val structure by lazy { CatechismStructureCatalog { context.assets.open("catechism/structure.json") }.structure }

    @Test fun aParagraphQueryAcceptsSectionSignsAndReferencePrefixes() {
        listOf("1324", "§1324", " § 1324 ", "#1324", "CIC 1324", "CEC 1324", "ccc 1324")
            .forEach { assertEquals(it, 1324, parseParagraphQuery(it)) }
        assertNull(parseParagraphQuery("CIC 1324", AppLanguage.ES))
        assertEquals(1324, parseParagraphQuery("CIC 1324", AppLanguage.PT))
        assertEquals(1324, parseParagraphQuery("CEC 1324", AppLanguage.ES))
        assertNull(parseParagraphQuery("cic1324", AppLanguage.ES))
        assertNull(parseParagraphQuery("CIC 1324", AppLanguage.EN))
        assertEquals(1324, parseParagraphQuery("CCC 1324", AppLanguage.EN))
        listOf("gracia", "13a", "", "1–8").forEach { assertNull(parseParagraphQuery(it)) }
    }

    @Test fun searchUsesLocalizedIndexHeadingsRatherThanParagraphBodies() {
        assertTrue(structure.fromAsset)
        for ((language, query) in listOf(AppLanguage.ES to "eucaristia", AppLanguage.EN to "eucharist", AppLanguage.PT to "eucaristia")) {
            val results = searchCatechismIndex(structure, query, language)
            assertTrue(results.any { it.id == "p2s2c1a3" })
            assertTrue(results.all { it.title.get(language).isNotBlank() })
            assertEquals(results.size, results.map { it.first }.distinct().size)
        }
        assertTrue(searchCatechismIndex(structure, "zzqxv", AppLanguage.EN).isEmpty())
        // The paragraph is addressable without requiring its prose.
        assertEquals("El sacramento de la Eucaristía", structure.articleTitle(1324, AppLanguage.ES))
    }

    @Test fun navigationMovesBetweenOfficialPagesNotParagraphsOrOutlineSections() {
        for (language in AppLanguage.entries) {
            val pages = sources.pages(language)
            assertTrue(pages.isNotEmpty())
            assertNull(sources.adjacent(language, 1, false))
            assertNull(sources.adjacent(language, 2865, true))
            pages.zipWithNext().forEach { (a, b) ->
                assertEquals(a.to + 1, b.from)
                assertEquals(b, sources.adjacent(language, a.from, true))
                assertEquals(a, sources.adjacent(language, b.to, false))
                assertEquals(a, sources.pageForUrl(language, a.url + "#paragraph"))
            }
        }
        assertEquals("https://www.vatican.va/archive/catechism_sp/p122a3p3_sp.html",
            sources.pageFor(AppLanguage.ES, 512)?.url)
    }

    @Test fun officialOriginIsExactAndExternalBrowserLinksAreRestricted() {
        listOf("https://www.vatican.va/archive/page.html", "https://www.vatican.va:443/archive/page.html")
            .forEach { assertTrue(it, CatechismWebPolicy.isOfficial(it)) }
        listOf(
            "http://www.vatican.va/archive/page.html", "https://vatican.va/archive/page.html",
            "https://www.vatican.va.example.com/archive/page.html", "https://www.vatican.va@evil.example/page",
            "https://evil@www.vatican.va/archive/page.html", "https://www.vatican.va:444/page",
            "file:///page.html", "javascript:alert(1)", "data:text/html,x"
        ).forEach { assertFalse(it, CatechismWebPolicy.isOfficial(it)) }
        assertTrue(CatechismWebPolicy.isBrowserLink("https://example.org"))
        assertFalse(CatechismWebPolicy.isBrowserLink("javascript:alert(1)"))
        assertFalse(CatechismWebPolicy.isBrowserLink("intent://example.org"))
    }

    @Test fun invalidSourceCatalogFailsClosed() {
        val json = """{"pages":{"es":[{"from":1,"to":2865,"url":"https://evil.example/"}],"en":[],"pt":[]}}"""
        val catalog = CatechismSourceCatalog { ByteArrayInputStream(json.toByteArray()) }
        for (language in AppLanguage.entries) {
            assertTrue(catalog.pages(language).isEmpty())
            assertNull(catalog.pageFor(language, 512))
        }
    }

    @Test fun scrollScriptUsesAnExactNumericBoundaryAndDoesNotExtractText() {
        val script = paragraphScrollScript(1324)
        assertTrue(script.contains("1324(?!\\d)"))
        assertTrue(script.contains("scrollIntoView"))
        assertFalse(script.contains("innerHTML"))
        assertThrows(IllegalArgumentException::class.java) { paragraphScrollScript(0) }
        assertThrows(IllegalArgumentException::class.java) { paragraphScrollScript(2866) }
    }
}
