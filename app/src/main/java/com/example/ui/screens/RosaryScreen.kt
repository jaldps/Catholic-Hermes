package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.audio.LiturgicalTtsManager
import com.example.data.audio.RecitationVoiceMode
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.models.RosaryMystery
import com.example.data.models.RosaryMysteryType
import com.example.data.prefs.RosaryLargeBeadFeedback
import com.example.data.prefs.UserPreferencesStore
import com.example.data.repository.CatholicDataRepository
import com.example.data.repository.Chaplet
import com.example.data.repository.ChapletCatalog
import com.example.data.repository.ChapletPrayers
import com.example.ui.components.BeadStyle
import com.example.data.repository.LatinPrayer
import com.example.data.repository.LatinPrayers
import com.example.data.repository.LitanyLine
import com.example.data.repository.LitanyOfLoreto
import com.example.data.repository.RosaryMysteryReflection
import com.example.data.repository.rosaryMysteryReflection
import com.example.ui.components.CandleBeads
import com.example.ui.components.CandlePart
import com.example.ui.components.CandlelightPage
import com.example.ui.components.CandlelightPrayer
import com.example.ui.components.CandlelightTheme
import com.example.ui.components.candlelightLabel
import com.example.ui.components.rememberCandlelight
import com.example.ui.components.LatinText
import com.example.ui.components.RosaryBeadHaptics
import com.example.ui.components.rememberLatinChoice
import com.example.ui.components.BeadKind
import com.example.ui.components.BeadReel
import com.example.ui.components.RosaryLoopMap
import com.example.ui.components.RosaryLook
import com.example.ui.components.RosaryLookSheet
import com.example.ui.components.RosaryPreset
import com.example.ui.components.rosaryPieces
import com.example.ui.components.BeadPiece
import com.example.ui.design.AppSupportingPaneLayout
import com.example.ui.design.AppPaneSide
import com.example.ui.design.AppPaneWidth
import com.example.ui.design.appWindowSize
import com.example.ui.design.appWindowClass
import com.example.ui.design.AppWindowClass
import com.example.ui.design.appSafeInsets
import com.example.ui.design.rememberPanelBack
import com.example.ui.design.AppEdgeToEdge
import com.example.ui.design.AppHideTabBar
import com.example.ui.design.appPreparingRing
import com.example.ui.components.preparingVoiceState
import com.example.ui.design.AppGlassIconButton
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSegmentedTabs
import com.example.ui.design.AppSecondaryButton
import com.example.ui.design.AppCard
import com.example.ui.design.AppDetailHeader
import com.example.ui.design.AppDivider
import com.example.ui.design.AppInlineTitle
import com.example.ui.design.LocalPreferencesStore
import com.example.ui.design.statusBarHeight
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.positionInRoot
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import com.example.ui.design.AppSheet
import com.example.ui.design.lumenGlass
import com.example.ui.design.lumenPress
import com.example.ui.design.rememberAssetBitmap
import com.example.ui.design.PrepareNextAssetBitmap
import com.example.ui.design.rememberFirstAsset
import com.example.ui.design.rememberHeroMeta
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles
import kotlin.math.roundToInt

private fun AppLanguage.pick(es: String, en: String, pt: String): String = when (this) {
    AppLanguage.ES -> es
    AppLanguage.EN -> en
    AppLanguage.PT -> pt
}

/** A decade is one Our Father bead followed by ten Hail Mary beads. */
private const val HailMarysPerDecade = 10

// ---------------------------------------------------------------------------
// The guide as data
// ---------------------------------------------------------------------------


/** One physical bead on the rail; [row] groups the pendant, each decade and the medal. */
internal data class BeadSpec(val kind: BeadKind, val row: Int, val color: Long? = null, val dimmed: Boolean = false)

/**
 * One thing to pray, said once.
 *
 * A prayer said N times in a row (three Hail Marys, ten Hail Marys) is N steps,
 * each knowing it is [repetition] of [count], so every bead can be marked.
 */
/** One long pulse, or the mystery's own signal, though the bead was already in hand. */
internal enum class StepTouch { ONE_LONG, MYSTERY }

internal data class GuideStep(
    /** Short name of the prayer: "Hail Mary". */
    val name: String,
    /** What this saying is offered for, or the mystery it announces. */
    val intention: String? = null,
    /** What a beginner does here, in plain words. */
    val rubric: String,
    /** The full text; with a [response] it is the leader's half. */
    val leader: String,
    /** The congregation's half, or empty for a prayer said straight through. */
    val response: String = "",
    /** A meditation read after the announcement of a mystery. */
    val meditation: String? = null,
    /** Scripture reference and fruit, beneath the text. */
    val detail: String? = null,
    /** Index into the guide's beads. */
    val bead: Int,
    /** 0 = opening, 1..decadeCount = decades, decadeCount + 1 = closing. */
    val section: Int,
    val repetition: Int = 1,
    val count: Int = 1,
    val optional: Boolean = false,
    /** A chaplet's own rubric (the source's instruction): shown small above the text, never narrated. */
    val chapletRubric: String? = null,
    /** A chaplet's meditation introduces the prayer instead of following it. */
    val meditationFirst: Boolean = false,
    val mysteryReflection: RosaryMysteryReflection? = null,
    /** How this prayer is felt when it does not follow from its bead alone. */
    val touch: StepTouch? = null
) {
    /** What a single voice reads aloud when there is no leader/response split. */
    val narration: String get() =
        (if (meditationFirst) listOfNotNull(meditation, leader) else listOfNotNull(leader, meditation)).joinToString("\n\n")
}

internal data class GuideSection(
    val index: Int,
    val title: String,
    val subtitle: String,
    val firstStep: Int
)

/** A whole devotion: the steps, the beads they sit on, and its parts. */
internal class PrayerGuide(
    val steps: List<GuideStep>,
    val beads: List<BeadSpec>,
    val sections: List<GuideSection>,
    val decadeCount: Int,
    /** A chaplet names its own parts (index = section); the Rosary and Mercy leave this null. */
    val partLabels: List<String>? = null,
    /** The meditation that opens each section of a chaplet, for the context column. */
    val sectionMeditations: List<String?> = emptyList()
) : StepMap {
    override val stepCount: Int get() = steps.size
    override fun isOptional(index: Int): Boolean = steps[index].optional

    fun firstStepOn(bead: Int): Int = steps.indexOfFirst { it.bead == bead }

    /** From the map a large bead opens its own mystery, not the Glory Be that closes the one before. */
    fun openingStepOn(bead: Int): Int = steps.indexOfFirst { it.bead == bead && it.touch != StepTouch.ONE_LONG }

    /**
     * Where a tap or a drag onto [bead] goes from step [current]: the first prayer said on it. The bead
     * already in hand keeps its place (tapping it never sends the person back to its first prayer),
     * and a bead no prayer rests on goes nowhere.
     */
    fun stepForBead(bead: Int, current: Int): Int? =
        if (steps.getOrNull(current)?.bead == bead) null else firstStepOn(bead).takeIf { it >= 0 }

    /** Moving one step forward from [from] to [to] completes a decade. Jumps never do. */
    fun finishesDecade(from: Int, to: Int): Boolean =
        to == from + 1 && steps[to].section != steps[from].section && steps[from].section in 1..decadeCount
}

private class GuideBuilder {
    val beads = mutableListOf<BeadSpec>()
    val steps = mutableListOf<GuideStep>()
    private val sections = mutableListOf<GuideSection>()

    fun bead(kind: BeadKind, row: Int): Int {
        beads += BeadSpec(kind, row)
        return beads.lastIndex
    }

    fun section(index: Int, title: String, subtitle: String) {
        sections += GuideSection(index, title, subtitle, steps.size)
    }

    fun build(decadeCount: Int) = PrayerGuide(steps.toList(), beads.toList(), sections.toList(), decadeCount)
}

/** A prayer's two halves: what the leader says and what all answer. */
internal data class Said(val leader: String, val response: String = "")

// ---------------------------------------------------------------------------
// Prayer texts, in the traditional wording of each language
// ---------------------------------------------------------------------------

private fun signOfCross(lang: AppLanguage) = Said(
    lang.pick(
        "En el nombre del Padre, y del Hijo, y del Espíritu Santo. Amén.",
        "In the name of the Father, and of the Son, and of the Holy Spirit. Amen.",
        "Em nome do Pai, e do Filho, e do Espírito Santo. Amém."
    )
)

private fun ourFather(lang: AppLanguage) = Said(
    lang.pick(
        "Padre nuestro, que estás en el cielo, santificado sea tu Nombre; venga a nosotros tu Reino; hágase tu voluntad en la tierra como en el cielo.",
        "Our Father, who art in heaven, hallowed be thy name; thy kingdom come; thy will be done on earth as it is in heaven.",
        "Pai nosso, que estais nos céus, santificado seja o vosso nome; venha a nós o vosso reino; seja feita a vossa vontade assim na terra como no céu."
    ),
    lang.pick(
        "Danos hoy nuestro pan de cada día; perdona nuestras ofensas, como también nosotros perdonamos a los que nos ofenden; no nos dejes caer en la tentación, y líbranos del mal. Amén.",
        "Give us this day our daily bread; and forgive us our trespasses, as we forgive those who trespass against us; and lead us not into temptation, but deliver us from evil. Amen.",
        "O pão nosso de cada dia nos dai hoje; perdoai-nos as nossas ofensas assim como nós perdoamos a quem nos tem ofendido; e não nos deixeis cair em tentação, mas livrai-nos do mal. Amém."
    )
)

private fun hailMary(lang: AppLanguage) = Said(
    lang.pick(
        "Dios te salve, María, llena eres de gracia; el Señor es contigo. Bendita tú eres entre todas las mujeres, y bendito es el fruto de tu vientre, Jesús.",
        "Hail Mary, full of grace, the Lord is with thee. Blessed art thou among women, and blessed is the fruit of thy womb, Jesus.",
        "Ave Maria, cheia de graça, o Senhor é convosco. Bendita sois vós entre as mulheres, e bendito é o fruto do vosso ventre, Jesus."
    ),
    lang.pick(
        "Santa María, Madre de Dios, ruega por nosotros, pecadores, ahora y en la hora de nuestra muerte. Amén.",
        "Holy Mary, Mother of God, pray for us sinners, now and at the hour of our death. Amen.",
        "Santa Maria, Mãe de Deus, rogai por nós, pecadores, agora e na hora de nossa morte. Amém."
    )
)

private fun gloryBe(lang: AppLanguage) = Said(
    lang.pick(
        "Gloria al Padre, y al Hijo, y al Espíritu Santo.",
        "Glory be to the Father, and to the Son, and to the Holy Spirit.",
        "Glória ao Pai, ao Filho e ao Espírito Santo."
    ),
    lang.pick(
        "Como era en el principio, ahora y siempre, por los siglos de los siglos. Amén.",
        "As it was in the beginning, is now, and ever shall be, world without end. Amen.",
        "Como era no princípio, agora e sempre, pelos séculos dos séculos. Amém."
    )
)

/** Reuse the Rosary's existing formulas without duplicating their translations. */
internal enum class CommonPrayer { OUR_FATHER, HAIL_MARY, GLORY_BE }

internal fun commonPrayerText(prayer: CommonPrayer, language: AppLanguage): String {
    val said = when (prayer) {
        CommonPrayer.OUR_FATHER -> ourFather(language)
        CommonPrayer.HAIL_MARY -> hailMary(language)
        CommonPrayer.GLORY_BE -> gloryBe(language)
    }
    return listOf(said.leader, said.response).filter(String::isNotBlank).joinToString(" ")
}

private fun fatimaPrayer(lang: AppLanguage) = Said(
    lang.pick(
        "Oh Jesús mío, perdona nuestros pecados, líbranos del fuego del infierno, lleva al cielo a todas las almas, especialmente a las más necesitadas de tu misericordia.",
        "O my Jesus, forgive us our sins, save us from the fires of hell; lead all souls to heaven, especially those most in need of Thy mercy.",
        "Ó meu Jesus, perdoai-nos, livrai-nos do fogo do inferno, levai as almas todas para o céu e socorrei principalmente as que mais precisarem."
    )
)

private fun hailHolyQueen(lang: AppLanguage) = Said(
    lang.pick(
        "Dios te salve, Reina y Madre de misericordia, vida, dulzura y esperanza nuestra; Dios te salve. A ti llamamos los desterrados hijos de Eva; a ti suspiramos, gimiendo y llorando, en este valle de lágrimas.",
        "Hail, holy Queen, Mother of mercy, our life, our sweetness and our hope. To thee do we cry, poor banished children of Eve; to thee do we send up our sighs, mourning and weeping in this valley of tears.",
        "Salve, Rainha, Mãe de misericórdia, vida, doçura e esperança nossa, salve! A vós bradamos, os degredados filhos de Eva; a vós suspiramos, gemendo e chorando neste vale de lágrimas."
    ),
    lang.pick(
        "Ea, pues, Señora, abogada nuestra, vuelve a nosotros esos tus ojos misericordiosos; y después de este destierro muéstranos a Jesús, fruto bendito de tu vientre. ¡Oh clementísima, oh piadosa, oh dulce Virgen María!",
        "Turn then, most gracious advocate, thine eyes of mercy toward us, and after this our exile, show unto us the blessed fruit of thy womb, Jesus. O clement, O loving, O sweet Virgin Mary.",
        "Eia, pois, advogada nossa, esses vossos olhos misericordiosos a nós volvei; e depois deste desterro, mostrai-nos Jesus, bendito fruto do vosso ventre, ó clemente, ó piedosa, ó doce sempre Virgem Maria."
    )
)

private fun prayForUs(lang: AppLanguage) = Said(
    lang.pick(
        "Ruega por nosotros, santa Madre de Dios.",
        "Pray for us, O holy Mother of God.",
        "Rogai por nós, santa Mãe de Deus."
    ),
    lang.pick(
        "Para que seamos dignos de alcanzar las promesas de nuestro Señor Jesucristo.",
        "That we may be made worthy of the promises of Christ.",
        "Para que sejamos dignos das promessas de Cristo."
    )
)

private fun rosaryCollect(lang: AppLanguage) = Said(
    lang.pick(
        "Oremos. Oh Dios, cuyo Hijo unigénito, con su vida, muerte y resurrección, nos alcanzó el premio de la vida eterna; concédenos, te rogamos, que, meditando estos misterios del santísimo Rosario de la Bienaventurada Virgen María, imitemos lo que contienen y alcancemos lo que prometen. Por el mismo Cristo nuestro Señor.",
        "Let us pray. O God, whose only-begotten Son, by His life, death and resurrection, has purchased for us the rewards of eternal life, grant, we beseech Thee, that, meditating upon these mysteries of the most holy Rosary of the Blessed Virgin Mary, we may imitate what they contain and obtain what they promise. Through the same Christ our Lord.",
        "Oremos. Ó Deus, cujo Filho unigênito, por sua vida, morte e ressurreição, nos alcançou o prêmio da salvação eterna, concedei-nos, nós Vos pedimos, que, meditando estes mistérios do santíssimo Rosário da Bem-aventurada Virgem Maria, imitemos o que eles contêm e alcancemos o que prometem. Pelo mesmo Cristo, Nosso Senhor."
    ),
    lang.pick("Amén.", "Amen.", "Amém.")
)

private fun eternalFather(lang: AppLanguage) = Said(
    lang.pick(
        "Padre Eterno, te ofrezco el Cuerpo y la Sangre, el Alma y la Divinidad de tu amadísimo Hijo, nuestro Señor Jesucristo,",
        "Eternal Father, I offer You the Body and Blood, Soul and Divinity of Your Dearly Beloved Son, Our Lord, Jesus Christ,",
        "Eterno Pai, eu Vos ofereço o Corpo e o Sangue, a Alma e a Divindade de Vosso diletíssimo Filho, Nosso Senhor Jesus Cristo,"
    ),
    lang.pick(
        "como propiciación de nuestros pecados y los del mundo entero.",
        "in atonement for our sins and those of the whole world.",
        "em expiação dos nossos pecados e dos do mundo inteiro."
    )
)

private fun sorrowfulPassion(lang: AppLanguage) = Said(
    lang.pick(
        "Por su dolorosa Pasión,",
        "For the sake of His sorrowful Passion,",
        "Pela Sua dolorosa Paixão,"
    ),
    lang.pick(
        "ten misericordia de nosotros y del mundo entero.",
        "have mercy on us and on the whole world.",
        "tende misericórdia de nós e do mundo inteiro."
    )
)

