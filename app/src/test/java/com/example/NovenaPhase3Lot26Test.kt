package com.example

import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaCompleteEdition
import com.example.ui.screens.novenaNarrationText
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test

// Exact former-family expectations; current bodies are covered separately.
class NovenaPhase3Lot26Test {
    private val catalog = historicalR2Catalog(javaClass.classLoader!!)

    @Test fun bothNovenaBodiesStayIntactInAllLanguages() {
        val cases = mapOf(
            "novena-a-san-pedro-calungsod" to listOf(
                "0a407c21d786fd18f65c537df692605291196a3b2bf3ef67fdc5feb4fea0ff3c",
                "99b97db4387daad3ea28f92013dcf2e4fa5b41aee09a1eff7eba5adadabe3f71",
                "96155cc7031a68abf1d93a92330ac4b4ed874a835c11e9679072221113a6abe2"),
            "novena-a-santa-rita" to listOf(
                "8c3dbc4a0fe8a50e80a4eedd0d2cb2a9d920422b9b766be9fa456e93ddb8bd38",
                "b71c91bfb61117863462fa52220288011aee2cf7501a770f92306199ebd9bd54",
                "71debf4e480c050398e70007a21f2e892bd686c8e2469a9f8326ee6e03317d3f")
        )
        for ((id, expected) in cases) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            AppLanguage.entries.forEachIndexed { i, lang ->
                val body = n.days.joinToString("\n---\n") { it.prayer.get(lang) }
                val hash = MessageDigest.getInstance("SHA-256").digest(body.toByteArray(Charsets.UTF_8))
                    .joinToString("") { "%02x".format(it.toInt() and 255) }
                assertEquals("$id $lang", expected[i], hash)
                n.days.forEach { day ->
                    assertEquals(day.prayer, day.meditation)
                    val note = day.editorialNote.get(lang)
                    if (note.isNotBlank()) {
                        assertFalse(novenaNarrationText(id, lang, day.prayer.get(lang)).contains(note))
                    }
                }
            }
        }
    }

    @Test fun ritaContextIsLocalizedAndDoesNotHideTheFourOmissions() {
        val n = catalog.preload("novena-a-santa-rita")
        for (d in n.days) {
            assertTrue(d.requiresEditorialContext(AppLanguage.EN))
            assertTrue(d.requiresEditorialContext(AppLanguage.PT))
            assertFalse(d.requiresEditorialContext(AppLanguage.ES))
            assertTrue(d.editorialNote.es.isBlank())
            assertNull(d.editorialSourceFor(AppLanguage.ES))
            assertEquals(if (d.dayNumber == 1) "https://catholicnovenaapp.com/novenas/st-rita-novena/" else null,
                d.editorialSourceFor(AppLanguage.EN))
            assertEquals(if (d.dayNumber == 1) "https://catholicnovenaapp.com/pt/novenas/novena-a-santa-rita/" else null,
                d.editorialSourceFor(AppLanguage.PT))
            assertTrue(d.editorialNote.en.contains("Amoris laetitia 241"))
            assertTrue(d.editorialNote.pt.contains("Amoris laetitia 241"))
        }
        for (day in listOf(4, 8, 9)) assertTrue(n.days[day-1].editorialNote.en.contains("daily petition is absent"))
        assertTrue(n.days[4].editorialNote.pt.contains("vocações"))
        assertTrue(n.days[1].editorialNote.en.contains("forgiveness does not require returning to danger"))
        assertTrue(n.days[2].editorialNote.en.contains("Never interpret"))
    }

    @Test fun calungsodDistinguishesImportedTranslationAndEditorialTopicsFromRestoration() {
        val d = catalog.preload("novena-a-san-pedro-calungsod").days.first()
        assertTrue(d.editorialNote.es.contains("traducciones propias"))
        assertTrue(d.editorialNote.en.contains("own translations"))
        assertTrue(d.editorialNote.pt.contains("traduções próprias"))
        assertTrue(d.editorialNote.es.contains("nueve peticiones"))
        assertTrue(d.editorialNote.en.contains("have not been imported"))
        assertTrue(d.editorialNote.pt.contains("não foram incorporadas"))
    }

    @Test fun ritaCompleteWitnessIsAvailableOnlyForTheFourDocumentedGaps() {
        val n = catalog.preload("novena-a-santa-rita")
        val expected = mapOf(AppLanguage.EN to setOf(4, 8, 9), AppLanguage.PT to setOf(5))
        for (lang in AppLanguage.entries) {
            for (day in 0..10) {
                val edition = novenaCompleteEdition(n, lang, day)
                if (day in expected[lang].orEmpty()) {
                    assertNotNull(edition)
                    assertEquals(lang, edition!!.language)
                    assertEquals(n.days.first().editorialSourceFor(lang), edition.url)
                } else assertNull(edition)
            }
        }
        val withoutSource = n.copy(days = n.days.map {
            if (it.dayNumber == 1) it.copy(editorialSourceUrls = LocalizedText("", "", "")) else it
        })
        val blankDay = n.copy(days = n.days.map {
            if (it.dayNumber == 5) it.copy(prayer = it.prayer.copy(pt = "")) else it
        })
        assertNull(novenaCompleteEdition(withoutSource, AppLanguage.EN, 4))
        assertNull(novenaCompleteEdition(withoutSource, AppLanguage.PT, 5))
        assertNull(novenaCompleteEdition(blankDay, AppLanguage.PT, 5))
    }
}
