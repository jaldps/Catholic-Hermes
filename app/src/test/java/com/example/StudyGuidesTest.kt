package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.repository.BibleEditionCatalog
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.StudyGuides
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Every chosen passage has text in every Bible of the app, and the same words where the editions divide verses differently. */
@RunWith(RobolectricTestRunner::class)
class StudyGuidesTest {
    private val guides = StudyGuides { File("src/main/assets/$it").inputStream() }
    private val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val repository = CatholicDataRepository(app)

    @Test fun everyPassageOpensInEveryBible() {
        val topics = guides.topics
        assertEquals(30, topics.topics.size)
        assertEquals(topics.topics.size, topics.topics.map { it.id }.toSet().size)
        assertEquals(topics.groups.map { it.id }.toSet(), topics.topics.map { it.group }.toSet())
        BibleEditionCatalog(app).editions.forEach { edition ->
            val language = AppLanguage.entries.firstOrNull { it.code == edition.language } ?: AppLanguage.ES
            topics.topics.forEach { topic ->
                topic.passages.forEach {
                    val passage = repository.chosenPassage(it.refIn(edition.id), language, edition.id)
                    assertTrue("${edition.id} ${topic.id} ${it.ref}", passage != null && passage.text.length > 25 && passage.label.isNotBlank())
                }
                assertTrue(topic.id, topic.passages.any { it.isNewTestament })
            }
            guides.paintings.forEach { painting ->
                (painting.details.map { it.verse } + painting.passage).forEach {
                    assertNotNull("${edition.id} ${painting.id} $it", repository.chosenPassage(it, language, edition.id))
                }
            }
        }
    }

    @Test fun theEnglishPsalmsAndTheVulgateDivisionLandOnTheSameWords() {
        fun text(topic: String, ref: String, edition: String, language: AppLanguage): String {
            val passage = guides.topics.topics.first { it.id == topic }.passages.first { it.ref == ref }
            return repository.chosenPassage(passage.refIn(edition), language, edition)!!.text
        }
        assertTrue(text("prayer", "psa 63:2-5", "bundled-en", AppLanguage.EN).startsWith("O God, my God"))
        assertTrue(text("conversion", "psa 51:3-14", "bundled-en", AppLanguage.EN).startsWith("Have mercy on me"))
        assertTrue(text("forgiveness", "sir 28:2-7", "bundled-es", AppLanguage.ES).endsWith("yerro del prójimo."))
        assertTrue(text("humility", "sir 3:17-20", "bundled-en", AppLanguage.EN).startsWith("My son, do thy works in meekness"))
        assertTrue(text("friendship", "sir 9:10", "la.nvbse", AppLanguage.ES).startsWith("Ne derelinquas amicum antiquum"))
        assertTrue(text("mourning", "1th 4:13-18", "bundled-en", AppLanguage.EN).contains("comfort ye one another"))
    }

    @Test fun everyPaintingHasThreePlacesInsideIt() {
        assertEquals(20, guides.paintings.size)
        guides.paintings.forEach { painting ->
            assertTrue(File("src/main/assets/${painting.asset}").exists())
            assertEquals(painting.id, 3, painting.details.size)
            assertTrue(painting.id, repository.getRosaryMystery(painting.type).decades.size > painting.position)
            painting.details.forEach { assertTrue(painting.id, it.x in 0f..1f && it.y in 0f..1f && it.width in 0.2f..1f) }
        }
    }
}
