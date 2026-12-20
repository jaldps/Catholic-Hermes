package com.example

import android.app.Application
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.models.Novena
import com.example.data.notices.NoticeScheduler
import com.example.data.notices.PathProgress
import com.example.data.reminders.ReminderScheduler
import com.example.widget.ClockWidget
import com.example.widget.WidgetContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalDate

/**
 * Mejora 2 · the plain «Reloj» shows what today asks (abstinence, fasting, Sunday Mass, Mass of precept) and the
 * novena in progress, observances first, as many lines as its size allows.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ClockWidgetObservancesTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    // Lent 2027: Ash Wednesday is 10 February; 19 February is the Friday after it.
    private val ashWednesday = LocalDate.of(2027, 2, 10)
    private val lentFriday = LocalDate.of(2027, 2, 19)
    private val sunday = LocalDate.of(2026, 12, 6)
    private val ordinaryWednesday = LocalDate.of(2026, 12, 9)

    private val joseph = Novena("jose", LocalizedText("Novena a San José", "St. Joseph Novena", "Novena a São José"),
        LocalizedText("", "", ""), LocalizedText("", "", ""), LocalizedText("", "", ""), LocalizedText("", "", ""),
        LocalizedText("", "", ""), emptyList())

    private fun novena(language: AppLanguage): String? =
        WidgetContent.novenaLine(PathProgress(null, joseph, 3, 9, null, null, false, null), language)

    private fun clock(
        date: LocalDate,
        size: ClockWidget.Size,
        language: AppLanguage = AppLanguage.ES,
        novenaLine: String? = null
    ): View {
        val views: RemoteViews = ClockWidget.views(app, 1, language, date, 0, null, null, size = size, hour = 10,
            novenaLine = novenaLine)
        return views.apply(app, FrameLayout(app))
    }

    private fun banner(view: View) = view.findViewById<TextView>(R.id.widget_clock_observance)
    private fun inline(view: View) = view.findViewById<TextView>(R.id.widget_clock_observance_inline)
    private fun prayer(view: View) = view.findViewById<View>(R.id.widget_clock_prayer)

    /** The text a person can see: visible TextViews under visible parents. */
    private fun visibleTexts(root: View): List<String> = buildList {
        fun walk(node: View) {
            if (node.visibility != View.VISIBLE) return
            (node as? TextView)?.text?.toString()?.takeIf { it.isNotBlank() }?.let(::add)
            if (node is ViewGroup) for (i in 0 until node.childCount) walk(node.getChildAt(i))
        }
        walk(root)
    }

    private fun destinationOfTap(view: View): String? {
        assertTrue(view.performClick())
        val launched = shadowOf(app).nextStartedActivity
        assertEquals(ReminderScheduler.ACTION_OPEN_REMINDER, launched.action)
        return NoticeScheduler.actionOf(launched.getStringExtra(ReminderScheduler.EXTRA_ID))
    }

    @Test fun lentenFridayShowsAbstinence() {
        val view = clock(lentFriday, ClockWidget.Size.STANDARD)
        assertEquals(View.VISIBLE, banner(view).visibility)
        assertTrue(banner(view).text.toString().contains("Hoy · Abstinencia de carne"))
        // The notice takes the prayer's place at the standard height.
        assertEquals(View.GONE, prayer(view).visibility)
        assertEquals("HOME", destinationOfTap(banner(view)))
    }

    @Test fun ashWednesdayShowsFastAndAbstinence() {
        val view = clock(ashWednesday, ClockWidget.Size.TALL)
        assertEquals(View.VISIBLE, banner(view).visibility)
        assertTrue(banner(view).text.toString().contains("Hoy · Ayuno y abstinencia de carne"))
        assertEquals(View.VISIBLE, prayer(view).visibility)
    }

    @Test fun sundayShowsSundayMassOnce() {
        for (size in ClockWidget.Size.entries) {
            val view = clock(sunday, size)
            val notice = if (size == ClockWidget.Size.COMPACT) inline(view) else banner(view)
            assertEquals(View.VISIBLE, notice.visibility)
            assertTrue(notice.text.toString().contains("Misa dominical"))
            // No second «Misa hoy» pill beside the notice.
            assertEquals("$size: ${visibleTexts(view)}", 1, visibleTexts(view).count { it.contains("Misa") })
            assertEquals("BIBLE", destinationOfTap(notice))
        }
    }

    @Test fun novenaAloneTakesTheNoticeAtStandardHeight() {
        val line = novena(AppLanguage.ES)
        assertEquals("Novena · San José · día 3 de 9", line)
        val view = clock(ordinaryWednesday, ClockWidget.Size.STANDARD, novenaLine = line)
        assertEquals(View.VISIBLE, banner(view).visibility)
        assertEquals(line, banner(view).text.toString())
        assertEquals(View.GONE, prayer(view).visibility)
        assertTrue(banner(view).contentDescription.toString().contains("día 3 de 9"))
        assertEquals("MY_PATH", destinationOfTap(banner(view)))
        // No novena and nothing to observe: the prayer of the moment, as before.
        val idle = clock(ordinaryWednesday, ClockWidget.Size.STANDARD)
        assertEquals(View.GONE, banner(idle).visibility)
        assertEquals(View.VISIBLE, prayer(idle).visibility)
    }

    @Test fun observanceAndNovenaBothShowWhenTall() {
        val line = novena(AppLanguage.ES)!!
        val view = clock(ashWednesday, ClockWidget.Size.TALL, novenaLine = line)
        val lines = banner(view).text.toString().split("\n")
        assertEquals(2, lines.size)
        assertTrue(lines[0].contains("Ayuno y abstinencia de carne"))
        assertEquals(line, lines[1])
        assertEquals(View.VISIBLE, prayer(view).visibility)
        // TalkBack reads every line.
        val spoken = banner(view).contentDescription.toString()
        assertTrue(spoken.contains("Ayuno y abstinencia de carne"))
        assertTrue(spoken.contains(line))
        // The observance comes first, so the tap opens its place.
        assertEquals("HOME", destinationOfTap(banner(view)))
        // The standard height has room for the same two lines.
        assertEquals(2, banner(clock(ashWednesday, ClockWidget.Size.STANDARD, novenaLine = line)).text.toString().split("\n").size)
        assertEquals(2, ClockWidget.todayLineLimit(ClockWidget.Size.STANDARD))
        assertEquals(3, ClockWidget.todayLineLimit(ClockWidget.Size.TALL))
    }

    @Test fun wordingInEveryLanguage() {
        val expected = mapOf(
            AppLanguage.ES to ("Hoy · Abstinencia de carne" to "Novena · San José · día 3 de 9"),
            AppLanguage.EN to ("Today · Abstinence from meat" to "Novena · St. Joseph · day 3 of 9"),
            AppLanguage.PT to ("Hoje · Abstinência de carne" to "Novena · São José · dia 3 de 9")
        )
        for ((language, pair) in expected) {
            val (abstinence, novenaText) = pair
            assertEquals(novenaText, novena(language))
            val text = banner(clock(lentFriday, ClockWidget.Size.TALL, language, novena(language))).text.toString()
            assertEquals("$abstinence\n$novenaText", text)
        }
        // A free-text novena never shows its name.
        val nameless = PathProgress(null, null, null, null, null, null, false, 5)
        assertEquals("Novena · día 5 de 9", WidgetContent.novenaLine(nameless, AppLanguage.ES))
        assertEquals("Novena · day 5 of 9", WidgetContent.novenaLine(nameless, AppLanguage.EN))
        assertEquals("Novena · dia 5 de 9", WidgetContent.novenaLine(nameless, AppLanguage.PT))
        val sundayEn = banner(clock(sunday, ClockWidget.Size.STANDARD, AppLanguage.EN)).text.toString()
        assertTrue(sundayEn.contains("Today · Sunday Mass"))
        val sundayPt = banner(clock(sunday, ClockWidget.Size.STANDARD, AppLanguage.PT)).text.toString()
        assertTrue(sundayPt.contains("Hoje · Missa dominical"))
    }

    @Test fun compactUsesTheInlinePill() {
        val line = novena(AppLanguage.ES)
        val view = clock(lentFriday, ClockWidget.Size.COMPACT, novenaLine = line)
        assertEquals(View.VISIBLE, inline(view).visibility)
        assertEquals(View.GONE, banner(view).visibility)
        assertEquals(View.GONE, prayer(view).visibility)
        assertTrue(inline(view).text.toString().contains("Abstinencia de carne"))
        assertTrue(inline(view).text.toString().contains("día 3 de 9"))
        // The brand mark gives its width to the notice, so the time and date keep theirs.
        assertEquals(View.GONE, view.findViewById<View>(R.id.widget_clock_brand_column).visibility)
        // The novena alone still shows in the inline pill.
        val novenaOnly = clock(ordinaryWednesday, ClockWidget.Size.COMPACT, novenaLine = line)
        assertEquals(View.VISIBLE, inline(novenaOnly).visibility)
        assertEquals(line, inline(novenaOnly).text.toString())
        // Nothing to show: no pill at all.
        val idle = clock(ordinaryWednesday, ClockWidget.Size.COMPACT)
        assertEquals(View.GONE, inline(idle).visibility)
        assertEquals(View.VISIBLE, idle.findViewById<View>(R.id.widget_clock_brand_column).visibility)
        assertFalse(visibleTexts(idle).any { it.contains("Novena") })
    }
}
