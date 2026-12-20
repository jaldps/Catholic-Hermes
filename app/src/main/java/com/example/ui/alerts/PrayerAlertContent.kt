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
 * phrase: the Divine Mercy chaplet's promise exactly as the Rosary screen quotes it (Diary of Saint Faustina, 687 and
 * 811), and verses copied verbatim from the bundled Bibles (Biblia Platense, Douay-Rheims-Challoner, Matos Soares),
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

    /** Every verse used, so a test can check each one against the bundled Bible files. */
    internal val VERSES: List<BundledVerse> get() = listOf(LUKE_1_38, LUKE_1_28, MARK_1_35, LUKE_24_29, LUKE_11_28, ACTS_1_14)

    /** The chaplet's own promise, word for word as RosaryScreen's MercyHourPromise shows it, with its source. */
    private fun chapletPromise(language: AppLanguage): PrayerAlertLine = when (language) {
        AppLanguage.ES -> PrayerAlertLine(
            "«Quienquiera que la rece recibirá gran misericordia a la hora de la muerte […] Defenderé como Mi propia gloria a cada alma que rece esta coronilla»",
            "Diario de Santa Faustina, 687 y 811")
        AppLanguage.EN -> PrayerAlertLine(
            "“Whoever will recite it will receive great mercy at the hour of death […] I will defend as My own glory every soul that will say this chaplet”",
            "Diary of Saint Faustina, 687 and 811")
        AppLanguage.PT -> PrayerAlertLine(
            "«Quem quer que a recite receberá grande misericórdia na hora da morte […] Defenderei como Minha própria glória cada alma que recitar este terço»",
            "Diário de Santa Faustina, 687 e 811")
    }

    /**
     * The supporting line for a reminder id (ReminderCatalog) or a devotion notice id (NoticeType.id), or null when
     * the app has no verified text for it.
     */
    fun lineFor(id: String, language: String): PrayerAlertLine? {
        val lang = AppLanguage.fromCode(language)
        if (id == "coronilla") return chapletPromise(lang)
        val verse = when {
            id.startsWith("angelus_") -> LUKE_1_38
            id == "rosary" || id == "rosary_evening" -> LUKE_1_28
            id == "morning_prayer" -> MARK_1_35
            id == "night_prayer" || id == "examen_night" -> LUKE_24_29
            id == "daily_reading" || id == "plan_day" -> LUKE_11_28
            id == "novena_day" -> ACTS_1_14
            else -> null
        } ?: return null
        return PrayerAlertLine(verse.text(lang), verse.source(lang))
    }

    /** A bundled hero image that fits the prayer; the window veils it for legibility. */
    fun backgroundFor(id: String): String = when {
        id.startsWith("angelus_") -> "heroes/mary_statue.jpg"
        id == "coronilla" -> "heroes/divine_mercy.jpg"
        id == "rosary" || id == "rosary_evening" -> "heroes/rosary_pearls.jpg"
        id == "morning_prayer" -> "heroes/sunrise_mountains.jpg"
        id == "night_prayer" || id == "examen_night" -> "heroes/church_window_light.jpg"
        id == "novena_day" -> "heroes/votive_candles.jpg"
        else -> "heroes/cathedral_dome.jpg"
    }
}
