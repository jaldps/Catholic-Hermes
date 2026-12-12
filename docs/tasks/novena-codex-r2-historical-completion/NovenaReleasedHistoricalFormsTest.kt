package com.example

import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.novenaCountBlocks
import com.example.ui.screens.novenaNarrationText
import org.junit.Assert.*
import org.junit.Test

/**
 * Acceptance template for Chaty's selected editions. Keep only the accepted
 * rows in [selected] when adding this class to the app's test source set.
 */
class NovenaReleasedHistoricalFormsTest {
    private val catalog = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
    private val selected = mapOf(
        "novena-a-san-gabriel-arcangel" to listOf("bendito arcángel Gabriel", "blessed archangel Gabriel", "bendito arcanjo Gabriel"),
        "novena-a-san-judas-tadeo" to listOf("eterno objeto de la bondad", "eternal object of God", "objeto eterno da bondade"),
        "novena-a-santa-liduvina" to listOf("Tu gracia me basta", "Your grace is enough", "Vossa graça me basta"),
        "novena-a-santa-margarita-de-castello" to listOf("bienaventurada Margarita", "Blessed Margaret", "bem-aventurada Margarida"),
        "novena-a-santa-teresita-del-nino-jesus" to listOf("prisión del sagrario", "prison of the tabernacle", "prisão do sacrário"),
        "novena-al-inmaculado-corazon-de-maria" to listOf("delicia de la Trinidad", "delight of the ever-adorable Trinity", "alegria da Trindade")
    )

    @Test fun historicalFormsKeepNineDaysAndReadEachWitnessExactlyOnce() {
        for ((id, anchors) in selected) {
            val n = catalog.preload(id)
            assertEquals((1..9).toList(), n.days.map { it.dayNumber })
            for (lang in AppLanguage.entries) {
                val anchor = anchors[lang.ordinal]
                val bodies = n.days.map { day ->
                    assertTrue(day.requiresEditorialContext(lang))
                    assertNotNull(day.editorialSourceFor(lang))
                    val body = day.prayer.get(lang)
                    assertEquals(body, day.meditation.get(lang))
                    assertEquals(1, Regex(Regex.escape(anchor)).findAll(body).count())
                    val parts = body.split(Regex("\\n\\s*\\n")).map(String::trim)
                    assertTrue(novenaCountBlocks(id, lang, parts).isEmpty())
                    assertEquals(body, novenaNarrationText(id, lang, body))
                    body
                }
                assertEquals(1, bodies.distinct().size)
            }
        }
    }
}
