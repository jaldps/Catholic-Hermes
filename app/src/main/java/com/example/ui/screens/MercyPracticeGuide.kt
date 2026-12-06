package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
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
import com.example.ui.design.AppTextButton
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

internal enum class MercyPractice { NOVENA, CHAPLET }

internal val mercyPracticeTitle = LocalizedText("Cómo se reza", "How to pray", "Como rezar")

private val novenaDays = listOf(
    1210 to LocalizedText("Toda la humanidad, en especial los pecadores", "All humanity, especially sinners", "Toda a humanidade, especialmente os pecadores"),
    1212 to LocalizedText("Sacerdotes y personas consagradas", "Priests and religious", "Sacerdotes e religiosos"),
    1214 to LocalizedText("Las almas devotas y fieles", "Devout and faithful souls", "As almas devotas e fiéis"),
    1216 to LocalizedText("Quienes todavía no conocen a Jesús", "Those who do not yet know Jesus", "Quem ainda não conhece Jesus"),
    1218 to LocalizedText("Quienes están separados de la unidad de la Iglesia", "Those separated from the unity of the Church", "Quem está separado da unidade da Igreja"),
    1220 to LocalizedText("Las almas mansas y humildes, y los niños pequeños", "Meek and humble souls, and little children", "As almas mansas e humildes e as crianças pequenas"),
    1224 to LocalizedText("Quienes veneran y alaban la Divina Misericordia", "Those who honour and praise Divine Mercy", "Quem venera e louva a Divina Misericórdia"),
    1226 to LocalizedText("Las almas del purgatorio", "The souls in purgatory", "As almas do purgatório"),
    1228 to LocalizedText("Las almas tibias", "Lukewarm souls", "As almas tíbias")
)