private fun holyGod(lang: AppLanguage) = Said(
    lang.pick(
        "Santo Dios, Santo Fuerte, Santo Inmortal,",
        "Holy God, Holy Mighty One, Holy Immortal One,",
        "Deus Santo, Deus Forte, Deus Imortal,"
    ),
    lang.pick(
        "ten piedad de nosotros y del mundo entero.",
        "have mercy on us and on the whole world.",
        "tende piedade de nós e do mundo inteiro."
    )
)

private fun chapletClosing(lang: AppLanguage) = Said(
    lang.pick(
        "Oh Dios Eterno, en quien la misericordia es infinita y el tesoro de compasión inagotable, vuelve a nosotros Tu mirada bondadosa y aumenta Tu misericordia en nosotros, para que en los momentos difíciles no desesperemos ni nos desalentemos, sino que con gran confianza nos sometamos a Tu santa voluntad, que es el Amor y la Misericordia mismos. Amén.\n\n¡Jesús, en Ti confío!",
        "Eternal God, in whom mercy is endless and the treasury of compassion inexhaustible, look kindly upon us and increase Your mercy in us, that in difficult moments we might not despair nor become despondent, but with great confidence submit ourselves to Your holy will, which is Love and Mercy itself. Amen.\n\nJesus, I trust in You!",
        "Ó Deus Eterno, em quem a misericórdia é infinita e o tesouro da compaixão inesgotável, olhai-nos com bondade e aumentai a Vossa misericórdia em nós, para que nos momentos difíceis não desesperemos nem desanimemos, mas com grande confiança nos submetamos à Vossa santa vontade, que é o próprio Amor e a Misericórdia. Amém.\n\nJesus, eu confio em Vós!"
    )
)

/** The Latin of a step whose words are one of the common prayers. The Fatima prayer and the chaplet's own words have none here. */
internal fun latinOf(step: GuideStep, lang: AppLanguage): LatinPrayer? {
    val id = when (step.leader) {
        signOfCross(lang).leader -> "sign_of_the_cross"
        ourFather(lang).leader -> "our_father"
        hailMary(lang).leader -> "hail_mary"
        gloryBe(lang).leader -> "glory_be"
        hailHolyQueen(lang).leader -> "salve_regina"
        prayForUs(lang).leader -> "rosary_versicle"
        rosaryCollect(lang).leader -> "rosary_collect"
        else -> if (step.name == creedName(lang)) "creed" else return null
    }
    return LatinPrayers.default[id]
}

private fun LocalizedText.said(lang: AppLanguage, response: LocalizedText? = null) =
    Said(get(lang), response?.get(lang) ?: "")

// Names a beginner reads in the progress line.
private fun signName(lang: AppLanguage) = lang.pick("Señal de la cruz", "Sign of the Cross", "Sinal da cruz")
private fun creedName(lang: AppLanguage) = lang.pick("Credo de los Apóstoles", "Apostles' Creed", "Credo dos Apóstolos")
private fun ourFatherName(lang: AppLanguage) = lang.pick("Padre Nuestro", "Our Father", "Pai-Nosso")
private fun hailMaryName(lang: AppLanguage) = lang.pick("Ave María", "Hail Mary", "Ave-Maria")
private fun gloryBeName(lang: AppLanguage) = lang.pick("Gloria", "Glory Be", "Glória ao Pai")

private fun openingTitle(lang: AppLanguage) = lang.pick("Comienzo", "Opening", "Abertura")
private fun closingTitle(lang: AppLanguage) = lang.pick("Conclusión", "Closing", "Conclusão")
private fun decadeTitle(lang: AppLanguage, n: Int) = lang.pick("Década $n", "Decade $n", "Dezena $n")

private fun signRubric(lang: AppLanguage) = lang.pick(
    "Toma el crucifijo y santíguate: toca la frente, el pecho, el hombro izquierdo y el derecho mientras dices:",
    "Hold the crucifix and bless yourself — forehead, chest, left shoulder, right shoulder — as you say:",
    "Segure o crucifixo e faça o sinal da cruz — testa, peito, ombro esquerdo e ombro direito — enquanto diz:"
)

private fun endSignRubric(lang: AppLanguage) = lang.pick(
    "Termina santiguándote, como al principio.",
    "End by making the Sign of the Cross, as at the start.",
    "Termine fazendo o sinal da cruz, como no início."
)

private fun ourFatherRubric(lang: AppLanguage) = lang.pick(
    "En la cuenta que sigue al crucifijo, reza el Padre Nuestro.",
    "On the bead after the crucifix, pray the Our Father.",
    "Na conta depois do crucifixo, reze o Pai-Nosso."
)

private fun mysteryAnnouncement(
    lang: AppLanguage,
    type: RosaryMysteryType,
    position: Int,
    title: String
): String {
    val ordinal = when (position) {
        0 -> lang.pick("Primer", "First", "Primeiro")
        1 -> lang.pick("Segundo", "Second", "Segundo")
        2 -> lang.pick("Tercer", "Third", "Terceiro")
        3 -> lang.pick("Cuarto", "Fourth", "Quarto")
        4 -> lang.pick("Quinto", "Fifth", "Quinto")
        else -> "${position + 1}º"
    }
    val kind = when (type) {
        RosaryMysteryType.JOYFUL -> lang.pick("gozoso", "Joyful", "gozoso")
        RosaryMysteryType.SORROWFUL -> lang.pick("doloroso", "Sorrowful", "doloroso")
        RosaryMysteryType.GLORIOUS -> lang.pick("glorioso", "Glorious", "glorioso")
        RosaryMysteryType.LUMINOUS -> lang.pick("luminoso", "Luminous", "luminoso")
    }
    return lang.pick(
        "$ordinal misterio $kind: $title.",
        "The $ordinal $kind Mystery: $title.",
        "$ordinal mistério $kind: $title."
    )
}

// ---------------------------------------------------------------------------
// The two devotions, built once
// ---------------------------------------------------------------------------

/**
 * The Holy Rosary for one set of mysteries, crucifix to closing Sign of the Cross.
 *
 * Rail: crucifix, one large and three small beads on the pendant; then a large
 * bead and ten small for each decade; then the centre medal for the closing.
 * Each Glory Be and Fatima Prayer sits on the last bead of what it closes.
 */
internal fun buildRosaryGuide(mystery: RosaryMystery, creed: Said, lang: AppLanguage): PrayerGuide {
    val g = GuideBuilder()
    val decadeCount = mystery.decades.size

    g.section(
        0,
        openingTitle(lang),
        lang.pick(
            "Señal de la cruz, Credo, Padre Nuestro, tres Avemarías y Gloria",
            "Sign of the Cross, Creed, Our Father, three Hail Marys and Glory Be",
            "Sinal da cruz, Credo, Pai-Nosso, três Ave-Marias e Glória"
        )
    )
    val crucifix = g.bead(BeadKind.CRUCIFIX, 0)
    g.steps += GuideStep(
        name = signName(lang),
        rubric = signRubric(lang),
        leader = signOfCross(lang).leader,
        bead = crucifix,
        section = 0
    )
    g.steps += GuideStep(
        name = creedName(lang),
        rubric = lang.pick(
            "Todavía con el crucifijo en la mano, profesa la fe con el Credo de los Apóstoles.",
            "Still holding the crucifix, profess the faith with the Apostles' Creed.",
            "Ainda segurando o crucifixo, professe a fé com o Credo dos Apóstolos."
        ),
        leader = creed.leader,
        response = creed.response,
        bead = crucifix,
        section = 0
    )
    val firstLarge = g.bead(BeadKind.LARGE, 0)
    g.steps += GuideStep(
        name = ourFatherName(lang),
        rubric = ourFatherRubric(lang),
        leader = ourFather(lang).leader,
        response = ourFather(lang).response,
        bead = firstLarge,
        section = 0
    )
    val intentions = listOf(
        lang.pick("Por el aumento de la fe", "For an increase of faith", "Pelo aumento da fé"),
        lang.pick("Por el aumento de la esperanza", "For an increase of hope", "Pelo aumento da esperança"),
        lang.pick("Por el aumento de la caridad", "For an increase of charity", "Pelo aumento da caridade")
    )
    intentions.forEachIndexed { i, intention ->
        val bead = g.bead(BeadKind.SMALL, 0)
        g.steps += GuideStep(
            name = hailMaryName(lang),
            intention = intention,
            rubric = lang.pick(
                "En cada una de las tres cuentas pequeñas, un Ave María: por la fe, la esperanza y la caridad.",
                "On each of the three small beads, one Hail Mary: for faith, hope and charity.",
                "Em cada uma das três contas pequenas, uma Ave-Maria: pela fé, pela esperança e pela caridade."
            ),
            leader = hailMary(lang).leader,
            response = hailMary(lang).response,
            bead = bead,
            section = 0,
            repetition = i + 1,
            count = intentions.size
        )
    }
    // The Glory Be and the Fatima Prayer are said on the large bead that follows the small ones; after the last decade, on the medal.
    var ahead = g.bead(BeadKind.LARGE, 1)
    g.steps += GuideStep(
        name = gloryBeName(lang),
        rubric = lang.pick(
            "Después de la tercera Ave María, en la cuenta grande, reza el Gloria.",
            "After the third Hail Mary, on the large bead, pray the Glory Be.",
            "Depois da terceira Ave-Maria, na conta grande, reze o Glória."
        ),
        leader = gloryBe(lang).leader,
        response = gloryBe(lang).response,
        bead = ahead,
        section = 0,
        touch = StepTouch.ONE_LONG
    )

    mystery.decades.forEachIndexed { d, decade ->
        val section = d + 1
        val title = decade.title.get(lang)
        g.section(section, decadeTitle(lang, section), title)

        val large = ahead
        g.steps += GuideStep(
            name = lang.pick("Anuncio del misterio", "Announce the mystery", "Anúncio do mistério"),
            intention = title,
            rubric = lang.pick(
                "En la misma cuenta grande, anuncia el misterio y medítalo unos instantes en silencio.",
                "On the same large bead, announce the mystery and reflect on it for a moment in silence.",
                "Na mesma conta grande, anuncie o mistério e medite-o por alguns instantes em silêncio."
            ),
            leader = mysteryAnnouncement(lang, mystery.type, d, title),
            meditation = decade.meditation.get(lang),
            mysteryReflection = rosaryMysteryReflection(mystery.type, section),
            detail = "${decade.scriptureRef} · ${sentenceCaseFruit(decade.fruitOfMystery.get(lang), lang)}",
            bead = large,
            section = section,
            touch = StepTouch.MYSTERY
        )
        g.steps += GuideStep(
            name = ourFatherName(lang),
            rubric = lang.pick(
                "En la misma cuenta grande, reza el Padre Nuestro.",
                "On the same large bead, pray the Our Father.",
                "Na mesma conta grande, reze o Pai-Nosso."
            ),
            leader = ourFather(lang).leader,
            response = ourFather(lang).response,
            bead = large,
            section = section
        )
        repeat(HailMarysPerDecade) { i ->
            val bead = g.bead(BeadKind.SMALL, section)
            g.steps += GuideStep(
                name = hailMaryName(lang),
                rubric = lang.pick(
                    "Un Ave María en cada una de las diez cuentas pequeñas, contemplando el misterio.",
                    "One Hail Mary on each of the ten small beads, while contemplating the mystery.",
                    "Uma Ave-Maria em cada uma das dez contas pequenas, contemplando o mistério."
                ),
                leader = hailMary(lang).leader,
                response = hailMary(lang).response,
                bead = bead,
                section = section,
                repetition = i + 1,
                count = HailMarysPerDecade
            )
        }
        val last = section == decadeCount
        ahead = if (last) g.bead(BeadKind.MEDAL, decadeCount + 1) else g.bead(BeadKind.LARGE, section + 1)
        g.steps += GuideStep(
            name = gloryBeName(lang),
            rubric = if (last) lang.pick(
                "Después de la décima Ave María, en la medalla, reza el Gloria.",
                "After the tenth Hail Mary, on the medal, pray the Glory Be.",
                "Depois da décima Ave-Maria, na medalha, reze o Glória."
            ) else lang.pick(
                "Después de la décima Ave María, en la cuenta grande, reza el Gloria.",
                "After the tenth Hail Mary, on the large bead, pray the Glory Be.",
                "Depois da décima Ave-Maria, na conta grande, reze o Glória."
            ),
            leader = gloryBe(lang).leader,
            response = gloryBe(lang).response,
            bead = ahead,
            section = section,
            touch = StepTouch.ONE_LONG
        )
        g.steps += GuideStep(
            name = lang.pick("Oración de Fátima", "Fatima Prayer", "Oração de Fátima"),
            rubric = lang.pick(
                "Para cerrar la década, la oración que la Virgen enseñó en Fátima.",
                "To close the decade, the prayer Our Lady taught at Fatima.",
                "Para encerrar a dezena, a oração que Nossa Senhora ensinou em Fátima."
            ),
            leader = fatimaPrayer(lang).leader,
            bead = ahead,
            section = section,
            touch = StepTouch.ONE_LONG
        )
    }

    val closing = decadeCount + 1
    g.section(
        closing,
        closingTitle(lang),
        lang.pick(
            "Salve, letanías (opcional), oración final y señal de la cruz",
            "Hail, Holy Queen, the litany (optional), closing prayer and Sign of the Cross",
            "Salve-Rainha, ladainha (opcional), oração final e sinal da cruz"
        )
    )
    val medal = ahead
    g.steps += GuideStep(
        name = lang.pick("Salve", "Hail, Holy Queen", "Salve-Rainha"),
        rubric = lang.pick(
            "Terminadas las cinco décadas, en la medalla, saluda a la Virgen como Reina.",
            "With the five decades finished, at the centre medal, greet Our Lady as Queen.",
            "Terminadas as cinco dezenas, na medalha, saúde Nossa Senhora como Rainha."
        ),
        leader = hailHolyQueen(lang).leader,
        response = hailHolyQueen(lang).response,
        bead = medal,
        section = closing
    )

    // The Litany of Loreto follows the Hail Holy Queen. It is optional, so each
    // of its parts is marked so and can be skipped with Next. Its closing
    // versicle is the "Pray for us" step that already follows.
    val litany = LitanyOfLoreto.lines(lang)
    val litanyRubric = lang.pick(
        "Opcional. Las letanías se rezan al terminar las cinco decenas y la Salve. " +
            "Quien guía dice cada invocación y los demás contestan lo que sigue a ℟ " +
            "Si rezas solo, di las dos partes.",
        "Optional. The litany is prayed after the five decades and the Hail, Holy Queen. " +
            "The leader says each invocation and everyone answers what follows ℟ " +
            "Praying alone, say both parts.",
        "Opcional. A ladainha reza-se depois das cinco dezenas e da Salve-Rainha. " +
            "Quem conduz diz cada invocação e todos respondem o que segue a ℟ " +
            "Se rezar sozinho, diga as duas partes."
    )
    val trinityEnd = litany.indexOfFirst { it.call.startsWith("Santa Mar") || it.call.startsWith("Holy Mary") }
    val lambStart = litany.indexOfFirst {
        it.call.startsWith("Cordero") || it.call.startsWith("Lamb") || it.call.startsWith("Cordeiro")
    }
    g.steps += GuideStep(
        name = lang.pick("Letanías Lauretanas", "Litany of Loreto", "Ladainha de Nossa Senhora"),
        intention = lang.pick("Señor y Santísima Trinidad", "The Lord and the Holy Trinity", "O Senhor e a Santíssima Trindade"),
        rubric = litanyRubric,
        leader = litanyText(litany.subList(0, trinityEnd)),
        bead = medal,
        section = closing,
        optional = true
    )
    g.steps += GuideStep(
        name = lang.pick("Letanías Lauretanas", "Litany of Loreto", "Ladainha de Nossa Senhora"),
        intention = lang.pick("Invocaciones a la Virgen", "Invocations of Our Lady", "Invocações a Nossa Senhora"),
        rubric = lang.pick(
            "Opcional. A cada invocación se contesta «ruega por nosotros».",
            "Optional. Each invocation is answered “pray for us”.",
            "Opcional. A cada invocação responde-se «rogai por nós»."
        ),
        leader = litanyText(litany.subList(trinityEnd, lambStart)),
        bead = medal,
        section = closing,
        optional = true
    )
    g.steps += GuideStep(
        name = lang.pick("Cordero de Dios", "Lamb of God", "Cordeiro de Deus"),
        intention = lang.pick("Conclusión de las letanías", "End of the litany", "Conclusão da ladainha"),
        rubric = lang.pick(
            "Opcional. Tres veces, cada una con su respuesta.",
            "Optional. Three times, each with its own response.",
            "Opcional. Três vezes, cada uma com a sua resposta."
        ),
        leader = litanyText(litany.subList(lambStart, litany.size)),
        bead = medal,
        section = closing,
        optional = true
    )

    g.steps += GuideStep(
        name = lang.pick("Ruega por nosotros", "Pray for us", "Rogai por nós"),
        rubric = lang.pick(
            "Quien guía dice la primera línea y todos responden.",
            "The leader says the first line and everyone answers.",
            "Quem conduz diz a primeira linha e todos respondem."
        ),
        leader = prayForUs(lang).leader,
        response = prayForUs(lang).response,
        bead = medal,
        section = closing
    )
    g.steps += GuideStep(
        name = lang.pick("Oración de las letanías", "Prayer of the litany", "Oração da ladainha"),
        rubric = lang.pick(
            "Opcional. Si rezaste las letanías, concluyen con esta oración.",
            "Optional. If you prayed the litany, it ends with this prayer.",
            "Opcional. Se rezou a ladainha, ela termina com esta oração."
        ),
        leader = LitanyOfLoreto.closingPrayer(lang),
        bead = medal,
        section = closing,
        optional = true
    )
    g.steps += GuideStep(
        name = lang.pick("Oración final", "Closing prayer", "Oração final"),
        rubric = lang.pick(
            "La oración con que la Iglesia concluye el Rosario.",
            "The prayer with which the Church concludes the Rosary.",
            "A oração com que a Igreja conclui o Rosário."
        ),
        leader = rosaryCollect(lang).leader,
        response = rosaryCollect(lang).response,
        bead = medal,
        section = closing
    )
    g.steps += GuideStep(
        name = signName(lang),
        rubric = endSignRubric(lang),
        leader = signOfCross(lang).leader,
        bead = medal,
        section = closing
    )
    return g.build(decadeCount)
}

