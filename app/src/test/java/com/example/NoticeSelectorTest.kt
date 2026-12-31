package com.example

import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.LiturgicalCalendar
import com.example.data.notices.FridayPenance
import com.example.data.notices.ObligationDays
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.notices.NoticeCelebrations
import com.example.data.notices.NoticeContext
import com.example.data.notices.NoticeSelector
import com.example.data.notices.NoticeType
import com.example.data.notices.Notices
import com.example.data.notices.NoticesCatalog
import com.example.data.notices.NovenaNoticeData
import com.example.data.notices.NovenaRecipient
import com.example.data.notices.NovenaTarget
import com.example.data.notices.PathProgress
import com.example.data.models.Novena
import com.example.data.notices.PlanNoticeData
import com.example.data.repository.NovenaCatalog
import com.example.data.practices.FirstMonthPractice
import com.example.data.practices.FirstMonthSeries
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Pure selection of the notice for a given day (T-032), over the reviewed T-035 texts. */
class NoticeSelectorTest {
    private val notices: Notices = requireNotNull(NoticesCatalog { File("src/main/assets/notices/notices.json").inputStream() }.load())
    private val none = NoticeContext()
    private fun d(y: Int, m: Int, day: Int) = CalendarDate(y, m, day)
    private fun pick(type: NoticeType, date: CalendarDate, context: NoticeContext = none, lang: AppLanguage = AppLanguage.ES) =
        NoticeSelector.select(type, date, notices, context, lang)

    @Test fun catalogHasEverySeasonCelebrationAndReminder() {
        assertEquals(7, notices.seasons.size)
        assertEquals(32, notices.seasons.values.sumOf { it.weekly.size })
        assertEquals(48, notices.celebrations.size)
        assertEquals(NoticeCelebrations.ALL, notices.celebrations.keys)
        assertEquals(NoticesCatalog.REMINDER_KEYS, notices.reminders.keys)
    }

    @Test fun todaysMassNamesTheDayAndSkipsTheDaysWithoutMass() {
        val type = NoticeType.MASS_TODAY
        val weekday = d(2026, 10, 27)
        val said = pick(type, weekday)!!
        assertTrue(said.body, said.body.contains(LiturgicalCalendar.dayInfo(weekday).title.es) && "{{" !in said.body)
        assertEquals("BIBLE", said.action)
        val goodFriday = LiturgicalCalendar.holyThursday(2027).plusDays(1)
        assertNull(pick(type, goodFriday)); assertNull(pick(type, goodFriday.plusDays(1)))
        assertNotNull(pick(type, goodFriday.plusDays(2)))
        // Only Sundays and the holy days the person ticked.
        val obligation = NoticeContext(obligationDays = setOf("all_saints"), massDays = com.example.data.notices.MassDays.OBLIGATION)
        assertNull(pick(type, weekday, obligation))
        assertNotNull(pick(type, d(2026, 10, 25), obligation))
        assertNotNull(pick(type, d(2027, 11, 1), obligation))
        assertNull(pick(type, d(2026, 12, 8), obligation))
    }

    /** A memorial that is only optional never takes the weekday's Mass; in Lent and near Christmas it is not even offered. */
    @Test fun todaysMassKeepsTheWeekdayWhenTheSaintIsOptional() {
        fun said(date: CalendarDate, lang: AppLanguage = AppLanguage.ES) = pick(NoticeType.MASS_TODAY, date, NoticeContext(), lang)!!.body.also { println(it) }
        val silvester = said(d(2026, 12, 31))
        assertTrue(silvester, silvester.startsWith("Hoy: Jueves del tiempo de Navidad. ") && "Silvestre" !in silvester)
        for (date in listOf(d(2027, 3, 17), d(2027, 2, 11), d(2026, 12, 23))) said(date).let { assertTrue(it, "Memoria" !in it && "opcional" !in it) }
        val fabian = said(d(2027, 1, 20))
        assertTrue(fabian, fabian.startsWith("Hoy: Miércoles de la semana") && "; opcional: " in fabian && "Fabián" in fabian && "Sebastián" in fabian)
        assertTrue("; optional: " in said(d(2027, 1, 20), AppLanguage.EN) && "; facultativa: " in said(d(2027, 1, 20), AppLanguage.PT))
        // Whenever two memorials meet on a Saturday, neither prefix is left in the sentence.
        for (year in 2026..2040) for (n in 0..364) {
            val date = d(year, 1, 1).plusDays(n)
            val body = pick(NoticeType.MASS_TODAY, date)?.body ?: continue
            assertTrue("$date $body", "emoria opcional" !in body && "emorias opcionales" !in body && "{{" !in body)
        }
    }

