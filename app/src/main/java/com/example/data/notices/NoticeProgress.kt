package com.example.data.notices

import android.content.Context
import com.example.data.local.SanctaFidesDao
import com.example.data.local.SanctaFidesDatabase
import com.example.data.models.Novena
import com.example.data.prefs.UserPreferencesStore
import com.example.data.reminders.ReminderStore
import com.example.data.repository.NovenaCatalog
import com.example.data.repository.ReadingPlan
import com.example.data.repository.ReadingPlansCatalog
import com.example.ui.screens.DailyRule
import com.example.ui.screens.HabitsToday
import com.example.ui.screens.MyPathSummaryMath
import com.example.ui.screens.NovenaExtraDaysStore
import com.example.ui.screens.NovenaInProgress
import com.example.ui.screens.novenaDaysPrayed
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

/**
 * Today's progress as «Mi camino» computes it (same rules, same records): the novena and the reading plan in progress
 * and the habits kept. Read once, on demand, by the notice receiver and by the «Mi camino» widget; nothing is stored.
 *
 * [novena] is the novena the widget and the notice lead with ([MyPathSummaryMath.leadingNovena]): the first that still
 * asks for a day today, or, when every one was prayed today, the first. [novenaDay] is the ordinal shown (the day prayed
 * today when [novenaPrayedToday], else the next one) and [novenaOpenDay] the real number a tap opens.
 */
data class PathProgress(
    val habits: HabitsToday?,
    val novena: Novena?,
    val novenaDay: Int?,
    val novenaTotal: Int?,
    val plan: ReadingPlan?,
    val planDay: Int?,
    val planDoneToday: Boolean,
    /** A novena started from the Reminders screen by free text: its name is never shown. */
    val namelessNovenaDay: Int?,
    /** [novena] already has today's day: the line says so and no notice asks for another one today. */
    val novenaPrayedToday: Boolean = false,
    /** The real day number of [novena] that a tap opens (its first pending day), never marked by opening it. */
    val novenaOpenDay: Int? = null,
    /** Every novena in progress, in the stable order. */
    val novenas: List<NovenaInProgress> = emptyList()
) {
    /** Where a tap on the novena line goes, or null for none (the free-text novena opens «Mi camino»). */
    val novenaTarget: NovenaTarget?
        get() = novena?.let { n -> novenaOpenDay?.let { NovenaTarget(n.id, it) } }

    /**
     * What today's novena notice may say, or null when there is nothing to ask: a catalog novena prayed today asks
     * nothing more today (it never claims a second day), and the free-text calendar only speaks with no catalog
     * novena in progress, as before.
     */
    val novenaNotice: NovenaNoticeData?
        get() = when {
            novena != null -> if (novenaPrayedToday) null
                else NovenaNoticeData(NovenaRecipient.of(novena.title), novenaDay ?: 1, novena.id, novenaOpenDay)
            else -> namelessNovenaDay?.let { NovenaNoticeData(null, it) }
        }
    val planNotice: PlanNoticeData?
        get() = plan?.let { PlanNoticeData(it.title, planDay ?: 1, planDoneToday) }

    companion object {
        /** The summary of [inProgress] as the widgets and the notice read it. */
        fun lead(inProgress: List<NovenaInProgress>): Triple<NovenaInProgress?, Int?, Boolean> {
            val lead = MyPathSummaryMath.leadingNovena(inProgress) ?: return Triple(null, null, false)
            return Triple(lead, if (lead.doneForToday) lead.prayedTodayPosition else lead.position, lead.doneForToday)
        }
    }
}

object NoticeProgress {
    suspend fun load(
        context: Context,
        dao: SanctaFidesDao = SanctaFidesDatabase.getInstance(context.applicationContext).dao(),
        store: UserPreferencesStore = UserPreferencesStore(context.applicationContext),
        today: LocalDate = LocalDate.now(),
        zone: ZoneId = ZoneId.systemDefault(),
        novenas: () -> List<Novena>? = { runCatching { NovenaCatalog.default.allNovenas }.getOrNull() },
        plans: () -> List<ReadingPlan>? = { ReadingPlansCatalog.default.load() }
    ): PathProgress {
        val app = context.applicationContext
        val habits = runCatching {
            val kept = dao.getCompletionsForDate(today.toString()).first().map { it.habitId }.toSet()
            MyPathSummaryMath.habitsToday(DailyRule.habits.map { it.id }, kept)
        }.getOrNull()
        val inProgress = runCatching {
            val persisted = dao.novenaProgressOnce()
            val snapshot = dao.novenaDaySnapshot().first()
            val prayed = novenaDaysPrayed(persisted, snapshot, NovenaExtraDaysStore(app).all())
            MyPathSummaryMath.novenasInProgress(novenas().orEmpty(), prayed,
                persisted.filter { it.startDate > 0L }.associate { it.novenaId to it.startDate },
                MyPathSummaryMath.completionTimes(snapshot), today, zone)
        }.getOrNull().orEmpty()
        val (novena, novenaDay, prayedToday) = PathProgress.lead(inProgress)
        val plan = runCatching {
            val progress = store.planProgress.first()
            MyPathSummaryMath.plansInProgress(plans().orEmpty(), progress, today.toEpochDay()).firstOrNull()
                ?.let { it to (it.day in progress[it.plan.id]?.done.orEmpty()) }
        }.getOrNull()
        val nameless = if (novena != null) null else runCatching {
            ReminderStore(app).novena.first()?.takeIf { it.isActive(today.toEpochDay()) }?.dayNumber(today.toEpochDay())
        }.getOrNull()
        return PathProgress(habits, novena?.novena, novenaDay, novena?.total, plan?.first?.plan, plan?.first?.day,
            plan?.second ?: false, nameless, prayedToday, novena?.nextDay, inProgress)
    }
}
