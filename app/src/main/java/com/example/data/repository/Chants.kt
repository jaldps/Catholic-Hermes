package com.example.data.repository

import com.example.data.models.LocalizedText
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.InputStream

/**
 * A syllable with its notes, or a bar when [bar] is set (1 comma, 2 quarter, 3 half, 4 full, 5 double). [glyphs] are
 * (glyph, x, y) and [strokes] (x, y, width, height), in the units of [ChantBook.STEP]; [notes] are (semitones, place on the staff).
 */
data class ChantUnit(
    @Json(name = "t") val text: String = "", @Json(name = "h") val hyphen: Boolean = false, @Json(name = "g") val glyphs: List<FloatArray> = emptyList(),
    @Json(name = "r") val strokes: List<FloatArray> = emptyList(), @Json(name = "n") val notes: List<IntArray> = emptyList(),
    @Json(name = "w") val width: Float = 0f, @Json(name = "b") val bar: Int = 0
)

data class Chant(
    val id: String, val title: String, @Json(name = "when") val season: LocalizedText, val kind: LocalizedText, val mode: Int, val clef: String,
    val stanzas: List<List<ChantUnit>>, val translation: List<LocalizedText>
) {
    /** The words of a stanza, for the voice and for screen readers. */
    fun words(stanza: Int): String = buildString {
        stanzas[stanza].forEach { u -> if (u.bar == 0) { append(u.text); if (!u.hyphen) append(' ') } else if (u.bar >= 2) { trimEnd(); append('\n') } }
    }.lines().joinToString("\n") { it.trim() }.trim()

    val latin: String get() = stanzas.indices.joinToString("\n\n") { words(it) }
}

data class ChantBook(val scale: Float, val names: List<String>, val glyphs: List<String>, val chants: List<Chant>) {
    companion object {
        const val ASSET = "chant/chants.json"
        /** One place up on the staff. The lines are at 1, 3, 5 and 7. */
        const val STEP = 6.25f
        fun read(open: (String) -> InputStream): ChantBook {
            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            return open(ASSET).bufferedReader().use { requireNotNull(moshi.adapter(ChantBook::class.java).fromJson(it.readText())) }
        }
    }
}
