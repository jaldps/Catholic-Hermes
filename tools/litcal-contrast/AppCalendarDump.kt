// C04 (docs/projects/vida-catolica): development-only dump of Catholic1's own calendar for one civil year.
// It is compiled on a workstation with the Kotlin compiler, never by Gradle, and never enters the APK.
// Output: one TSV row per day, identifiers and ranks only (no titles), for tools/litcal-contrast/contrast.py.
import com.example.data.liturgy.CalendarDate
import com.example.data.liturgy.CalendarRules
import com.example.data.liturgy.LiturgicalCalendar

fun main(args: Array<String>) {
    require(args.size == 4) { "usage: <civil year> <epiphanyOnSunday> <ascensionOnSunday> <corpusChristiOnSunday>" }
    val year = args[0].toInt()
    val rules = CalendarRules(args[1].toBooleanStrict(), args[2].toBooleanStrict(), args[3].toBooleanStrict())
    fun iso(d: CalendarDate) = "%04d-%02d-%02d".format(d.year, d.month, d.day)
    println("#catholic1-dump\tv1\t$year\t${rules.epiphanyOnSunday}\t${rules.ascensionOnSunday}\t${rules.corpusChristiOnSunday}")
    var date = CalendarDate(year, 1, 1)
    while (date.year == year) {
        val x = LiturgicalCalendar.dayInfo(date, rules)
        println(listOf(
            iso(date), x.celebration.id, x.celebration.source.name, x.celebration.sanctoralKey ?: "",
            x.rank.name, x.optionalCelebrationIds.joinToString("|"), x.transferredFrom?.let(::iso) ?: "",
            x.lectionaryKey, x.isSundayLike()
        ).joinToString("\t"))
        date = date.plusDays(1)
    }
}

private fun com.example.data.liturgy.LiturgicalDayInfo.isSundayLike(): String = if (date.isSunday) "1" else "0"
