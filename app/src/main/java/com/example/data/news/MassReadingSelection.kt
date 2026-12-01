package com.example.data.news

import androidx.compose.runtime.compositionLocalOf
import com.example.data.liturgy.BibleReferenceQuery
import com.example.data.liturgy.FoundationRef
import com.example.data.liturgy.ScriptureReference
import com.example.data.liturgy.parseFoundation
import com.example.data.models.AppLanguage
import com.example.data.repository.BibleData
import java.util.Locale

internal enum class MassReadingPreference { VATICAN, API }

internal typealias MassApiLoader = suspend (AppLanguage, String) -> ApiMassReadings?
internal val LocalMassApiLoader = compositionLocalOf<MassApiLoader?> { null }

internal enum class MassReadingOrigin { VATICAN, API, INCLUDED }

internal data class SourcedMassSection(val section: MassSection, val origin: MassReadingOrigin)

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

internal fun hasCoreMassReadings(sections: List<MassSection>, includesSecond: Boolean): Boolean {
    val roles = slots(sections.filter { it.text.isNotBlank() }).map { it.first }
    return Slot.FIRST in roles && Slot.PSALM in roles && Slot.GOSPEL in roles && (!includesSecond || Slot.SECOND in roles)
}

private val books by lazy { BibleData.catholicCanonBooks }
private val bookQuery by lazy { BibleReferenceQuery(books) }
private val referenceParts = Regex("""^(.+?)\s*(\d{1,3})\s*[:,]\s*(.+)$""")
private val qualifiers = Regex("""\([^()]*\)""")

/** Parses full verses, including the dot-separated ranges used by the Spanish CEE. Reject incomplete or ambiguous citations. */
internal fun massCitationReference(citation: String): ScriptureReference? {
    val clean = citation.replace(qualifiers, "").trim()
    val match = referenceParts.matchEntire(clean) ?: return null
    val book = bookQuery.parse("${match.groupValues[1].trim()} ${match.groupValues[2]}") ?: return null
    val verses = match.groupValues[3].replace(Regex("""\s+"""), "")
        .replace('–', '-').replace('—', '-').replace('.', ',')
    val reference = ScriptureReference.parse("${book.bookId} ${book.chapter}:$verses") ?: return null
    val chapterCount = books.first { it.id == book.bookId }.chaptersCount
    return reference.takeIf { it.ranges.all { range -> range.verseStart != null && range.endChapter <= chapterCount } }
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
    calendarMatches: Boolean
): List<SourcedMassSection> {
    fun List<MassSection>.from(origin: MassReadingOrigin) = map { SourcedMassSection(it, origin) }
    if (preference == MassReadingPreference.API && api.isNotEmpty()) return api.from(MassReadingOrigin.API)
    if (vatican.isEmpty()) return api.from(MassReadingOrigin.API).ifEmpty { included.from(MassReadingOrigin.INCLUDED) }

    val original = vatican.from(MassReadingOrigin.VATICAN)
    if (api.isEmpty() || !calendarMatches || hasCoreMassReadings(vatican, includesSecond)) return original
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
        first[slot]?.let { SourcedMassSection(it, MassReadingOrigin.VATICAN) }
            ?: supplemental[slot]?.takeIf { slot in core && (slot != Slot.SECOND || includesSecond) && it.text.isNotBlank() }
                ?.let { SourcedMassSection(it, MassReadingOrigin.API) }
    }
}
