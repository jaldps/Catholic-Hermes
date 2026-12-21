package com.example.ui.screens

import com.example.data.fidelity.FidelityStore
import com.example.data.local.NovenaDaySnapshotRow
import com.example.data.models.Novena
import com.example.data.repository.PlanProgress
import com.example.data.repository.PlanProgressMath
import com.example.data.repository.ReadingPlan
import com.example.data.repository.dayNumbers
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Today's rule of life: how many practices are kept and which ones are still open, in the rule's own order. */
data class HabitsToday(val done: Int, val total: Int, val pendingIds: List<String>) {
    val pending: Int get() = pendingIds.size
}

/** A reading plan that has begun and is not finished: [day] is today's day in it. */
data class PlanInProgress(val plan: ReadingPlan, val day: Int, val percent: Int)

/**
 * A novena with some days prayed and some still to pray, as every consumer reads it (Mi camino, the novena notice, the
 * widgets). [dayNumbers] are the novena's own day numbers, in its order: not always 1 to 9, not always consecutive.
 * [nextDay] is the real number of the first one not yet prayed, the day a link opens; [position] is its place among
 * [dayNumbers] (1-based), which only describes how far along the novena is («día 4 de 9»).
 *
 * [prayedToday] is the real number of a day whose completion is dated today, or null. A completion with no known date
 * (imported from the old records, `completedAt = 0`) is never «today».
 */
data class NovenaInProgress(
    val novena: Novena,
    val dayNumbers: List<Int>,
    val prayedDays: Set<Int>,
    val nextDay: Int,
    val prayedToday: Int? = null
) {
    val id: String get() = novena.id
    val total: Int get() = dayNumbers.size
    val prayed: Int get() = prayedDays.size
    val position: Int get() = dayNumbers.indexOf(nextDay) + 1
    /** The place of [prayedToday] among [dayNumbers], or null when nothing was prayed today. */
    val prayedTodayPosition: Int? get() = prayedToday?.let { dayNumbers.indexOf(it) + 1 }
    /** Today already has its day: nothing more is asked until tomorrow, though the next day may still be prayed now. */
    val doneForToday: Boolean get() = prayedToday != null
}

/**
 * What «Hoy en mi camino» shows. Pure rules over data the app already stores (habit completions, plan progress,
 * novena days): nothing here is saved, so nothing can drift from the screens that own the records.
 */
object MyPathSummaryMath {
    fun habitsToday(ruleIds: List<String>, keptToday: Set<String>): HabitsToday {
        val pending = ruleIds.filter { it !in keptToday }
        return HabitsToday(done = ruleIds.size - pending.size, total = ruleIds.size, pendingIds = pending)
    }

    /**
     * Consecutive days with at least one practice kept, counted back from today. A day that is still open does not
     * break the run: when nothing is kept yet today the count starts from yesterday, so the number never drops to zero
     * in the middle of the morning.
     */
    fun fidelityStreak(counts: Map<String, Int>, today: LocalDate): Int {
        fun kept(day: LocalDate) = (counts[FidelityStore.dateKey(day)] ?: 0) > 0
        var day = if (kept(today)) today else today.minusDays(1)
        var run = 0
        while (kept(day)) { run++; day = day.minusDays(1) }
        return run
    }

    /** Plans started and not completed, in the catalogue's order. */
    fun plansInProgress(plans: List<ReadingPlan>, progress: Map<String, PlanProgress>, todayEpochDay: Long): List<PlanInProgress> =
        plans.mapNotNull { plan ->
            val state = progress[plan.id] ?: return@mapNotNull null
            val start = state.startEpochDay ?: return@mapNotNull null
            if (state.done.count { it in 1..plan.totalDays } >= plan.totalDays) return@mapNotNull null
            PlanInProgress(
                plan = plan,
                day = PlanProgressMath.dayIndex(start, todayEpochDay, plan.totalDays),
                percent = PlanProgressMath.percent(state.done, plan.totalDays)
            )
        }

    /**
     * Novenas begun and not finished, the most recently started first; novenas with the same start (an unknown one
     * included) keep the catalogue's order, so the list never reshuffles while the reader prays.
     *
     * Days come from [daysPrayed] ([novenaDaysPrayed]: the day table, or the old bitmask and long-novena preferences
     * before their import), so the old sources, days beyond 31 and novenas whose days are not 1 to 9 keep working. Only
     * the novena's own day numbers count; a stray stored number is ignored and nothing stored is changed. A gap or a
     * pause leaves the novena in progress at its first missing day. A finished novena (every day prayed) is not in
     * progress, and an editorially suspended one keeps its stored days but is never offered here.
     *
     * [completedAt] gives each stored day its instant ([completionTimes]); with [today], a day dated today becomes
     * [NovenaInProgress.prayedToday]. Without [today] nothing is «today».
     */
    fun novenasInProgress(
        novenas: List<Novena>,
        daysPrayed: Map<String, Set<Int>>,
        startedOn: Map<String, Long>,
        completedAt: Map<String, Map<Int, Long>> = emptyMap(),
        today: LocalDate? = null,
        zone: ZoneId = ZoneId.systemDefault()
    ): List<NovenaInProgress> =
        novenas.mapNotNull { novena ->
            if (novena.editoriallySuspended()) return@mapNotNull null
            val required = novena.dayNumbers()
            val prayed = daysPrayed[novena.id].orEmpty().filterTo(linkedSetOf()) { it in required }
            if (required.isEmpty() || prayed.isEmpty()) return@mapNotNull null
            val next = required.firstOrNull { it !in prayed } ?: return@mapNotNull null
            val times = completedAt[novena.id].orEmpty()
            val prayedToday = today?.let { day ->
                prayed.filter { completionDay(times[it], zone) == day }.maxByOrNull { times[it] ?: 0L }
            }
            NovenaInProgress(novena, required, prayed, nextDay = next, prayedToday = prayedToday)
        }.sortedByDescending { startedOn[it.novena.id] ?: 0L }

    /**
     * The novena a notice or a widget leads with: the first, in [novenasInProgress]'s order, that still asks for a day
     * today; when every one was prayed today, the first. A novena prayed today therefore never hides another one.
     */
    fun leadingNovena(inProgress: List<NovenaInProgress>): NovenaInProgress? =
        inProgress.firstOrNull { !it.doneForToday } ?: inProgress.firstOrNull()

    /**
     * The local day of a stored completion, or null when its date is unknown (legacy rows store zero).
     *
     * Time zones: the app stores only the instant ([com.example.data.local.NovenaDayCompletionEntity.completedAt]),
     * not the zone it was marked in, so the day is read in the phone's current zone. After a trip a completion marked
     * near midnight may fall on the neighbouring day: «rezado hoy» can then show one day longer or shorter. Nothing is
     * rewritten, no completion is created or lost, and the order of the days never changes.
     */
    fun completionDay(completedAt: Long?, zone: ZoneId = ZoneId.systemDefault()): LocalDate? =
        completedAt?.takeIf { it > 0L }?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }

    /** The instant of every stored day, by novena, from the day table's snapshot (empty before the legacy import). */
    fun completionTimes(snapshot: List<NovenaDaySnapshotRow>): Map<String, Map<Int, Long>> =
        snapshot.filter { it.novenaId != null && it.dayNumber != null }
            .groupBy { it.novenaId!! }
            .mapValues { (_, rows) -> rows.associate { it.dayNumber!! to (it.completedAt ?: 0L) } }
}
