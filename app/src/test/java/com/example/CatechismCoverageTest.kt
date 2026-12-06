package com.example

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import com.example.data.models.AppLanguage
import com.example.data.repository.CatechismOutline
import com.example.data.repository.CatechismSourceCatalog
import com.example.data.repository.CatechismStructureCatalog
import com.example.data.repository.CatechismWebPolicy
import com.example.data.repository.CatholicDataRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Guard the numeric fallback, structural index and official page mapping.
 * No local Catechism paragraph text is required or expected.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class CatechismCoverageTest {

    private val repository =
        CatholicDataRepository(ApplicationProvider.getApplicationContext())

    @Test
    fun theOutlineTilesTheWholeCatechismWithoutGapOrOverlap() {
        val sections = CatechismOutline.sections.sortedBy { it.firstNumber }
        assertEquals(1, sections.first().firstNumber)
        assertEquals(2865, sections.last().lastNumber)
        sections.zipWithNext { a, b ->
            assertEquals(
                "gap or overlap between §${a.lastNumber} and §${b.firstNumber}",
                a.lastNumber + 1,
                b.firstNumber
            )
        }
        assertEquals(2865, CatechismOutline.totalParagraphs)
    }

    @Test
    fun everyParagraphIsReachableFromTheIndex() {
        val unreachable = (1..2865).filter { CatechismOutline.sectionFor(it) == null }
        assertTrue("paragraphs no section covers: ${unreachable.take(20)}", unreachable.isEmpty())
    }

    @Test
    fun everyParagraphHasAnIndexTitleAndOfficialPageInEveryLanguage() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val structure = CatechismStructureCatalog {
            context.assets.open("catechism/structure.json")
        }.structure
        val sources = CatechismSourceCatalog.bundled(context)
        assertTrue("The reviewed structure asset must load", structure.fromAsset)
        for (language in AppLanguage.entries) {
            val pages = sources.pages(language)
            val expectedCount = when (language) {
                AppLanguage.ES -> 107
                AppLanguage.EN -> 368
                AppLanguage.PT -> 27
            }
            assertEquals(expectedCount, pages.size)
            assertEquals((1..2865).toList(), pages.flatMap { it.range.toList() })
            assertTrue(pages.all { CatechismWebPolicy.isOfficial(it.url) })
            for (number in 1..2865) {
                assertTrue("§$number title (${language.code})",
                    !structure.articleTitle(number, language).isNullOrBlank())
                assertTrue("§$number page (${language.code})",
                    sources.pageFor(language, number)?.range?.contains(number) == true)
            }
            assertEquals(null, sources.pageFor(language, 0))
            assertEquals(null, sources.pageFor(language, 2866))
        }
        assertEquals(
            "https://www.vatican.va/archive/catechism_sp/p122a3p3_sp.html",
            sources.pageFor(AppLanguage.ES, 512)?.url
        )
    }

    @Test
    fun theRepositoryExposesTheWholeIndex() {
        assertEquals(2865, repository.catechismParagraphCount)
        assertEquals(31, repository.catechismOutline.size)
        assertEquals(1324, repository.catechismSectionFor(1324)?.let { 1324 })
        assertTrue(repository.catechismSectionFor(1324)!!.title.en.contains("Eucharist"))
    }
}