/**
 * The Chaplet of Divine Mercy as Saint Faustina recorded it, said on rosary beads.
 *
 * Rail: crucifix (Sign of the Cross and the optional opening prayers), a large
 * bead (Our Father), two small (Hail Mary, Creed); five decades of one large and
 * ten small; then the medal for the Holy God and the close.
 */
internal fun buildMercyGuide(
    creed: Said,
    opening: Said?,
    lang: AppLanguage
): PrayerGuide {
    val g = GuideBuilder()
    val decadeCount = 5

    g.section(
        0,
        openingTitle(lang),
        lang.pick(
            "Señal de la cruz, oraciones iniciales, Padre Nuestro, Ave María y Credo",
            "Sign of the Cross, opening prayers, Our Father, Hail Mary and Creed",
            "Sinal da cruz, orações iniciais, Pai-Nosso, Ave-Maria e Credo"
        )
    )
    val crucifix = g.bead(BeadKind.CRUCIFIX, 0)
    g.steps += GuideStep(
        name = signName(lang),
        rubric = signRubric(lang),
        leader = signOfCross(lang).leader,
        bead = crucifix,
        section = 0
    )
    if (opening != null) {
        g.steps += GuideStep(
            name = lang.pick("Oración inicial", "Opening prayer", "Oração inicial"),
            rubric = lang.pick(
                "Opcional, al comenzar: la oración de la hora de la misericordia.",
                "Optional, at the start: the prayer of the hour of mercy.",
                "Opcional, ao começar: a oração da hora da misericórdia."
            ),
            leader = opening.leader,
            bead = crucifix,
            section = 0,
            optional = true
        )
        repeat(3) { i ->
            g.steps += GuideStep(
                name = lang.pick("Oh Sangre y Agua", "O Blood and Water", "Ó Sangue e Água"),
                rubric = lang.pick(
                    "Opcional: repite esta invocación tres veces.",
                    "Optional: repeat this invocation three times.",
                    "Opcional: repita esta invocação três vezes."
                ),
                leader = opening.response,
                bead = crucifix,
                section = 0,
                repetition = i + 1,
                count = 3,
                optional = true
            )
        }
    }
    val firstLarge = g.bead(BeadKind.LARGE, 0)
    g.steps += GuideStep(
        name = ourFatherName(lang),
        rubric = ourFatherRubric(lang),
        leader = ourFather(lang).leader,
        response = ourFather(lang).response,
        bead = firstLarge,
        section = 0
    )
    g.steps += GuideStep(
        name = hailMaryName(lang),
        rubric = lang.pick(
            "En la primera cuenta pequeña, un Ave María.",
            "On the first small bead, one Hail Mary.",
            "Na primeira conta pequena, uma Ave-Maria."
        ),
        leader = hailMary(lang).leader,
        response = hailMary(lang).response,
        bead = g.bead(BeadKind.SMALL, 0),
        section = 0
    )
    g.steps += GuideStep(
        name = creedName(lang),
        rubric = lang.pick(
            "En la cuenta siguiente, el Credo de los Apóstoles.",
            "On the next bead, the Apostles' Creed.",
            "Na conta seguinte, o Credo dos Apóstolos."
        ),
        leader = creed.leader,
        response = creed.response,
        bead = g.bead(BeadKind.SMALL, 0),
        section = 0
    )

    for (section in 1..decadeCount) {
        g.section(
            section,
            decadeTitle(lang, section),
            lang.pick(
                "Padre Eterno y diez «Por su dolorosa Pasión»",
                "Eternal Father and ten “For the sake of His sorrowful Passion”",
                "Eterno Pai e dez «Pela Sua dolorosa Paixão»"
            )
        )
        g.steps += GuideStep(
            name = lang.pick("Padre Eterno", "Eternal Father", "Eterno Pai"),
            rubric = lang.pick(
                "En la cuenta grande, ofrece al Padre a su Hijo:",
                "On the large bead, offer the Son to the Father:",
                "Na conta grande, ofereça o Filho ao Pai:"
            ),
            leader = eternalFather(lang).leader,
            response = eternalFather(lang).response,
            bead = g.bead(BeadKind.LARGE, section),
            section = section
        )
        repeat(HailMarysPerDecade) { i ->
            g.steps += GuideStep(
                name = lang.pick("Por su dolorosa Pasión", "For His sorrowful Passion", "Pela Sua dolorosa Paixão"),
                rubric = lang.pick(
                    "En cada una de las diez cuentas pequeñas:",
                    "On each of the ten small beads:",
                    "Em cada uma das dez contas pequenas:"
                ),
                leader = sorrowfulPassion(lang).leader,
                response = sorrowfulPassion(lang).response,
                bead = g.bead(BeadKind.SMALL, section),
                section = section,
                repetition = i + 1,
                count = HailMarysPerDecade
            )
        }
    }

    val closing = decadeCount + 1
    g.section(
        closing,
        closingTitle(lang),
        lang.pick(
            "Santo Dios tres veces, oración final y señal de la cruz",
            "Holy God three times, closing prayer and Sign of the Cross",
            "Deus Santo três vezes, oração final e sinal da cruz"
        )
    )
    val medal = g.bead(BeadKind.MEDAL, closing)
    repeat(3) { i ->
        g.steps += GuideStep(
            name = lang.pick("Santo Dios", "Holy God", "Deus Santo"),
            rubric = lang.pick(
                "Terminadas las cinco décadas, en la medalla, tres veces:",
                "With the five decades finished, at the medal, three times:",
                "Terminadas as cinco dezenas, na medalha, três vezes:"
            ),
            leader = holyGod(lang).leader,
            response = holyGod(lang).response,
            bead = medal,
            section = closing,
            repetition = i + 1,
            count = 3
        )
    }
    g.steps += GuideStep(
        name = lang.pick("Oración final", "Closing prayer", "Oração final"),
        rubric = lang.pick(
            "Opcional: la oración de conclusión.",
            "Optional: the concluding prayer.",
            "Opcional: a oração de encerramento."
        ),
        leader = chapletClosing(lang).leader,
        bead = medal,
        section = closing,
        optional = true
    )
    g.steps += GuideStep(
        name = signName(lang),
        rubric = endSignRubric(lang),
        leader = signOfCross(lang).leader,
        bead = medal,
        section = closing
    )
    return g.build(decadeCount)
}

/** "Decade 3 of 5": the part of the devotion a step belongs to. */
internal fun PrayerGuide.whereLine(step: GuideStep, lang: AppLanguage): String = when {
    partLabels != null -> partLabels.getOrElse(step.section) { "" }
    step.section == 0 -> openingTitle(lang)
    step.section <= decadeCount -> lang.pick(
        "Década ${step.section} de $decadeCount",
        "Decade ${step.section} of $decadeCount",
        "Dezena ${step.section} de $decadeCount"
    )
    else -> closingTitle(lang)
}

/** "4 of 10" for a prayer said several times in a row, otherwise nothing. */
internal fun countLine(step: GuideStep, lang: AppLanguage): String? =
    if (step.count > 1) {
        lang.pick(
            "${step.repetition} de ${step.count}",
            "${step.repetition} of ${step.count}",
            "${step.repetition} de ${step.count}"
        )
    } else {
        null
    }

// ---------------------------------------------------------------------------
// Screen: "Now Praying"
// ---------------------------------------------------------------------------
//
// Artwork, progress, prayer and narration describe the same guide step.

private enum class RosarySheet { MYSTERIES, OPTIONS, MYSTERY, VARIABLES, INFO, READING, ART_CREDIT, BEADS }

/** The quiet "then …" line under the prayer text. */
/** Title row to text, and text to the "then" line. */
private val PrayerTitleGap = 8.dp
private val PrayerThenGap = 16.dp

private val MysteryArtNames = mapOf(
    RosaryMysteryType.JOYFUL to listOf("annunciation", "visitation", "nativity", "presentation", "finding"),
    RosaryMysteryType.SORROWFUL to listOf("agony", "scourging", "crowning", "carrying", "crucifixion"),
    RosaryMysteryType.GLORIOUS to listOf("resurrection", "ascension", "pentecost", "assumption", "coronation"),
    RosaryMysteryType.LUMINOUS to listOf("baptism", "cana", "proclamation", "transfiguration", "eucharist")
)

/** The bundled painting for one mystery (0-based [decade]). */
private fun mysteryArt(type: RosaryMysteryType, decade: Int): String {
    val set = type.name.lowercase()
    val names = MysteryArtNames.getValue(type)
    val n = decade.coerceIn(0, names.lastIndex)
    return "heroes/mysteries/${set}_${n + 1}_${names[n]}.jpg"
}

private const val MercyArt = "heroes/mysteries/divine_mercy.jpg"

/** Decoded width of the guide's painting thumbnail. */
private const val ArtThumbWidthPx = 240

/** Title, artist and date of a bundled painting, from its folder's manifest. */
private data class ArtCredit(val title: String, val artist: String, val year: String)

private object ArtCredits {
    private val cache = java.util.concurrent.ConcurrentHashMap<String, org.json.JSONObject>()
    fun of(context: android.content.Context, path: String): ArtCredit? {
        val dir = path.substringBeforeLast('/', "")
        val manifest = cache.getOrPut(dir) {
            runCatching {
                org.json.JSONObject(context.assets.open("$dir/manifest.json").bufferedReader().use { it.readText() })
            }.getOrElse { org.json.JSONObject() }
        }
        val entry = manifest.optJSONObject(path.substringAfterLast('/')) ?: return null
        val title = entry.optString("title")
        if (title.isBlank()) return null
        return ArtCredit(title, entry.optString("artist"), entry.optString("year"))
    }
}

private fun stepLabel(lang: AppLanguage, index: Int, total: Int) = lang.pick(
    "Paso ${index + 1} de $total",
    "Step ${index + 1} of $total",
    "Passo ${index + 1} de $total"
)

/**
 * The Holy Rosary and the Divine Mercy chaplet, guided one prayer at a time
 * from the first Sign of the Cross to the last, with the bead it is said on
 * centred on a reel of the whole rosary, and spoken recitation.
 *
 * Each devotion is a [PrayerGuide] built once: the stage, the rail, the
 * progress and the narration all read the same step.
 */