    @Test fun monthlyDevotionsOnlyNotifyOnTheEveOfAnActivePendingDate() {
        val friday = FirstMonthPractice.FIRST_FRIDAYS
        val saturday = FirstMonthPractice.FIRST_SATURDAYS
        val type = NoticeType.FIRST_FRIDAY_SATURDAY
        val start = LocalDate.of(2026, 12, 1)
        val context = NoticeContext(firstMonthSeries = mapOf(
            friday to FirstMonthSeries.start(friday, start),
            saturday to FirstMonthSeries.start(saturday, start)
        ))
        assertEquals(19, type.defaultHour)
        assertEquals(0, type.defaultMinute)
        assertNull(pick(type, d(2026, 12, 3)))
        assertNull(pick(type, d(2026, 12, 2), context))
        for (lang in AppLanguage.entries) {
            val fridayMessage = pick(type, d(2026, 12, 3), context, lang)!!
            val saturdayMessage = pick(type, d(2026, 12, 4), context, lang)!!
            assertEquals("FIRST_FRIDAYS", fridayMessage.action)
            assertTrue(fridayMessage.key.endsWith(friday.name))
            assertTrue(saturdayMessage.key.endsWith(saturday.name))
            assertTrue(fridayMessage.body.isNotBlank())
        }
        assertNull(pick(type, d(2026, 12, 5), context))
        assertNull(pick(type, d(2026, 12, 31), context)) // Unrecorded December.
        val marked = context.copy(firstMonthSeries = mapOf(friday to
            context.firstMonthSeries.getValue(friday).mark(friday, LocalDate.of(2026, 12, 4))))
        assertEquals(d(2026, 12, 31), NoticeSelector.nextOccurrence(type, d(2026, 12, 5), notices, marked))
        assertNotNull(pick(type, d(2026, 12, 31), marked))
        val late = context.copy(firstMonthSeries = mapOf(friday to
            FirstMonthSeries.start(friday, LocalDate.of(2026, 12, 20))))
        assertNotNull(pick(type, d(2026, 12, 31), late))
    }

    @Test fun firstSundayOfAdventIsAdventStartAndItsFirstWeek() {
        val advent = d(2026, 11, 29)
        val start = pick(NoticeType.SEASON_START, advent)!!
        assertEquals("ADVENT.start", start.key)
        assertEquals("Comienza el Adviento", start.title)
        assertEquals("ROSARY", start.action)
        assertNull(pick(NoticeType.SEASON_START, advent.plusDays(1)))
        assertNull(pick(NoticeType.SEASON_START, advent.plusDays(-1)))
        assertEquals("advent_w1", pick(NoticeType.SEASON_WEEKLY, advent)!!.key)
        assertEquals("advent_w2", pick(NoticeType.SEASON_WEEKLY, advent.plusDays(7))!!.key)
        assertEquals("advent_w4", pick(NoticeType.SEASON_WEEKLY, advent.plusDays(21))!!.key)
        assertNull("weekly notices come on Sundays", pick(NoticeType.SEASON_WEEKLY, advent.plusDays(3)))
        // Every season begins exactly once in its year.
        assertEquals("LENT.start", pick(NoticeType.SEASON_START, d(2027, 2, 10))!!.key) // Ash Wednesday 2027
        assertEquals("EASTER.start", pick(NoticeType.SEASON_START, d(2027, 3, 28), lang = AppLanguage.EN)!!.key)
    }

    @Test fun eveOfPentecostIsPentecostEve() {
        val eve = pick(NoticeType.FEAST_EVE, d(2026, 5, 23))!! // Pentecost 2026: 24 May
        assertEquals("pentecost.eve", eve.key)
        assertEquals("Víspera de Pentecostés", eve.title)
        assertEquals("SPIRITUAL_LIFE", eve.action) // The eve opens what the day opens.
        assertEquals("pentecost.day", pick(NoticeType.FEAST_DAY, d(2026, 5, 24))!!.key)
        assertEquals("Eve of Pentecost", pick(NoticeType.FEAST_EVE, d(2026, 5, 23), lang = AppLanguage.EN)!!.title)
    }

