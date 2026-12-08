package com.example

import com.example.data.models.AppLanguage
import com.example.data.notices.NoticesCatalog
import com.example.data.practices.FirstMonthPractice
import com.example.data.repository.ConfessionCatalog
import com.example.data.repository.DoctrineAndSpiritualData
import com.example.data.repository.ReligiousOrdersData
import com.example.ui.screens.firstMonthCaution
import com.example.ui.screens.firstMonthContent
import java.io.File
import org.junit.Assert.*
import org.junit.Test

/** Regression checks for the five doctrinal closure findings of 7 Dec. */
class DoctrineClosureTest {
    @Test fun holyThursdayNoticeExpressesTheRealPresenceInAllLanguages() {
        val notice = requireNotNull(NoticesCatalog {
            File("src/main/assets/notices/notices.json").inputStream()
        }.load()).celebrations.getValue("holy_thursday_evening").day
        assertTrue(notice.body.es.contains("Cristo se hace presente bajo las especies del pan y del vino"))
        assertTrue(notice.body.en.contains("Christ makes himself present under the species of bread and wine"))
        assertTrue(notice.body.pt.contains("Cristo se faz presente sob as espécies do pão e do vinho"))
        assertEquals("PRAYERS", notice.action)
    }

    @Test fun lectorPrecedesAcolyteOnTheHistoricPathToHolyOrders() {
        val text = ReligiousOrdersData.offices.single { it.id == "office_lector" }.description
        assertTrue(text.es.contains("el lectorado precede al acolitado"))
        assertTrue(text.en.contains("the lectorate precedes the acolyte ministry"))
        assertTrue(text.pt.contains("o leitorado precede o acolitado"))
    }

    @Test fun sixthCommandmentListsTheSameExamplesInAllLanguages() {
        val text = DoctrineAndSpiritualData.theTenCommandments.single { it.number == 6 }.sinsForbidden
        assertEquals("Lujuria, masturbación, fornicación, pornografía, prostitución, violación, adulterio, poligamia e incesto.", text.es)
        assertEquals("Lust, masturbation, fornication, pornography, prostitution, rape, adultery, polygamy, and incest.", text.en)
        assertEquals("Luxúria, masturbação, fornicação, pornografia, prostituição, estupro, adultério, poligamia e incesto.", text.pt)
    }

    @Test fun consecratedExaminationPreservesIdsAndDoesNotPresumeCommunityLife() {
        val data = requireNotNull(ConfessionCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }.load())
        assertEquals(244, data.questions.size)
        val byId = data.questions.associateBy { it.id }
        val expected = mapOf(
            "c4:3" to listOf("según mi vocación", "according to my vocation", "segundo minha vocação"),
            "c5:1" to listOf("mis relaciones", "my relationships", "meus relacionamentos"),
            "c5:2" to listOf("mi forma de vida", "way of life", "minha forma de vida"),
            "c7:0" to listOf("si vivo en comunidad", "if I live in community", "se vivo em comunidade"),
            "c8:0" to listOf("autoridad legítima", "legitimate authority", "autoridade legítima")
        )
        for ((id, phrases) in expected) {
            val question = byId.getValue("consecrated:$id")
            for ((lang, phrase) in listOf(AppLanguage.ES, AppLanguage.EN, AppLanguage.PT).zip(phrases)) {
                assertTrue("$id ${lang.code}", question.text.get(lang).contains(phrase))
            }
        }
    }

    @Test fun monthlyDevotionsAttributeTheCautionsToTheCorrectDirectorySections() {
        for (lang in AppLanguage.entries) {
            val friday = firstMonthCaution(FirstMonthPractice.FIRST_FRIDAYS, lang)
            val saturday = firstMonthCaution(FirstMonthPractice.FIRST_SATURDAYS, lang)
            assertTrue(friday.contains("171") && friday.contains("174"))
            assertTrue(saturday.contains("174") && !saturday.contains("171"))
            val sources = firstMonthContent(FirstMonthPractice.FIRST_FRIDAYS, lang).sources
            assertTrue(sources.first().first.contains("171") && sources.first().first.contains("174"))
            assertEquals(sources.size, sources.map { it.second }.distinct().size)
            if (lang == AppLanguage.EN) assertTrue(sources.none { "(EN)" in it.first })
        }
    }
}
