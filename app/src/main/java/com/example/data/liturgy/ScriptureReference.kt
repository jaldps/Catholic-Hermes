package com.example.data.liturgy

import com.example.data.models.AppLanguage
import com.example.data.models.BibleVerse

/** A contiguous verse range, optionally spanning chapters. */
data class ScriptureRange(
    val chapter: Int,
    val verseStart: Int? = null,
    val verseEnd: Int? = null,
    val endChapter: Int = chapter
)

/**
 * Canonical book id plus verse ranges. Examples: `isa 7:10-14; 8:10`,
 * `mat 6:1-6,16-18`, `joh 18:1-19:42`. Commas separate verses within
 * one chapter; semicolons introduce another chapter. Verse-part letters are
 * deliberately unsupported: the bundled editions contain whole verses only.
 */
data class ScriptureReference(
    val bookId: String,
    val chapter: Int,
    val verseStart: Int? = null,
    val verseEnd: Int? = null,
    val endChapter: Int = chapter,
    val additionalRanges: List<ScriptureRange> = emptyList()
) {
    val ranges: List<ScriptureRange>
        get() = listOf(ScriptureRange(chapter, verseStart, verseEnd, endChapter)) + additionalRanges

    companion object {
        private val bookPattern = Regex("""^\s*([0-9a-z]{2,4})\s+(.+?)\s*$""")
        private val chapterPattern = Regex("""^(\d+)(?::(.+))?$""")
        private val versePattern = Regex("""^(\d+)(?:-(?:(\d+):)?(\d+))?$""")

        fun parse(raw: String): ScriptureReference? {
            val match = bookPattern.matchEntire(raw.lowercase()) ?: return null
            val ranges = mutableListOf<ScriptureRange>()
            for (part in match.groupValues[2].split(';')) {
                val chapterMatch = chapterPattern.matchEntire(part.trim()) ?: return null
                val chapter = chapterMatch.groupValues[1].toIntOrNull()?.takeIf { it > 0 } ?: return null
                val verseText = chapterMatch.groupValues[2]
                if (verseText.isEmpty()) {
                    ranges += ScriptureRange(chapter)
                    continue
                }
                for (versePart in verseText.split(',')) {
                    val verseMatch = versePattern.matchEntire(versePart.trim()) ?: return null
                    val start = verseMatch.groupValues[1].toIntOrNull()?.takeIf { it > 0 } ?: return null
                    val endChapter = verseMatch.groupValues[2].let {
                        if (it.isEmpty()) chapter else it.toIntOrNull() ?: return null
                    }
                    val end = verseMatch.groupValues[3].let {
                        if (it.isEmpty()) start else it.toIntOrNull() ?: return null
                    }
                    if (endChapter < chapter || end <= 0 || (endChapter == chapter && end < start)) return null
                    ranges += ScriptureRange(chapter, start, end, endChapter)
                }
            }
            val first = ranges.firstOrNull() ?: return null
            return ScriptureReference(match.groupValues[1], first.chapter, first.verseStart,
                first.verseEnd, first.endChapter, ranges.drop(1))
        }
    }
}

/**
 * Resolves the cited ranges in the selected bundled edition, without language substitution.
 * [editionId], when given, also moves Hebrew/modern-numbered verses to that edition's own verse
 * division where it differs (see [VerseDivisionMap]); null leaves verse numbers untouched.
 */
