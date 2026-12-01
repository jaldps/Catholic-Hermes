package com.example.ui.screens

import android.content.Context
import com.example.data.models.RosaryMysteryType

/** Durable unfinished prayer state, independent of activity and tab lifetimes. */
internal object RosarySessionStore {
    private const val CHAPLET_ORDER_VERSION = 2

    private fun preferences(context: Context) = context.applicationContext.getSharedPreferences("unfinished_prayer_session", Context.MODE_PRIVATE)
    fun load(context: Context): RosarySession? {
        val p = preferences(context)
        if (!p.contains("rosary_step")) return null
        val mystery = p.getString("mystery", null)?.let { value -> RosaryMysteryType.values().firstOrNull { it.name == value } }
        val chapletId = p.getString("chaplet_id", null)?.takeIf { it.isNotEmpty() }
        val step = p.getInt("chaplet_step", 0).coerceAtLeast(0)
        val chapletStep = if (p.getInt("chaplet_order_version", 1) < CHAPLET_ORDER_VERSION) fromOriginalChapletOrder(chapletId, step) else step
        return RosarySession(
            devotion = Devotion.fromTab(p.getInt("devotion", 0)),
            mysterySelection = mystery?.let { MysterySelection.Picked(it) } ?: MysterySelection.ByDay,
            rosaryStep = p.getInt("rosary_step", 0).coerceAtLeast(0),
            mercyStep = p.getInt("mercy_step", 0).coerceAtLeast(0),
            instructionsOn = p.getBoolean("instructions", true),
            chapletId = chapletId,
            chapletStep = chapletStep
        )
    }
    fun save(context: Context, session: RosarySession, today: RosaryMysteryType) {
        preferences(context).edit()
            .putInt("devotion", session.devotion.tab)
            .putString("mystery", session.mysterySet(today).name)
            .putInt("rosary_step", session.rosaryStep)
            .putInt("mercy_step", session.mercyStep)
            .putBoolean("instructions", session.instructionsOn)
            .putString("chaplet_id", session.chapletId.orEmpty())
            .putInt("chaplet_step", session.chapletStep)
            .putInt("chaplet_order_version", CHAPLET_ORDER_VERSION)
            .apply()
    }

    /** Convert a pre-2.5.3 index to the same prayer after correcting the order of six chaplets. */
    internal fun fromOriginalChapletOrder(id: String?, step: Int): Int = when (id) {
        "estrella-mar-coronilla" -> beadByBead(step, first = 5, beads = 12, prayers = 3)
        "maximiliano-coronilla" -> beadByBead(step, first = 1, beads = 14, prayers = 2)
        "san-rafael-coronilla" -> beadByBead(step, first = 4, beads = 9, prayers = 2)
        "corona-san-miguel-raccolta" -> when {
            step !in 2..46 -> step
            (step - 2) % 5 == 4 -> step - 4 // The salutation now precedes the Our Father and three Hail Marys.
            else -> step + 1
        }
        "conversion-coronilla" -> when {
            step !in 5..64 -> step
            (step - 5) % 12 == 11 -> step - 11 // Hail Mary on the large bead.
            (step - 5) % 12 == 10 -> step - 9 // Mediatrix invocation on the large bead.
            else -> step + 2
        }
        "madre-eucaristia-coronilla" -> when (step) {
            in 6..7 -> 6
            in 8..17 -> step - 1
            // The old sequence omitted the second decade's small beads and duplicated openings.
            // Resume at its opening when the old step has no unambiguous equivalent.
            in 18..23 -> 18
            in 24..25 -> 42
            in 26..35 -> step + 5
            in 36..37 -> 54
            in 38..65 -> step + 4
            else -> step
        }
        else -> step
    }

    private fun beadByBead(step: Int, first: Int, beads: Int, prayers: Int): Int {
        val offset = step - first
        if (offset !in 0 until beads * prayers) return step
        return first + (offset % beads) * prayers + offset / beads
    }
}