@Composable
fun RosaryScreen(
    repository: CatholicDataRepository,
    ttsManager: LiturgicalTtsManager,
    currentLanguage: AppLanguage,
    modifier: Modifier = Modifier,
    /** Tab opened on arrival (0 = Rosary, 1 = Divine Mercy Chaplet, 2 = the chaplet asked for or in progress). */
    initialTab: Int = 0,
    /** Leaves for Orar › Coronillas, where every chaplet is chosen. */
    onOpenChaplets: () -> Unit = {}
) {
    val insets = AppEdgeToEdge()
    AppHideTabBar(true)
    val design = LocalAppDesign.current
    val p = design.palette
    val lang = currentLanguage
    val view = LocalView.current
    val context = LocalContext.current
    val preferences = LocalPreferencesStore.current ?: remember(context) { UserPreferencesStore(context.applicationContext) }
    val largeFeedback by preferences.rosaryLargeBeadFeedback.collectAsState(initial = RosaryLargeBeadFeedback.Default)
    val scope = rememberCoroutineScope()
    val activity = remember(context) {
        generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }
            .filterIsInstance<androidx.activity.ComponentActivity>().firstOrNull()
    }
    val voiceHolder = remember(activity) {
        if (activity == null) RosaryNarrationHolder()
        else androidx.lifecycle.ViewModelProvider(activity)[RosaryNarrationHolder::class.java]
    }
    val audio = voiceHolder.bind(ttsManager)
    if (audio !== ttsManager) {
        val issue by audio.playbackIssue.collectAsState()
        issue?.let { com.example.ui.components.NarrationRecoverySheet(audio, it, lang) }
    }
    DisposableEffect(activity, audio) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) audio.refreshAvailability()
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }
    val todayMystery = remember { repository.getTodayRosaryMystery() }
    val chapletCatalog = remember { ChapletCatalog.default }
    // Orar can name the chaplet to open (the St Michael row); it is read once per entry.
    val requestedChaplet = remember { ChapletLaunch.take() }
    // Rotation uses Compose state; a fresh process restores the same devotion,
    // mystery, exact prayer step and guidance choice from durable storage.
    var session by rememberSaveable(key = "rosary_session", stateSaver = RosarySession.Saver) {
        val saved = RosarySessionStore.load(context)
        mutableStateOf((saved ?: RosarySession.opening(initialTab).copy(instructionsOn = true)).let {
            // Explicit entry cards choose a devotion, while both saved step
            // positions remain intact. The other guide must not override it.
            val restored = it.copy(devotion = Devotion.fromTab(initialTab))
            val picked = restored.copy(mysterySelection = MysterySelection.Picked(restored.mysterySet(todayMystery.type)))
            when {
                requestedChaplet != null && chapletCatalog.get(requestedChaplet) != null -> {
                    // The same rule as picking it from the catalogue: resume, unless it was finished.
                    val plan = ChapletPlan(chapletCatalog.get(requestedChaplet)!!)
                    picked.reduce(RosaryEvent.PickChaplet(requestedChaplet, plan.stepCount), plan, todayMystery.type)
                }
                // No chaplet asked for and none in progress: the Rosary, never an empty screen.
                picked.devotion == Devotion.OTHER && chapletCatalog.get(picked.chapletId) == null -> picked.copy(devotion = Devotion.ROSARY)
                else -> picked
            }
        })
    }
    var lastSavedSession by remember { mutableStateOf<RosarySession?>(null) }
    androidx.compose.runtime.SideEffect {
        if (lastSavedSession != session) {
            RosarySessionStore.save(context, session, todayMystery.type)
            lastSavedSession = session
        }
    }
    val selectedMysteryType = session.mysterySet(todayMystery.type)
    // Beginner guidance stays on from step to step once turned on.
    val instructionsOn = session.instructionsOn
    // A chaplet that needs a name or an intention asks for it before its first prayer.
    val asksOnEntry = remember {
        chapletCatalog.get(requestedChaplet)?.needsAnswers() == true && ChapletVariablesMemory.of(requestedChaplet!!) == null
    }
    var sheet by rememberSaveable(key = "rosary_sheet") {
        mutableStateOf<RosarySheet?>(
            if (asksOnEntry) RosarySheet.VARIABLES else null
        )
    }
    var pendingChaplet by rememberSaveable(key = "rosary_pending_chaplet") { mutableStateOf(requestedChaplet.takeIf { asksOnEntry }) }

    val voiceMode by audio.voiceMode.collectAsState()
    val currentlySpeaking by audio.currentlySpeaking.collectAsState()
    val engineReady by audio.isReady.collectAsState()

    val creedSource = remember { repository.vaticanPrayers.firstOrNull { it.id == "creed" } }
    val mercySource = remember { repository.divineMercySteps }
    val creed = creedSource?.let { it.leaderText.said(lang, it.responseText) }
        ?: mercySource.first { it.stepIndex == 2 }.let { it.leaderText.said(lang, it.responseText) }
    val opening = mercySource.firstOrNull { it.stepIndex == 1 }?.let { it.leaderText.said(lang, it.responseText) }

    val currentMystery = repository.getRosaryMystery(selectedMysteryType)
    val rosaryGuide = remember(selectedMysteryType, lang) { buildRosaryGuide(currentMystery, creed, lang) }
    val mercyGuide = remember(lang) { buildMercyGuide(creed, opening, lang) }
    // Any other chaplet: the same guide, built from its file, with the person's answers (memory only).
    val chaplet = if (session.devotion == Devotion.OTHER) chapletCatalog.get(session.chapletId) else null
    val chapletAnswers = chaplet?.let { ChapletVariablesMemory.of(it.id) } ?: ChapletVariables()
    val prayerSource = remember(repository) { ChapletPrayers.of(repository.vaticanPrayers) }
    val chapletGuide = remember(chaplet?.id, lang, chapletAnswers) {
        chaplet?.let { runCatching { buildChapletGuide(it, lang, prayerSource, chapletAnswers) }.getOrNull() }
    }
    val spec = when {
        chaplet != null && chapletGuide != null -> remember(chaplet.id) { DevotionSpec.other(chaplet, ring = !chapletGuide.plan.rosaryShaped) }
        session.devotion == Devotion.MERCY -> DevotionSpec.Mercy
        else -> DevotionSpec.Rosary
    }
    val beadStyle = remember(chapletGuide, spec.devotion) {
        chapletGuide?.takeIf { spec.isOther }?.let { g ->
            BeadStyle(g.guide.beads.map { b -> b.color?.let { Color(it) } }, g.guide.beads.indices.filter { g.guide.beads[it].dimmed }.toSet())
        } ?: BeadStyle.Plain
    }

    val isRosary = spec.isRosary
    val guide = when (spec.devotion) { Devotion.ROSARY -> rosaryGuide; Devotion.MERCY -> mercyGuide; Devotion.OTHER -> chapletGuide?.guide ?: mercyGuide }
    val index = session.stepIn(spec.devotion).coerceIn(0, guide.steps.lastIndex)
    val step = guide.steps[index]
    // What the string is made of, for the page, the map and candlelight. The simple one is drawn, but not by candlelight.
    // Until it is read, the strand's place is kept empty, so another rosary is never seen for a moment.
    val storedLook by remember(preferences) { preferences.rosaryLook.map { it.orEmpty() } }.collectAsState(initial = null)
    val lookKnown = storedLook != null
    val look = remember(storedLook) { RosaryLook.fromStored(storedLook) }
    val pieces = remember(guide, beadStyle, look) { rosaryPieces(guide.beads.map { it.kind }, guide.beads.indices.map { beadStyle.color(it) }, look) }
    // The Divine Mercy chaplet opens with the promise of the Hour of Mercy, under its first step.
    val showsMercyPromise = spec.devotion == Devotion.MERCY && index == 0
    val section = guide.sections.lastOrNull { it.index == step.section } ?: guide.sections.first()
    val selectedTab = spec.devotion.tab
    val contentKey = if (spec.isOther) chaplet?.id ?: "other" else selectedMysteryType.toString()
    val devotionKey = "$selectedTab/$contentKey"

    var lastFeedbackDevotion by rememberSaveable { mutableStateOf<String?>(null) }
    var lastFeedbackBead by rememberSaveable { mutableIntStateOf(-1) }
    var lastFeedbackStep by rememberSaveable { mutableIntStateOf(-1) }
    val choosingChaplet = sheet == RosarySheet.VARIABLES
    fun playBeadFeedback(large: Boolean, beadIndex: Int = step.bead) {
        if (step.touch == StepTouch.ONE_LONG) return RosaryBeadHaptics.play(view, true, 1, RosaryLargeBeadFeedback.LONG)
        val group = if (large && spec.isOther) {
            guide.beads.take(beadIndex + 1).count { it.kind == BeadKind.LARGE && !it.dimmed }
        } else step.section
        RosaryBeadHaptics.play(view, large, group, largeFeedback)
    }
    LaunchedEffect(devotionKey, index, step.bead, choosingChaplet) {
        if (choosingChaplet) return@LaunchedEffect
        // Several prayers share the opening cross, a large bead or the final medal.
        // Acknowledge every step, but count the mystery only on entering a large bead.
        val kind = guide.beads.getOrNull(step.bead)?.kind
        val feedback = if (lastFeedbackDevotion == devotionKey) {
            RosaryBeadHaptics.feedbackFor(lastFeedbackStep, lastFeedbackBead, index, step.bead, kind)
        } else if (index == 0) kind == BeadKind.LARGE else null
        lastFeedbackDevotion = devotionKey
        lastFeedbackBead = step.bead
        lastFeedbackStep = index
        if (feedback != null) playBeadFeedback(feedback || step.touch == StepTouch.MYSTERY)
    }

    fun narrate(s: GuideStep) {
        audio.setLanguage(lang)
        // «Santo Rosario · Misterios gozosos» / «Coronilla · Inicio», as the notification title.
        val title = spec.notificationName(lang) + " · " + section.title
        // Only called for the step on screen while praying aloud ([narrateCurrent]): the next step's
        // words go with it, so its voice can be made while this one is heard. A hint only: the next
        // step is spoken when the person goes to it, as before.
        audio.speakStep(s, guide.steps.getOrNull(index + 1), lang, title, speaking = voiceHolder.controller.isSpeaking)
    }

    // Pray-aloud mode: an explicit state machine (see RosaryNarration.kt).
    // It stays on from the play press to the pause press, so every step change
    // speaks; leaving the screen ends it and stops the voice.
    val narrateCurrent by rememberUpdatedState({ narrate(step) })
    val narration = voiceHolder.controller
    androidx.compose.runtime.SideEffect {
        voiceHolder.connect(object : NarrationSink {
            override fun speak(target: NarrationTarget) = narrateCurrent()
            override fun stop() = audio.stop()
        })
    }
    val narrationTarget = NarrationTarget(
        devotion = spec.devotion,
        mysterySet = selectedMysteryType.takeIf { isRosary },
        step = index,
        lang = lang,
        voice = voiceMode,
        chapletId = chaplet?.id
    )
    LaunchedEffect(lang) { audio.setLanguage(lang) }
    LaunchedEffect(narrationTarget) { narration.dispatch(NarrationEvent.TargetChanged(narrationTarget)) }
    LaunchedEffect(engineReady) { voiceHolder.engineReady(engineReady) }
    DisposableEffect(voiceHolder, activity) {
        onDispose { voiceHolder.detach(activity?.isChangingConfigurations == true) }
    }

    fun toggleNarration() {
        if (narration.isSpeaking || audio.requestPlayback()) {
            narration.dispatch(NarrationEvent.Toggle(narrationTarget))
        }
    }

    fun dispatch(event: RosaryEvent) {
        session = session.reduce(event, guide, todayMystery.type)
    }

    fun go(target: Int) = dispatch(RosaryEvent.GoTo(target))

    val previousLabel = lang.pick("Anterior", "Previous", "Anterior")
    val nextLabel = lang.pick("Siguiente", "Next", "Seguinte")
    val where = guide.whereLine(step, lang)
    val count = countLine(step, lang)
    val stepText = stepLabel(lang, index, guide.steps.size)

    // The painting for this part of the devotion.
    val artCandidate = when {
        isRosary -> mysteryArt(selectedMysteryType, (step.section - 1).coerceIn(0, guide.decadeCount - 1))
        chaplet != null -> chaplet.imagePath
        else -> MercyArt
    }
    val artPath = rememberFirstAsset(artCandidate, if (isRosary) "heroes/lumen/rosary.jpg" else "heroes/divine_mercy.jpg", "heroes/mary_statue.jpg")
    // The next mystery's painting, prepared quietly once this one is on screen (the voice goes first).
    val nextArtDecade = if (isRosary) (step.section - 1).coerceIn(0, guide.decadeCount - 1) + 1 else -1
    PrepareNextAssetBitmap(artPath, if (nextArtDecade in 1 until guide.decadeCount) mysteryArt(selectedMysteryType, nextArtDecade) else null, ArtThumbWidthPx)
    // A decade's label is the mystery (title and fruit); the opening, the
    // closing and every part of the chaplet are named by the part itself.
    val labelInDecade = isRosary && step.section in 1..guide.decadeCount
    val decadeFruit = if (labelInDecade) currentMystery.decades.getOrNull(step.section - 1)?.fruitOfMystery?.get(lang)?.let { sentenceCaseFruit(it, lang) } else null

    // The next different prayer, so the end of a run of Hail Marys is never a surprise.
    val upNextName = guide.steps.drop(index + 1).firstOrNull { it.name != step.name }?.name
    val upNext = upNextName?.let { lang.pick("Después", "Then", "Depois") + " · " + it }

    val stepsOnBead = remember(guide, step.bead) { guide.steps.indices.filter { guide.steps[it].bead == step.bead } }

    val prayerKey = "$devotionKey/$index"
    val contentScroll = rememberScrollState()
    fun restart() {
        if (narration.isSpeaking) narration.dispatch(NarrationEvent.ScreenLeft)
        go(0)
    }
    val readingAnchor = rememberSaveable(prayerKey, key = "rosary_text_anchor", saver = RosaryTextAnchor.Saver) { RosaryTextAnchor() }
    var prayerStartPx by remember { mutableStateOf(0) }
    var previousContent by remember { mutableStateOf<String?>(null) }
    val landscape = appWindowClass() == AppWindowClass.LandscapePhone
    // Catholic1 landscape phone (Propuesta B): a 40 dp vertical bead strip beside the prayer card; the horizontal reel is not drawn.
    val c1l = landscape && design.isCatholic1
    val compactBarPx = with(LocalDensity.current) { (statusBarHeight() + 52.dp + 8.dp).roundToPx() }
    LaunchedEffect(prayerKey) {
        if (index == 0 || landscape || previousContent != devotionKey) {
            contentScroll.scrollTo(0)
        } else if (prayerStartPx > 0 && contentScroll.value > (prayerStartPx - compactBarPx).coerceAtLeast(0)) {
            // Stay in the reader if the previous prayer needed the scarce vertical space.
            contentScroll.scrollTo((prayerStartPx - compactBarPx).coerceIn(0, contentScroll.maxValue))
        }
        previousContent = devotionKey
    }
    BindRosaryTextAnchor(readingAnchor, contentScroll)

    val title = if (labelInDecade) section.subtitle else spec.notificationName(lang)
    val subtitle = when {
        labelInDecade -> decadeFruit
        chaplet != null -> listOfNotNull(where, chapletAnswers.intention.trim().takeIf { it.isNotEmpty() })
            .filter(String::isNotBlank).joinToString(" · ").takeIf(String::isNotEmpty)
        else -> where
    }
    val artworkCredit = remember(artPath, context, chaplet?.id, lang) {
        if (chaplet != null) chapletCreditLine(chaplet, lang)
        else artPath?.let { ArtCredits.of(context, it) }?.let { credit ->
            listOf(credit.title, credit.artist, credit.year).filter(String::isNotBlank).joinToString(" · ")
        }
    }
    val onDetails: (() -> Unit)? = when {
        chaplet != null -> ({ sheet = RosarySheet.INFO })
        labelInDecade -> ({ sheet = RosarySheet.MYSTERY })
        artworkCredit != null -> ({ sheet = RosarySheet.ART_CREDIT })
        else -> null
    }
    val onPickMysteries: (() -> Unit)? = if (isRosary) ({ sheet = RosarySheet.MYSTERIES }) else null
    val artwork: @Composable () -> Unit = {
        if (artPath != null) Box(Modifier.size(if (landscape) 58.dp else 80.dp).testTag(spec.heroPhotoTag)) {
            val actionTag = when {
                labelInDecade -> "rosary_view_mystery"
                chaplet != null -> "chaplet_info_button"
                else -> "rosary_art_credits"
            }
            Box(Modifier.fillMaxSize()
                .then(if (onDetails != null) Modifier.lumenPress(onDetails, shape = RoundedCornerShape(12.dp)) else Modifier)
                .testTag(actionTag).semantics {
                    contentDescription = when {
                        labelInDecade -> lang.pick("Ver el misterio", "About this mystery", "Ver o mistério")
                        chaplet != null -> lang.pick("Sobre esta coronilla", "About this chaplet", "Sobre este terço")
                        else -> lang.pick("Créditos de la imagen", "Image credits", "Créditos da imagem")
                    }
                }) {
                ArtThumb(artPath, Modifier.fillMaxSize()
                    .then(if (labelInDecade) Modifier.testTag("mystery_hero_photo") else Modifier),
                    topPortrait = true)
                if (onDetails != null && !c1l) Box(Modifier.align(Alignment.BottomEnd).padding(4.dp)
                    .size(20.dp).background(p.canvasTop, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.ChevronRight, null, tint = p.textPrimary, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
    val reelAndCount: @Composable () -> Unit = {
        if (guide.beads.isNotEmpty() && !c1l) BeadReel(
            beads = guide.beads.map { it.kind }, activeBead = step.bead,
            onSelectBead = { bead ->
                val target = guide.stepForBead(bead, index)
                if (target != null) go(target)
                else if (bead == step.bead) playBeadFeedback(guide.beads[bead].kind == BeadKind.LARGE)
            },
            subStepCount = stepsOnBead.size, subStepIndex = stepsOnBead.indexOf(index).coerceAtLeast(0),
            style = beadStyle, flat = true, height = if (look.drawn) 48.dp else 62.dp, gestureHaptics = false,
            pieces = pieces.takeUnless { look.drawn },
            modifier = Modifier.graphicsLayer { alpha = if (lookKnown) 1f else 0f }.testTag(spec.reelTag).semantics {
                contentDescription = listOfNotNull(where, step.name, count).joinToString(", ")
                stateDescription = stepText
                customActions = listOf(
                    CustomAccessibilityAction(previousLabel) { if (index > 0) { go(index - 1); true } else false },
                    CustomAccessibilityAction(nextLabel) { if (index < guide.steps.lastIndex) { go(index + 1); true } else false }
                )
            }
        )
        Row(
            Modifier.fillMaxWidth().padding(horizontal = if (c1l) 0.dp else design.spacing.gutter)
                .heightIn(min = 24.dp).testTag("page_dots").semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo((index + 1).toFloat(), 1f..guide.steps.size.toFloat())
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val style = LocalAppTextStyles.current.footnote
            Text(stepText, style = style, color = p.textSecondary, modifier = Modifier.testTag(spec.stepCounterTag))
            if (labelInDecade && !landscape) Text(where, style = style, color = p.textSecondary)
        }
    }
    // «Preparando voz…» only after 250 ms of waiting for a voice (never during the chime or the breath).
    val preparingVoice = com.example.ui.components.rememberVoicePreparing(audio, narration.isSpeaking)
    val transport: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().background(p.canvas).testTag("prayer_transport")
            .padding(bottom = if (landscape) 0.dp else insets.calculateBottomPadding() + 2.dp)) {
            // Catholic1 landscape: the rule runs under the prayer card only, not under the bead strip.
            if (c1l) Box(Modifier.padding(start = 12.dp, end = 48.dp)) { AppDivider() } else AppDivider()
            CatholicRosaryTransport(
                lang, spec, narration.isSpeaking, index > 0, index < guide.steps.lastIndex,
                preparing = preparingVoice,
                onPrevious = { go(index - 1) }, onNext = { go(index + 1) },
                onRestart = { restart() },
                onAudio = { view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); toggleNarration() },
                onOptions = { sheet = RosarySheet.OPTIONS },
                nextHeight = if (c1l) 56.dp else 48.dp
            )
        }
    }
    AppInlineTitle(spec.notificationName(lang))
    // Catholic1 landscape: the spine rail carries the back control, so the in-content circle is not drawn.
    val panelBack = if (landscape && !design.isCatholic1) rememberPanelBack() else null
    AppSupportingPaneLayout(
        modifier = modifier.testTag("rosary_screen"),
        supportingSide = AppPaneSide.Start,
        supportingWidth = if (landscape && design.isCatholic1) AppPaneWidth(0.26f, 232.dp, 232.dp) else AppPaneWidth(0.32f, 256.dp, 340.dp),
        // Five 48dp touch targets, four gaps and the horizontal padding.
        minimumMainWidth = 272.dp,
        supporting = {
            if (landscape) LandscapeRosaryContext(
                lang, title, subtitle, spec,
                selectedMysteryType.displayName.get(lang).takeIf { isRosary },
                panelBack, artwork, onPickMysteries, reelAndCount,
                decades = if (labelInDecade) step.section to guide.decadeCount else null,
                meditation = run {
                    // The decade's meditation stays in view for every prayer of the decade, not only on the announcement.
                    val source = if (labelInDecade) guide.steps.firstOrNull { it.section == step.section && (it.meditation != null || it.mysteryReflection != null) } ?: step else step
                    if (source.meditation != null || source.mysteryReflection != null) ({ LandscapeMeditation(source, lang) }) else null
                }
            )
        }
    ) {
        Column(Modifier.fillMaxSize()) {
            if (landscape) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        LandscapeRosaryPrayer(step, prayerKey, lang, count, currentlySpeaking,
                            { dispatch(RosaryEvent.SkipOptional) }, contentScroll, readingAnchor, instructionsOn,
                            artPath = artPath,
                            footer = if (showsMercyPromise) ({ MercyHourPromise(lang, Modifier.padding(top = 24.dp, end = 12.dp)) }) else null)
                    }
                    if (c1l && guide.beads.isNotEmpty()) {
                        // The current decade's beads, top to bottom (opening and closing: their own beads).
                        val stripBeads = remember(guide, step.section) {
                            guide.steps.filter { it.section == step.section }.map { it.bead }.distinct().sorted()
                        }
                        val at = stripBeads.indexOf(step.bead).coerceAtLeast(0)
                        // The strand starts at the card's top edge: the reel centres the bead in hand, so the box is
                        // shifted up (and made taller) until the first beads sit at the top, then it centres as usual.
                        BoxWithConstraints(Modifier.width(40.dp).fillMaxHeight().clipToBounds()
                            .padding(top = appSafeInsets().top + 4.dp, bottom = 16.dp, end = 8.dp)) {
                            val avail = maxHeight
                            // The whole decade (diamond + ten) is drawn from the top, spacing scaled to the height; only a long run scrolls.
                            val fitPitch = minOf(24.dp, avail / stripBeads.size.coerceAtLeast(1))
                            val fitAll = fitPitch >= 16.dp
                            val hand = minOf(avail / 2, 16.dp + 24.dp * at)
                            val reelHeight = if (fitAll) fitPitch * stripBeads.size + 8.dp else (avail - hand) * 2
                            Box(Modifier.requiredHeight(reelHeight).offset(y = if (fitAll) 0.dp else hand * 2 - avail)) {
                            BeadReel(
                                beads = stripBeads.map { guide.beads[it].kind }, activeBead = at,
                                onSelectBead = { local ->
                                    val bead = stripBeads[local]
                                    val target = guide.stepForBead(bead, index)
                                    if (target != null) go(target)
                                    else if (bead == step.bead) playBeadFeedback(guide.beads[bead].kind == BeadKind.LARGE)
                                },
                                // No sub-step pips: they read as stray dots; the step count says where the prayer is.
                                subStepCount = 1, subStepIndex = 0,
                                style = BeadStyle(stripBeads.map { beadStyle.color(it) },
                                    stripBeads.indices.filter { stripBeads[it] in beadStyle.dimmed }.toSet()),
                                orientation = androidx.compose.foundation.gestures.Orientation.Vertical,
                                flat = true, gestureHaptics = false,
                                pitch = if (fitAll) fitPitch else 24.dp, fitAll = fitAll,
                                pieces = if (look.drawn) null else remember(pieces, stripBeads) { stripBeads.map { pieces[it] } },
                                modifier = Modifier.graphicsLayer { alpha = if (lookKnown) 1f else 0f }.testTag(spec.reelTag).semantics {
                                    contentDescription = lang.pick("Cuentas de esta década", "This decade's beads", "Contas desta dezena") +
                                        ": " + lang.pick("cuenta ${at + 1} de ${stripBeads.size}", "bead ${at + 1} of ${stripBeads.size}", "conta ${at + 1} de ${stripBeads.size}") +
                                        listOfNotNull(where, step.name, count).joinToString(", ", prefix = ", ")
                                    stateDescription = stepText
                                    customActions = listOf(
                                        CustomAccessibilityAction(previousLabel) { if (index > 0) { go(index - 1); true } else false },
                                        CustomAccessibilityAction(nextLabel) { if (index < guide.steps.lastIndex) { go(index + 1); true } else false }
                                    )
                                }
                            )
                            }
                        }
                    }
                }
            } else {
                Box(Modifier.weight(1f).fillMaxWidth().testTag("prayer_reading_viewport")
                    .onGloballyPositioned { readingAnchor.viewport = it.boundsInRoot() }) {
                    Column(Modifier.fillMaxSize().verticalScroll(contentScroll)
                        .testTag("prayer_content_scroll").padding(bottom = 14.dp)) {
                        AppDetailHeader(
                            title = title, eyebrow = selectedMysteryType.displayName.get(lang).takeIf { isRosary },
                            meta = subtitle, titleTag = spec.heroTitleTag,
                            eyebrowAction = onPickMysteries,
                            eyebrowTag = if (isRosary) "rosary_mystery_picker" else null,
                            eyebrowActionLabel = lang.pick("Cambiar misterios", "Change mysteries", "Mudar mistérios"),
                            titleLeading = artwork
                        )
                        reelAndCount()
                        Box(Modifier.fillMaxWidth().padding(horizontal = design.spacing.gutter)
                            .padding(top = 8.dp).onGloballyPositioned {
                                prayerStartPx = (contentScroll.value + it.positionInRoot().y - readingAnchor.viewport.top)
                                    .roundToInt().coerceAtLeast(0)
                            }) {
                            PrayerArea(step, prayerKey, lang, currentlySpeaking, instructionsOn, upNext, count,
                                true, { dispatch(RosaryEvent.SkipOptional) }, readingAnchor, catholicPortrait = true,
                                beforeUpNext = if (showsMercyPromise) ({ MercyHourPromise(lang, Modifier.padding(top = 24.dp)) }) else null)
                        }
                    }
                    RosaryScrollHint(contentScroll.canScrollForward, 16.dp, "prayer_scroll_hint")
                }
            }
            transport()
        }
    }

    val candle = rememberCandlelight()
    // Where the person was when they went back to the start by candlelight, until they go on.
    var restartedFrom by rememberSaveable(devotionKey) { mutableStateOf<Int?>(null) }
    LaunchedEffect(index) { if (index > 0) restartedFrom = null }
    // The whole string goes by over the flame; what is not prayed in this devotion is left out.
    val string = remember(guide) { guide.steps.map { it.bead }.distinct().sorted() }
    // Candlelight is drawn in another composition: what changes within a step reaches its parts only as state.
    val guidedNow by rememberUpdatedState(instructionsOn)
    CandlelightPrayer(candle, lang, CandlelightPage(
        key = prayerKey,
        artAsset = artPath,
        place = where.takeIf(String::isNotBlank) ?: spec.notificationName(lang),
        // The mystery stays in view through its decade; elsewhere, the devotion's own name.
        kicker = if (labelInDecade) section.subtitle else spec.notificationName(lang).takeIf { where.isNotBlank() },
        title = step.name,
        count = count,
        parts = listOfNotNull(
            CandlePart("prayer") {
                CandlePrayerStep(step, lang, currentlySpeaking, guidedNow)
            },
            if (showsMercyPromise) CandlePart("promise") { MercyHourPromise(lang, Modifier.padding(top = 12.dp)) } else null
        ),
        beads = CandleBeads(
            string.indexOf(step.bead).coerceAtLeast(0),
            remember(string, pieces) { string.mapNotNull { pieces.getOrNull(it) } }
        ),
        onPrevious = if (index > 0) ({ go(index - 1) }) else null,
        onNext = if (index < guide.steps.lastIndex) ({ go(index + 1) }) else null,
        onRestart = { restartedFrom = index; restart() },
        onUndoRestart = restartedFrom?.takeIf { index == 0 }?.let { from -> { go(from) } },
        listening = narration.isSpeaking,
        preparing = preparingVoice,
        onListen = { toggleNarration() },
        onText = { sheet = RosarySheet.READING },
        onOptions = { sheet = RosarySheet.OPTIONS }
    ))

    if (sheet != null) CandlelightTheme(candle) { when (sheet) {
        RosarySheet.MYSTERIES -> MysteriesSheet(
            lang = lang,
            selected = selectedMysteryType,
            today = todayMystery.type,
            onSelect = { mType ->
                dispatch(RosaryEvent.PickMysterySet(mType))
                sheet = null
            },
            onDismiss = { sheet = null }
        )
        RosarySheet.OPTIONS -> OptionsSheet(
            lang = lang,
            spec = spec,
            beadStyle = beadStyle,
            chaplet = chaplet,
            onAnswers = if (chaplet?.needsAnswers() == true) ({ pendingChaplet = chaplet.id; sheet = RosarySheet.VARIABLES }) else null,
            guide = guide,
            step = step,
            voiceMode = voiceMode,
            onVoiceMode = { audio.setVoiceMode(it) },
            largeFeedback = largeFeedback,
            onLargeFeedback = { mode -> scope.launch { preferences.setRosaryLargeBeadFeedback(mode) } },
            instructionsOn = instructionsOn,
            onToggleInstructions = { dispatch(RosaryEvent.ToggleInstructions) },
            onReading = { sheet = RosarySheet.READING },
            look = look, pieces = pieces,
            onBeads = { sheet = RosarySheet.BEADS },
            onCandlelight = if (candle.open) null else ({ sheet = null; candle.enter() }),
            onOpenCatalogue = { sheet = null; onOpenChaplets() },
            onGo = { target ->
                if (target == index) playBeadFeedback(guide.beads.getOrNull(step.bead)?.kind == BeadKind.LARGE)
                else go(target)
                sheet = null
            },
            onDismiss = { sheet = null }
        )
        RosarySheet.MYSTERY -> {
            val decade = currentMystery.decades.getOrNull(step.section - 1)
            if (decade == null || !isRosary) {
                sheet = null
            } else {
                MysterySheet(
                    lang = lang,
                    type = selectedMysteryType,
                    position = step.section - 1,
                    title = decade.title.get(lang),
                    scriptureRef = decade.scriptureRef,
                    meditation = decade.meditation.get(lang),
                    fruit = sentenceCaseFruit(decade.fruitOfMystery.get(lang), lang),
                    artPath = artPath,
                    onDismiss = { sheet = null }
                )
            }
        }
        RosarySheet.VARIABLES -> {
            val asking = chapletCatalog.get(pendingChaplet)
            if (asking == null) sheet = null
            else ChapletVariablesSheet(
                lang = lang,
                chaplet = asking,
                initial = ChapletVariablesMemory.of(asking.id) ?: ChapletVariables(),
                onConfirm = { answers ->
                    ChapletVariablesMemory.put(asking.id, answers)
                    dispatch(RosaryEvent.PickChaplet(asking.id, ChapletPlan(asking).stepCount))
                    pendingChaplet = null
                    sheet = null
                },
                onDismiss = { pendingChaplet = null; sheet = null }
            )
        }
        RosarySheet.INFO -> if (chaplet == null) sheet = null else ChapletInfoSheet(
            lang = lang,
            chaplet = chaplet,
            hasAnswers = chaplet.needsAnswers(),
            onChangeAnswers = { pendingChaplet = chaplet.id; sheet = RosarySheet.VARIABLES },
            onDismiss = { sheet = null }
        )
        RosarySheet.READING -> PrayerReadingSheet(lang) { sheet = null }
        RosarySheet.BEADS -> RosaryLookSheet(lang, look, { chosen -> scope.launch { preferences.setRosaryLook(chosen.stored) } }) { sheet = null }
        RosarySheet.ART_CREDIT -> AppSheet(
            onDismiss = { sheet = null }, title = lang.pick("Créditos de la imagen", "Image credits", "Créditos da imagem")
        ) {
            artworkCredit?.let {
                Text(it, style = LocalAppTextStyles.current.reading, color = p.textPrimary,
                    modifier = Modifier.padding(horizontal = design.spacing.gutter).testTag("rosary_image_credit"))
            }
        }
        null -> Unit
    } }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CandlePrayerStep(step: GuideStep, lang: AppLanguage, spokenNow: String?, instructionsOn: Boolean) {
    val responseView = remember { BringIntoViewRequester() }
    val answering = spokenNow != null && step.response.isNotBlank() && spokenNow == step.response
    LaunchedEffect(answering) { if (answering) responseView.bringIntoView() }
    PrayerBody(step, lang, spokenNow, instructionsOn, Modifier.bringIntoViewRequester(responseView), catholicPortrait = true)
}

