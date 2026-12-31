package com.example.ui.alerts

import com.example.data.models.AppLanguage

/** A supporting line for the full-screen prayer alert, with the source written under it. */
data class PrayerAlertLine(val text: String, val source: String)

/** One verse of the Bibles bundled with the app, in the three languages, with its reference in each. */
internal data class BundledVerse(
    val book: String,
    val chapter: Int,
    val verse: Int,
    val es: String,
    val en: String,
    val pt: String,
    val referenceEs: String,
    val referenceEn: String,
    val referencePt: String,
) {
    fun text(language: AppLanguage): String = when (language) {
        AppLanguage.ES -> es
        AppLanguage.EN -> en
        AppLanguage.PT -> pt
    }

    /** «Lc 1,38 · Biblia Platense»: the reference and the bundled edition the words come from. */
    fun source(language: AppLanguage): String = when (language) {
        AppLanguage.ES -> "$referenceEs · ${PrayerAlertContent.EDITION_ES}"
        AppLanguage.EN -> "$referenceEn · ${PrayerAlertContent.EDITION_EN}"
        AppLanguage.PT -> "$referencePt · ${PrayerAlertContent.EDITION_PT}"
    }
}

/**
 * What the full-screen prayer alert shows besides the title and the time: a background from the works already in
 * the app, and one supporting line. Every line is text the app already carries with a known source, never a new
 * phrase: the words on the Hour of Mercy exactly as the Rosary screen quotes them (Diary of Saint Faustina, 1320),
 * and verses copied verbatim from the bundled Bibles (Biblia Platense, Douay-Rheims-Challoner, Matos Soares),
 * each with its reference. An id with no verified text shows no line.
 */
object PrayerAlertContent {
    /** Names of the bundled editions, as assets/bibles/editions.json lists them. */
    internal const val EDITION_ES = "Biblia Platense"
    internal const val EDITION_EN = "Douay-Rheims-Challoner"
    internal const val EDITION_PT = "Matos Soares"

    /** Luke 1:38, copied verbatim from the bundled Bibles (assets/bible/bible_xx.json, «luk» 1:38). */
    internal val LUKE_1_38 = BundledVerse(
        book = "luk", chapter = 1, verse = 38,
        es = "Entonces María dijo: “He aquí la esclava del Señor: Séame hecho según tu palabra”. Y el ángel la dejó.",
        en = "And Mary said: Behold the handmaid of the Lord: be it done to me according to thy word. And the angel departed from her.",
        pt = "Então Maria disse: \"Eis aqui a serva do Senhor, faça-se em mim a tua palavra.\" E o anjo afastou-se dela.",
        referenceEs = "Lc 1,38", referenceEn = "Luke 1:38", referencePt = "Lc 1,38"
    )

    /** Luke 1:28, copied verbatim from the bundled Bibles (assets/bible/bible_xx.json, «luk» 1:28). */
    internal val LUKE_1_28 = BundledVerse(
        book = "luk", chapter = 1, verse = 28,
        es = "Y entrado donde ella estaba, le dijo: “Salve, llena de gracia; el Señor es contigo”.",
        en = "And the angel being come in, said unto her: Hail, full of grace, the Lord is with thee: blessed art thou among women.",
        pt = "Entrando o anjo onde ela estava, disse-lhe: \"Deus te salve, cheia de graça; o Senhor é contigo.\"",
        referenceEs = "Lc 1,28", referenceEn = "Luke 1:28", referencePt = "Lc 1,28"
    )

    /** Mark 1:35, copied verbatim from the bundled Bibles (assets/bible/bible_xx.json, «mar» 1:35). */
    internal val MARK_1_35 = BundledVerse(
        book = "mar", chapter = 1, verse = 35,
        es = "En la madrugada, siendo aún muy de noche, se levantó, salió y fue a un lugar desierto, y se puso allí a orar.",
        en = "And rising very early, going out, he went into a desert place: and there he prayed.",
        pt = "Levantando-se muito antes de amanhecer, saiu, e foi a um lugar solitário, e lá fazia oração.",
        referenceEs = "Mc 1,35", referenceEn = "Mark 1:35", referencePt = "Mc 1,35"
    )

