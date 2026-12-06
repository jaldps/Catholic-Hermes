package com.example.data.repository

import android.content.Context
import com.example.data.models.AppLanguage
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.InputStream
import java.net.URI

/** A page of the official text, not a copy of that text. */
data class CatechismSourcePage(val from: Int, val to: Int, val url: String) {
    val range: IntRange get() = from..to
}

object CatechismWebPolicy {
    /** Exact HTTPS origin. Reject user-info, non-default ports, lookalike hosts and opaque URIs. */
    fun isOfficial(url: String): Boolean = runCatching {
        val uri = URI(url)
        uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals("www.vatican.va", ignoreCase = true) &&
            uri.rawUserInfo == null && (uri.port == -1 || uri.port == 443) &&
            !uri.isOpaque && uri.rawPath.orEmpty().startsWith("/")
    }.getOrDefault(false)

    fun pageKey(url: String): String = url.substringBefore('#')

    /** Ordinary external browser links only; never dispatch arbitrary URI schemes. */
    fun isBrowserLink(url: String): Boolean = runCatching {
        val uri = URI(url)
        (uri.scheme.equals("https", true) || uri.scheme.equals("http", true)) &&
            !uri.host.isNullOrBlank() && uri.rawUserInfo == null && !uri.isOpaque
    }.getOrDefault(false)
}

internal data class RawCatechismSourcePages(val pages: Map<String, List<CatechismSourcePage>>)

class CatechismSourceCatalog(private val open: () -> InputStream) {
    private val adapter = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        .adapter(RawCatechismSourcePages::class.java)

    /** Fail closed: a broken catalog must not construct a guessed URL or load a different host. */
    private val loaded: Map<String, List<CatechismSourcePage>>? by lazy {
        runCatching {
            val pages = requireNotNull(open().bufferedReader(Charsets.UTF_8).use { adapter.fromJson(it.readText()) }).pages
            require(pages.keys == AppLanguage.entries.map { it.code }.toSet())
            pages.values.forEach { list ->
                var expected = 1
                val urls = HashSet<String>()
                for (page in list) {
                    require(page.from == expected && page.to in page.from..CatechismStructure.TOTAL_PARAGRAPHS)
                    require(CatechismWebPolicy.isOfficial(page.url) && urls.add(page.url))
                    require(CatechismWebPolicy.pageKey(page.url) == page.url)
                    expected = page.to + 1
                }
                require(expected == CatechismStructure.TOTAL_PARAGRAPHS + 1)
            }
            pages
        }.getOrNull()
    }

    fun pages(language: AppLanguage): List<CatechismSourcePage> = loaded?.get(language.code).orEmpty()

    fun pageFor(language: AppLanguage, paragraph: Int): CatechismSourcePage? =
        pages(language).firstOrNull { paragraph in it.range }

    fun pageForUrl(language: AppLanguage, url: String): CatechismSourcePage? =
        pages(language).firstOrNull { it.url == CatechismWebPolicy.pageKey(url) }

    fun adjacent(language: AppLanguage, paragraph: Int, forward: Boolean): CatechismSourcePage? {
        val pages = pages(language)
        val index = pages.indexOfFirst { paragraph in it.range }
        if (index < 0) return null
        return pages.getOrNull(index + if (forward) 1 else -1)
    }

    companion object {
        fun bundled(context: Context): CatechismSourceCatalog {
            val assets = context.applicationContext.assets
            return CatechismSourceCatalog { assets.open("catechism/source-pages.json") }
        }
    }
}
