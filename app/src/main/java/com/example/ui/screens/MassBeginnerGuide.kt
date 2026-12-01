package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.ui.design.AppDivider
import com.example.ui.design.AppListGroup
import com.example.ui.design.AppListRow
import com.example.ui.design.AppSheet
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

internal fun massBeginnerGuideTitle(language: AppLanguage): String =
    LocalizedText("Cómo seguir la Misa", "How to follow Mass", "Como acompanhar a Missa").get(language)

@Composable
internal fun MassBeginnerGuide(language: AppLanguage, onDismiss: () -> Unit) {
    val design = LocalAppDesign.current
    val uriHandler = LocalUriHandler.current

    AppSheet(onDismiss = onDismiss, title = massBeginnerGuideTitle(language), tag = "mass_beginner_guide") {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(design.spacing.cardGap)
        ) {
            MassGuideBlock(beforeMass, language, Modifier.padding(horizontal = design.spacing.gutter, vertical = 4.dp))

            AppListGroup {
                massParts.forEachIndexed { index, part ->
                    if (index > 0) AppDivider()
                    MassGuideBlock(
                        part,
                        language,
                        Modifier.padding(horizontal = design.spacing.cardPadding, vertical = 16.dp)
                    )
                }
            }

            MassGuideBlock(communion, language, Modifier.padding(horizontal = design.spacing.gutter, vertical = 4.dp))

            AppListGroup {
                AppListRow(
                    title = orderSource.title.get(language),
                    trailingText = "↗",
                    showsNavigationAffordance = false,
                    onClick = { runCatching { uriHandler.openUri(orderSource.url.get(language)) } },
                    modifier = Modifier.testTag("mass_guide_order_source")
                )
                AppListRow(
                    title = communionSource.title.get(language),
                    trailingText = "↗",
                    showsNavigationAffordance = false,
                    onClick = { runCatching { uriHandler.openUri(communionSource.url.get(language)) } },
                    modifier = Modifier.testTag("mass_guide_communion_source")
                )
            }
        }
    }
}

@Composable
private fun MassGuideBlock(block: MassGuideText, language: AppLanguage, modifier: Modifier = Modifier) {
    val palette = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(block.title.get(language), style = styles.headline, color = palette.textPrimary,
            modifier = Modifier.semantics { heading() })
        Text(block.body.get(language), style = styles.subhead, color = palette.textSecondary)
    }
}

private data class MassGuideText(val title: LocalizedText, val body: LocalizedText)

private val beforeMass = MassGuideText(
    LocalizedText("Antes de la Misa", "Before Mass", "Antes da Missa"),
    LocalizedText(
        "Esta guía breve acompaña la Misa del rito romano. Si la parroquia ofrece una hoja para seguir la celebración (en algunos lugares, «Hojita Domingo»), suele estar cerca de la entrada. Los textos y las posturas pueden variar según el lugar y la celebración. Acompaña a la asamblea según tus posibilidades.",
        "Use this short guide alongside Mass in the Roman Rite. Look near the entrance for a Sunday missalette or worship leaflet if the parish provides one. Texts and postures can vary by place and celebration. Follow the congregation as you are able.",
        "Este guia breve ajuda a acompanhar a Missa do rito romano. Se a paróquia oferecer um folheto da Missa, procure perto da entrada. Os textos e as posturas podem variar conforme o lugar e a celebração. Acompanhe a assembleia conforme suas possibilidades."
    )
)

