package com.example

import com.example.data.audio.WrittenDialogue
import com.example.data.models.AppLanguage
import com.example.data.repository.PrayerAndNovenaData
import org.junit.Assert.*
import org.junit.Test

/** A prayer printed with V/ and R/ is said by two voices, whole, and without its marks. */
class WrittenDialogueTest {
    private fun prayer(id: String) = PrayerAndNovenaData.vaticanOfficialPrayers.first { it.id == id }
    private fun turns(id: String, language: AppLanguage) = prayer(id).let {
        WrittenDialogue.turns(it.leaderText.get(language), it.responseText?.get(language).orEmpty(), language)
    }

    @Test fun theAngelusAlternatesLineByLineWithEveryHailMaryWhole() {
        val said = turns("angelus", AppLanguage.ES)!!
        assertEquals("El ángel del Señor anunció a María.", said[0].text)
        assertEquals("Y concibió por obra y gracia del Espíritu Santo.", said[1].text)
        assertTrue(said[2].text.startsWith("Dios te salve, María") && said[2].text.contains("Jesús"))
        assertTrue(said[3].text.startsWith("Santa María, Madre de Dios") && said[3].text.contains("muerte"))
        assertEquals(3, said.count { it.text.startsWith("Santa María, Madre de Dios") })
        assertTrue(said.any { !it.response && it.text.startsWith("Oremos.") && !it.text.contains("Amén") })
        assertTrue(said.any { it.response && it.text == "Amén." })
        assertTrue(said.last().response && said.last().text.startsWith("Como era en el principio"))
    }

    @Test fun inEveryLanguageTheVoicesTakeTurnsAndNoMarkOrCutPrayerIsRead() {
        for (language in AppLanguage.entries) for (id in listOf("angelus", "regina_caeli")) {
            val said = turns(id, language)!!
            said.forEachIndexed { i, turn -> assertEquals("$id $language turn $i: ${turn.text}", i % 2 == 1, turn.response) }
            said.forEach {
                assertFalse(it.text, Regex("""(?<!\p{L})[VR][./]|[℣℟…]""").containsMatchIn(it.text))
                assertTrue(it.shown == prayer(id).leaderText.get(language) || it.shown == prayer(id).responseText?.get(language))
            }
            assertEquals(if (id == "angelus") 18 else 8, said.size)
        }
    }

    @Test fun aRefrainGivenByItsMarkOrFirstWordsIsSaidWhole() {
        val said = WrittenDialogue.turns("R/ Atiende, Señor, y ten piedad.\n\nA ti, Rey supremo. R/\n\nDiestra del Padre.\nR/ Atiende, Señor…", "", AppLanguage.ES)!!
        assertEquals(listOf(true, false, true, false, true), said.map { it.response })
        assertEquals(setOf("Atiende, Señor, y ten piedad."), said.filter { it.response }.map { it.text }.toSet())
    }

    @Test fun theNovenasOtherWaysOfWritingItAreUnderstood() {
        val said = WrittenDialogue.turns("V: Pray for us.\nR. (That we may be made worthy.)", "", AppLanguage.EN)!!
        assertEquals(listOf("Pray for us." to false, "(That we may be made worthy.)" to true), said.map { it.text to it.response })
        val refrain = WrittenDialogue.turns("Por tu pecho:\nR/ Líbranos, como piadoso.\nPor tu cruz:\nR/ Líbranos, &c.", "", AppLanguage.ES)!!
        assertEquals("Líbranos, como piadoso.", refrain.last().text)
    }

    private fun said(text: String, language: AppLanguage) = WrittenDialogue.turns(text, "", language)!!.map { it.text to it.response }

    @Test fun aRefrainMarkedAtTheEndOfAStanzaIsSaidWholeInEnglishToo() = assertEquals(
        listOf("Hear us, O Lord." to true, "To thee we cry." to false, "Hear us, O Lord." to true, "Right hand of the Father." to false, "Hear us, O Lord." to true),
        said("R. Hear us, O Lord.\n\nTo thee we cry. R.\n\nRight hand of the Father. R.", AppLanguage.EN))

    @Test fun commonPrayersArePrayedByHalvesHoweverTheyArePrinted() {
        for ((language, name) in listOf(AppLanguage.ES to "Ave María.", AppLanguage.PT to "Ave-Maria.", AppLanguage.EN to "Hail Mary")) {
            val turns = said("V. A.\nR. B.\n$name", language)
            assertEquals("$name $turns", listOf(false, true, false, true), turns.map { it.second })
            assertTrue(turns.last().first.length > 40)
        }
        val whole = "Dios te salve, María, llena eres de gracia. Santa María, Madre de Dios, ruega por nosotros."
        val halves = listOf("Dios te salve, María, llena eres de gracia." to false, "Santa María, Madre de Dios, ruega por nosotros." to true)
        assertEquals(halves, said("V. A.\nR. B.\n$whole", AppLanguage.ES).drop(2))
        assertEquals(halves, said("V. A.\nR. B.\n" + whole.replace(" Santa", "\nSanta"), AppLanguage.ES).drop(2))
        assertEquals("three in a row are three", 8, said("V. A.\nR. B.\nAve María.\nAve María.\nAve María.", AppLanguage.ES).size)
        // A title over the prayer is read as a title, not prayed twice.
        assertEquals(1, said("V. A.\nR. B.\nAve María.\n$whole", AppLanguage.ES).count { it.first.startsWith("Santa María") })
    }

    @Test fun aCollectOnTheLineOfTheResponseGoesBackToTheLeader() = assertEquals(
        listOf("Rogai por nós." to false, "Para que sejamos dignos." to true, "Oremos. Nós vos rogamos." to false, "Amém." to true),
        said("V. Rogai por nós.\nR. Para que sejamos dignos. Oremos. Nós vos rogamos. Amém.", AppLanguage.PT))

    @Test fun ordinaryTextIsLeftAsItWas() {
        for (text in listOf("Padre nuestro, que estás en el cielo.", "J. R. R. Tolkien era católico.", "San Pío V. promulgó el misal.",
            "I. Fe\nII. Esperanza\nIII. Caridad\nIV. Prudencia\nV. Justicia", "Dios te salve, María…"))
            assertNull(text, WrittenDialogue.turns(text, "", AppLanguage.ES))
        assertNull(turns("hail_mary", AppLanguage.ES))
    }

    @Test fun aVersicleWithoutAnswerOnlyLosesItsMark() {
        val said = WrittenDialogue.turns("Gloria al Padre (3 veces).\n\nV. Oh glorioso San José, ruega por nosotros.", "", AppLanguage.ES)!!
        assertEquals(listOf("Gloria al Padre (3 veces).\nOh glorioso San José, ruega por nosotros."), said.map { it.text })
    }
}
