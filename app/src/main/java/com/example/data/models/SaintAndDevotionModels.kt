package com.example.data.models

data class SaintOfTheDay(
    val id: String,
    val name: LocalizedText,
    val feastDate: String,
    val title: LocalizedText,
    val patronages: LocalizedText,
    val biography: LocalizedText,
    val iconicQuote: LocalizedText,
    val intercessionPrayer: LocalizedText,
    /** A quote is displayed only after an identifiable source has been recorded. */
    val quoteSource: String? = null
)

/**
 * C02 of docs/projects/vida-catolica: the saint row is omitted when the day, as the calendar resolves it, has no
 * saint of the General Roman Calendar. No other person's biography or image takes its place.
 */
object SaintOfTheDayNone {
    const val PREFIX = "saint_none_"
    private val empty = LocalizedText("", "", "")
    fun on(dateStamp: String) = SaintOfTheDay(PREFIX + dateStamp, empty, "", empty, empty, empty, empty, empty)
}

val SaintOfTheDay.isOmitted: Boolean get() = id.startsWith(SaintOfTheDayNone.PREFIX)

data class MarianApparition(
    val id: String,
    val title: LocalizedText,
    val feastDay: LocalizedText,
    val year: String,
    val location: LocalizedText,
    val primarySanctuary: LocalizedText,
    val historyAndApparition: LocalizedText,
    val promises: LocalizedText,
    val recordedMiracles: LocalizedText,
    val venerationPrayer: LocalizedText,
    val region: String = "Americas", // "Americas", "Europe", "Asia_Africa", "Universal"
    val country: LocalizedText = LocalizedText("Universal", "Universal", "Universal"),
    val patronageOf: LocalizedText = LocalizedText("Devoción y amparo de los fieles", "Devotion and solace of the faithful", "Devoção e amparo dos fiéis"),
    val recognition: LocalizedText? = null,
    val practice: LocalizedText? = null,
    val sources: List<String> = emptyList(),
    val promiseAttribution: LocalizedText? = null,
    val promiseSource: String? = null,
    val prayerSource: String? = null
)

data class ChristManifestation(
    val id: String,
    val title: LocalizedText,
    val feastDay: LocalizedText,
    val originHistory: LocalizedText,
    val promises: LocalizedText,
    val theologicalMeaning: LocalizedText,
    val officialPrayer: LocalizedText,
    val region: String = "Americas", // "Americas", "Europe", "Universal"
    val country: LocalizedText = LocalizedText("Universal", "Universal", "Universal"),
    val primarySanctuary: LocalizedText = LocalizedText("Santuarios y Parroquias Católicas", "Catholic Sanctuaries & Parishes", "Santuários e Paróquias Católicas"),
    val recordedMiracles: LocalizedText = LocalizedText("Incontables milagros de sanación y conversión espiritual.", "Countless miracles of physical healing and spiritual conversion.", "Incontáveis milagres de cura e conversão espiritual."),
    val year: String = "",
    val recognition: LocalizedText? = null,
    val practice: LocalizedText? = null,
    val sources: List<String> = emptyList(),
    val promiseAttribution: LocalizedText? = null,
    val promiseSource: String? = null,
    val prayerSource: String? = null
)

data class VerseOfTheDay(
    val reference: String,
    val text: LocalizedText,
    val meditation: LocalizedText,
    val spiritualChallenge: LocalizedText
)
