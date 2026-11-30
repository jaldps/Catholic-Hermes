package com.example.data.update

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

/**
 * A Catholic1 build published as a GitHub Release by
 * `.github/workflows/release-hermes-apk.yml`: tag `v<name>`, one asset
 * `Catholic1-<name>.apk`, the version code in the notes («(código NN)») and
 * the SHA-256 in the asset digest (or, for older releases, in the notes).
 */
data class AppRelease(
    val versionName: String,
    val versionCode: Long?,
    val apkUrl: String,
    val apkName: String,
    val apkBytes: Long,
    val sha256: String?,
    val pageUrl: String
)

object AppReleaseParser {
    private const val MAX_APK_BYTES = 400L * 1024 * 1024
    private val tagPattern = Regex("^v(\\d+(?:\\.\\d+){1,3})$")
    private val apkPattern = Regex("^Catholic1-[0-9][0-9A-Za-z.\\-]*\\.apk$")
    private val codePattern = Regex("\\((?:código|code|codigo)\\s+(\\d{1,9})\\)", RegexOption.IGNORE_CASE)
    private val bodyShaPattern = Regex("APK SHA-256:\\s*`?([0-9a-fA-F]{64})")
    private val digestPattern = Regex("^sha256:([0-9a-fA-F]{64})$")

    private val adapter by lazy {
        Moshi.Builder().build().adapter<List<Map<String, Any?>>>(
            Types.newParameterizedType(List::class.java,
                Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java))
        )
    }

    /** Releases with a usable Catholic1 APK, newest first. Malformed entries are skipped. */
    fun parse(json: String): List<AppRelease> = parseOrNull(json).orEmpty()

    /** Like [parse], but null when the response is not a release list at all. */
    fun parseOrNull(json: String): List<AppRelease>? {
        val raw = runCatching { adapter.fromJson(json) }.getOrNull() ?: return null
        return raw.mapNotNull { item -> runCatching { release(item) }.getOrNull() }.sortedWith(newestFirst)
    }

    private fun release(item: Map<String, Any?>): AppRelease? {
        if (item["draft"] == true) return null
        val name = (item["tag_name"] as? String)?.let { tagPattern.matchEntire(it)?.groupValues?.get(1) } ?: return null
        val body = item["body"] as? String ?: ""
        val page = (item["html_url"] as? String)?.takeIf { it.startsWith("https://github.com/") } ?: return null
        val asset = (item["assets"] as? List<*>).orEmpty().filterIsInstance<Map<*, *>>()
            .firstOrNull { (it["name"] as? String)?.matches(apkPattern) == true } ?: return null
        val url = (asset["browser_download_url"] as? String)?.takeIf { it.startsWith("https://github.com/") } ?: return null
        val bytes = (asset["size"] as? Number)?.toLong()?.takeIf { it in 1..MAX_APK_BYTES } ?: return null
        val sha = (asset["digest"] as? String)?.let { digestPattern.matchEntire(it)?.groupValues?.get(1) }
            ?: bodyShaPattern.find(body)?.groupValues?.get(1)
        return AppRelease(
            versionName = name,
            versionCode = codePattern.find(body)?.groupValues?.get(1)?.toLongOrNull(),
            apkUrl = url,
            apkName = asset["name"] as String,
            apkBytes = bytes,
            sha256 = sha?.lowercase(),
            pageUrl = page
        )
    }

    private val newestFirst = Comparator<AppRelease> { a, b -> compareVersions(b.versionName, a.versionName) }
        .thenByDescending { it.versionCode ?: -1L }

    /** Numeric comparison of dotted versions: 2.10.0 > 2.9.3. */
    fun compareVersions(a: String, b: String): Int {
        val x = a.split('.').map { it.toIntOrNull() ?: 0 }
        val y = b.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(x.size, y.size)) {
            val c = (x.getOrElse(i) { 0 }).compareTo(y.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return 0
    }

    /** The release is newer than what is installed: by version code when both are known, else by name. */
    fun isNewer(release: AppRelease, installedCode: Long, installedName: String): Boolean =
        release.versionCode?.let { it > installedCode }
            ?: (compareVersions(release.versionName, installedName) > 0)
}
