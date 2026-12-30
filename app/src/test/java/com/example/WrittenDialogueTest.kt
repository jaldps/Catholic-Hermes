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