@Composable
internal fun MercyPracticeGuide(language: AppLanguage, practice: MercyPractice, modifier: Modifier = Modifier) {
    val styles = LocalAppTextStyles.current
    val palette = LocalAppDesign.current.palette
    val uri = LocalUriHandler.current
    fun tr(es: String, en: String, pt: String) = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }
    val diary = tr("Diario", "Diary", "Diário")
    val decree = tr(
        "https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_sp.html",
        "https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_en.html",
        "https://www.vatican.va/roman_curia/tribunals/apost_penit/documents/rc_trib_appen_doc_20020629_decree-ii_po.html"
    )
    Column(modifier.fillMaxWidth().testTag("mercy_how_to_${practice.name.lowercase()}"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (practice == MercyPractice.NOVENA) {
            Text(tr(
                "Empieza el Viernes Santo y reza nueve días, hasta el sábado anterior al Domingo de la Divina Misericordia. Cada día ofrece la intención y reza la novena ($diary 1209–1229). Puedes añadir la Coronilla.",
                "Start on Good Friday and pray for nine days, through the Saturday before Divine Mercy Sunday. Offer each day's intention and pray the novena ($diary 1209–1229). You can also pray the Chaplet.",
                "Comece na Sexta-feira Santa e reze por nove dias, até o sábado anterior ao Domingo da Divina Misericórdia. Ofereça a intenção de cada dia e reze a novena ($diary 1209–1229). Você também pode rezar o Terço."
            ), style = styles.body, color = palette.textPrimary)
            Text(tr("Intenciones de cada día", "Daily intentions", "Intenções de cada dia"),
                style = styles.headline, color = palette.textPrimary, modifier = Modifier.semantics { heading() })
            novenaDays.forEachIndexed { index, (number, intention) ->
                val day = tr("Día ${index + 1}", "Day ${index + 1}", "Dia ${index + 1}")
                Text("$day · ${intention.get(language)} · $diary $number", style = styles.callout,
                    color = palette.textPrimary, modifier = Modifier.testTag("mercy_intention_${index + 1}"))
            }
        } else {
            Text(mercyPracticeTitle.get(language), style = styles.headline, color = palette.textPrimary,
                modifier = Modifier.semantics { heading() })
            listOf(
                tr("Al comenzar, reza un Padre Nuestro, un Ave María y el Credo de los Apóstoles ($diary 476).",
                    "Begin with one Our Father, one Hail Mary and the Apostles’ Creed ($diary 476).",
                    "Comece com um Pai-Nosso, uma Ave-Maria e o Credo dos Apóstolos ($diary 476)."),
                tr("En cada cuenta grande, ofrece al Padre el Cuerpo, la Sangre, el Alma y la Divinidad de Jesús. En las diez cuentas pequeñas, pide misericordia por su Pasión para nosotros y para el mundo entero. Repite en cinco decenas ($diary 475–476).",
                    "On each large bead, offer the Body, Blood, Soul and Divinity of Jesus to the Father. On the ten small beads, ask for mercy on us and the whole world through his Passion. Repeat for five decades ($diary 475–476).",
                    "Em cada conta grande, ofereça ao Pai o Corpo, o Sangue, a Alma e a Divindade de Jesus. Nas dez contas pequenas, peça misericórdia por sua Paixão para nós e para o mundo inteiro. Repita por cinco dezenas ($diary 475–476)."),
                tr("Al final, reza tres veces «Santo Dios, Santo Fuerte, Santo Inmortal» con su súplica de misericordia ($diary 476).",
                    "To close, pray ‘Holy God, Holy Mighty One, Holy Immortal One’ with its plea for mercy three times ($diary 476).",
                    "Ao terminar, reze três vezes «Deus Santo, Deus Forte, Deus Imortal» com a súplica de misericórdia ($diary 476)."),
                tr("A las tres de la tarde, recuerda la Pasión de Jesús y pide misericordia, especialmente por los pecadores ($diary 1320). Si tus deberes lo permiten, haz el vía crucis. También puedes visitar el Santísimo o recogerte un momento donde estés ($diary 1572).",
                    "At three in the afternoon, remember the Passion of Jesus and ask for mercy, especially for sinners ($diary 1320). If your duties permit, pray the Stations of the Cross. You may also visit the Blessed Sacrament or pray for a moment wherever you are ($diary 1572).",
                    "Às três da tarde, recorde a Paixão de Jesus e peça misericórdia, especialmente pelos pecadores ($diary 1320). Se suas responsabilidades permitirem, reze a via-sacra. Você também pode visitar o Santíssimo ou rezar por um momento onde estiver ($diary 1572).")
            ).forEach { Text(it, style = styles.body, color = palette.textPrimary) }
        }
        if (practice == MercyPractice.CHAPLET) {
            Text(tr(
                "Para la novena de coronillas, del Viernes Santo al sábado antes de la Fiesta: «En esta novena concederé a las almas toda clase de gracias» ($diary 796). Palabras de Jesús según santa Faustina, en una revelación privada.",
                "For the novena of chaplets, from Good Friday to the Saturday before the Feast: ‘In this novena I will grant souls every kind of grace’ ($diary 796). Words of Jesus as recorded by Saint Faustina in a private revelation.",
                "Para a novena de terços, da Sexta-feira Santa ao sábado antes da Festa: «Nesta novena concederei às almas toda espécie de graças» ($diary 796). Palavras de Jesus registradas por santa Faustina em uma revelação privada."
            ), style = styles.footnote, color = palette.textSecondary)
            Text(tr(
                "«Te permitiré penetrar en Mi tristeza mortal» ($diary 1320). Palabras de Jesús según santa Faustina, en una revelación privada.",
                "‘I will let you enter into My mortal sorrow’ ($diary 1320). Words of Jesus as recorded by Saint Faustina in a private revelation.",
                "«Eu lhe permitirei penetrar em Minha tristeza mortal» ($diary 1320). Palavras de Jesus registradas por santa Faustina em uma revelação privada."
            ), style = styles.footnote, color = palette.textSecondary)
        }
        Text(tr("Domingo de la Divina Misericordia", "Divine Mercy Sunday", "Domingo da Divina Misericórdia"),
            style = styles.headline, color = palette.textPrimary, modifier = Modifier.semantics { heading() })
        Text(tr(
            "En el segundo domingo de Pascua, participa en una práctica de piedad en honor de la Divina Misericordia en una iglesia u oratorio. También puedes rezar ante el Santísimo el Padre Nuestro y el Credo, con una invocación a Jesús misericordioso. Para la indulgencia plenaria se requieren confesión, comunión, oración por las intenciones del Papa y desapego de todo pecado, incluso venial.",
            "On the Second Sunday of Easter, take part in a prayer or devotion in honour of Divine Mercy in a church or oratory. You may also say the Our Father and Creed before the Blessed Sacrament, with an invocation to merciful Jesus. A plenary indulgence also requires Confession, Communion, prayer for the Pope’s intentions and detachment from all sin, even venial sin.",
            "No segundo domingo da Páscoa, participe de uma prática de piedade em honra da Divina Misericórdia em uma igreja ou oratório. Você também pode rezar diante do Santíssimo o Pai-Nosso e o Credo, com uma invocação a Jesus misericordioso. Para a indulgência plenária são necessárias Confissão, Comunhão, oração pelas intenções do Papa e desapego de todo pecado, mesmo venial."
        ), style = styles.body, color = palette.textPrimary)
        Text(tr(
            "Si ese día no puedes acudir por una causa justa, reza esas oraciones ante una imagen de Jesús misericordioso. Si tampoco puedes hacerlo, únete con la intención a quienes cumplen la obra y ofrece a Dios una oración y tus sufrimientos. Procura estar libre de todo apego al pecado y cumplir las tres condiciones habituales en cuanto te sea posible.",
            "If on that day you cannot attend for a just reason, say those prayers before an image of merciful Jesus. If even that is impossible, unite yourself in intention to those carrying out the devotion and offer God a prayer and your sufferings. Seek to be free of all attachment to sin and to fulfil the three usual conditions as soon as you can.",
            "Se nesse dia você não puder comparecer por um motivo justo, reze essas orações diante de uma imagem de Jesus misericordioso. Se nem isso for possível, una-se em intenção aos que cumprem a obra e ofereça a Deus uma oração e seus sofrimentos. Procure estar livre de todo apego ao pecado e cumprir as três condições habituais assim que for possível."
        ), style = styles.body, color = palette.textPrimary)
        AppTextButton(
            tr("Leer el decreto (2002)", "Read the decree (2002)", "Ler o decreto (2002)"),
            { uri.openUri(decree) }, Modifier.testTag("mercy_indulgence_decree"),
            trailingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
            externalDestinationDescription = tr("Se abre en el navegador", "Opens in the browser", "Abre no navegador")
        )
    }
}