class ScriptureResolver(
    private val bookName: (bookId: String, AppLanguage) -> String?,
    private val versesOf: (bookId: String, chapter: Int, AppLanguage) -> List<BibleVerse>,
    private val editionId: String?,
    /**
     * For lectionary and daily-verse callers (no psalm conversion): the edition read in each language. When given,
     * modern-numbered verses outside the psalter are moved to that edition's own division ([VerseDivisionMap], John 6)
     * for the passage, the verses and the label, which shows both numbers: "John 6:51-58 (6:51-59)".
     */
    private val divisionEditionOf: ((AppLanguage) -> String?)? = null
) {
    constructor(
        bookName: (bookId: String, AppLanguage) -> String?,
        versesOf: (bookId: String, chapter: Int, AppLanguage) -> List<BibleVerse>
    ) : this(bookName, versesOf, null)

    /** [reference] in the division of the edition read in [language], when this resolver knows it. */
    private fun divided(reference: ScriptureReference, language: AppLanguage): ScriptureReference =
        divisionEditionOf?.let { VerseDivisionMap.convert(reference, it(language)) } ?: reference

    /**
     * Lesson citations are written in Hebrew numbering. [editionNumbering] non-null means "this reference is
     * Hebrew-numbered; present it in that edition's numbering": the label then reads e.g. `Sal 22 (21)`.
     * Null (the default, used by lectionary and daily-verse callers) leaves the numbers untouched.
     */
    fun display(reference: ScriptureReference, language: AppLanguage, editionNumbering: PsalmNumbering? = null): String =
        "${bookLabel(reference, language)} ${displayRanges(reference, language, editionNumbering)}"

    fun bookLabel(reference: ScriptureReference, language: AppLanguage): String =
        bookName(reference.bookId, language) ?: reference.bookId.uppercase()

    /**
     * The ranges of [display] without the book name. [compact] joins further fragments of the same chapter the way
     * a printed citation does ("13:24-30, 36-43" in English, "13,24-30.36-43" in Spanish and Portuguese) instead of
     * repeating the chapter after "; ". Lesson labels use it; lectionary labels keep the default.
     */
    fun displayRanges(
        reference: ScriptureReference,
        language: AppLanguage,
        editionNumbering: PsalmNumbering? = null,
        compact: Boolean = false
    ): String {
        val converted = if (editionNumbering == null) divided(reference, language) else convert(reference, editionNumbering)
        val separator = if (language == AppLanguage.EN) ":" else ","
        val fragmentJoiner = if (language == AppLanguage.EN) ", " else "."
        val builder = StringBuilder()
        var previous: ScriptureRange? = null
        reference.ranges.zip(converted.ranges).forEach { (range, target) ->
            val verses = when {
                range.verseStart == null -> ""
                range.endChapter != range.chapter -> "$separator${range.verseStart}–${range.endChapter}$separator${range.verseEnd}"
                range.verseEnd == null || range.verseEnd == range.verseStart -> "$separator${range.verseStart}"
                else -> "$separator${range.verseStart}-${range.verseEnd}"
            }
            val edition = when {
                target.endChapter == target.chapter && range.endChapter == range.chapter && (target.verseStart ?: 1) >= 1 &&
                    (target.verseStart != range.verseStart || target.verseEnd != range.verseEnd) ->
                    " (${target.chapter}$separator${target.verseStart}" +
                        (if (target.verseEnd != null && target.verseEnd != target.verseStart) "-${target.verseEnd}" else "") + ")"
                target.chapter == range.chapter && target.endChapter == range.endChapter -> ""
                range.endChapter != range.chapter -> " (${target.chapter}–${target.endChapter})"
                target.endChapter != target.chapter -> " (${target.chapter}-${target.endChapter})"
                else -> " (${target.chapter})"
            }
            val sameChapter = compact && previous != null && edition.isEmpty() && range.verseStart != null &&
                previous!!.endChapter == range.chapter && range.endChapter == range.chapter
            when {
                previous == null -> builder.append("${range.chapter}$verses$edition")
                sameChapter -> builder.append(fragmentJoiner).append(verses.removePrefix(separator))
                else -> builder.append("; ${range.chapter}$verses$edition")
            }
            previous = range
        }
        return builder.toString()
    }

    fun display(raw: String, language: AppLanguage, editionNumbering: PsalmNumbering? = null): String =
        ScriptureReference.parse(raw)?.let { display(it, language, editionNumbering) } ?: raw

    /**
     * [editionId]'s own verse division (John 6) applies only when [numbering] is given, i.e. for study callers.
     * Hebrew-numbered psalm reference -> [numbering]'s chapters and verses, less the title where [editionId] leaves it out (see [PsalmNumberingMap]).
     * Other books, null and HEBREW return [reference] unchanged. A whole-chapter range ends on the last Vulgate
     * chapter of its end psalm (Hebrew 116 -> 114-115); a range with verses goes to the chapter that holds them.
     */
    fun convert(reference: ScriptureReference, numbering: PsalmNumbering?): ScriptureReference {
        if (numbering != null) VerseDivisionMap.convert(reference, editionId)?.let { return it }
        if (reference.bookId != "psa" || numbering != PsalmNumbering.VULGATE) return reference
        val ranges = reference.ranges.map { r ->
            val startVerse = r.verseStart
            if (startVerse == null) return@map r.copy(
                chapter = PsalmNumberingMap.hebrewToVulgate(r.chapter).first(),
                endChapter = PsalmNumberingMap.hebrewToVulgate(r.endChapter).last()
            )
            val (start, from) = PsalmNumberingMap.verseInVulgate(r.chapter, startVerse)
            val (end, to) = PsalmNumberingMap.verseInVulgate(r.endChapter, r.verseEnd ?: startVerse)
            val last = to - PsalmNumberingMap.titleOffset(editionId, end)
            // A citation of the title alone ends on verse 0: this edition does not print it, so nothing is shown.
            val first = (from - PsalmNumberingMap.titleOffset(editionId, start)).let { if (last >= 1 || end != start) it.coerceAtLeast(1) else it }
            r.copy(chapter = start, verseStart = first, endChapter = end,
                verseEnd = if (r.verseEnd == null && end == start) null else last)
        }
        val first = ranges.first()
        return reference.copy(chapter = first.chapter, verseStart = first.verseStart, verseEnd = first.verseEnd,
            endChapter = first.endChapter, additionalRanges = ranges.drop(1))
    }

    /**
     * Resolve every range completely, or return no passage. Silent clipping and
     * English substitution would conceal an unavailable or mismatched edition.
     * Current bundled Daniel/Esther additions exist in all three languages.
     */
    fun verses(reference: ScriptureReference, language: AppLanguage, deduplicate: Boolean = false): List<BibleVerse> =
        editionVerses(divided(reference, language), language, deduplicate)

    /** [verses] of a reference already in the edition's own numbering. */
    private fun editionVerses(reference: ScriptureReference, language: AppLanguage, deduplicate: Boolean): List<BibleVerse> {
        val result = mutableListOf<BibleVerse>()
        val seen = if (deduplicate) mutableSetOf<Pair<Int, Int>>() else null
        for (range in reference.ranges) {
            // Bound malformed programmatic ranges before requesting any chapter.
            if (range.chapter <= 0 || range.endChapter < range.chapter || range.endChapter - range.chapter > 150) return emptyList()
            for (chapterNumber in range.chapter..range.endChapter) {
                val chapter = versesOf(reference.bookId, chapterNumber, language)
                if (chapter.isEmpty()) return emptyList()
                val start = if (chapterNumber == range.chapter) range.verseStart ?: chapter.first().number else chapter.first().number
                val end = if (chapterNumber == range.endChapter) range.verseEnd ?: range.verseStart ?: chapter.last().number else chapter.last().number
                if (start <= 0 || end < start) return emptyList()
                val selected = chapter.filter { it.number in start..end }
                if (selected.size.toLong() != end.toLong() - start + 1) return emptyList()
                result += if (seen == null) selected else selected.filter { seen.add(chapterNumber to it.number) }
            }
        }
        return result
    }

    fun passage(raw: String, language: AppLanguage, editionNumbering: PsalmNumbering? = null): String? {
        val parsed = ScriptureReference.parse(raw) ?: return null
        val reference = if (editionNumbering == null) divided(parsed, language) else convert(parsed, editionNumbering)
        val verses = editionVerses(reference, language, deduplicate = false)
        if (verses.isEmpty() || verses.any { it.text.get(language).isBlank() }) return null
        return verses.joinToString(" ") { it.text.get(language).trim() }
    }
}
