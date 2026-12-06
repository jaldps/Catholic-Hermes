package com.example

import com.example.ui.screens.catechismReferenceLinks
import com.example.ui.screens.withoutCatechismUrls
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CatechismReferenceLinksTest {
    private val url = "https://www.vatican.va/archive/catechism_sp/p4s1c3_sp.html"

    @Test fun officialUrlLineBecomesTheReferenceLink() {
        val (text, links) = catechismReferenceLinks("Cita.\n CEC 2697\n$url\n\nSúplica")
        assertEquals("Cita.\n CEC 2697\n\nSúplica", text)
        assertEquals(listOf("CEC 2697" to url), links)
    }

    @Test fun narrationDoesNotReadTheUrl() {
        assertFalse(withoutCatechismUrls("A\n CCC 2697\n$url\n").contains("http"))
    }

    @Test fun otherUrlsAreLeftAlone() {
        val other = "A\nhttps://example.com/x\n"
        assertEquals(other to emptyList<Pair<String, String>>(), catechismReferenceLinks(other))
    }
}
