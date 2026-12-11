package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.ui.design.AppProgressBar
import com.example.ui.design.AppSecondaryCapsule
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

/** A manual aid for a reviewed rubric, not a replacement or expansion of the prayer text. */
internal data class NovenaCountBlock(val paragraph: Int, val steps: List<String>)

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
    fun tr(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(language)
    val pn = father.get(language)
    val am = hail.get(language)
    val gl = glory.get(language)
    fun repeated(count: Int, name: LocalizedText) = List(count) { name.get(language) }
    fun exact(anchor: String, steps: List<String>, expected: Int = 1): List<NovenaCountBlock> {
        val hits = paragraphs.indices.filter { paragraphs[it] == anchor }
        return if (hits.size == expected) hits.map { NovenaCountBlock(it, steps) } else emptyList()
    }
    val threeHail = repeated(3, hail)
    val threeFather = repeated(3, father)
    val threeGlory = repeated(3, glory)
    val threeInvocation = repeated(3, invocation)
    return when (id) {
        "novena-a-la-inmaculada-concepcion" ->
            if (language == AppLanguage.PT) exact("Rezar três Ave-Marias.", threeHail) else emptyList()
        "novena-a-la-medalla-milagrosa" -> {
            val verse = tr("V. Oh María, sin pecado concebida,", "V. O Mary, conceived without sin,", "V. Ó Maria concebida sem pecado,")
            val response = tr("R. Ruega por nosotros que recurrimos a ti. (3 veces)", "R. Pray for us who have recourse to thee. (3 times)", "R. Rogai por nós que recorremos a vós. (3 vezes)")
            val blocks = exact(response, threeInvocation, 2)
            if (blocks.all { paragraphs.getOrNull(it.paragraph - 1) == verse }) blocks else emptyList()
        }
        "novena-a-la-virgen-de-los-dolores" ->
            if (language == AppLanguage.ES) exact("Rezar tres avemarías.", threeHail) else emptyList()
        "novena-a-nuestra-senora-de-la-esperanza", "novena-a-san-gerardo-mayela" -> when (language) {
            AppLanguage.ES -> exact("Dios te salve, María. (3 veces)", threeHail)
            AppLanguage.PT -> exact("Ave-Maria (3 vezes)", threeHail)
            AppLanguage.EN -> emptyList()
        }
        "novena-a-nuestra-senora-de-la-paz" -> {
            val first = exact(tr("Padre nuestro (3 veces)", "Our Father (3 times)", "Pai-Nosso (3 vezes)"), threeFather)
            val second = exact(tr("Dios te salve, María (3 veces)", "Hail Mary (3 times)", "Ave-Maria (3 vezes)"), threeHail)
            if (first.size == 1 && second.size == 1 && first.single().paragraph < second.single().paragraph) first + second else emptyList()
        }
        "novena-a-nuestra-senora-del-perpetuo-socorro" ->
            if (language == AppLanguage.PT) exact("Ave Maria 3x", threeHail) else emptyList()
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
            AppLanguage.EN -> emptyList()
        }
        "novena-a-san-luis-maria-de-montfort" -> when (language) {
            AppLanguage.ES -> exact("San Luis María de Montfort, ruega por nosotros. (3 veces)", threeInvocation)
            AppLanguage.PT -> exact("São Luís de Montfort, rogai por nós. (3 vezes)", threeInvocation)
            AppLanguage.EN -> emptyList()
        }
        "novena-a-san-maximiliano-kolbe" -> when (language) {
            AppLanguage.ES -> exact("Dios te salve, María. (3 veces)", threeHail)
            AppLanguage.PT -> exact("Ave-Maria (3 vezes).", threeHail)
            AppLanguage.EN -> emptyList()
        }
        "novena-a-san-miguel-arcangel" ->
            if (language == AppLanguage.ES) exact("Rezar un Padrenuestro, tres Avemarías y Gloria.", listOf(pn) + threeHail + gl) else emptyList()
        "novena-a-san-peregrino" -> exact(
            tr("Ahora se rezarán tres Avemarías en memoria de las lágrimas que vertió esta soberana Reina, y después se dirá:",
                "Now pray three Hail Marys in memory of the tears shed by this sovereign Queen, and then say:",
                "Agora rezem-se três Ave-Marias em memória das lágrimas derramadas por esta soberana Rainha, e depois diga-se:"), threeHail)
        "novena-a-san-roque" -> exact(
            tr("San Roque, ruega por nosotros. (3 veces)", "St. Rocco, pray for us – 3 times.", "São Roque, rogai por nós (3 vezes)."), threeInvocation)
        "novena-a-santa-bernardita" -> when (language) {
            AppLanguage.ES -> exact("Oh María, sin pecado concebida, ruega por nosotros que recurrimos a ti. (3 veces)", threeInvocation)
            AppLanguage.PT -> exact("Ó Maria concebida sem pecado, rogai por nós que recorremos a vós. (3 vezes)", threeInvocation)
            AppLanguage.EN -> emptyList()
        }
        "novena-a-santa-gianna-beretta-molla" -> exact(
            tr("Dios te salve, María (3 veces)… Amén.", "3 Hail Marys… Amen.", "Ave-Maria (3 vezes)… Amém."), threeHail)
        "novena-a-santa-juana-de-arco" -> when (language) {
            AppLanguage.ES -> exact("Dios te salve, María. (3 veces)", threeHail)
            AppLanguage.PT -> exact("Ave-Maria. (3 vezes)", threeHail)
            AppLanguage.EN -> emptyList()
        }
        "novena-al-inmaculado-corazon-de-maria" -> when (language) {
            AppLanguage.ES -> exact("Para alcanzarlas, rezar cinco Avemarías al Inmaculado Corazón de María.", repeated(5, hail))
            AppLanguage.PT -> exact("Três Ave-Marias.", threeHail)
            AppLanguage.EN -> emptyList()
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
        "novena-por-el-respeto-a-la-vida" -> exact(
            tr("Dios te salve, María. (3 veces)", "3 Hail Marys", "Ave-Maria. (3 vezes)"), threeHail)
        "novena-a-sao-benedito" -> exact(
            tr("Ofrecemos tres Padres Nuestros a la Santísima Trinidad para alcanzar por medio de San Benito la gracia especial que pedimos en esta Novena.",
                "We offer three Our Fathers to the Most Holy Trinity to obtain, through Saint Benedict, the special grace we ask in this Novena.",
                "Oferecemos três Pais-Nossos à Santíssima Trindade para alcançar, por meio de São Benedito, a graça especial que pedimos nesta Novena."), threeFather)
        "novena-a-san-andres-avelino" -> {
            val sequence = listOf(
                tr("Padre nuestro.", "Our Father", "Pai-Nosso."),
                tr("Dios te salve, María.", "Hail Mary", "Ave-Maria."),
                tr("Gloria al Padre.", "Glory Be", "Glória ao Pai.")
            )
            val hits = paragraphs.windowed(3).mapIndexedNotNull { i, p -> if (p == sequence) i + 2 else null }
            if (hits.size == 3) hits.map { NovenaCountBlock(it, listOf(pn, am, gl)) } else emptyList()
        }
        "novena-a-nuestra-senora-de-lourdes" -> when (language) {
            AppLanguage.ES -> exact("Tres Avemarías y un Gloria. Pedir la gracia que se desea obtener con esta novena.", repeated(3, hail) + gl)
            AppLanguage.PT -> exact("Três Ave-Marias e um Glória. Pedir a graça que se deseja obter com esta novena.", repeated(3, hail) + gl)
            AppLanguage.EN -> emptyList()
        }
        "novena-a-nuestra-senora-de-las-gracias" ->
            if (language == AppLanguage.PT) exact("Rezar três Ave-Marias.", repeated(3, hail)) else emptyList()
        "novena-a-san-sebastian" ->
            if (language == AppLanguage.PT) {
                val hits = paragraphs.indices.filter { paragraphs[it].startsWith("Rezar-se-ão cinco Pais-Nossos e cinco Ave-Marias em reverência às cinco chagas") }
                val i = hits.singleOrNull()
                if (i != null && writtenPortuguesePairs(paragraphs, i, 5)) listOf(NovenaCountBlock(i, List(5) { listOf(pn, am) }.flatten())) else emptyList()
            } else emptyList()
        "novena-al-corazon-sagrado-de-jesus" -> when (language) {
            AppLanguage.PT -> {
                val hits = paragraphs.indices.filter { paragraphs[it].startsWith("Três Pais-Nossos e três Ave-Marias, em reverência às três insígnias") }
                val i = hits.singleOrNull()
                if (i != null && writtenPortuguesePairs(paragraphs, i, 3)) listOf(NovenaCountBlock(i, List(3) { listOf(pn, am) }.flatten())) else emptyList()
            }
            AppLanguage.EN -> {
                val hits = paragraphs.indices.filter { paragraphs[it].lines().map(String::trim) == listOf("Our Father", "Hail Mary", "Glory Be") }
                if (hits.size == 3) hits.map { NovenaCountBlock(it, listOf(pn, am, gl)) } else emptyList()
            }
            AppLanguage.ES -> emptyList()
        }
        "novena-a-san-judas-tadeo" -> if (language == AppLanguage.ES) {
            val a = exact("¡Oh Apóstol Bendito con confianza te invocamos! (decir 3 veces)", repeated(3, invocation))
            val b = exact("¡Oh San Judas, esperanza del desesperado, ayúdame en mi aflicción! (decir 3 veces)", repeated(3, invocation))
            if (a.size == 1 && b.size == 1) (a + b).sortedBy { it.paragraph } else emptyList()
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
            val i = paragraphs.indexOf(anchor)
            val b = if (i >= 0 && paragraphs.drop(i + 1).take(4) == angels) {
                listOf(NovenaCountBlock(i + 4, angels.map { "$pn · ${it.trimEnd(',', '.')}" }))
            } else emptyList()
            a + b
        }
        "novena-de-navidad-de-san-andres" -> exact(
            tr("(Ten en cuenta que, tradicionalmente, esta oración se repetía 15 veces al día durante el Adviento.)",
                "(Note that traditionally this prayer was repeated 15 times per day during Advent.)",
                "(Tradicionalmente, esta oração é rezada quinze vezes ao dia a partir de 30 de novembro, festa de Santo André.)"),
            repeated(15, prayer)
        )
        "novena-del-rosario-de-54-dias" -> {
            val intro = tr("El Ave María (3 veces)", "The Hail Mary x3", "A Ave-Maria (3 vezes)")
            val initial = paragraphs.indices.filter { paragraphs[it].lineSequence().first() == intro }
            val decade = listOf(
                tr("Padre Nuestro", "Our Father", "Pai-Nosso"),
                tr("Diez Ave Marías", "Ten Hail Marys", "Dez Ave-Marias"),
                tr("Gloria", "Glory Be", "Glória ao Pai"),
                tr("Oración de Fátima", "Fatima Prayer", "Oração de Fátima")
            )
            val hits = paragraphs.indices.filter { paragraphs[it].lines().take(4).map(String::trim) == decade }
            if (initial.size != 1 || hits.size != 5) emptyList()
            else listOf(NovenaCountBlock(initial.single(), repeated(3, hail))) +
                hits.map { NovenaCountBlock(it, listOf(pn) + repeated(10, hail) + gl + fatima.get(language)) }
        }
        else -> emptyList()
    }
}

