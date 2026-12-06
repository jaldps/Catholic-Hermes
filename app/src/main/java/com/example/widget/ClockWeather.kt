package com.example.widget

import android.content.Context
import com.example.data.models.AppLanguage
import com.example.data.network.awaitText
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.round

internal data class ClockCity(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double
) {
    fun encode(): String = JSONObject()
        .put("name", name).put("region", region)
        .put("latitude", latitude).put("longitude", longitude).toString()

    companion object {
        fun parse(value: JSONObject): ClockCity? {
            val name = value.optString("name").trim()
            val lat = value.optDouble("latitude")
            val lon = value.optDouble("longitude")
            if (name.isEmpty() || lat !in -90.0..90.0 || lon !in -180.0..180.0) return null
            val region = listOf(value.optString("admin1"), value.optString("country"))
                .filter { it.isNotBlank() && it != name }.distinct().joinToString(", ")
                .ifBlank { value.optString("region") }
            return ClockCity(name, region, lat, lon)
        }
    }
}

internal data class ClockConditions(val celsius: Double, val code: Int, val measuredAt: Long) {
    fun isRecent(now: Long): Boolean = now - measuredAt in (-30 * 60_000L)..(3 * 60 * 60_000L)

    fun encode(): String = JSONObject()
        .put("temperature_2m", celsius).put("weather_code", code)
        .put("time", measuredAt / 1000).toString()

    companion object {
        fun parse(value: JSONObject): ClockConditions? {
            val temperature = value.optDouble("temperature_2m")
            val time = value.optLong("time")
            if (!temperature.isFinite() || time <= 0L) return null
            return ClockConditions(temperature, value.optInt("weather_code", -1), time * 1000L)
        }
    }
}

/** Fetches weather for the saved city. The widget never requests a device location in the background. */
internal class ClockWeather(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("clock_widget_weather", Context.MODE_PRIVATE)

    fun city(id: Int): ClockCity? = readObject("city_$id")?.let(ClockCity::parse)

    fun conditions(id: Int): ClockConditions? = readObject("conditions_$id")
        ?.let(ClockConditions::parse)?.takeIf { it.isRecent(System.currentTimeMillis()) }

    fun hasTransparentBackground(id: Int): Boolean = prefs.getBoolean("transparent_$id", false)

    fun saveConfiguration(id: Int, city: ClockCity?, transparent: Boolean) = synchronized(storageLock) {
        val edit = prefs.edit().putBoolean("transparent_$id", transparent)
        if (this.city(id) != city) {
            edit.putString("city_$id", city?.encode()).remove("conditions_$id").remove("attempt_$id")
        }
        edit.apply()
    }

    fun removeConfiguration(id: Int) = synchronized(storageLock) {
        prefs.edit().remove("city_$id").remove("conditions_$id").remove("attempt_$id")
            .remove("transparent_$id").apply()
    }

    /** A single explicit query from the configuration screen. Null represents a failed fetch. */
    suspend fun search(query: String, language: AppLanguage): List<ClockCity>? {
        val url = "https://geocoding-api.open-meteo.com/v1/search".toHttpUrl().newBuilder()
            .addQueryParameter("name", query.trim())
            .addQueryParameter("language", language.code)
            .addQueryParameter("count", "6")
            .build()
        val response = fetch(url.toString()) ?: return null
        val results = response.optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).mapNotNull { index ->
            results.optJSONObject(index)?.let(ClockCity::parse)
        }.distinct()
    }

    /** Uses the saved coordinates for a city. Debounces concurrent launcher refreshes per widget. */
    suspend fun refresh(id: Int, city: ClockCity): ClockConditions? {
        val now = System.currentTimeMillis()
        synchronized(storageLock) {
            val recentAttempt = now - prefs.getLong("attempt_$id", 0L) in 0 until REFRESH_MS
            if (this.city(id) != city || recentAttempt) return null
            prefs.edit().putLong("attempt_$id", now).apply()
        }
        val url = "https://api.open-meteo.com/v1/forecast".toHttpUrl().newBuilder()
            .addQueryParameter("latitude", (round(city.latitude * 100) / 100).toString())
            .addQueryParameter("longitude", (round(city.longitude * 100) / 100).toString())
            .addQueryParameter("current", "temperature_2m,weather_code")
            .addQueryParameter("timeformat", "unixtime")
            .build()
        val reading = fetch(url.toString())?.optJSONObject("current")?.let(ClockConditions::parse)
            ?.takeIf { it.isRecent(System.currentTimeMillis()) } ?: return null
        synchronized(storageLock) {
            if (this.city(id) != city) return null
            prefs.edit().putString("conditions_$id", reading.encode()).apply()
        }
        return reading
    }

    private fun readObject(key: String): JSONObject? =
        prefs.getString(key, null)?.let(::parseObject)

    private suspend fun fetch(url: String): JSONObject? {
        val text = client.awaitText(Request.Builder().url(url).build(), maxBytes = 32 * 1024) ?: return null
        return parseObject(text)
    }

    companion object {
        private const val REFRESH_MS = 60 * 60_000L
        private val storageLock = Any()
        private val client = OkHttpClient.Builder().callTimeout(4, TimeUnit.SECONDS).build()

        private fun parseObject(text: String): JSONObject? = runCatching { JSONObject(text) }.getOrNull()
    }
}
