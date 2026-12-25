package com.example.data.repository

import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.InputStream
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.tan

enum class PlaceCertainty { SURE, LIKELY, UNSURE, REGION }

/**
 * A place our Bibles name. [verses] are at most twenty-four of the [total] that name it, as "luk 7:11", with
 * "=chapter:verse" where the Bibles that follow the Vulgate number it otherwise. [also] is the name the app's own
 * Bible of each language prints when it is another one. [site] is the spot known today; [other], rival proposals.
 */
data class AtlasPlace(
    val id: String, val name: LocalizedText, val lat: Double, val lon: Double, val sure: String,
    val verses: List<String>, val key: Int = 0, val total: Int = 1, val also: Map<String, String> = emptyMap(),
    val site: LocalizedText? = null, val other: List<LocalizedText> = emptyList(), val gospel: Boolean = false, val water: Boolean = false
) {
    val certainty: PlaceCertainty by lazy { PlaceCertainty.valueOf(sure.uppercase()) }
    val x: Float get() = lon.toFloat()
    val y: Float get() = AtlasMap.mercator(lat)
    /** The app's own Bible in [language] prints another name. */
    fun otherName(language: AppLanguage): String? = also[language.code]

    companion object {
        fun passage(verse: String): TopicPassage {
            val ref = verse.substringBefore('=')
            val other = verse.substringAfter('=', "")
            return TopicPassage(ref, if (other.isEmpty()) emptyMap() else mapOf("vulgate" to "${ref.substringBefore(' ')} $other"))
        }
    }
}

/** A stop of a journey. [reading]: Acts names only the region, or nothing, and the place is an interpretation. */
data class JourneyStop(val place: String, val verse: String, val reading: Boolean = false)
data class PaulJourney(val id: String, val stops: List<JourneyStop>, val lines: List<FloatArray>)

/** Natural Earth outlines as flat longitude, latitude pairs. */
data class AtlasMap(
    val land: List<FloatArray> = emptyList(), val holes: List<FloatArray> = emptyList(),
    val lakes: List<FloatArray> = emptyList(), val rivers: List<FloatArray> = emptyList()
) {
    companion object {
        /** Mercator, in degrees and growing downwards, so shapes keep their proportions from Rome to Arabia. */
        fun mercator(lat: Double): Float = (-ln(tan(PI / 4 + lat * PI / 360)) * 180 / PI).toFloat()
    }
}

data class BibleAtlas(
    val places: List<AtlasPlace> = emptyList(), val journeys: List<PaulJourney> = emptyList(), val map: AtlasMap = AtlasMap()
) {
    val byId: Map<String, AtlasPlace> by lazy { places.associateBy { it.id } }

    companion object {
        const val ASSET = "bible/atlas.json"
        fun read(open: (String) -> InputStream): BibleAtlas {
            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            return open(ASSET).bufferedReader().use { requireNotNull(moshi.adapter(BibleAtlas::class.java).fromJson(it.readText())) }
        }
    }
}
