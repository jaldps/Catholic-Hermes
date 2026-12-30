package com.example.data.repository

import android.content.Context
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import org.json.JSONArray
import org.json.JSONObject

/**
 * The tutorial's one source, `assets/tutorial/tutorial.json`: the text tutorial prints it, the interactive one asks to
 * touch its pictures and the video plays them. Written in `tools/tutorial/text`, built by `tools/tutorial/build.py`.
 */
internal data class TutorialStep(val text: LocalizedText, private val places: List<TutorialPlace?>) {
    /** The place to touch in the step's picture, or null when there is only something to look at. */
    fun place(language: AppLanguage): TutorialPlace? = places[tutorialColumn(language)]
}

/** A rectangle of the picture, each side from 0 to 1. */
internal data class TutorialPlace(val x: Float, val y: Float, val width: Float, val height: Float)

internal data class TutorialTopic(
    val id: String,
    /** Where «Abrir en la app» leads (see MainApp), or null when it lives outside the app. */
    val open: String?,
    val title: LocalizedText,
    val what: LocalizedText,
    val why: LocalizedText,
    val steps: List<TutorialStep>,
    val example: LocalizedText
) {
    fun picture(step: Int, language: AppLanguage) = "${Tutorial.FOLDER}/${language.code}/${id}_${step + 1}.webp"
}

internal data class TutorialChapter(val id: String, val title: LocalizedText, val topics: List<TutorialTopic>)

/** Where each topic begins in the video, in milliseconds. */
internal data class TutorialVideo(val asset: String, val language: AppLanguage, val duration: Int, val starts: Map<String, Int>)

internal class Tutorial(val chapters: List<TutorialChapter>) {
    val topics = chapters.flatMap { it.topics }
    fun topic(id: String?) = topics.firstOrNull { it.id == id }
    fun chapterOf(topic: TutorialTopic) = chapters.first { topic in it.topics }
    fun after(topic: TutorialTopic) = topics.getOrNull(topics.indexOf(topic) + 1)

    companion object {
        const val FOLDER = "tutorial"
        @Volatile private var loaded: Tutorial? = null

        fun peek() = loaded
        fun load(context: Context): Tutorial = loaded ?: parse(
            context.assets.open("$FOLDER/tutorial.json").bufferedReader().use { it.readText() }
        ).also { loaded = it }

        fun parse(json: String): Tutorial = Tutorial(JSONObject(json).getJSONArray("chapters").objects().map { c ->
            TutorialChapter(c.getString("id"), c.getJSONArray("title").text(), c.getJSONArray("topics").objects().map { t ->
                TutorialTopic(
                    t.getString("id"), t.getString("open").takeIf { it != "NONE" }, t.getJSONArray("title").text(),
                    t.getJSONArray("what").text(), t.getJSONArray("why").text(),
                    t.getJSONArray("steps").objects().map { s ->
                        val at = s.getJSONArray("at")
                        TutorialStep(s.getJSONArray("text").text(), (0 until at.length()).map { i ->
                            at.optJSONArray(i)?.let { r -> TutorialPlace(r.f(0), r.f(1), r.f(2), r.f(3)) }
                        })
                    },
                    t.getJSONArray("example").text()
                )
            })
        })

        /** The video in [language], or the Spanish one when there is none in that language. */
        fun video(context: Context, language: AppLanguage): TutorialVideo? =
            listOf(language, AppLanguage.ES).distinct().firstNotNullOfOrNull { l ->
                runCatching {
                    val index = JSONObject(context.assets.open("$FOLDER/video_${l.code}.json").bufferedReader().use { it.readText() })
                    val starts = index.getJSONObject("starts")
                    TutorialVideo("$FOLDER/video_${l.code}.mp4", l, index.getInt("duration"), starts.keys().asSequence().associateWith { starts.getInt(it) })
                }.getOrNull()
            }
    }
}

/** The topics finished in the interactive tutorial, on this phone only. */
internal object TutorialProgress {
    private fun store(context: Context) = context.getSharedPreferences("tutorial", Context.MODE_PRIVATE)
    fun done(context: Context): Set<String> = store(context).getStringSet("done", emptySet()).orEmpty().toSet()
    fun finish(context: Context, id: String) = store(context).edit().putStringSet("done", done(context) + id).apply()
}

private fun tutorialColumn(language: AppLanguage) = when (language) { AppLanguage.ES -> 0; AppLanguage.EN -> 1; AppLanguage.PT -> 2 }
private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }
private fun JSONArray.text() = LocalizedText(getString(0), getString(1), getString(2))
private fun JSONArray.f(i: Int) = getDouble(i).toFloat()
