package com.example.widget

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.example.data.location.DeviceLocationProvider
import com.example.data.models.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.round

/** Resolves just one approximate city while the widget settings are open. */
internal suspend fun detectClockCity(context: Context, language: AppLanguage): ClockCity? {
    if (!Geocoder.isPresent()) return null
    val fix = DeviceLocationProvider(context).currentApproximateLocation() ?: return null
    val latitude = round(fix.latitude * 100) / 100
    val longitude = round(fix.longitude * 100) / 100
    val geocoder = Geocoder(context, Locale.forLanguageTag(language.code))
    val addresses = withTimeoutOrNull(6_000) {
        geocoder.findNearbyAddresses(latitude, longitude)
    }.orEmpty()
    val address = addresses.firstOrNull { !it.locality.isNullOrBlank() } ?: return null
    val city = address.locality.trim()
    val region = listOfNotNull(address.adminArea, address.countryName)
        .filter { it.isNotBlank() && it != city }.distinct().joinToString(", ")
    return ClockCity(city, region, latitude, longitude)
}

@Suppress("DEPRECATION")
private suspend fun Geocoder.findNearbyAddresses(latitude: Double, longitude: Double): List<Address>? = try {
    if (Build.VERSION.SDK_INT >= 33) {
        suspendCancellableCoroutine { continuation ->
            getFromLocation(latitude, longitude, 3, object : Geocoder.GeocodeListener {
                override fun onGeocode(addresses: MutableList<Address>) = continuation.resume(addresses)
                override fun onError(errorMessage: String?) = continuation.resume(null)
            })
        }
    } else {
        runInterruptible(Dispatchers.IO) { getFromLocation(latitude, longitude, 3) }
    }
} catch (_: IOException) {
    null
} catch (_: IllegalArgumentException) {
    null
} catch (_: SecurityException) {
    null
}
