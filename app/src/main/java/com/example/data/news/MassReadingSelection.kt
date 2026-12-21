package com.example.data.news

import androidx.compose.runtime.compositionLocalOf
import com.example.data.liturgy.BibleReferenceQuery
import com.example.data.liturgy.FoundationRef
import com.example.data.liturgy.PsalmNumbering
import com.example.data.liturgy.PsalmNumberingMap
import com.example.data.liturgy.ScriptureRange
import com.example.data.liturgy.ScriptureReference
import com.example.data.liturgy.parseFoundation
import com.example.data.models.AppLanguage
import com.example.data.repository.BibleData
import java.util.Locale

internal enum class MassReadingPreference { VATICAN, API }

internal typealias MassApiLoader = suspend (AppLanguage, String) -> ApiMassReadings?
internal val LocalMassApiLoader = compositionLocalOf<MassApiLoader?> { null }

internal enum class MassReadingOrigin { VATICAN, API, INCLUDED }

internal data class SourcedMassSection(val section: MassSection, val origin: MassReadingOrigin, val fromCache: Boolean = false)

private enum class Slot { FIRST, PSALM, SECOND, SEQUENCE, ACCLAMATION, GOSPEL }

private fun slots(sections: List<MassSection>): List<Pair<Slot?, MassSection>> {
    var readings = 0
    return sections.map { section ->
        val heading = section.heading.lowercase(Locale.ROOT)
        val slot = when {
            listOf("alelu", "allelu", "aclam", "acclam").any(heading::contains) -> Slot.ACCLAMATION
            listOf("secuencia", "sequence", "sequência").any(heading::contains) -> Slot.SEQUENCE
            listOf("evangel", "gospel").any(heading::contains) -> Slot.GOSPEL
            listOf("salmo", "psalm", "responsorial", "cântico", "cántico", "canticle").any(heading::contains) -> Slot.PSALM
            listOf("tercera", "terceira", "third").any(heading::contains) -> null
            listOf("segunda", "second", "reading 2").any(heading::contains) -> Slot.SECOND
            else -> when (++readings) {
                1 -> Slot.FIRST
                2 -> Slot.SECOND
                else -> null
            }
        }
        if (slot == Slot.SECOND) readings = maxOf(readings, 2)
        slot to section
    }
}

/**
 * The Gospel of the Mass among [sections], as the Mass page lists them: the last reading the selection itself files as
 * a Gospel (on Palm Sunday the procession's Gospel comes first and the Passion is the Mass's own), or null when the day
 * has none with a citation or a text.
 */
internal fun massGospelIndex(sections: List<MassSection>): Int? =
    slots(sections).withIndex().lastOrNull { (_, slot) ->
        slot.first == Slot.GOSPEL && (slot.second.citation.isNotBlank() || slot.second.text.isNotBlank())
    }?.index

internal fun hasCoreMassReadings(sections: List<MassSection>, includesSecond: Boolean): Boolean {
    val roles = slots(sections.filter { it.text.isNotBlank() }).map { it.first }
    return Slot.FIRST in roles && Slot.PSALM in roles && Slot.GOSPEL in roles && (!includesSecond || Slot.SECOND in roles)
}

private val books by lazy { BibleData.catholicCanonBooks }
private val bookQuery by lazy { BibleReferenceQuery(books) }
private val referenceParts = Regex("""^(.+?)\s*(\d{1,3})\s*[:,]\s*(.+)$""")
private val qualifiers = Regex("""\([^()]*\)""")
private val versePartSuffix = Regex("""(?<=\d)[a-f]+(?=\s*(?:[.,;:\-–—]|\b[ey]\b|$))""", RegexOption.IGNORE_CASE)
private val verseConjunction = Regex("""\s+[ey]\s+""", RegexOption.IGNORE_CASE)
private val spanishChapterSpan = Regex("""\s+[—–]\s+(\d{1,3})\s*,\s*(?=\d)""")
private val leadingCf = Regex("""^cf\.\s*""", RegexOption.IGNORE_CASE)
// Keep the accents in these aliases: Portuguese Jo (João) and Jó are different books.
private val lectionaryAliases = mapOf(
    "jo" to "joh", "jó" to "job", "jos" to "jos",
    "1re" to "1ki", "2re" to "2ki", "1cron" to "1ch", "2cron" to "2ch", "1cro" to "1ch", "2cro" to "2ch",
    "1mac" to "1ma", "2mac" to "2ma", "prov" to "pro", "cant" to "sng", "ct" to "sng",
    "1tes" to "1th", "2tes" to "2th", "1ts" to "1th", "2ts" to "2th",
    "1tim" to "1ti", "2tim" to "2ti", "1tm" to "1ti", "2tm" to "2ti",
    "flm" to "phm", "sant" to "jam", "st" to "jam", "jds" to "jde"
)