/** Save a text block and a fraction of it, never the old orientation's pixel offset. */
private class RosaryTextAnchor(block: String? = null, fraction: Float = 0f) {
    var block: String? by mutableStateOf(block)
    var fraction by androidx.compose.runtime.mutableFloatStateOf(fraction)
    val blocks = androidx.compose.runtime.mutableStateMapOf<String, androidx.compose.ui.geometry.Rect>()
    var viewport by mutableStateOf(androidx.compose.ui.geometry.Rect.Zero)
    fun textModifier(key: String) = Modifier.onGloballyPositioned {
        val position = it.positionInRoot()
        blocks[key] = androidx.compose.ui.geometry.Rect(position.x, position.y, position.x + it.size.width, position.y + it.size.height)
    }
    companion object {
        val Saver = androidx.compose.runtime.saveable.listSaver<RosaryTextAnchor, Any>(
            save = { listOf(it.block.orEmpty(), it.fraction) },
            restore = { RosaryTextAnchor((it[0] as String).ifEmpty { null }, it[1] as Float) })
    }
}

@Composable
private fun BindRosaryTextAnchor(anchor: RosaryTextAnchor, scroll: androidx.compose.foundation.ScrollState) {
    val window = appWindowSize()
    val scale = LocalDensity.current.fontScale
    val style = LocalAppTextStyles.current.reading
    LaunchedEffect(anchor, scroll, window, scale, style) {
        val restoreKey = anchor.block
        val restoreFraction = anchor.fraction
        // Wait for the newly composed text to be measured in its new column.
        val geometry = androidx.compose.runtime.snapshotFlow {
            val viewport = anchor.viewport
            val block = anchor.blocks[restoreKey ?: "leader"]
            if (viewport.height > 0 && block != null && block.height > 0) viewport to block else null
        }.first { it != null }!!
        if (restoreKey != null) {
            val desired = scroll.value + geometry.second.top - geometry.first.top + geometry.second.height * restoreFraction
            scroll.scrollTo(desired.roundToInt().coerceIn(0, scroll.maxValue))
        }
        // A shorter orientation can show the whole prayer and clamp scrolling.
        // Keep its logical anchor until the person actually scrolls again.
        var lastScroll = scroll.value
        var scrolled = false
        androidx.compose.runtime.snapshotFlow { Triple(scroll.value, anchor.viewport, anchor.blocks.toMap()) }.collect { (value, viewport, blocks) ->
            if (value != lastScroll) { scrolled = true; lastScroll = value }
            if (!scrolled) return@collect
            val first = blocks.entries.sortedBy { it.value.top }.firstOrNull { it.value.bottom > viewport.top + 1f }
            if (first != null && viewport.top >= first.value.top) {
                anchor.block = first.key
                anchor.fraction = ((viewport.top - first.value.top) / first.value.height.coerceAtLeast(1f)).coerceIn(0f, 1f)
            } else {
                anchor.block = null; anchor.fraction = 0f
            }
        }
    }
}

