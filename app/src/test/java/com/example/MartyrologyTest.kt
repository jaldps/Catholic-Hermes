package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.Martyrology
import com.example.data.liturgy.shown
import com.example.data.models.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class MartyrologyTest {
    private val martyrology = Martyrology { File("src/main/assets/$it").inputStream() }

    @Test fun everyDayOfAYearHasCleanTextInEveryLanguageAndVersion() {
        var total = 0
        (0 until 365).map { CalendarDate(2026, 1, 1).plusDays(it) }.forEach { date ->
            val entries = martyrology.forDate(date)
            assertTrue("$date", entries.size >= 3)
            total += entries.size
            entries.forEach { e ->
                (AppLanguage.entries.map { it.name to e.shown(it, false) } + ("DO" to e.shown(AppLanguage.ES, true)) + ("LA" to e.latin)).forEach { (name, text) ->
                    assertTrue("$date $name: $text", text.length > 9 && text.none { it in "@_#\t" } && "/:" !in text)
                }
            }
        }
        assertEquals(3206, total)
    }

    /** Divinum Officium's English announces feasts the evening before; `build.py` moves them to the day itself. */
    @Test fun englishFeastsAreAnnouncedOnTheirOwnDay() {
        (0 until 365).map { CalendarDate(2026, 1, 1).plusDays(it) }.forEach { date ->
            martyrology.forDate(date).forEach { assertTrue("$date ${it.text.en}", !Regex("^.{0,40}morrow").containsMatchIn(it.text.en)) }
        }
    }

    /** Owner's decision (December 23, 2026): the 1960 text is shown whole, with no entry left out. */
    @Test fun noEntryIsLeftOut() {
        fun latin(month: Int, day: Int) = martyrology.forDate(CalendarDate(2026, month, day)).map { it.latin }
        assertTrue(latin(3, 24).any { it.startsWith("Tridénti pássio sancti Simeónis") })
        assertTrue(latin(11, 9).any { it.startsWith("Berýti, in Sýria") })
    }

    @Test fun leapYearRepeatsTheSixthDayBeforeMarch() {
        assertEquals(2 to 24, Martyrology.page(CalendarDate(2026, 2, 24)))
        assertNull(Martyrology.page(CalendarDate(2028, 2, 24)))
        assertEquals(1, martyrology.forDate(CalendarDate(2028, 2, 24)).size)
        assertEquals(2 to 24, Martyrology.page(CalendarDate(2028, 2, 25)))
        assertEquals(2 to 28, Martyrology.page(CalendarDate(2028, 2, 29)))
        assertEquals(3 to 1, Martyrology.page(CalendarDate(2028, 3, 1)))
    }
}
