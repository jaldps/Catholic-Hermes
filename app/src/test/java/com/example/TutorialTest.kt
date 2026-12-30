package com.example

import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.repository.Tutorial
import com.example.ui.AppDestination
import com.example.ui.screens.MyPathSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The tutorial covers the whole app, in three languages, with a picture for every step. */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class TutorialTest {
    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val tutorial get() = Tutorial.load(context)

    @Test fun everyStepHasItsPictureAndItsWords() {
        for (language in AppLanguage.entries) for (topic in tutorial.topics) {
            val texts = listOf(topic.title, topic.what, topic.why, topic.example) + topic.steps.map { it.text }
            assertTrue("${topic.id} $language", texts.all { it.get(language).isNotBlank() } && topic.steps.isNotEmpty())
            topic.steps.forEachIndexed { i, step ->
                val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.assets.open(topic.picture(i, language)).use { BitmapFactory.decodeStream(it, null, size) }
                assertEquals("${topic.picture(i, language)}: the screen's shape", 822f / 1782f, size.outWidth / size.outHeight.toFloat(), 0.01f)
                step.place(language)?.let { p ->
                    assertTrue("${topic.id} $i $language", p.x >= 0 && p.y >= 0 && p.width > 0 && p.height > 0 && p.x + p.width <= 1.001f && p.y + p.height <= 1.001f)
                }
            }
        }
    }

    @Test fun everySectionOfTheAppIsExplainedAndEveryButtonLeadsSomewhere() {
        val open = tutorial.topics.mapNotNull { it.open }
        val names = open.map { it.substringBefore(':') }.toSet()
        for (name in names - "ORATORY" - "SETTINGS") assertNotNull(name, AppDestination.entries.firstOrNull { it.name == name })
        open.filter { it.startsWith("MY_PATH:") }.forEach { target -> assertTrue(target, MyPathSection.entries.any { it.name == target.substringAfter(':') }) }
        // «Mi camino» holds the two absorbed sections; Doctrine's old name and the tutorial itself have no page of their own to explain.
        val absorbed = setOf(AppDestination.HABITS_VIRTUES, AppDestination.SPIRITUAL_LIFE, AppDestination.DOCTRINE,
            AppDestination.TUTORIAL_TEXT, AppDestination.TUTORIAL_GUIDED, AppDestination.TUTORIAL_VIDEO)
        assertEquals(emptyList<AppDestination>(), AppDestination.entries.filter { it !in absorbed && it.name !in names })
        assertEquals("one page per topic", tutorial.topics.size, tutorial.topics.map { it.id }.toSet().size)
    }

    @Test fun everyVideoHasAChapterForEachTopicInOrder() {
        for (language in AppLanguage.entries) {
            val video = Tutorial.video(context, language) ?: continue
            assertEquals(tutorial.topics.map { it.id }.toSet(), video.starts.keys)
            val starts = tutorial.topics.map { video.starts.getValue(it.id) }
            assertEquals(starts.sorted(), starts)
            assertTrue(starts.last() < video.duration)
            context.assets.open(video.asset).close()
        }
    }
}