private fun writtenPortuguesePairs(paragraphs: List<String>, anchor: Int, count: Int): Boolean {
    val written = paragraphs.drop(anchor + 1).take(count * 2)
    return written.size == count * 2 && written.withIndex().all { (i, text) ->
        text.startsWith(if (i % 2 == 0) "Pai nosso que estais nos céus," else "Ave Maria, cheia de graça,")
    }
}

@Composable
internal fun NovenaCountControl(block: NovenaCountBlock, count: Int, language: AppLanguage, onChange: (Int) -> Unit) {
    val design = LocalAppDesign.current
    val styles = LocalAppTextStyles.current
    val total = block.steps.size
    val tag = "novena_counter_${block.paragraph}"
    val completed = count.coerceIn(0, total)
    fun tr(es: String, en: String, pt: String) = LocalizedText(es, en, pt).get(language)
    Column(Modifier.fillMaxWidth().testTag(tag), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(tr("Contador de oración", "Prayer counter", "Contador de oração"),
            color = design.palette.textSecondary, style = styles.footnote)
        Text("$completed / $total", Modifier.testTag("${tag}_value").semantics { liveRegion = LiveRegionMode.Polite },
            color = design.palette.textPrimary, style = styles.headline)
        AppProgressBar(completed.toFloat() / total)
        val next = block.steps.getOrNull(completed)
        AppSecondaryCapsule(
            label = if (next == null) tr("Completado", "Completed", "Concluído")
                else tr("Registrar: $next", "Count: $next", "Registrar: $next"),
            onClick = { onChange((completed + 1).coerceAtMost(total)) },
            enabled = next != null, fillWidth = true, tag = "${tag}_add"
        )
        if (completed > 0) AppSecondaryCapsule(
            label = tr("Deshacer última", "Undo last", "Desfazer última"),
            onClick = { onChange(completed - 1) },
            fillWidth = true, tag = "${tag}_undo"
        )
    }
}
