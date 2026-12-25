package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.LatinPrayers
import com.example.data.repository.PrayerDetailsCatalog
import com.example.ui.screens.Said
import com.example.ui.screens.buildRosaryGuide
import com.example.ui.screens.latinOf
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LatinPrayersTest {
    private val catalog = PrayerDetailsCatalog { File("src/main/assets/prayers/$it").inputStream() }
    private val latin = LatinPrayers { catalog.stream(it) }

    @Test fun everyTextIsWholeAndCleanAndBelongsToAPrayer() {
        assertTrue(latin.ids.size >= 37)
        val prayers = catalog.mergeInto(com.example.data.repository.PrayerAndNovenaData.vaticanOfficialPrayers).associateBy { it.id }
        latin.ids.forEach { id ->
            val entry = latin[id]!!
            assertTrue(id, entry.latin.isNotBlank() && entry.source.isNotBlank())
            assertTrue("$id has markup", Regex("[*+@$~{}_]|/:|:/|rubrica").find(entry.whole) == null)
            if (!id.startsWith("rosary_")) assertNotNull("$id is not a prayer of the app", prayers[id])
        }
    }

    @Test fun textsTheAppAlreadyHadAreTheSame() {
        val extras = catalog.extraPrayers.associateBy { it.id }
        latin.ids.map { latin[it]!! }.filter { it.source.startsWith("app:") }.forEach {
            fun flat(s: String) = s.replace(Regex("\\s+"), " ").trim()
            assertEquals(flat(extras[it.source.removePrefix("app:")]!!.leaderText.es), flat(it.whole))
        }
    }

    @Test fun theRosaryFindsItsLatinInEveryLanguage() {
        AppLanguage.entries.forEach { lang ->
            val steps = buildRosaryGuide(com.example.data.repository.PrayerAndNovenaData.joyfulMysteries, Said("Creo", "Creo en"), lang).steps
            val found = steps.mapNotNull { latinOf(it, lang)?.id }
            assertEquals(lang.name, setOf("sign_of_the_cross", "creed", "our_father", "hail_mary", "glory_be", "salve_regina", "rosary_versicle", "rosary_collect"), found.toSet())
            assertEquals(lang.name, 53, found.count { it == "hail_mary" })
            // The announcement, the Fatima prayer and the litany have no Latin here, and say nothing instead of something else.
            steps.filter { it.meditation != null || it.optional }.forEach { assertEquals(null, latinOf(it, lang)) }
            // Where the leader and the people share a prayer, so does its Latin.
            steps.forEach { step -> latinOf(step, lang)?.let { assertEquals(step.name, step.response.isBlank(), it.response == null) } }
        }
    }
}
