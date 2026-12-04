package com.example.data.repository

import com.example.data.models.AppLanguage
import com.example.data.models.LocalizedText
import com.example.data.models.RosaryMysteryType

internal data class RosaryMysteryReflection(
    val quote: LocalizedText,
    val sourceTitle: LocalizedText,
    val author: LocalizedText,
    val reference: String,
    private val sourcePath: String
) {
    fun sourceUrl(language: AppLanguage): String =
        "https://www.vatican.va/content/" + sourcePath.replace("{language}", language.code)
}

private val francis = LocalizedText("Papa Francisco", "Pope Francis", "Papa Francisco")
private val benedict = LocalizedText("Benedicto XVI", "Benedict XVI", "Bento XVI")

// Brief verbatim excerpts of the Holy See's texts. Within each group, the list follows
// the canonical order of the mysteries as represented by RosaryDecade.number (1 to 5).
private val reflections = mapOf(
    RosaryMysteryType.JOYFUL to listOf(
        RosaryMysteryReflection(
            quote = LocalizedText(
                "la valentía de María, que dijo “sí” a Dios",
                "the courage of Mary who said “Yes” to God",
                "a coragem de Maria, que disse “sim” a Deus"
            ),
            sourceTitle = LocalizedText("Ángelus", "Angelus", "Angelus"),
            author = francis,
            reference = "2022-12-08",
            sourcePath = "francesco/{language}/angelus/2022/documents/20221208-angelus.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "María procede con el paso rápido de quien tiene el corazón y la vida llenos de Dios",
                "Mary proceeds with the quick step of one whose heart and life are full of God",
                "Maria prossegue com o passo rápido de alguém cujo coração e vida estão cheios de Deus"
            ),
            sourceTitle = LocalizedText("Ángelus", "Angelus", "Angelus"),
            author = francis,
            reference = "2021-12-19",
            sourcePath = "francesco/{language}/angelus/2021/documents/papa-francesco_angelus_20211219.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "Y allí está Dios, en la pequeñez",
                "That is where God is, in littleness",
                "E ali está Deus, na pequenez"
            ),
            sourceTitle = LocalizedText("Homilía de Nochebuena", "Christmas Eve homily", "Homilia da noite de Natal"),
            author = francis,
            reference = "2021-12-24",
            sourcePath = "francesco/{language}/homilies/2021/documents/20211224-omelia-natale.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "en el Niño Jesús ve con sus ojos la salvación obrada por Dios",
                "sees with his own eyes in the Child Jesus the redemption of God",
                "no Menino Jesus vê com os seus olhos a salvação realizada por Deus"
            ),
            sourceTitle = LocalizedText("Ángelus · Presentación del Señor", "Angelus · Presentation of the Lord", "Angelus · Apresentação do Senhor"),
            author = francis,
            reference = "2020-02-02",
            sourcePath = "francesco/{language}/angelus/2020/documents/papa-francesco_angelus_20200202.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "En este episodio el adolescente Jesús se nos presenta lleno de celo por Dios y por el templo",
                "In this episode the boy Jesus appears to us full of zeal for God and for the Temple",
                "Neste episódio o jovem Jesus demonstra-se cheio de zelo por Deus e pelo Templo"
            ),
            sourceTitle = LocalizedText("Ángelus · Sagrada Familia", "Angelus · Holy Family", "Angelus · Sagrada Família"),
            author = benedict,
            reference = "2009-12-27",
            sourcePath = "benedict-xvi/{language}/angelus/2009/documents/hf_ben-xvi_ang_20091227.html"
        ),
    ),
    RosaryMysteryType.SORROWFUL to listOf(
        RosaryMysteryReflection(
            quote = LocalizedText(
                "Jesús, en el monte de los Olivos, reconduce la voluntad humana al «sí» pleno a Dios",
                "On the Mount of Olives, Jesus brings the human will back to the unreserved “yes” to God",
                "No Monte das oliveiras, Jesus restitui a vontade humana ao «sim» completo a Deus"
            ),
            sourceTitle = LocalizedText("Audiencia general · Jesús en Getsemaní", "General Audience · Jesus at Gethsemane", "Audiência geral · Jesus no Getsémani"),
            author = benedict,
            reference = "2012-02-01",
            sourcePath = "benedict-xvi/{language}/audiences/2012/documents/hf_ben-xvi_aud_20120201.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "pensemos en las bofetadas, en los golpes, en la flagelación",
                "let us think of the slaps and beatings, the flogging",
                "pensemos nas bofetadas, nas pancadas, na flagelação"
            ),
            sourceTitle = LocalizedText("Homilía del Domingo de Ramos", "Palm Sunday homily", "Homilia do Domingo de Ramos"),
            author = francis,
            reference = "2023-04-02",
            sourcePath = "francesco/{language}/homilies/2023/documents/20230402-omelia-palme.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "entra para recibir una corona de espinas, una caña, un manto de púrpura: su realeza será objeto de burla",
                "He enters to receive a crown of thorns, a staff, a purple robe: his kingship becomes an object of derision",
                "entra para receber uma coroa de espinhos, uma cana, um manto de púrpura (a sua realeza será objecto de ludíbrio)"
            ),
            sourceTitle = LocalizedText("Homilía del Domingo de Ramos", "Palm Sunday homily", "Homilia do Domingo de Ramos"),
            author = francis,
            reference = "2013-03-24",
            sourcePath = "francesco/{language}/homilies/2013/documents/papa-francesco_20130324_palme.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "es tu abajamiento hacia aquellos que has amado, hacia el mundo que Dios ama",
                "It is also your descent towards those whom you loved, towards this world that God loves",
                "É a vossa descida em direção àqueles que amastes, ao mundo amado por Deus"
            ),
            sourceTitle = LocalizedText("Vía Crucis · II estación", "Way of the Cross · Second Station", "Via-Sacra · II estação"),
            author = francis,
            reference = "2025-04-18",
            sourcePath = "francesco/{language}/speeches/2025/april/documents/20250418-via-crucis.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "en la cruz Jesús es el intercesor absoluto: reza por los otros, reza por todos",
                "on the cross, Jesus is the absolute intercessor. He prays for others. He prays for everyone",
                "na cruz Jesus é o intercessor absoluto: reza pelos outros, reza por todos"
            ),
            sourceTitle = LocalizedText("Audiencia general · La oración pascual de Jesús", "General Audience · The Paschal prayer of Jesus", "Audiência geral · A oração pascal de Jesus"),
            author = francis,
            reference = "2021-06-16",
            sourcePath = "francesco/{language}/audiences/2021/documents/papa-francesco_20210616_udienza-generale.html"
        ),
    ),
    RosaryMysteryType.GLORIOUS to listOf(
        RosaryMysteryReflection(
            quote = LocalizedText(
                "Cristo resucitó y cambió el rumbo de la historia",
                "Christ is risen and has changed the direction of history",
                "Cristo ressuscitou e mudou a direção da história"
            ),
            sourceTitle = LocalizedText("Homilía de la Vigilia Pascual", "Easter Vigil homily", "Homilia da Vigília Pascal"),
            author = francis,
            reference = "2023-04-08",
            sourcePath = "francesco/{language}/homilies/2023/documents/20230408-omelia-veglia-pasquale.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "La vida terrenal de Jesús culmina precisamente con la Ascensión",
                "The earthly life of Jesus culminates precisely with the Ascension",
                "A vida terrena de Jesus culmina precisamente com a Ascensão"
            ),
            sourceTitle = LocalizedText("Regina Caeli · Ascensión del Señor", "Regina Caeli · Ascension of the Lord", "Regina Caeli · Ascensão do Senhor"),
            author = francis,
            reference = "2022-05-29",
            sourcePath = "francesco/{language}/angelus/2022/documents/20220529-regina-caeli.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "con el don del Espíritu, Jesús quiere liberar a los discípulos del miedo",
                "with the gift of the Spirit, Jesus wishes to free the disciples from fear",
                "com o dom do Espírito, Jesus quer libertar os discípulos do medo"
            ),
            sourceTitle = LocalizedText("Regina Caeli · Pentecostés", "Regina Caeli · Pentecost", "Regina Caeli · Pentecostes"),
            author = francis,
            reference = "2023-05-28",
            sourcePath = "francesco/{language}/angelus/2023/documents/20230528-regina-caeli.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "Ella es la primera creatura que, con todo su ser, en cuerpo y alma, atraviesa victoriosa la meta del Cielo",
                "She is the first creature who, with her whole self, body and soul, victoriously crosses the finish line of Heaven",
                "Ela é a primeira criatura que, com todo o seu ser, de corpo e alma, cruza vitoriosa a linha de chegada no Céu"
            ),
            sourceTitle = LocalizedText("Ángelus · Asunción de la Virgen María", "Angelus · Assumption of the Virgin Mary", "Angelus · Assunção da Virgem Maria"),
            author = francis,
            reference = "2022-08-15",
            sourcePath = "francesco/{language}/angelus/2022/documents/20220815-angelus.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "María es Reina porque fue asociada a su Hijo de un modo único",
                "Mary is Queen because she is uniquely conformed to her Son",
                "Maria é Rainha porque foi associada de modo único ao seu Filho"
            ),
            sourceTitle = LocalizedText("Audiencia general · María Reina", "General Audience · Mary, Queen", "Audiência geral · Maria Rainha"),
            author = benedict,
            reference = "2012-08-22",
            sourcePath = "benedict-xvi/{language}/audiences/2012/documents/hf_ben-xvi_aud_20120822.html"
        ),
    ),
    RosaryMysteryType.LUMINOUS to listOf(
        RosaryMysteryReflection(
            quote = LocalizedText(
                "quiere estar con los pecadores: por eso se pone a la fila con ellos y cumple su mismo gesto",
                "he wants to be with the sinners: for this reason he gets in line with them and does the same thing they do",
                "quer estar com os pecadores: é por isso que se põe na fila com eles e faz o mesmo gesto"
            ),
            sourceTitle = LocalizedText("Ángelus · Bautismo del Señor", "Angelus · Baptism of the Lord", "Angelus · Batismo do Senhor"),
            author = francis,
            reference = "2021-01-10",
            sourcePath = "francesco/{language}/angelus/2021/documents/papa-francesco_angelus_20210110.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "Un signo es un indicio que revela el amor de Dios",
                "A sign is a clue that reveals God’s love",
                "Um sinal é um indício que revela o amor de Deus"
            ),
            sourceTitle = LocalizedText("Ángelus · Bodas de Caná", "Angelus · Wedding at Cana", "Angelus · Bodas de Caná"),
            author = francis,
            reference = "2022-01-16",
            sourcePath = "francesco/{language}/angelus/2022/documents/20220116-angelus.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "Jesús puede iniciar su misión y anunciar la salvación ya presente: Él es la salvación",
                "Jesus can now begin his mission and announce the salvation by now present; He was the salvation",
                "Jesus pode começar a sua missão e anunciar a salvação já presente; a salvação era Ele"
            ),
            sourceTitle = LocalizedText("Ángelus", "Angelus", "Angelus"),
            author = francis,
            reference = "2021-01-24",
            sourcePath = "francesco/{language}/angelus/2021/documents/papa-francesco_angelus_20210124.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "la luz de la esperanza, la luz para atravesar las tinieblas",
                "the light of hope, the light to pass through the shadows",
                "a luz da esperança, a luz para atravessar as trevas"
            ),
            sourceTitle = LocalizedText("Ángelus · Transfiguración", "Angelus · Transfiguration", "Angelus · Transfiguração"),
            author = francis,
            reference = "2021-02-28",
            sourcePath = "francesco/{language}/angelus/2021/documents/papa-francesco_angelus_20210228.html"
        ),
        RosaryMysteryReflection(
            quote = LocalizedText(
                "Con el don del pan y del vino que ofrece en la última Cena Jesús anticipa su muerte y su resurrección",
                "With the gift of the bread and of the wine that he offers at the Last Supper, Jesus anticipates his death and his Resurrection",
                "Com o dom do pão e do vinho, que oferece na Última Ceia, Jesus antecipa a sua morte e a sua ressurreição"
            ),
            sourceTitle = LocalizedText("Audiencia general · La oración en la Última Cena", "General Audience · Prayer at the Last Supper", "Audiência geral · A oração na Última Ceia"),
            author = benedict,
            reference = "2012-01-11",
            sourcePath = "benedict-xvi/{language}/audiences/2012/documents/hf_ben-xvi_aud_20120111.html"
        ),
    ),
)

/** Looks up a reflection by mystery set and its one-based decade number. */
internal fun rosaryMysteryReflection(type: RosaryMysteryType, decade: Int): RosaryMysteryReflection? =
    reflections[type]?.getOrNull(decade - 1)
