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

    @Test fun inheritedPassagesKeepTheirExactVersesInAllThreeBundledBibles() {
        val expected = mapOf(
            "sac_1_baptism" to listOf("joh 3:1-8", "mat 28:19-20"),
            "sac_2_confirmation" to listOf("act 2:1-4", "act 8:14-17"),
            "sac_3_eucharist" to listOf("joh 6:51-58", "1co 11:23-26"),
            "sac_4_confession" to listOf("joh 20:21-23", "luk 15:11-24"),
            "sac_5_anointing" to listOf("jam 5:14-15", "mar 6:12-13"),
            "sac_6_vocation" to listOf("eph 5:25-32", "heb 5:1-6"),
            "par_1_sower" to listOf("mat 13:1-23"),
            "par_2_samaritan" to listOf("luk 10:25-37"),
            "par_3_prodigal_son" to listOf("luk 15:11-32"),
            "par_4_wheat_tares" to listOf("mat 13:24-30,36-43"),
            "par_5_pearl" to listOf("mat 13:44-46"),
            "par_6_pharisee_tax_collector" to listOf("luk 18:9-14"),
            "apo_1_justification" to listOf("rom 5:1-11", "rom 8:35-39"),
            "apo_2_charity" to listOf("1co 13:1-13"),
            "apo_3_spiritual_armor" to listOf("eph 6:10-18"),
        )
        val lessons = ScriptureStudyData.tracks.flatMap { it.lessons }
        assertEquals(expected.keys.toList(), lessons.map { it.id })
        val context = ApplicationProvider.getApplicationContext<Application>()
        val repository = CatholicDataRepository(context)
        try {
            for (language in AppLanguage.entries) {
                val bible = context.assets.open("bible/bible_${language.code}.json").bufferedReader().use {
                    org.json.JSONObject(it.readText())
                }
                for (lesson in lessons) {
                    val refs = expected.getValue(lesson.id)
                    assertEquals(refs, lesson.scriptureReferences)
                    val fragments = refs.flatMap { ref ->
                        val book = bible.getJSONObject(ref.substringBefore(" "))
                        val chapter = book.getJSONArray(ref.substringAfter(" ").substringBefore(":"))
                        ref.substringAfter(":").split(",").map { range ->
                            val first = range.substringBefore("-").toInt()
                            // The bundled English and Portuguese editions split John 6 differently.
                            val last = if (ref == "joh 6:51-58" && language != AppLanguage.ES) 59
                                else range.substringAfter("-").toInt()
                            (first..last).joinToString(" ") { chapter.getString(it - 1).trim() }
                        }
                    }
                    val rendered = repository.studyScriptureText(lesson, language)
                        .split("\n\n").map { it.substringAfter("\n") }
                    assertEquals("${lesson.id}/${language.code}", fragments, rendered)
                }
            }
        } finally { repository.close() }
    }
}