/** Use whole verses for the bundled reader only. Keep verse-part notation strict when comparing sources. */
internal fun massCitationReference(
    citation: String,
    wholeVerses: Boolean = false,
    platensePsalmNumbering: Boolean = wholeVerses
): ScriptureReference? {
    val clean = citation.replace(qualifiers, "").trim().let { if (wholeVerses) it.replace(leadingCf, "") else it }
    val match = referenceParts.matchEntire(clean) ?: return null
    val bookLabel = match.groupValues[1].trim()
    val bookId = lectionaryAliases[bookLabel.lowercase(Locale.ROOT).replace(Regex("""[.\s]+"""), "")]
        ?: bookQuery.parse("$bookLabel ${match.groupValues[2]}")?.bookId
        ?: return null
    val segments = match.groupValues[3].split(';')
    val normalized = segments.mapIndexed { index, segment ->
        val read = if (wholeVerses) segment.replace(versePartSuffix, "") else segment
        val withChapter = if (index == 0) "${match.groupValues[2]}:$read"
        else read.trim().replaceFirst(Regex("""^(\d{1,3})\s*,\s*"""), "$1:")
        withChapter.replace(verseConjunction, ",").replace(spanishChapterSpan, "-$1:")
            .replace(Regex("""\s+"""), "").replace('–', '-').replace('—', '-').replace('.', ',')
    }.joinToString(";")
    val reference = ScriptureReference.parse("$bookId $normalized") ?: return null
    val chapterCount = books.first { it.id == bookId }.chaptersCount
    if (reference.ranges.any { it.verseStart == null || it.endChapter > chapterCount }) return null
    return if (platensePsalmNumbering) bundledSpanishPsalmNumbering(reference) else reference
}

private val dualPsalmChapter = Regex("""\b(\d{1,3})\s*\((\d{1,3})\)""")

/** Opens the Bible at the first cited verse, or the chapter when edition numbering differs. */
internal fun massBibleLocation(
    sourced: SourcedMassSection,
    language: AppLanguage,
    editionId: String?
): ScriptureReference? {
    val (section, origin) = sourced
    val citation = section.citation.ifBlank { section.heading }
    val editionNumbering = PsalmNumberingMap.numberingOf(editionId)
    val sourceNumbering = if (origin != MassReadingOrigin.INCLUDED && language == AppLanguage.EN)
        PsalmNumbering.HEBREW else PsalmNumbering.VULGATE
    val reference = massCitationReference(
        citation, wholeVerses = true,
        platensePsalmNumbering = origin == MassReadingOrigin.API && language == AppLanguage.ES &&
            editionNumbering == PsalmNumbering.VULGATE
    ) ?: bookQuery.parse(citation.replace(qualifiers, "").trim())
        ?: parseFoundation("${section.heading} ${section.citation}", language, books)
            .filterIsInstance<FoundationRef.BibleRef>().distinctBy { it.reference }.singleOrNull()?.reference
        ?: return null
    if (reference.bookId != "psa") return reference
    val dual = dualPsalmChapter.find(citation)?.destructured
    val (primary, alternate) = dual?.let { (first, second) -> first.toInt() to second.toInt() } ?: (0 to 0)
    val chapter = reference.chapter
    val dualNumbering = when {
        primary != chapter || primary == alternate -> null
        primary in PsalmNumberingMap.hebrewToVulgate(alternate) -> PsalmNumbering.VULGATE
        alternate in PsalmNumberingMap.hebrewToVulgate(primary) -> PsalmNumbering.HEBREW
        else -> null
    }
    if ((dualNumbering ?: sourceNumbering) == editionNumbering) return reference
    val editionChapter = when {
        dualNumbering != null -> alternate
        editionNumbering == PsalmNumbering.VULGATE -> PsalmNumberingMap.hebrewToVulgate(chapter).singleOrNull()
        else -> (1..150).singleOrNull { chapter in PsalmNumberingMap.hebrewToVulgate(it) }
    } ?: return null
    // Verse indices (including superscriptions) are not interchangeable between psalters.
    return ScriptureReference("psa", editionChapter)
}

private fun bundledSpanishPsalmNumbering(reference: ScriptureReference): ScriptureReference {
    // Some CEE citations for Psalm 115 (including Holy Thursday) keep Hebrew Psalm 116's verse numbers.
    // The Platense Bible starts the second part at 115:1, corresponding to Hebrew 116:10.
    val ranges = reference.ranges
    if (reference.bookId != "psa" ||
        ranges.any { it.chapter != 115 || it.endChapter != 115 || (it.verseStart ?: 0) !in 10..19 || (it.verseEnd ?: 0) !in 10..19 } ||
        ranges.none { (it.verseEnd ?: 0) > 10 }) return reference
    val local = ranges.map { it.copy(verseStart = it.verseStart!! - 9, verseEnd = it.verseEnd!! - 9) }
    return reference.copy(verseStart = local.first().verseStart, verseEnd = local.first().verseEnd, additionalRanges = local.drop(1))
}

