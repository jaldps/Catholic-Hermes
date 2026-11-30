package com.example.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppReleaseParserTest {
    private fun release(tag: String, code: Int?, asset: String = "Catholic1-${tag.removePrefix("v")}.apk", digest: String? = "sha256:" + "a".repeat(64), draft: Boolean = false, host: String = "https://github.com") = """
        {"tag_name":"$tag","draft":$draft,"prerelease":true,"html_url":"https://github.com/jaldps/Catholic-Hermes/releases/tag/$tag",
         "body":"Catholic1 ${tag.removePrefix("v")}${code?.let { " (código $it)" } ?: ""}, compilada.\n- APK SHA-256: `${"b".repeat(64)}` · 10 bytes",
         "assets":[{"name":"$asset","size":111539569,${digest?.let { "\"digest\":\"$it\"," } ?: ""}
           "browser_download_url":"$host/jaldps/Catholic-Hermes/releases/download/$tag/$asset"}]}
    """.trimIndent()

    @Test fun picksNewestUsableRelease() {
        val json = "[" + listOf(
            release("v2.4.2", 57), release("v2.10.0", 60), release("v9.9.9", 99, draft = true),
            release("v3.0.0", 70, asset = "Other.apk"), release("v2.4.1", 56)
        ).joinToString(",") + "]"
        val list = AppReleaseParser.parse(json)
        assertEquals(listOf("2.10.0", "2.4.2", "2.4.1"), list.map { it.versionName })
        assertEquals(60L, list.first().versionCode)
        assertEquals("a".repeat(64), list.first().sha256)
        assertEquals(111539569L, list.first().apkBytes)
    }

    @Test fun fallsBackToChecksumInNotes() {
        val r = AppReleaseParser.parse("[" + release("v2.4.2", 57, digest = null) + "]").single()
        assertEquals("b".repeat(64), r.sha256)
    }

    @Test fun comparesByCodeThenName() {
        val r = AppReleaseParser.parse("[" + release("v2.4.2", 57) + "]").single()
        assertTrue(AppReleaseParser.isNewer(r, 56, "2.4.1"))
        assertFalse(AppReleaseParser.isNewer(r, 57, "2.4.2"))
        val noCode = r.copy(versionCode = null)
        assertTrue(AppReleaseParser.isNewer(noCode, 999, "2.4.1"))
        assertFalse(AppReleaseParser.isNewer(noCode, 1, "2.10"))
    }

    @Test fun rejectsGarbageAndForeignHosts() {
        assertTrue(AppReleaseParser.parse("not json").isEmpty())
        assertTrue(AppReleaseParser.parse("{}").isEmpty())
        assertTrue(AppReleaseParser.parse("[" + release("v2.4.2", 57, host = "http://evil.example") + "]").isEmpty())
    }

    @Test fun edgeCases() {
        assertTrue(AppReleaseParser.parse("[" + release("v2.4.2", 57).replace("111539569", "0") + "]").isEmpty())
        val upper = AppReleaseParser.parse("[" + release("v2.4.2", 57, digest = "sha256:" + "A".repeat(64)) + "]").single()
        assertEquals("a".repeat(64), upper.sha256)
        val badDigest = AppReleaseParser.parse("[" + release("v2.4.2", 57, digest = "md5:xyz") + "]").single()
        assertEquals("b".repeat(64), badDigest.sha256)
        assertTrue(AppReleaseParser.parse("[" + release("v2.4.2", 57, asset = "Catholic1-2.4.2 (1).apk") + "]").isEmpty())
        assertEquals(null, AppReleaseParser.parseOrNull("<html>"))
    }
}
