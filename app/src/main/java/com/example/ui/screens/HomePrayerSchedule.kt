package com.example.ui.screens

import android.content.Context
import androidx.compose.runtime.mutableIntStateOf
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.SeasonalMarianPrayer
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import java.time.LocalDate

/**
 * «Oración del momento» on Home (owner, December 2026): the morning ritual from 04:00, the Angelus at
 * 06:00, 12:00 and 18:00 (Regina Caeli in Eastertide), the Divine Mercy chaplet at 15:00 and the
 * traditional night ritual from 20:00.
 */
internal enum class HomePrayerSlot(val clockHour: Int, val testTag: String) {
    MORNING_RITUAL(4, "home_morning_prayers_tile"),
    ANGELUS_MORNING(6, "home_angelus_tile"),
    ANGELUS_NOON(12, "home_angelus_tile"),
    CHAPLET(15, "home_chaplet_tile"),
    ANGELUS_EVENING(18, "home_angelus_tile"),
    NIGHT_RITUAL(20, "home_night_prayers_tile");

    val isAngelus get() = this == ANGELUS_MORNING || this == ANGELUS_NOON || this == ANGELUS_EVENING
}

/** The «Ahora» and «Después» rows. */
internal data class HomePrayerMoment(val now: HomePrayerSlot, val next: HomePrayerSlot) {
    /** The «Después» row's tag; two Angelus rows (06:00 then 12:00) never share one. */
    val nextTag: String get() = if (next.testTag == now.testTag) "${next.testTag}_next" else next.testTag

    /**
     * After the 06:00 Angelus the morning ritual not yet opened is still due today: its «Después» row says
     * so («Pendiente hoy») instead of showing 04:00, an hour already past.
     */
    val nextPendingToday: Boolean get() = now == HomePrayerSlot.ANGELUS_MORNING && next == HomePrayerSlot.MORNING_RITUAL
}

/** Opening Orar › Mañana counts as opening the morning ritual only in the morning, 04:00–11:59. */
internal fun morningRitualCountsAt(hour: Int): Boolean = hour in 4..11

/**
 * The slots for [hour] (0–23). Between 06:00 and 11:59 the morning ritual, until it has been opened today
 * ([morningRitualOpenedToday]), stays as «Después» after the Angelus instead of the 12:00 Angelus.
 */
internal fun homePrayerMoment(hour: Int, morningRitualOpenedToday: Boolean): HomePrayerMoment = when (hour) {
    in 4..5 -> HomePrayerMoment(HomePrayerSlot.MORNING_RITUAL, HomePrayerSlot.ANGELUS_MORNING)
    in 6..11 -> HomePrayerMoment(
        HomePrayerSlot.ANGELUS_MORNING,
        if (morningRitualOpenedToday) HomePrayerSlot.ANGELUS_NOON else HomePrayerSlot.MORNING_RITUAL
    )
    in 12..14 -> HomePrayerMoment(HomePrayerSlot.ANGELUS_NOON, HomePrayerSlot.CHAPLET)
    in 15..17 -> HomePrayerMoment(HomePrayerSlot.CHAPLET, HomePrayerSlot.ANGELUS_EVENING)
    in 18..19 -> HomePrayerMoment(HomePrayerSlot.ANGELUS_EVENING, HomePrayerSlot.NIGHT_RITUAL)
    // 20:00–03:59
    else -> HomePrayerMoment(HomePrayerSlot.NIGHT_RITUAL, HomePrayerSlot.MORNING_RITUAL)
}

internal val nightRitualTitle = LocalizedText("Ritual de la noche", "Night ritual", "Ritual da noite")

/** The row's title; the Angelus follows the season (Regina Caeli in Eastertide). */
internal fun homePrayerTitle(slot: HomePrayerSlot, date: CalendarDate, language: AppLanguage): String {
    fun pick(es: String, en: String, pt: String) = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
    return when (slot) {
        HomePrayerSlot.MORNING_RITUAL -> pick("Ritual de la mañana", "Morning ritual", "Ritual da manhã")
        HomePrayerSlot.ANGELUS_MORNING, HomePrayerSlot.ANGELUS_NOON, HomePrayerSlot.ANGELUS_EVENING ->
            SeasonalMarianPrayer.forDate(date).title.get(language)
        HomePrayerSlot.CHAPLET -> pick("Coronilla de la Misericordia", "Divine Mercy Chaplet", "Terço da Divina Misericórdia")
        HomePrayerSlot.NIGHT_RITUAL -> nightRitualTitle.get(language)
    }
}

/**
 * Whether the morning ritual was opened today: one device-local date, no personal content. Home reads
 * [version] so it recomposes as soon as the ritual is opened.
 */
internal object MorningRitualLog {
    private const val FILE = "morning_ritual"
    private const val KEY = "opened_on"
    val version = mutableIntStateOf(0)

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun markOpened(context: Context, date: LocalDate = LocalDate.now()) {
        val day = date.toString()
        val prefs = prefs(context)
        if (prefs.getString(KEY, null) == day) return
        prefs.edit().putString(KEY, day).apply()
        version.intValue++
    }

    fun openedOn(context: Context, date: LocalDate): Boolean = prefs(context).getString(KEY, null) == date.toString()
}
