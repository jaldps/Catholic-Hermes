package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import java.security.MessageDigest

/** A manual aid for a reviewed rubric, not a replacement or expansion of the prayer text. */
internal data class NovenaCountBlock(
    val paragraph: Int,
    val steps: List<String>,
    val writtenParagraphs: List<Int> = emptyList()
)

/** Include the actual text and rubric structure, not just a process-local hashCode. */
internal fun novenaCounterIdentity(id: String, language: AppLanguage, day: Int, text: String, blocks: List<NovenaCountBlock>): String =
    MessageDigest.getInstance("SHA-256").digest(listOf(id, language.code, day.toString(), text, blocks.toString())
        .joinToString("\u0000").toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }

internal fun restoreNovenaCounts(saved: List<String>, identity: String, blocks: List<NovenaCountBlock>): IntArray? {
    if (saved.firstOrNull() != identity || saved.size != blocks.size + 1) return null
    return IntArray(blocks.size) { i ->
        saved[i + 1].toIntOrNull()?.takeIf { it in 0..blocks[i].steps.size } ?: return null
    }
}

internal fun novenaCounterSaver(identity: String, blocks: List<NovenaCountBlock>) = Saver<IntArray, ArrayList<String>>(
    save = { counts -> arrayListOf(identity).apply { counts.forEach { add(it.toString()) } } },
    restore = { restoreNovenaCounts(it, identity, blocks) }
)

// Exact embedded Spanish rubrics in the 1956 Aguinaldos witness.
internal val aguinaldosSpanishRubrics = listOf(
    "(Se reza tres veces el Gloria Patri).",
    "(Nueve veces el Avemaría).",
    "(Padrenuestro, Avemaría y Gloria)."
)

private val father = LocalizedText("Padre nuestro", "Our Father", "Pai-Nosso")
private val hail = LocalizedText("Avemaría", "Hail Mary", "Ave-Maria")
private val glory = LocalizedText("Gloria", "Glory Be", "Glória")
private val fatima = LocalizedText("Oración de Fátima", "Fatima Prayer", "Oração de Fátima")
private val invocation = LocalizedText("Invocación", "Invocation", "Invocação")
private val prayer = LocalizedText("Oración", "Prayer", "Oração")

/**
 * Only reviewed ID/language combinations and explicit anchors are accepted.
 * A changed or ambiguous rubric fails closed instead of guessing a count from prose.
 * Anchors use the same paragraph indices as the reader.
 */