    @Test fun fixedFeastsFollowTransfersAndImpededFeastsAreSilent() {
        // Annunciation 2024 fell on Monday of Holy Week: kept on Monday 8 April.
        assertNull(pick(NoticeType.FEAST_DAY, d(2024, 3, 25)))
        assertEquals("annunciation_of_the_lord.day", pick(NoticeType.FEAST_DAY, d(2024, 4, 8))!!.key)
        assertEquals("annunciation_of_the_lord.eve", pick(NoticeType.FEAST_EVE, d(2024, 4, 7))!!.key)
        // Immaculate Conception 2024 fell on the Second Sunday of Advent: kept on Monday 9 December.
        assertNull(pick(NoticeType.FEAST_DAY, d(2024, 12, 8)))
        assertEquals("immaculate_conception_of_the_blessed_virgin_mary.day", pick(NoticeType.FEAST_DAY, d(2024, 12, 9))!!.key)
        // The person's own transfer rule: Epiphany on the Sunday between 2 and 8 January.
        val sunday = NoticeContext(CalendarRules(epiphanyOnSunday = true))
        assertEquals("epiphany.day", pick(NoticeType.FEAST_DAY, d(2027, 1, 3), sunday)!!.key)
        assertNull(pick(NoticeType.FEAST_DAY, d(2027, 1, 6), sunday))
        assertEquals("epiphany.day", pick(NoticeType.FEAST_DAY, d(2027, 1, 6))!!.key)
        // Saint Andrew on the First Sunday of Advent 2025 is impeded: no notice, neither eve nor day.
        assertNull(pick(NoticeType.FEAST_DAY, d(2025, 11, 30)))
        assertNull(pick(NoticeType.FEAST_EVE, d(2025, 11, 29)))
        // A memorial is not a feast notice.
        assertNull(pick(NoticeType.FEAST_DAY, d(2026, 11, 17))) // Saint Elizabeth of Hungary
    }

    @Test fun everyCelebrationIsAnnouncedOverFiveYears() {
        val seen = mutableSetOf<String>()
        var date = d(2026, 1, 1)
        while (date < d(2031, 1, 1)) {
            NoticeCelebrations.on(date, CalendarRules())?.let { seen += it }
            date = date.plusDays(1)
        }
        assertEquals(NoticeCelebrations.ALL - seen, emptySet<String>())
    }

