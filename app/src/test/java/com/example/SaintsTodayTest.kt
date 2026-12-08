package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.models.AppLanguage
import com.example.ui.screens.SaintsScreen
import com.example.ui.screens.saintCelebrations
import com.example.ui.screens.saintsDayAnchor
import com.example.ui.screens.saintsStartDateForTests
import com.example.ui.screens.saintsStartMonthForTests
import com.example.ui.theme.SanctaFidesTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SaintsTodayTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @After fun resetDate() {
        saintsStartDateForTests = null
        saintsStartMonthForTests = null
    }

    @Test fun anchorUsesTodayOrTheNearestAvailableDayWithinTheMonth() {
        val all = saintCelebrations()
        assertEquals(7, saintsDayAnchor(all, LocalDate.of(2026, 12, 7)))
        val next = all.first { it.month == 12 && it.day > 7 }.day
        assertEquals(next, saintsDayAnchor(all.filterNot { it.month == 12 && it.day == 7 }, LocalDate.of(2026, 12, 7)))
        assertEquals(all.last { it.month == 12 }.day, saintsDayAnchor(all, LocalDate.of(2026, 12, 31)))
        assertNull(saintsDayAnchor(emptyList(), LocalDate.of(2026, 12, 7)))
    }

    @Test fun portraitOpensOnTodayAndEarlierDatesRemainReachable() {
        saintsStartDateForTests = LocalDate.of(2026, 12, 7)
        compose.setContent {
            SanctaFidesTheme(designLanguage = "LUMEN", darkModeSetting = "LIGHT", reduceMotion = true) {
                SaintsScreen(AppLanguage.ES)
            }
        }
        compose.onNodeWithTag("saint_row_ambrose_of_milan_bishop").assertIsDisplayed()
        compose.onNodeWithTag("saints_screen").performScrollToIndex(0)
        compose.onNodeWithTag("saints_search").assertIsDisplayed()
    }
}
