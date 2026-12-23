package com.example.data.news

import androidx.compose.runtime.compositionLocalOf
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.LectionaryData
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.liturgy.LiturgicalSeason
import com.example.data.liturgy.BibleReferenceQuery
import com.example.data.liturgy.FoundationRef
import com.example.data.liturgy.PlatenseVersification
import com.example.data.liturgy.PsalmNumbering
import com.example.data.liturgy.PsalmNumberingMap
import com.example.data.liturgy.ScriptureRange
import com.example.data.liturgy.ScriptureReference
import com.example.data.liturgy.parseFoundation
import com.example.data.models.AppLanguage
import com.example.data.repository.BibleData
import java.util.Locale

/** MIXED: the readings and the Pope's words from Vatican News, with the responsorial psalm of the API. */
internal enum class MassReadingPreference { VATICAN, API, MIXED }

internal typealias MassApiLoader = suspend (AppLanguage, String) -> ApiMassReadings?
internal val LocalMassApiLoader = compositionLocalOf<MassApiLoader?> { null }

internal enum class MassReadingOrigin { VATICAN, API, INCLUDED }

internal data class SourcedMassSection(val section: MassSection, val origin: MassReadingOrigin, val fromCache: Boolean = false)

private enum class Slot { FIRST, PSALM, SECOND, SEQUENCE, ACCLAMATION, GOSPEL }

// The ordinal names the reading only next to the word for «reading»: «Segunda lectura», «Second Reading»,
// «Reading 2», «Lectura II». In «Lectura de la segunda carta…», «the Second Book of Samuel» or «Início da Segunda
// Carta…» it names the book, and the reading is still whichever comes next (MISA-01, MISA-03).
private val secondReading = Regex("""\b(segunda\s+lectura|second\s+reading|segunda\s+leitura|(lectura|reading|leitura)\s+(2|ii)|2(ª|a|nd)?\s+(lectura|leitura|reading))\b""")
private val thirdReading = Regex("""\b(tercera\s+lectura|third\s+reading|terceira\s+leitura|(lectura|reading|leitura)\s+(3|iii)|3(ª|a|rd)?\s+(lectura|leitura|reading))\b""")
// A canticle sung as the psalm («Cántico Ex 15»), not a reading from the Song of Songs («Leitura do Cântico dos Cânticos»).
private val readingWord = Regex("""\b(lectura|leitura|reading)\b""")