internal fun novenaCountBlocks(id: String, language: AppLanguage, paragraphs: List<String>): List<NovenaCountBlock> {
    adoptedHistoricalBlocks(id, language, paragraphs)?.let { return it }
    fun tr(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(language)
    if (id == KNOTS_NOVENA_ID) {
        if (!acceptsKnotsRosaryBody(id, language, paragraphs)) return emptyList()
        fun decade(n: Int) = tr("Decena $n", "Decade $n", "Mistério $n do Terço")
        // Both blocks are manual records. Neither implies the other or the daily prayer.
        return listOf(NovenaCountBlock(4, (1..3).map(::decade)),
            NovenaCountBlock(6, (4..5).map(::decade)))
    }
    val pn = father.get(language)
    val am = hail.get(language)
    val gl = glory.get(language)
    // The Spanish Immaculate Conception body already includes one complete Hail Mary.
    if (id == IMMACULATE_WRITTEN_ID && language == AppLanguage.ES) {
        if (!acceptsImmaculateWrittenBody(id, language, paragraphs)) return emptyList()
        return listOf(NovenaCountBlock(5, listOf(am), listOf(6)))
    }
    if (id == divineChildRitualId) {
        val at = reviewedDivineChildCycle(id, language, paragraphs) ?: return emptyList()
        return listOf(NovenaCountBlock(at, listOf(pn, am, gl)))
    }
    if (hasReviewedFivePrayerCycle(id)) {
        val start = reviewedFivePrayerCycleStart(id, language, paragraphs) ?: return emptyList()
        return listOf(NovenaCountBlock(start + 2, listOf(pn, am, am, am, gl)))
    }
    if (!acceptsAdditionalRubricBody(id, language, paragraphs)) return emptyList()
    if (!acceptsReviewedWrittenBody(id, language, paragraphs)) return emptyList()
    if (!acceptsFurtherReviewedBody(id, language, paragraphs)) return emptyList()
    if (!acceptsRemainingReviewedBody(id, language, paragraphs)) return emptyList()
    if (!acceptsExtendedReviewedBody(id, language, paragraphs)) return emptyList()
    if (!acceptsLot65WrittenBody(id, language, paragraphs)) return emptyList()
    if (hasReviewedSequence(id, language) || hasLot61Sequence(id, language) || hasLot62Sequence(id, language) || hasLot64Sequence(id, language)) {
        val rule = (when {
            hasReviewedSequence(id, language) -> reviewedSequence(id, language, paragraphs)
            hasLot61Sequence(id, language) -> lot61Sequence(id, language, paragraphs)
            hasLot62Sequence(id, language) -> lot62Sequence(id, language, paragraphs)
            else -> lot64Sequence(id, language, paragraphs)
        }) ?: return emptyList()
        return rule.blocks.map { block ->
            val response = rule.responses.singleOrNull { it.anchor == block.at }
            NovenaCountBlock(block.at, block.codes.map { step ->
                when (step) {
                    'F' -> pn
                    'H' -> am
                    'G' -> gl
                    'R' -> response?.response ?: error("Missing reviewed response")
                    else -> error("Invalid reviewed sequence step")
                }
            }, block.written)
        }
    }
    if (hasReviewedResidualRitual(id, language)) {
        val ritual = reviewedResidualRitual(id, language, paragraphs) ?: return emptyList()
        return ritual.blocks.map { block ->
            NovenaCountBlock(block.at, block.steps.map { step ->
                when (step) {
                    'F' -> pn
                    'H' -> am
                    'G' -> gl
                    else -> error("Invalid reviewed residual step")
                }
            }, block.written)
        }
    }
    reviewedEditorialRitual(id, language, paragraphs)?.hailRubric?.let { at ->
        return listOf(NovenaCountBlock(at, List(3) { am }))
    }
    // Individually reviewed single-paragraph rubrics are distinct from the
    // three-paragraph closing tables and from the legacy repetition rules.
    (reviewedPackedCycleParagraph(id, language, paragraphs)
        ?: reviewedAdditionalPackedCycleParagraph(id, language, paragraphs))?.let { at ->
        return listOf(NovenaCountBlock(at, listOf(pn, am, gl)))
    }
    fun repeated(count: Int, name: LocalizedText) = List(count) { name.get(language) }
    fun exact(anchor: String, steps: List<String>, expected: Int = 1): List<NovenaCountBlock> {
        val hits = paragraphs.indices.filter { paragraphs[it] == anchor }
        return if (hits.size == expected) hits.map { NovenaCountBlock(it, steps) } else emptyList()
    }
    fun writtenGroups(hits: List<Int>, steps: List<String>, prayers: List<String>, expected: Int): List<NovenaCountBlock> {
        if (hits.size != expected || steps.size != prayers.size || prayers.isEmpty()) return emptyList()
        if (hits.any { i -> paragraphs.drop(i + 1).take(prayers.size) != prayers ||
                paragraphs.getOrNull(i + prayers.size + 1) in prayers }) return emptyList()
        return hits.map { i -> NovenaCountBlock(i, steps, (i + 1..i + prayers.size).toList()) }
    }
    fun written(anchor: String, steps: List<String>, prayers: List<String>, expected: Int = 1) =
        writtenGroups(paragraphs.indices.filter { paragraphs[it] == anchor }, steps, prayers, expected)
    // A short rubric must not add recitations if a later edition develops it
    // immediately before or after the anchor. Match full-formula openings,
    // not a bare label or unrelated prayer elsewhere in the same day.
    fun abbreviated(groups: List<NovenaCountBlock>, start: (NovenaCountBlock) -> Int = { it.paragraph }): List<NovenaCountBlock> {
        fun words(text: String) = text.lowercase().split(Regex("[^\\p{L}]+")).filter(String::isNotEmpty)
        val prefixes = listOf(
            words(commonPrayerText(CommonPrayer.OUR_FATHER, language)).take(6),
            words(commonPrayerText(CommonPrayer.HAIL_MARY, language)).take(5),
            words(commonPrayerText(CommonPrayer.GLORY_BE, language)).take(3))
        fun formula(index: Int): Boolean {
            val value = paragraphs.getOrNull(index)?.let(::words) ?: return false
            return prefixes.any { value.size > it.size && value.take(it.size) == it }
        }
        return if (groups.any { formula(start(it) - 1) || formula(it.paragraph + 1) }) emptyList() else groups
    }
    val threeHail = repeated(3, hail)
    val threeFather = repeated(3, father)
    val threeGlory = repeated(3, glory)
    val threeInvocation = repeated(3, invocation)
    val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
        .map { commonPrayerText(it, language) }
    val existing = when (id) {
        "novena-a-la-virgen-de-fatima" -> if (language == AppLanguage.PT) {
            exact("(Reza-se uma dezena de Ave-Marias em saudação a Nossa Senhora de Fátima)", repeated(10, hail))
                .takeIf { it.map(NovenaCountBlock::paragraph) == listOf(6) } ?: emptyList()
        } else emptyList()
        "novena-al-beato-miguel-pro" -> if (language == AppLanguage.EN) {
            val groups = exact("(Pray the Glory Be here.)", listOf(gl)) +
                exact("(Pray the Our Father here.)", listOf(pn)) +
                exact("(Pray the Hail Mary here.)", listOf(am))
            if (groups.map(NovenaCountBlock::paragraph) == listOf(6, 9, 11)) groups else emptyList()
        } else emptyList()
        "novena-a-santa-brigida-de-suecia" -> {
            // The recovered fifteen-prayer form has one Our Father and Hail
            // Mary before each proper prayer, not fifteen cycles at the end.
            val positions = listOf(3, 11, 14, 18, 22, 26, 30, 34, 37, 41, 44, 47, 50, 54, 57)
            val headings = when (language) {
                AppLanguage.ES -> listOf("Primera", "Segunda", "Tercera", "Cuarta", "Quinta", "Sexta",
                    "Séptima", "Octava", "Novena", "Décima", "Undécima", "Duodécima",
                    "Decimotercera", "Decimocuarta", "Decimoquinta").map { "$it oración" }
                AppLanguage.EN -> listOf("First", "Second", "Third", "Fourth", "Fifth", "Sixth",
                    "Seventh", "Eighth", "Ninth", "Tenth", "Eleventh", "Twelfth",
                    "Thirteenth", "Fourteenth", "Fifteenth").map { "$it Prayer" }
                AppLanguage.PT -> listOf("Primeira", "Segunda", "Terceira", "Quarta", "Quinta", "Sexta",
                    "Sétima", "Oitava", "Nona", "Décima", "Décima Primeira", "Décima Segunda",
                    "Décima Terceira", "Décima Quarta", "Décima Quinta").map { "$it Oração" }
            }
            val rubric = tr("Padre nuestro. Dios te salve, María.", "Our Father - Hail Mary", "Pai-Nosso. Ave-Maria.")
            if (paragraphs.size != 65 || paragraphs[32] != tr("(menciona tu petición aquí…)",
                    "(mention request here…)", "(mencione o pedido aqui…)") ||
                paragraphs[61] != tr("Conclusión", "Conclusion", "Conclusão") ||
                positions.map { paragraphs[it - 1] } != headings ||
                paragraphs.indices.filter { paragraphs[it] == rubric } != positions) emptyList()
            else {
                // Reject already written formulas even when joined to prose.
                fun words(s: String) = s.lowercase().split(Regex("[^\\p{L}]+")).filter(String::isNotEmpty)
                val prefixes = cycle.take(2).map { words(it).take(6) }
                val embedded = paragraphs.indices.filterNot { it in positions }.any { i ->
                    val tokens = words(paragraphs[i])
                    prefixes.any { prefix -> tokens.windowed(prefix.size).any { it == prefix } }
                }
                if (embedded) emptyList() else abbreviated(exact(rubric, listOf(pn, am), positions.size))
            }
        }
        "novena-a-san-alberto-magno" -> if (language != AppLanguage.EN && paragraphs.size == 16 &&
            paragraphs[9] == tr("(menciona tu petición aquí…)", "", "(mencione o pedido aqui…)") &&
            paragraphs[13] == tr("¡San Alberto Magno, ruega por nosotros!", "", "Santo Alberto Magno, rogai por nós!") &&
            cycle.all { f -> paragraphs.count { it == f } == 1 }) {
            writtenGroups(listOf(9), listOf(pn, am, gl), cycle, 1)
        } else emptyList()
        "novena-a-san-antonio-maria-claret" -> if (language != AppLanguage.EN && paragraphs.size == 15 &&
            paragraphs[3].contains(tr("(menciona tu petición aquí…)", "", "(mencione o pedido aqui…)")) &&
            paragraphs[8] == tr("Amén.", "", "Amém.") &&
            paragraphs[12] == tr("San Antonio María Claret, ¡ruega por nosotros!", "", "Santo Antônio Maria Claret, rogai por nós!") &&
            cycle.all { f -> paragraphs.count { it == f } == 1 }) {
            writtenGroups(listOf(8), listOf(pn, am, gl), cycle, 1)
        } else emptyList()
        "novena-a-santa-elena" -> if (language == AppLanguage.EN && paragraphs.size == 22 &&
            paragraphs[10] == "Amen." && paragraphs[14] == "Glorious Saint Helena, we admire your faithful life." &&
            cycle.all { f -> paragraphs.count { it == f } == 1 }) {
            writtenGroups(listOf(10), listOf(pn, am, gl), cycle, 1)
        } else emptyList()
        "novena-a-san-juan-bosco" -> if (language != AppLanguage.ES && paragraphs.size == 11 &&
            paragraphs[3] == tr("", "(mention request here…)", "(mencione o pedido aqui…)") &&
            paragraphs[5] == tr("", "Saint John Bosco, pray for us!", "São João Bosco, rogai por nós!") &&
            cycle.all { f -> paragraphs.count { it == f } == 1 }) {
            writtenGroups(listOf(5), listOf(pn, am, gl), cycle, 1)
        } else emptyList()
        "novena-a-santa-liduvina", "novena-a-santa-margarita-de-castello" -> {
            val marker = tr("(menciona tu petición aquí…)", "(mention request here…)", "(mencione o pedido aqui…)")
            val liduvina = id == "novena-a-santa-liduvina"
            val last = if (liduvina) tr("¡Santa Liduvina, cuya vida estuvo llena de intensos sufrimientos por los pobres pecadores, ruega por nosotros!",
                "Saint Lydwine, whose life was filled with intense sufferings for poor sinners, pray for us!",
                "Santa Ludovina, cuja vida foi repleta de intensos sofrimentos pelos pobres pecadores, rogai por nós!")
            else tr("¡Santa Margarita de Castello, ruega por nosotros!", "St Margaret of Castello, pray for us!", "Santa Margarida de Castello, rogai por nós!")
            if (paragraphs.size == 14 && paragraphs[if (liduvina) 6 else 3] == marker &&
                paragraphs[7] == tr("Amén.", "Amen.", "Amém.") && paragraphs[11] == last &&
                cycle.all { f -> paragraphs.count { it == f } == 1 })
                writtenGroups(listOf(7), listOf(pn, am, gl), cycle, 1) else emptyList()
        }
        "novena-a-maria-reina-de-los-apostoles" -> if (paragraphs.size == 13 &&
            paragraphs[2] == tr("(menciona tu petición aquí…)", "(mention request here…)", "(mencione o pedido aqui…)") &&
            paragraphs[6] == tr("Amén.", "Amen.", "Amém.") &&
            paragraphs[10] == tr("María, Reina de los Apóstoles, ruega por nosotros.", "Mary, Queen of the Apostles, pray for us.", "Maria, Rainha dos Apóstolos, rogai por nós.") &&
            cycle.all { f -> paragraphs.count { it == f } == 1 }) {
            writtenGroups(listOf(6), listOf(pn, am, gl), cycle, 1)
        } else emptyList()
        "novena-a-santa-cristina-la-admirable" -> if (paragraphs.size == 12 &&
            paragraphs[3] == tr("(menciona tu petición aquí…)", "(mention request here…)", "(mencione o pedido aqui…)") &&
            paragraphs[5].startsWith(tr("Oh gloriosa Santa Cristina", "O glorious Saint Christina", "Ó gloriosa Santa Cristina")) &&
            paragraphs[9] == tr("Santa Cristina la Admirable, ruega por nosotros.", "St Christina the Astonishing, pray for us.", "Santa Cristina, a Admirável, rogai por nós.") &&
            cycle.all { f -> paragraphs.count { it == f } == 1 }) {
            writtenGroups(listOf(5), listOf(pn, am, gl), cycle, 1)
        } else emptyList()
        "novena-a-la-virgen-de-la-caridad-de-cobre" -> if (language != AppLanguage.ES &&
            paragraphs.size == 18 && paragraphs[8] == tr("", "Memorare", "Lembrai-vos") &&
            paragraphs[11] == tr("", "Amen.", "Amém.") &&
            paragraphs[15] == tr("", "Our Lady of Charity, pray for us!", "Nossa Senhora da Caridade, rogai por nós!") &&
            cycle.all { f -> paragraphs.count { it == f } == 1 }) {
            writtenGroups(listOf(11), listOf(pn, am, gl), cycle, 1)
        } else emptyList()
        "novena-a-la-virgen-del-rosario" -> if (language == AppLanguage.ES && paragraphs.size == 26 &&
            paragraphs[7] == "Súplica a la Virgen" && paragraphs[9] == "(menciona tu petición aquí…)" &&
            paragraphs[19] == "Consagración a la Virgen" && cycle.all { f -> paragraphs.count { it == f } == 3 }) {
            writtenGroups(listOf(9), threeFather + threeHail + threeGlory, cycle.flatMap { f -> List(3) { f } }, 1)
        } else emptyList()
        "novena-a-nuestra-senora-de-walsingham" -> if (paragraphs.size == 58 &&
            paragraphs[2].startsWith(tr("Espíritu Santo, alma de mi alma", "Holy Spirit, soul of my soul", "Espírito Santo, alma da minha alma")) &&
            paragraphs[7] == tr("Letanía de Nuestra Señora de Walsingham", "Litany of Our Lady of Walsingham", "Ladainha de Nossa Senhora de Walsingham") &&
            cycle.all { f -> paragraphs.count { it == f } == 1 }) {
            writtenGroups(listOf(2), listOf(pn, am, gl), cycle, 1)
        } else emptyList()
        "novena-a-nuestra-senora-del-buen-suceso" -> {
            val groups = exact(tr("Reza un Padre nuestro, un Dios te salve, María y un Gloria al Padre",
                "Pray one Our Father, one Hail Mary, and one Glory Be",
                "Reze um Pai-Nosso, uma Ave-Maria e um Glória ao Pai"), listOf(pn, am, gl), 3)
            val angels = listOf(
                tr("San Miguel, ruega por nosotros.", "Saint Michael, pray for us.", "São Miguel, rogai por nós."),
                tr("San Gabriel, ruega por nosotros.", "Saint Gabriel, pray for us.", "São Gabriel, rogai por nós."),
                tr("San Rafael, ruega por nosotros.", "Saint Raphael, pray for us.", "São Rafael, rogai por nós."))
            if (groups.map { paragraphs.getOrNull(it.paragraph + 1) } == angels) abbreviated(groups) else emptyList()
        }
        "novena-a-santa-teresa-de-avila", "novena-a-san-rafael-arcangel" ->
            reviewedCountedRubric(id, language, paragraphs, pn, am, gl)
        "novena-al-espiritu-santo-pentecostes" -> if (language == AppLanguage.EN) {
            val lines = listOf("Our Father and Hail Mary ONCE.", "Glory be to the Father SEVEN TIMES.")
            val hits = paragraphs.indices.filter { paragraphs[it].lines().map(String::trim) == lines }
            if (hits.size == 1 && paragraphs.getOrNull(hits.single() + 1)?.startsWith(
                    "O Lord Jesus Christ Who, before ascending into heaven did promise to send the Holy Spirit") == true)
                abbreviated(listOf(NovenaCountBlock(hits.single(), listOf(pn, am) + repeated(7, glory)))) else emptyList()
        } else emptyList()
        "novena-al-santo-rostro-de-jesus" -> {
            val lines = listOf(tr("Padre nuestro.", "Our Father", "Pai-Nosso."),
                tr("Dios te salve, María. (3 veces)", "Hail Mary x3", "Ave-Maria. (3 vezes)"),
                tr("Gloria al Padre.", "Glory Be", "Glória ao Pai."))
            val hits = paragraphs.indices.filter { paragraphs[it].lines().map(String::trim) == lines }
            val invocation = tr("Oh Rostro ensangrentado, oh Rostro divino, sea para Ti toda adoración.",
                "O Bleeding Face, O Face Divine, be every adoration Thine.",
                "Ó Face ensanguentada, ó Face divina, a Vós toda adoração.")
            if (hits.size == 1 && paragraphs.getOrNull(hits.single() + 1)?.lines()?.map(String::trim) == List(3) { invocation })
                abbreviated(listOf(NovenaCountBlock(hits.single(), listOf(pn) + threeHail + gl))) else emptyList()
        }
        "novena-de-alguinaldos" -> if (language == AppLanguage.ES) {
            // The source embeds each rubric at the end of a prayer paragraph.
            // Reject already-developed formulas even when they are in that
            // same paragraph, rather than immediately adjacent to it.
            fun words(value: String) = value.lowercase().split(Regex("[^\\p{L}]+")).filter(String::isNotEmpty)
            val formulaOpenings = cycle.map { words(it).take(6) }
            val groups = aguinaldosSpanishRubrics.zip(listOf(threeGlory, repeated(9, hail), listOf(pn, am, gl)))
                .map { (rubric, steps) ->
                    val hits = paragraphs.indices.filter { paragraphs[it].endsWith("\n$rubric") }
                    if (hits.size != 1 || paragraphs.sumOf { Regex(Regex.escape(rubric)).findAll(it).count() } != 1)
                        return emptyList()
                    NovenaCountBlock(hits.single(), steps)
                }
            val before = listOf("Oración para todos los días", "Oración a la Santísima Virgen", "Oración a san José")
            val after = listOf("Consideración del día", "Oración a san José", "Gozos")
            if (groups.first().paragraph == 1 &&
                groups.zipWithNext().all { (a, b) -> a.paragraph < b.paragraph } &&
                groups.map { paragraphs.getOrNull(it.paragraph - 1) } == before &&
                groups.map { paragraphs.getOrNull(it.paragraph + 1) } == after &&
                groups.zip(aguinaldosSpanishRubrics).all { (block, rubric) ->
                    val body = paragraphs[block.paragraph].removeSuffix("\n$rubric")
                    val tokens = words(body)
                    body.isNotBlank() && formulaOpenings.none { opening ->
                        tokens.windowed(opening.size).any { it == opening }
                    }
                }) abbreviated(groups) else emptyList()
        } else {
            val a = exact(tr("", "(Say the Glory Be three times.)", "(Rezar três vezes o Glória ao Pai.)"), threeGlory)
            val b = exact(tr("", "(Say the Hail Mary nine times.)", "(Rezar nove vezes a Ave-Maria.)"), repeated(9, hail))
            val c = exact(tr("", "(Say the Our Father, Hail Mary and Glory Be.)",
                "(Rezar um Pai-Nosso, uma Ave-Maria e um Glória ao Pai.)"), listOf(pn, am, gl))
            val groups = a + b + c
            val following = listOf(tr("", "Meditation for the day", "Consideração do dia"),
                tr("", "Prayer to Saint Joseph", "Oração a São José"), tr("", "Songs of Joy", "Alegrias"))
            if (groups.size == 3 && groups.zipWithNext().all { (x, y) -> x.paragraph < y.paragraph } &&
                groups.map { paragraphs.getOrNull(it.paragraph + 1) } == following) abbreviated(groups) else emptyList()
        }
        "novena-de-la-presentacion-de-la-virgen-maria" -> {
            val groups = exact(tr("Reza ahora un Avemaría.", "Pray one Hail Mary now.", "Reze agora uma Ave-Maria."), listOf(am), 3)
            val sequence = listOf(tr("Padre nuestro.", "Our Father", "Pai-Nosso."),
                tr("Dios te salve, María.", "Hail Mary", "Ave-Maria."),
                tr("Gloria al Padre.", "Glory Be", "Glória ao Pai."))
            val hits = paragraphs.windowed(3).mapIndexedNotNull { i, p -> if (p == sequence) i + 2 else null }
            val intention = tr("(menciona tu petición aquí…)", "(mention request here…)", "(mencione o pedido aqui…)")
            val opening = tr("¡Oh gran Virgen y Madre querida!", "O great Virgin and dear Mother!", "Ó grande Virgem e querida Mãe!")
            val finalInvocation = tr("¡Santísima Madre, ruega por nosotros!", "Blessed Mother, pray for us!", "Santíssima Mãe, rogai por nós!")
            if (groups.size == 3 && hits.size == 1 &&
                groups.zipWithNext().all { (a, b) -> b.paragraph == a.paragraph + 2 } &&
                groups.all { paragraphs.getOrNull(it.paragraph - 1)?.startsWith(opening) == true } &&
                paragraphs.getOrNull(groups.last().paragraph + 1) == intention &&
                hits.single() == groups.last().paragraph + 4 &&
                paragraphs.getOrNull(hits.single() + 1) == finalInvocation) {
                abbreviated(groups + NovenaCountBlock(hits.single(), listOf(pn, am, gl))) {
                    if (it.paragraph == hits.single()) it.paragraph - 2 else it.paragraph
                }
            } else emptyList()
        }
        "novena-a-cristo-rey", "novena-a-la-beata-chiara-badano" -> {
            val sequence = listOf(tr("Padre nuestro.", "Our Father", "Pai-Nosso."),
                tr("Dios te salve, María.", "Hail Mary", "Ave-Maria."),
                tr("Gloria al Padre.", "Glory Be", "Glória ao Pai."))
            val hits = if (id == "novena-a-cristo-rey") {
                paragraphs.windowed(3).mapIndexedNotNull { i, p -> if (p == sequence) i + 2 else null }
            } else paragraphs.indices.filter { paragraphs[it].lines().map(String::trim) == sequence }
            if (hits.size == 1) listOf(NovenaCountBlock(hits.single(), listOf(pn, am, gl))) else emptyList()
        }
        "novena-a-la-inmaculada-concepcion" ->
            reviewedCountedRubric(id, language, paragraphs, pn, am, gl)
        "novena-a-la-medalla-milagrosa" -> {
            val verse = tr("V. Oh María, sin pecado concebida,", "V. O Mary, conceived without sin,", "V. Ó Maria concebida sem pecado,")
            val response = tr("R. Ruega por nosotros que recurrimos a ti. (3 veces)", "R. Pray for us who have recourse to thee. (3 times)", "R. Rogai por nós que recorremos a vós. (3 vezes)")
            val blocks = exact(response, threeInvocation, 2)
            if (blocks.all { paragraphs.getOrNull(it.paragraph - 1) == verse }) blocks else emptyList()
        }
        "novena-a-la-virgen-de-los-dolores" ->
            reviewedCountedRubric(id, language, paragraphs, pn, am, gl)
        "novena-a-la-virgen-del-carmen" -> when (language) {
            AppLanguage.ES -> {
                val hits = paragraphs.indices.filter {
                    paragraphs[it].endsWith("(rezar tres avemarías)") &&
                        paragraphs.getOrNull(it - 1) == "ORACIÓN INICIAL PARA TODOS LOS DÍAS"
                }
                writtenGroups(hits, threeHail, List(3) { commonPrayerText(CommonPrayer.HAIL_MARY, language) }, 1)
            }
            AppLanguage.EN -> if (paragraphs.size == 16 &&
                paragraphs[7] == "(mention request here…)" &&
                paragraphs[13] == "Our Lady of Mount Carmel, pray for us!" &&
                cycle.all { f -> paragraphs.count { it == f } == 1 }) {
                writtenGroups(listOf(9), listOf(pn, am, gl), cycle, 1)
            } else emptyList()
            AppLanguage.PT -> emptyList()
        }
        "novena-a-padre-pio" -> when (language) {
            AppLanguage.ES, AppLanguage.EN -> written(
                tr("Amén. Reza el Gloria tres veces.", "Amen. Pray the Glory Be three times.", ""),
                threeGlory, List(3) { commonPrayerText(CommonPrayer.GLORY_BE, language) })
            AppLanguage.PT -> written("Pai-nosso, Ave-Maria e Glória.", listOf(pn, am, gl),
                listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                    .map { commonPrayerText(it, language) }, expected = 3)
        }
        "novena-a-san-benito-de-nursia" -> if (language == AppLanguage.ES) {
            val ave = commonPrayerText(CommonPrayer.HAIL_MARY, language)
            val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY, CommonPrayer.GLORY_BE)
                .map { commonPrayerText(it, language) }
            val first = written("San Benito, ruega por nosotros.", threeHail, List(3) { ave })
            val finalAnchors = paragraphs.indices.filter {
                paragraphs[it].startsWith("¡Oh glorioso San Benito, que desde el cielo eres padre piadoso") &&
                    paragraphs.getOrNull(it - 1) == "Oración final para todos los días"
            }
            val last = writtenGroups(finalAnchors, listOf(pn, am, gl), cycle, 1)
            if (first.size == 1 && last.size == 1 &&
                first.single().writtenParagraphs.last() + 2 == last.single().paragraph &&
                paragraphs.count { it == ave } == 4 &&
                paragraphs.count { it == cycle[0] } == 1 &&
                paragraphs.count { it == cycle[2] } == 1) first + last else emptyList()
        } else emptyList()
        "novena-a-san-francisco-de-asis" -> when (language) {
            AppLanguage.EN -> {
                val formula = commonPrayerText(CommonPrayer.GLORY_BE, language)
                val hits = paragraphs.indices.filter { paragraphs[it] == formula }
                val openings = listOf("Glorious Saint Francis, who voluntarily renounced",
                    "O glorious Saint Francis, who during the whole course",
                    "O glorious Saint Francis, who, loving above all things")
                if (hits.size == 3 && hits.zipWithNext().all { (a,b) -> b == a + 2 } &&
                    hits.zip(openings).all { (i,opening) -> paragraphs.getOrNull(i - 1)?.startsWith(opening) == true })
                    listOf(NovenaCountBlock(hits.first() - 1, threeGlory, hits)) else emptyList()
            }
            AppLanguage.ES -> if (paragraphs.size == 13 &&
                paragraphs[4] == "(menciona tu petición aquí…)" &&
                paragraphs[5] == "Oración Final" &&
                paragraphs[7] == "Padre mío San Francisco, ruega y bendice a tus hijos y devotos. Amén." &&
                cycle.all { f -> paragraphs.count { it == f } == 1 }) {
                writtenGroups(listOf(7), listOf(pn, am, gl), cycle, 1)
            } else emptyList()
            AppLanguage.PT -> if (paragraphs.size == 39 &&
                paragraphs[2].startsWith("Absorvei, Senhor,") &&
                paragraphs[17] == "Bênção de São Francisco" &&
                paragraphs[27] == "(mencione o pedido aqui…)" &&
                cycle.all { f -> paragraphs.count { it == f } == 3 }) {
                writtenGroups(listOf(27), threeFather + threeHail + threeGlory,
                    cycle.flatMap { formula -> List(3) { formula } }, 1)
            } else emptyList()
        }
        "novena-a-santa-teresita-del-nino-jesus" -> when (language) {
            AppLanguage.ES -> {
                val ave = commonPrayerText(CommonPrayer.HAIL_MARY, language)
                val groups = written("(menciona tu petición aquí…)", threeHail, List(3) { ave })
                if (groups.size == 1 && paragraphs.count { it == ave } == 3 &&
                    paragraphs.getOrNull(groups.single().writtenParagraphs.last() + 1) == "Oración Final") groups else emptyList()
            }
            // This is only the one explicit common cycle in the local mixed
            // edition, not the distinct twenty-four-Glory Rosas devotion.
            AppLanguage.PT -> abbreviated(exact("Pai-Nosso e Ave-Maria e Glória ao Pai.", listOf(pn, am, gl)))
            AppLanguage.EN -> emptyList()
        }
        "novena-por-las-almas-del-purgatorio" -> if (language != AppLanguage.ES) {
            val cycle = listOf(CommonPrayer.OUR_FATHER, CommonPrayer.HAIL_MARY).map { commonPrayerText(it, language) }
            val heading = tr("", "Prayer", "Oração")
            val hits = paragraphs.indices.filter { paragraphs[it] == heading }.map { it + 1 }
            val blocks = writtenGroups(hits, listOf(pn, am), cycle, 1)
            if (blocks.size == 1 && cycle.all { formula -> paragraphs.count { it == formula } == 1 } &&
                paragraphs.getOrNull(blocks.single().writtenParagraphs.last() + 1)?.startsWith(
                    tr("", "On Thy spouses have compassion,", "Tende compaixão de vossas esposas,")) == true) blocks else emptyList()
        } else emptyList()
        "novena-a-nuestra-senora-de-la-esperanza", "novena-a-san-gerardo-mayela" -> when (language) {
            AppLanguage.ES -> exact("Dios te salve, María. (3 veces)", threeHail)
            AppLanguage.PT -> exact("Ave-Maria (3 vezes)", threeHail)
            AppLanguage.EN -> exact("Hail Mary x3", threeHail)
        }
        "novena-a-nuestra-senora-de-la-paz" -> {
            val first = exact(tr("Padre nuestro (3 veces)", "Our Father (3 times)", "Pai-Nosso (3 vezes)"), threeFather)
            val second = exact(tr("Dios te salve, María (3 veces)", "Hail Mary (3 times)", "Ave-Maria (3 vezes)"), threeHail)
            if (first.size == 1 && second.size == 1 && first.single().paragraph < second.single().paragraph) first + second else emptyList()
        }
        "novena-a-nuestra-senora-del-perpetuo-socorro" -> when (language) {
            AppLanguage.ES -> exact("(Dios te salve, María, tres veces)", threeHail)
            AppLanguage.EN -> exact("(Hail Mary three times)", threeHail)
            AppLanguage.PT -> {
                val a = exact("Pai Nosso 1x", listOf(pn))
                val b = exact("Ave Maria 3x", threeHail)
                if (a.size == 1 && b.size == 1 && a.single().paragraph < b.single().paragraph) a + b else emptyList()
            }
        }
        "novena-a-san-expedito" -> when (language) {
            AppLanguage.EN -> exact("(Now pray three Our Fathers in honor of the Most Holy Trinity.)", threeFather)
            AppLanguage.PT -> exact("(Agora reze três Pai-Nossos em honra da Santíssima Trindade.)", threeFather)
            AppLanguage.ES -> emptyList()
        }
        "novena-a-san-felipe-neri" -> exact(
            tr("San Felipe Neri, ruega por nosotros. (3 veces)", "St Philip Neri, Pray for us (repeat 3 times)", "São Filipe Néri, rogai por nós. (3 vezes)"), threeInvocation)
        "novena-a-san-juan-de-dios" -> when (language) {
            AppLanguage.ES -> exact("San Juan de Dios, patrono de los enfermos y amado de Jesús y de María, ruégales por mí y alcánzame lo que pido. (3 veces)", threeInvocation)
            AppLanguage.PT -> exact("São João de Deus, padroeiro dos Doentes e amado de Jesus e de Maria, rogai a Eles por mim e alcançai-me o que peço. (3 vezes)", threeInvocation)
            AppLanguage.EN -> exact("Saint John of God, patron of the Sick and beloved of Jesus and Mary, pray to Them for me and obtain my request. (repeat this three times)", threeInvocation)
        }
        "novena-a-san-luis-maria-de-montfort" -> when (language) {
            AppLanguage.ES -> exact("San Luis María de Montfort, ruega por nosotros. (3 veces)", threeInvocation)
            AppLanguage.PT -> exact("São Luís de Montfort, rogai por nós. (3 vezes)", threeInvocation)
            AppLanguage.EN -> exact("St. Louis de Montfort… pray for us (x3)", threeInvocation)
        }
        "novena-a-san-miguel-arcangel" ->
            if (language == AppLanguage.ES) exact("Rezar un Padrenuestro, tres Avemarías y Gloria.", listOf(pn) + threeHail + gl) else emptyList()
        "novena-a-san-peregrino" -> written(
            tr("Ahora se rezarán tres Avemarías en memoria de las lágrimas que vertió esta soberana Reina, y después se dirá:",
                "Now pray three Hail Marys in memory of the tears shed by this sovereign Queen, and then say:",
                "Agora rezem-se três Ave-Marias em memória das lágrimas derramadas por esta soberana Rainha, e depois diga-se:"), threeHail, List(3) { writtenHail.get(language) })
        "novena-a-san-roque" -> exact(
            tr("San Roque, ruega por nosotros. (3 veces)", "St. Rocco, pray for us – 3 times.", "São Roque, rogai por nós (3 vezes)."), threeInvocation)
        "novena-a-santa-bernardita" -> when (language) {
            AppLanguage.ES -> exact("Oh María, sin pecado concebida, ruega por nosotros que recurrimos a ti. (3 veces)", threeInvocation)
            AppLanguage.PT -> exact("Ó Maria concebida sem pecado, rogai por nós que recorremos a vós. (3 vezes)", threeInvocation)
            AppLanguage.EN -> exact("O Mary conceived without sin, pray for us who have recourse to Thee. (Repeat three times)", threeInvocation)
        }
        GIANNA_NOVENA_ID -> reviewedGiannaRitual(language, paragraphs)?.let { rule ->
            rule.gloryAnchors.map { NovenaCountBlock(it, listOf(gl)) } +
                NovenaCountBlock(rule.hailAnchor, threeHail)
        } ?: emptyList()
        "novena-al-inmaculado-corazon-de-maria" -> when (language) {
            AppLanguage.ES -> exact("Para alcanzarlas, rezar cinco Avemarías al Inmaculado Corazón de María.", repeated(5, hail))
            AppLanguage.PT -> {
                val ave = cycle[1]
                if (paragraphs.size == 17 &&
                    paragraphs[3] == "(mencione o pedido aqui…)" &&
                    paragraphs[6].startsWith("Abri as vossas mãos generosas,") &&
                    paragraphs[10].endsWith(" Amém.") &&
                    paragraphs[12].startsWith("Oh! Imaculado Coração de Maria,") &&
                    paragraphs.count { it == ave } == 4) {
                    val first = writtenGroups(listOf(6), threeHail, List(3) { ave }, 1)
                    val last = writtenGroups(listOf(10), listOf(am), listOf(ave), 1)
                    if (first.size == 1 && last.size == 1) first + last else emptyList()
                } else emptyList()
            }
            AppLanguage.EN -> if (paragraphs.size == 12 &&
                paragraphs[4] == "(mention request here…)" &&
                paragraphs[6].startsWith("Help all of us, Holy Mother,") &&
                cycle.all { f -> paragraphs.count { it == f } == 1 }) {
                writtenGroups(listOf(6), listOf(pn, am, gl), cycle, 1)
            } else emptyList()
        }
        "novena-al-nino-jesus-de-praga" ->
            if (language == AppLanguage.PT) exact("Em união com Jesus, rezar um pai-nosso a Deus e, em seguida, três ave-marias pedindo a intercessão de Nossa Senhora junto a Seu Filho, o Menino Jesus.", listOf(pn) + threeHail) else emptyList()
        "novena-de-abandono" -> exact(
            tr("¡Oh Jesús, me abandono en Ti, ocúpate Tú de todo! (10 veces)",
                "O Jesus, I surrender myself to You, take care of everything! (10 times)",
                "Ó Jesus, eu me abandono em Ti, cuida de tudo! (10 vezes)"), repeated(10, invocation))
        "novena-del-santo-manto-de-san-jose" -> {
            val opening = exact(tr("Reza el Gloria al Padre 3 veces en acción de gracias a Dios por haber elevado a San José a una dignidad tan excepcional.",
                "Pray the Glory Be 3 times in thanksgiving to God for having exalted St. Joseph to a position of such exceptional dignity.",
                "Reze o Glória ao Pai 3 vezes em ação de graças a Deus por ter elevado São José a uma posição de tão excepcional dignidade."), threeGlory)
            val later = exact(tr("Gloria al Padre (3 veces).", "Glory Be x3", "Glória ao Pai (3 vezes)"), threeGlory, 7)
            if (opening.size == 1 && later.size == 7 && opening.single().paragraph < later.first().paragraph) opening + later else emptyList()
        }
        "novena-a-sao-benedito" -> written(
            tr("Ofrecemos tres Padres Nuestros a la Santísima Trinidad para alcanzar por medio de San Benito la gracia especial que pedimos en esta Novena.",
                "We offer three Our Fathers to the Most Holy Trinity to obtain, through Saint Benedict, the special grace we ask in this Novena.",
                "Oferecemos três Pais-Nossos à Santíssima Trindade para alcançar, por meio de São Benedito, a graça especial que pedimos nesta Novena."), threeFather, List(3) { writtenFather.get(language) })
        "novena-a-san-andres-avelino" -> {
            val sequence = listOf(
                tr("Padre nuestro.", "Our Father", "Pai-Nosso."),
                tr("Dios te salve, María.", "Hail Mary", "Ave-Maria."),
                tr("Gloria al Padre.", "Glory Be", "Glória ao Pai.")
            )
            val hits = paragraphs.windowed(3).mapIndexedNotNull { i, p -> if (p == sequence) i + 2 else null }
            if (hits.size == 3) hits.map { NovenaCountBlock(it, listOf(pn, am, gl)) } else emptyList()
        }
        "novena-a-san-juan-diego", "novena-a-san-martin-de-tours" -> {
            val sequence = listOf(
                tr("Padre nuestro.", "Our Father", "Pai-Nosso."),
                tr("Dios te salve, María.", "Hail Mary", "Ave-Maria."),
                tr("Gloria al Padre.", "Glory Be", "Glória ao Pai.")
            )
            val diego = id == "novena-a-san-juan-diego"
            val start = if (diego) 10 else 11
            val next = if (diego) tr("¡San Juan Diego, ruega por nosotros!", "St Juan Diego, pray for us!", "São Juan Diego, rogai por nós!")
                else tr("Oración final", "Concluding Prayer", "Oração final")
            val previous = if (diego) tr("Amén.", "Amen.", "Amém.")
                else tr("(menciona tu petición aquí…)", "(mention request here…)", "(mencione o pedido aqui…)")
            if (paragraphs.size == (if (diego) 16 else 23) &&
                paragraphs.subList(start, start + 3) == sequence &&
                paragraphs[start - 1] == previous && paragraphs[start + 3] == next &&
                sequence.all { label -> paragraphs.count { it == label } == 1 } &&
                cycle.none { it in paragraphs })
                abbreviated(listOf(NovenaCountBlock(start + 2, listOf(pn, am, gl)))) { start }
            else emptyList()
        }
        "novena-a-la-preciosa-sangre", "novena-a-la-santa-cruz",
        "novena-a-la-virgen-de-los-desamparados", "novena-a-los-martires-ingleses",
        "novena-a-los-santos-cosme-y-damian", "novena-a-los-santos-felipe-y-santiago",
        "novena-a-los-santos-inocentes", "novena-a-maria-auxiliadora",
        "novena-a-nuestra-senora-de-champion", "novena-a-nuestra-senora-de-czestochowa",
        "novena-a-san-esteban", "novena-a-san-vicente-ferrer" -> {
            // Reviewed single closing cycle, not an inference from a saint's name.
            // All nine days of each listed language have these exact anchors.
            if (id == "novena-a-la-virgen-de-los-desamparados" && language == AppLanguage.ES) return emptyList()
            val sign = tr("En el nombre del Padre, y del Hijo, y del Espíritu Santo.", "In the Name of the Father, and of the Son, and of the Holy Spirit.", "Em nome do Pai, do Filho e do Espírito Santo.")
            val amen = tr("Amén.", "Amen.", "Amém.")
            val intention = tr("(menciona tu petición aquí…)", "(mention request here…)", "(mencione o pedido aqui…)")
            val sequence = listOf(tr("Padre nuestro.", "Our Father", "Pai-Nosso."),
                tr("Dios te salve, María.", "Hail Mary", "Ave-Maria."),
                tr("Gloria al Padre.", if (id == "novena-a-la-preciosa-sangre") "Glory be" else "Glory Be", "Glória ao Pai."))
            val start = when (id) {
                "novena-a-la-preciosa-sangre" -> 13
                "novena-a-la-santa-cruz", "novena-a-san-esteban" -> 7
                "novena-a-la-virgen-de-los-desamparados" -> 22
                "novena-a-los-martires-ingleses", "novena-a-los-santos-cosme-y-damian" -> 11
                "novena-a-los-santos-felipe-y-santiago", "novena-a-los-santos-inocentes" -> 12
                "novena-a-maria-auxiliadora" -> 17
                "novena-a-nuestra-senora-de-champion" -> 9
                "novena-a-nuestra-senora-de-czestochowa" -> 23
                else -> 10 // Vincent Ferrer: after the newly restored invocation.
            }
            val tail = when (id) {
                "novena-a-la-preciosa-sangre" -> listOf(tr("Jesús crucificado, ten misericordia de mí.", "Jesus, Crucified, have mercy on me.", "Jesus Crucificado, tende piedade de mim."))
                "novena-a-la-santa-cruz", "novena-a-san-vicente-ferrer" -> emptyList()
                "novena-a-la-virgen-de-los-desamparados" -> listOf(tr("", "Our Lady of the Forsaken, pray for us!", "Nossa Senhora dos Desamparados, rogai por nós!"))
                "novena-a-los-martires-ingleses" -> listOf(tr("¡Santos Mártires Ingleses, rogad por nosotros!", "Holy English Martyrs, pray for us!", "Santos Mártires Ingleses, rogai por nós!"))
                "novena-a-los-santos-cosme-y-damian" -> listOf(tr("¡Santos Cosme y Damián, rogad por nosotros!", "Sts Cosmas and Damian, pray for us!", "Santos Cosme e Damião, rogai por nós!"))
                "novena-a-los-santos-felipe-y-santiago" -> listOf(tr("¡Santos Felipe y Santiago, rogad por nosotros!", "Saints Philip and James, pray for us!", "Santos Filipe e Tiago, rogai por nós!"))
                "novena-a-los-santos-inocentes" -> listOf(tr("¡Santos Inocentes, rogad por nosotros!", "Holy Innocents, pray for us!", "Santos Inocentes, rogai por nós!"))
                "novena-a-maria-auxiliadora" -> listOf(tr("María Auxiliadora de los Cristianos, ¡ruega por nosotros!", "Mary, Help of Christians, pray for us!", "Maria Auxílio dos Cristãos, rogai por nós!"))
                "novena-a-nuestra-senora-de-champion" -> listOf(tr("¡Nuestra Señora de Champion, ruega por nosotros!", "Our Lady of Champion, pray for us!", "Nossa Senhora de Champion, rogai por nós!"))
                "novena-a-nuestra-senora-de-czestochowa" -> listOf(tr("Nuestra Señora de Czestochowa, ruega por nosotros.", "Our Lady of Czestochowa, pray for us!", "Nossa Senhora de Czestochowa, rogai por nós!"))
                else -> List(3) { tr("San Esteban, ruega por nosotros.", "Saint Stephen, Pray for us.", "Santo Estêvão, rogai por nós.") }
            } + listOf(sign, amen)
            val previous = paragraphs.getOrNull(start - 1)
            val previousMatches = when (id) {
                "novena-a-los-santos-felipe-y-santiago", "novena-a-maria-auxiliadora" -> previous == intention
                "novena-a-san-vicente-ferrer" -> previous == tr("San Vicente Ferrer, ruega por nosotros.", "St. Vincent Ferrer, pray for us.", "São Vicente Ferrer, rogai por nós.")
                else -> previous?.endsWith(amen) == true
            }
            if (paragraphs.size == start + 3 + tail.size && paragraphs.take(2) == listOf(sign, amen) &&
                paragraphs.subList(start, start + 3) == sequence && paragraphs.drop(start + 3) == tail &&
                previousMatches && sequence.all { label -> paragraphs.count { it == label } == 1 } &&
                cycle.none { it in paragraphs })
                abbreviated(listOf(NovenaCountBlock(start + 2, listOf(pn, am, gl)))) { start }
            else emptyList()
        }
        "novena-a-nuestra-senora-de-la-buena-salud" -> {
            // Lot 39: the local form has one cycle after the written invocation.
            // Do not import the nine Hail Marys of the historical variant.
            val digest = tr(
                "f2b2e5703e585c7fa38db413021abc110eeea4e6988c993b8b17e41c490d558a",
                "c5e7d506ade249e48151107852fd6d6a4e0c248cf0483904fd8162d216ec3833",
                "9d61dbf8e4ba1cff1f9da881f4f7a31b4a7988623d1a50e367d9ad7060a36b35")
            val actual = MessageDigest.getInstance("SHA-256")
                .digest(paragraphs.joinToString("\n\n").toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it.toInt() and 255) }
            if (actual == digest) listOf(NovenaCountBlock(20, listOf(pn, am, gl)))
            else emptyList()
        }
        "novena-a-nuestra-senora-de-lourdes" -> when (language) {
            AppLanguage.ES -> exact("Tres Avemarías y un Gloria. Pedir la gracia que se desea obtener con esta novena.", repeated(3, hail) + gl)
            AppLanguage.PT -> exact("Três Ave-Marias e um Glória. Pedir a graça que se deseja obter com esta novena.", repeated(3, hail) + gl)
            AppLanguage.EN -> emptyList()
        }
        "novena-a-nuestra-senora-de-las-gracias" ->
            reviewedCountedRubric(id, language, paragraphs, pn, am, gl)
        "novena-a-nuestra-senora-de-suyapa" -> {
            // The 2026 booklet places one PN/AM/Glory cycle immediately
            // before the common Marian closing prayers, on all nine days.
            val rubric = tr("Padre Nuestro, Ave María, Gloria.", "Our Father, Hail Mary, Glory Be.", "Pai-Nosso, Ave-Maria, Glória.")
            val closing = tr("Oraciones Marianas", "Marian Prayers", "Orações Marianas")
            val groups = exact(rubric, listOf(pn, am, gl))
            if (groups.size == 1 && paragraphs.getOrNull(groups.single().paragraph + 1) == closing &&
                paragraphs.size - groups.single().paragraph == 12 &&
                cycle.none { it in paragraphs }) abbreviated(groups) else emptyList()
        }
        "novena-a-san-sebastian" ->
            if (language == AppLanguage.PT) {
                val rubric = "Pai Nosso, Ave Maria e Glória ao Pai."
                if (paragraphs.size == 15 && paragraphs[6] == "(mencione o pedido aqui…)" &&
                    paragraphs[9] == "fazer o pedido" && paragraphs[10] == ". Por Cristo nosso Senhor. Amém." &&
                    paragraphs[11] == rubric && paragraphs[12] == "São Sebastião, confessor da fé, rogai por nós.")
                    abbreviated(exact(rubric, listOf(pn, am, gl))) else emptyList()
            } else if (paragraphs.size == 12 &&
                paragraphs[4].contains(tr("(menciona tu petición aquí…)", "(mention request here…)", "")) &&
                paragraphs[5] == tr("Amén.", "Amen.", "") &&
                paragraphs[9] == tr("¡San Sebastián, ruega por nosotros!", "St Sebastian, pray for us!", "") &&
                cycle.all { f -> paragraphs.count { it == f } == 1 }) {
                writtenGroups(listOf(5), listOf(pn, am, gl), cycle, 1)
            } else emptyList()
        "novena-al-corazon-sagrado-de-jesus" -> when (language) {
            AppLanguage.PT -> {
                val rubric = "Pai-nosso, Ave-Maria e Glória."
                if (paragraphs.size == 14 && paragraphs[4] == "(mencione o pedido aqui…)" &&
                    paragraphs[7] == rubric &&
                    paragraphs[8] == "V. Jesus, manso e humilde de coração,\n R. Fazei o nosso coração semelhante ao vosso." &&
                    paragraphs[11] == "V. Doce Coração de Jesus,\n R. fazei que eu vos ame cada vez mais!")
                    abbreviated(exact(rubric, listOf(pn, am, gl))) else emptyList()
            }
            AppLanguage.EN -> {
                val hits = paragraphs.indices.filter { paragraphs[it].lines().map(String::trim) == listOf("Our Father", "Hail Mary", "Glory Be") }
                if (hits.size == 3) hits.map { NovenaCountBlock(it, listOf(pn, am, gl)) } else emptyList()
            }
            AppLanguage.ES -> {
                // These two formulas use the existing local Spanish punctuation,
                // not the distinct Rosary edition or the multiline Portuguese form.
                val fatherText = "Padre nuestro, que estás en el cielo, santificado sea tu Nombre; venga a nosotros tu reino; hágase tu voluntad en la tierra como en el cielo. Danos hoy nuestro pan de cada día; perdona nuestras ofensas, como también nosotros perdonamos a los que nos ofenden; no nos dejes caer en la tentación, y líbranos del mal. Amén."
                val hailText = "Dios te salve, María, llena eres de gracia, el Señor es contigo. Bendita tú eres entre todas las mujeres, y bendito es el fruto de tu vientre, Jesús. Santa María, Madre de Dios, ruega por nosotros, pecadores, ahora y en la hora de nuestra muerte. Amén."
                if (paragraphs.size == 22 && paragraphs[15] == "(menciona tu petición aquí…)" &&
                    paragraphs[14].startsWith("¡Oh Padre Eterno!") &&
                    paragraphs[17].startsWith("Antífona.") &&
                    paragraphs.count { it == fatherText } == 3 &&
                    paragraphs.count { it == hailText } == 3) {
                    written("Tres Padrenuestros y tres Avemarías, en reverencia de las tres insignias de la Pasión con que se mostró el divino Corazón a Santa Margarita de Alacoque.",
                        List(3) { listOf(pn, am) }.flatten(),
                        List(3) { listOf(fatherText, hailText) }.flatten())
                } else emptyList()
            }
        }
        "novena-a-san-judas-tadeo" -> if (language == AppLanguage.ES) {
            val a = exact("¡Oh Apóstol Bendito con confianza te invocamos! (decir 3 veces)", repeated(3, invocation))
            val b = exact("¡Oh San Judas, esperanza del desesperado, ayúdame en mi aflicción! (decir 3 veces)", repeated(3, invocation))
            if (a.size == 1 && b.size == 1 && a.single().paragraph < b.single().paragraph) a + b else emptyList()
        } else emptyList()
        "novena-de-la-cuaresma-de-san-miguel" -> {
            val a = exact(tr("Sagrado Corazón de Jesús, ten piedad de nosotros. (3 veces)", "Sacred Heart of Jesus, have mercy on us. (x3)", "Sagrado Coração de Jesus, tende piedade de nós. (3 vezes)"), repeated(3, invocation))
            val anchor = tr("Reza un Padre nuestro en honor de cada uno de los siguientes ángeles:", "Say one Our Father in honor of each of the following Angels:", "Reze um Pai-Nosso em honra de cada um dos seguintes Anjos:")
            val angels = listOf(
                tr("San Miguel,", "St Michael,", "São Miguel,"),
                tr("San Gabriel,", "St Gabriel,", "São Gabriel,"),
                tr("San Rafael,", "St Raphael", "São Rafael,"),
                tr("tu Ángel de la Guarda.", "Your Guardian Angel", "o seu Anjo da Guarda.")
            )
            val i = paragraphs.indices.filter { paragraphs[it] == anchor }.singleOrNull() ?: -1
            val b = if (i >= 0 && paragraphs.drop(i + 1).take(4) == angels) {
                listOf(NovenaCountBlock(i + 4, angels.map { "$pn · ${it.trimEnd(',', '.')}" }))
            } else emptyList()
            if (a.size == 1 && b.size == 1 && a.single().paragraph < b.single().paragraph) a + b else emptyList()
        }
        "novena-de-navidad-de-san-andres" -> exact(
            tr("(Ten en cuenta que, tradicionalmente, esta oración se repetía 15 veces al día durante el Adviento.)",
                "(Note that traditionally this prayer was repeated 15 times per day during Advent.)",
                "(Tradicionalmente, esta oração é rezada quinze vezes ao dia a partir de 30 de novembro, festa de Santo André.)"),
            repeated(15, prayer)
        )
        "novena-del-rosario-de-54-dias" -> {
            val intro = tr("El Ave María (3 veces)", "The Hail Mary x3", "A Ave-Maria (3 vezes)")
            val initial = paragraphs.indices.filter { paragraphs[it].lines().map(String::trim) == listOf(intro) + writtenHail.get(language).lines() }
            val decade = listOf(
                tr("Padre Nuestro", "Our Father", "Pai-Nosso"),
                tr("Diez Ave Marías", "Ten Hail Marys", "Dez Ave-Marias"),
                tr("Gloria", "Glory Be", "Glória ao Pai"),
                tr("Oración de Fátima", "Fatima Prayer", "Oração de Fátima")
            )
            val localFatima = tr("Oh Jesús mío, perdona nuestros pecados, líbranos del fuego del infierno, lleva al cielo a todas las almas, especialmente a las más necesitadas de tu misericordia.",
                "Oh my Jesus, forgive us our sins, save us from the fires of hell, and lead all souls to Heaven, especially those in most need of Thy mercy.",
                "Ó meu Jesus, perdoai-nos, livrai-nos do fogo do inferno; levai as almas todas para o céu e socorrei principalmente as que mais precisarem.")
            val hits = paragraphs.indices.filter { paragraphs[it].lines().map(String::trim) == decade + localFatima }
            if (initial.size != 1 || hits.size != 5 || initial.single() >= hits.first()) emptyList()
            else listOf(NovenaCountBlock(initial.single(), repeated(3, hail))) +
                hits.map { NovenaCountBlock(it, listOf(pn) + repeated(10, hail) + gl + fatima.get(language)) }
        }
        else -> reviewedClosingCycleStart(id, language, paragraphs)?.let { start ->
            listOf(NovenaCountBlock(start + 2, listOf(pn, am, gl)))
        } ?: emptyList()
    }
    // Preserve the independent, already implemented invocation in its ritual
    // position. Add a common cycle only for the exact additional reviewed form.
    val supplemental = reviewedSupplementalCycle(id, language, paragraphs) ?: return existing
    val expected = if (supplemental.invocationParagraph < 0) emptyList()
        else listOf(NovenaCountBlock(supplemental.invocationParagraph, threeInvocation))
    if (existing != expected) return existing
    return (existing + NovenaCountBlock(supplemental.rule.start + 2, listOf(pn, am, gl)))
        .sortedBy { it.paragraph }
}

