package com.example

import android.app.Application
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.data.liturgy.CalendarRules
import com.example.data.models.AppLanguage
import com.example.widget.ClockCity
import com.example.widget.ClockConditions
import com.example.widget.ClockWidget
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ClockWidgetReviewTest {
    @Test fun massObligationFollowsSelectedObligations() {
        // The plain clock names Sunday Mass and Mass of precept in its notice pill; there is no separate Mass pill.
        val app = ApplicationProvider.getApplicationContext<Application>()
        val tuesday = LocalDate.of(2026, 12, 8)
        fun notice(date: LocalDate, days: Set<String>) =
            ClockWidget.views(app, 1, AppLanguage.ES, date, 0, null, null,
                rules = CalendarRules(), obligationDays = days)
                .apply(app, FrameLayout(app)).findViewById<TextView>(R.id.widget_clock_observance)
        assertTrue(notice(tuesday, setOf("immaculate_conception")).text.toString().contains("Misa de precepto"))
        assertFalse(notice(tuesday, emptySet()).text.toString().contains("Misa de precepto"))
        assertEquals(View.GONE, notice(tuesday.plusDays(1), setOf("immaculate_conception")).visibility)
        assertTrue(notice(LocalDate.of(2026, 12, 6), emptySet()).text.toString().contains("Misa dominical"))
    }

    @Test fun observancesClockShowsTheNoticeAtTheAvailableHeight() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val feast = LocalDate.of(2026, 12, 8)
        val selected = setOf("immaculate_conception")
        for (height in listOf(110, 152, 204)) {
            val view = ClockWidget.views(app, 1, AppLanguage.ES, feast, 0, null, null,
                size = ClockWidget.clockSize(height), obligationDays = selected).apply(app, FrameLayout(app))
            val banner = view.findViewById<TextView>(R.id.widget_clock_observance)
            val inline = view.findViewById<TextView>(R.id.widget_clock_observance_inline)
            val notice = if (height == 110) inline else banner
            assertEquals(View.VISIBLE, notice.visibility)
            assertEquals(View.GONE, if (height == 110) banner.visibility else inline.visibility)
            assertEquals(View.VISIBLE, view.findViewById<View>(R.id.widget_clock_time).visibility)
            assertEquals(if (height == 204) View.VISIBLE else View.GONE, view.findViewById<View>(R.id.widget_clock_prayer).visibility)
            assertTrue(notice.text.toString().contains("Misa de precepto"))
            assertTrue(notice.text.toString().contains("Inmaculada Concepción"))
            assertTrue(notice.hasOnClickListeners())
        }
    }

    @Test fun clockDistinguishesLocalPreceptFastingAndOrdinaryDays() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val feast = LocalDate.of(2026, 12, 8)
        fun widget(date: LocalDate) =
            ClockWidget.views(app, 1, AppLanguage.ES, date, 0, null, null,
                size = ClockWidget.Size.STANDARD).apply(app, FrameLayout(app))
        fun observance(view: View) = view.findViewById<TextView>(R.id.widget_clock_observance)

        assertTrue(observance(widget(feast)).text.toString().contains("Consulta el precepto local"))
        assertTrue(observance(widget(LocalDate.of(2026, 4, 3))).text.toString().contains("Ayuno y abstinencia"))
        assertTrue(observance(widget(LocalDate.of(2026, 12, 6))).text.toString().contains("Misa dominical"))
        val ordinary = widget(feast.plusDays(1))
        assertEquals(View.GONE, observance(ordinary).visibility)
        assertEquals(View.VISIBLE, ordinary.findViewById<View>(R.id.widget_clock_prayer).visibility)
    }

    @Test fun weatherDataValidationAndAge() {
        val city = ClockCity("Madrid", "España", 40.42, -3.70)
        assertEquals(city, ClockCity.parse(JSONObject(city.encode())))
        assertNull(ClockCity.parse(JSONObject().put("name", "Invalid").put("latitude", 91).put("longitude", 0)))
        assertNull(ClockCity.parse(JSONObject()))
        val now = 1800000000000L
        val conditions = ClockConditions(18.0, 2, now)
        assertEquals(conditions, ClockConditions.parse(JSONObject(conditions.encode())))
        assertTrue(conditions.isRecent(now + 3 * 60 * 60_000L))
        assertFalse(conditions.isRecent(now + 3 * 60 * 60_000L + 1))
        assertFalse(conditions.isRecent(now - 31 * 60_000L))
        assertNull(ClockConditions.parse(JSONObject()))
    }
}
