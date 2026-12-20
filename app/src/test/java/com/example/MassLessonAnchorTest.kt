package com.example

import com.example.ui.screens.BibleHeaderItems
import com.example.ui.screens.MissalCardKey
import com.example.ui.screens.MissalExtrasKey
import com.example.ui.screens.MissalGuidanceKey
import com.example.ui.screens.MissalLessonListKey
import com.example.ui.screens.missalLeadingKeys
import com.example.ui.screens.missalLessonKey
import com.example.ui.screens.missalLessonsStart
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * M02: the daily missal's jump chips scroll to `lesson_0` by index. In portrait the list paints the
 * screen header (title and segments), the optional liturgical guidance, `mass_card` and
 * `mass_card_extras` before the first reading; the index must count every one of them.
 */
class MassLessonAnchorTest {
    /** The portrait list as it is painted, up to the first reading. */
    private fun portraitKeys(hasGuidance: Boolean) =
        listOf("bible_title", "bible_screen_tabs") + missalLeadingKeys(0, hasGuidance, showsLessonList = true) + missalLessonKey(0)

    @Test fun withoutGuidanceTheFirstReadingIsTheFifthRow() {
        val keys = portraitKeys(hasGuidance = false)
        assertEquals(listOf("bible_title", "bible_screen_tabs", MissalCardKey, MissalExtrasKey, "lesson_0"), keys)
        assertEquals(4, keys.indexOf("lesson_0"))
        assertEquals(4, missalLessonsStart(BibleHeaderItems, hasGuidance = false))
    }

    @Test fun withGuidanceTheFirstReadingMovesDownOneRow() {
        val keys = portraitKeys(hasGuidance = true)
        assertEquals(listOf("bible_title", "bible_screen_tabs", MissalGuidanceKey, MissalCardKey, MissalExtrasKey, "lesson_0"), keys)
        assertEquals(5, keys.indexOf("lesson_0"))
        assertEquals(5, missalLessonsStart(BibleHeaderItems, hasGuidance = true))
    }

    @Test fun theOldArithmeticLandedOneRowEarly() {
        // Before M02: headerItems + 1 + guidance, which forgot mass_card_extras and jumped to the previous row.
        for (guidance in listOf(false, true)) {
            val old = BibleHeaderItems + 1 + if (guidance) 1 else 0
            assertEquals(missalLessonsStart(BibleHeaderItems, guidance) - 1, old)
        }
    }

    @Test fun aListWithoutHeaderRowsStartsAfterTheCardAndExtras() {
        assertEquals(2, missalLessonsStart(0, hasGuidance = false))
        assertEquals(3, missalLessonsStart(0, hasGuidance = true))
    }

    @Test fun theLessonListOnlyBelongsToTheLandscapeColumn() {
        assertEquals(listOf(MissalCardKey, MissalExtrasKey), missalLeadingKeys(0, hasGuidance = false, showsLessonList = true))
        assertEquals(listOf(MissalCardKey, MissalLessonListKey, MissalExtrasKey), missalLeadingKeys(1, hasGuidance = false, showsLessonList = true))
        assertEquals(listOf(MissalCardKey, MissalExtrasKey), missalLeadingKeys(1, hasGuidance = false, showsLessonList = false))
        assertEquals(emptyList<String>(), missalLeadingKeys(2, hasGuidance = true, showsLessonList = true))
    }

    @Test fun readingKeysStayStable() {
        assertEquals("lesson_0", missalLessonKey(0))
        assertEquals("lesson_3", missalLessonKey(3))
    }
}
