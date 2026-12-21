package com.example.data.models

/** Per-language list, e.g. patronages. */
data class LocalizedList(val es: List<String>, val en: List<String>, val pt: List<String>) {
    fun get(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
}

/** A verified quotation; shown only with its [source]. */
data class SaintQuote(val text: LocalizedText, val source: String)

/** Editorial profile of a General Roman Calendar celebration (see docs/content/M5-SANTOS-SPEC.md). */
data class SaintProfile(
    val key: String,
    val month: Int,
    val day: Int,
    val bio: LocalizedText,
    val patronages: LocalizedList,
    val quote: SaintQuote?,
    val sources: List<String>
)

/** Region of a [WorldSaint]; an id the app does not know reads as [OTHER]. */
enum class WorldRegion(val id: String) {
    AMERICAS("americas"), BRAZIL("brazil"), EUROPE("europe"), AFRICA("africa"), ASIA("asia"), OCEANIA("oceania"), OTHER("other");

    companion object {
        fun fromId(id: String?): WorldRegion = entries.firstOrNull { it.id == id?.trim()?.lowercase() } ?: OTHER
    }
}

/** Who canonized a [WorldSaint], when, and the official page that records it. */
data class WorldCanonization(val year: Int, val pope: String, val source: String?)

/**
 * A saint celebrated in a country or region, outside the General Roman Calendar
 * (see docs/tasks/SAINTS-WORLD-PLAN.md). Kept apart from [SaintProfile] so that the
 * saint of the day stays the one of the General Roman Calendar.
 */
data class WorldSaint(
    val key: String,
    val name: LocalizedText,
    val region: WorldRegion,
    val country: LocalizedText,
    val month: Int,
    val day: Int,
    /** Where and how the day is kept, as written by the editors («… no es memoria universal»). */
    val observance: LocalizedText,
    val canonized: WorldCanonization?,
    val profile: SaintProfile,
    /** Other days (month to day) on which «También hoy» lists the same page, e.g. a local celebration. */
    val alsoOn: List<Pair<Int, Int>> = emptyList(),
    /**
     * C02: the General Roman Calendar celebration (sanctoral key) this page corresponds to, only when a source
     * accredits it. Without it the page stays for consultation and is never highlighted on a date.
     */
    val generalKey: String? = null
)