// L1: one supporting-pane wrapper owns the split; these are its slot contents.
@Composable
private fun LandscapeRosaryContext(
    lang: AppLanguage, title: String, subtitle: String?, spec: DevotionSpec, mysterySet: String?,
    back: Pair<String, () -> Unit>?, artwork: @Composable () -> Unit,
    onPickMysteries: (() -> Unit)?, reelAndCount: @Composable () -> Unit,
    decades: Pair<Int, Int>? = null,
    meditation: (@Composable () -> Unit)? = null
) {
    val safe = appSafeInsets()
    val direction = LocalLayoutDirection.current
    val gestureStart = with(LocalDensity.current) {
        WindowInsets.systemGestures.getLeft(this, direction).toDp()
    }
    val start = (gestureStart - safe.start).coerceAtLeast(0.dp) + 8.dp
    val styles = LocalAppTextStyles.current
    val p = LocalAppDesign.current.palette
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize().padding(top = safe.top + if (back == null) 10.dp else 0.dp).testTag("rosary_landscape_context")) {
        if (back != null) AppGlassIconButton(
            Icons.Rounded.ArrowBack, back.first, back.second, modifier = Modifier.padding(start = 8.dp).size(44.dp),
            tag = "nav_back"
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            // The scroll chevron owns a 20 dp row under the text (when a meditation scrolls), so it never touches the words.
            Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize().padding(start = start, end = 8.dp)
                .rosaryScrollFade(scroll.canScrollForward, 16.dp)
                .verticalScroll(scroll).testTag("rosary_context_scroll")) {
                // The thumbnail on its own row, top-aligned; the title then has the full 232 dp.
                Box(Modifier.padding(bottom = 8.dp)) { artwork() }
                Text(title, style = styles.title3, color = p.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().testTag(spec.heroTitleTag).semantics { heading() })
                subtitle?.let { Text(it, style = styles.footnote, color = p.textSecondary,
                    modifier = Modifier.padding(top = 3.dp, bottom = 8.dp)) }
                if (decades != null) {
                    val (now, total) = decades
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp).testTag("rosary_decades_progress").semantics(mergeDescendants = true) {
                        contentDescription = lang.pick("Década $now de $total", "Decade $now of $total", "Dezena $now de $total")
                    }, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (i in 1..total) Box(Modifier.weight(1f).height(4.dp).clip(CircleShape)
                            .background(if (i <= now) p.accent else p.hairline))
                    }
                }
                if (mysterySet != null && onPickMysteries != null) {
                    LandscapePrayerPill(mysterySet, "rosary_mystery_picker", onPickMysteries,
                        modifier = Modifier.semantics {
                            contentDescription = lang.pick("Cambiar misterios", "Change mysteries", "Mudar mistérios") + " · " + mysterySet
                        })
                }
                reelAndCount()
                if (meditation != null) Box(Modifier.padding(start = 0.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)) { meditation() }
            }
            }
            if (meditation != null) Spacer(Modifier.height(20.dp))
            }
            RosaryScrollHint(scroll.canScrollForward, 16.dp, "rosary_context_hint")
        }
    }
}

@Composable
private fun LandscapePrayerPill(text: String, tag: String, action: () -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier,
                                switchState: Boolean? = null) {
    val design = LocalAppDesign.current
    val shape = if (design.isSanctuary) RoundedCornerShape(8.dp) else CircleShape
    val on = switchState == true
    Box(modifier.heightIn(min = 44.dp)
        .lumenPress(action, enabled = enabled, shape = shape, role = if (switchState != null) Role.Switch else Role.Button)
        .semantics {
            contentDescription = text
            if (switchState != null) toggleableState = androidx.compose.ui.state.ToggleableState(on)
        }.testTag(tag)
        .then(if (on) Modifier.background(design.palette.accent.copy(alpha = .14f), shape)
            .border(1.dp, design.palette.accent.copy(alpha = .55f), shape) else Modifier.lumenGlass(shape))
        .padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
        // An active toggle is tinted with the accent, so «Siguiente» stays the one solid action (T-048 follow-up 4).
        Text(text, style = LocalAppTextStyles.current.caption,
            color = if (enabled) design.palette.textPrimary else design.palette.inkQuiet)
    }
}

/** Fades the bottom edge of scrolling content out by masking it (no painted rectangle). */
private fun Modifier.rosaryScrollFade(canScroll: Boolean, fade: Dp): Modifier = this
    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        if (canScroll && size.height > 0f) {
            val f = (fade.toPx() / size.height).coerceIn(0f, 1f)
            drawRect(Brush.verticalGradient(0f to Color.Black, (1f - f) to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
        }
    }

@Composable
private fun RosaryScrollHint(visible: Boolean, height: Dp, tag: String, label: String = "", onClick: (() -> Unit)? = null) {
    if (visible) {
        val p = LocalAppDesign.current.palette
        if (onClick == null) Box(Modifier.fillMaxSize().testTag(tag).clearAndSetSemantics {}, contentAlignment = Alignment.BottomEnd) {
            Icon(Icons.Rounded.KeyboardArrowDown, null, tint = p.textSecondary, modifier = Modifier.padding(end = 4.dp, bottom = 2.dp).size(16.dp))
        } else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
            // A 48 dp touch target around the small chevron: it scrolls the prayer one page.
            Box(Modifier.size(48.dp).clickable(role = Role.Button, onClick = onClick).testTag(tag).semantics {
                contentDescription = label
            }, contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.KeyboardArrowDown, null, tint = p.textSecondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LandscapeRosaryPrayer(step: GuideStep, key: String, lang: AppLanguage, count: String?, spoken: String?, onSkip: () -> Unit, scroll: androidx.compose.foundation.ScrollState, readingAnchor: RosaryTextAnchor, guidance: Boolean = false,
    artPath: String? = null, footer: (@Composable () -> Unit)? = null) {
    val safe = appSafeInsets()
    val design = LocalAppDesign.current
    val p = design.palette
    val responseView = remember(key) { BringIntoViewRequester() }
    LaunchedEffect(key, spoken) { if (spoken != null && spoken == step.response) responseView.bringIntoView() }
    // P9: the scroll area reaches the footer, but the opaque surface stops where the text does.
    var viewportTop by remember { mutableStateOf(0f) }
    var contentHeight by remember { mutableStateOf(0) }
    // Night, Catholic1: a navy card, lighter than the canvas, over the blurred devotion image (never ivory).
    val nightCard = design.isCatholic1 && design.isDark
    // Short landscape phones: the rubric stays collapsed behind a chevron that lives in the title row, never over the prayer text.
    val shortScreen = LocalConfiguration.current.screenHeightDp < 440
    val collapsible = shortScreen && design.isCatholic1 && guidance
    var rubricOpen by remember(key) { mutableStateOf(false) }
    val showRubric = guidance && (!collapsible || rubricOpen)
    val hintScope = rememberCoroutineScope()
    @Composable
    fun Body(modifier: Modifier) {
        Column(modifier) {
            val canMore = scroll.canScrollForward || (collapsible && !rubricOpen)
            val moreLabel = if (scroll.canScrollForward) lang.pick("Seguir leyendo", "Keep reading", "Continuar a ler")
                else lang.pick("Mostrar indicaciones", "Show guidance", "Mostrar indicações")
            PrayerTitleRow(step, count, lang, true, onSkip, padded = false, compact = true,
                trailing = if (collapsible && canMore) ({
                    Box(Modifier.height(32.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.requiredSize(48.dp).clickable(role = Role.Button) {
                            if (scroll.canScrollForward) hintScope.launch { scroll.animateScrollTo((scroll.value + scroll.viewportSize * 3 / 4).coerceAtMost(scroll.maxValue)) }
                            else rubricOpen = true
                        }.testTag("prayer_scroll_hint").semantics { contentDescription = moreLabel }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.KeyboardArrowDown, null, tint = p.textSecondary, modifier = Modifier.size(20.dp))
                        }
                    }
                }) else null)
            Spacer(Modifier.height(if (shortScreen) 0.dp else 8.dp))
            Box(Modifier.weight(1f).fillMaxWidth().testTag("prayer_reading_viewport")
                .onGloballyPositioned { readingAnchor.viewport = it.boundsInRoot(); viewportTop = it.positionInParent().y }) {
                Column(Modifier.fillMaxSize().rosaryScrollFade(scroll.canScrollForward, if (shortScreen) 16.dp else 24.dp).verticalScroll(scroll).testTag("prayer_content_scroll")) {
                    Column(Modifier.onSizeChanged { contentHeight = it.height }) {
                        // The meditation and its reference live in the context column in landscape.
                        PrayerBody(step, lang, spoken, instructionsOn = showRubric, responseModifier = Modifier.bringIntoViewRequester(responseView),
                            readingAnchor = readingAnchor, catholicPortrait = true, showMeditation = false,
                            tightLines = LocalConfiguration.current.screenHeightDp < 400)
                        footer?.invoke()
                    }
                }
                if (!collapsible) RosaryScrollHint(scroll.canScrollForward, 24.dp, "prayer_scroll_hint",
                    lang.pick("Seguir leyendo", "Keep reading", "Continuar a ler")) {
                    hintScope.launch { scroll.animateScrollTo((scroll.value + scroll.viewportSize * 3 / 4).coerceAtMost(scroll.maxValue)) }
                }
            }
        }
    }
    if (design.isCatholic1) {
        // Same card geometry by day and by night, so the title never shifts: the night surface carries the washed art, the day one the plain surface.
        val shape = RoundedCornerShape(20.dp)
        Box(Modifier.fillMaxSize().padding(start = 12.dp, end = 8.dp, top = safe.top + 4.dp, bottom = 16.dp)
            .clip(shape).background(if (nightCard) Color(0xFF1B2A40) else p.groupedSurface).testTag("prayer_text_art")) {
            if (nightCard && artPath != null) {
                // A tiny bitmap keeps the art a soft wash even where blur is unsupported.
                val bitmap = rememberAssetBitmap(artPath, 20)
                if (bitmap != null) Image(bitmap, null, contentScale = ContentScale.Crop, filterQuality = androidx.compose.ui.graphics.FilterQuality.Low,
                    modifier = Modifier.matchParentSize().blur(30.dp).alpha(0.15f).clearAndSetSemantics {})
                // Text side stays calm: the wash fades out behind the prayer's first lines.
                Box(Modifier.matchParentSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(
                    0f to Color(0xFF1B2A40).copy(alpha = 0.85f), 0.55f to Color(0xFF1B2A40).copy(alpha = 0.35f), 1f to Color.Transparent)))
            }
            Body(Modifier.fillMaxSize().padding(start = 16.dp, end = 12.dp, top = 16.dp))
        }
    } else {
        Body(Modifier.fillMaxSize().testTag("prayer_text_art")
            .drawBehind {
                val h = minOf(viewportTop + (safe.top + 4.dp).toPx() + contentHeight + 24.dp.toPx(), size.height)
                drawRect(p.canvasTop, size = androidx.compose.ui.geometry.Size(size.width, h))
            }
            .padding(start = 24.dp, end = 12.dp, top = safe.top + 4.dp))
    }
}

/** Landscape context column: the mystery's meditation and its reference, under the step count. */
@Composable
private fun LandscapeMeditation(step: GuideStep, lang: AppLanguage) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    Column(Modifier.fillMaxWidth().testTag("rosary_context_meditation"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        step.meditation?.let {
            Text(it, style = styles.subhead.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic), color = p.textSecondary,
                modifier = Modifier.testTag("chaplet_meditation"))
        }
        step.mysteryReflection?.let { MysteryReflection(it, lang, compact = true) }
    }
}

// ------------------------------------------------------------------ prayer

/**
 * The promises of the Hour of Mercy (Diary of St Faustina, 1320) and of the chaplet (687 and 811), set at the foot of the chaplet's first
 * step, before the «Next» hint, so whoever begins it learns them; the words are the Diary's, each source on its own line.
 */
@Composable
private fun MercyHourPromise(lang: AppLanguage, modifier: Modifier = Modifier) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    val (quote, source) = com.example.ui.alerts.PrayerAlertContent.mercyHour(lang)
    val (chapletQuote, chapletSource) = com.example.ui.alerts.PrayerAlertContent.chapletPromises(lang)
    AppCard(modifier.fillMaxWidth().testTag("mercy_hour_promise")) {
        Text(
            lang.pick("Promesas de la Divina Misericordia", "Promises of Divine Mercy", "Promessas da Divina Misericórdia"),
            style = styles.footnote.copy(fontWeight = FontWeight.Medium), color = p.textSecondary,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(8.dp))
        // The Diary's words in the reading face (EB Garamond), as every prayer text.
        PrayerReadingText(quote, highlighted = false)
        Spacer(Modifier.height(8.dp))
        Text(source, style = styles.caption, color = p.textSecondary, modifier = Modifier.testTag("mercy_hour_promise_source"))
        Spacer(Modifier.height(16.dp))
        PrayerReadingText(chapletQuote, highlighted = false)
        Spacer(Modifier.height(8.dp))
        Text(chapletSource, style = styles.caption, color = p.textSecondary, modifier = Modifier.testTag("mercy_chaplet_promise_source"))
    }
}

