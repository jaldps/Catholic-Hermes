package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.location.CityLookupResult
import com.example.data.location.DirectoryService
import com.example.data.location.GeocodedPlace
import com.example.data.location.ParishDirectory
import com.example.data.location.ParishAvailability
import com.example.data.location.ParishLookupResult
import com.example.data.location.ParishServiceKind
import com.example.data.location.ParishSource
import com.example.data.models.AppLanguage
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.atomic.AtomicInteger

/** Synthetic API fixtures, not claims about a real parish's current schedule. */
internal object ParishDirectoryFixture {
    val cities = """
        {"results":[
          {"name":"Canoas","admin1":"Rio Grande do Sul","country":"Brasil","country_code":"BR","latitude":-29.92,"longitude":-51.18},
          {"name":"Canoas","admin1":"Puntarenas","country":"Costa Rica","country_code":"CR","latitude":8.53,"longitude":-82.84}
        ]}
    """.trimIndent()
    val ember = """
        {"churches":[
          {"id":"fixture-one","name":"Parroquia de prueba","address":"Calle de prueba 1","city":"Canoas","region":"RS",
           "country":"Brasil","lat":-29.92,"lng":-51.18,"timezone":"America/Sao_Paulo","distanceKm":0.2,
           "phoneE164":"+550000000000","lastVerifiedAt":"2026-11-30","url":"https://ember.dpgu.me/fixture-one/",
           "services":[
              {"kind":"mass","rrule":"FREQ=WEEKLY;BYDAY=WE","startTime":"18:30"},
              {"kind":"mass","rrule":"FREQ=WEEKLY;BYDAY=TH","startTime":"07:00"},
              {"kind":"mass","rrule":"FREQ=DAILY","startTime":"09:00","heldAsWordCelebration":"always"},
              {"kind":"mass","rrule":"FREQ=DAILY","startTime":"10:00","exdate":"20261209"},
              {"kind":"confession","rrule":"FREQ=WEEKLY;BYDAY=WE","startTime":"15:00","endTime":"16:00"}
           ],
           "texts":[{"kind":"mass_times","rawText":"Quarta: 18:30"}],
           "links":[{"kind":"website","url":"https://example.org/"}]},
          {"id":"closed","name":"Closed","lat":-29.92,"lng":-51.18,"distanceKm":1,
           "status":"temporarily_closed","url":"https://ember.dpgu.me/closed/"}
        ]}
    """.trimIndent()
    val osm = """
        {"elements":[{"type":"node","id":7,"lat":-29.92,"lon":-51.18,
           "tags":{"name":"Igreja de prova OSM","denomination":"catholic","mass_times":"Su 10:00"}}]}
    """.trimIndent()

