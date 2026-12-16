package com.example.data.repository

import android.content.Context
import android.content.res.AssetManager
import com.example.data.diagnostics.AppLog
import com.example.data.diagnostics.LogEvent
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.liturgy.LiturgicalDayInfo
import com.example.data.liturgy.LiturgicalSeason
import com.example.data.models.LocalizedText
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.InputStream

/** The five groups of the "¿Por qué quieres rezar?" page, in display order. */
enum class OccasionGroup { NEED, JESUS, MARIAN, SAINT, SEASON }

/**
 * One reason to pray (a need, a feast of Our Lord, a Marian title, a saint or a
 * season) and the prayers that fit it, best first.
 */
data class PrayerOccasion(
    val key: String,
    val group: OccasionGroup,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val icon: String,
    /** Fixed feasts as (month, day). */
    val feasts: List<Pair<Int, Int>> = emptyList(),
    /** Movable celebrations, by [LiturgicalDayInfo.lectionaryKey]. */
    val celebrations: List<String> = emptyList(),
    val seasons: List<LiturgicalSeason> = emptyList(),
    val prayerIds: List<String> = emptyList()
)

/** An occasion that matters today or within the next few days. */
data class OccasionHighlight(val occasion: PrayerOccasion, val daysAway: Int, val date: CalendarDate)

internal data class RawOccasion(
    val key: String? = null, val group: String? = null, val title: RawLT? = null, val subtitle: RawLT? = null,
    val icon: String? = null, val feasts: List<String>? = null, val celebrations: List<String>? = null,
    val seasons: List<String>? = null, val prayers: List<String>? = null
)
internal data class RawOccasionsFile(val version: Int? = null, val occasions: List<RawOccasion>? = null)

internal const val PrayerOccasionsFile = "occasions.json"

/**
 * Loads `prayers/occasions.json`. A missing or malformed file yields no occasions,
 * so the page simply does not appear.
 */
class PrayerOccasionsCatalog(private val open: (String) -> InputStream) {
    companion object {
        /** Feasts this many days ahead are shown as coming up. */
        const val LookaheadDays = 7

        @Volatile private var assets: AssetManager? = null
        fun install(context: Context) { assets = context.applicationContext.assets }
        val default by lazy {
            PrayerOccasionsCatalog { file ->
                assets?.open("prayers/$file")
                    ?: PrayerOccasionsCatalog::class.java.classLoader!!.getResourceAsStream(file)
                    ?: error("Prayer asset unavailable")
            }
        }
    }

    private val adapter = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        .adapter(RawOccasionsFile::class.java)

    private fun RawLT?.lt() = LocalizedText(this?.es.orEmpty(), this?.en.orEmpty(), this?.pt.orEmpty())

    val occasions: List<PrayerOccasion> by lazy {
        val raw = try {
            open(PrayerOccasionsFile).bufferedReader().use { adapter.fromJson(it.readText()) }
        } catch (e: Exception) {
            AppLog.failure(LogEvent.PRAYER_CATALOG, e)
            null
        }
        raw?.occasions.orEmpty().mapNotNull { o ->
            val key = o.key?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val group = OccasionGroup.entries.firstOrNull { it.name.equals(o.group, ignoreCase = true) }
                ?: return@mapNotNull null
            PrayerOccasion(
                key = key,
                group = group,
                title = o.title.lt(),
                subtitle = o.subtitle.lt(),
                icon = o.icon.orEmpty(),
                feasts = o.feasts.orEmpty().mapNotNull { f ->
                    val parts = f.split("-")
                    val m = parts.getOrNull(0)?.toIntOrNull()
                    val d = parts.getOrNull(1)?.toIntOrNull()
                    if (parts.size == 2 && m != null && d != null && m in 1..12 && d in 1..31) m to d else null
                },
                celebrations = o.celebrations.orEmpty(),
                seasons = o.seasons.orEmpty().mapNotNull { s -> LiturgicalSeason.entries.firstOrNull { it.name == s } },
                prayerIds = o.prayers.orEmpty().distinct()
            )
        }.distinctBy { it.key }
    }

    fun byKey(key: String): PrayerOccasion? = occasions.firstOrNull { it.key == key }

    /** Keys of every occasion that lists [prayerId]: the prayer's occasion tags. */
    fun occasionsFor(prayerId: String): List<PrayerOccasion> = occasions.filter { prayerId in it.prayerIds }

    /**
     * Occasions to suggest on [today]: the current season first, then fixed feasts
     * and movable celebrations from today up to [lookahead] days ahead, nearest first.
     */
    fun highlights(
        today: CalendarDate,
        lookahead: Int = LookaheadDays,
        dayInfo: (CalendarDate) -> LiturgicalDayInfo = { LiturgicalCalendar.dayInfo(it) }
    ): List<OccasionHighlight> {
        val out = LinkedHashMap<String, OccasionHighlight>()
        val season = dayInfo(today).season
        occasions.filter { season in it.seasons }.forEach { out[it.key] = OccasionHighlight(it, 0, today) }
        for (d in 0..lookahead) {
            val date = today.plusDays(d)
            val key = dayInfo(date).lectionaryKey
            occasions.filter { o ->
                (date.month to date.day) in o.feasts || key in o.celebrations
            }.forEach { o -> out.putIfAbsent(o.key, OccasionHighlight(o, d, date)) }
        }
        return out.values.sortedWith(compareBy<OccasionHighlight> { it.daysAway }
            .thenBy { if (it.occasion.group == OccasionGroup.SEASON) 0 else 1 })
    }
}
