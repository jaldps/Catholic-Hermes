package com.example.ui.screens

import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText

/**
 * Develop only reviewed local rubrics for listening. The stored prayer, displayed
 * text, sharing and progress remain untouched. Unknown variants fail closed.
 */
internal fun novenaNarrationText(id: String, language: AppLanguage, text: String): String {
    // The local edition only supplies two Rosary rubrics, not the mysteries
    // or their spoken formulas. The manual decade counters never expand audio.
    if (id == KNOTS_NOVENA_ID) return text
    val paragraphs = text.split(Regex("\\n\\s*\\n")).map(String::trim).filter(String::isNotEmpty)
    if (adoptedHistoricalBlocks(id, language, paragraphs) != null) return text
    val blocks = novenaCountBlocks(id, language, paragraphs)
    if (id == divineChildRitualId) {
        val at = reviewedDivineChildCycle(id, language, paragraphs) ?: return text
        if (blocks.size != 1 || blocks.single().paragraph != at) return text
        val formulas = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
            .map { commonPrayerText(it, language) }
        return (paragraphs.take(at) + formulas + paragraphs[at].substringAfterLast('\n')).joinToString("\n\n")
    }
    // These exact-body rules distinguish written controls from missing audio
    // formulas. Only their explicit edits run, even in a mixed sequence.
    if (hasReviewedSequence(id, language) || hasLot61Sequence(id, language) || hasLot62Sequence(id, language) || hasLot64Sequence(id, language)) {
        val rule = (when {
            hasReviewedSequence(id, language) -> reviewedSequence(id, language, paragraphs)
            hasLot61Sequence(id, language) -> lot61Sequence(id, language, paragraphs)
            hasLot62Sequence(id, language) -> lot62Sequence(id, language, paragraphs)
            else -> lot64Sequence(id, language, paragraphs)
        }) ?: return text
        if (blocks.isEmpty()) return text
        if (rule.edits.isEmpty() && rule.responses.isEmpty()) return text
        val edits = mutableMapOf<Int, List<String>>()
        for (edit in rule.edits) {
            edits[edit.at] = edit.codes.map { code ->
                val prayer = when (code) {
                    'F' -> CommonPrayer.OUR_FATHER
                    'H' -> CommonPrayer.HAIL_MARY
                    'G' -> CommonPrayer.GLORY_BE
                    else -> return text
                }
                commonPrayerText(prayer, language)
            }
            // Each Trinity invocation is already written. Develop only its
            // exact, locally attested final three-prayer rubric.
            if (id == "novena-a-san-pancracio" && hasLot64Sequence(id, language)) {
                val suffix = when (language) {
                    AppLanguage.ES -> " Padrenuestro, Avemaría, Gloria."
                    AppLanguage.EN -> " Our Father, Hail Mary, Glory Be."
                    AppLanguage.PT -> " Pai-Nosso, Ave-Maria, Glória."
                }
                val original = paragraphs[edit.at]
                if (edit.at !in 4..6 || !original.endsWith(suffix)) return text
                edits[edit.at] = listOf(original.removeSuffix(suffix)) + edits.getValue(edit.at)
            }
            // John Paul II: only the three common prayers are prescribed here.
            // The last line is a local, expressly optional chaplet instruction.
            // Keep it verbatim and do not add any chaplet steps.
            if (id == "novena-a-san-juan-pablo-ii" && hasLot62Sequence(id, language) && edit.at == 8) {
                val optional = when (language) {
                    AppLanguage.ES -> " (Opcional) Coronilla de la Divina Misericordia"
                    AppLanguage.EN -> " (Optional) Divine Mercy Chaplet"
                    AppLanguage.PT -> " (Opcional) Terço da Divina Misericórdia"
                }
                if (paragraphs[edit.at].substringAfterLast('\n') != optional) return text
                edits[edit.at] = edits.getValue(edit.at) + optional
            }
        }
        for (group in rule.responses) {
            val anchor = paragraphs[group.anchor]
            if (!anchor.endsWith(group.suffix)) return text
            val invocation = anchor.removeSuffix(group.suffix)
            // In Cecilia the response to Mary is already written. In the
            // Holy Name litany the anchor itself needs its response.
            if (group.alreadyWritten) edits[group.anchor] = listOf(invocation)
            for (i in group.first..group.last) {
                val local = if (i == group.anchor) invocation else paragraphs[i]
                edits[i] = listOf(local, group.response)
            }
        }
        return paragraphs.flatMapIndexed { i, p -> edits[i] ?: listOf(p) }.joinToString("\n\n")
    }
    if (blocks.isEmpty() || blocks.any { it.writtenParagraphs.isNotEmpty() }) return text
    fun tr(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(language)
    val pn = commonPrayerText(CommonPrayer.OUR_FATHER, language)
    val am = commonPrayerText(CommonPrayer.HAIL_MARY, language)
    val gl = commonPrayerText(CommonPrayer.GLORY_BE, language)
    if (hasReviewedResidualRitual(id, language)) {
        val rule = reviewedResidualRitual(id, language, paragraphs) ?: return text
        val expansions = rule.blocks.associate { block ->
            block.at to block.steps.map { step ->
                when (step) {
                    'F' -> pn
                    'H' -> am
                    'G' -> gl
                    else -> return text
                }
            }
        }
        return paragraphs.flatMapIndexed { i, paragraph ->
            expansions[i] ?: listOf(paragraph)
        }.joinToString("\n\n")
    }
    if (id == GIANNA_NOVENA_ID) {
        val rule = reviewedGiannaRitual(language, paragraphs) ?: return text
        if (blocks.map { it.paragraph } != rule.gloryAnchors + rule.hailAnchor ||
            blocks.map { it.steps.size } != listOf(1, 1, 3)) return text
        val localGlory = rule.writtenGlory.map { paragraphs[it] }
        return paragraphs.flatMapIndexed { i, paragraph ->
            when (i) {
                in rule.gloryAnchors -> localGlory
                rule.hailAnchor -> List(3) { am }
                else -> listOf(paragraph)
            }
        }.joinToString("\n\n")
    }
    reviewedFivePrayerCycleStart(id, language, paragraphs)?.let { start ->
        val block = blocks.singleOrNull() ?: return text
        if (block.paragraph != start + 2 || block.steps.size != 5) return text
        return (paragraphs.take(start) + listOf(pn, am, am, am, gl) +
            paragraphs.drop(start + 3)).joinToString("\n\n")
    }
    val editorial = reviewedEditorialRitual(id, language, paragraphs)
    val edits = mutableMapOf<Int, String>()
    // Reject a newly developed formula next to a previously reviewed rubric.
    // Punctuation and line-break differences must not cause double recitation.
    fun words(s: String) = s.lowercase().split(Regex("[^\\p{L}]+" )).filter(String::isNotEmpty)
    val openingWords = mapOf(
        tr("Padre nuestro", "Our Father", "Pai-Nosso") to words(pn).take(6),
        tr("Avemaría", "Hail Mary", "Ave-Maria") to words(am).take(5),
        tr("Gloria", "Glory Be", "Glória") to words(gl).take(3)
    )
    if (id != "novena-a-nuestra-senora-de-la-paz") {
        for (block in blocks) {
            val next = paragraphs.getOrNull(block.paragraph + 1) ?: continue
            val following = words(next)
            val prefixes = block.steps.mapNotNull { openingWords[it.substringBefore(" · ")] }.distinct()
            if (prefixes.any { following.size > it.size && following.take(it.size) == it }) return text
        }
    }
    fun repeatPrayer(prayer: String, count: Int) = List(count) { prayer }.joinToString("\n\n")
    fun commonSteps(block: NovenaCountBlock): String? {
        val formulas = block.steps.map { name ->
            when (name) {
                tr("Padre nuestro", "Our Father", "Pai-Nosso") -> pn
                tr("Avemaría", "Hail Mary", "Ave-Maria") -> am
                tr("Gloria", "Glory Be", "Glória") -> gl
                else -> return null
            }
        }
        return formulas.joinToString("\n\n")
    }
    // Chiquinquirá explicitly prescribes three Hail Marys before the
    // remaining directions. Do not infer or generate an entire rosary.
    editorial?.hailRubric?.let { at ->
        val block = blocks.singleOrNull() ?: return text
        if (block.paragraph != at || block.steps != List(3) { tr("Avemaría", "Hail Mary", "Ave-Maria") }) return text
        val remaining = paragraphs[at].substringAfter(". ")
        return paragraphs.flatMapIndexed { i, paragraph ->
            when (i) {
                editorial.attribution -> emptyList()
                at -> List(3) { am } + remaining
                else -> listOf(paragraph)
            }
        }.joinToString("\n\n")
    }
    // A packed rubric occupies exactly one paragraph. Keep every other
    // paragraph, including written invocations and intentions, in place.
    (reviewedPackedCycleParagraph(id, language, paragraphs)
        ?: reviewedAdditionalPackedCycleParagraph(id, language, paragraphs))?.let { at ->
        val block = blocks.singleOrNull() ?: return text
        if (block.paragraph != at) return text
        val developed = commonSteps(block) ?: return text
        return paragraphs.mapIndexedNotNull { i, paragraph ->
            when (i) {
                editorial?.attribution -> null
                at -> developed
                else -> paragraph
            }
        }.joinToString("\n\n")
    }
    // Suffix removal is only used after the exact rubric/count has matched.
    fun invocationBody(value: String): String? {
        val suffix = Regex(" (?:\\((?:3 veces|3 vezes|3 times|repeat 3 times|repeat this three times|x3|Repeat three times|decir 3 veces|10 veces|10 times|10 vezes)\\)\\.?|– 3 times\\.)$")
        val body = value.replace(suffix, "").trim()
        return body.takeIf { it != value && it.isNotBlank() }
    }
    // Supplemental cycles are only developed if the counter accepted the
    // exact body AND its independent legacy invocation (if any).
    val supplemental = reviewedSupplementalCycle(id, language, paragraphs)
    val supplementalEnd = supplemental?.rule?.start?.plus(2)?.takeIf { end ->
        blocks.any { it.paragraph == end && it.steps == listOf(
            tr("Padre nuestro", "Our Father", "Pai-Nosso"),
            tr("Avemaría", "Hail Mary", "Ave-Maria"),
            tr("Gloria", "Glory Be", "Glória")) }
    }
    if (supplementalEnd != null) {
        edits[supplementalEnd - 2] = pn
        edits[supplementalEnd - 1] = am
        edits[supplementalEnd] = gl
    }
    val legacyBlocks = blocks.filterNot { it.paragraph == supplementalEnd }
    if (legacyBlocks.isEmpty() && supplementalEnd != null) {
        return paragraphs.mapIndexed { i, paragraph -> edits[i] ?: paragraph }.joinToString("\n\n")
    }
    when (id) {
        "novena-a-la-medalla-milagrosa" -> for (block in blocks) {
            val i = block.paragraph
            val response = invocationBody(paragraphs[i]) ?: return text
            val verse = paragraphs[i - 1]
            edits[i - 1] = repeatPrayer(verse.removePrefix("V. ") + " " + response.removePrefix("R. "), block.steps.size)
            edits[i] = ""
        }
        "novena-a-san-felipe-neri", "novena-a-san-juan-de-dios",
        "novena-a-san-luis-maria-de-montfort", "novena-a-san-roque",
        "novena-a-santa-bernardita", "novena-a-san-judas-tadeo",
        "novena-de-abandono" -> for (block in legacyBlocks) {
            val body = invocationBody(paragraphs[block.paragraph]) ?: return text
            if (paragraphs.getOrNull(block.paragraph + 1) == body) return text
            edits[block.paragraph] = repeatPrayer(body, block.steps.size)
        }
        "novena-a-san-andres-avelino", "novena-a-cristo-rey",
        "novena-a-san-juan-diego", "novena-a-san-martin-de-tours",
        "novena-a-la-preciosa-sangre", "novena-a-la-santa-cruz",
        "novena-a-la-virgen-de-los-desamparados", "novena-a-los-martires-ingleses",
        "novena-a-los-santos-cosme-y-damian", "novena-a-los-santos-felipe-y-santiago",
        "novena-a-los-santos-inocentes", "novena-a-maria-auxiliadora",
        "novena-a-nuestra-senora-de-champion", "novena-a-nuestra-senora-de-czestochowa",
        "novena-a-san-esteban", "novena-a-san-vicente-ferrer",
        "novena-a-nuestra-senora-de-la-buena-salud" -> for (block in blocks) {
            val i = block.paragraph
            edits[i - 2] = pn
            edits[i - 1] = am
            edits[i] = gl
        }
        "novena-de-la-presentacion-de-la-virgen-maria" -> {
            for (block in blocks.dropLast(1)) edits[block.paragraph] = am
            val i = blocks.last().paragraph
            edits[i - 2] = pn
            edits[i - 1] = am
            edits[i] = gl
        }
        "novena-a-santa-brigida-de-suecia", "novena-a-san-sebastian",
        "novena-al-corazon-sagrado-de-jesus", "novena-a-la-beata-chiara-badano",
        "novena-a-nuestra-senora-de-suyapa",
        "novena-a-santa-teresita-del-nino-jesus" -> for (block in blocks) {
            edits[block.paragraph] = commonSteps(block) ?: return text
        }
        "novena-a-nuestra-senora-de-la-paz" -> {
            // The source already writes one full formula after each triple rubric.
            val localFather = tr(
                "Padre nuestro, que estás en el cielo, santificado sea tu Nombre; venga a nosotros tu reino; hágase tu voluntad en la tierra como en el cielo. Danos hoy nuestro pan de cada día; perdona nuestras ofensas, como también nosotros perdonamos a los que nos ofenden; no nos dejes caer en la tentación, y líbranos del mal. Amén.",
                "Our Father, Who art in heaven, hallowed be Thy name; Thy kingdom come; Thy will be done on earth as it is in heaven. Give us this day our daily bread; and forgive us our trespasses as we forgive those who trespass against us; and lead us not into temptation, but deliver us from evil. Amen.",
                "Pai nosso que estais nos céus, santificado seja o vosso nome; venha a nós o vosso reino; seja feita a vossa vontade, assim na terra como no céu. O pão nosso de cada dia nos dai hoje; perdoai-nos as nossas ofensas, assim como nós perdoamos a quem nos tem ofendido; e não nos deixeis cair em tentação, mas livrai-nos do mal. Amém.")
            val localHail = tr(
                "Dios te salve, María, llena eres de gracia, el Señor es contigo. Bendita tú eres entre todas las mujeres, y bendito es el fruto de tu vientre, Jesús. Santa María, Madre de Dios, ruega por nosotros, pecadores, ahora y en la hora de nuestra muerte. Amén.",
                "Hail, Mary, full of grace, the Lord is with thee. Blessed art thou amongst women and blessed is the fruit of thy womb, Jesus. Holy Mary, Mother of God, pray for us sinners, now and at the hour of our death. Amen.",
                "Ave Maria, cheia de graça, o Senhor é convosco, bendita sois vós entre as mulheres, e bendito é o fruto do vosso ventre, Jesus. Santa Maria, Mãe de Deus, rogai por nós, pecadores, agora e na hora da nossa morte. Amém.")
            val formulas = listOf(localFather, localHail)
            if (blocks.size != 2) return text
            for ((index, block) in blocks.withIndex()) {
                val i = block.paragraph
                val formula = formulas[index]
                if (paragraphs.getOrNull(i + 1) != formula || paragraphs.getOrNull(i + 2) == formula) return text
                edits[i] = ""
                edits[i + 1] = repeatPrayer(formula, block.steps.size)
            }
        }
        "novena-del-rosario-de-54-dias" -> {
            // The exact initial Ave and the local Fatima formula were verified
            // by novenaCountBlocks. Expand only the named missing prayers.
            val intro = blocks.first().paragraph
            val localHail = paragraphs[intro].lines().drop(1).joinToString("\n") { it.trim() }
            edits[intro] = repeatPrayer(localHail, 3)
            for (block in blocks.drop(1)) {
                val i = block.paragraph
                val localFatima = paragraphs[i].lines().drop(4).joinToString("\n") { it.trim() }
                edits[i] = listOf(pn, repeatPrayer(localHail, 10), gl, localFatima).joinToString("\n\n")
            }
        }
        "novena-de-la-cuaresma-de-san-miguel" -> {
            val invocation = blocks[0].paragraph
            edits[invocation] = repeatPrayer(invocationBody(paragraphs[invocation]) ?: return text, 3)
            val lastAngel = blocks[1].paragraph
            for (i in lastAngel - 3..lastAngel) edits[i] = paragraphs[i] + "\n\n" + pn
        }
        "novena-de-navidad-de-san-andres" -> {
            // This devotion repeats the prayer, not its opening/closing signs of
            // the cross. Retain the local intention in each repetition.
            val block = blocks.single()
            val start = 2
            val expectedEnd = if (language == AppLanguage.PT) 4 else 5
            val expectedSize = if (language == AppLanguage.PT) 5 else 8
            val opening = tr("Bendita y alabada sea la hora y el momento en que el Hijo de Dios nació de la purísima Virgen María, a medianoche, en Belén, en medio de un frío penetrante.",
                "Hail and blessed be the hour and moment in which the Son of God was born of the most pure Virgin Mary, at midnight, in Bethlehem, in the piercing cold.",
                "Bendita e louvada seja a hora e o momento em que o Filho de Deus nasceu da puríssima Virgem Maria, à meia-noite, em Belém, no frio penetrante. Nessa hora, dignai-vos, eu vos suplico, ó meu Deus, ouvir minha oração e conceder meus desejos, pelos méritos de nosso Salvador Jesus Cristo e de sua bendita Mãe. Amém.")
            val intention = tr("(menciona tu petición aquí…)", "(mention request here…)", "(Mencione sua intenção.)")
            val petition = tr("En esa hora, dígnate, te lo suplico, oh Dios mío, escuchar mi oración y conceder mis deseos, $intention",
                "In that hour vouchsafe, I beseech Thee, O my God, to hear my prayer and grant my desires, $intention", intention)
            val closing = tr("por los méritos de nuestro Salvador Jesucristo y de Su Santísima Madre. Amén.",
                "through the merits of Our Savior Jesus Christ, and of His Blessed Mother. Amen.",
                "(Mencione sua intenção.)")
            if (paragraphs.size != expectedSize || block.paragraph != expectedEnd ||
                paragraphs[start] != opening || paragraphs[start + 1] != petition || paragraphs[expectedEnd - 1] != closing ||
                paragraphs.count { it.contains(intention) } != 1) return text
            val body = paragraphs.subList(start, expectedEnd).joinToString("\n\n")
            if (language != AppLanguage.PT && paragraphs.take(2) != paragraphs.takeLast(2)) return text
            edits[start] = repeatPrayer(body, block.steps.size)
            for (i in start + 1 until expectedEnd) edits[i] = ""
        }
        "novena-a-nuestra-senora-de-lourdes" -> {
            val block = blocks.single()
            val rubric = paragraphs[block.paragraph]
            val petition = rubric.substringAfter(". ", "")
            if (petition.isBlank()) return text
            edits[block.paragraph] = (commonSteps(block) ?: return text) + "\n\n" + petition
        }
        "novena-a-la-inmaculada-concepcion", "novena-a-la-virgen-de-los-dolores",
        "novena-a-nuestra-senora-de-la-esperanza", "novena-a-nuestra-senora-de-las-gracias",
        "novena-a-nuestra-senora-del-perpetuo-socorro", "novena-a-san-gerardo-mayela",
        "novena-a-san-miguel-arcangel",
        "novena-a-nuestra-senora-del-buen-suceso",
        "novena-a-santa-teresa-de-avila", "novena-a-san-rafael-arcangel", "novena-al-espiritu-santo-pentecostes",
        "novena-al-santo-rostro-de-jesus", "novena-al-beato-miguel-pro" -> for (block in blocks) {
            edits[block.paragraph] = commonSteps(block) ?: return text
        }
        "novena-de-alguinaldos" -> for ((index, block) in blocks.withIndex()) {
            val words = commonSteps(block) ?: return text
            if (language == AppLanguage.ES) {
                val suffix = "\n" + (aguinaldosSpanishRubrics.getOrNull(index) ?: return text)
                val paragraph = paragraphs[block.paragraph]
                if (!paragraph.endsWith(suffix)) return text
                val body = paragraph.removeSuffix(suffix)
                if (body.isBlank()) return text
                edits[block.paragraph] = body + "\n\n" + words
            } else edits[block.paragraph] = words
        }
        "novena-a-san-expedito", "novena-al-inmaculado-corazon-de-maria",
        "novena-al-nino-jesus-de-praga", "novena-del-santo-manto-de-san-jose",
        "novena-a-la-virgen-de-fatima" -> for (block in blocks) {
            val i = block.paragraph
            val words = commonSteps(block) ?: return text
            // Preserve the stated intention/purpose of longer instructions.
            val retainRubric = id != "novena-del-santo-manto-de-san-jose" || block == blocks.first()
            edits[i] = if (retainRubric) paragraphs[i] + "\n\n" + words else words
        }
        else -> {
            // The counter has already verified the entire approved local body.
            // Do not infer an expansion for any unreviewed ID/language.
            if (!hasReviewedClosingCycle(id, language)) return text
            val i = blocks.singleOrNull()?.paragraph ?: return text
            edits[i - 2] = pn
            edits[i - 1] = am
            edits[i] = gl
        }
    }
    return paragraphs.mapIndexed { i, paragraph -> edits[i] ?: paragraph }
        .filter(String::isNotEmpty).joinToString("\n\n")
}
