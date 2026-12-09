package com.example.data.location

import com.example.data.models.AppLanguage
import com.example.data.network.awaitText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.Normalizer
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

enum class ParishSource { EMBER, OSM }
enum class ParishServiceKind { MASS, CONFESSION, ADORATION }
enum class ParishAvailability { USUAL_TODAY, OTHER_CELEBRATION, UNCONFIRMED }

data class DirectoryService(
    val kind: ParishServiceKind,
    val start: LocalTime,
    val end: LocalTime?,
    val rule: String,
    val exceptions: String = "",
    val additions: String = "",
    val wordCelebration: String = "",
    val note: String = "",
    val language: String = ""
) {
    /**
     * Only interpret unambiguous daily/weekly patterns without date exceptions.
     * Unknown recurrence rules must never be advertised as today's Mass.
     */
    fun occursOn(date: LocalDate): Boolean? {
        if (exceptions.isNotBlank() || additions.isNotBlank()) return null
        val parts = rule.removePrefix("RRULE:").split(';').map { it.split('=', limit = 2) }
        if (parts.any { it.size != 2 }) return null
        val fields = parts.associate { it[0] to it[1] }
        if (fields.size != parts.size || fields.keys.any { it !in setOf("FREQ", "BYDAY", "INTERVAL", "WKST") }) return null
        if (fields["INTERVAL"]?.let { it != "1" } == true) return null
        val days = listOf("MO", "TU", "WE", "TH", "FR", "SA", "SU")
        if (fields["WKST"]?.let { it !in days } == true) return null
        val byDay = fields["BYDAY"]?.split(',')
        if (byDay?.any { it !in days } == true) return null
        return when (fields["FREQ"]) {
            "DAILY" -> byDay == null || days[date.dayOfWeek.value - 1] in byDay
            "WEEKLY" -> byDay?.contains(days[date.dayOfWeek.value - 1])
            else -> null
        }
    }
}

data class DirectoryParish(
    val id: String,
    val name: String,
    val address: String,
    val city: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val phone: String = "",
    val website: String = "",
    val source: ParishSource,
    val sourceUrl: String,
    val timezone: String = "",
    val lastVerified: String = "",
    val services: List<DirectoryService> = emptyList(),
    val massTimes: String = "",
    val confessionTimes: String = "",
    val adorationTimes: String = "",
    val generalServices: String = "",
    val seasonalTimes: String = "",
    val note: String = ""
) {
    fun localDate(now: Instant): LocalDate? = runCatching {
        now.atZone(ZoneId.of(timezone)).toLocalDate()
    }.getOrNull()

    fun today(kind: ParishServiceKind, now: Instant): List<DirectoryService> {
        val date = localDate(now) ?: return emptyList()
        return services.filter { it.kind == kind && it.occursOn(date) == true }.sortedBy { it.start }
    }

    fun availability(kind: ParishServiceKind, now: Instant): ParishAvailability {
        val times = today(kind, now)
        return when {
            times.any { it.wordCelebration.isBlank() } -> ParishAvailability.USUAL_TODAY
            times.isNotEmpty() -> ParishAvailability.OTHER_CELEBRATION
            else -> ParishAvailability.UNCONFIRMED
        }
    }

    fun publishedTimes(kind: ParishServiceKind): String = when (kind) {
        ParishServiceKind.MASS -> massTimes
        ParishServiceKind.CONFESSION -> confessionTimes
        ParishServiceKind.ADORATION -> adorationTimes
    }
}

sealed interface CityLookupResult {
    data class Success(val cities: List<GeocodedPlace>) : CityLookupResult
    data object Empty : CityLookupResult
    data object Failure : CityLookupResult
}

/**
 * A user-initiated city search (the same GeoNames/Open-Meteo service as the clock
 * widget), then Ember's documented public Catholic directory. OSM is the wider
 * geographic fallback; it does not promise complete Mass schedules.
 */