    @Test fun novenaDayUsesTheRecipientNameNotTheTitle() {
        val joseph = NovenaRecipient.of(LocalizedText("Novena a San José", "St. Joseph Novena", "Novena a São José"))
        val context = NoticeContext(novena = NovenaNoticeData(joseph, 3))
        val es = pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), context)!!
        assertEquals("Novena: día 3", es.title)
        assertEquals("Hoy es el día 3 de la novena de San José. Reza hoy con confianza.", es.body)
        assertEquals("Today is day 3 of your novena: St. Joseph. Pray today with trust.",
            pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), context, AppLanguage.EN)!!.body)
        assertEquals("Hoje é o dia 3 da novena de São José. Reze hoje com confiança.",
            pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), context, AppLanguage.PT)!!.body)
        // Articles contract: «del Sagrado Corazón», «da Imaculada Conceição».
        val heart = NovenaRecipient.of(LocalizedText("Novena al Sagrado Corazón de Jesús", "Sacred Heart Novena", "Novena ao Sagrado Coração de Jesus"))
        assertTrue(pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), NoticeContext(novena = NovenaNoticeData(heart, 1)))!!.body
            .contains("de la novena del Sagrado Corazón de Jesús"))
        val immaculate = NovenaRecipient.of(LocalizedText("Novena a la Inmaculada", "Immaculate Conception Novena", "Novena à Imaculada Conceição"))
        assertTrue(pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), NoticeContext(novena = NovenaNoticeData(immaculate, 1)), AppLanguage.PT)!!.body
            .contains("da novena da Imaculada Conceição"))
        // An intention never reaches the notification; a name that is an intention is left out.
        assertEquals("San Rafael", NovenaRecipient.spanish("Novena a San Rafael para solteros que buscan esposo o esposa"))
        assertNull(NovenaRecipient.of(LocalizedText("Novena para la fertilidad", "Fertility Novena to Conceive a Baby", "Novena para a fertilidade")))
        val nameless = pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), NoticeContext(novena = NovenaNoticeData(null, 5)))!!
        assertEquals("Hoy es el día 5 de la novena. Reza hoy con confianza.", nameless.body)
        fun nameless(lang: AppLanguage) = pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), NoticeContext(novena = NovenaNoticeData(null, 5)), lang)!!.body
        assertEquals("Today is day 5 of your novena. Pray today with trust.", nameless(AppLanguage.EN))
        assertEquals("Hoje é o dia 5 da novena. Reze hoje com confiança.", nameless(AppLanguage.PT))
        // Nothing in progress: nothing to say.
        assertNull(pick(NoticeType.NOVENA_DAY, d(2026, 11, 17)))
    }

    @Test fun novenaDayShowsTheOrdinalOpensTheRealDayAndAPrayedNovenaAsksNothing() {
        val joseph = NovenaRecipient.of(LocalizedText("Novena a San José", "St. Joseph Novena", "Novena a São José"))
        // A novena numbered from day 0: the third day is shown as «día 3» and opens day 2.
        val message = pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), NoticeContext(novena = NovenaNoticeData(joseph, 3, "novena-x", 2)))!!
        assertEquals("Novena: día 3", message.title)
        assertEquals(NovenaTarget("novena-x", 2), message.novena)
        // The free-text calendar has nothing to open but its destination.
        assertNull(pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), NoticeContext(novena = NovenaNoticeData(null, 5)))!!.novena)
        val blank = LocalizedText("", "", "")
        val novena = Novena("jose", LocalizedText("Novena a San José", "St. Joseph Novena", "Novena a São José"),
            blank, blank, blank, blank, blank, emptyList())
        // Prayed today: no notice data, so no notice, and the free-text calendar does not step in.
        val prayed = PathProgress(null, novena, 3, 9, null, null, false, null, novenaPrayedToday = true, novenaOpenDay = 4)
        assertNull(prayed.novenaNotice)
        assertNull(pick(NoticeType.NOVENA_DAY, d(2026, 11, 17), NoticeContext(novena = prayed.novenaNotice)))
        assertNull(prayed.copy(namelessNovenaDay = 5).novenaNotice)
        // Still pending: the notice names it and opens the real day.
        assertEquals(NovenaNoticeData(joseph, 3, "jose", 4), prayed.copy(novenaPrayedToday = false).novenaNotice)
        assertEquals(NovenaNoticeData(null, 5), PathProgress(null, null, null, null, null, null, false, 5).novenaNotice)
    }

    @Test fun everyCatalogNovenaGetsANameWithoutTheWordNovena() {
        val novenas = NovenaCatalog { File("src/main/assets/novenas/$it").inputStream() }.allNovenas
        assertTrue(novenas.size > 200)
        val names = novenas.mapNotNull { NovenaRecipient.of(it.title) }
        assertTrue("most novenas are named", names.size > novenas.size * 9 / 10)
        names.forEach { n -> listOf(n.es, n.en, n.pt).forEach {
            assertFalse(it, it.contains("novena", ignoreCase = true)); assertTrue(it.isNotBlank()) } }
    }

    @Test fun holyDaysOfObligationOnlyWhenChosen() {
        val eve = d(2026, 12, 7) // Immaculate Conception 2026 is a Tuesday.
        assertNull("off unless the person ticks it", pick(NoticeType.HOLY_DAY_OF_OBLIGATION, eve))
        assertFalse(NoticeSelector.occurs(NoticeType.HOLY_DAY_OF_OBLIGATION, eve, notices, none))
        val chosen = NoticeContext(obligationDays = setOf("immaculate_conception"))
        val message = pick(NoticeType.HOLY_DAY_OF_OBLIGATION, eve, chosen)!!
        assertEquals("holy_day_of_obligation.immaculate_conception", message.key)
        assertEquals("Víspera de precepto", message.title)
        assertNull("other days stay silent", pick(NoticeType.HOLY_DAY_OF_OBLIGATION, d(2026, 10, 31), chosen))
        // A rubrical transfer is not announced as a day of precept (2024: kept on Monday 9 December).
        assertNull(pick(NoticeType.HOLY_DAY_OF_OBLIGATION, d(2024, 12, 8), chosen))
        // Ascension moved to Sunday by the person's rules is left to the Sunday notice.
        val ascension = NoticeContext(CalendarRules(ascensionOnSunday = true), setOf("ascension"))
        assertNull(pick(NoticeType.HOLY_DAY_OF_OBLIGATION, d(2026, 5, 16), ascension))
        assertNotNull(pick(NoticeType.HOLY_DAY_OF_OBLIGATION, d(2026, 5, 13), NoticeContext(obligationDays = setOf("ascension"))))
    }

    @Test fun chooseWhetherTheObligationFollowsATransfer() {
        val type = NoticeType.HOLY_DAY_OF_OBLIGATION
        val off = NoticeContext(obligationDays = setOf("immaculate_conception"))
        val on = off.copy(obligationFollowTransfer = true)
        assertNull(ObligationDays.on(d(2024, 12, 8), on.rules, on.obligationDays, true))
        assertNull(pick(type, d(2024, 12, 7), on))
        assertTrue(pick(type, d(2024, 12, 7), off)!!.body.contains("9 de diciembre"))
        assertNull(pick(type, d(2024, 12, 8), off))
        assertEquals("Víspera de precepto", pick(type, d(2024, 12, 8), on)!!.title)
        for (year in listOf(2025, 2026)) {
            assertEquals(pick(type, d(year, 12, 7), off), pick(type, d(year, 12, 7), on))
        }

        // 2008: 19 March fell in Holy Week. The General Calendar keeps Saint Joseph on 15 March.
        val joseph = off.copy(obligationDays = setOf("st_joseph"))
        assertTrue(pick(type, d(2008, 3, 18), joseph)!!.body.contains("15 de marzo"))
        assertNull(pick(type, d(2008, 3, 14), joseph))
        assertEquals("holy_day_of_obligation.st_joseph",
            pick(type, d(2008, 3, 14), joseph.copy(obligationFollowTransfer = true))!!.key)
    }

    @Test fun fastingAndFridayNoticesRespectTheCalendarAndLocalChoice() {
        val type = NoticeType.FAST_ABSTINENCE
        for (year in 2026..2028) {
            val dates = listOf(LiturgicalCalendar.ashWednesday(year), LiturgicalCalendar.goodFriday(year))
            for (day in dates) {
                val message = pick(type, day.plusDays(-1))!!
                assertEquals("Mañana es día de ayuno y abstinencia", message.title)
                assertTrue(message.body.contains("18 años cumplidos hasta cumplir 59"))
                assertTrue(message.body.contains("desde los 14"))
            }
            assertEquals("Mañana es viernes: abstinencia de carne",
                pick(type, LiturgicalCalendar.ashWednesday(year).plusDays(1))!!.title)
            assertNull(pick(type, LiturgicalCalendar.sacredHeart(year).plusDays(-1),
                none.copy(fridayPenance = FridayPenance.MEAT)))
        }
        assertNull(pick(type, d(2022, 3, 24), none.copy(fridayPenance = FridayPenance.MEAT))) // Annunciation
        val ordinaryFridayEve = d(2026, 11, 12)
        assertNull(pick(type, ordinaryFridayEve))
        assertTrue(pick(type, ordinaryFridayEve, none.copy(fridayPenance = FridayPenance.OTHER))!!.title.contains("penitencia"))
        assertTrue(pick(type, ordinaryFridayEve, none.copy(fridayPenance = FridayPenance.MEAT))!!.title.contains("abstinencia"))
    }

    @Test fun weeklyAndMonthlyRemindersAndPlans() {
        assertEquals("sunday_mass", pick(NoticeType.SUNDAY_MASS, d(2026, 11, 21))!!.key) // Saturday
        assertNull(pick(NoticeType.SUNDAY_MASS, d(2026, 11, 22)))
        assertEquals("Un gesto de vuelta", pick(NoticeType.CONFESSION_GENTLE, d(2026, 12, 5))!!.title) // first Saturday
        assertNull(pick(NoticeType.CONFESSION_GENTLE, d(2026, 12, 12)))
        assertEquals(d(2026, 12, 5), NoticeSelector.nextOccurrence(NoticeType.CONFESSION_GENTLE, d(2026, 11, 17), notices, none))
        val plan = NoticeContext(plan = PlanNoticeData(LocalizedText("La Biblia en un año", "The Bible in a year", "A Bíblia em um ano"), 12))
        assertEquals("Plan: La Biblia en un año, día 12", pick(NoticeType.PLAN_DAY, d(2026, 11, 17), plan)!!.title)
        assertNull("a day already read is not announced",
            pick(NoticeType.PLAN_DAY, d(2026, 11, 17), plan.copy(plan = plan.plan!!.copy(doneToday = true))))
        assertEquals("PRAYERS", pick(NoticeType.EXAMEN_NIGHT, d(2026, 11, 17))!!.action)
    }

    @Test fun holyWeekAndTriduumGiveEachDayItsText() {
        assertEquals("holyweek_w1", pick(NoticeType.SEASON_WEEKLY, d(2026, 3, 29))!!.key) // Palm Sunday 2026
        assertEquals("holyweek_w4", pick(NoticeType.SEASON_WEEKLY, d(2026, 4, 1))!!.key)
        assertEquals("triduum_w2", pick(NoticeType.SEASON_WEEKLY, d(2026, 4, 3))!!.key) // Good Friday
    }
}
