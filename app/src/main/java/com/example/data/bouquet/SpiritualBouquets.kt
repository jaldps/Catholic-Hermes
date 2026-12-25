package com.example.data.bouquet

import com.example.data.models.LocalizedText
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/** What can be offered. Feminine and masculine names agree inside each phrase, so none is built from pieces. */
enum class GiftKind(val chip: LocalizedText, val one: LocalizedText, val many: LocalizedText) {
    MASS(LocalizedText("Misa", "Mass", "Missa"), LocalizedText("Una Misa", "A Mass", "Uma Missa"), LocalizedText("%d Misas", "%d Masses", "%d Missas")),
    COMMUNION(LocalizedText("Comunión", "Communion", "Comunhão"), LocalizedText("Una comunión", "A Communion", "Uma comunhão"), LocalizedText("%d comuniones", "%d Communions", "%d comunhões")),
    ROSARY(LocalizedText("Rosario", "Rosary", "Rosário"), LocalizedText("Un Rosario", "A Rosary", "Um Rosário"), LocalizedText("%d Rosarios", "%d Rosaries", "%d Rosários")),
    CHAPLET(LocalizedText("Coronilla", "Divine Mercy Chaplet", "Terço da Misericórdia"), LocalizedText("Una Coronilla de la Misericordia", "A Divine Mercy Chaplet", "Um Terço da Misericórdia"),
        LocalizedText("%d Coronillas de la Misericordia", "%d Divine Mercy Chaplets", "%d Terços da Misericórdia")),
    ADORATION(LocalizedText("Visita al Santísimo", "Visit to the Blessed Sacrament", "Visita ao Santíssimo"), LocalizedText("Una visita al Santísimo", "A visit to the Blessed Sacrament", "Uma visita ao Santíssimo"),
        LocalizedText("%d visitas al Santísimo", "%d visits to the Blessed Sacrament", "%d visitas ao Santíssimo")),
    SACRIFICE(LocalizedText("Sacrificio", "Sacrifice", "Sacrifício"), LocalizedText("Un sacrificio", "A sacrifice", "Um sacrifício"), LocalizedText("%d sacrificios", "%d sacrifices", "%d sacrifícios")),
    CHARITY(LocalizedText("Obra de caridad", "Act of charity", "Obra de caridade"), LocalizedText("Una obra de caridad", "An act of charity", "Uma obra de caridade"),
        LocalizedText("%d obras de caridad", "%d acts of charity", "%d obras de caridade")),
    /** The person's own words. */
    OTHER(LocalizedText("Otra", "Other", "Outra"), LocalizedText("", "", ""), LocalizedText("", "", ""))
}

/** One offering: promised, and done once [offeredOn] (epoch day) is set. */
data class BouquetGift(val id: String, val kind: String, val count: Int = 1, val text: String = "", val offeredOn: Long? = null) {
    val gift: GiftKind get() = GiftKind.entries.firstOrNull { it.name == kind } ?: GiftKind.OTHER
}

data class SpiritualBouquet(
    val id: String, val person: String, val occasion: String = "", val from: String = "",
    val createdAt: Long = 0L, val updatedAt: Long = 0L, val gifts: List<BouquetGift> = emptyList()
) {
    val offered: Int get() = gifts.count { it.offeredOn != null }
}

/** One settings key per bouquet, so the settings copy carries them and older versions ignore them. */
object BouquetCodec {
    const val PREFIX = "bouquet_"
    const val MAX_GIFTS = 40
    const val MAX_TEXT = 80
    private val adapter = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build().adapter(SpiritualBouquet::class.java)
    private val ID = Regex("[a-z0-9-]{1,40}")

    fun key(id: String): String = PREFIX + id.also { require(ID.matches(it)) }
    fun encode(bouquet: SpiritualBouquet): String = adapter.toJson(bouquet)

    fun decode(key: String, raw: String?): SpiritualBouquet? = runCatching { raw?.let(adapter::fromJson) }.getOrNull()?.takeIf { b ->
        ID.matches(b.id) && key == PREFIX + b.id && b.person.isNotBlank() &&
            listOf(b.person, b.occasion, b.from).all { it.length <= MAX_TEXT } && b.gifts.size <= MAX_GIFTS &&
            b.gifts.map { it.id }.toSet().size == b.gifts.size &&
            b.gifts.all { it.count in 1..99 && it.text.length <= MAX_TEXT && it.id.isNotBlank() }
    }

    /** Two copies of one bouquet: the newer words, every offering of both, and nothing already offered is undone. */
    fun merge(key: String, local: String, incoming: String): String {
        val a = decode(key, local) ?: return incoming
        val b = decode(key, incoming) ?: return local
        val (newer, older) = if (b.updatedAt > a.updatedAt) b to a else a to b
        val past = older.gifts.associateBy { it.id }
        val gifts = newer.gifts.map { g ->
            g.copy(offeredOn = listOfNotNull(g.offeredOn, past[g.id]?.offeredOn).minOrNull())
        } + older.gifts.filter { o -> newer.gifts.none { it.id == o.id } }
        return encode(newer.copy(gifts = gifts.take(MAX_GIFTS)))
    }
}