private val psalmResponse = Regex("""\(R\.?\s*:\s*(.+?)\)""", RegexOption.IGNORE_CASE)

internal fun massPsalmResponseReference(citation: String, psalm: ScriptureReference): ScriptureReference? {
    val response = psalmResponse.find(citation)?.groupValues?.get(1)?.trim()?.replace(leadingCf, "") ?: return null
    val coordinate = if (response.firstOrNull()?.isDigit() == true && !response.contains(' ')) {
        "${psalm.bookId} ${psalm.chapter}:$response"
    } else response
    return massCitationReference(coordinate, wholeVerses = true)
}

private fun exactCitation(section: MassSection, language: AppLanguage) =
    (massCitationReference(section.citation) ?: parseFoundation("${section.heading} ${section.citation}", language, books)
        .filterIsInstance<FoundationRef.BibleRef>().singleOrNull()?.reference)
        ?.let { ref -> ref.bookId to ref.ranges.map { it.copy(verseEnd = it.verseEnd ?: it.verseStart) } }

/**
 * Keep the ordering and variants of the chosen edition. Join providers only for ordinary slots, with at least two
 * exact common scripture references and no contradictory common citations. Special liturgies keep their original order.
 */
internal fun selectMassReadings(
    preference: MassReadingPreference,
    vatican: List<MassSection>,
    api: List<MassSection>,
    included: List<MassSection>,
    language: AppLanguage,
    includesSecond: Boolean,
    calendarMatches: Boolean,
    vaticanCached: Boolean = false,
    apiCached: Boolean = false
): List<SourcedMassSection> {
    fun List<MassSection>.from(origin: MassReadingOrigin, cached: Boolean = false) = map { SourcedMassSection(it, origin, cached) }
    val hasVatican = vatican.any { it.text.isNotBlank() }
    val hasApi = api.any { it.text.isNotBlank() }
    if (!hasApi && !hasVatican) return included.from(MassReadingOrigin.INCLUDED)
    val apiFirst = if (vaticanCached == apiCached) preference == MassReadingPreference.API else vaticanCached
    if (hasApi && (apiFirst || !hasVatican)) return api.from(MassReadingOrigin.API, apiCached)

    val original = vatican.from(MassReadingOrigin.VATICAN, vaticanCached)
    if (!hasApi || !calendarMatches || hasCoreMassReadings(vatican, includesSecond)) return original
    val a = slots(vatican)
    val b = slots(api)
    if (listOf(a, b).any { set -> set.any { it.first == null } || set.distinctBy { it.first }.size != set.size }) return original
    val first = a.toMap()
    val supplemental = b.toMap()
    val core = setOf(Slot.FIRST, Slot.PSALM, Slot.SECOND, Slot.GOSPEL)
    var same = 0
    for (slot in core.intersect(first.keys).intersect(supplemental.keys)) {
        val left = exactCitation(first.getValue(slot), language) ?: continue
        val right = exactCitation(supplemental.getValue(slot), language) ?: continue
        if (left != right) return original
        same++
    }
    if (same < 2) return original
    return Slot.entries.mapNotNull { slot ->
        val primary = first[slot]
        val secondary = supplemental[slot]?.takeIf { slot in core && (slot != Slot.SECOND || includesSecond) && it.text.isNotBlank() }
        when {
            primary?.text?.isNotBlank() == true -> SourcedMassSection(primary, MassReadingOrigin.VATICAN, vaticanCached)
            secondary != null -> SourcedMassSection(secondary, MassReadingOrigin.API, apiCached)
            primary != null -> SourcedMassSection(primary, MassReadingOrigin.VATICAN, vaticanCached)
            else -> null
        }
    }
}

internal fun differentMassGospels(first: List<MassSection>, second: List<MassSection>, language: AppLanguage): Boolean {
    fun gospels(sections: List<MassSection>) = slots(sections).mapNotNull { (role, section) ->
        if (role == Slot.GOSPEL) exactCitation(section, language) else null
    }
    val firstGospels = gospels(first)
    val secondGospels = gospels(second)
    if (firstGospels.isEmpty() || secondGospels.isEmpty()) return false
    return firstGospels.none { (book, ranges) ->
        secondGospels.any { (otherBook, otherRanges) ->
            book == otherBook && ranges.any { range -> otherRanges.any(range::overlaps) }
        }
    }
}

private fun ScriptureRange.overlaps(other: ScriptureRange): Boolean {
    fun position(chapter: Int, verse: Int) = (chapter.toLong() shl 32) + verse
    val start = maxOf(position(chapter, verseStart ?: 1), position(other.chapter, other.verseStart ?: 1))
    val end = minOf(position(endChapter, verseEnd ?: Int.MAX_VALUE), position(other.endChapter, other.verseEnd ?: Int.MAX_VALUE))
    return start <= end
}