    /** Luke 24:29, copied verbatim from the bundled Bibles (assets/bible/bible_xx.json, «luk» 24:29). */
    internal val LUKE_24_29 = BundledVerse(
        book = "luk", chapter = 24, verse = 29,
        es = "Pero ellos le hicieron fuerza, diciendo: “Quédate con nosotros, porque es tarde, y ya ha declinado el día”. Y entró para quedarse con ellos.",
        en = "But they constrained him, saying: Stay with us, because it is towards evening and the day is now far spent. And he went in with them.",
        pt = "Mas eles o constrangeram, dizendo: \"Fica connosco, porque faz-se tarde, e o dia declina.\" Entrou para ficar com eles.",
        referenceEs = "Lc 24,29", referenceEn = "Luke 24:29", referencePt = "Lc 24,29"
    )

    /** Luke 11:28, copied verbatim from the bundled Bibles (assets/bible/bible_xx.json, «luk» 11:28). */
    internal val LUKE_11_28 = BundledVerse(
        book = "luk", chapter = 11, verse = 28,
        es = "Y Él contestó: “¡Felices más bien los que escuchan la palabra de Dios y la conservan!”",
        en = "But he said: Yea rather, blessed are they who hear the word of God and keep it.",
        pt = "Porém ele disse: \"Antes bem-aventurados aqueles que ouvem a palavra de Deus, e a põem em prática.\"",
        referenceEs = "Lc 11,28", referenceEn = "Luke 11:28", referencePt = "Lc 11,28"
    )

    /** Acts 1:14, copied verbatim from the bundled Bibles (assets/bible/bible_xx.json, «act» 1:14). */
    internal val ACTS_1_14 = BundledVerse(
        book = "act", chapter = 1, verse = 14,
        es = "Todos ellos perseveraban unánimes en oración, con las mujeres, con María, la madre de Jesús, y con los hermanos de Este.",
        en = "All these were persevering with one mind in prayer with the women, and Mary the mother of Jesus, and with his brethren.",
        pt = "Todos estes perseveravam unânimemente em oração, com as mulheres e com Maria, Mãe de Jesus, e com os irmãos dele.",
        referenceEs = "Hch 1,14", referenceEn = "Acts 1:14", referencePt = "At 1,14"
    )

    /** Acts 2:42, copied verbatim from the bundled Bibles (assets/bible/bible_xx.json, «act» 2:42). */
    internal val ACTS_2_42 = BundledVerse(
        book = "act", chapter = 2, verse = 42,
        es = "Ellos perseveraban en la doctrina de los apóstoles y en la comunión, en la fracción del pan y en las oraciones.",
        en = "And they were persevering in the doctrine of the apostles and in the communication of the breaking of bread and in prayers.",
        pt = "Perseveravam na doutrina dos Apóstolos, nas reuniões comuns, na fracção do pão e nas orações.",
        referenceEs = "Hch 2,42", referenceEn = "Acts 2:42", referencePt = "At 2,42"
    )

    /** Every verse used, so a test can check each one against the bundled Bible files. */
    internal val VERSES: List<BundledVerse> get() = listOf(LUKE_1_38, LUKE_1_28, MARK_1_35, LUKE_24_29, LUKE_11_28, ACTS_1_14, ACTS_2_42)

    /**
     * The Lord's words on three o'clock, the Hour of Mercy (Diary of Saint Faustina, 1320). One text for the chaplet's
     * window and for the promises card of the Rosary screen.
     */
    internal fun mercyHour(language: AppLanguage): PrayerAlertLine = when (language) {
        AppLanguage.ES -> PrayerAlertLine(
            "«A las tres de la tarde implora Mi misericordia, especialmente para los pecadores; y aunque sea por un brevísimo momento, sumérgete en Mi Pasión, particularmente en Mi abandono en el momento de la agonía. Esta es la hora de la gran misericordia para todo el mundo. Te permitiré penetrar en Mi tristeza mortal. En esta hora no negaré nada al alma que Me pida por los méritos de Mi Pasión»",
            "Diario de Santa Faustina, 1320")
        AppLanguage.EN -> PrayerAlertLine(
            "“At three o’clock, implore My mercy, especially for sinners; and, if only for a brief moment, immerse yourself in My Passion, particularly in My abandonment at the moment of agony. This is the hour of great mercy for the whole world. I will allow you to enter into My mortal sorrow. In this hour I will refuse nothing to the soul that makes a request of Me in virtue of My Passion”",
            "Diary of Saint Faustina, 1320")
        AppLanguage.PT -> PrayerAlertLine(
            "«Às três horas da tarde implora a Minha misericórdia, especialmente para os pecadores e, ao menos por um breve momento, aprofunda-te na Minha Paixão, particularmente no Meu desamparo no momento da agonia. Esta é a hora da grande misericórdia para o mundo inteiro. […] Nesta hora nada negarei à alma que Me pedir pelos méritos da Minha Paixão»",
            "Diário de Santa Faustina, 1320")
    }

