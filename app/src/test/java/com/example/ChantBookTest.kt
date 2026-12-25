package com.example

import com.example.data.audio.guideMelody
import com.example.data.models.AppLanguage
import com.example.data.repository.ChantBook
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ChantBookTest {
    private val book = ChantBook.read { File("src/main/assets/$it").inputStream() }

    @Test fun everyChantIsWhole() {
        assertEquals(12, book.chants.size)
        assertEquals(book.names.size, book.glyphs.size)
        book.chants.forEach { c ->
            assertEquals(c.id, c.stanzas.size, c.translation.size)
            assertTrue(c.id, c.mode in 1..8)
            c.translation.forEach { t -> AppLanguage.entries.forEach { assertTrue(c.id, t.get(it).isNotBlank()) } }
            c.stanzas.forEach { stanza ->
                assertEquals(c.id, 5, stanza.last().bar)
                stanza.filter { it.bar == 0 }.forEach { u ->
                    // No ledger lines are drawn: every note must be on the staff or just outside it.
                    assertTrue("${c.id} ${u.text}", u.text.isNotBlank() && u.notes.isNotEmpty() && u.width > 0 && u.notes.all { it[1] in 0..8 })
                    u.glyphs.forEach { assertTrue(it[0].toInt() in book.glyphs.indices) }
                }
            }
        }
    }

    @Test fun theOpeningOfTheSalveIsTheKnownOne() {
        val salve = book.chants.first { it.id == "salve_regina" }
        assertTrue(salve.latin, salve.latin.startsWith("Salve, Regína, mater misericórdiæ:\nVita, dulcédo,\net spes nostra, salve."))
        // do mi sol la sol, la do si la sol la sol sol
        assertEquals(listOf(0, 4, 7, 9, 7, 9, 12, 11, 9, 7, 9, 7, 7), salve.stanzas[0].flatMap { u -> u.notes.map { it[0] - 12 } }.take(13))
    }

    @Test fun theGuideMelodyStaysInRangeAndInOrder() = book.chants.forEach { c ->
        listOf(false, true).forEach { high ->
            val notes = guideMelody(c, high)
            assertTrue(c.id, notes.all { it.midi in (if (high) 55..75 else 45..65) })
            notes.zipWithNext { a, b -> assertTrue(c.id, b.start >= a.start + a.pulses - 0.001f) }
        }
    }
}
