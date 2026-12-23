// Regression test from the critic audit of 2.7.2 (docs/review/catholic1-2.7.2, PRIV-01).
package com.example

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/** The distributed APK comes from the debug build type through tools/hermes-preview.gradle: it must stay non-debuggable. */
class PreviewBuildNotDebuggableTest {
    @Test fun previewDebugBuildTypeIsNotDebuggable() {
        val script = listOf(File("../tools/hermes-preview.gradle"), File("tools/hermes-preview.gradle")).first { it.exists() }.readText()
        val block = script.substringAfter("buildTypes.named('debug')").substringBefore("\n        }")
        assertTrue(block, Regex("""\bdebuggable\s*=?\s*false\b""").containsMatchIn(block))
    }
}
