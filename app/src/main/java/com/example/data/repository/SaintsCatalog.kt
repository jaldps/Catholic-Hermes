package com.example.data.repository

import com.example.data.diagnostics.LogEvent
import com.example.data.diagnostics.AppLog
import android.content.Context
import android.content.res.AssetManager
import android.util.Log
import com.example.data.models.LocalizedList
import com.example.data.models.LocalizedText
import com.example.data.models.SaintProfile
import com.example.data.models.SaintQuote
import com.example.data.models.WorldCanonization
import com.example.data.models.WorldRegion
import com.example.data.models.WorldSaint
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.InputStream

internal data class RawLTList(val es: List<String>? = null, val en: List<String>? = null, val pt: List<String>? = null)
internal data class RawSaintQuote(val text: RawLT? = null, val source: String? = null)
internal data class RawSaint(
    val key: String? = null, val month: Int? = null, val day: Int? = null,
    val bio: RawLT? = null, val patronages: RawLTList? = null,
    val quote: RawSaintQuote? = null, val sources: List<String>? = null
)

internal data class RawDay(val month: Int? = null, val day: Int? = null)
internal data class RawCanonization(val year: Int? = null, val pope: String? = null, val source: String? = null)
internal data class RawWorldSaint(
    val key: String? = null, val name: RawLT? = null, val region: String? = null, val country: RawLT? = null,
    val month: Int? = null, val day: Int? = null, val alsoOn: List<RawDay?>? = null,
    val observance: RawLT? = null, val canonized: RawCanonization? = null,
    val bio: RawLT? = null, val patronages: RawLTList? = null,
    val quote: RawSaintQuote? = null, val sources: List<String>? = null, val general: String? = null
)

internal val SaintsFiles = listOf("saints-q1.json", "saints-q2.json", "saints-q3.json", "saints-q4.json")

/** Saints celebrated in a country or region; a file not yet delivered is simply absent. */
internal val SaintsWorldFiles = listOf("saints-world-americas.json", "saints-world-asia-africa-oceania.json")

/** Loads optional saint profiles from the `saints` asset folder. Missing or malformed files are ignored. */
class SaintsCatalog(private val open: (String) -> InputStream) {
    companion object {
        @Volatile private var assets: AssetManager? = null
        /** Test hook: replaces [default] while set. */
        @Volatile internal var override: SaintsCatalog? = null
        fun install(context: Context) { assets = context.applicationContext.assets }
        private val bundled by lazy {
            SaintsCatalog { file ->
                assets?.open("saints/$file")
                    ?: SaintsCatalog::class.java.classLoader!!.getResourceAsStream(file)
                    ?: error("Saints asset unavailable")
            }
        }
        val default: SaintsCatalog get() = override ?: bundled
    }

    private val adapter = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build().adapter<List<RawSaint>>(
        Types.newParameterizedType(List::class.java, RawSaint::class.java)
    )

    private val worldAdapter = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build().adapter<List<RawWorldSaint>>(
        Types.newParameterizedType(List::class.java, RawWorldSaint::class.java)
    )

    private fun RawLT?.lt() = LocalizedText(this?.es.orEmpty(), this?.en.orEmpty(), this?.pt.orEmpty())
    private fun List<String>?.clean() = orEmpty().filter { it.isNotBlank() }

    private fun read(name: String): List<RawSaint>? = readWith(name) { adapter.fromJson(it) }

    private fun <T> readWith(name: String, parse: (String) -> T?): T? = try {
        open(name).bufferedReader().use { parse(it.readText()) }
    } catch (e: Exception) {
        AppLog.failure(LogEvent.SAINT_CATALOG,e)
        if (e !is java.io.FileNotFoundException && e.message?.contains("unavailable") != true)
            runCatching { Log.w("SaintsCatalog", "Ignoring $name: ${e.message}") }
        null
    }

    val byKey: Map<String, SaintProfile> by lazy {
        val out = LinkedHashMap<String, SaintProfile>()
        for (f in SaintsFiles) read(f)?.forEach { e ->
            val key = e?.key?.takeIf { it.isNotBlank() } ?: return@forEach
            out[key] = profile(key, e.month, e.day, e.bio, e.patronages, e.quote, e.sources)
        }
        out
    }

    private fun profile(key: String, month: Int?, day: Int?, bio: RawLT?, patronages: RawLTList?, rawQuote: RawSaintQuote?, sources: List<String>?): SaintProfile {
        val quote = rawQuote?.takeIf { !it.source.isNullOrBlank() && it.text.lt().let { t -> t.es.isNotBlank() || t.en.isNotBlank() || t.pt.isNotBlank() } }
            ?.let { SaintQuote(it.text.lt(), it.source!!.trim()) }
        return SaintProfile(
            key, month ?: 0, day ?: 0, bio.lt(),
            LocalizedList(patronages?.es.clean(), patronages?.en.clean(), patronages?.pt.clean()),
            quote, sources.clean()
        )
    }

    /**
     * Saints of the world (`saints-world-*.json`), in calendar order. They never enter [byKey],
     * which feeds the saint of the day from the General Roman Calendar. An entry without a key,
     * a name or a valid date is skipped; a key already used is kept once.
     */
    val world: List<WorldSaint> by lazy {
        val seen = HashSet<String>(byKey.keys)
        val out = ArrayList<WorldSaint>()
        for (f in SaintsWorldFiles) readWith(f) { worldAdapter.fromJson(it) }?.forEach { e ->
            val key = e?.key?.trim()?.takeIf { it.isNotEmpty() } ?: return@forEach
            val name = e.name.lt().takeIf { it.es.isNotBlank() || it.en.isNotBlank() || it.pt.isNotBlank() } ?: return@forEach
            val month = e.month ?: return@forEach
            val day = e.day ?: return@forEach
            if (month !in 1..12 || day !in 1..31 || !seen.add(key)) return@forEach
            val canonized = e.canonized?.takeIf { it.year != null && !it.pope.isNullOrBlank() }
                ?.let { WorldCanonization(it.year!!, it.pope!!.trim(), it.source?.trim()?.takeIf { s -> s.startsWith("https://") }) }
            val alsoOn = e.alsoOn.orEmpty().mapNotNull { d ->
                val m = d?.month; val dd = d?.day
                if (m != null && dd != null && m in 1..12 && dd in 1..31 && (m != month || dd != day)) m to dd else null
            }.distinct()
            out += WorldSaint(
                key, name, WorldRegion.fromId(e.region), e.country.lt(), month, day, e.observance.lt(), canonized,
                profile(key, month, day, e.bio, e.patronages, e.quote, e.sources), alsoOn,
                generalKey = e.general?.trim()?.takeIf { it.isNotEmpty() }
            )
        }
        out.sortedWith(compareBy({ it.month }, { it.day }, { it.key }))
    }

    /** Saints of the world kept on this day of the year, on their main date or on one of their other dates. */
    fun worldOn(month: Int, day: Int): List<WorldSaint> =
        world.filter { (it.month == month && it.day == day) || (month to day) in it.alsoOn }

    /**
     * C02: «También hoy» lists a saint of the world only when the day the calendar resolved celebrates or admits the
     * General Roman Calendar celebration the page corresponds to ([WorldSaint.generalKey]). A local or proper date
     * alone never promotes a page; the page stays available in Santos and in search.
     */
    fun alsoToday(celebrationIds: Set<String>): List<WorldSaint> =
        world.filter { w -> w.generalKey != null && w.generalKey in celebrationIds }

    fun worldByKey(key: String?): WorldSaint? = key?.let { k -> world.firstOrNull { it.key == k } }
}
