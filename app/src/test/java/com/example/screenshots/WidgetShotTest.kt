package com.example.screenshots

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextClock
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.models.Novena
import com.example.data.notices.PathProgress
import com.example.data.repository.ReadingPlan
import com.example.data.repository.ReadingPlanDay
import com.example.ui.screens.DailyRule
import com.example.ui.screens.HabitsToday
import com.example.widget.ClockCity
import com.example.widget.ClockConditions
import com.example.widget.ClockWidget
import com.example.widget.LiturgicalDayWidget
import com.example.widget.MyPathWidget
import com.example.widget.PracticesWidget
import com.example.widget.TemptationsWidget
import com.example.widget.WidgetContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * The home-screen widgets in Catholic1, inflated from their RemoteViews into launcher-sized frames (4×2 ≈ 320×160 dp,
 * 2×2 ≈ 160×160 dp) over graded wallpapers, by day and by night. PNGs go to app/build/screenshots/widgets.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class WidgetShotTest {
    private val out = File("build/screenshots/widgets")

    private fun context(night: Boolean): Context {
        RuntimeEnvironment.setQualifiers(if (night) "+night" else "+notnight")
        return ApplicationProvider.getApplicationContext<Application>()
    }

    private fun board(context: Context, night: Boolean, width: Int, rows: List<List<Pair<View, Pair<Int, Int>>>>): Bitmap {
        val density = context.resources.displayMetrics.density
        fun px(dp: Int) = (dp * density).toInt()
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                if (night) intArrayOf(0xFF111C30.toInt(), 0xFF395354.toInt(), 0xFF3F2C46.toInt())
                else intArrayOf(0xFFF2EBEA.toInt(), 0xFF9FAFC8.toInt(), 0xFFD8AC89.toInt())
            )
            setPadding(px(20), px(20), px(20), px(6))
        }
        rows.forEach { row ->
            val line = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            row.forEachIndexed { i, (view, size) ->
                line.addView(view, LinearLayout.LayoutParams(px(size.first), px(size.second)).apply { if (i > 0) marginStart = px(14) })
            }
            column.addView(line, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                .apply { bottomMargin = px(14) })
        }
        column.measure(View.MeasureSpec.makeMeasureSpec(px(width), View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        column.layout(0, 0, column.measuredWidth, column.measuredHeight)
        return Bitmap.createBitmap(column.measuredWidth, column.measuredHeight, Bitmap.Config.ARGB_8888).also { column.draw(Canvas(it)) }
    }

    private fun save(bitmap: Bitmap, name: String) {
        out.mkdirs()
        File(out, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }

    private fun savePickerPreview(
        context: Context, view: View, widthDp: Int, heightDp: Int, name: String, language: AppLanguage
    ) {
        val density = context.resources.displayMetrics.density
        val width = (widthDp * density).toInt()
        val height = (heightDp * density).toInt()
        view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
        view.layout(0, 0, width, height)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val alpha = Color.alpha(bitmap.getPixel(width / 2, (3 * density).toInt()))
        assertTrue("The card lets the wallpaper through", alpha in 1..254)
        save(bitmap, "widget_${name}_preview_${language.code}")
    }

    @Test fun dayAndPath() {
        for (night in listOf(false, true)) for (language in AppLanguage.entries) {
            val context = context(night)
            fun inflate(views: android.widget.RemoteViews) = views.apply(context, FrameLayout(context))
            val joseph = Novena("joseph", LocalizedText("Novena a San José", "St. Joseph Novena", "Novena a São José"),
                LocalizedText("", "", ""), LocalizedText("", "", ""), LocalizedText("", "", ""), LocalizedText("", "", ""),
                LocalizedText("", "", ""), emptyList())
            val plan = ReadingPlan("bible_year", LocalizedText("La Biblia en un año", "The Bible in a year", "A Bíblia em um ano"),
                LocalizedText("", "", ""), listOf(ReadingPlanDay(1, listOf("gen 1"))))
            val king = inflate(LiturgicalDayWidget.views(context, WidgetContent.liturgical(CalendarDate(2026, 11, 22), CalendarRules(), language)))
            val weekday = inflate(LiturgicalDayWidget.views(context, WidgetContent.liturgical(CalendarDate(2026, 11, 18), CalendarRules(), language)))
            val path = inflate(MyPathWidget.views(context, WidgetContent.path(PathProgress(HabitsToday(3, 12, List(9) { "x" }), joseph, 4, 9,
                plan, 12, false, null), language)))
            val idle = inflate(MyPathWidget.views(context, WidgetContent.path(PathProgress(HabitsToday(0, 12, List(12) { "x" }), null, null, null,
                null, null, false, null), language)))
            assertEquals(25, path.findViewById<ProgressBar>(R.id.widget_path_divider).progress)
            assertEquals(0, idle.findViewById<ProgressBar>(R.id.widget_path_divider).progress)
            val size = 320 to 160
            if (!night) {
                savePickerPreview(context, king, size.first, size.second, "liturgical_day", language)
                savePickerPreview(context, path, size.first, size.second, "my_path", language)
            }
            save(board(context, night, 360, listOf(listOf(king to size), listOf(weekday to size), listOf(path to size), listOf(idle to size))),
                "day_path_${if (night) "dark" else "light"}_${language.code}")
        }
    }

    @Test fun practices() {
        val total = DailyRule.habits.size
        assertEquals(12, total)
        for (night in listOf(false, true)) for (language in AppLanguage.entries) {
            val context = context(night)
            fun tile(done: Int, compact: Boolean = false) =
                PracticesWidget.views(context, WidgetContent.practices(done, total, language), compact).apply(context, FrameLayout(context))
            val square = 160 to 160
            if (!night) {
                savePickerPreview(context, tile(5), square.first, square.second, "practices", language)
            }
            // A short 2×2 (compact: no title line) and a wide 4×2 placement as well.
            save(board(context, night, 560, listOf(
                listOf(tile(0) to square, tile(5) to square, tile(12) to square),
                listOf(tile(6) to square, tile(9) to square),
                listOf(tile(3, compact = true) to (130 to 130), tile(7) to (320 to 160))
            )), "practices_${if (night) "dark" else "light"}_${language.code}")
        }
        val described = WidgetContent.practices(3, total, AppLanguage.ES)
        assertEquals("Mis prácticas: 3 de 12 hoy. Buen comienzo", described.description)
        assertEquals("Minhas práticas: 12 de 12 hoje. Dia completo! Graças a Deus", WidgetContent.practices(12, total, AppLanguage.PT).description)
        assertEquals("My practices: 6 of 12 today. You're doing well!", WidgetContent.practices(6, total, AppLanguage.EN).description)
        // The tap names a destination MainApp knows: it lands in Mi camino › Hábitos.
        assertEquals(com.example.ui.AppDestination.HABITS_VIRTUES, com.example.ui.AppDestination.valueOf("HABITS_VIRTUES"))
    }

    @Test fun clock() {
        val sunday = LocalDate.of(2026, 12, 6)
        val city = ClockCity("Madrid", "España", 40.42, -3.70)
        val longCity = ClockCity("São José dos Campos", "São Paulo, Brasil", -23.19, -45.88)
        val weather = ClockConditions(19.0, 2, 0)
        for (night in listOf(false, true)) for (language in AppLanguage.entries) {
            val base = context(night)
            val locale = when (language) {
                AppLanguage.ES -> Locale.forLanguageTag("es-ES")
                AppLanguage.EN -> Locale.US
                AppLanguage.PT -> Locale.forLanguageTag("pt-BR")
            }
            val context = base.createConfigurationContext(Configuration(base.resources.configuration).apply {
                setLocale(locale)
            })
            val largeText = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
                fontScale = 1.3f
            })
            fun clock(
                viewContext: Context,
                date: LocalDate,
                time: String,
                selectedCity: ClockCity? = null,
                conditions: ClockConditions? = null,
                transparent: Boolean = false,
                compact: Boolean = false,
                hour: Int = 10,
                obligationDays: Set<String> = emptySet()
            ): View {
                val view = ClockWidget.views(
                    viewContext, 1, language, date, 4, selectedCity, conditions, transparent,
                    if (compact) ClockWidget.Size.COMPACT else ClockWidget.Size.STANDARD, hour,
                    obligationDays = obligationDays
                ).apply(viewContext, FrameLayout(viewContext))
                val dateView = view.findViewById<TextView>(R.id.widget_clock_date)
                val languageLocale = Locale.forLanguageTag(language.code)
                assertEquals(date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(languageLocale)),
                    dateView.contentDescription.toString())
                assertTrue(dateView.text.toString().contains(date.dayOfMonth.toString()))
                val cityView = view.findViewById<TextView>(R.id.widget_clock_city)
                if (selectedCity == null) {
                    assertEquals(View.GONE, cityView.visibility)
                } else {
                    assertEquals(View.VISIBLE, cityView.visibility)
                    assertEquals(selectedCity.name, cityView.text.toString())
                    assertTrue(view.findViewById<View>(R.id.widget_clock_weather_action)
                        .contentDescription.toString().contains(selectedCity.name))
                }
                view.findViewById<TextClock>(R.id.widget_clock_time).text = time
                val massToday = date == sunday || (date == LocalDate.of(2026, 12, 8) && "immaculate_conception" in obligationDays)
                // Sunday Mass and Mass of precept read in the notice pill, which takes the prayer's place in STANDARD.
                val notice = view.findViewById<TextView>(
                    if (compact) R.id.widget_clock_observance_inline else R.id.widget_clock_observance)
                assertEquals(if (massToday) View.VISIBLE else View.GONE, notice.visibility)
                val (habits, mass) = when (language) {
                    AppLanguage.ES -> "Hábitos 4/12" to "Misa"
                    AppLanguage.EN -> "Habits 4/12" to "Mass"
                    AppLanguage.PT -> "Hábitos 4/12" to "Missa"
                }
                assertEquals(habits, view.findViewById<TextView>(R.id.widget_clock_habits).text.toString())
                assertEquals("🙂", view.findViewById<TextView>(R.id.widget_clock_habit_face).text.toString())
                val prayer = view.findViewById<TextView>(R.id.widget_clock_prayer)
                assertEquals(if (compact || massToday) View.GONE else View.VISIBLE, prayer.visibility)
                assertTrue(prayer.text.toString().contains(com.example.ui.screens.homePrayerTitle(
                    com.example.ui.screens.homePrayerMoment(hour, false).now,
                    CalendarDate(date.year, date.monthValue, date.dayOfMonth), language)))
                if (massToday) assertTrue(notice.text.toString().contains(mass))
                return view
            }
            // A widget hosted by a launcher in English still displays the current app language.
            val englishHost = base.createConfigurationContext(Configuration(base.resources.configuration).apply {
                setLocale(Locale.US)
            })
            clock(englishHost, sunday, "10:08")
            val size = 320 to 184
            val full = clock(context, sunday, "15:08", city, weather, hour = 15)
            val minimum = clock(largeText, sunday, "10:08 AM", longCity, weather, compact = true)
            val noCity = clock(largeText, sunday.plusDays(1), "20:38", transparent = true, compact = true, hour = 20)
            val staleWeather = clock(largeText, sunday.plusDays(3), "18:42", city, compact = true, hour = 18)
            // A weekday with no notice: the prayer pill keeps its place at the smallest STANDARD height.
            val tallMinimum = clock(largeText, sunday.plusDays(1), "15:08", longCity, weather, hour = 15)
            val holyDay = clock(largeText, LocalDate.of(2026, 12, 8), "12:08", city, weather,
                hour = 12, obligationDays = setOf("immaculate_conception"))
            // Mejora 2: a Lenten Friday with a novena in progress, at the tall size (observance, then novena).
            val novenaLine = when (language) {
                AppLanguage.ES -> "Novena · San José · día 3 de 9"
                AppLanguage.EN -> "Novena · St. Joseph · day 3 of 9"
                AppLanguage.PT -> "Novena · São José · dia 3 de 9"
            }
            val lentNovena = ClockWidget.views(context, 1, language, LocalDate.of(2027, 2, 19), 4, city, weather,
                size = ClockWidget.Size.TALL, hour = 15, novenaLine = novenaLine).apply(context, FrameLayout(context))
            if (!night) savePickerPreview(context, full, size.first, size.second, "clock", language)
            val image = board(context, night, 360, listOf(listOf(full to size),
                listOf(holyDay to size),
                listOf(lentNovena to (230 to 204)),
                listOf(tallMinimum to (230 to ClockWidget.PRAYER_HEIGHT_DP)),
                listOf(minimum to (230 to 110)), listOf(noCity to (230 to 110)), listOf(staleWeather to (230 to 110))))
            val today = lentNovena.findViewById<TextView>(R.id.widget_clock_observance)
            assertEquals(View.VISIBLE, today.visibility)
            assertTrue(today.text.toString().endsWith(novenaLine))
            assertTrue("${today.text} fits at 230×204 dp", today.height >= today.layout.height)
            assertEquals(0, today.layout.getEllipsisCount(today.layout.lineCount - 1))
            val prayer = tallMinimum.findViewById<TextView>(R.id.widget_clock_prayer)
            assertTrue(prayer.height >= prayer.layout.height)
            assertEquals(0, prayer.layout.getEllipsisCount(prayer.layout.lineCount - 1))
            for (view in listOf(minimum, noCity, staleWeather)) {
                assertTrue(view.findViewById<View>(R.id.widget_clock_weather_action).height >=
                    (48 * largeText.resources.displayMetrics.density).toInt())
                val cityText = view.findViewById<TextView>(R.id.widget_clock_city)
                if (cityText.visibility == View.VISIBLE) assertTrue(cityText.height >= cityText.layout.height)
                for (id in listOf(R.id.widget_clock_time, R.id.widget_clock_date,
                    R.id.widget_clock_habits, R.id.widget_clock_weather, R.id.widget_clock_weather_status)) {
                    val label = view.findViewById<TextView>(id)
                    if (label.visibility != View.VISIBLE) continue
                    assertTrue("${label.text} fits at 230×110 dp, 130% font", label.height >= label.layout.height)
                    assertEquals("${label.text} stays whole at 230×110 dp, 130% font", 0, label.layout.getEllipsisCount(0))
                    val lineLeft = label.layout.getLineLeft(0)
                    val lineRight = label.layout.getLineRight(0)
                    assertTrue("${label.text} fits horizontally", lineLeft >= -1f && lineRight <= label.width + 1f)
                    if (id == R.id.widget_clock_weather_status) assertEquals(1, label.layout.lineCount)
                }
            }
            save(image, "clock_${if (night) "dark" else "light"}_${language.code}")
        }
    }

    @Test fun minimumHeightsAtLargeFont() {
        for (night in listOf(false, true)) {
            val base = context(night)
            val context = base.createConfigurationContext(Configuration(base.resources.configuration).apply { fontScale = 1.3f })
            fun inflate(views: android.widget.RemoteViews) = views.apply(context, FrameLayout(context))
            val day = inflate(LiturgicalDayWidget.views(context, WidgetContent.liturgical(
                CalendarDate(2026, 11, 22), CalendarRules(), AppLanguage.ES), compact = true))
            val path = inflate(MyPathWidget.views(context, WidgetContent.path(
                PathProgress(HabitsToday(3, 12, List(9) { "x" }), null, null, null, null, null, false, null),
                AppLanguage.ES), compact = true))
            val practices = inflate(PracticesWidget.views(context, WidgetContent.practices(12, 12, AppLanguage.ES), compact = true))
            val bitmap = board(context, night, 260, listOf(listOf(day to (180 to 60)), listOf(path to (180 to 60)),
                listOf(practices to (110 to 110))))
            for ((widget, id) in listOf(day to R.id.widget_celebration, path to R.id.widget_habits,
                practices to R.id.widget_practices_cheer)) {
                val text = widget.findViewById<android.widget.TextView>(id)
                assertTrue("${text.text} must fit at its minimum height", text.height >= text.layout.height)
                if (widget !== day) assertEquals("${text.text} must fit at its minimum width", 0, text.layout.getEllipsisCount(0))
            }
            val reference = day.findViewById<TextView>(R.id.widget_date)
            assertEquals("Mt 25, 31-46", reference.text.toString())
            assertEquals("The Gospel reference fits at 180 dp and 130% font", 0, reference.layout.getEllipsisCount(0))
            assertEquals(View.VISIBLE, day.findViewById<View>(R.id.widget_compact_brand).visibility)
            assertEquals(View.VISIBLE, path.findViewById<View>(R.id.widget_compact_brand).visibility)
            val ring = practices.findViewById<View>(R.id.widget_ring_track)
            val count = practices.findViewById<View>(R.id.widget_practices_count)
            val total = practices.findViewById<View>(R.id.widget_practices_total)
            assertTrue("Both labels must fit inside the ring", count.height + total.height < ring.height)
            save(bitmap, "minimum_130_${if (night) "dark" else "light"}")
        }
    }

    @Test fun temptations() {
        val date = LocalDate.of(2026, 12, 5)
        val deck = (1..12).map { TemptationsWidget.encouragement(date, it) }
        assertEquals(12, deck.toSet().size)
        assertEquals(null, TemptationsWidget.encouragement(date, 0))
        assertEquals(deck, (1..12).map { TemptationsWidget.encouragement(date, it) })
        assertTrue((1..24).all { TemptationsWidget.encouragement(date, it) != TemptationsWidget.encouragement(date, it + 1) })
        assertTrue(deck != (1..12).map { TemptationsWidget.encouragement(date.plusDays(1), it) })
        for (night in listOf(false, true)) for (language in AppLanguage.entries) {
            val context = context(night)
            val sample = TemptationsWidget.views(context, 3, language, date = date).apply(context, FrameLayout(context))
            savePickerPreview(context, sample, 320, 160, if (night) "temptations_night" else "temptations", language)

            val largeText = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
                fontScale = 1.3f
            })
            val compact = TemptationsWidget.views(largeText, 12, language, compact = true, date = date).apply(largeText, FrameLayout(largeText))
            val bitmap = board(largeText, night, 268, listOf(listOf(compact to (228 to 110))))
            val target = 48 * largeText.resources.displayMetrics.density
            assertEquals(0, context.resources.getIdentifier("widget_falls_count", "id", context.packageName))
            for (id in listOf(R.id.widget_temptation_overview, R.id.widget_victory_action)) {
                assertTrue("Action must be at least 48 dp tall", compact.findViewById<View>(id).height >= target)
            }
            for (id in listOf(R.id.widget_temptation_title, R.id.widget_victories_count, R.id.widget_victories_label,
                R.id.widget_victory_encouragement)) {
                val label = compact.findViewById<TextView>(id)
                assertTrue("${label.text} must fit vertically", label.height >= label.layout.height)
                assertEquals("${label.text} must fit horizontally", 0, label.layout.getEllipsisCount(0))
                assertTrue(label.layout.getLineWidth(0) <= label.width + 1f)
            }
            save(bitmap, "temptations_${if (night) "dark" else "light"}_minimum_130_${language.code}")
            val idle = TemptationsWidget.views(largeText, 0, language, compact = true, date = date)
                .apply(largeText, FrameLayout(largeText))
            assertEquals(View.GONE, idle.findViewById<View>(R.id.widget_victory_encouragement).visibility)
            if (language == AppLanguage.ES) {
                val variants = (1..12).map { count ->
                    TemptationsWidget.views(largeText, count, language, compact = true, date = date)
                        .apply(largeText, FrameLayout(largeText)) to (228 to 110)
                }
                val sheet = board(largeText, night, 510, variants.chunked(2))
                variants.forEachIndexed { index, (view, _) ->
                    val symbol = view.findViewById<TextView>(R.id.widget_victory_encouragement)
                    assertEquals(deck[index], symbol.text.toString())
                    assertTrue(symbol.height >= symbol.layout.height)
                    assertEquals(0, symbol.layout.getEllipsisCount(0))
                    assertTrue(symbol.layout.getLineWidth(0) <= symbol.width + 1f)
                }
                save(sheet, "victory_encouragements_${if (night) "dark" else "light"}")
            }
        }
    }
}
