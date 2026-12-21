package com.example

import com.example.data.liturgy.worldSaintSubtitle
import com.example.data.models.AppLanguage
import com.example.data.models.WorldRegion
import com.example.data.repository.SaintsCatalog
import com.example.ui.screens.canonizationLine
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.io.FileNotFoundException

/** Two saints of the world in different regions; a third has an unknown region, a fourth a broken date. */
internal const val WORLD_SAINTS_FIXTURE = """[
 {"key":"w_pedro_calungsod","name":{"es":"Pedro Calungsod","en":"Pedro Calungsod","pt":"Pedro Calungsod"},
  "region":"asia","country":{"es":"Filipinas y Guam","en":"Philippines and Guam","pt":"Filipinas e Guam"},
  "month":4,"day":2,
  "observance":{"es":"Memoria el 2 de abril · no es memoria universal","en":"Memorial on 2 April · not a universal memorial","pt":"Memória a 2 de abril · não é memória universal"},
  "canonized":{"year":2012,"pope":"Benedict XVI","source":"https://www.vatican.va/content/benedict-xvi/en/homilies/2012/documents/hf_ben-xvi_hom_20121021_canonizzazioni.html"},
  "bio":{"es":"Catequista laico.","en":"Lay catechist.","pt":"Catequista leigo."},
  "patronages":{"es":[],"en":[],"pt":[]},"quote":null,"sources":["https://www.causesanti.va/"]},
 {"key":"w_jose_gregorio_hernandez","name":{"es":"José Gregorio Hernández","en":"José Gregorio Hernández","pt":"José Gregório Hernández"},
  "region":"americas","country":{"es":"Venezuela","en":"Venezuela","pt":"Venezuela"},
  "month":10,"day":26,"alsoOn":[{"month":10,"day":27},{"month":10,"day":26},{"month":13,"day":1}],
  "observance":{"es":"Celebración en Venezuela · no es memoria universal","en":"Kept in Venezuela · not a universal memorial","pt":"Celebração na Venezuela · não é memória universal"},
  "canonized":{"year":2025,"pope":"Leo XIV","source":"http://insecure.example/"},
  "bio":{"es":"Médico.","en":"Physician.","pt":"Médico."},
  "patronages":{"es":[],"en":[],"pt":[]},"quote":null,"sources":[]},
 {"key":"w_somewhere","name":{"es":"Alguien","en":"Someone","pt":"Alguém"},"region":"antarctica",
  "country":{"es":"","en":"","pt":""},"month":4,"day":2,"observance":null,"canonized":null,
  "bio":{"es":"","en":"","pt":""},"patronages":null,"quote":null,"sources":null},
 {"key":"w_bad_date","name":{"es":"Fecha rota","en":"Broken date","pt":"Data quebrada"},"region":"asia","month":13,"day":1},
 {"key":"francis_de_sales_bishop","name":{"es":"Repetido","en":"Repeated","pt":"Repetido"},"region":"europe","month":1,"day":24}
]"""

internal fun worldFixtureCatalog(world: String = WORLD_SAINTS_FIXTURE) = SaintsCatalog { name ->
    when (name) {
        "saints-q1.json" -> SAINTS_FIXTURE.byteInputStream()
        "saints-world-asia-africa-oceania.json" -> world.byteInputStream()
        else -> throw FileNotFoundException(name)
    }
}

class SaintsWorldCatalogTest {
    @Test fun webSourcesAreNamedBySiteAndNumberedWhenRepeated() {
        val labels = com.example.ui.screens.sourceLabels(listOf(
            "https://www.vatican.va/content/a.html", "Martirologio Romano (2004)", "https://www.vatican.va/content/b.html", "https://www.causesanti.va/it/x.html"
        ))
        assertEquals(listOf("vatican.va (1)", "Martirologio Romano (2004)", "vatican.va (2)", "causesanti.va"), labels.map { it.first })
        assertEquals(listOf("https://www.vatican.va/content/a.html", null, "https://www.vatican.va/content/b.html", "https://www.causesanti.va/it/x.html"), labels.map { it.second })
    }

