package com.example

import com.example.data.liturgy.AdventAntiphons
import com.example.data.liturgy.CalendarDate
import com.example.data.models.AppLanguage
import com.example.data.repository.PrayerAndNovenaData
import com.example.data.repository.PrayerDetailsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AdventAntiphonsTest {
    private val prayers = PrayerDetailsCatalog { File("src/main/assets/prayers/$it").inputStream() }
        .mergeInto(PrayerAndNovenaData.vaticanOfficialPrayers)

    @Test fun everyDayFrom17To23HasItsOwnTextInTheThreeLanguages() {
        val all = (17..23).map { AdventAntiphons.forDate(CalendarDate(2026, 12, it), prayers)!! }
        AppLanguage.entries.forEach { language ->
            all.forEach { a ->
                val text = a.text.get(language)
                assertTrue("${a.day} $language: $text", text.startsWith(a.title.get(language)))
                assertTrue(text, '\n' !in text && '·' !in text)
            }
            assertEquals(7, all.map { it.text.get(language) }.toSet().size)
        }
        assertEquals("O Emmanuel", all.last().latinTitle)
    }

    @Test fun noOtherDayHasOne() {
        listOf(CalendarDate(2026, 12, 16), CalendarDate(2026, 12, 24), CalendarDate(2026, 11, 20)).forEach {
            assertNull(AdventAntiphons.forDate(it, prayers))
        }
    }
}