private val massParts = listOf(
    MassGuideText(
        LocalizedText("Ritos iniciales", "Introductory Rites", "Ritos iniciais"),
        LocalizedText(
            "La Misa comienza con la entrada y el saludo. Solemos ponernos de pie para el canto de entrada. Las primeras oraciones nos preparan para escuchar la Palabra de Dios.",
            "Mass starts with the entrance and greeting. We usually stand for the entrance song. The opening prayers prepare us to hear God’s word.",
            "A Missa começa com a entrada e a saudação. Em geral, ficamos de pé para o canto de entrada. As primeiras orações nos preparam para ouvir a Palavra de Deus."
        )
    ),
    MassGuideText(
        LocalizedText("Liturgia de la Palabra", "Liturgy of the Word", "Liturgia da Palavra"),
        LocalizedText(
            "Escuchamos las lecturas de la Biblia y respondemos al salmo. Nos ponemos de pie para el Evangelio y nos sentamos para la homilía, que nos ayuda a vivir lo que acabamos de escuchar. Los domingos y solemnidades se suele rezar el Credo.",
            "We listen to readings from the Bible and join in the psalm response. We stand for the Gospel and sit for the homily, which helps us live what we have heard. On Sundays and solemnities we usually say the Creed.",
            "Ouvimos as leituras da Bíblia e respondemos ao salmo. Ficamos de pé para o Evangelho e nos sentamos para a homilia, que nos ajuda a viver o que ouvimos. Nos domingos e nas solenidades, costuma-se rezar o Credo."
        )
    ),
    MassGuideText(
        LocalizedText("Liturgia eucarística", "Liturgy of the Eucharist", "Liturgia eucarística"),
        LocalizedText(
            "Se llevan el pan y el vino al altar. En la plegaria eucarística damos gracias a Dios y, en la consagración, el pan y el vino se convierten en el Cuerpo y la Sangre de Cristo. Después rezamos el Padrenuestro y llega el momento de la Comunión.",
            "Bread and wine are brought to the altar. In the Eucharistic Prayer we give thanks to God, and at the consecration the bread and wine become Christ’s Body and Blood. Then we pray the Lord’s Prayer before Communion.",
            "O pão e o vinho são levados ao altar. Na Oração Eucarística, damos graças a Deus e, na consagração, o pão e o vinho se tornam o Corpo e o Sangue de Cristo. Depois rezamos o Pai-Nosso antes da Comunhão."
        )
    ),
    MassGuideText(
        LocalizedText("Ritos de conclusión", "Concluding Rites", "Ritos finais"),
        LocalizedText(
            "Recibimos la bendición final. La despedida nos envía a vivir lo que hemos celebrado.",
            "We receive the final blessing. The dismissal sends us out to live what we have celebrated.",
            "Recebemos a bênção final. A despedida nos envia a viver o que celebramos."
        )
    )
)

private val communion = MassGuideText(
    LocalizedText("Quién puede comulgar", "Who can receive Communion", "Quem pode comungar"),
    LocalizedText(
        "Por regla general, comulgan los católicos debidamente preparados, en estado de gracia y observando el ayuno eucarístico. Si sabes que has cometido un pecado grave, normalmente debes confesarte antes de comulgar. Si no vas a comulgar o tienes dudas, puedes permanecer en tu lugar y rezar. Un sacerdote puede orientarte.",
        "As a general rule, Communion is for Catholics who are properly prepared, in a state of grace and observing the Eucharistic fast. If you are aware of a grave sin, you ordinarily need to go to Confession before receiving. If you are unsure or are not receiving, you are welcome to stay in your place and pray. A priest can help you decide.",
        "Em geral, comungam os católicos devidamente preparados, em estado de graça e observando o jejum eucarístico. Quem tem consciência de um pecado grave normalmente deve se confessar antes de comungar. Se tiver dúvidas ou se não for comungar, você pode ficar no seu lugar e rezar. Um sacerdote pode orientar você."
    )
)

private data class MassGuideSource(val title: LocalizedText, val url: LocalizedText)

// General Instruction of the Roman Missal, chapter II, §§ 27–90.
private val orderSource = MassGuideSource(
    LocalizedText("Estructura de la Misa", "Order of Mass", "Estrutura da Missa"),
    LocalizedText(
        "https://www.vatican.va/content/dam/wss/roman_curia/congregations/ccdds/documents/rc_con_ccdds_doc_20030317_ordinamento-messale_sp.html",
        "https://www.usccb.org/prayer-and-worship/the-mass/order-of-mass",
        "https://liturgia.pt/docs/igmr_21.php"
    )
)

// Compendium of the Catechism of the Catholic Church, §§ 291 and 293.
private val communionSource = MassGuideSource(
    LocalizedText("Comunión en el Catecismo", "Communion in the Catechism", "Comunhão no Catecismo"),
    LocalizedText(
        "https://www.vatican.va/content/dam/wss/archive/compendium_ccc/documents/archive_2005_compendium-ccc_sp.html",
        "https://www.vatican.va/content/dam/wss/archive/compendium_ccc/documents/archive_2005_compendium-ccc_en.html",
        "https://www.vatican.va/content/dam/wss/archive/compendium_ccc/documents/archive_2005_compendium-ccc_po.html"
    )
)