    fun client(responseForHost: (String) -> String?) = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val text = responseForHost(chain.request().url.host)
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(if (text == null) 503 else 200).message("fixture")
                .body((text ?: "").toResponseBody()).build()
        }.build()
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ParishDirectoryTest {
    @Test fun homonymousCitiesRequireChoiceAndCountryCanDisambiguate() {
        val matches = ParishDirectory.parseCities(ParishDirectoryFixture.cities) as CityLookupResult.Success
        assertEquals(2, matches.cities.size)
        assertTrue(matches.cities[0].displayName.contains("Rio Grande do Sul"))
        val brazil = ParishDirectory.parseCities(ParishDirectoryFixture.cities, listOf("BR")) as CityLookupResult.Success
        assertEquals(1, brazil.cities.size)
        assertEquals(-29.92, brazil.cities.single().latitude, 0.001)
        assertEquals(CityLookupResult.Empty, ParishDirectory.parseCities(ParishDirectoryFixture.cities, listOf("Japan")))
        val english = ParishDirectory.parseCities(ParishDirectoryFixture.cities, listOf("Brazil")) as CityLookupResult.Success
        assertEquals(brazil.cities, english.cities)
    }

    @Test fun todayUsesChurchTimezoneNotDeviceDateAndDoesNotCountWordCelebrationAsMass() {
        val result = ParishDirectory.parseEmber(ParishDirectoryFixture.ember, 10) as ParishLookupResult.Success
        val church = result.parishes.single()
        val now = Instant.parse("2026-12-10T01:00:00Z") // still Wednesday in Brazil
        assertEquals(LocalDate.parse("2026-12-09"), church.localDate(now))
        val times = church.today(ParishServiceKind.MASS, now)
        assertEquals(listOf(LocalTime.parse("09:00"), LocalTime.parse("18:30")), times.map { it.start })
        assertEquals("always", times.first().wordCelebration)
        assertEquals("", times.last().wordCelebration)
        assertEquals(ParishAvailability.USUAL_TODAY, church.availability(ParishServiceKind.MASS, now))
        assertEquals(ParishAvailability.OTHER_CELEBRATION, church.copy(services = listOf(times.first())).availability(ParishServiceKind.MASS, now))
        assertEquals(ParishAvailability.UNCONFIRMED, church.copy(timezone = "invalid").availability(ParishServiceKind.MASS, now))
        assertEquals(LocalTime.parse("15:00"), church.today(ParishServiceKind.CONFESSION, now).single().start)
        assertEquals("2026-11-30", church.lastVerified)
        assertEquals("https://ember.dpgu.me/fixture-one/", church.sourceUrl)
        assertEquals("Quarta: 18:30", church.massTimes)
    }

    @Test fun unsupportedRulesAndExceptionsCannotBecomeATodayClaim() {
        val service = DirectoryService(ParishServiceKind.MASS, LocalTime.NOON, null, "FREQ=WEEKLY;BYDAY=WE")
        val date = LocalDate.parse("2026-12-09")
        assertEquals(true, service.occursOn(date))
        assertEquals(false, service.occursOn(date.plusDays(1)))
        assertNull(service.copy(rule = "FREQ=MONTHLY;BYDAY=1WE").occursOn(date))
        assertNull(service.copy(rule = "FREQ=WEEKLY;BYDAY=WE;INTERVAL=2").occursOn(date))
        assertNull(service.copy(rule = "FREQ=WEEKLY").occursOn(date))
        assertNull(service.copy(exceptions = "20261209").occursOn(date))
        assertNull(service.copy(additions = "20261210").occursOn(date))
    }

    @Test fun primaryScheduleDirectoryAndCityCacheAvoidExtraCalls() = runBlocking {
        val calls = AtomicInteger()
        val client = ParishDirectoryFixture.client { host ->
            calls.incrementAndGet()
            when (host) {
                "geocoding-api.open-meteo.com" -> ParishDirectoryFixture.cities
                "ember-mass-times.dpgu.workers.dev" -> ParishDirectoryFixture.ember
                else -> error("unexpected OSM fallback")
            }
        }
        val directory = ParishDirectory(client)
        repeat(2) {
            val cities = directory.searchCities("Canoas, BR", AppLanguage.PT) as CityLookupResult.Success
            val results = directory.find(cities.cities.single()) as ParishLookupResult.Success
            assertEquals(ParishSource.EMBER, results.parishes.single().source)
        }
        assertEquals(2, calls.get())
    }

    @Test fun failedScheduleDirectoryFallsBackToMapData() = runBlocking {
        val client = ParishDirectoryFixture.client { host ->
            if (host == "ember-mass-times.dpgu.workers.dev") null else ParishDirectoryFixture.osm
        }
        val result = ParishDirectory(client).find(GeocodedPlace("Canoas", -29.92, -51.18)) as ParishLookupResult.Success
        assertEquals(ParishSource.OSM, result.parishes.single().source)
        assertEquals("Su 10:00", result.parishes.single().massTimes)
        assertTrue(result.parishes.single().today(ParishServiceKind.MASS, Instant.now()).isEmpty())
    }

    @Test fun malformedAndEmptyResponsesAreNotTheSame() {
        assertTrue(ParishDirectory.parseEmber("{}", 10) is ParishLookupResult.Failure)
        assertTrue(ParishDirectory.parseEmber("""{"churches":[]}""", 10) is ParishLookupResult.Empty)
        assertEquals(CityLookupResult.Failure, ParishDirectory.parseCities("""{"error":true}"""))
    }
}
