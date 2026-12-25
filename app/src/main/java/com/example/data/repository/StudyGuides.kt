package com.example.data.repository

import com.example.data.models.LocalizedText
import com.example.data.models.RosaryMysteryType
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.InputStream

/**
 * One passage chosen for a topic. [ref] uses the modern division; [editions] names the Bibles that divide the
 * same words otherwise, by edition id, or "vulgate" for all that follow the Vulgate's division.
 */
data class TopicPassage(val ref: String, val editions: Map<String, String> = emptyMap()) {
    fun refIn(edition: String): String = editions[edition]
        ?: editions["vulgate"]?.takeIf {
            edition in VulgateDivided || (edition == "la.nvbse" && ref.startsWith("sir "))
        } ?: ref

    val isNewTestament: Boolean get() = ref.substringBefore(' ') in NewTestament

    private companion object {
        val VulgateDivided = setOf("bundled-es", "bundled-en", "bundled-pt", "en.drbcr")
        val NewTestament = ("mat mar luk joh act rom 1co 2co gal eph phi col 1th 2th 1ti 2ti tit phm heb jam 1pe 2pe " +
            "1jo 2jo 3jo jde rev").split(' ').toSet()
    }
}

data class TopicGroup(val id: String, val title: LocalizedText)
data class BibleTopic(val id: String, val group: String, val title: LocalizedText, val passages: List<TopicPassage>)
data class BibleTopics(val groups: List<TopicGroup> = emptyList(), val topics: List<BibleTopic> = emptyList())

/** A place in a painting: its centre and the width it takes, as fractions of the picture. */
data class PaintingDetail(
    val x: Float, val y: Float, val width: Float, val verse: String, val title: LocalizedText, val text: LocalizedText
)

data class PaintingGuide(
    val id: String, val title: LocalizedText, val artist: LocalizedText, val year: LocalizedText,
    val passage: String, val details: List<PaintingDetail>
) {
    val asset: String get() = "heroes/mysteries/$id.jpg"
    val type: RosaryMysteryType get() = RosaryMysteryType.valueOf(id.substringBefore('_').uppercase())
    /** 0-based place in its set of five. */
    val position: Int get() = id.split('_')[1].toInt() - 1
}

/** The app's own selection of passages and its guides to the paintings of the mysteries, read once from the assets. */
class StudyGuides(private val open: (String) -> InputStream) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    val topics: BibleTopics by lazy {
        runCatching { moshi.adapter(BibleTopics::class.java).fromJson(text("bible/topics.json")) }.getOrNull() ?: BibleTopics()
    }

    val paintings: List<PaintingGuide> by lazy {
        val type = Types.newParameterizedType(List::class.java, PaintingGuide::class.java)
        runCatching { moshi.adapter<List<PaintingGuide>>(type).fromJson(text("heroes/mysteries/guide.json")) }.getOrNull().orEmpty()
    }

    private fun text(path: String) = open(path).bufferedReader().use { it.readText() }
}

/** A passage in the Bible the reader has chosen, with where it opens. */
data class ChosenPassage(val label: String, val text: String, val bookId: String, val chapter: Int, val verse: Int?)
