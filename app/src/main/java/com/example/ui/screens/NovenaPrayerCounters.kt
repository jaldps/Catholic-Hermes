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
    fun exact(anchor: String, steps: List<String>): List<NovenaCountBlock> {
        val hits = paragraphs.indices.filter { paragraphs[it] == anchor }
        return if (hits.size == 1) listOf(NovenaCountBlock(hits.single(), steps)) else emptyList()
    }
    return when (id) {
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
