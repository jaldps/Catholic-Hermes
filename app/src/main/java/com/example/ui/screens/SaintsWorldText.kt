package com.example.ui.screens

import com.example.data.models.AppLanguage
import com.example.data.models.WorldCanonization
import com.example.data.models.WorldRegion
import com.example.data.models.WorldSaint

/** Region chips in their display order; «Otras» only appears when a file uses an unknown region. */
internal val worldRegionOrder = listOf(
    WorldRegion.AMERICAS, WorldRegion.BRAZIL, WorldRegion.EUROPE, WorldRegion.AFRICA,
    WorldRegion.ASIA, WorldRegion.OCEANIA, WorldRegion.OTHER
)

internal fun worldRegionLabel(region: WorldRegion, language: AppLanguage): String = when (region) {
    WorldRegion.AMERICAS -> pick(language, "Américas", "Americas", "Américas")
    WorldRegion.BRAZIL -> pick(language, "Brasil", "Brazil", "Brasil")
    WorldRegion.EUROPE -> pick(language, "Europa", "Europe", "Europa")
    WorldRegion.AFRICA -> pick(language, "África", "Africa", "África")
    WorldRegion.ASIA -> pick(language, "Asia", "Asia", "Ásia")
    WorldRegion.OCEANIA -> pick(language, "Oceanía", "Oceania", "Oceania")
    WorldRegion.OTHER -> pick(language, "Otras", "Other", "Outras")
}

/** Popes named in the files (in English); an unknown name is shown as written. */
private val popeNames = mapOf(
    "Leo XIV" to Triple("León XIV", "Leo XIV", "Leão XIV"),
    "Francis" to Triple("Francisco", "Francis", "Francisco"),
    "Benedict XVI" to Triple("Benedicto XVI", "Benedict XVI", "Bento XVI"),
    "John Paul II" to Triple("Juan Pablo II", "John Paul II", "João Paulo II"),
    "Paul VI" to Triple("Pablo VI", "Paul VI", "Paulo VI"),
    "John XXIII" to Triple("Juan XXIII", "John XXIII", "João XXIII"),
    "Pius XII" to Triple("Pío XII", "Pius XII", "Pio XII"),
    "Pius XI" to Triple("Pío XI", "Pius XI", "Pio XI"),
    "Benedict XIII" to Triple("Benedicto XIII", "Benedict XIII", "Bento XIII")
)

/** Joined with no-break spaces so «Pablo VI» never splits across lines. */
internal fun popeName(pope: String, language: AppLanguage): String =
    (popeNames[pope.trim()]?.let { pick(language, it.first, it.second, it.third) } ?: pope.trim()).replace(' ', '\u00A0')

/** «Canonización: papa León XIV, 2025» — the same wording for one saint or a group of martyrs. */
internal fun canonizationLine(c: WorldCanonization, language: AppLanguage): String =
    pick(language, "Canonización: papa ", "Canonization: Pope ", "Canonização: papa ") + popeName(c.pope, language) + ", " + c.year

/** «Venezuela · 26 de octubre», the subtitle of a world saint in lists and search. */
internal fun worldSaintSubtitle(saint: WorldSaint, language: AppLanguage): String =
    listOf(saint.country.get(language).trim(), saintDateLabel(saint.month, saint.day, language))
        .filter { it.isNotEmpty() }.joinToString(" · ")

private fun pick(language: AppLanguage, es: String, en: String, pt: String) = when (language) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}
