package com.example.data.liturgy

/**
 * Passages the bundled Biblia Platense divides differently from the Spanish lectionary.
 *
 * The lectionary cites the modern (Neovulgate) division. In these chapters the Platense keeps the Vulgate's, or its
 * longer text, so the same numbers give a neighbouring verse or none at all (Is 9, 1 is 9:2 there; Mal 3, 23 is 4:5).
 * Found by comparing the bundled text, verse by verse, with the two bundled editions that use the modern division.
 * Psalms are not listed: [com.example.data.news.massCitationReference] renumbers the few that differ.
 */
internal object PlatenseVersification {
    /** The edition read for these passages: complete, already bundled, and with the lectionary's division. */
    const val MODERN_EDITION_ID = "es.lsb"
    const val MODERN_EDITION_NAME = "La Santa Biblia (San Pablo)"

    /** Books translated from a text whose verses do not correspond one to one. */
    private val books = setOf("tob", "jdt", "sir")

    /** Book, then chapter to its first verse (lectionary numbers) that the Platense places elsewhere. */
    private val firstMovedVerse = mapOf(
        "gen" to mapOf(32 to 1), "exo" to mapOf(21 to 37, 22 to 1), "lev" to mapOf(5 to 20, 6 to 1),
        "num" to mapOf(17 to 1), "deu" to mapOf(13 to 1, 23 to 1, 28 to 69, 29 to 1),
        "jos" to mapOf(5 to 14, 21 to 36), "2sa" to mapOf(19 to 1), "1ki" to mapOf(5 to 1), "2ki" to mapOf(12 to 1),
        "1ch" to mapOf(5 to 27, 6 to 1, 12 to 4), "2ch" to mapOf(1 to 18, 2 to 1, 13 to 23, 14 to 1),
        "neh" to mapOf(3 to 33, 4 to 1, 7 to 69, 10 to 1, 12 to 34), "1ma" to mapOf(1 to 5, 13 to 53),
        "2ma" to mapOf(2 to 19, 15 to 37), "job" to mapOf(16 to 5, 40 to 1, 41 to 1), "ecc" to mapOf(7 to 1),
        "sng" to mapOf(1 to 2, 6 to 1, 7 to 1), "wis" to mapOf(5 to 14, 6 to 1, 11 to 8, 17 to 10, 19 to 13),
        "isa" to mapOf(8 to 23, 9 to 1, 64 to 1), "jer" to mapOf(8 to 23, 9 to 1), "eze" to mapOf(21 to 1),
        "dan" to mapOf(6 to 1, 14 to 1), "hos" to mapOf(2 to 1, 6 to 1, 12 to 1), "joe" to mapOf(3 to 1, 4 to 1),
        "amo" to mapOf(6 to 10), "jon" to mapOf(2 to 9), "mic" to mapOf(4 to 14, 5 to 1), "nah" to mapOf(2 to 1),
        "hag" to mapOf(1 to 15, 2 to 1), "zec" to mapOf(2 to 1), "mal" to mapOf(3 to 19), "mar" to mapOf(9 to 49),
        "luk" to mapOf(3 to 37), "act" to mapOf(8 to 37)
    )

    fun differs(reference: ScriptureReference): Boolean = reference.bookId in books || reference.ranges.any { range ->
        (range.chapter..range.endChapter).any { chapter ->
            val moved = firstMovedVerse[reference.bookId]?.get(chapter) ?: return@any false
            val last = if (chapter == range.endChapter) range.verseEnd ?: range.verseStart else null
            last == null || last >= moved
        }
    }
}
