// Critic 2.7.2 (docs/review/catholic1-2.7.2): proposed by the audit to reproduce a finding; expected to fail on bb112e6.
package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicQuestionsData
import com.example.data.repository.ScriptureStudyData
import org.junit.Assert.assertTrue
import org.junit.Test

class TheologyEditorialConsistencyTest {

    /** Spanish editorial strings of the 15 earlier lessons, with the lesson id. */
    private fun spanishLessonTexts(): List<Pair<String, String>> =
        ScriptureStudyData.tracks.flatMap { it.lessons }.flatMap { l ->
            buildList {
                add(l.id to l.vaticanContext.es)
                l.historicalContext?.let { add(l.id to it.es) }
                l.teachingSections.forEach { add(l.id to it.body.es) }
                l.reviewQuestions.forEach { add(l.id to it.answer.es) }
                l.sourceReferences.forEach { add(l.id to it.title.es) }
            }
        }

    @Test fun spanishCatechismReferencesUseTheAppAbbreviation() {
        // In Spanish the app reads «CIC» as the Code of Canon Law (AppLanguage.isCatechismLabel).
        assertTrue(!AppLanguage.ES.isCatechismLabel("CIC"))
        val offenders = spanishLessonTexts()
            .filter { Regex("""\bCIC\b""").containsMatchIn(it.second) }
            .map { it.first }.distinct()
        assertTrue(
            "Lecciones con «CIC» en ES; usar ${AppLanguage.ES.catechismAbbreviation}: $offenders",
            offenders.isEmpty()
        )
    }

    @Test fun questionsDoNotNameTheRetiredBrand() {
        val hits = CatholicQuestionsData.questions.filter { q ->
            listOf(q.answer, q.foundation, q.clarification)
                .any { t -> listOf(t.es, t.en, t.pt).any { "Catholic Hermes" in it } }
        }.map { it.number }
        assertTrue("Marca retirada en preguntas: $hits", hits.isEmpty())
    }
}
