package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.ScriptureReference
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicBibleCourseData
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.CatechismSourceCatalog
import com.example.data.repository.ScriptureStudyData
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StudyCourseIntegrityTest {
    @Test fun everyCitationResolvesAndSourcesExistInEveryLanguage() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = CatholicDataRepository(context)
        val catechismSources = CatechismSourceCatalog.bundled(context)
        try {
            val tracks = repository.scriptureStudyTracks
            val lessons = tracks.flatMap { it.lessons }
            // Built-in tracks keep their positions; catalog (JSON) courses may only follow them.
            val builtIn = listOf(CatholicBibleCourseData.track) + ScriptureStudyData.tracks
            assertEquals(builtIn.map { it.id }, tracks.take(builtIn.size).map { it.id })
            assertEquals(tracks.size, tracks.map { it.id }.toSet().size)
            tracks.drop(builtIn.size).forEach { track -> assertTrue(track.lessons.all { it.trackId == track.id }) }
            assertEquals(lessons.size, lessons.map { it.id }.toSet().size)
            // Existing Room records must still point to the exact inherited lessons.
            assertTrue(lessons.containsAll(ScriptureStudyData.tracks.flatMap { it.lessons }))
            // Deep checks: the Bible course and the three earlier series (F02), every source included.
            val deep = (listOf(CatholicBibleCourseData.track) + ScriptureStudyData.tracks).flatMap { track ->
                track.lessons.onEach { assertEquals(track.id, it.trackId) }
            }
            for (lesson in deep) {
                assertTrue("${lesson.id} has structured references", lesson.scriptureReferences.isNotEmpty())
                assertTrue("${lesson.id} cites sources", lesson.sourceReferences.isNotEmpty())
                lesson.scriptureReferences.forEach { assertNotNull(it, ScriptureReference.parse(it)) }
                for (language in AppLanguage.entries) {
                    val text = repository.studyScriptureText(lesson, language)
                    assertTrue("${lesson.id}/${language.code} has exact Scripture", text.length > 100)
                    assertTrue(lesson.historicalContext!!.get(language).isNotBlank())
                    assertTrue(lesson.teachingSections.all { it.body.get(language).length > 200 })
                    assertTrue(lesson.reviewQuestions.all { it.prompt.get(language).isNotBlank() && it.answer.get(language).isNotBlank() })
                }
                for (source in lesson.sourceReferences) {
                    if (source.catechismStart == null) {
                        // Non-Catechism sources: an official Holy See page in each language.
                        for (language in AppLanguage.entries) {
                            val url = source.url?.get(language).orEmpty()
                            assertTrue("${lesson.id}/${source.id}/${language.code}: $url", url.startsWith("https://www.vatican.va/"))
                            assertTrue(source.title.get(language).isNotBlank())
                        }
                        continue
                    }
                    val start = source.catechismStart!!
                    val end = source.catechismEnd!!
                    assertTrue(start in 1..2865 && end in start..2865)
                    for (number in start..end) {
                        for (language in AppLanguage.entries) {
                            assertTrue("Missing official CCC page $number/${language.code}",
                                catechismSources.pageFor(language, number)?.range?.contains(number) == true)
                        }
                    }
                }
            }
        } finally { repository.close() }
    }

    @Test fun shepherdPsalmUsesIncludedEditionNumbering() {
        val repository = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())
        try {
            val lesson = CatholicBibleCourseData.track.lessons.first { it.id == "bible_3_genre_context" }
            val expected = mapOf(AppLanguage.ES to "Yahvé es mi pastor", AppLanguage.EN to "The Lord ruleth me", AppLanguage.PT to "O Senhor me apascenta")
            expected.forEach { (language, word) ->
                assertTrue(repository.studyScriptureText(lesson, language).contains(word, ignoreCase = true))
            }
        } finally { repository.close() }
    }
}