/** The prayer's name, title2, with its repetition count or a "skip". */
@Composable
private fun PrayerTitleRow(step: GuideStep, count: String?, lang: AppLanguage, showName: Boolean, onSkip: () -> Unit, padded: Boolean = true, compact: Boolean = false, trailing: (@Composable () -> Unit)? = null) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 32.dp).then(if (padded) Modifier.padding(horizontal = design.spacing.gutter) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showName) Text(
            step.name,
            style = if (compact) styles.title3 else styles.title2,
            color = p.textPrimary,
            modifier = Modifier
                .weight(1f)
                .testTag("current_prayer_title")
                .semantics { heading() }
        ) else Text(
            // The first line already names the prayer: the count ("5 de 10") is the title.
            count.orEmpty(),
            style = styles.title2.copy(fontWeight = FontWeight.Medium),
            color = p.textPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        if (count != null && showName) {
            Spacer(Modifier.width(12.dp))
            Text(count, style = styles.footnote, color = p.textSecondary, maxLines = 1)
        }
        if (step.optional) {
            Spacer(Modifier.width(8.dp))
            val shape = RoundedCornerShape(percent = 50)
            Box(
                Modifier
                    .heightIn(min = 44.dp)
                    .lumenPress(onSkip, 0.95f, hapticFeedback = false)
                    .semantics { contentDescription = lang.pick("Saltar la oración opcional", "Skip the optional prayer", "Pular a oração opcional") }
                    .testTag("skip_optional_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    Modifier.lumenGlass(shape, lifted = false).padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(lang.pick("Saltar", "Skip", "Pular"), style = styles.footnote.copy(fontWeight = FontWeight.Medium), color = p.textPrimary)
                    Icon(Icons.Rounded.ChevronRight, null, tint = p.textSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }
        trailing?.invoke()
    }
}

/** One step's prayer as shown, so an outgoing frame keeps its own text. */
private data class PrayerFrame(val key: String, val step: GuideStep, val count: String?, val showName: Boolean)

/** The entire prayer has natural height inside the screen's single scroll. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PrayerArea(
    step: GuideStep,
    stepKey: String,
    lang: AppLanguage,
    spokenNow: String?,
    instructionsOn: Boolean,
    upNext: String?,
    count: String?,
    showName: Boolean,
    onSkip: () -> Unit,
    readingAnchor: RosaryTextAnchor? = null,
    catholicPortrait: Boolean = false,
    /** Set between the prayer and the «Después» hint (the Hour of Mercy promise on the chaplet's first step). */
    beforeUpNext: (@Composable () -> Unit)? = null
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val still = LocalInspectionMode.current || design.reduceMotion
    Column(Modifier.fillMaxWidth().testTag("prayer_text_art")
        .then(if (catholicPortrait) Modifier else Modifier.padding(horizontal = design.spacing.gutter))) {
        AnimatedContent(
            targetState = PrayerFrame(stepKey, step, count, showName),
            contentKey = { it.key },
            transitionSpec = {
                if (still) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                else fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "prayer"
        ) { frame ->
            val responseView = remember(frame.key) { BringIntoViewRequester() }
            val responseSpoken = spokenNow != null && frame.step.response.isNotBlank() && spokenNow == frame.step.response
            LaunchedEffect(responseSpoken) {
                if (responseSpoken) responseView.bringIntoView()
            }
            Column(Modifier.fillMaxWidth()) {
                PrayerTitleRow(frame.step, frame.count, lang, frame.showName, onSkip, padded = false)
                Spacer(Modifier.height(PrayerTitleGap))
                PrayerBody(frame.step, lang, spokenNow, instructionsOn,
                    responseModifier = Modifier.bringIntoViewRequester(responseView), readingAnchor = readingAnchor,
                    catholicPortrait = catholicPortrait)
            }
        }
        beforeUpNext?.invoke()
        if (upNext != null) {
            Spacer(Modifier.height(PrayerThenGap))
            Text(upNext, style = styles.footnote, color = p.textSecondary)
        }
    }
}

@Composable
private fun PrayerBody(
    step: GuideStep,
    lang: AppLanguage,
    spokenNow: String?,
    instructionsOn: Boolean,
    responseModifier: Modifier = Modifier,
    readingAnchor: RosaryTextAnchor? = null,
    catholicPortrait: Boolean = false,
    showMeditation: Boolean = true,
    tightLines: Boolean = false
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    // A short prayer (the Sign of the Cross, a chaplet decade) is set larger,
    // like a lyric, so the screen is never a few small lines over empty space.
    val short = isShortPrayer(step)
    val reading = if (short && !catholicPortrait) styles.reading.let { it.copy(fontSize = it.fontSize * 1.12f, lineHeight = it.lineHeight * 1.12f) } else if (tightLines) styles.reading.let { it.copy(fontSize = it.fontSize * 0.94f, lineHeight = it.fontSize * 0.94f * 1.42f) } else styles.reading
    val measure = rememberTextMeasurer()
    val density = LocalDensity.current
    // Set a typographic measure rather than a fixed dp width; it grows with Aa.
    val measureSample = "abcdefghijklmnopqrstuvwxyz ABCDEFGHIJKLMNOPQRSTUVWXYZ abcdefghijklmnop"
    val maxReadingWidth = if (catholicPortrait) remember(reading, density, measure) {
        with(density) { measure.measure(measureSample, reading, maxLines = 1, softWrap = false).size.width.toDp() }
    } else design.spacing.readingMaxWidth
    val leaderSpoken = spokenNow != null && (spokenNow == step.leader || spokenNow == step.narration)
    val responseSpoken = spokenNow != null && step.response.isNotBlank() && spokenNow == step.response
    val latin = if (rememberLatinChoice().shown) remember(step, lang) { latinOf(step, lang) } else null

    Column {
        if (step.optional) {
            Text(
                lang.pick("Oración opcional", "Optional prayer", "Oração opcional"),
                style = styles.footnote, color = p.textSecondary
            )
            Spacer(Modifier.height(4.dp))
        }
        // «…while you say:» comes before what is said.
        val hintLeads = instructionsOn && step.rubric.trimEnd().endsWith(":")
        if (hintLeads) { GuideHint(step, lang); Spacer(Modifier.height(10.dp)) }
        // A chaplet's own rubric: the source's instruction, small and never narrated.
        step.chapletRubric?.takeIf { !instructionsOn && it.isNotBlank() }?.let {
            Text(it, style = styles.footnote.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic), color = p.textSecondary,
                modifier = Modifier.testTag("chaplet_rubric"))
            Spacer(Modifier.height(6.dp))
        }
        if (showMeditation && step.meditationFirst) step.meditation?.let {
            Text(it, style = reading.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic), color = p.textSecondary,
                modifier = Modifier.testTag("chaplet_meditation").then(readingAnchor?.textModifier("meditation") ?: Modifier))
            Spacer(Modifier.height(12.dp))
        }
        step.intention?.takeIf { step.meditation == null }?.let {
            Text(it, style = styles.subhead.copy(fontWeight = FontWeight.Medium), color = p.textSecondary)
            Spacer(Modifier.height(6.dp))
        }
        Column(Modifier.widthIn(max = maxReadingWidth)) {
            if (step.response.isBlank()) {
                val ink by animateColorAsState(p.textPrimary, label = "leader")
                Text(text = step.leader, style = reading, color = ink, modifier = Modifier.testTag("prayer_leader_text").then(readingAnchor?.textModifier("leader") ?: Modifier))
                latin?.let { Spacer(Modifier.height(8.dp)); LatinText(it.whole, Modifier.testTag("prayer_latin_text"), reading) }
            } else {
                val leaderInk by animateColorAsState(if (responseSpoken) p.textSecondary else p.textPrimary, tween(if (design.reduceMotion) 0 else 300), label = "leader")
                val responseInk by animateColorAsState(if (leaderSpoken) p.textSecondary else p.textPrimary, tween(if (design.reduceMotion) 0 else 300), label = "response")
                HungVoice("V.", step.leader, reading, leaderInk, if (catholicPortrait) p.accent else p.textSecondary,
                    Modifier.testTag("prayer_leader_text").then(readingAnchor?.textModifier("leader") ?: Modifier), flat = catholicPortrait)
                latin?.let { Spacer(Modifier.height(4.dp)); LatinVoice(it.latin, reading, catholicPortrait) }
                Spacer(Modifier.height(10.dp))
                HungVoice(
                    "R.", step.response, reading, responseInk, if (catholicPortrait) p.accent else p.textSecondary,
                    responseModifier.then(readingAnchor?.textModifier("response") ?: Modifier), flat = catholicPortrait
                )
                latin?.response?.let { Spacer(Modifier.height(4.dp)); LatinVoice(it, reading, catholicPortrait) }
            }
            if (showMeditation) step.mysteryReflection?.let {
                Spacer(Modifier.height(12.dp))
                MysteryReflection(it, lang)
            }
            if (showMeditation && !step.meditationFirst) step.meditation?.let {
                Spacer(Modifier.height(14.dp))
                Text(it, style = reading.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic), color = p.textSecondary, modifier = readingAnchor?.textModifier("meditation") ?: Modifier)
            }
            step.detail?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, style = styles.footnote, color = p.textSecondary)
            }
        }
        if (instructionsOn && !hintLeads) {
            Spacer(Modifier.height(12.dp))
            GuideHint(step, lang)
        }
    }
}

/** Latin under a voice, on the same text edge: the mark is already said above it. */
@Composable
private fun LatinVoice(text: String, style: TextStyle, flat: Boolean) {
    if (!flat) return LatinText(text, Modifier.testTag("prayer_latin_text"), style)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Spacer(Modifier.width(rememberVoiceMarkWidth(style)))
        LatinText(text, Modifier.weight(1f).testTag("prayer_latin_text"), style)
    }
}

@Composable
private fun rememberVoiceMarkWidth(style: TextStyle): Dp {
    val markStyle = style.copy(fontWeight = FontWeight.Bold)
    val measure = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(markStyle, measure, density) {
        with(density) { listOf("R.", "V.").maxOf { measure.measure(it, markStyle, maxLines = 1).size.width }.toDp() }
    }
}

/**
 * One voice of a dialogue: the text on the gutter, and its "V." / "R." mark in
 * the reading face (0.72em, secondary ink, on the first baseline) right-aligned
 * in a 14dp hang, so it starts 6dp from the screen edge and the column never moves.
 */
@Composable
private fun HungVoice(mark: String, text: String, style: TextStyle, ink: Color, markInk: Color, modifier: Modifier = Modifier, flat: Boolean = false) {
    if (flat) {
        val markStyle = style.copy(fontWeight = FontWeight.Bold)
        val markWidth = rememberVoiceMarkWidth(style)
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(mark, style = markStyle, color = markInk, maxLines = 1, softWrap = false,
                modifier = Modifier.width(markWidth).alignByBaseline().clearAndSetSemantics {})
            Text(text, style = style, color = ink, modifier = Modifier.weight(1f).alignByBaseline())
        }
        return
    }
    // 14dp hang: the mark starts 6dp from the screen edge and keeps 4dp clear of the text.
    // It is 0.72em; at large type (where it would pass 10dp) it steps down to 0.66em.
    val hang = if (LocalDensity.current.fontScale > 1.15f) 18.dp else if (appWindowClass() == AppWindowClass.LandscapePhone) 16.dp else 14.dp
    val em = if (LocalDensity.current.fontScale > 1.15f) 0.66f else 0.72f
    val markStyle = LocalAppTextStyles.current.reading.let { it.copy(fontSize = it.fontSize * em, fontWeight = FontWeight.Medium) }
    Row(
        modifier.layout { measurable, c ->
            val h = hang.roundToPx()
            val placeable = measurable.measure(c.copy(minWidth = 0, maxWidth = c.maxWidth + h))
            layout(c.maxWidth, placeable.height) { placeable.place(-h, 0) }
        }
    ) {
        Text(
            mark,
            style = markStyle,
            color = markInk,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible,
            modifier = Modifier
                .width(hang)
                .padding(end = 4.dp)
                .alignByBaseline()
                .clearAndSetSemantics { }
        )
        Text(text, style = style, color = ink, modifier = Modifier.weight(1f).alignByBaseline())
    }
}

/** What a beginner does here: the rubric, and the ℣/℟ legend. */
@Composable
private fun GuideHint(step: GuideStep, lang: AppLanguage) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    Column(Modifier.fillMaxWidth().testTag("prayer_instructions_text"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(step.rubric, style = styles.footnote, color = p.textSecondary)
        if (step.response.isNotBlank()) Text(lang.pick(
            "V. dice quien guía · R. responden todos. Si rezas solo, di las dos partes.",
            "V. the leader says · R. everyone answers. Praying alone? Say both parts.",
            "V. diz quem conduz · R. todos respondem. Rezando sozinho? Diga as duas partes."
        ), style = styles.footnote, color = p.textSecondary)
    }
}

@Composable
private fun MysteryReflection(reflection: RosaryMysteryReflection, lang: AppLanguage, compact: Boolean = false) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    val uri = LocalUriHandler.current
    var failed by rememberSaveable(reflection.sourceUrl(lang)) { mutableStateOf(false) }
    val quote = reflection.quote.get(lang)
    val date = remember(reflection.reference, lang) {
        runCatching {
            java.time.LocalDate.parse(reflection.reference).format(java.time.format.DateTimeFormatter
                .ofLocalizedDate(java.time.format.FormatStyle.LONG).withLocale(java.util.Locale.forLanguageTag(lang.pick("es", "en", "pt-BR"))))
        }.getOrDefault(reflection.reference)
    }
    val markedQuote = if (lang == AppLanguage.ES) "«$quote»" else "“$quote”"
    Column(Modifier.fillMaxWidth().testTag("rosary_mystery_reflection")
        .drawBehind { drawLine(p.accent, androidx.compose.ui.geometry.Offset.Zero, androidx.compose.ui.geometry.Offset(0f, size.height), 2.dp.toPx()) }
        .padding(start = 12.dp)) {
        Text(markedQuote, style = (if (compact) styles.subhead else styles.reading).copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
            color = p.textPrimary)
        com.example.ui.design.AppTextButton(
            label = listOf(reflection.author.get(lang), reflection.sourceTitle.get(lang), date).joinToString(" · "),
            onClick = { failed = runCatching { uri.openUri(reflection.sourceUrl(lang)) }.isFailure },
            modifier = Modifier.testTag("rosary_mystery_reflection_source")
        )
        if (failed) Text(lang.pick("No se pudo abrir la fuente.", "Could not open the source.", "Não foi possível abrir a fonte."),
            style = styles.footnote, color = p.textSecondary)
    }
}

// --------------------------------------------------------------- transport

/** Restart and options flank the three transport actions. Next remains primary. */
@Composable
internal fun CatholicRosaryTransport(
    lang: AppLanguage, spec: DevotionSpec, playing: Boolean, canPrevious: Boolean, canNext: Boolean,
    onPrevious: () -> Unit, onNext: () -> Unit, onAudio: () -> Unit, onOptions: () -> Unit,
    onRestart: () -> Unit, nextHeight: Dp = 48.dp,
    /** A voice has been awaited for 250 ms: the same key says so and still pauses at once. */
    preparing: Boolean = false
) {
    val palette = LocalAppDesign.current.palette
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp)) {
        val showLabels = maxWidth >= 420.dp && !com.example.ui.design.appLargeText()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            CatholicTransportKey(Icons.Rounded.RestartAlt, lang.pick("Volver al inicio", "Restart", "Voltar ao início"),
                "rosary_restart_button", canPrevious, false, false, onRestart, Modifier.size(48.dp))
            CatholicTransportKey(Icons.Rounded.SkipPrevious, lang.pick("Anterior", "Previous", "Anterior"),
                spec.prevTag, canPrevious, false, showLabels, onPrevious, Modifier.weight(1f))
            val waiting = preparing && playing
            val preparingLabel = com.example.ui.components.preparingVoiceLabel(lang)
            CatholicTransportKey(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                if (playing) lang.pick("Pausar", "Pause", "Pausar") else lang.pick("Escuchar", "Listen", "Ouvir"),
                spec.audioTag, true, false, showLabels, onAudio,
                Modifier.weight(1f).semantics {
                    if (waiting) preparingVoiceState(preparingLabel)
                    else stateDescription =
                        if (playing) lang.pick("Rezando en voz alta", "Praying aloud", "Rezando em voz alta")
                        else lang.pick("En silencio", "Silent", "Em silêncio")
                },
                shownLabel = if (waiting) preparingLabel else null,
                preparing = waiting)
            CatholicTransportKey(Icons.Rounded.SkipNext, lang.pick("Siguiente", "Next", "Seguinte"),
                spec.nextTag, canNext, true, showLabels, onNext, Modifier.weight(1f).heightIn(min = nextHeight))
            Box(Modifier.size(48.dp).lumenPress(onOptions)
                .testTag("rosary_options_button").semantics {
                    contentDescription = lang.pick("Opciones de oración", "Prayer options", "Opções de oração")
                }, contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Tune, null, tint = palette.textSecondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun CatholicTransportKey(
    icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tag: String,
    enabled: Boolean, primary: Boolean, showLabel: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
    /** Visible words in place of [label] (the action, still read by TalkBack). */
    shownLabel: String? = null,
    /** Draws the preparing ring around the icon, outside the layout. */
    preparing: Boolean = false
) {
    val p = LocalAppDesign.current.palette
    val ink = if (!enabled) p.inkQuiet else if (primary) p.onAction else p.textPrimary
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier.heightIn(min = 48.dp)
            .then(if (primary) Modifier.background(if (enabled) p.action else p.sunken, shape) else Modifier)
            .lumenPress(onClick, enabled = enabled, shape = shape, hapticFeedback = false)
            .testTag(tag).semantics { contentDescription = label }
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = ink, modifier = Modifier.size(22.dp)
            .appPreparingRing(preparing, p.accent).then(if (preparing) Modifier.testTag("rosary_preparing_voice") else Modifier))
        if (showLabel) {
            Spacer(Modifier.width(4.dp))
            Text(shownLabel ?: label, style = LocalAppTextStyles.current.caption, color = ink, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.clearAndSetSemantics {})
        }
    }
}

// ------------------------------------------------------------------ sheets

@Composable
private fun SheetLabel(text: String) {
    val design = LocalAppDesign.current
    Text(
        text,
        style = LocalAppTextStyles.current.footnote.copy(fontWeight = FontWeight.Medium),
        color = design.palette.textSecondary,
        modifier = Modifier.padding(start = if (appWindowClass() == AppWindowClass.LandscapePhone) 8.dp else design.spacing.gutter + 16.dp, end = design.spacing.gutter, top = 8.dp, bottom = 8.dp)
    )
}

