package com.example

import com.example.data.diagnostics.CatechismStyleFailure
import com.example.ui.screens.applyCatechismStyleResult
import org.junit.Assert.*
import org.junit.Test

class CatechismStyleResultTest {
    @Test fun failureRetainsNightFallbackAndLogsReason() {
        var dark = false
        val failures = mutableListOf<CatechismStyleFailure>()
        assertFalse(applyCatechismStyleResult("""{"ok":false,"reason":"NO_PARAGRAPHS"}""", true,
            { dark = it }, { failures.add(it) }))
        assertTrue(dark)
        assertEquals(listOf(CatechismStyleFailure.NO_PARAGRAPHS), failures)
    }

    @Test fun successTurnsOffAutomaticDarkening() {
        var dark = true
        assertTrue(applyCatechismStyleResult("""{"ok":true}""", true,
            { dark = it }, { fail("Unexpected warning") }))
        assertFalse(dark)
    }

    @Test fun webViewStringEncodedJsonIsDecodedAsWell() {
        var dark = true
        assertTrue(applyCatechismStyleResult("\"{\\\"ok\\\":true}\"", true,
            { dark = it }, { fail("Unexpected warning") }))
        assertFalse(dark)
        val failures = mutableListOf<CatechismStyleFailure>()
        assertFalse(applyCatechismStyleResult("\"{\\\"ok\\\":false,\\\"reason\\\":\\\"SELECTOR_EMPTY\\\"}\"", true,
            { dark = it }, { failures.add(it) }))
        assertTrue(dark)
        assertEquals(listOf(CatechismStyleFailure.SELECTOR_EMPTY), failures)
    }

    @Test fun malformedOrUnknownResultUsesOnlyFixedFailureCode() {
        for (raw in listOf(null, "null", "not json", """{"ok":false,"reason":"untrusted text"}""")) {
            var dark = true
            val failures = mutableListOf<CatechismStyleFailure>()
            assertFalse(applyCatechismStyleResult(raw, false, { dark = it }, { failures.add(it) }))
            assertFalse(dark)
            assertEquals(listOf(CatechismStyleFailure.SCRIPT_ERROR), failures)
        }
    }

    @Test fun pageCannotReportNativeTimeout() {
        for (raw in listOf(
            """{"ok":false,"reason":"TIMEOUT"}""",
            "\"{\\\"ok\\\":false,\\\"reason\\\":\\\"TIMEOUT\\\"}\""
        )) {
            for (night in listOf(false, true)) {
                var dark = !night
                val failures = mutableListOf<CatechismStyleFailure>()
                assertFalse(applyCatechismStyleResult(raw, night, { dark = it }, { failures.add(it) }))
                assertEquals(night, dark)
                assertEquals(listOf(CatechismStyleFailure.SCRIPT_ERROR), failures)
            }
        }
    }
}