class ParishDirectory(
    private val client: OkHttpClient = ParishFinder.defaultClient(),
    private val osm: ParishFinder = ParishFinder(client)
) {
    private val cityCache = linkedMapOf<String, Pair<Long, CityLookupResult.Success>>()
    private val parishCache = linkedMapOf<String, Pair<Long, ParishLookupResult.Success>>()

    suspend fun searchCities(query: String, language: AppLanguage): CityLookupResult {
        val parts = query.split(',').map(String::trim).filter(String::isNotEmpty)
        val name = parts.firstOrNull()?.takeIf { it.length >= 2 } ?: return CityLookupResult.Empty
        val key = "${language.code}:${normalize(query)}"
        cached(cityCache, key, 60 * 60_000L)?.let { return it }
        val qualifiers = parts.drop(1)
        val countryCode = qualifiers.lastOrNull()?.let { qualifier ->
            Locale.getISOCountries().singleOrNull { code ->
                normalize(qualifier) == normalize(code) ||
                    (qualifiers.size > 1 && normalize(qualifier) in countryNames(code))
            }
        }
        val baseUrl = "https://geocoding-api.open-meteo.com/v1/search".toHttpUrl().newBuilder()
            .addQueryParameter("name", name)
            .addQueryParameter("language", language.code)
            .addQueryParameter("count", if (qualifiers.isEmpty()) "20" else "100")
            .build()
        val url = if (countryCode == null) baseUrl else baseUrl.newBuilder()
            .addQueryParameter("countryCode", countryCode).build()
        val body = fetch(url.toString()) ?: return CityLookupResult.Failure
        var result = parseCities(body, qualifiers)
        // A qualifier can be both a country and a region (e.g. Georgia).
        if (countryCode != null && result == CityLookupResult.Empty) {
            result = fetch(baseUrl.toString())?.let { parseCities(it, qualifiers) } ?: CityLookupResult.Failure
        }
        if (result is CityLookupResult.Success) store(cityCache, key, result)
        return result
    }

    /** Preserve the official local directory shipped in 2.6.6 as a separate source. */
    internal suspend fun officialCanoas(place: GeocodedPlace, now: Instant): List<ParishVisit> {
        val nearby = place.approximate &&
            kotlin.math.abs(place.latitude - Canoas.latitude) <= 0.026 &&
            kotlin.math.abs(place.longitude - Canoas.longitude) <= 0.030
        if (!place.isCanoas() && !nearby) return emptyList()
        return withTimeoutOrNull(8_000L) {
            try {
                val html = client.awaitText(canoasDirectoryRequest(), 512 * 1024)
                    ?: return@withTimeoutOrNull emptyList()
                parseCanoasDirectory(html, now.atZone(ZoneId.of("America/Sao_Paulo")).dayOfWeek)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
        }.orEmpty()
    }

    suspend fun find(place: GeocodedPlace, radiusKm: Int = 10, osmOnly: Boolean = false): ParishLookupResult {
        if (place.latitude !in -90.0..90.0 || place.longitude !in -180.0..180.0 || radiusKm !in 1..25)
            return ParishLookupResult.Failure("invalid location")
        val key = "${place.latitude}:${place.longitude}:$radiusKm:$osmOnly"
        cached(parishCache, key, 5 * 60_000L)?.let { return it }
        val primary = if (osmOnly) null else ember(place, radiusKm)
        if (primary is ParishLookupResult.Success) {
            store(parishCache, key, primary)
            return primary
        }
        val osmKey = "${place.latitude}:${place.longitude}:$radiusKm:true"
        val result = cached(parishCache, osmKey, 5 * 60_000L)
            ?: osm.findNearby(place.latitude, place.longitude, radiusKm)
        if (result is ParishLookupResult.Success) store(parishCache, osmKey, result)
        // If Ember is unavailable, an empty OSM answer does not establish that
        // the Catholic directory also has no results.
        return if (result is ParishLookupResult.Empty && primary is ParishLookupResult.Failure)
            primary else result
    }

    private suspend fun ember(place: GeocodedPlace, radiusKm: Int): ParishLookupResult {
        val url = "https://ember-mass-times.dpgu.workers.dev/churches/near".toHttpUrl().newBuilder()
            .addQueryParameter("lat", place.latitude.toString())
            .addQueryParameter("lng", place.longitude.toString())
            .addQueryParameter("radiusKm", radiusKm.toString())
            .addQueryParameter("limit", "60")
            .build()
        val body = fetch(url.toString()) ?: return ParishLookupResult.Failure("Ember unavailable")
        return parseEmber(body, radiusKm)
    }

    private suspend fun fetch(url: String): String? = withTimeoutOrNull(15_000L) {
        try {
            client.awaitText(Request.Builder().url(url)
                .header("User-Agent", "Catholic1 (Catholic companion app; github.com/jaldps/Catholic-Hermes)")
                .build())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun <T> cached(cache: MutableMap<String, Pair<Long, T>>, key: String, ttl: Long): T? =
        synchronized(cache) {
            cache[key]?.takeIf { System.currentTimeMillis() - it.first in 0 until ttl }?.second
        }

    private fun <T> store(cache: MutableMap<String, Pair<Long, T>>, key: String, value: T) {
        synchronized(cache) {
            cache[key] = System.currentTimeMillis() to value
            while (cache.size > 20) cache.remove(cache.keys.first())
        }
    }

    companion object {
        private fun normalize(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).trim()

        private fun countryNames(code: String): Set<String> = listOf("en", "es", "pt").map {
            normalize(Locale("", code).getDisplayCountry(Locale.forLanguageTag(it)))
        }.filter(String::isNotBlank).toSet()

        internal fun parseCities(body: String, qualifiers: List<String> = emptyList()): CityLookupResult = try {
            val json = JSONObject(body)
            if (json.optBoolean("error")) CityLookupResult.Failure
            else {
                val array = json.optJSONArray("results")
                val cities = (0 until (array?.length() ?: 0)).mapNotNull { i ->
                    val row = array?.optJSONObject(i) ?: return@mapNotNull null
                    val name = row.text("name")
                    val lat = row.optDouble("latitude")
                    val lon = row.optDouble("longitude")
                    if (name.isBlank() || lat !in -90.0..90.0 || lon !in -180.0..180.0) return@mapNotNull null
                    val region = row.text("admin1")
                    val country = row.text("country")
                    val code = row.text("country_code")
                    val location = listOf(name, region, country).filter(String::isNotBlank).distinct().joinToString(", ")
                    val candidates = listOf(name, region, row.text("admin2"), country, code).map(::normalize) + countryNames(code)
                    if (qualifiers.any { qualifier -> candidates.none { it == normalize(qualifier) } }) return@mapNotNull null
                    GeocodedPlace(location, lat, lon)
                }.distinct()
                if (cities.isEmpty()) CityLookupResult.Empty else CityLookupResult.Success(cities)
            }
        } catch (_: Exception) {
            CityLookupResult.Failure
        }

        internal fun parseEmber(body: String, radiusKm: Int): ParishLookupResult = try {
            val array = JSONObject(body).getJSONArray("churches")
            val rows = (0 until array.length()).mapNotNull { index ->
                val row = array.optJSONObject(index) ?: return@mapNotNull null
                val id = row.text("id")
                val name = row.text("name")
                val lat = row.optDouble("lat")
                val lon = row.optDouble("lng")
                val distance = row.optDouble("distanceKm")
                val sourceUrl = row.text("url").takeIf { it.startsWith("https://ember.dpgu.me/") }
                    ?: return@mapNotNull null
                if (id.isBlank() || name.isBlank() || lat !in -90.0..90.0 || lon !in -180.0..180.0 ||
                    !distance.isFinite() || distance !in 0.0..radiusKm.toDouble() || row.text("status") in setOf("closed", "temporarily_closed")) return@mapNotNull null
                val serviceArray = row.optJSONArray("services")
                val services = (0 until (serviceArray?.length() ?: 0)).mapNotNull service@{ i ->
                    val s = serviceArray?.optJSONObject(i) ?: return@service null
                    val kind = when (s.text("kind")) {
                        "mass" -> ParishServiceKind.MASS
                        "confession" -> ParishServiceKind.CONFESSION
                        "adoration" -> ParishServiceKind.ADORATION
                        else -> return@service null
                    }
                    val start = runCatching { LocalTime.parse(s.text("startTime")) }.getOrNull() ?: return@service null
                    val end = runCatching { LocalTime.parse(s.text("endTime")) }.getOrNull()
                    DirectoryService(kind, start, end, s.text("rrule"), s.text("exdate"), s.text("rdate"),
                        s.text("heldAsWordCelebration"), listOf(s.text("note"), s.text("locationNote"))
                            .filter(String::isNotBlank).joinToString(" · "), s.text("language"))
                }
                fun texts(kind: String): String {
                    val values = row.optJSONArray("texts")
                    return (0 until (values?.length() ?: 0)).mapNotNull {
                        values?.optJSONObject(it)?.takeIf { t -> t.text("kind") == kind }?.text("rawText")
                    }.filter(String::isNotBlank).distinct().joinToString("\n")
                }
                val links = row.optJSONArray("links")
                val website = (0 until (links?.length() ?: 0)).mapNotNull {
                    links?.optJSONObject(it)?.takeIf { l -> l.text("kind") == "website" }?.text("url")
                }.firstOrNull().orEmpty()
                DirectoryParish(id = "ember_$id", name = name, address = row.text("address"), city = row.text("city"),
                    region = row.text("region"), country = row.text("country"), latitude = lat, longitude = lon,
                    distanceKm = distance, phone = row.text("phoneE164"), website = website,
                    source = ParishSource.EMBER, sourceUrl = sourceUrl, timezone = row.text("timezone"),
                    lastVerified = row.text("lastVerifiedAt"), services = services, massTimes = texts("mass_times"),
                    confessionTimes = texts("confession"), adorationTimes = texts("adoration"),
                    seasonalTimes = texts("seasonal_mass_times"), note = row.text("note"))
            }.distinctBy { it.id }.sortedBy { it.distanceKm }
            if (rows.isEmpty()) ParishLookupResult.Empty(radiusKm) else ParishLookupResult.Success(rows)
        } catch (_: Exception) {
            ParishLookupResult.Failure("malformed Ember response")
        }
    }
}

/** JSONObject.optString may stringify a JSON null, which is not a real value. */
internal fun JSONObject.text(key: String): String = if (isNull(key)) "" else optString(key).trim()
