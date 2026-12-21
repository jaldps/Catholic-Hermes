package com.example.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.ui.design.AppSheet
import com.example.ui.theme.LocalAppDesign
import com.example.ui.theme.LocalAppTextStyles

/**
 * C03 of docs/projects/vida-catolica: what a precept or penance line on Home means for the Latin Church, from the Code
 * of Canon Law (cc. 1246–1253), in catechetical words. It explains the general law and its local adaptations; it never
 * tells a person what applies to them, asks for age or health, or records anything.
 * Source: Codex Iuris Canonici (1983), Book IV, Part III, Title II, Chapters I–II, vatican.va.
 */
internal object ChurchDiscipline {
    val title = LocalizedText(
        "Precepto y penitencia en la Iglesia latina",
        "Holy days and penance in the Latin Church",
        "Preceito e penitência na Igreja latina"
    )
    /** Heading to body, in reading order. */
    val sections: List<Pair<LocalizedText, LocalizedText>> = listOf(
        LocalizedText("Domingo y fiestas de precepto (cc. 1246–1248)", "Sundays and holy days of obligation (cann. 1246–1248)", "Domingo e festas de preceito (cân. 1246–1248)") to LocalizedText(
            "El domingo es el primer día de precepto. El código añade diez fiestas, pero la conferencia episcopal puede suprimir alguna o trasladarla al domingo con la aprobación de la Santa Sede. Ese día se participa en la Misa y se evita el trabajo que impide el culto a Dios, la alegría del día del Señor y el descanso. Cumple quien participa en la Misa, en cualquier rito católico, el mismo día o la tarde anterior.",
            "Sunday is the primary holy day of obligation. The Code adds ten feasts, but the bishops' conference may suppress some or move them to Sunday with the approval of the Holy See. On that day the faithful take part in Mass and avoid work that hinders the worship of God, the joy of the Lord's day and rest. Taking part in Mass in any Catholic rite, on the day itself or the evening before, fulfils it.",
            "O domingo é o primeiro dia de preceito. O código acrescenta dez festas, mas a conferência episcopal pode suprimir alguma ou transferi-la para o domingo com a aprovação da Santa Sé. Nesse dia participa-se da Missa e evita-se o trabalho que impede o culto a Deus, a alegria do dia do Senhor e o descanso. Cumpre quem participa da Missa, em qualquer rito católico, no próprio dia ou na tarde anterior."
        ),
        LocalizedText("Días de penitencia (cc. 1249–1251)", "Days of penance (cann. 1249–1251)", "Dias de penitência (cân. 1249–1251)") to LocalizedText(
            "Todos los fieles, cada uno a su modo, están obligados por ley divina a hacer penitencia. Son días penitenciales todos los viernes del año y el tiempo de Cuaresma. Los viernes se guarda abstinencia de carne, o de otro alimento que determine la conferencia episcopal, salvo que caiga una solemnidad. El Miércoles de Ceniza y el Viernes Santo son días de ayuno y abstinencia.",
            "The divine law binds all the faithful to do penance, each in their own way. Every Friday of the year and the season of Lent are penitential days. On Fridays the faithful abstain from meat, or from another food set by the bishops' conference, unless a solemnity falls on that day. Ash Wednesday and Good Friday are days of fasting and abstinence.",
            "Todos os fiéis, cada um a seu modo, estão obrigados por lei divina a fazer penitência. São dias penitenciais todas as sextas-feiras do ano e o tempo da Quaresma. Às sextas-feiras guarda-se abstinência de carne, ou de outro alimento que a conferência episcopal determine, salvo quando cai uma solenidade. A Quarta-feira de Cinzas e a Sexta-feira Santa são dias de jejum e abstinência."
        ),
        LocalizedText("Edades y normas del país (cc. 1252–1253)", "Ages and national norms (cann. 1252–1253)", "Idades e normas do país (cân. 1252–1253)") to LocalizedText(
            "La abstinencia obliga desde los 14 años cumplidos. El ayuno, desde la mayoría de edad hasta que se hayan cumplido 59 años. Pastores y padres cuidan de que los menores aprendan el sentido de la penitencia. La conferencia episcopal puede concretar cómo se cumplen y sustituir, en todo o en parte, el ayuno y la abstinencia por otras formas de penitencia, sobre todo obras de caridad y prácticas de piedad.",
            "Abstinence binds from the completed age of 14. Fasting binds from the age of majority until the beginning of one's 60th year. Pastors and parents see that minors learn the meaning of penance. The bishops' conference may set how these are kept and replace fasting and abstinence, wholly or in part, with other forms of penance, above all works of charity and exercises of piety.",
            "A abstinência obriga a partir dos 14 anos completos. O jejum, da maioridade até completar 59 anos. Pastores e pais cuidam de que os menores aprendam o sentido da penitência. A conferência episcopal pode determinar como se cumprem e substituir, total ou parcialmente, o jejum e a abstinência por outras formas de penitência, sobretudo obras de caridade e práticas de piedade."
        )
    )
    val closing = LocalizedText(
        "Es una orientación general, no una indicación para tu caso: la salud u otra necesidad pueden excusar. Si dudas, pregunta a tu párroco. La app no guarda tu edad ni tu salud y no cuenta un aviso ignorado como una falta.",
        "This is general guidance, not a ruling for your case: health or other necessity may excuse. If in doubt, ask your parish priest. The app keeps neither your age nor your health and never counts an ignored reminder as a fault.",
        "É uma orientação geral, não uma indicação para o seu caso: a saúde ou outra necessidade podem dispensar. Na dúvida, pergunte ao seu pároco. O app não guarda sua idade nem sua saúde e não conta um aviso ignorado como falta."
    )
}

@Composable
internal fun ChurchDisciplineSheet(language: AppLanguage, onDismiss: () -> Unit) {
    val p = LocalAppDesign.current.palette
    val styles = LocalAppTextStyles.current
    AppSheet(onDismiss = onDismiss, title = ChurchDiscipline.title.get(language), tag = "church_discipline_sheet") {
        ChurchDiscipline.sections.forEach { (heading, body) ->
            Text(heading.get(language), style = styles.headline, color = p.textPrimary, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(6.dp))
            Text(body.get(language), style = styles.body, color = p.textPrimary)
            Spacer(Modifier.height(16.dp))
        }
        Text(ChurchDiscipline.closing.get(language), style = styles.footnote, color = p.textSecondary)
    }
}
