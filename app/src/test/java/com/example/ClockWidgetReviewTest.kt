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
    @Test fun massPillFollowsSelectedObligations() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val tuesday = LocalDate.of(2026, 12, 8)
        fun visible(date: LocalDate, days: Set<String>) =
            ClockWidget.views(app, 1, AppLanguage.ES, date, 0, null, null,
                rules = CalendarRules(), obligationDays = days)
                .apply(app, FrameLayout(app)).findViewById<View>(R.id.widget_clock_mass).visibility
        assertEquals(View.VISIBLE, visible(tuesday, setOf("immaculate_conception")))
        assertEquals(View.GONE, visible(tuesday, emptySet()))
        assertEquals(View.GONE, visible(tuesday.plusDays(1), setOf("immaculate_conception")))
        assertEquals(View.VISIBLE, visible(LocalDate.of(2026, 12, 6), emptySet()))
    }

    @Test fun observancesClockDistinguishesLocalPreceptAndFasting() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val feast = LocalDate.of(2026, 12, 8)
        fun widget(date: LocalDate, selected: Set<String> = emptySet(), enhanced: Boolean = true) =
            ClockWidget.views(app, 1, AppLanguage.ES, date, 0, null, null,
                obligationDays = selected, showObservances = enhanced).apply(app, FrameLayout(app))
        fun observance(view: View) = view.findViewById<TextView>(R.id.widget_clock_observance)

        val selected = widget(feast, setOf("immaculate_conception"))
        assertTrue(observance(selected).text.toString().contains("Misa de precepto"))
        assertTrue(observance(selected).text.toString().contains("Inmaculada Concepción"))
        assertEquals(View.GONE, selected.findViewById<View>(R.id.widget_clock_mass).visibility)
        assertTrue(observance(widget(feast)).text.toString().contains("Consulta el precepto local"))
        assertTrue(observance(widget(LocalDate.of(2026, 4, 3))).text.toString().contains("Ayuno y abstinencia"))
        assertEquals(View.GONE, observance(widget(feast.plusDays(1))).visibility)
        assertEquals(View.GONE, observance(widget(feast, enhanced = false)).visibility)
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
