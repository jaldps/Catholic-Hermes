package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.ScriptureReference
import com.example.data.models.AppLanguage
import com.example.data.repository.CatholicDataRepository
import com.example.widget.WidgetContent
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Juan 6 (proposed in F02's report): the lectionary cites John 6 in the modern division. The included English and
 * Portuguese Bibles split modern 6:51 in two, so from 6:52 their numbers are one higher. Mass readings, other
 * lectionary-resolved passages and the widget read the whole cited passage and show both numbers, as Study does.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class JohnSixLectionaryTest {
    private val repository = CatholicDataRepository(ApplicationProvider.getApplicationContext<Application>())

    @After fun close() = repository.close()

    private fun numbers(raw: String, language: AppLanguage) =
        repository.referenceVerses(ScriptureReference.parse(raw)!!, language).map { it.number }

    private fun label(raw: String, language: AppLanguage) = repository.referenceLabel(ScriptureReference.parse(raw)!!, language)

    @Test fun corpusChristiGospelReadsTheWholeDiscourseInEveryLanguage() {
        assertEquals((51..59).toList(), numbers("joh 6:51-58", AppLanguage.EN))
        assertEquals((51..59).toList(), numbers("joh 6:51-58", AppLanguage.PT))
        assertEquals((51..58).toList(), numbers("joh 6:51-58", AppLanguage.ES))
        val en = repository.referenceVerses(ScriptureReference.parse("joh 6:51-58")!!, AppLanguage.EN)
        assertTrue(en.last().text.en.contains("live for ever"))
    }

    @Test fun theLabelShowsBothNumbersOnlyWhereTheyDiffer() {
        assertTrue(label("joh 6:51-58", AppLanguage.EN).endsWith("6:51-58 (6:51-59)"))
        assertTrue(label("joh 6:51-58", AppLanguage.PT).endsWith("6,51-58 (6,51-59)"))
        assertFalse(label("joh 6:51-58", AppLanguage.ES).contains("("))
        assertFalse(label("joh 6:24-35", AppLanguage.EN).contains("("))
        assertFalse(label("joh 3:16", AppLanguage.EN).contains("("))
    }

    @Test fun everyLectionaryRangeOfJohnSixKeepsItsVerses() {
        assertEquals((41..52).toList(), numbers("joh 6:41-51", AppLanguage.EN))
        assertEquals((61..70).toList(), numbers("joh 6:60-69", AppLanguage.PT))
        assertEquals((60..69).toList(), numbers("joh 6:60-69", AppLanguage.ES))
        assertEquals((37..40).toList(), numbers("joh 6:37-40", AppLanguage.EN))
        assertEquals((1..15).toList(), numbers("joh 6:1-15", AppLanguage.EN))
    }

    @Test fun theMassReadingOfCorpusChristiIsComplete() {
        // 4-VI-2026: Corpus Christi on Thursday, Year A, gospel Jn 6:51-58.
        repository.applyPersistedLanguage(AppLanguage.EN)
        val reading = repository.getMassReading(CalendarDate(2026, 6, 4))
        assertTrue(reading.gospelRef, reading.gospelRef.endsWith("6:51-58 (6:51-59)"))
        assertTrue(reading.gospelText.en.contains("live for ever"))
    }

    @Test fun theWidgetShowsTheNumberTheIncludedBibleOpens() {
        val en = WidgetContent.liturgical(CalendarDate(2026, 6, 4), CalendarRules(), AppLanguage.EN).gospel.orEmpty()
        assertTrue(en, en.endsWith("6:51-58 (6:51-59)"))
        val es = WidgetContent.liturgical(CalendarDate(2026, 6, 4), CalendarRules(), AppLanguage.ES).gospel.orEmpty()
        assertTrue(es, es.endsWith("6,51-58"))
    }
}
