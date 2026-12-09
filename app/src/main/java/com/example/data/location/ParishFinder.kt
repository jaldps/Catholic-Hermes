package com.example.data.location

import com.example.data.network.awaitText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

internal const val ParishUserAgent = "Catholic1-Android (https://github.com/jaldps/Catholic-Hermes)"

/** A place name resolved to coordinates. */
data class GeocodedPlace(
    val displayName: String,
    val latitude: Double,
    val longitude: Double,
    val approximate: Boolean = false
)

sealed interface ParishLookupResult {
    data class Success(val parishes: List<DirectoryParish>) : ParishLookupResult
    data class Empty(val searchedRadiusKm: Int) : ParishLookupResult
    data class Failure(val reason: String) : ParishLookupResult
}

/**
 * Finds Catholic churches near a coordinate from OpenStreetMap.
 *
 * Overpass is the fallback to the Catholic schedule directory.
 * Community-run endpoints: bounded, explicitly requested lookups only.
 */
class ParishFinder(
    private val client: OkHttpClient = defaultClient()
) {

    companion object {
        private const val USER_AGENT = ParishUserAgent

        // Several mirrors run the same API; a busy one answers 429 or drops the
        // connection, so the next is tried in turn.
        private val OVERPASS_ENDPOINTS = listOf(
            "https://overpass-api.de/api/interpreter",
            "https://overpass.private.coffee/api/interpreter"
        )
        // Explicitly Catholic denominations only; do not infer from a church name.
        private val CATHOLIC_DENOMINATIONS = setOf("catholic", "roman_catholic", "latin_catholic",
            "eastern_catholic", "greek_catholic", "ukrainian_greek_catholic", "maronite",
            "melkite", "syro_malabar", "syro_malankara", "chaldean", "coptic_catholic",
            "armenian_catholic", "syriac_catholic")

        /** Seconds before the whole lookup gives up, mirrors tried and all. */
        private const val OVERALL_TIMEOUT_MS = 20_000L

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            // Overpass mirrors are community-run and frequently slow. A long
            // per-request timeout multiplied by three mirrors left the search
            // spinning for minutes with no way out, so each attempt is kept
            // short and the whole lookup is bounded by OVERALL_TIMEOUT_MS.
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .callTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Catholic churches within [radiusKm] of a point, nearest first.
     *
     * Query explicit Catholic denomination tags on nodes, ways and relations.
     * Missing denomination is not enough to advertise a Catholic parish.
     */
    suspend fun findNearby(
        latitude: Double,
        longitude: Double,
        radiusKm: Int = 10
    ): ParishLookupResult = withContext(Dispatchers.IO) {
        withTimeoutOrNull(OVERALL_TIMEOUT_MS) { lookup(latitude, longitude, radiusKm) }
            ?: ParishLookupResult.Failure("timed out")
    }

    private suspend fun lookup(
        latitude: Double,
        longitude: Double,
        radiusKm: Int
    ): ParishLookupResult {
        if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0 || radiusKm !in 1..25)
            return ParishLookupResult.Failure("invalid location")
        val radiusMeters = radiusKm * 1000
        val denominations = CATHOLIC_DENOMINATIONS.joinToString("|")
        val query = """
            [out:json][timeout:20];
            nwr["amenity"="place_of_worship"]["denomination"~"^($denominations)$"](around:$radiusMeters,$latitude,$longitude);
            out center 120;
        """.trimIndent()

        // All mirrors are asked at once and the first usable answer wins. Asked
        // one after another, a single slow mirror held the screen on its
        // spinner for most of a minute.
        return coroutineScope {
            val attempts = OVERPASS_ENDPOINTS.map { endpoint ->
                async { askMirror(endpoint, query, latitude, longitude, radiusKm) }
            }.toMutableList()
            var lastFailure: ParishLookupResult = ParishLookupResult.Failure("unreachable")
            var empty: ParishLookupResult.Empty? = null
            while (attempts.isNotEmpty()) {
                val (finished, outcome) = select {
                    attempts.forEach { attempt -> attempt.onAwait { attempt to it } }
                }
                attempts.remove(finished)
                when (outcome) {
                    is ParishLookupResult.Success -> {
                        attempts.forEach { it.cancel() }
                        return@coroutineScope outcome
                    }
                    is ParishLookupResult.Empty -> empty = outcome
                    is ParishLookupResult.Failure -> lastFailure = outcome
                }
            }
            empty ?: lastFailure
        }
    }

    private suspend fun askMirror(
        endpoint: String,
        query: String,
        latitude: Double,
        longitude: Double,
        radiusKm: Int
    ): ParishLookupResult {
        val request = Request.Builder()
            .url(endpoint)
            .header("User-Agent", USER_AGENT)
            .post(FormBody.Builder().add("data", query).build())
            .build()
        val body = client.awaitText(request) ?: return ParishLookupResult.Failure("network or HTTP error")
        val parsed = runCatching { parseOverpass(body, latitude, longitude).filter { it.distanceKm <= radiusKm } }.getOrNull()
            ?: return ParishLookupResult.Failure("malformed response")
        return if (parsed.isEmpty()) ParishLookupResult.Empty(radiusKm)
        else ParishLookupResult.Success(parsed)
    }

    internal fun parseOverpass(
        body: String,
        fromLat: Double,
        fromLon: Double
    ): List<DirectoryParish> {
        val response = JSONObject(body)
        require(response.text("remark").isBlank()) { "incomplete Overpass response" }
        val elements = response.getJSONArray("elements")
        val results = mutableListOf<DirectoryParish>()

        for (i in 0 until elements.length()) {
            val element = elements.optJSONObject(i) ?: continue
            val tags = element.optJSONObject("tags") ?: continue

            val denomination = tags.text("denomination").lowercase()
            if (denomination !in CATHOLIC_DENOMINATIONS ||
                tags.text("religion").let { it.isNotBlank() && it != "christian" }) continue

            val lat = element.optDouble("lat").takeIf { !it.isNaN() }
                ?: element.optJSONObject("center")?.optDouble("lat")?.takeIf { !it.isNaN() }
                ?: continue
            val lon = element.optDouble("lon").takeIf { !it.isNaN() }
                ?: element.optJSONObject("center")?.optDouble("lon")?.takeIf { !it.isNaN() }
                ?: continue

            if (lat !in -90.0..90.0 || lon !in -180.0..180.0) continue
            val name = tags.text("name").ifBlank { continue }
            val type = element.text("type")
            val id = element.optLong("id")
            if (type !in setOf("node", "way", "relation") || id <= 0L) continue
            val distanceKm = haversineKm(fromLat, fromLon, lat, lon)

            results += DirectoryParish(
                id = "osm_${type}_$id",
                name = name,
                address = buildAddress(tags),
                country = tags.text("addr:country"),
                region = tags.text("addr:state"),
                city = tags.text("addr:city"),
                latitude = lat,
                longitude = lon,
                distanceKm = distanceKm,
                // service_times is worship in general, not Sunday Mass.
                massTimes = tags.text("mass_times"),
                generalServices = tags.text("service_times"),
                confessionTimes = tags.text("confession_times"),
                adorationTimes = tags.text("adoration_times"),
                phone = tags.text("phone").ifBlank { tags.text("contact:phone") },
                website = tags.text("website").ifBlank { tags.text("contact:website") },
                source = ParishSource.OSM,
                sourceUrl = "https://www.openstreetmap.org/$type/$id"
            )
        }
        return results.distinctBy { it.id }.sortedBy { it.distanceKm }
    }

    private fun buildAddress(tags: JSONObject): String {
        val street = tags.text("addr:street")
        val number = tags.text("addr:housenumber")
        val city = tags.text("addr:city")
        val postcode = tags.text("addr:postcode")
        return listOf(
            listOf(street, number).filter { it.isNotBlank() }.joinToString(" "),
            listOf(postcode, city).filter { it.isNotBlank() }.joinToString(" ")
        ).filter { it.isNotBlank() }.joinToString(", ")
    }

    /** Great-circle distance in kilometres. */
    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * earthRadiusKm * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }
}
