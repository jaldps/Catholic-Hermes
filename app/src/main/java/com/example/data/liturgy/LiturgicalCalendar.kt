package com.example.data.liturgy

import com.example.data.models.LocalizedText

/**
 * A calendar date, independent of time zone and of `java.time` (which needs
 * API 26 and this module targets minSdk 24).
 */
data class CalendarDate(val year: Int, val month: Int, val day: Int) {

    /** Days since 1970-01-01, via Howard Hinnant's `days_from_civil`. */
    fun toEpochDay(): Long {
        val y = if (month <= 2) year - 1 else year
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val mp = (month + 9) % 12
        val doy = (153 * mp + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era.toLong() * 146097L + doe.toLong() - 719468L
    }

    /** 1 = Monday … 7 = Sunday, matching ISO-8601. */
    val isoDayOfWeek: Int
        get() = ((toEpochDay() + 3).mod(7L) + 1).toInt()

    val isSunday: Boolean get() = isoDayOfWeek == 7
    val isFriday: Boolean get() = isoDayOfWeek == 5

    fun plusDays(days: Int): CalendarDate = fromEpochDay(toEpochDay() + days)

    operator fun compareTo(other: CalendarDate): Int =
        toEpochDay().compareTo(other.toEpochDay())

    companion object {
        /** Inverse of [toEpochDay] (`civil_from_days`). */
        fun fromEpochDay(epochDay: Long): CalendarDate {
            val z = epochDay + 719468L
            val era = (if (z >= 0) z else z - 146096L) / 146097L
            val doe = z - era * 146097L
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val y = yoe + era * 400
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = doy - (153 * mp + 2) / 5 + 1
            val m = if (mp < 10) mp + 3 else mp - 9
            return CalendarDate((if (m <= 2) y + 1 else y).toInt(), m.toInt(), d.toInt())
        }

        fun of(year: Int, month: Int, day: Int) = CalendarDate(year, month, day)
    }
}

enum class LiturgicalSeason(val displayName: LocalizedText) {
    ADVENT(LocalizedText("Adviento", "Advent", "Advento")),
    CHRISTMAS(LocalizedText("Navidad", "Christmas", "Natal")),
    ORDINARY_TIME(LocalizedText("Tiempo Ordinario", "Ordinary Time", "Tempo Comum")),
    LENT(LocalizedText("Cuaresma", "Lent", "Quaresma")),
    HOLY_WEEK(LocalizedText("Semana Santa", "Holy Week", "Semana Santa")),
    TRIDUUM(LocalizedText("Triduo Pascual", "Paschal Triduum", "Tríduo Pascal")),
    EASTER(LocalizedText("Tiempo de Pascua", "Easter", "Tempo Pascal"))
}

enum class LiturgicalColor(val hex: Long, val displayName: LocalizedText) {
    GREEN(0xFF2C6B3E, LocalizedText("Verde", "Green", "Verde")),
    VIOLET(0xFF5E2777, LocalizedText("Violeta", "Violet", "Violeta")),
    WHITE(0xFFD4AF37, LocalizedText("Blanco", "White", "Branco")),
    RED(0xFF9E1F27, LocalizedText("Rojo", "Red", "Vermelho")),
    ROSE(0xFFB85977, LocalizedText("Rosa", "Rose", "Rosa"))
}

enum class CelebrationRank(val displayName: LocalizedText) {
    SOLEMNITY(LocalizedText("Solemnidad", "Solemnity", "Solenidade")),
    FEAST(LocalizedText("Fiesta", "Feast", "Festa")),
    /** All Souls: a day of its own kind, ranked with the solemnities. */
    COMMEMORATION(LocalizedText("Conmemoración", "Commemoration", "Comemoração")),
    MEMORIAL(LocalizedText("Memoria", "Memorial", "Memória")),
    OPTIONAL_MEMORIAL(LocalizedText("Memoria opcional", "Optional memorial", "Memória facultativa")),
    SUNDAY(LocalizedText("Domingo", "Sunday", "Domingo")),
    FERIAL(LocalizedText("Feria", "Weekday", "Féria"))
}

enum class SundayCycle { A, B, C }

enum class WeekdayCycle(val displayName: LocalizedText) {
    I(LocalizedText("Año I", "Year I", "Ano I")),
    II(LocalizedText("Año II", "Year II", "Ano II"))
}

/** Explicit transfer rules; these do not identify a country or its obligations. */
data class CalendarRules(
    val epiphanyOnSunday: Boolean = false,
    val ascensionOnSunday: Boolean = false,
    val corpusChristiOnSunday: Boolean = false
)

/** Where a celebration identifier comes from (C01). */
enum class CelebrationSource {
    /** A day of the season: its id is the lectionary key of that feria or Sunday. */
    SEASON,
    /** A movable celebration of the Proper of Time (Easter, Ascension, Sacred Heart...). */
    PROPER_OF_TIME,
    /** One of the fixed days written in this file (`fixedDays`). */
    NATIVE_FIXED,
    /** A row of the imported General Roman sanctoral (`GeneralRomanSanctoral`). */
    GENERAL_ROMAN
}

/**
 * The identity of what is celebrated on a day, independent of any title or translation (C01).
 * [id] is the same in every language. A feria has a seasonal identity and no saint.
 */
data class CelebrationIdentity(val id: String, val source: CelebrationSource) {
    /** The key of the General Roman sanctoral (and of the saint profiles) for this celebration, if it has one. */
    val sanctoralKey: String? get() = when (source) {
        CelebrationSource.GENERAL_ROMAN -> id
        CelebrationSource.NATIVE_FIXED -> LiturgicalCalendar.sanctoralAliases[id]
        else -> null
    }
}

/** Everything the app needs to know about one day of the Church's year. */
data class LiturgicalDayInfo(
    val date: CalendarDate,
    val season: LiturgicalSeason,
    val color: LiturgicalColor,
    val rank: CelebrationRank,
    val title: LocalizedText,
    /** Week within the season; the 34-week count for Ordinary Time. */
    val weekOfSeason: Int,
    val liturgicalYear: Int,
    val sundayCycle: SundayCycle,
    val weekdayCycle: WeekdayCycle,
    /** Sundays only until a local calendar and obligation law are configured. */
    val isHolyDayOfObligation: Boolean,
    /** Universal Latin discipline; age, health and local adaptations apply. */
    val isFastDay: Boolean,
    /** CIC 1251; episcopal conferences may substitute under CIC 1253. */
    val isAbstinenceDay: Boolean,
    /** Stable key into the lectionary, e.g. `ot_30_sunday` or `christmas_day`. */
    val lectionaryKey: String,
    /** Canon 1246 list: a candidate, not a determination of local obligation. */
    val isUniversalHolyDayCandidate: Boolean = false,
    val calendarNeedsLocalConfirmation: Boolean = true,
    val permittedColors: Set<LiturgicalColor> = setOf(color),
    val optionalCelebrations: List<LocalizedText> = emptyList(),
    /**
     * C01: what is celebrated. [lectionaryKey] stays the key of the readings form: on a memorial it is often the
     * feria's key (28-I-2026 celebrates `thomas_aquinas_priest` with the readings `ot_3_day3`).
     */
    val celebration: CelebrationIdentity = CelebrationIdentity(lectionaryKey, CelebrationSource.SEASON),
    /** Ids of the admitted optional memorials, parallel to [optionalCelebrations]. They never replace the feria. */
    val optionalCelebrationIds: List<String> = emptyList(),
    /** The usual civil date of a celebration moved to this day by the calendar or by [CalendarRules]; null otherwise. */
    val transferredFrom: CalendarDate? = null
)

/**
 * Computes the principal celebrations of the contemporary General Roman Calendar.
 * This is not a historical calendar or a complete diocesan sanctoral calendar.
 * Defaults retain Epiphany on 6 January, Ascension on Thursday, and Corpus
 * Christi on Thursday. Explicit transfer rules may be supplied; language never
 * determines a jurisdiction. Local obligations and personal age requirements
 * must be confirmed separately (CIC 1246–1253).
 */
object LiturgicalCalendar {

