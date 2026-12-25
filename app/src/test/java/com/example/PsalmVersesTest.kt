package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.ScriptureReference
import com.example.data.models.AppLanguage
import com.example.data.liturgy.CalendarDate
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.ReadingPlanLinks
import com.example.data.verse.DailyVerseRotation
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A psalm citation shows the same words in every Bible, whether or not that Bible counts the psalm's title. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PsalmVersesTest {
    private fun withRepo(block: (CatholicDataRepository) -> Unit) {
        val repository = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())
        try { block(repository) } finally { repository.close() }
    }

    @Test fun citedVersesAreTheSameWordsInEveryBible() = withRepo { repo ->
        fun check(raw: String, es: String, en: String, pt: String, douay: String = en) {
            for ((edition, language, words) in listOf(
                Triple("bundled-es", AppLanguage.ES, es), Triple("bundled-en", AppLanguage.EN, en),
                Triple("bundled-pt", AppLanguage.PT, pt), Triple("en.drbcr", AppLanguage.EN, douay)
            )) {
                val text = repo.chosenPassage(raw, language, edition)?.text.orEmpty()
                assertTrue("$raw in $edition: $text", text.startsWith(words))
            }
        }
        check("psa 51:12", "Crea en mí", "Create a clean heart", "Cria em mim")
        check("psa 19:8", "La Ley de Yahvé es perfecta", "The law of the Lord is unspotted", "A lei do Senhor é perfeita")
        check("psa 46:2", "Dios es para nosotros refugio", "Our God is our refuge", "Deus é nosso refúgio")
        // A psalm printed without a shift, and the ones the Vulgate joins or splits.
        check("psa 23:2", "Él me hace recostar", "He hath set me in a place of pasture", "em verdes pastos")
        check("psa 11:4", "Está Yahvé en su santo templo", "The Lord is in his holy temple", "O Senhor habita no seu santo templo")
        check("psa 115:1", "No a nosotros", "Not to us", "Não a nós")
        check("psa 116:12", "¿Qué daré", "What shall I render", "Que darei")
        check("psa 147:12", "Da gloria a Yahvé", "Praise the Lord, O Jerusalem", "Louva, ó Jerusalém")
    }

    @Test fun theTitleAloneShowsNothingWhereItIsNotPrinted() = withRepo { repo ->
        assertNull(repo.chosenPassage("psa 3:1", AppLanguage.EN, "bundled-en"))
        assertNotNull(repo.chosenPassage("psa 3:1", AppLanguage.ES, "bundled-es"))
        assertEquals(1, ReadingPlanLinks.bibleTarget("psa 3:1", "bundled-en")!!.verse)
    }

    @Test fun psalmElevenKeepsItsFirstSentence() = withRepo { repo ->
        for ((edition, words) in listOf("bundled-en" to "put my trust", "en.drbcr" to "put my trust"))
            assertTrue(edition, repo.chosenPassage("psa 11:1", AppLanguage.EN, edition)!!.text.contains(words))
        assertTrue(repo.chosenPassage("psa 11:1", AppLanguage.PT, "bundled-pt")!!.text.length > 60)
    }

    @Test fun labelsShowBothNumbers() = withRepo { repo ->
        fun label(edition: String, language: AppLanguage) = repo.studyScriptureLabel("psa 51:12-14", language, edition).substringAfter(' ')
        assertEquals("51:12-14 (50:11-13)", label("bundled-en", AppLanguage.EN))
        assertEquals("51,12-14 (50)", label("bundled-es", AppLanguage.ES))
        assertEquals("51,12-14", label("es.lbl", AppLanguage.ES))
    }

    @Test fun everyDailyVerseIsInTheThreeBibles() = withRepo { repo ->
        for (raw in DailyVerseRotation.REFERENCES) for (language in AppLanguage.entries)
            assertFalse("$raw/${language.code}", repo.studyScripturePassage(raw, language).isNullOrBlank())
        val day = LocalDate.ofYearDay(2026, DailyVerseRotation.REFERENCES.indexOf("psa 23:1-3") + 1)
        val verse = repo.dailyVerseFor(CalendarDate(day.year, day.monthValue, day.dayOfMonth))
        assertTrue(verse.text.es, verse.text.es.contains("es mi pastor"))
        assertTrue(verse.text.en, verse.text.en.contains("ruleth me"))
        assertTrue(verse.text.pt, verse.text.pt.contains("me apascenta"))
    }

    @Test fun doctrineCitationsOpenTheCitedPsalm() = withRepo { repo ->
        val womb = ScriptureReference.parse("psa 139:13-16")!!
        val english = repo.foundationVerses(womb, AppLanguage.EN)
        assertEquals(4, english.size)
        assertTrue(english.first().text.en, english.first().text.en.contains("my mother's womb"))
        assertTrue(repo.foundationVerses(womb, AppLanguage.ES).joinToString { it.text.es }.contains("seno", true))
        assertEquals(138, repo.foundationTarget(womb, AppLanguage.ES).chapter)
    }
}