// Exact full local formulas shared by the restored Peregrine, Sebastian,
// Sacred Heart and Benedict the Moor editions. Keep their punctuation and lines.
private val writtenHail = LocalizedText(
    "Dios te salve, María, llena eres de gracia,\nel Señor es contigo.\nBendita tú eres entre todas las mujeres,\ny bendito es el fruto de tu vientre, Jesús.\nSanta María, Madre de Dios,\nruega por nosotros, pecadores,\nahora y en la hora de nuestra muerte.\nAmén.",
    "Hail Mary, full of grace, the Lord is with thee.\nBlessed art thou among women, and blessed is the fruit of thy womb, Jesus.\nHoly Mary, Mother of God, pray for us sinners now, and at the hour of our death, Amen.",
    "Ave Maria, cheia de graça, o Senhor é convosco,\nbendita sois vós entre as mulheres,\ne bendito é o fruto do vosso ventre, Jesus.\nSanta Maria, Mãe de Deus,\nrogai por nós, pecadores,\nagora e na hora da nossa morte.\nAmém."
)
private val writtenFather = LocalizedText(
    "Padre nuestro, que estás en el cielo,\nsantificado sea tu nombre;\nvenga a nosotros tu reino;\nhágase tu voluntad en la tierra como en el cielo.\nDanos hoy nuestro pan de cada día;\nperdona nuestras ofensas,\ncomo también nosotros perdonamos a los que nos ofenden;\nno nos dejes caer en tentación,\ny líbranos del mal.\nAmén.",
    "Our Father, Who art in Heaven,\nHallowed be Thy Name.\nThy Kingdom come,\nThy will be done, on earth as it is in Heaven.\nGive us this day our daily bread,\nand forgive us our trespasses,\nas we forgive those who trespass against us.\nAnd lead us not into temptation,\nbut deliver us from evil,\nAmen.",
    "Pai nosso que estais nos céus,\nsantificado seja o vosso nome;\nvenha a nós o vosso reino;\nseja feita a vossa vontade\nassim na terra como no céu.\nO pão nosso de cada dia nos dai hoje;\nperdoai-nos as nossas ofensas\nassim como nós perdoamos a quem nos tem ofendido;\ne não nos deixeis cair em tentação,\nmas livrai-nos do mal.\nAmém."
)