    /** Gregorian Easter, by the Meeus/Jones/Butcher algorithm. */
    fun easter(year: Int): CalendarDate {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return CalendarDate(year, month, day)
    }

    /**
     * First Sunday of Advent: four Sundays before Christmas. Derived from the
     * weekday of 25 December rather than from a fixed date, so it is right
     * every year.
     */
    fun firstSundayOfAdvent(year: Int): CalendarDate {
        val christmas = CalendarDate(year, 12, 25)
        val dow = christmas.isoDayOfWeek
        // Advent IV is the Sunday falling on or before 24 December.
        val adventFour = christmas.plusDays(if (dow == 7) -7 else -dow)
        return adventFour.plusDays(-21)
    }

    fun epiphany(year: Int, rules: CalendarRules = CalendarRules()): CalendarDate {
        val januarySix = CalendarDate(year, 1, 6)
        if (!rules.epiphanyOnSunday) return januarySix
        val januaryTwo = CalendarDate(year, 1, 2)
        return januaryTwo.plusDays(7 - januaryTwo.isoDayOfWeek)
    }

    /** Monday exception applies only where Epiphany is transferred to Jan 7/8. */
    fun baptismOfTheLord(year: Int, rules: CalendarRules = CalendarRules()): CalendarDate {
        val epiphany = epiphany(year, rules)
        return if (rules.epiphanyOnSunday && epiphany.day >= 7) epiphany.plusDays(1)
        else epiphany.plusDays(7 - epiphany.isoDayOfWeek % 7)
    }

    fun ashWednesday(year: Int): CalendarDate = easter(year).plusDays(-46)
    fun palmSunday(year: Int): CalendarDate = easter(year).plusDays(-7)
    fun holyThursday(year: Int): CalendarDate = easter(year).plusDays(-3)
    fun goodFriday(year: Int): CalendarDate = easter(year).plusDays(-2)
    fun holySaturday(year: Int): CalendarDate = easter(year).plusDays(-1)
    fun divineMercySunday(year: Int): CalendarDate = easter(year).plusDays(7)
    fun ascension(year: Int, rules: CalendarRules = CalendarRules()): CalendarDate =
        easter(year).plusDays(if (rules.ascensionOnSunday) 42 else 39)
    fun pentecost(year: Int): CalendarDate = easter(year).plusDays(49)
    fun trinitySunday(year: Int): CalendarDate = easter(year).plusDays(56)
    fun corpusChristi(year: Int, rules: CalendarRules = CalendarRules()): CalendarDate =
        easter(year).plusDays(if (rules.corpusChristiOnSunday) 63 else 60)
    fun sacredHeart(year: Int): CalendarDate = easter(year).plusDays(68)
    fun immaculateHeart(year: Int): CalendarDate = easter(year).plusDays(69)

    /** Christ the King: the last Sunday of Ordinary Time, week 34. */
    fun christTheKing(year: Int): CalendarDate = firstSundayOfAdvent(year).plusDays(-7)

    /** Holy Family: the Sunday in the octave of Christmas, else 30 December. */
    fun holyFamily(year: Int): CalendarDate {
        val christmas = CalendarDate(year, 12, 25)
        val dow = christmas.isoDayOfWeek
        return if (dow == 7) CalendarDate(year, 12, 30) else christmas.plusDays(7 - dow)
    }

    /**
     * The liturgical year a date belongs to — it turns over at Advent, so
     * December dates belong to the following year's cycle.
     */
    fun liturgicalYearOf(date: CalendarDate): Int =
        if (date >= firstSundayOfAdvent(date.year)) date.year + 1 else date.year

    fun sundayCycleOf(liturgicalYear: Int): SundayCycle = when (liturgicalYear % 3) {
        1 -> SundayCycle.A
        2 -> SundayCycle.B
        else -> SundayCycle.C
    }

    /** Year I in odd liturgical years, Year II in even ones. */
    fun weekdayCycleOf(liturgicalYear: Int): WeekdayCycle =
        if (liturgicalYear % 2 == 1) WeekdayCycle.I else WeekdayCycle.II