    /** What the Diary promises to whoever prays the chaplet at any hour (687 and 811, which speaks of the hour of death). */
    internal fun chapletPromises(language: AppLanguage): PrayerAlertLine = when (language) {
        AppLanguage.ES -> PrayerAlertLine("«Quienquiera que la rece recibirá gran misericordia a la hora de la muerte» (687)\n\n«Defenderé como Mi gloria a cada alma que rece esta coronilla en la hora de la muerte» (811)",
            "Diario de Santa Faustina, 687 y 811")
        AppLanguage.EN -> PrayerAlertLine("“Whoever will recite it will receive great mercy at the hour of death” (687)\n\n“At the hour of their death, I defend as My own glory every soul that will say this chaplet” (811)",
            "Diary of Saint Faustina, 687 and 811")
        AppLanguage.PT -> PrayerAlertLine("«Quem quer que a recite receberá grande misericórdia na hora da morte» (687)\n\n«Defendo toda alma que recitar esse terço na hora da morte, como se fosse a Minha própria glória» (811)",
            "Diário de Santa Faustina, 687 e 811")
    }

    private val CLOCK = Regex("^\\s*(\\d{1,2})\\D\\d{2}\\s*(.*)$")

    /** Whether [timeLabel], as the clock writes it (15:00, 3:00 PM, 3:00 p. m.), is in the hour that begins at three. */
    internal fun isHourOfMercy(timeLabel: String): Boolean {
        val (hour, half) = CLOCK.find(timeLabel)?.destructured ?: return false
        return hour.toInt() == 15 || hour.toInt() == 3 && half.contains("p", ignoreCase = true)
    }

    /**
     * The supporting line for a reminder id (ReminderCatalog) or a devotion notice id (NoticeType.id), or null when
     * the app has no verified text for it.
     */
    fun lineFor(id: String, language: String, timeLabel: String = "15:00"): PrayerAlertLine? {
        val lang = AppLanguage.fromCode(language)
        // «At three o'clock… in this hour»: only then. At another time, the chaplet's own promises.
        if (id == "coronilla") return if (isHourOfMercy(timeLabel)) mercyHour(lang) else chapletPromises(lang)
        val verse = when {
            id.startsWith("angelus_") -> LUKE_1_38
            id == "rosary" || id == "rosary_evening" -> LUKE_1_28
            id == "morning_prayer" -> MARK_1_35
            id == "night_prayer" || id == "examen_night" -> LUKE_24_29
            id == "daily_reading" || id == "plan_day" -> LUKE_11_28
            id == "novena_day" -> ACTS_1_14
            id == "mass_today" -> ACTS_2_42
            else -> null
        } ?: return null
        return PrayerAlertLine(verse.text(lang), verse.source(lang))
    }

    /** What the picture must keep when the screen cuts it: the beads at one side, the Lord's face at the top. */
    fun focusOf(id: String): androidx.compose.ui.Alignment = when (id) {
        "rosary", "rosary_evening" -> androidx.compose.ui.BiasAlignment(-0.58f, -0.4f)
        "coronilla" -> androidx.compose.ui.BiasAlignment(0f, -1f)
        else -> androidx.compose.ui.Alignment.Center
    }

    /** A bundled hero image that fits the prayer; the window veils it for legibility. */
    fun backgroundFor(id: String): String = when {
        id.startsWith("angelus_") -> "heroes/mary_statue.jpg"
        id == "coronilla" -> "heroes/divine_mercy.jpg"
        id == "rosary" || id == "rosary_evening" -> "heroes/rosary_pearls.jpg"
        id == "morning_prayer" -> "heroes/sunrise_mountains.jpg"
        id == "night_prayer" || id == "examen_night" -> "heroes/church_window_light.jpg"
        id == "novena_day" -> "heroes/votive_candles.jpg"
        id == "mass_today" -> "heroes/mysteries/luminous_5_eucharist.jpg"
        else -> "heroes/cathedral_dome.jpg"
    }
}