/** The four sets of mysteries, each with its first painting and its days. */
@Composable
private fun MysteriesSheet(
    lang: AppLanguage,
    selected: RosaryMysteryType,
    today: RosaryMysteryType,
    onSelect: (RosaryMysteryType) -> Unit,
    onDismiss: () -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    AppSheet(onDismiss = onDismiss, title = lang.pick("Misterios", "Mysteries", "Mistérios"), tag = "rosary_mysteries_sheet") {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = design.spacing.gutter)
                .lumenGlass(RoundedCornerShape(20.dp), lifted = false)
        ) {
            val types = RosaryMysteryType.entries
            types.forEachIndexed { i, type ->
                val isSelected = type == selected
                Row(
                    Modifier
                        .fillMaxWidth()
                        .lumenPress({ onSelect(type) }, 0.99f)
                        .semantics { this.selected = isSelected }
                        .testTag("rosary_mystery_option_${type.name.lowercase()}")
                        .heightIn(min = 76.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArtThumb(mysteryArt(type, 0), Modifier.size(56.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(type.displayName.get(lang), style = styles.body, color = p.textPrimary)
                        Spacer(Modifier.height(2.dp))
                        val days = type.recommendedDays.get(lang)
                        Text(
                            if (type == today) lang.pick("Hoy", "Today", "Hoje") + " · " + days else days,
                            style = styles.footnote, color = p.textSecondary
                        )
                    }
                    if (isSelected) {
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.Rounded.Check, null, tint = p.accent, modifier = Modifier.size(22.dp))
                    }
                }
                if (i < types.lastIndex) {
                    Box(Modifier.fillMaxWidth().padding(start = 84.dp).height(0.5.dp).background(p.separator))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
internal fun ArtThumb(path: String, modifier: Modifier, maxWidthPx: Int = ArtThumbWidthPx, topPortrait: Boolean = false) {
    val p = LocalAppDesign.current.palette
    val bitmap = rememberAssetBitmap(path, maxWidthPx)
    val meta = rememberHeroMeta(path)
    Box(modifier.clip(RoundedCornerShape(12.dp)).background(p.glass)) {
        if (bitmap != null) {
            Image(bitmap, null, contentScale = ContentScale.Crop,
                alignment = if (topPortrait && bitmap.height > bitmap.width) Alignment.TopCenter else meta.alignment,
                modifier = Modifier.fillMaxSize())
        }
    }
}

/** Voices, and the parts of the devotion as a map and a list to jump to. */
@Composable
private fun OptionsSheet(
    lang: AppLanguage,
    spec: DevotionSpec,
    beadStyle: BeadStyle,
    chaplet: Chaplet?,
    onAnswers: (() -> Unit)?,
    guide: PrayerGuide,
    step: GuideStep,
    voiceMode: RecitationVoiceMode,
    onVoiceMode: (RecitationVoiceMode) -> Unit,
    largeFeedback: RosaryLargeBeadFeedback,
    onLargeFeedback: (RosaryLargeBeadFeedback) -> Unit,
    instructionsOn: Boolean,
    onToggleInstructions: () -> Unit,
    onReading: () -> Unit,
    look: RosaryLook,
    pieces: List<BeadPiece>,
    onBeads: () -> Unit,
    onCandlelight: (() -> Unit)?,
    onOpenCatalogue: () -> Unit,
    onGo: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val isRosary = spec.isRosary
    val latin = rememberLatinChoice()
    val modes = listOf(RecitationVoiceMode.DUAL_DIALOGUE, RecitationVoiceMode.MALE, RecitationVoiceMode.FEMALE)
    val landscape = appWindowClass() == AppWindowClass.LandscapePhone
    val settings: @Composable () -> Unit = {
        AppListGroup {
            if (onCandlelight != null) AppListRow(candlelightLabel(lang), onClick = onCandlelight, modifier = Modifier.testTag("rosary_candlelight"))
            if (guide.beads.isNotEmpty()) AppListRow(lang.pick("Mi rosario", "My rosary", "Meu terço"),
                trailingText = RosaryPreset.of(look)?.label(lang) ?: lang.pick("A mi gusto", "My own", "Do meu jeito"),
                onClick = onBeads, modifier = Modifier.testTag("rosary_look"))
            AppListRow(
                title = lang.pick("Guía de oración", "Prayer guidance", "Guia de oração"),
                trailingText = if (instructionsOn) lang.pick("Activa", "On", "Ativo") else lang.pick("Inactiva", "Off", "Desativado"),
                showsNavigationAffordance = false,
                selected = instructionsOn,
                onClick = onToggleInstructions,
                modifier = Modifier.testTag("prayer_instructions_toggle").semantics {
                    toggleableState = if (instructionsOn) ToggleableState.On else ToggleableState.Off
                }
            )
            if (guide.steps.any { latinOf(it, lang) != null }) AppListRow(
                title = lang.pick("Texto en latín", "Latin text", "Texto em latim"),
                trailingText = if (latin.shown) lang.pick("Activo", "On", "Ativo") else lang.pick("Inactivo", "Off", "Desativado"),
                showsNavigationAffordance = false,
                selected = latin.shown,
                onClick = latin::toggle,
                modifier = Modifier.testTag("rosary_latin_toggle").semantics {
                    toggleableState = if (latin.shown) ToggleableState.On else ToggleableState.Off
                }
            )
            AppListRow(lang.pick("Tamaño y tipo de letra", "Text size and font", "Tamanho e tipo de letra"),
                onClick = onReading, modifier = Modifier.testTag("rosary_reading_settings"))
            AppListRow(
                lang.pick("Ver otras coronillas", "Browse other chaplets", "Ver outros terços"),
                onClick = onOpenCatalogue, modifier = Modifier.testTag("other_chaplets_segment")
            )
        }
        if (guide.beads.any { it.kind == BeadKind.LARGE }) {
            SheetLabel(lang.pick("Vibración en las cuentas grandes", "Vibration on large beads", "Vibração nas contas grandes"))
            AppSegmentedTabs(
                options = listOf(lang.pick("Larga", "Long", "Longa"), lang.pick("Por número", "Counted", "Por número")),
                selectedIndex = if (largeFeedback == RosaryLargeBeadFeedback.LONG) 0 else 1,
                onSelect = { onLargeFeedback(if (it == 0) RosaryLargeBeadFeedback.LONG else RosaryLargeBeadFeedback.COUNTED) },
                modifier = Modifier.testTag("rosary_large_bead_feedback")
            )
            Text(
                lang.pick(
                    "Por número, el tercer misterio o grupo se distingue con tres pulsos largos.",
                    "In counted mode, the third mystery or group is marked by three long pulses.",
                    "No modo por número, o terceiro mistério ou grupo é marcado por três pulsos longos."
                ),
                style = styles.footnote, color = p.textSecondary,
                modifier = Modifier.padding(horizontal = if (landscape) 8.dp else design.spacing.gutter, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
    }
    val voices: @Composable () -> Unit = {
        SheetLabel(lang.pick("Voces", "Voices", "Vozes"))
        if (landscape) {
            Column(Modifier.testTag("rosary_voice_mode_picker")) {
                listOf(lang.pick("Ambas voces", "Both voices", "Ambas as vozes"), lang.pick("Guía", "Leader", "Guia"),
                    lang.pick("Respuesta", "Response", "Resposta")).forEachIndexed { i, label ->
                    Box(Modifier.fillMaxWidth().heightIn(min = 44.dp)
                        .lumenPress({ onVoiceMode(modes[i]) }, role = Role.RadioButton)
                        .semantics { selected = voiceMode == modes[i] }.padding(horizontal = 8.dp, vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, style = styles.subhead, color = p.textPrimary, modifier = Modifier.weight(1f))
                            if (voiceMode == modes[i]) Icon(Icons.Rounded.Check, null, tint = p.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        } else {
        AppSegmentedTabs(
            options = listOf(
                lang.pick("Ambas voces", "Both voices", "Ambas as vozes"),
                lang.pick("Guía", "Leader", "Guia"),
                lang.pick("Respuesta", "Response", "Resposta")
            ),
            selectedIndex = modes.indexOf(voiceMode).coerceAtLeast(0),
            onSelect = { onVoiceMode(modes[it]) },
            modifier = Modifier.testTag("rosary_voice_mode_picker")
        )
        }
        Text(
            when (voiceMode) {
                RecitationVoiceMode.DUAL_DIALOGUE -> lang.pick(
                    "La voz reza las dos partes, en dos voces.",
                    "The narrator prays both parts, in two voices.",
                    "A voz reza as duas partes, em duas vozes."
                )
                RecitationVoiceMode.MALE -> lang.pick(
                    "La voz guía la primera parte; tú respondes.",
                    "The narrator leads the first part; you answer.",
                    "A voz conduz a primeira parte; você responde."
                )
                RecitationVoiceMode.FEMALE -> lang.pick(
                    "Tú guías la primera parte; la voz responde.",
                    "You lead the first part; the narrator answers.",
                    "Você conduz a primeira parte; a voz responde."
                )
            },
            style = styles.footnote,
            color = p.textSecondary,
            modifier = Modifier.padding(horizontal = if (landscape) 8.dp else design.spacing.gutter + 16.dp, vertical = 8.dp)
        )
    }
    val parts: @Composable () -> Unit = {
        SheetLabel(spec.partsLabel(lang))
        val map: @Composable (Modifier) -> Unit = { m ->
            RosaryLoopMap(
                beads = guide.beads.map { it.kind },
                activeBead = step.bead,
                onSelectBead = { bead -> guide.openingStepOn(bead).takeIf { it >= 0 }?.let(onGo) },
                modifier = m.testTag("rosary_loop_map"),
                style = beadStyle,
                ring = spec.ringMap, gestureHaptics = false,
                pieces = pieces.takeUnless { look.drawn }
            )
        }
        if (guide.beads.isEmpty()) Unit
        else if (landscape) {
            // The map is square: fit it to the column so it is never clipped.
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val side = minOf(maxWidth - 16.dp, LocalRosarySheetColumnHeight.current - 64.dp).coerceAtLeast(96.dp)
                map(Modifier.size(side).align(Alignment.Center).padding(vertical = 4.dp))
            }
        } else map(Modifier.padding(horizontal = 72.dp, vertical = 4.dp))
        // The pendant hangs below the map: keep it clear of the first row (T-048 follow-up 3).
        Spacer(Modifier.height(if (landscape) 20.dp else 12.dp))
        val prayed = lang.pick("Rezado", "Prayed", "Rezado")
        val now = lang.pick("Ahora", "Now", "Agora")
        AppListGroup {
            guide.sections.forEach { s ->
                AppListRow(
                    title = s.title,
                    subtitle = s.subtitle,
                    trailingText = when {
                        s.index < step.section -> prayed
                        s.index == step.section -> now
                        else -> null
                    },
                    showsNavigationAffordance = false,
                    selected = s.index == step.section,
                    onClick = { onGo(s.firstStep) },
                    modifier = Modifier.heightIn(min = 52.dp)
                )
            }
        }
        if (onAnswers != null) {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.padding(horizontal = design.spacing.gutter)) {
                AppSecondaryButton(lang.pick("Cambiar los datos", "Change the answers", "Alterar os dados"), onAnswers,
                    modifier = Modifier.testTag("chaplet_change_answers"))
            }
        }
        if (spec.isMercy) {
            Spacer(Modifier.height(24.dp))
            MercyPracticeGuide(lang, MercyPractice.CHAPLET,
                Modifier.padding(horizontal = if (landscape) 8.dp else design.spacing.gutter))
        }
    }
    AppSheet(
        onDismiss = onDismiss,
        title = spec.optionsTitle(lang),
        tag = "rosary_options_sheet", wide = landscape, contentOwnsScroll = landscape
    ) {
        if (landscape) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Keep the three recitation modes visible when the short landscape sheet opens.
                // The remaining settings stay reachable in the same scrollable column.
                RosarySheetColumn(Modifier.weight(1f), tag = "rosary_options_voice_viewport") { voices(); settings() }
                RosarySheetColumn(Modifier.weight(1f)) { parts() }
            }
        } else {
            settings(); voices(); Spacer(Modifier.height(16.dp)); parts(); Spacer(Modifier.height(16.dp))
        }
    }
}

private val LocalRosarySheetColumnHeight = androidx.compose.runtime.compositionLocalOf { Dp.Infinity }

/** Each sheet column has its own reachable text and a visible continuation hint. */
@Composable
private fun RosarySheetColumn(
    modifier: Modifier = Modifier,
    tag: String? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val scroll = rememberScrollState()
    BoxWithConstraints(modifier.fillMaxHeight()) {
        androidx.compose.runtime.CompositionLocalProvider(LocalRosarySheetColumnHeight provides maxHeight) {
            val viewport = if (tag == null) Modifier else Modifier.testTag(tag)
            Column(
                viewport.fillMaxSize().rosaryScrollFade(scroll.canScrollForward, 16.dp).verticalScroll(scroll),
                content = content
            )
        }
        RosaryScrollHint(scroll.canScrollForward, 16.dp, "rosary_sheet_scroll_hint")
    }
}

/** The mystery in full: its painting, Scripture, meditation, fruit and credit. */
@Composable
private fun MysterySheet(
    lang: AppLanguage,
    type: RosaryMysteryType,
    position: Int,
    title: String,
    scriptureRef: String,
    meditation: String,
    fruit: String,
    artPath: String?,
    onDismiss: () -> Unit
) {
    val design = LocalAppDesign.current
    val p = design.palette
    val styles = LocalAppTextStyles.current
    val context = LocalContext.current
    val credit = remember(artPath) { artPath?.let { ArtCredits.of(context, it) } }
    val landscape = appWindowClass() == AppWindowClass.LandscapePhone
    if (landscape) {
        AppSheet(onDismiss = onDismiss, title = title, tag = "rosary_mystery_sheet", wide = true, contentOwnsScroll = true) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                RosarySheetColumn(Modifier.weight(1f)) {
                    if (artPath != null) {
                        val bitmap = rememberAssetBitmap(artPath, 1080)
                        val ratio = bitmap?.let { it.width.toFloat() / it.height.coerceAtLeast(1) } ?: (4f / 3f)
                        val frame = if (design.isSanctuary) Modifier.border(.75.dp, p.separator).padding(5.dp)
                            else Modifier.clip(RoundedCornerShape(12.dp))
                        Box(Modifier.align(Alignment.CenterHorizontally).aspectRatio(ratio).heightIn(max = 192.dp).then(frame)) {
                            if (bitmap != null) Image(bitmap, null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                        }
                    }
                    credit?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(listOf(it.artist, it.title, it.year).filter { it.isNotBlank() }.joinToString(" · "), style = styles.footnote, color = p.textSecondary)
                    }
                }
                RosarySheetColumn(Modifier.weight(1f)) {
                    Text(mysteryAnnouncement(lang, type, position, "").substringBefore(":"), style = styles.eyebrow, color = p.textSecondary)
                    Spacer(Modifier.height(8.dp)); Text(scriptureRef, style = styles.subhead, color = p.textSecondary)
                    Spacer(Modifier.height(12.dp)); Text(meditation, style = styles.reading, color = p.textPrimary)
                    Spacer(Modifier.height(12.dp)); Text(fruit, style = styles.callout, color = p.textPrimary)
                }
            }
        }
    } else {
    AppSheet(onDismiss = onDismiss, tag = "rosary_mystery_sheet") {
        Column(Modifier.padding(horizontal = design.spacing.gutter)) {
            if (artPath != null) {
                val bitmap = rememberAssetBitmap(artPath, 1080)
                val meta = rememberHeroMeta(artPath)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(p.glass)
                ) {
                    if (bitmap != null) {
                        Image(bitmap, null, contentScale = ContentScale.Crop, alignment = meta.alignment, modifier = Modifier.fillMaxSize())
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
            Text(
                mysteryAnnouncement(lang, type, position, "").substringBefore(":"),
                style = styles.eyebrow, color = p.textSecondary
            )
            Spacer(Modifier.height(4.dp))
            Text(title, style = styles.title1, color = p.textPrimary)
            Spacer(Modifier.height(6.dp))
            Text(scriptureRef, style = styles.subhead, color = p.textSecondary)
            Spacer(Modifier.height(16.dp))
            Text(meditation, style = styles.reading, color = p.textPrimary)
            Spacer(Modifier.height(14.dp))
            Text(fruit, style = styles.callout.copy(fontWeight = FontWeight.Medium), color = p.textPrimary)
            if (credit != null) {
                Spacer(Modifier.height(18.dp))
                Text(
                    listOf(credit.artist, credit.title, credit.year).filter { it.isNotBlank() }.joinToString(" · "),
                    style = styles.footnote, color = p.textSecondary
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    }
}

/** A run of litany lines set as call and answer, one pair to a paragraph. */
private fun litanyText(lines: List<LitanyLine>): String =
    lines.joinToString("\n\n") { "${it.call}\n    ℟ ${it.response}" }

/** A versicle or response sign in a quieter ink, then the words. */
