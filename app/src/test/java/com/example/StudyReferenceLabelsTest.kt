package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.ScriptureReference
import com.example.data.models.AppLanguage
import com.example.data.repository.BibleData
import com.example.data.repository.CatholicDataRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * F02a: every study lesson (the 40 lessons of the 8 tracks) shows its citation with the book names of the
 * reader's language, built from its structured references, and each reference resolves to its own passage.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [34])
class StudyReferenceLabelsTest(private val language: AppLanguage) {
    private val repository = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())

    @After fun close() = repository.close()

    @Test fun everyLessonLabelUsesTheReadersBookNamesAndResolves() {
        val tracks = repository.scriptureStudyTracks
        val lessons = tracks.flatMap { it.lessons }
        assertEquals(8, tracks.size)
        assertEquals(40, lessons.size)
        for (lesson in lessons) {
            val where = "${lesson.id}/${language.code}"
            assertTrue("$where has structured references", lesson.scriptureReferences.isNotEmpty())
            val label = repository.studyLessonReferenceLabel(lesson, language)
            val parts = label.split(" · ")
            assertEquals("$where: one label per reference", lesson.scriptureReferences.size, parts.size)
            lesson.scriptureReferences.zip(parts).forEach { (raw, part) ->
                val reference = ScriptureReference.parse(raw)
                assertNotNull("$where: $raw parses", reference)
                val book = BibleData.catholicCanonBooks.first { it.id == reference!!.bookId }
                val name = book.name.get(language)
                assertTrue("$where: '$part' starts with '$name'", part.startsWith(name))
                if (language != AppLanguage.ES) {
                    val spanish = book.name.get(AppLanguage.ES)
                    if (spanish != name) assertFalse("$where: Spanish '$spanish' in '$part'", part.contains(spanish))
                }
                assertTrue("$where: chapter of $raw in '$part'", part.contains("${reference!!.chapter}"))
                val passage = repository.studyScripturePassage(raw, language)
                assertTrue("$where: $raw resolves", !passage.isNullOrBlank())
            }
        }
    }

    @Test fun johnSixFollowsTheEditionsVerseDivision() {
        val lesson = repository.scriptureStudyTracks.flatMap { it.lessons }.first { it.id == "sac_3_eucharist" }
        val label = repository.studyLessonReferenceLabel(lesson, language)
        val text = repository.studyScriptureText(lesson, language)
        val (expectedLabel, firstWords, lastWords) = when (language) {
            AppLanguage.ES -> Triple("6,51-58", "Yo soy el pan", "Este es el pan bajado del cielo")
            AppLanguage.EN -> Triple("6:51-58 (6:51-59)", "living bread", "This is the bread that came down from heaven")
            AppLanguage.PT -> Triple("6,51-58 (6,51-59)", "pão vivo", "Este é o pão que desceu do céu")
        }
        assertTrue("$label", label.contains(expectedLabel))
        assertTrue(text.contains(firstWords, ignoreCase = true))
        assertTrue(text.contains(lastWords, ignoreCase = true))
    }

    @Test fun wheatAndWeedsKeepsItsTwoFragmentsOnly() {
        val lesson = repository.scriptureStudyTracks.flatMap { it.lessons }.first { it.id == "par_4_wheat_tares" }
        val text = repository.studyScriptureText(lesson, language)
        val (mustard, sower, end) = when (language) {
            AppLanguage.ES -> Triple("mostaza", "Hijo del hombre", "como el sol")
            AppLanguage.EN -> Triple("mustard", "Son of man", "as the sun")
            AppLanguage.PT -> Triple("mostarda", "Filho do homem", "como o sol")
        }
        assertFalse("verses 31-35 stay out", text.contains(mustard, ignoreCase = true))
        assertTrue(text.contains(sower, ignoreCase = true))
        assertTrue(text.contains(end, ignoreCase = true))
    }

    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun languages(): List<Array<Any>> = AppLanguage.entries.map { arrayOf<Any>(it) }
    }
}