    @Test fun worldSaintsStayOutOfTheGeneralCalendar() {
        val c = worldFixtureCatalog()
        assertEquals(setOf("francis_de_sales_bishop", "agatha_of_sicily_virgin"), c.byKey.keys)
        // Calendar order; the broken date and the key already used by the General Roman Calendar are skipped.
        assertEquals(listOf("w_pedro_calungsod", "w_somewhere", "w_jose_gregorio_hernandez"), c.world.map { it.key })
        val pedro = c.world.first()
        assertEquals(WorldRegion.ASIA, pedro.region)
        assertEquals("Lay catechist.", pedro.profile.bio.en)
        assertEquals(2012, pedro.canonized?.year)
        // An unknown region is kept under «Otras»; no canonization data, no line.
        assertEquals(WorldRegion.OTHER, c.world[1].region)
        assertNull(c.world[1].canonized)
        // Only https sources become links.
        assertNull(c.world[2].canonized?.source)
        assertEquals(listOf("w_pedro_calungsod", "w_somewhere"), c.worldOn(4, 2).map { it.key })
        assertTrue(c.worldOn(4, 3).isEmpty())
        // Another date lists the same page once; its main date and impossible dates are dropped.
        assertEquals(listOf(10 to 27), c.world[2].alsoOn)
        assertEquals(listOf("w_jose_gregorio_hernandez"), c.worldOn(10, 27).map { it.key })
        assertEquals(listOf("w_jose_gregorio_hernandez"), c.worldOn(10, 26).map { it.key })
    }

    @Test fun missingOrMalformedWorldFilesLeaveTheCatalogWorking() {
        val none = saintsFixtureCatalog()
        assertTrue(none.world.isEmpty())
        assertEquals(2, none.byKey.size)
        val broken = worldFixtureCatalog("not json")
        assertTrue(broken.world.isEmpty())
        assertEquals(2, broken.byKey.size)
    }

    @Test fun bundledFilesLoadWithoutRepeatingCalendarKeys() {
        val dir = listOf(File("src/main/assets/saints"), File("app/src/main/assets/saints")).first { it.isDirectory }
        val c = SaintsCatalog { name -> File(dir, name).takeIf { it.isFile }?.inputStream() ?: throw FileNotFoundException(name) }
        val keyPattern = Regex("\"key\"\\s*:\\s*\"([^\"]+)\"")
        val expected = dir.listFiles { f -> f.name.startsWith("saints-world-") && f.name.endsWith(".json") }!!
            .flatMap { f -> keyPattern.findAll(f.readText()).map { it.groupValues[1] }.toList() }
        assertTrue("at least one world file is bundled", expected.isNotEmpty())
        assertEquals(expected.toSet(), c.world.map { it.key }.toSet())
        assertEquals(expected.size, c.world.size)
        assertTrue(c.byKey.size > 200)
        assertTrue(c.world.none { it.key in c.byKey })
        assertTrue(c.world.all { it.name.es.isNotBlank() && it.name.en.isNotBlank() && it.name.pt.isNotBlank() })
        assertTrue(c.world.none { it.region == WorldRegion.OTHER })
        // Jose's decision: Narcisa is listed on 8 December (Roman Martyrology) and 9 December (Nobol), once each day.
        for (d in listOf(8, 9)) assertEquals(1, c.worldOn(12, d).count { it.key == "w_narcisa_de_jesus_martillo" })
        assertEquals(1, c.world.count { it.key == "w_narcisa_de_jesus_martillo" })
    }

    @Test fun canonizationAndSubtitleReadInEachLanguage() {
        val w = worldFixtureCatalog().world.first { it.key == "w_jose_gregorio_hernandez" }
        assertEquals("Canonización: papa León\u00A0XIV, 2025", canonizationLine(w.canonized!!, AppLanguage.ES))
        assertEquals("Canonization: Pope Leo\u00A0XIV, 2025", canonizationLine(w.canonized!!, AppLanguage.EN))
        assertEquals("Canonização: papa Leão\u00A0XIV, 2025", canonizationLine(w.canonized!!, AppLanguage.PT))
        // C02: no local feast date outside the page itself.
        assertEquals("Venezuela", worldSaintSubtitle(w, AppLanguage.ES))
        assertEquals("Venezuela", worldSaintSubtitle(w, AppLanguage.EN))
    }
}
