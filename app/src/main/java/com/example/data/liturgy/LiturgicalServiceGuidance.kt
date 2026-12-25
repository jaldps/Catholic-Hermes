package com.example.data.liturgy

import com.example.data.models.LocalizedText

/** Civil dates do not imply that an evening liturgy has already begun. */
object LiturgicalServiceGuidance {
    private val variantForm = Regex(
        """\b(vig[ií]l\p{L}*|alternativ\p{L}*|breve|shorter|short form|dawn|midnight|aurora|medianoche|meia[- ]noite)\b""",
        RegexOption.IGNORE_CASE
    )

    fun isGoodFriday(date: CalendarDate): Boolean = date == LiturgicalCalendar.easter(date.year).plusDays(-2)

    /** Source titles can also name the ordinary daytime form on special dates. */
    fun allowsOrdinaryGuide(date: CalendarDate, formLabel: String?, alternatives: Boolean): Boolean =
        !alternatives && (formLabel == null || !variantForm.containsMatchIn(formLabel)) && forDate(date) == null

    /** Celebrations whose Vigil Mass has readings of its own, by lectionary key. */
    private val ownVigil = setOf("christmas_day", "pentecost", "assumption", "john_baptist_nativity", "peter_and_paul")

    /**
     * The note for the evening of [date] when its Mass is usually the next day's: Saturdays and the eves of the holy days
     * of the general list. Null on Good Friday and Holy Saturday, and when [date] is itself a Sunday or a solemnity (which
     * evening Mass is said then depends on both days), except Christmas Eve, whose evening is always Christmas.
     */
    fun anticipatedMass(date: CalendarDate, rules: CalendarRules = CalendarRules()): LocalizedText? {
        val next = date.plusDays(1)
        val today = LiturgicalCalendar.dayInfo(date, rules)
        val tomorrow = LiturgicalCalendar.dayInfo(next, rules)
        val christmas = tomorrow.lectionaryKey == "christmas_day"
        if (today.season == LiturgicalSeason.TRIDUUM || !next.isSunday && !tomorrow.isUniversalHolyDayCandidate) return null
        val easterOctave = today.lectionaryKey.startsWith("easter_octave_day")
        if (!christmas && !easterOctave && (date.isSunday || today.rank == CelebrationRank.SOLEMNITY)) return null
        val base = if (next.isSunday) LocalizedText(
            "La Misa vespertina de hoy suele ser ya la del domingo.",
            "This evening's Mass is usually already the Sunday Mass.",
            "A Missa vespertina de hoje costuma já ser a do domingo."
        ) else LocalizedText(
            "La Misa vespertina de hoy suele ser ya la de mañana: ${tomorrow.title.es}.",
            "This evening's Mass is usually already tomorrow's: ${tomorrow.title.en}.",
            "A Missa vespertina de hoje costuma já ser a de amanhã: ${tomorrow.title.pt}."
        ).takeIf { christmas } ?: LocalizedText(
            // The general list; each bishops' conference keeps, moves or lifts these holy days.
            "Mañana: ${tomorrow.title.es}. Si es día de precepto en tu país, la Misa vespertina de hoy suele ser ya la de mañana.",
            "Tomorrow: ${tomorrow.title.en}. If it is a holy day of obligation in your country, this evening's Mass is usually already tomorrow's.",
            "Amanhã: ${tomorrow.title.pt}. Se for dia de preceito no seu país, a Missa vespertina de hoje costuma já ser a de amanhã."
        )
        if (tomorrow.lectionaryKey !in ownVigil && tomorrow.celebration.id !in ownVigil) return base
        return LocalizedText(
            base.es + " La Misa de la vigilia puede tener lecturas propias; aquí verás las del día.",
            base.en + " The Vigil Mass may have its own readings; here you will see those of the day.",
            base.pt + " A Missa da vigília pode ter leituras próprias; aqui você verá as do dia."
        )
    }

    fun forDate(date: CalendarDate): LocalizedText? {
        val easter = LiturgicalCalendar.easter(date.year)
        return when (date) {
            easter.plusDays(-7) -> LocalizedText(
                "El Domingo de Ramos comienza con la memoria de la entrada del Señor en Jerusalén y se proclama la Pasión. Consulta la forma de entrada que prepara tu parroquia.",
                "Palm Sunday begins by commemorating the Lord’s entry into Jerusalem, and the Passion is proclaimed. Check how your parish will celebrate the entrance.",
                "O Domingo de Ramos começa com a memória da entrada do Senhor em Jerusalém e inclui a proclamação da Paixão. Confira como sua paróquia vai celebrar a entrada."
            )
            easter.plusDays(-3) -> LocalizedText(
                "La Misa vespertina de la Cena del Señor inaugura el Triduo Pascual. La Misa Crismal tiene lecturas propias y puede celebrarse en otra fecha. Comprueba la celebración y el horario de tu parroquia.",
                "The evening Mass of the Lord’s Supper begins the Paschal Triduum. The Chrism Mass has its own readings and may take place on another date. Check your parish’s celebration and schedule.",
                "A Missa vespertina da Ceia do Senhor inicia o Tríduo Pascal. A Missa Crismal tem leituras próprias e pode ocorrer em outra data. Confira a celebração e o horário de sua paróquia."
            )
            easter.plusDays(-2) -> LocalizedText(
                "El Viernes Santo no se celebra Misa. La Celebración de la Pasión del Señor tiene lecturas propias. Consulta el horario de tu parroquia.",
                "Mass is not celebrated on Good Friday. The Celebration of the Passion of the Lord has its own readings. Check your parish schedule.",
                "Na Sexta-feira Santa não se celebra Missa. A Celebração da Paixão do Senhor tem leituras próprias. Confira o horário de sua paróquia."
            )
            easter.plusDays(-1) -> LocalizedText(
                "Sábado Santo. No se celebra Misa durante el día. La Vigilia Pascual tiene sus propias lecturas y se celebra después de caer la noche con vestiduras blancas. Se suceden el lucernario, la liturgia de la Palabra, la liturgia bautismal y la liturgia eucarística. Comprueba el horario parroquial.",
                "Holy Saturday. No Mass is celebrated during the day. The Easter Vigil has its own readings and takes place after nightfall with white vestments. The service of light is followed by the Liturgy of the Word, the Baptismal Liturgy and the Liturgy of the Eucharist. Check your parish schedule.",
                "Sábado Santo. Não se celebra Missa durante o dia. A Vigília Pascal tem leituras próprias e acontece depois de anoitecer, com paramentos brancos. O lucernário é seguido pela liturgia da Palavra, pela liturgia batismal e pela liturgia eucarística. Confira o horário paroquial."
            )
            CalendarDate(date.year, 12, 25) -> LocalizedText(
                "Navidad tiene formularios propios para la Misa de la vigilia, de la noche, de la aurora y del día. Consulta cuál se celebra en tu parroquia.",
                "Christmas has distinct readings for the Vigil Mass, Mass during the Night, Mass at Dawn and Mass during the Day. Check which Mass your parish is celebrating.",
                "O Natal tem formulários próprios para a Missa da Vigília, da Noite, da Aurora e do Dia. Confira qual Missa será celebrada em sua paróquia."
            )
            else -> null
        }
    }
}
