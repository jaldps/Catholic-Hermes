package com.example

import android.app.Application
import android.net.Uri
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.WebNavigationPolicy
import com.example.ui.components.WebNavigationPolicy.Destination.*
import com.example.ui.components.massTimesMapUrl
import com.example.ui.components.massTimesNearestFirst
import com.example.ui.components.massTimesParishDirections
import com.example.data.location.GeocodedPlace
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WebNavigationPolicyTest {
    @Test fun localAndExecutableSchemesNeverLoadEvenWithAGesture() {
        listOf("file:///private.txt", "content://private/file", "javascript:alert(1)", "data:text/html,test", "intent://test", "http://example.org").forEach {
            assertEquals(it, BLOCKED, WebNavigationPolicy.destination(it, true))
        }
        assertEquals(BLOCKED, WebNavigationPolicy.destination("https://user:password@example.org"))
        assertEquals(EMBEDDED, WebNavigationPolicy.destination("https://www.vatican.va/archive/"))
    }
    @Test fun externalActionsRequireATopLevelUserGesture() {
        for (uri in listOf("tel:+1234", "mailto:parish@example.org", "geo:0,0?q=church")) {
            assertEquals(BLOCKED, WebNavigationPolicy.destination(uri))
            assertEquals(BLOCKED, WebNavigationPolicy.destination(uri, true, false))
            assertEquals(EXTERNAL, WebNavigationPolicy.destination(uri, true, true))
        }
    }
    @Test fun parishMapOpensAtTheSelectedPlaceAndKeepsDistanceSortingSeparate() {
        val location = GeocodedPlace("São Paulo, Brasil", -23.55, -46.63)
        val plain = massTimesMapUrl(location)
        val map = Uri.parse(massTimesNearestFirst(plain))
        assertEquals("masstimes.org", map.host)
        assertEquals("/map", map.path)
        assertEquals("-23.55", map.getQueryParameter("lat"))
        assertEquals("-46.63", map.getQueryParameter("lng"))
        assertEquals("São Paulo, Brasil", map.getQueryParameter("SearchQueryTerm"))
        assertEquals("true", map.getQueryParameter("sortDistance"))
        assertNull(Uri.parse(plain).getQueryParameter("sortDistance"))
    }

    @Test fun parishAddressLinksBecomeGoogleDirectionsOnlyFromTheOfficialMap() {
        val map = "https://masstimes.org/map?lat=40.41&lng=-3.70"
        val address = "Parroquia de Santa Cruz, Calle de Atocha 6, Madrid"
        val link = Uri.parse("https://www.google.com/maps/search/?api=1").buildUpon()
            .appendQueryParameter("query", address).build()
        val route = requireNotNull(massTimesParishDirections(map, link))
        assertEquals("www.google.com", route.host)
        assertEquals("/maps/dir/", route.path)
        assertEquals(address, route.getQueryParameter("destination"))
        assertNull(route.getQueryParameter("origin"))
        assertNull(massTimesParishDirections("https://masstimes.org.example/map", link))
        assertNull(massTimesParishDirections(map, Uri.parse("https://www.google.com.example/maps/search/?query=Madrid")))
        assertNull(massTimesParishDirections(map, Uri.parse("https://www.google.com/maps/search/?query=")))
    }

    @Test fun scriptsAreLimitedToTheSupportedMapOriginAndRevokedAfterNavigation() {
        val view = WebView(ApplicationProvider.getApplicationContext<Application>())
        WebNavigationPolicy.configure(view.settings, "https://www.google.com/maps/search/church")
        assertTrue(view.settings.javaScriptEnabled)
        WebNavigationPolicy.configure(view.settings, "https://masstimes.org/map?lat=40.4168&lng=-3.7038")
        assertTrue(view.settings.javaScriptEnabled)
        assertTrue(view.settings.domStorageEnabled)
        WebNavigationPolicy.configure(view.settings, "https://www.vatican.va/archive/")
        assertFalse(view.settings.javaScriptEnabled)
        assertFalse(view.settings.domStorageEnabled)
        assertFalse(view.settings.allowFileAccess)
        assertFalse(view.settings.allowContentAccess)
        assertEquals(WebSettings.MIXED_CONTENT_NEVER_ALLOW, view.settings.mixedContentMode)
        assertFalse(WebNavigationPolicy.javascriptAllowed("https://maps.google.com.evil.test/maps"))
        assertFalse(WebNavigationPolicy.javascriptAllowed("https://masstimes.org.evil.test/map"))
        view.destroy()
    }
}
