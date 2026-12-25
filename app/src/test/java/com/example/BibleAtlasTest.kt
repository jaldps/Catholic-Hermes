package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.repository.AtlasPlace
import com.example.data.repository.BibleAtlas
import com.example.data.repository.CatholicDataRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class BibleAtlasTest {
    private val atlas = BibleAtlas.read { File("src/main/assets/$it").inputStream() }

    @Test fun everyPlaceIsWhole() {
        assertTrue(atlas.places.size > 1000)
        assertEquals(atlas.places.size, atlas.byId.size)
        atlas.places.forEach { p ->
            assertTrue(p.id, p.key in p.verses.indices && p.total >= p.verses.size && p.verses.size == p.verses.toSet().size)
            assertTrue(p.id, p.lat in 9.0..47.0 && p.lon in -10.0..70.0)
            AppLanguage.entries.forEach { assertTrue(p.id, p.name.get(it).isNotBlank()); p.site?.let { s -> assertTrue(p.id, s.get(it).isNotBlank()) } }
            p.certainty
        }
        assertEquals(listOf(15, 20, 20, 14), atlas.journeys.map { it.stops.size })
        atlas.journeys.forEach { j -> j.stops.forEach { assertTrue(it.place, it.place in atlas.byId) } }
        listOf(atlas.map.land, atlas.map.lakes, atlas.map.rivers).forEach { lines -> assertTrue(lines.isNotEmpty() && lines.all { it.size % 2 == 0 && it.size >= 4 }) }
    }

    /** The first passage of every place has text in the three Bibles that travel with the app. */
    @Test fun everyKeyPassageOpens() {
        val repository = CatholicDataRepository(ApplicationProvider.getApplicationContext<android.app.Application>())
        val missing = atlas.places.flatMap { p ->
            AppLanguage.entries.mapNotNull { language ->
                val edition = "bundled-${language.code}"
                val found = repository.chosenPassage(AtlasPlace.passage(p.verses[p.key]).refIn(edition), language, edition)
                if (found == null || found.text.isBlank()) "${p.name.es} ${p.verses[p.key]} $edition" else null
            }
        }
        assertTrue("${missing.size}: ${missing.take(12)}", missing.isEmpty())
        val stops = atlas.journeys.flatMap { it.stops }
        stops.forEach { assertTrue(it.verse, repository.chosenPassage(it.verse, AppLanguage.ES, "bundled-es")!!.text.isNotBlank()) }
    }
}
