package com.example

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.models.AppLanguage
import com.example.data.repository.NovenaCatalog
import com.example.ui.screens.NovenaDayView
import com.example.ui.theme.SanctaFidesTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h740dp-xhdpi")
class NovenaMemorareLastDayTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun restoresDayTenAndNarratesItsWrittenFormulaOnceBeforeReturningToDayOne() {
        val novena = NovenaCatalog { javaClass.classLoader!!.getResourceAsStream(it)!! }
            .preload("novena-del-acordaos")
        val lang = AppLanguage.ES
        val heard = mutableListOf<String>()
        val changedDays = mutableListOf<Int>()
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            var active by rememberSaveable { mutableIntStateOf(1) }
            SanctaFidesTheme(designLanguage = "CATHOLIC1", reduceMotion = true) {
                NovenaDayView(
                    novena, lang, active, { active = it }, setOf(1, 2), null,
                    { text, _ -> heard += text }, {}, { changedDays += it }
                )
            }
        }
        fun revealDay(day: Int) {
            compose.onNodeWithTag("novena_day_reader").performScrollToNode(hasTestTag("novena_day_strip"))
            compose.onNodeWithTag("novena_day_strip").performScrollToNode(hasTestTag("novena_day_pill_$day"))
        }

        revealDay(10)
        compose.onNodeWithTag("novena_day_pill_10").performClick().assertIsSelected()
        restoration.emulateSavedInstanceStateRestore()
        revealDay(10)
        compose.onNodeWithTag("novena_day_pill_10").assertIsSelected()
        compose.onNodeWithTag("novena_listen_button").performClick()
        val dayTen = novena.days.last()
        if (dayTen.requiresEditorialContext(lang)) {
            compose.onNodeWithTag("novena_context_listen").performClick()
        }
        compose.runOnIdle {
            val body = dayTen.prayer.es
            val memorare = "Acordaos, oh piadosísima Virgen María,"
            assertEquals(10, dayTen.dayNumber)
            assertEquals(body, heard.single())
            assertEquals(1, Regex(Regex.escape(memorare)).findAll(heard.single()).count())
            assertEquals(emptyList<Int>(), changedDays)
        }
        revealDay(1)
        compose.onNodeWithTag("novena_day_pill_1").performClick().assertIsSelected()
        compose.runOnIdle { assertEquals(emptyList<Int>(), changedDays) }
    }
}
