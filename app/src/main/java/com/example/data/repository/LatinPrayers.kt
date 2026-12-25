package com.example.data.repository

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.InputStream

/** The Latin of one prayer, divided where the prayer itself divides. [source] says where it was copied from (tools/latin/build.py). */
internal data class LatinPrayer(val id: String, val latin: String, val response: String? = null, val source: String) {
    /** The whole text, for a prayer the app shows undivided. */
    val whole: String get() = listOfNotNull(latin, response).joinToString("\n")
}

/** Latin texts by prayer id. A prayer without one in the sources has no entry, and its screen offers none. */
internal class LatinPrayers(private val open: (String) -> InputStream) {
    private val byId: Map<String, LatinPrayer> by lazy {
        val type = Types.newParameterizedType(List::class.java, LatinPrayer::class.java)
        val adapter = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build().adapter<List<LatinPrayer>>(type)
        runCatching { open(FILE).bufferedReader().use { adapter.fromJson(it.readText()) } }.getOrNull().orEmpty().associateBy { it.id }
    }

    operator fun get(id: String): LatinPrayer? = byId[id]
    val ids: Set<String> get() = byId.keys

    companion object {
        const val FILE = "latin.json"
        val default by lazy { LatinPrayers { PrayerDetailsCatalog.default.stream(it) } }
    }
}
