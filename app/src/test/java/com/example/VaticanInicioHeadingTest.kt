// Regression test from the critic audit of 2.7.2 (docs/review/catholic1-2.7.2): failed on 2.7.2 and 2.7.4; passes with the fix.
package com.example

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.models.AppLanguage
import com.example.data.news.VaticanGospelFetcher
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** MISA-02: «Início da …» / «Comienzo de la …» open a reading like «Início do livro…» does (placeholder bodies). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class VaticanInicioHeadingTest {
    @Test fun portugueseFeminineOpeningKeepsTheFirstReading() {
        val html = "<p>Início da Segunda Carta de São Paulo a Timóteo</p>\n<p>1,1-3.6-12</p>\n<p>Corpo A.</p>" +
            "<p>Proclamação do Evangelho de Jesus Cristo segundo Marcos</p>\n<p>12,18-27</p>\n<p>Corpo B.</p>"
        val sections = VaticanGospelFetcher.sectionsFrom(html, AppLanguage.PT)
        assertEquals(2, sections.size)
        assertEquals("1,1-3.6-12", sections[0].citation)
        assertEquals("Corpo A.", sections[0].text)
    }

    @Test fun spanishFeminineOpeningIsAHeading() {
        val html = "<p>Comienzo de la carta del apóstol Santiago</p>\n<p>1, 1-11</p>\n<p>Cuerpo A.</p>" +
            "<p>Lectura del santo evangelio según san Marcos</p>\n<p>Marcos 8, 11-13</p>\n<p>Cuerpo B.</p>"
        val sections = VaticanGospelFetcher.sectionsFrom(html, AppLanguage.ES)
        assertEquals(2, sections.size)
        assertEquals("Cuerpo A.", sections[0].text)
    }

    @Test fun portugueseProphecyOpeningIsAHeading() {
        val html = "<p>Início da Profecia de Isaías</p>\n<p>7,10-14</p>\n<p>Corpo A.</p>" +
            "<p>Proclamação do Evangelho de Jesus Cristo segundo Lucas</p>\n<p>1,26-38</p>\n<p>Corpo B.</p>"
        val sections = VaticanGospelFetcher.sectionsFrom(html, AppLanguage.PT)
        assertEquals(2, sections.size)
        assertEquals("Corpo A.", sections[0].text)
    }

    @Test fun theBookOpeningStillWorks() {
        val html = "<p>Comienzo del libro del Génesis</p>\n<p>Génesis 1, 1-19</p>\n<p>Cuerpo A.</p>" +
            "<p>Lectura del santo evangelio según san Marcos</p>\n<p>Marcos 6, 53-56</p>\n<p>Cuerpo B.</p>"
        assertEquals(2, VaticanGospelFetcher.sectionsFrom(html, AppLanguage.ES).size)
    }
}
