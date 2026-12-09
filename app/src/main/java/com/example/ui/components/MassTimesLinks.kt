package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.location.GeocodedPlace

internal const val MassTimesHome = "https://masstimes.org/"

internal fun massTimesMapUrl(place: GeocodedPlace? = null): String =
    Uri.parse(MassTimesHome).buildUpon().appendPath("map").apply {
        if (place != null) {
            appendQueryParameter("lat", place.latitude.toString())
            appendQueryParameter("lng", place.longitude.toString())
            appendQueryParameter("SearchQueryTerm", place.displayName)
        }
    }.build().toString()

internal fun massTimesNearestFirst(url: String): String =
    Uri.parse(url).buildUpon().appendQueryParameter("sortDistance", "true").build().toString()

/** MassTimes links the address in a parish's details to a Google Maps search. Open it as a route. */
internal fun massTimesParishDirections(source: String?, link: Uri): Uri? {
    val origin = source?.let(Uri::parse) ?: return null
    if (origin.host != "masstimes.org" || origin.path?.trimEnd('/') != "/map" ||
        WebNavigationPolicy.destination(source) != WebNavigationPolicy.Destination.EMBEDDED ||
        WebNavigationPolicy.destination(link.toString()) != WebNavigationPolicy.Destination.EMBEDDED
    ) return null

    val address = when {
        link.host == "www.google.com" && link.path?.trimEnd('/') == "/maps/search" ->
            link.getQueryParameter("query")
        link.host == "maps.google.com" && link.path?.trimEnd('/') == "/maps" ->
            link.getQueryParameter("q")
        else -> null
    }?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    return Uri.parse("https://www.google.com/maps/dir/").buildUpon()
        .appendQueryParameter("api", "1")
        .appendQueryParameter("destination", address)
        .build()
}

internal fun openMassTimesParishDirections(context: Context, source: String?, link: Uri): Boolean {
    val route = massTimesParishDirections(source, link) ?: return false
    val browser = Intent(Intent.ACTION_VIEW, route)
    return listOf(Intent(browser).setPackage("com.google.android.apps.maps"), browser).any { intent ->
        runCatching { context.startActivity(intent) }.isSuccess
    }
}