    private fun weeksBetween(from: CalendarDate, to: CalendarDate): Int =
        ((to.toEpochDay() - from.toEpochDay()) / 7).toInt()

    // Fixed-date celebrations of solemnity or feast rank, keyed month/day.
    private data class Fixed(
        val title: LocalizedText,
        val rank: CelebrationRank,
        val color: LiturgicalColor,
        val obligation: Boolean = false,
        val key: String,
        val options: List<LocalizedText> = emptyList(),
        val colors: Set<LiturgicalColor> = setOf(color),
        val imported: Boolean = false,
        val optionKeys: List<String> = emptyList()
    ) {
        val source get() = if (imported) CelebrationSource.GENERAL_ROMAN else CelebrationSource.NATIVE_FIXED
        /** Keys parallel to [options], or this celebration alone. */
        val optionIds get() = if (options.isEmpty()) listOf(key) else optionKeys.ifEmpty { listOf(key) }
    }

    private val fixedDays: Map<Pair<Int, Int>, Fixed> = mapOf(
        1 to 1 to Fixed(
            LocalizedText("Santa María, Madre de Dios", "Mary, the Holy Mother of God", "Santa Maria, Mãe de Deus"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, obligation = true, key = "mary_mother_of_god"
        ),
        1 to 6 to Fixed(
            LocalizedText("Epifanía del Señor", "The Epiphany of the Lord", "Epifania do Senhor"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, obligation = true, key = "epiphany"
        ),
        2 to 2 to Fixed(
            LocalizedText("Presentación del Señor", "The Presentation of the Lord", "Apresentação do Senhor"),
            CelebrationRank.FEAST, LiturgicalColor.WHITE, key = "presentation"
        ),
        3 to 19 to Fixed(
            LocalizedText("San José, Esposo de la Virgen María", "Saint Joseph, Spouse of the Blessed Virgin Mary", "São José, Esposo da Virgem Maria"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, obligation = true, key = "st_joseph"
        ),
        3 to 25 to Fixed(
            LocalizedText("Anunciación del Señor", "The Annunciation of the Lord", "Anunciação do Senhor"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, key = "annunciation"
        ),
        6 to 24 to Fixed(
            LocalizedText("Natividad de San Juan Bautista", "The Nativity of Saint John the Baptist", "Natividade de São João Batista"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, key = "john_baptist_nativity"
        ),
        6 to 29 to Fixed(
            LocalizedText("San Pedro y San Pablo, Apóstoles", "Saints Peter and Paul, Apostles", "São Pedro e São Paulo, Apóstolos"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.RED, obligation = true, key = "peter_and_paul"
        ),
        8 to 6 to Fixed(
            LocalizedText("Transfiguración del Señor", "The Transfiguration of the Lord", "Transfiguração do Senhor"),
            CelebrationRank.FEAST, LiturgicalColor.WHITE, key = "transfiguration"
        ),
        8 to 15 to Fixed(
            LocalizedText("Asunción de la Virgen María", "The Assumption of the Blessed Virgin Mary", "Assunção da Virgem Maria"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, obligation = true, key = "assumption"
        ),
        9 to 14 to Fixed(
            LocalizedText("Exaltación de la Santa Cruz", "The Exaltation of the Holy Cross", "Exaltação da Santa Cruz"),
            CelebrationRank.FEAST, LiturgicalColor.RED, key = "holy_cross"
        ),
        11 to 1 to Fixed(
            LocalizedText("Todos los Santos", "All Saints", "Todos os Santos"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, obligation = true, key = "all_saints"
        ),
        11 to 2 to Fixed(
            LocalizedText("Conmemoración de los Fieles Difuntos", "The Commemoration of All the Faithful Departed", "Comemoração de Todos os Fiéis Defuntos"),
            CelebrationRank.COMMEMORATION, LiturgicalColor.VIOLET, key = "all_souls"
        ),
        12 to 8 to Fixed(
            LocalizedText("Inmaculada Concepción de María", "The Immaculate Conception of the Blessed Virgin Mary", "Imaculada Conceição de Maria"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, obligation = true, key = "immaculate_conception"
        ),
        12 to 25 to Fixed(
            LocalizedText("Natividad del Señor", "The Nativity of the Lord", "Natividade do Senhor"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, obligation = true, key = "christmas_day"
        ),
        12 to 26 to Fixed(
            LocalizedText("San Esteban, Protomártir", "Saint Stephen, First Martyr", "Santo Estêvão, Protomártir"),
            CelebrationRank.FEAST, LiturgicalColor.RED, key = "st_stephen"
        ),
        12 to 27 to Fixed(
            LocalizedText("San Juan, Apóstol y Evangelista", "Saint John, Apostle and Evangelist", "São João, Apóstolo e Evangelista"),
            CelebrationRank.FEAST, LiturgicalColor.WHITE, key = "st_john"
        ),
        12 to 28 to Fixed(
            LocalizedText("Santos Inocentes, Mártires", "The Holy Innocents, Martyrs", "Santos Inocentes, Mártires"),
            CelebrationRank.FEAST, LiturgicalColor.RED, key = "holy_innocents"
        )
    )

    private val additionalFixedDays = GeneralRomanSanctoral.fixed.groupBy { it.month to it.day }
    private val additionalLordFeasts = GeneralRomanSanctoral.fixed.filter { it.isLordFeast }.map { it.key }.toSet()

    /**
     * C01: fixed days written in this file whose date also has a row in the imported sanctoral under another key.
     * The native key stays the celebration id (readings, saved links and progress use it); this is the explicit
     * alias to the sanctoral and saint-profile key. `all_saints` uses the same key in both.
     */
    val sanctoralAliases: Map<String, String> = mapOf(
        "presentation" to "presentation_of_the_lord",
        "st_joseph" to "joseph_spouse_of_mary",
        "annunciation" to "annunciation_of_the_lord",
        "john_baptist_nativity" to "nativity_of_john_the_baptist",
        "peter_and_paul" to "peter_and_paul_apostles",
        "transfiguration" to "transfiguration_of_the_lord",
        "assumption" to "assumption_of_the_blessed_virgin_mary",
        "holy_cross" to "exaltation_of_the_holy_cross",
        "all_saints" to "all_saints",
        "all_souls" to "commemoration_of_all_the_faithful_departed",
        "immaculate_conception" to "immaculate_conception_of_the_blessed_virgin_mary",
        "st_stephen" to "stephen_the_first_martyr",
        "st_john" to "john_apostle",
        "holy_innocents" to "holy_innocents_martyrs"
    )

    /** C02: ids of the fixed-date celebrations (native and imported), as opposed to the Proper of Time. */
    val fixedCelebrationKeys: Set<String> by lazy {
        fixedDays.values.mapTo(HashSet()) { it.key } + GeneralRomanSanctoral.fixed.map { it.key }
    }

    /** C02: every id that identifies what [info] celebrates or admits: the celebration, its sanctoral key and the optional memorials. */
    fun celebrationIdsOf(info: LiturgicalDayInfo): Set<String> =
        setOfNotNull(info.celebration.id, info.celebration.sanctoralKey) + info.optionalCelebrationIds

    /**
     * C01, step 4: celebrations inscribed by a recent decree of the Dicastery for Divine Worship are not shown before
     * the civil year in which the decree was published (no decree gives another date of entry into force).
     * Saint Teresa of Calcutta: decree of 24-XII-2024, Prot. N. 703/24, published 11-II-2025.
     * Saint John Henry Newman: decree of 9-XI-2025, published 3-II-2026.
     * Earlier inscriptions (2018–2021) are not gated: a date before them shows them as if already inscribed.
     */
    internal val inscribedFromYear: Map<String, Int> = mapOf(
        "teresa_of_calcutta_virgin" to 2025,
        "john_henry_newman_priest" to 2026
    )

    private fun importedFixed(key: Pair<Int, Int>, year: Int): Fixed? {
        val entries = additionalFixedDays[key]?.filter { year >= (inscribedFromYear[it.key] ?: Int.MIN_VALUE) }
            ?.takeIf { it.isNotEmpty() } ?: return null
        val primary = entries.minBy { it.rank.ordinal }
        return Fixed(primary.title, primary.rank, primary.color, key = primary.key,
            options = entries.map { it.title }, colors = entries.map { it.color }.toSet(),
            imported = true, optionKeys = entries.map { it.key })
    }

    /** UNLYC 5, 60 and the proper March solemnity transfer rubrics. */
    private fun fixedTransfers(year: Int, rules: CalendarRules): Map<Pair<Int, Int>, CalendarDate> {
        val palm = palmSunday(year)
        val easter = easter(year)
        return mapOf(
            (1 to 6) to epiphany(year, rules),
            (3 to 19) to CalendarDate(year, 3, 19).let {
                when {
                    it >= palm && it < easter -> palm.plusDays(-1)
                    it.isSunday -> it.plusDays(1)
                    else -> it
                }
            },
            (3 to 25) to CalendarDate(year, 3, 25).let {
                when {
                    it >= palm && it <= easter.plusDays(7) -> easter.plusDays(8)
                    it.isSunday -> it.plusDays(1)
                    else -> it
                }
            },
            (12 to 8) to CalendarDate(year, 12, 8).let { if (it.isSunday) it.plusDays(1) else it },
            // General-calendar decree for concurrence with the Sacred Heart;
            // local patronal exceptions require the local calendar.
            (6 to 24) to CalendarDate(year, 6, 24).let {
                if (it == sacredHeart(year)) it.plusDays(-1) else it
            }
        )
    }

    internal fun transferredFixedDay(date: CalendarDate, rules: CalendarRules): CalendarDate? =
        fixedTransfers(date.year, rules)[date.month to date.day]?.takeIf { it != date }

    /** The usual date of the fixed celebration that [fixedFor] moved onto [date], if any. */
    private fun fixedTransferOrigin(date: CalendarDate, rules: CalendarRules): CalendarDate? =
        fixedTransfers(date.year, rules).entries.firstOrNull { it.value == date }
            ?.let { CalendarDate(date.year, it.key.first, it.key.second) }?.takeIf { it != date }

    /** The usual Thursday of Ascension or Corpus Christi when [rules] move it to Sunday. */
    private fun movableTransferOrigin(date: CalendarDate, key: String, rules: CalendarRules): CalendarDate? = when {
        key == "ascension" && rules.ascensionOnSunday -> ascension(date.year).takeIf { it != date }
        key == "corpus_christi" && rules.corpusChristiOnSunday -> corpusChristi(date.year).takeIf { it != date }
        else -> null
    }

    private fun fixedFor(date: CalendarDate, rules: CalendarRules): Fixed? {
        val transfers = fixedTransfers(date.year, rules)
        transfers.entries.firstOrNull { it.value == date }?.let { return fixedDays[it.key] }
        val key = date.month to date.day
        return if (key in transfers) null else fixedDays[key] ?: importedFixed(key, date.year)
    }

    private val ordinals = mapOf(
        1 to Triple("I", "1st", "1º"), 2 to Triple("II", "2nd", "2º"),
        3 to Triple("III", "3rd", "3º"), 4 to Triple("IV", "4th", "4º"),
        5 to Triple("V", "5th", "5º"), 6 to Triple("VI", "6th", "6º"),
        7 to Triple("VII", "7th", "7º")
    )

    private fun seasonSundayTitle(season: LiturgicalSeason, week: Int): LocalizedText {
        val roman = ordinals[week]?.first ?: week.toString()
        val english = ordinals[week]?.second ?: "${week}th"
        val portuguese = ordinals[week]?.third ?: "${week}º"
        return when (season) {
            LiturgicalSeason.ADVENT -> LocalizedText(
                "Domingo $roman de Adviento", "$english Sunday of Advent", "$portuguese Domingo do Advento"
            )
            LiturgicalSeason.LENT -> LocalizedText(
                "Domingo $roman de Cuaresma", "$english Sunday of Lent", "$portuguese Domingo da Quaresma"
            )
            LiturgicalSeason.EASTER -> LocalizedText(
                "Domingo $roman de Pascua", "$english Sunday of Easter", "$portuguese Domingo da Páscoa"
            )
            LiturgicalSeason.CHRISTMAS -> LocalizedText(
                "Domingo II después de Navidad", "Second Sunday after the Nativity", "Segundo Domingo depois do Natal"
            )
            else -> LocalizedText(
                "Domingo $week del Tiempo Ordinario",
                "${ordinalWordEnglish(week)} Sunday in Ordinary Time",
                "$week.º Domingo do Tempo Comum"
            )
        }
    }

    private fun ordinalEnglish(n: Int): String {
        val suffix = when {
            n % 100 in 11..13 -> "th"
            n % 10 == 1 -> "st"
            n % 10 == 2 -> "nd"
            n % 10 == 3 -> "rd"
            else -> "th"
        }
        return "$n$suffix"
    }

    /** The weekday's own name, also when the day admits an optional memorial: the Mass is the weekday's unless that is chosen. */
    fun weekdayTitleOf(date: CalendarDate, rules: CalendarRules = CalendarRules()): LocalizedText {
        val season = seasonOf(date, date.year, rules)
        return weekdayTitle(season, weekOfSeason(date, date.year, season, rules), date)
    }

    /** Weekdays that keep their Mass, with the saint at most commemorated: Lent, 17 to 24 December and the octave of Christmas. */
    fun keepsWeekdayMass(date: CalendarDate, season: LiturgicalSeason): Boolean = season == LiturgicalSeason.LENT ||
        (season == LiturgicalSeason.ADVENT && date.day >= 17) ||
        (season == LiturgicalSeason.CHRISTMAS && date.month == 12 && date.day >= 25)

    private fun weekdayTitle(season: LiturgicalSeason, week: Int, date: CalendarDate): LocalizedText {
        val dayEs = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")[date.isoDayOfWeek - 1]
        val dayEn = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")[date.isoDayOfWeek - 1]
        val dayPt = listOf("Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado", "Domingo")[date.isoDayOfWeek - 1]
        if (season == LiturgicalSeason.HOLY_WEEK) return LocalizedText(
            "$dayEs de Semana Santa", "$dayEn of Holy Week", "$dayPt da Semana Santa"
        )
        if (season == LiturgicalSeason.LENT && week == 0) return LocalizedText(
            "$dayEs después de Ceniza", "$dayEn after Ash Wednesday", "$dayPt depois das Cinzas"
        )
        if (season == LiturgicalSeason.CHRISTMAS) return LocalizedText(
            "$dayEs del tiempo de Navidad", "$dayEn of Christmas Time", "$dayPt do Tempo do Natal"
        )
        val seasonEs = season.displayName.es
        val seasonEn = season.displayName.en
        val seasonPt = season.displayName.pt
        // The Missal's own diction: "Saturday of the Thirty-first Week in
        // Ordinary Time", "Sábado de la semana XXXI del Tiempo Ordinario".
        val ordinary = season == LiturgicalSeason.ORDINARY_TIME
        return LocalizedText(
            "$dayEs de la semana ${romanNumeral(week)} " +
                if (ordinary || season == LiturgicalSeason.EASTER) "del $seasonEs" else "de $seasonEs",
            "$dayEn of the ${ordinalWordEnglish(week)} Week " + if (ordinary) "in $seasonEn" else "of $seasonEn",
            "$dayPt da ${week}.ª Semana " + if (season == LiturgicalSeason.LENT) "da $seasonPt" else "do $seasonPt"
        )
    }

    private fun romanNumeral(n: Int): String {
        val table = listOf(10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I")
        var left = n
        return buildString {
            for ((value, glyph) in table) while (left >= value) { append(glyph); left -= value }
        }
    }

    private fun ordinalWordEnglish(n: Int): String {
        val units = listOf("", "First", "Second", "Third", "Fourth", "Fifth", "Sixth", "Seventh", "Eighth", "Ninth")
        val teens = listOf("Tenth", "Eleventh", "Twelfth", "Thirteenth", "Fourteenth", "Fifteenth",
            "Sixteenth", "Seventeenth", "Eighteenth", "Nineteenth")
        val tensOrdinal = mapOf(2 to "Twentieth", 3 to "Thirtieth")
        val tens = mapOf(2 to "Twenty", 3 to "Thirty")
        return when {
            n < 10 -> units[n.coerceAtLeast(1)]
            n < 20 -> teens[n - 10]
            n % 10 == 0 -> tensOrdinal[n / 10] ?: ordinalEnglish(n)
            else -> (tens[n / 10]?.let { "$it-${units[n % 10].lowercase()}" }) ?: ordinalEnglish(n)
        }
    }

    /** C01: the seasonal identity of [date] (its feria or Sunday), ignoring sanctoral and movable celebrations. */
    private fun ferialIdentity(date: CalendarDate, year: Int, rules: CalendarRules): CelebrationIdentity {
        val season = seasonOf(date, year, rules)
        val key = lectionaryKey(season, weekOfSeason(date, year, season, rules), date, easter(year),
            firstSundayOfAdvent(year), baptismOfTheLord(year, rules), pentecost(year))
        return CelebrationIdentity(key, CelebrationSource.SEASON)
    }

    /** The full description of [date]. */
    fun dayInfo(date: CalendarDate, rules: CalendarRules = CalendarRules()): LiturgicalDayInfo {
        val year = date.year
        val liturgicalYear = liturgicalYearOf(date)
        val sundayCycle = sundayCycleOf(liturgicalYear)
        val weekdayCycle = weekdayCycleOf(liturgicalYear)

        val easter = easter(year)
        val ash = ashWednesday(year)
        val palm = palmSunday(year)
        val holyThu = holyThursday(year)
        val holySat = holySaturday(year)
        val pentecost = pentecost(year)
        val adventStart = firstSundayOfAdvent(year)
        val baptism = baptismOfTheLord(year, rules)

        // UNLYC 24: octave weekdays are celebrated as solemnities of the Lord.
        if (date > easter && date < easter.plusDays(7)) {
            val weekday = date.isoDayOfWeek - 1
            val es = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")[weekday]
            val en = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")[weekday]
            val pt = listOf("Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira", "Sábado")[weekday]
            return LiturgicalDayInfo(date, LiturgicalSeason.EASTER, LiturgicalColor.WHITE,
                CelebrationRank.SOLEMNITY, LocalizedText("$es de la octava de Pascua", "$en within the Octave of Easter", "$pt na Oitava da Páscoa"),
                1, liturgicalYear, sundayCycle, weekdayCycle, false, false, false, "easter_octave_day${date.isoDayOfWeek}",
                celebration = CelebrationIdentity("easter_octave_day${date.isoDayOfWeek}", CelebrationSource.PROPER_OF_TIME))
        }
        // Movable celebrations outrank the seasonal day they fall on.
        val fixedToday = fixedFor(date, rules)
        if (date == immaculateHeart(year) && fixedToday?.rank == CelebrationRank.MEMORIAL) {
            val heart = movableFor(date, year, rules)!!
            return heart.copy(rank = CelebrationRank.OPTIONAL_MEMORIAL,
                title = LocalizedText("Memorias opcionales: ${heart.title.es} / ${fixedToday.title.es}",
                    "Optional memorials: ${heart.title.en} / ${fixedToday.title.en}",
                    "Memórias facultativas: ${heart.title.pt} / ${fixedToday.title.pt}"), color = LiturgicalColor.GREEN)
                .toInfo(date, liturgicalYear, sundayCycle, weekdayCycle,
                    weekOfSeason(date, year, heart.season, rules))
                .copy(optionalCelebrations = listOf(heart.title, fixedToday.title),
                    permittedColors = setOf(LiturgicalColor.GREEN, LiturgicalColor.WHITE, fixedToday.color),
                    celebration = ferialIdentity(date, year, rules),
                    optionalCelebrationIds = listOf(heart.key, fixedToday.key))
        }
        movableFor(date, year, rules)?.takeUnless {
            it.rank == CelebrationRank.MEMORIAL && fixedToday?.rank in setOf(CelebrationRank.SOLEMNITY, CelebrationRank.FEAST, CelebrationRank.COMMEMORATION)
        }?.let { movable ->
            return movable.toInfo(
                date, liturgicalYear, sundayCycle, weekdayCycle,
                weekOfSeason = weekOfSeason(date, year, movable.season, rules)
            ).copy(
                celebration = CelebrationIdentity(movable.key, CelebrationSource.PROPER_OF_TIME),
                transferredFrom = movableTransferOrigin(date, movable.key, rules)
            )
        }

        // UNLYC precedence table: seasonal Sundays, Holy Week and the Easter
        // octave outrank fixed solemnities; feasts of saints also yield to Sundays.
        val season = seasonOf(date, year, rules)
        val protectedDay = (date >= palm && date <= easter.plusDays(7)) || date == ash ||
            (date.isSunday && season in setOf(LiturgicalSeason.ADVENT, LiturgicalSeason.LENT, LiturgicalSeason.EASTER))
        val lordFeasts = setOf("presentation", "transfiguration", "holy_cross") + additionalLordFeasts
        if (!protectedDay) {
            fixedToday?.takeUnless {
                date.isSunday && (it.rank in setOf(CelebrationRank.MEMORIAL, CelebrationRank.OPTIONAL_MEMORIAL) ||
                    (it.rank == CelebrationRank.FEAST && it.key !in lordFeasts))
            }?.let { original ->
                val privilegedWeekday = keepsWeekdayMass(date, season)
                val reduced = privilegedWeekday && original.rank in setOf(CelebrationRank.MEMORIAL, CelebrationRank.OPTIONAL_MEMORIAL)
                val fixed = if (reduced) original.copy(rank = CelebrationRank.OPTIONAL_MEMORIAL) else original
                val optional = fixed.rank == CelebrationRank.OPTIONAL_MEMORIAL
                val weekdayColor = when (season) {
                    LiturgicalSeason.LENT, LiturgicalSeason.ADVENT -> LiturgicalColor.VIOLET
                    LiturgicalSeason.CHRISTMAS, LiturgicalSeason.EASTER -> LiturgicalColor.WHITE
                    else -> LiturgicalColor.GREEN
                }
                return LiturgicalDayInfo(
                    date = date,
                    season = seasonOf(date, year, rules),
                    color = if (optional) weekdayColor else fixed.color,
                    rank = fixed.rank,
                    title = if (optional) LocalizedText(
                        "Memoria opcional: " + fixed.options.ifEmpty { listOf(fixed.title) }.joinToString(" / ") { it.es },
                        "Optional memorial: " + fixed.options.ifEmpty { listOf(fixed.title) }.joinToString(" / ") { it.en },
                        "Memória facultativa: " + fixed.options.ifEmpty { listOf(fixed.title) }.joinToString(" / ") { it.pt }
                    ) else fixed.title,
                    weekOfSeason = weekOfSeason(date, year, season, rules),
                    liturgicalYear = liturgicalYear,
                    sundayCycle = sundayCycle,
                    weekdayCycle = weekdayCycle,
                    isHolyDayOfObligation = date.isSunday,
                    isUniversalHolyDayCandidate = fixed.obligation,
                    isFastDay = false,
                    isAbstinenceDay = date.isFriday && fixed.rank != CelebrationRank.SOLEMNITY,
                    lectionaryKey = if (optional || fixed.rank == CelebrationRank.MEMORIAL)
                        lectionaryKey(season, weekOfSeason(date, year, season, rules), date, easter, adventStart, baptism, pentecost)
                        else fixed.key,
                    permittedColors = if (optional) fixed.colors + weekdayColor else setOf(fixed.color),
                    optionalCelebrations = if (optional) fixed.options.ifEmpty { listOf(fixed.title) } else emptyList(),
                    celebration = if (optional) ferialIdentity(date, year, rules)
                        else CelebrationIdentity(fixed.key, fixed.source),
                    optionalCelebrationIds = if (optional) fixed.optionIds else emptyList(),
                    transferredFrom = fixedTransferOrigin(date, rules)
                )
            }
        }

        val week = weekOfSeason(date, year, season, rules)

        val color = when {
            season == LiturgicalSeason.ADVENT && week == 3 && date.isSunday -> LiturgicalColor.ROSE
            season == LiturgicalSeason.LENT && week == 4 && date.isSunday -> LiturgicalColor.ROSE
            season == LiturgicalSeason.ADVENT || season == LiturgicalSeason.LENT -> LiturgicalColor.VIOLET
            season == LiturgicalSeason.HOLY_WEEK -> if (date == palm) LiturgicalColor.RED else LiturgicalColor.VIOLET
            season == LiturgicalSeason.TRIDUUM -> if (date == holyThu || date == holySat) LiturgicalColor.WHITE else LiturgicalColor.RED
            season == LiturgicalSeason.CHRISTMAS || season == LiturgicalSeason.EASTER -> LiturgicalColor.WHITE
            else -> LiturgicalColor.GREEN
        }

        val rank = when {
            season == LiturgicalSeason.TRIDUUM -> CelebrationRank.SOLEMNITY
            date.isSunday -> CelebrationRank.SUNDAY
            else -> CelebrationRank.FERIAL
        }

        val title = when {
            date == palm -> LocalizedText(
                "Domingo de Ramos en la Pasión del Señor",
                "Palm Sunday of the Passion of the Lord",
                "Domingo de Ramos na Paixão do Senhor"
            )
            date == holyThu -> LocalizedText(
                "Jueves Santo", "Holy Thursday", "Quinta-feira Santa"
            )
            date == holySat -> LocalizedText(
                "Sábado Santo", "Holy Saturday", "Sábado Santo"
            )
            season == LiturgicalSeason.HOLY_WEEK -> weekdayTitle(season, 0, date)
            date.isSunday -> seasonSundayTitle(season, week)
            else -> weekdayTitle(season, week, date)
        }

        return LiturgicalDayInfo(
            date = date,
            season = season,
            color = color,
            rank = rank,
            title = title,
            weekOfSeason = week,
            liturgicalYear = liturgicalYear,
            sundayCycle = sundayCycle,
            weekdayCycle = weekdayCycle,
            isHolyDayOfObligation = date.isSunday,
            isFastDay = date == ash,
            isAbstinenceDay = date == ash || date.isFriday,
            lectionaryKey = when (date) {
                holyThu -> "holy_thursday_evening"
                holySat -> "holy_saturday_no_daytime_mass"
                else -> lectionaryKey(season, week, date, easter, adventStart, baptism, pentecost)
            },
            permittedColors = if (color == LiturgicalColor.ROSE) setOf(LiturgicalColor.VIOLET, LiturgicalColor.ROSE) else setOf(color)
        )
    }

    private data class Movable(
        val title: LocalizedText,
        val rank: CelebrationRank,
        val color: LiturgicalColor,
        val season: LiturgicalSeason,
        val key: String,
        val obligation: Boolean = false,
        val fast: Boolean = false,
        val abstinence: Boolean = false
    ) {
        fun toInfo(
            date: CalendarDate,
            liturgicalYear: Int,
            sundayCycle: SundayCycle,
            weekdayCycle: WeekdayCycle,
            weekOfSeason: Int
        ) = LiturgicalDayInfo(
            date = date,
            season = season,
            color = color,
            rank = rank,
            title = title,
            weekOfSeason = weekOfSeason,
            liturgicalYear = liturgicalYear,
            sundayCycle = sundayCycle,
            weekdayCycle = weekdayCycle,
            isHolyDayOfObligation = date.isSunday,
            isUniversalHolyDayCandidate = obligation,
            isFastDay = fast,
            isAbstinenceDay = abstinence,
            lectionaryKey = key
        )
    }

    private fun movableFor(date: CalendarDate, year: Int, rules: CalendarRules): Movable? = when (date) {
        easter(year) -> Movable(
            LocalizedText("Domingo de Pascua de Resurrección", "Easter Sunday of the Resurrection of the Lord", "Domingo de Páscoa da Ressurreição"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, LiturgicalSeason.EASTER, "easter_sunday", obligation = true
        )
        goodFriday(year) -> Movable(
            LocalizedText("Viernes Santo de la Pasión del Señor", "Good Friday of the Passion of the Lord", "Sexta-feira Santa da Paixão do Senhor"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.RED, LiturgicalSeason.TRIDUUM, "good_friday",
            fast = true, abstinence = true
        )
        ashWednesday(year) -> Movable(
            LocalizedText("Miércoles de Ceniza", "Ash Wednesday", "Quarta-feira de Cinzas"),
            CelebrationRank.FERIAL, LiturgicalColor.VIOLET, LiturgicalSeason.LENT, "ash_wednesday",
            fast = true, abstinence = true
        )
        divineMercySunday(year) -> Movable(
            LocalizedText("Domingo de la Divina Misericordia", "Divine Mercy Sunday", "Domingo da Divina Misericórdia"),
            CelebrationRank.SUNDAY, LiturgicalColor.WHITE, LiturgicalSeason.EASTER, "divine_mercy", obligation = true
        )
        ascension(year, rules) -> Movable(
            LocalizedText("Ascensión del Señor", "The Ascension of the Lord", "Ascensão do Senhor"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, LiturgicalSeason.EASTER, "ascension", obligation = true
        )
        pentecost(year) -> Movable(
            LocalizedText("Pentecostés", "Pentecost Sunday", "Pentecostes"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.RED, LiturgicalSeason.EASTER, "pentecost", obligation = true
        )
        trinitySunday(year) -> Movable(
            LocalizedText("Santísima Trinidad", "The Most Holy Trinity", "Santíssima Trindade"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, LiturgicalSeason.ORDINARY_TIME, "trinity", obligation = true
        )
        corpusChristi(year, rules) -> Movable(
            LocalizedText("Santísimo Cuerpo y Sangre de Cristo", "The Most Holy Body and Blood of Christ", "Santíssimo Corpo e Sangue de Cristo"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, LiturgicalSeason.ORDINARY_TIME, "corpus_christi", obligation = true
        )
        sacredHeart(year) -> Movable(
            LocalizedText("Sagrado Corazón de Jesús", "The Most Sacred Heart of Jesus", "Sagrado Coração de Jesus"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, LiturgicalSeason.ORDINARY_TIME, "sacred_heart"
        )
        pentecost(year).plusDays(1) -> Movable(
            LocalizedText("María, Madre de la Iglesia", "Mary, Mother of the Church", "Maria, Mãe da Igreja"),
            CelebrationRank.MEMORIAL, LiturgicalColor.WHITE, LiturgicalSeason.ORDINARY_TIME, "mary_mother_of_church"
        )
        immaculateHeart(year) -> Movable(
            LocalizedText("Inmaculado Corazón de María", "The Immaculate Heart of the Blessed Virgin Mary", "Imaculado Coração de Maria"),
            CelebrationRank.MEMORIAL, LiturgicalColor.WHITE, LiturgicalSeason.ORDINARY_TIME, "immaculate_heart"
        )
        christTheKing(year) -> Movable(
            LocalizedText("Jesucristo, Rey del Universo", "Our Lord Jesus Christ, King of the Universe", "Nosso Senhor Jesus Cristo, Rei do Universo"),
            CelebrationRank.SOLEMNITY, LiturgicalColor.WHITE, LiturgicalSeason.ORDINARY_TIME, "christ_the_king", obligation = true
        )
        holyFamily(year) -> Movable(
            LocalizedText("Sagrada Familia de Jesús, María y José", "The Holy Family of Jesus, Mary and Joseph", "Sagrada Família de Jesus, Maria e José"),
            CelebrationRank.FEAST, LiturgicalColor.WHITE, LiturgicalSeason.CHRISTMAS, "holy_family"
        )
        baptismOfTheLord(year, rules) -> Movable(
            LocalizedText("Bautismo del Señor", "The Baptism of the Lord", "Batismo do Senhor"),
            CelebrationRank.FEAST, LiturgicalColor.WHITE, LiturgicalSeason.CHRISTMAS, "baptism_of_the_lord"
        )
        else -> null
    }

    fun seasonOf(date: CalendarDate, year: Int = date.year, rules: CalendarRules = CalendarRules()): LiturgicalSeason {
        val easter = easter(year)
        val ash = ashWednesday(year)
        val palm = palmSunday(year)
        val holyThu = holyThursday(year)
        val pentecost = pentecost(year)
        val adventStart = firstSundayOfAdvent(year)
        val baptism = baptismOfTheLord(year, rules)
        // Late-December Christmas must be tested before the Advent interval;
        // early-January Christmas ends with the Baptism under these rules.
        return when {
            date >= CalendarDate(year, 12, 25) -> LiturgicalSeason.CHRISTMAS
            date >= adventStart -> LiturgicalSeason.ADVENT
            date <= baptism -> LiturgicalSeason.CHRISTMAS
            date < ash -> LiturgicalSeason.ORDINARY_TIME
            date < palm -> LiturgicalSeason.LENT
            date < holyThu -> LiturgicalSeason.HOLY_WEEK
            date < easter -> LiturgicalSeason.TRIDUUM
            date <= pentecost -> LiturgicalSeason.EASTER
            else -> LiturgicalSeason.ORDINARY_TIME
        }
    }

    private fun weekOfSeason(date: CalendarDate, year: Int, season: LiturgicalSeason, rules: CalendarRules): Int {
        return when (season) {
            LiturgicalSeason.ADVENT ->
                weeksBetween(firstSundayOfAdvent(year), date) + 1

            LiturgicalSeason.LENT -> {
                // Lent's weeks are counted from the First Sunday, not from Ash
                // Wednesday, which sits in a short preparatory week.
                val firstSunday = ashWednesday(year).plusDays(4)
                if (date < firstSunday) 0 else weeksBetween(firstSunday, date) + 1
            }

            LiturgicalSeason.EASTER ->
                weeksBetween(easter(year), date) + 1

            LiturgicalSeason.ORDINARY_TIME -> ordinaryTimeWeek(date, year, rules)

            else -> 0
        }
    }

    /**
     * Ordinary Time runs in two stretches that share one 34-week count: the
     * first picks up after the Baptism of the Lord, the second is counted
     * backwards from week 34, which always starts at Christ the King.
     */
    private fun ordinaryTimeWeek(date: CalendarDate, year: Int, rules: CalendarRules): Int {
        val baptism = baptismOfTheLord(year, rules)
        val ash = ashWednesday(year)
        return if (date < ash) {
            // Week 1 is the week the Baptism closes; the next Sunday opens week 2.
            val sundayAfterBaptism = baptism.plusDays(7 - baptism.isoDayOfWeek % 7)
            if (date < sundayAfterBaptism) 1 else weeksBetween(sundayAfterBaptism, date) + 2
        } else {
            val king = christTheKing(year)
            // Sunday opens the week. Counting back from a weekday would floor
            // a partial week and incorrectly advance Monday–Saturday by one.
            val sunday = date.plusDays(-(date.isoDayOfWeek % 7))
            (34 - weeksBetween(sunday, king)).coerceIn(1, 34)
        }
    }

    private fun lectionaryKey(
        season: LiturgicalSeason,
        week: Int,
        date: CalendarDate,
        easter: CalendarDate,
        adventStart: CalendarDate,
        baptism: CalendarDate,
        pentecost: CalendarDate
    ): String {
        val dow = date.isoDayOfWeek
        val seasonSlug = when (season) {
            LiturgicalSeason.ADVENT -> "advent"
            LiturgicalSeason.CHRISTMAS -> "christmas"
            LiturgicalSeason.LENT -> "lent"
            LiturgicalSeason.HOLY_WEEK -> "holy_week"
            LiturgicalSeason.TRIDUUM -> "triduum"
            LiturgicalSeason.EASTER -> "easter"
            LiturgicalSeason.ORDINARY_TIME -> "ot"
        }
        return if (date.isSunday) "${seasonSlug}_${week}_sunday"
        else "${seasonSlug}_${week}_day$dow"
    }

    /** Today, in the device's own time zone. */
    fun today(): CalendarDate {
        val cal = java.util.Calendar.getInstance()
        return CalendarDate(
            cal.get(java.util.Calendar.YEAR),
            cal.get(java.util.Calendar.MONTH) + 1,
            cal.get(java.util.Calendar.DAY_OF_MONTH)
        )
    }
}