private fun slots(sections: List<MassSection>): List<Pair<Slot?, MassSection>> {
    var readings = 0
    return sections.map { section ->
        val heading = section.heading.lowercase(Locale.ROOT)
        val canticle = listOf("cântico", "cántico", "canticle").any(heading::contains) && !readingWord.containsMatchIn(heading)
        val slot = when {
            listOf("alelu", "allelu", "aclam", "acclam").any(heading::contains) -> Slot.ACCLAMATION
            listOf("secuencia", "sequence", "sequência").any(heading::contains) -> Slot.SEQUENCE
            listOf("evangel", "gospel").any(heading::contains) -> Slot.GOSPEL
            listOf("salmo", "psalm", "responsorial").any(heading::contains) || canticle -> Slot.PSALM
            thirdReading.containsMatchIn(heading) -> null
            secondReading.containsMatchIn(heading) -> Slot.SECOND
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
// «Dan 3, 52a y c», «Jn 17, 17b. a»: several parts of one verse, read whole like a single part.
private val versePartList = Regex("""(?<=\d)[a-h]+(?:\s*(?:[.,]|\b[ey]\b)\s*[a-h]+(?![\p{L}\d]))*(?=\s*(?:[.,;:\-–—]|\b[ey]\b|$))""", RegexOption.IGNORE_CASE)
// «Sal 113 A» and «113 B» are the two halves of Vulgate Psalm 113 (Hebrew 114 and 115).
private val psalm113Half = Regex("""^(Sal(?:mo)?\.?\s*113)\s*([AB])(?=\s*,)""", RegexOption.IGNORE_CASE)
// After «3, 15 — 4, 1» the verses that follow belong to the second chapter.
private val versesAfterChapterSpan = Regex("""(-(\d{1,3}):\d{1,3}),(?=\d)""")
private val leadingCf = Regex("""^cf\.\s*""", RegexOption.IGNORE_CASE)
// Keep the accents in these aliases: Portuguese Jo (João) and Jó are different books.
private val lectionaryAliases = mapOf(
    "jo" to "joh", "jó" to "job", "jos" to "jos", "at" to "act",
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
    val unqualified = citation.replace(qualifiers, "").trim()
        .let { if (wholeVerses) it.replace(leadingCf, "").trimEnd('.', ',', ';', ' ') else it }
    val half = if (wholeVerses) psalm113Half.find(unqualified)?.groupValues?.get(2)?.uppercase(Locale.ROOT) else null
    val clean = if (half == null) unqualified else unqualified.replace(psalm113Half, "$1")
    val match = referenceParts.matchEntire(clean) ?: return null
    val bookLabel = match.groupValues[1].trim()
    val bookId = lectionaryAliases[bookLabel.lowercase(Locale.ROOT).replace(Regex("""[.\s]+"""), "")]
        ?: bookQuery.parse("$bookLabel 1")?.bookId
        ?: return null
    val segments = match.groupValues[3].split(';')
    val normalized = segments.mapIndexed { index, segment ->
        val read = if (wholeVerses) segment.replace(versePartList, "") else segment
        val withChapter = if (index == 0) "${match.groupValues[2]}:$read"
        else read.trim().replaceFirst(Regex("""^(\d{1,3})\s*,\s*"""), "$1:")
        withChapter.replace(verseConjunction, ",").replace(spanishChapterSpan, "-$1:")
            .replace(Regex("""\s+"""), "").replace('–', '-').replace('—', '-').replace('.', ',')
            .replace(versesAfterChapterSpan, "$1;$2:")
    }.joinToString(";")
    val reference = ScriptureReference.parse("$bookId $normalized") ?: return null
    // The lectionary's Joel has four chapters; the bundled canon counts the Vulgate's three.
    val chapterCount = if (bookId == "joe") 4 else books.first { it.id == bookId }.chaptersCount
    if (reference.ranges.any { it.verseStart == null || it.endChapter > chapterCount }) return null
    return if (platensePsalmNumbering) bundledSpanishPsalmNumbering(reference, secondHalf = half == "B") else reference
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
    if (reference.ranges.any { it.endChapter > books.first { b -> b.id == reference.bookId }.chaptersCount }) return null
    if (origin != MassReadingOrigin.INCLUDED && language == AppLanguage.ES && PlatenseVersification.differs(reference) &&
        editionNumbering == PsalmNumbering.VULGATE) return ScriptureReference(reference.bookId, reference.chapter)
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

/** True when the Spanish passage of [citation] is read from [PlatenseVersification.MODERN_EDITION_NAME]. */
internal fun usesModernSpanishEdition(citation: String): Boolean =
    massCitationReference(citation, wholeVerses = true)?.let(PlatenseVersification::differs) == true

private fun ScriptureReference.moveVerses(move: (Int) -> Int): ScriptureReference {
    val moved = ranges.map { it.copy(verseStart = it.verseStart?.let(move), verseEnd = it.verseEnd?.let(move)) }
    return copy(verseStart = moved.first().verseStart, verseEnd = moved.first().verseEnd, additionalRanges = moved.drop(1))
}

private fun bundledSpanishPsalmNumbering(reference: ScriptureReference, secondHalf: Boolean): ScriptureReference {
    if (reference.bookId == "psa" && reference.ranges.all { it.chapter == it.endChapter }) {
        val chapter = reference.ranges.map { it.chapter }.distinct().singleOrNull()
        val verses = reference.ranges.flatMap { listOfNotNull(it.verseStart, it.verseEnd) }
        when {
            // The lectionary keeps Hebrew 147's verses; the Platense starts its Psalm 147 at Hebrew 147:12.
            chapter == 147 && verses.all { it in 12..20 } -> return reference.moveVerses { it - 11 }
            // The Platense joins the last two verses of Psalm 66.
            chapter == 66 && 8 in verses -> return reference.moveVerses { minOf(it, 7) }
            chapter == 113 && secondHalf -> return reference.moveVerses { it + 8 }
        }
    }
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

/** C01 distinguishes the celebration from the readings key (a memorial may use ferial readings). */
internal data class MassSelectionKey(
    val date: CalendarDate,
    val rules: CalendarRules,
    val language: AppLanguage,
    val editionId: String?,
    val preference: MassReadingPreference
) {
    val day = LiturgicalCalendar.dayInfo(date, rules)
    val isoDate = "%04d-%02d-%02d".format(Locale.ROOT, date.year, date.month, date.day)
    val entry = LectionaryData.entryFor(day.lectionaryKey, day.sundayCycle)
    // Only the normal weekday sequence (including memorials using that sequence).
    val compareWeekday = entry == null && !date.isSunday &&
        day.season !in setOf(LiturgicalSeason.TRIDUUM, LiturgicalSeason.HOLY_WEEK) && day.lectionaryKey.endsWith("_day${date.isoDayOfWeek}")
    val special = day.season == LiturgicalSeason.TRIDUUM || day.lectionaryKey in setOf(
        "christmas_day", "holy_week_0_sunday", "easter_sunday", "pentecost"
    )
}

internal enum class MassEvidence { ALIGNED, CORROBORATED, CONFLICT, UNCONFIRMED }

internal data class ResolvedGospel(
    val key: MassSelectionKey,
    val citation: String,
    val text: String,
    val variant: String,
    val origin: MassReadingOrigin,
    val corroborated: Boolean = false
)

/** One in-memory result for A03. Never reuse on another date, rule, language, preference or edition. */
internal class MassGospelStore {
    val vatican = RecentMassFeed<ReadingsResult>()
    val api = RecentMassFeed<ApiMassReadings?>()
    @Volatile private var last: ResolvedGospel? = null
    fun publish(value: ResolvedGospel?) { last = value }
    fun read(key: MassSelectionKey): ResolvedGospel? = last?.takeIf { it.key == key }
}

internal data class MassResolution(
    val sections: List<SourcedMassSection>,
    val evidence: MassEvidence,
    val rejectedSource: Boolean,
    val formLabel: String?,
    val gospel: ResolvedGospel?
)

private fun MassSection.reference(language: AppLanguage): ScriptureReference? =
    massCitationReference(citation, wholeVerses = true, platensePsalmNumbering = false)
        ?: parseFoundation("$heading $citation", language, books).filterIsInstance<FoundationRef.BibleRef>()
            .singleOrNull()?.reference

private fun ScriptureReference.intersects(other: ScriptureReference) =
    bookId == other.bookId && ranges.any { range -> other.ranges.any(range::overlaps) }

private val variantLabel = Regex("""\b(vigil\w*|vigíl\w*|alternativ\w*|breve|shorter|short form|dawn|midnight|aurora|medianoche|meia-noite)\b""", RegexOption.IGNORE_CASE)

internal fun hasMassVariants(sections: List<MassSection>): Boolean {
    val roles = slots(sections).map { it.first }
    return null in roles || roles.distinct().size != roles.size || sections.any { variantLabel.containsMatchIn(it.heading) }
}

/** The local selections are devotional, sometimes longer than the pericope. Compare overlap, not
 * text or psalm numbering. Reject a different set only on independent contrary evidence. */
private fun evidence(
    sections: List<MassSection>, expected: Map<Slot, ScriptureReference>, language: AppLanguage,
    transferred: Boolean, special: Boolean
): MassEvidence {
    val bySlot = slots(sections).groupBy({ it.first }, { it.second })
    val comparisons = expected.mapNotNull { (slot, ref) ->
        val candidates = bySlot[slot] ?: return@mapNotNull null
        val parsed = candidates.mapNotNull { it.reference(language) }
        when {
            parsed.any(ref::intersects) -> slot to true
            parsed.size == candidates.size -> slot to false
            else -> null
        }
    }.toMap()
    val gospel = comparisons[Slot.GOSPEL]
    val disagreements = comparisons.values.count { !it }
    return when {
        gospel == true && disagreements == 0 && comparisons.size >= 2 -> MassEvidence.ALIGNED
        !special && !hasMassVariants(sections) && gospel == false &&
            (transferred || disagreements >= 2) -> MassEvidence.CONFLICT
        else -> MassEvidence.UNCONFIRMED
    }
}

internal fun VaticanDailyReadings.isFor(key: MassSelectionKey) =
    (isoDate == null || isoDate == key.isoDate) && (language == null || language == key.language)

internal fun ApiMassReadings.isFor(key: MassSelectionKey) =
    (isoDate == null || isoDate == key.isoDate) && provider.language == key.language

/** This is agreement on two dated passages, not proof of a universal celebration.
 * Never use it to splice feeds or to overrule an existing lectionary entry. */
private fun sameWeekdayReadings(vatican: List<MassSection>, api: List<MassSection>): Boolean {
    fun pair(sections: List<MassSection>): Pair<ScriptureReference, ScriptureReference>? {
        if (hasMassVariants(sections)) return null
        val map = slots(sections).toMap()
        if (Slot.SECOND in map || Slot.SEQUENCE in map) return null
        fun strict(slot: Slot): ScriptureReference? {
            val citation = map[slot]?.citation ?: return null
            if (qualifiers.containsMatchIn(citation) || versePartSuffix.containsMatchIn(citation)) return null
            return massCitationReference(citation)
        }
        val first = strict(Slot.FIRST) ?: return null
        val gospel = strict(Slot.GOSPEL) ?: return null
        if (gospel.bookId !in setOf("mat", "mar", "luk", "joh")) return null
        return first to gospel
    }
    val references = pair(vatican) ?: return false
    return references == pair(api)
}

internal fun resolveMass(
    key: MassSelectionKey, vatican: VaticanDailyReadings?, api: ApiMassReadings?,
    included: List<MassSection>, calendarMatches: Boolean
): MassResolution {
    val v = vatican?.takeIf { it.isFor(key) }
    val a = api?.takeIf { it.isFor(key) }
    val expected = key.entry?.let {
        mapOf(Slot.FIRST to it.firstReading, Slot.SECOND to it.secondReading, Slot.GOSPEL to it.gospel)
            .mapNotNull { (slot, raw) -> raw?.let(ScriptureReference::parse)?.let { ref -> slot to ref } }.toMap()
    }.orEmpty()
    val specialApi = key.special || a?.title?.let(variantLabel::containsMatchIn) == true
    val specialVatican = key.special || v?.title?.let(variantLabel::containsMatchIn) == true
    fun assess(sections: List<MassSection>, special: Boolean) =
        evidence(sections, expected, key.language, !calendarMatches, special)
    val ve = if (v?.isoDate == null || v.language == null) MassEvidence.UNCONFIRMED else assess(v.sections, specialVatican)
    val ae = if (a?.isoDate == null) MassEvidence.UNCONFIRMED else assess(a.sections, specialApi)
    val rejected = v !== vatican || a !== api || ve == MassEvidence.CONFLICT || ae == MassEvidence.CONFLICT
    val allowJoin = calendarMatches && !specialApi && !specialVatican &&
        ve == MassEvidence.ALIGNED && ae == MassEvidence.ALIGNED
    val selected = selectMassReadings(key.preference,
        v?.sections.orEmpty().takeUnless { ve == MassEvidence.CONFLICT }.orEmpty(),
        a?.sections.orEmpty().takeUnless { ae == MassEvidence.CONFLICT }.orEmpty(),
        included, key.language, key.date.isSunday || key.entry?.secondReading != null, allowJoin,
        v?.fromCache == true, a?.fromCache == true)
    val agreed = key.compareWeekday && calendarMatches && !specialVatican && !specialApi &&
        v?.isoDate != null && v.language != null && a?.isoDate != null &&
        sameWeekdayReadings(v.sections, a.sections)
    val state = when (selected.firstOrNull()?.origin) {
        MassReadingOrigin.VATICAN -> if (agreed) MassEvidence.CORROBORATED else ve
        MassReadingOrigin.API -> if (agreed) MassEvidence.CORROBORATED else ae
        else -> if (expected.isEmpty()) MassEvidence.UNCONFIRMED else MassEvidence.ALIGNED
    }
    val formLabel = when (selected.firstOrNull()?.origin) {
        MassReadingOrigin.VATICAN -> v?.title
        MassReadingOrigin.API -> a?.title
        else -> null
    }?.trim()?.takeIf { it.isNotBlank() && (key.special || variantLabel.containsMatchIn(it)) }
    val roles = slots(selected.map { it.section })
    val index = roles.indices.singleOrNull { roles[it].first == Slot.GOSPEL }
    val gospel = index?.let { selected[it] }?.takeIf {
        (state == MassEvidence.ALIGNED || state == MassEvidence.CORROBORATED) && it.section.text.isNotBlank() && it.section.citation.isNotBlank()
    }?.let { ResolvedGospel(key, it.section.citation, it.section.text, formLabel ?: it.section.heading, it.origin, agreed) }
    return MassResolution(selected, state, rejected, formLabel, gospel)
}

/**
 * Receives the eligible sources after resolveMass has checked their identity.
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
    val allowJoin = calendarMatches
    fun List<MassSection>.from(origin: MassReadingOrigin, cached: Boolean = false) = map { SourcedMassSection(it, origin, cached) }
    val hasVatican = vatican.any { it.text.isNotBlank() }
    val hasApi = api.any { it.text.isNotBlank() }
    if (!hasApi && !hasVatican) {
        if (included.isNotEmpty()) return included.from(MassReadingOrigin.INCLUDED)
        if (api.isNotEmpty() && (preference == MassReadingPreference.API || vatican.isEmpty()))
            return api.from(MassReadingOrigin.API, apiCached)
        return vatican.from(MassReadingOrigin.VATICAN, vaticanCached)
    }
    if (preference == MassReadingPreference.MIXED && hasVatican) {
        val readings = vatican.from(MassReadingOrigin.VATICAN, vaticanCached)
        val psalm = apiPsalmFor(vatican, api, language) ?: return readings
        val roles = slots(vatican).map { it.first }
        val at = roles.indexOf(Slot.PSALM).takeIf { it >= 0 } ?: (roles.indexOf(Slot.FIRST) + 1)
        val rest = readings.filterIndexed { i, _ -> roles[i] != Slot.PSALM }
        return rest.take(at) + SourcedMassSection(psalm, MassReadingOrigin.API, apiCached) + rest.drop(at)
    }
    val apiFirst = if (vaticanCached == apiCached) preference == MassReadingPreference.API else vaticanCached
    if (hasApi && (apiFirst || !hasVatican)) return api.from(MassReadingOrigin.API, apiCached)

    val original = vatican.from(MassReadingOrigin.VATICAN, vaticanCached)
    if (!hasApi || !allowJoin || hasMassVariants(vatican) || hasMassVariants(api) || hasCoreMassReadings(vatican, includesSecond)) return original
    val a = slots(vatican)
    val b = slots(api)
    val first = a.toMap()
    val supplemental = b.toMap()
    val core = setOf(Slot.FIRST, Slot.PSALM, Slot.SECOND, Slot.GOSPEL)
    var same = 0
    for (slot in core.intersect(first.keys).intersect(supplemental.keys)) {
        // The permissive reader can expand a verse fragment. It must not justify a merge.
        if (versePartSuffix.containsMatchIn(first.getValue(slot).citation) ||
            versePartSuffix.containsMatchIn(supplemental.getValue(slot).citation)) return original
        val left = exactCitation(first.getValue(slot), language) ?: return original
        val right = exactCitation(supplemental.getValue(slot), language) ?: return original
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

private fun sharePassage(a: List<MassSection>, b: List<MassSection>, slot: Slot, language: AppLanguage): Boolean? {
    fun references(sections: List<MassSection>) = slots(sections).filter { it.first == slot }.mapNotNull { it.second.reference(language) }
    val left = references(a)
    val right = references(b)
    if (left.isEmpty() || right.isEmpty()) return null
    return left.any { ref -> right.any(ref::intersects) }
}

/** The API's psalm, only when both sources read the same Gospel (one celebration) and the API has a single psalm. */
private fun apiPsalmFor(vatican: List<MassSection>, api: List<MassSection>, language: AppLanguage): MassSection? {
    if (sharePassage(vatican, api, Slot.GOSPEL, language) != true) return null
    if (slots(vatican).none { it.first == Slot.FIRST }) return null
    return slots(api).filter { it.first == Slot.PSALM }.singleOrNull()?.second?.takeIf { it.text.isNotBlank() }
}

/** The API's first reading when it is another passage than Vatican News's: its psalm answers that reading. */
internal fun otherFirstReading(vatican: List<MassSection>, api: List<MassSection>, language: AppLanguage): String? =
    if (sharePassage(vatican, api, Slot.FIRST, language) != false) null
    else slots(api).firstOrNull { it.first == Slot.FIRST }?.second?.citation?.takeIf { it.isNotBlank() }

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
