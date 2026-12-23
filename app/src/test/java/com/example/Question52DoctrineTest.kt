// Regression test from the critic audit of 2.7.2 (docs/review/catholic1-2.7.2, TEO-01).
package com.example

import com.example.data.repository.CatholicQuestionsData
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Question 52 presents the sacrifice of the Mass as the Church's teaching (Council of Trent, Session XXII;
 * Catechism 1366-1367), not as a theological interpretation. Owner's decision, 23 Dec 2026.
 */
class Question52DoctrineTest {
    private val q = CatholicQuestionsData.questions.single { it.number == 52 }

    @Test fun clarificationStatesItAsDoctrineInEveryLanguage() {
        listOf(q.clarification.es, q.clarification.en, q.clarification.pt).forEach { text ->
            assertTrue(text, text.contains("1366-1367"))
            assertTrue(text, listOf("Trento", "Trent").any(text::contains))
        }
    }

    @Test fun noPartCallsItATheologicalInterpretation() {
        val all = listOf(q.answer, q.clarification).flatMap { listOf(it.es, it.en, it.pt) }.joinToString("\n")
        listOf("interpretación teológica", "theological interpretation", "interpretação teológica").forEach {
            assertFalse(it, all.contains(it, ignoreCase = true))
        }
    }

    @Test fun theMemorialMakesTheEventPresentNotOnlyItsMeaning() {
        val answer = listOf(q.answer.es, q.answer.en, q.answer.pt).joinToString("\n")
        listOf("actualizar ritualmente su significado", "ritually actualizing its meaning", "atualizar ritualmente seu significado").forEach {
            assertFalse(it, answer.contains(it))
        }
    }
}