/** One action alongside each already-written prayer; no extra recitation implied. */
@Composable
internal fun NovenaWrittenStepControl(block: NovenaCountBlock, ordinal: Int, step: Int, count: Int, language: AppLanguage, onChange: (Int) -> Unit) {
    val completed = count.coerceIn(0, block.steps.size)
    val tag = "novena_counter_${block.paragraph}_step_$step"
    val name = block.steps[step]
    val position = "${step + 1} / ${block.steps.size}"
    fun tr(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(language)
    val recorded = step < completed
    val label = if (recorded) tr("Rezado: $name · $position", "Prayed: $name · $position", "Rezado: $name · $position")
        else tr("Registrar: $name · $position", "Count: $name · $position", "Registrar: $name · $position")
    AppSecondaryCapsule(
        label = label, onClick = { if (recorded) onChange(completed - 1) else onChange(completed + 1) },
        enabled = step == completed || step == completed - 1, fillWidth = true, tag = tag,
        modifier = Modifier.semantics {
            stateDescription = tr("Grupo $ordinal: $completed de ${block.steps.size}; ${if (recorded) "deshacer último" else "registrar"}",
                "Group $ordinal: $completed of ${block.steps.size}; ${if (recorded) "undo last" else "count"}",
                "Grupo $ordinal: $completed de ${block.steps.size}; ${if (recorded) "desfazer último" else "registrar"}")
        }
    )
}

@Composable
internal fun NovenaCountControl(block: NovenaCountBlock, count: Int, language: AppLanguage, ordinal: Int = 1,
    showStepOrdinal: Boolean = true, onChange: (Int) -> Unit) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val total = block.steps.size
    val tag = "novena_counter_${block.paragraph}"
    val completed = count.coerceIn(0, total)
    fun tr(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(language)
    Column(Modifier.fillMaxWidth().testTag(tag), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(tr("Contador de oración · $ordinal", "Prayer counter · $ordinal", "Contador de oração · $ordinal"),
            color = design.palette.textSecondary, style = styles.footnote)
        Text("$completed / $total", Modifier.testTag("${tag}_value").semantics {
            liveRegion = LiveRegionMode.Polite
            stateDescription = tr("Grupo $ordinal: $completed de $total", "Group $ordinal: $completed of $total", "Grupo $ordinal: $completed de $total")
        },
            color = design.palette.textPrimary, style = styles.headline)
        AppProgressBar(completed.toFloat() / total, Modifier.semantics { progressBarRangeInfo = ProgressBarRangeInfo(completed.toFloat(), 0f..total.toFloat()) })
        val next = block.steps.getOrNull(completed)?.let {
            if (showStepOrdinal) "$it · ${completed + 1}" else it
        }
        AppSecondaryCapsule(
            label = if (next == null) tr("Completado", "Completed", "Concluído")
                else tr("Registrar: $next", "Count: $next", "Registrar: $next"),
            onClick = { onChange((completed + 1).coerceAtMost(total)) },
            enabled = next != null, fillWidth = true, tag = "${tag}_add",
            modifier = Modifier.semantics { stateDescription = tr("Grupo $ordinal", "Group $ordinal", "Grupo $ordinal") }
        )
        if (completed > 0) AppSecondaryCapsule(
            label = tr("Deshacer última", "Undo last", "Desfazer última"),
            onClick = { onChange(completed - 1) },
            fillWidth = true, tag = "${tag}_undo",
            modifier = Modifier.semantics { stateDescription = tr("Grupo $ordinal", "Group $ordinal", "Grupo $ordinal") }
        )
    }
}
