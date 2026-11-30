package com.example.data.bookmarks

import org.json.JSONObject

internal enum class BookmarkKind(val id: String) {
    BIBLE("bible"),
    CATECHISM("catechism"),
    PRAYER("prayer"),
    NOVENA("novena")
}

internal sealed interface ReadingReference {
    val kind: BookmarkKind
    val key: String

    // A chapter has one bookmark. The verse is the optional return point.
    data class Bible(val bookId: String, val chapter: Int, val verse: Int? = null) : ReadingReference {
        override val kind get() = BookmarkKind.BIBLE
        override val key get() = "${kind.id}/$bookId/$chapter"
    }

    data class Catechism(val paragraph: Int) : ReadingReference {
        override val kind get() = BookmarkKind.CATECHISM
        override val key get() = "${kind.id}/$paragraph"
    }

    data class Prayer(val prayerId: String) : ReadingReference {
        override val kind get() = BookmarkKind.PRAYER
        override val key get() = "${kind.id}/$prayerId"
    }

    data class Novena(val novenaId: String, val day: Int) : ReadingReference {
        override val kind get() = BookmarkKind.NOVENA
        override val key get() = "${kind.id}/$novenaId/$day"
    }
}

internal data class ReadingBookmark(
    val reference: ReadingReference,
    val title: String,
    val createdAtMillis: Long
)

internal data class ReadingBookmarksSnapshot(
    val available: Boolean,
    val entries: List<ReadingBookmark>
)

/** A preference per location lets the existing backup merge combine records by stable key. */
internal object ReadingBookmarkCodec {
    const val PREFIX = "reading_bookmark/"
    private const val MAX_BACKUP_BYTES = 4 * 1024
    fun preferenceKey(reference: ReadingReference): String = PREFIX + reference.key

    private fun backupObject(raw: String): JSONObject? {
        if (raw.length > MAX_BACKUP_BYTES || raw.toByteArray(Charsets.UTF_8).size > MAX_BACKUP_BYTES) return null
        return runCatching { JSONObject(raw) }.getOrNull()
            ?.takeIf { (it.opt("kind") as? String)?.isNotBlank() == true }
    }

    fun isPortableShape(raw: String): Boolean = backupObject(raw) != null

    fun backupTimestamp(raw: String?): Long? =
        raw?.let(::backupObject)?.optLong("createdAtMillis")?.takeIf { it > 0 }

    fun encode(bookmark: ReadingBookmark): String = JSONObject().apply {
        val reference = bookmark.reference
        put("kind", reference.kind.id)
        put("title", bookmark.title)
        put("createdAtMillis", bookmark.createdAtMillis)
        when (reference) {
            is ReadingReference.Bible -> {
                put("id", reference.bookId)
                put("number", reference.chapter)
                reference.verse?.let { put("verse", it) }
            }
            is ReadingReference.Catechism -> put("number", reference.paragraph)
            is ReadingReference.Prayer -> put("id", reference.prayerId)
            is ReadingReference.Novena -> {
                put("id", reference.novenaId)
                put("number", reference.day)
            }
        }
    }.toString()

    fun decode(key: String, raw: String): ReadingBookmark? = runCatching {
        val json = JSONObject(raw)
        fun id(): String = json.getString("id").also { value ->
            require(value.isNotBlank() && value.length <= 200 && value.none { it.isISOControl() })
        }
        fun number(field: String): Int = json.getInt(field).also { require(it in 1..10_000) }
        val reference = when (json.getString("kind")) {
            BookmarkKind.BIBLE.id -> ReadingReference.Bible(id(), number("number"), if (json.has("verse")) number("verse") else null)
            BookmarkKind.CATECHISM.id -> ReadingReference.Catechism(number("number"))
            BookmarkKind.PRAYER.id -> ReadingReference.Prayer(id())
            BookmarkKind.NOVENA.id -> ReadingReference.Novena(id(), number("number"))
            else -> return null
        }
        require(key == preferenceKey(reference))
        val title = json.getString("title").also { require(it.isNotBlank() && it.length <= 512) }
        val created = json.getLong("createdAtMillis").also { require(it > 0) }
        ReadingBookmark(reference, title, created)
    }.getOrNull()
}
