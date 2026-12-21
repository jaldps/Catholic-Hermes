package com.example.data.repository

import com.example.data.models.LocalizedText
import com.example.data.models.ScriptureCourseTrack
import com.example.data.models.ScriptureLesson
import com.example.data.models.StudyReviewQuestion
import com.example.data.models.StudySourceReference
import com.example.data.models.StudyTeachingSection

/**
 * The three earlier study series (15 lessons). Ids, order, track ids and lesson numbers are stored with
 * the reader's progress and notes, so they never change. Scripture is resolved from the included
 * editions through [ScriptureLesson.scriptureReferences]; [ScriptureLesson.biblicalReference] keeps the
 * original label only as data. Explanations are editorial and cite the Catechism or a Holy See
 * document by number; none of them presents itself as Magisterium. No prayer text is composed here.
 */
object ScriptureStudyData {
    private fun t(es: String, en: String, pt: String) = LocalizedText(es, en, pt)
    private fun section(title: LocalizedText, body: LocalizedText) = StudyTeachingSection(title, body)
    private fun question(prompt: LocalizedText, answer: LocalizedText) = StudyReviewQuestion(prompt, answer)

    private fun ccc(start: Int, end: Int = start) = StudySourceReference(
        id = "ccc_${start}_$end",
        title = if (start == end) t("Catecismo §$start", "Catechism §$start", "Catecismo §$start")
            else t("Catecismo §§$start–$end", "Catechism §§$start–$end", "Catecismo §§$start–$end"),
        catechismStart = start, catechismEnd = end
    )

    private const val COUNCIL = "https://www.vatican.va/archive/hist_councils/ii_vatican_council/documents/"

    /** A Second Vatican Council document on vatican.va; [page] is its file name without the language suffix. */
    private fun council(id: String, title: LocalizedText, page: String) = StudySourceReference(
        id = id, title = title,
        url = t("$COUNCIL${page}_sp.html", "$COUNCIL${page}_en.html", "$COUNCIL${page}_po.html")
    )

    /** A papal document on vatican.va; [path] holds `{l}` where the language code goes. */
    private fun holySee(id: String, title: LocalizedText, path: String) = StudySourceReference(
        id = id, title = title,
        url = t(
            "https://www.vatican.va/content/" + path.replace("{l}", "es"),
            "https://www.vatican.va/content/" + path.replace("{l}", "en"),
            "https://www.vatican.va/content/" + path.replace("{l}", "pt")
        )
    )

    private val lumenGentium11 = council("lg_11", t("Lumen gentium, 11", "Lumen gentium, 11", "Lumen gentium, 11"), "vat-ii_const_19641121_lumen-gentium")

    private fun lesson(
        id: String, trackId: String, number: Int, title: LocalizedText,
        legacyReference: String, refs: List<String>,
        summary: LocalizedText, context: LocalizedText,
        sections: List<StudyTeachingSection>, questions: List<StudyReviewQuestion>,
        objectives: List<LocalizedText>,
        lectio: LocalizedText, meditatio: LocalizedText, oratio: LocalizedText,
        contemplatio: LocalizedText, action: LocalizedText,
        sources: List<StudySourceReference>
    ) = ScriptureLesson(
        id = id, trackId = trackId, lessonNumber = number, title = title,
        biblicalReference = legacyReference,
        biblicalPassageText = t("", "", ""),
        vaticanContext = summary,
        lectioStep = lectio, meditatioStep = meditatio, oratioStep = oratio, contemplatioStep = contemplatio,
        scriptureReferences = refs, historicalContext = context,
        teachingSections = sections, objectives = objectives, reviewQuestions = questions,
        actionStep = action, estimatedMinutes = 20, sourceReferences = sources
    )

    // ------------------------------------------------------------------ sacraments

    private val sacraments = ScriptureCourseTrack(
        id = "track_sacraments",
        title = t(
            "Los sacramentos de gracia en la Escritura",
            "The Sacraments of Grace in Scripture",
            "Os sacramentos da graça na Escritura"
        ),
        description = t(
            "Seis lecciones sobre las raíces bíblicas de los siete sacramentos. La última reúne el Orden y el Matrimonio, los dos sacramentos al servicio de la comunión.",
            "Six lessons on the biblical roots of the seven sacraments. The last one brings together Holy Orders and Matrimony, the two sacraments at the service of communion.",
            "Seis lições sobre as raízes bíblicas dos sete sacramentos. A última reúne a Ordem e o Matrimônio, os dois sacramentos a serviço da comunhão."
        ),
        iconName = "Church",
        estimatedMinutes = 120,
        lessons = listOf(
            lesson(
                "sac_1_baptism", "track_sacraments", 1,
                t("El Bautismo y el Nuevo Nacimiento", "Baptism & New Birth", "O Batismo e o Novo Nascimento"),
                "Juan 3, 1-8 y Mateo 28, 19-20", listOf("joh 3:1-8", "mat 28:19-20"),
                summary = t(
                    "En el Bautismo, Dios da una vida nueva por el agua y el Espíritu: perdona los pecados, nos hace hijos suyos y nos incorpora a Cristo y a la Iglesia. Es la puerta que abre el acceso a los demás sacramentos (Catecismo 1213).",
                    "In Baptism God gives new life through water and the Spirit: he forgives sins, makes us his children and incorporates us into Christ and the Church. It is the door that gives access to the other sacraments (Catechism 1213).",
                    "No Batismo, Deus dá uma vida nova pela água e pelo Espírito: perdoa os pecados, faz de nós seus filhos e nos incorpora a Cristo e à Igreja. É a porta que dá acesso aos demais sacramentos (Catecismo 1213)."
                ),
                context = t(
                    "Nicodemo es fariseo y uno de los principales entre los judíos. Va a ver a Jesús de noche y lo reconoce como maestro venido de Dios. Jesús le habla de un nacimiento que viene de Dios; Nicodemo lo entiende como volver a nacer de su madre. La palabra griega del versículo 3 significa a la vez «de nuevo» y «de lo alto»: por eso la Biblia incluida en español dice «de lo alto» y las de inglés y portugués, «de nuevo». El segundo pasaje cierra el Evangelio de Mateo: Jesús resucitado envía a los Once desde un monte de Galilea.",
                    "Nicodemus is a Pharisee and a ruler of the Jews. He comes to Jesus by night and recognizes him as a teacher come from God. Jesus speaks of a birth that comes from God; Nicodemus understands it as being born of his mother again. The Greek word in verse 3 means both “again” and “from above”: this is why the included Spanish Bible reads “from above” while the English and Portuguese ones read “again”. The second passage closes Matthew’s Gospel: the risen Jesus sends the Eleven from a mountain in Galilee.",
                    "Nicodemos é fariseu e um dos principais entre os judeus. Vai ver Jesus de noite e o reconhece como mestre vindo de Deus. Jesus lhe fala de um nascimento que vem de Deus; Nicodemos o entende como nascer de novo da mãe. A palavra grega do versículo 3 significa ao mesmo tempo “de novo” e “do alto”: por isso a Bíblia incluída em espanhol diz “do alto” e as de inglês e português, “de novo”. A segunda passagem encerra o Evangelho de Mateus: Jesus ressuscitado envia os Onze de um monte da Galileia."
                ),
                sections = listOf(
                    section(t("Nacer del agua y del Espíritu", "Born of water and the Spirit", "Nascer da água e do Espírito"), t(
                        "Jesús no propone a Nicodemo un esfuerzo de mejora personal, sino un nacimiento que solo Dios puede dar. La Iglesia reconoce en el versículo 5 el Bautismo: por eso lo llama «baño de regeneración y de renovación del Espíritu Santo» (Catecismo 1215). El Catecismo resume sus dos efectos principales en la purificación de los pecados y el nuevo nacimiento en el Espíritu (1262). El Bautismo perdona el pecado original y todos los pecados personales (1263) y hace del bautizado un hijo adoptivo de Dios, miembro de Cristo y templo del Espíritu Santo (1265).",
                        "Jesus does not offer Nicodemus a program of self-improvement, but a birth that only God can give. The Church recognizes Baptism in verse 5, and so calls it “the washing of regeneration and renewal by the Holy Spirit” (Catechism 1215). The Catechism names its two principal effects as purification from sins and new birth in the Holy Spirit (1262). Baptism forgives original sin and all personal sins (1263) and makes the baptized person an adopted child of God, a member of Christ and a temple of the Holy Spirit (1265).",
                        "Jesus não propõe a Nicodemos um esforço de aperfeiçoamento pessoal, mas um nascimento que só Deus pode dar. A Igreja reconhece o Batismo no versículo 5: por isso o chama “banho da regeneração e da renovação no Espírito Santo” (Catecismo 1215). O Catecismo resume seus dois efeitos principais na purificação dos pecados e no novo nascimento no Espírito Santo (1262). O Batismo perdoa o pecado original e todos os pecados pessoais (1263) e faz do batizado um filho adotivo de Deus, membro de Cristo e templo do Espírito Santo (1265)."
                    )),
                    section(t("Enviados a bautizar y a enseñar", "Sent to baptise and to teach", "Enviados a batizar e a ensinar"), t(
                        "En Mateo, el mandato une tres acciones: hacer discípulos, bautizar en el nombre del Padre, del Hijo y del Espíritu Santo, y enseñar a guardar lo que Jesús mandó (Catecismo 1223 y 1276). El Bautismo es, por tanto, el comienzo de un camino de discípulo, no su final. Se recibe una sola vez, porque imprime en el cristiano un sello espiritual indeleble de su pertenencia a Cristo (1272). El Concilio enseña que, incorporados a la Iglesia por el Bautismo, los fieles quedan destinados al culto y llamados a confesar la fe que han recibido (Lumen gentium 11; Catecismo 1273).",
                        "In Matthew the command joins three actions: making disciples, baptising in the name of the Father, the Son and the Holy Spirit, and teaching them to observe all that Jesus commanded (Catechism 1223 and 1276). Baptism is therefore the beginning of a disciple’s path rather than its end. It is received only once, because it seals the Christian with an indelible spiritual mark of belonging to Christ (1272). The Council teaches that, incorporated into the Church through Baptism, the faithful are destined for worship and called to confess the faith they have received (Lumen gentium 11; Catechism 1273).",
                        "Em Mateus, o mandato une três ações: fazer discípulos, batizar em nome do Pai, do Filho e do Espírito Santo, e ensinar a observar o que Jesus mandou (Catecismo 1223 e 1276). O Batismo é, portanto, o começo de um caminho de discípulo, não o seu fim. É recebido uma só vez, porque imprime no cristão um selo espiritual indelével de sua pertença a Cristo (1272). O Concílio ensina que, incorporados à Igreja pelo Batismo, os fiéis ficam destinados ao culto e chamados a professar a fé que receberam (Lumen gentium 11; Catecismo 1273)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿Por qué Nicodemo no entiende a Jesús?",
                        "Why does Nicodemus not understand Jesus?",
                        "Por que Nicodemos não entende Jesus?"
                    ), t(
                        "Porque toma el «nacer de nuevo» en sentido biológico y pregunta cómo podría volver al seno de su madre. Jesús habla de un nacimiento que viene de Dios, «del agua y del Espíritu», que la Iglesia relaciona con el Bautismo (Catecismo 1215).",
                        "Because he takes “born again” biologically and asks how he could enter his mother’s womb a second time. Jesus speaks of a birth from God, of water and the Spirit, which the Church relates to Baptism (Catechism 1215).",
                        "Porque toma o “nascer de novo” em sentido biológico e pergunta como poderia voltar ao ventre de sua mãe. Jesus fala de um nascimento que vem de Deus, “da água e do Espírito”, que a Igreja relaciona com o Batismo (Catecismo 1215)."
                    )),
                    question(t(
                        "¿Se puede repetir el Bautismo?",
                        "Can Baptism be repeated?",
                        "O Batismo pode ser repetido?"
                    ), t(
                        "No. El Bautismo imprime un sello espiritual indeleble de pertenencia a Cristo, que ningún pecado borra; por eso se da una sola vez (Catecismo 1272). Quien se aleja no necesita bautizarse de nuevo, sino convertirse y reconciliarse.",
                        "No. Baptism seals the Christian with an indelible spiritual mark of belonging to Christ, which no sin can erase; for this reason it is given once for all (Catechism 1272). Someone who has drifted away does not need a new Baptism, but conversion and reconciliation.",
                        "Não. O Batismo imprime um selo espiritual indelével de pertença a Cristo, que nenhum pecado apaga; por isso é dado uma só vez (Catecismo 1272). Quem se afastou não precisa ser batizado de novo, mas converter-se e reconciliar-se."
                    ))
                ),
                objectives = listOf(
                    t("Relacionar el nacimiento «del agua y del Espíritu» con el Bautismo", "Relate the birth of water and the Spirit to Baptism", "Relacionar o nascimento “da água e do Espírito” com o Batismo"),
                    t("Nombrar los efectos del Bautismo según el Catecismo", "Name the effects of Baptism according to the Catechism", "Nomear os efeitos do Batismo segundo o Catecismo")
                ),
                lectio = t(
                    "Lee Jn 3,1-8. Distingue lo que pregunta Nicodemo de lo que responde Jesús, y compara el versículo 3 con el 5. Después lee Mt 28,19-20 y señala las tres acciones que Jesús encomienda y la promesa con la que termina.",
                    "Read John 3:1-8. Distinguish what Nicodemus asks from what Jesus answers, and compare verse 3 with verse 5. Then read Matthew 28:19-20 and note the three actions Jesus entrusts and the promise with which he ends.",
                    "Leia Jo 3,1-8. Distinga o que Nicodemos pergunta do que Jesus responde, e compare o versículo 3 com o 5. Depois leia Mt 28,19-20 e assinale as três ações que Jesus confia e a promessa com que termina."
                ),
                meditatio = t(
                    "¿Qué cambia en ti al saber que la vida cristiana empieza como un don recibido y no como un logro? ¿Qué parte de lo que Jesús mandó enseñar conoces todavía poco?",
                    "What changes for you in knowing that Christian life begins as a gift received rather than an achievement? Which part of what Jesus commanded to be taught do you still know little about?",
                    "O que muda em você ao saber que a vida cristã começa como um dom recebido e não como uma conquista? Que parte do que Jesus mandou ensinar você ainda conhece pouco?"
                ),
                oratio = t(
                    "Da gracias a Dios, con tus propias palabras, por tu bautismo. Si aún no estás bautizado, háblale con sinceridad de tu búsqueda. Pídele vivir como hijo suyo.",
                    "Thank God in your own words for your baptism. If you are not yet baptized, speak to him honestly about your search. Ask him to help you live as his child.",
                    "Agradeça a Deus, com suas próprias palavras, pelo seu batismo. Se você ainda não é batizado, fale-lhe com sinceridade de sua busca. Peça-lhe a graça de viver como filho dele."
                ),
                contemplatio = t(
                    "Quédate un minuto en silencio con la imagen del versículo 8: no ves el viento, pero oyes su sonido. Deja que Dios actúe sin exigirte sentir algo especial.",
                    "Stay in silence for a minute with the image of verse 8: you cannot see the wind, yet you hear its sound. Let God act without demanding a special feeling of yourself.",
                    "Fique um minuto em silêncio com a imagem do versículo 8: você não vê o vento, mas ouve o seu som. Deixe Deus agir sem exigir de si mesmo sentir algo especial."
                ),
                action = t(
                    "Si puedes, averigua la fecha y la parroquia de tu bautismo y anótala. La próxima vez que tomes agua bendita al entrar en una iglesia, persígnate despacio recordándolo. Si no estás bautizado, puedes preguntar en una parroquia por el catecumenado.",
                    "If you can, find out the date and parish of your baptism and write it down. Next time you take holy water on entering a church, bless yourself slowly as you remember it. If you are not baptized, you can ask a parish about the catechumenate.",
                    "Se puder, descubra a data e a paróquia do seu batismo e anote-a. Da próxima vez que tomar água benta ao entrar numa igreja, faça o sinal da cruz devagar, recordando-o. Se você não é batizado, pode perguntar numa paróquia pelo catecumenato."
                ),
                sources = listOf(ccc(1213, 1216), ccc(1223, 1225), ccc(1262, 1266), ccc(1272, 1274), ccc(1276, 1277), lumenGentium11)
            ),
            lesson(
                "sac_2_confirmation", "track_sacraments", 2,
                t("La Confirmación y el Fuego de Pentecostés", "Confirmation & the Fire of Pentecost", "A Confirmação e o Fogo de Pentecostes"),
                "Hechos 2, 1-4 y Hechos 8, 14-17", listOf("act 2:1-4", "act 8:14-17"),
                summary = t(
                    "La Confirmación completa la gracia del Bautismo. Une más estrechamente a la Iglesia y da una fuerza especial del Espíritu Santo para difundir y defender la fe con palabras y obras, como verdaderos testigos de Cristo (Catecismo 1285).",
                    "Confirmation completes baptismal grace. It binds the baptized more perfectly to the Church and gives a special strength of the Holy Spirit to spread and defend the faith by word and deed, as true witnesses of Christ (Catechism 1285).",
                    "A Confirmação completa a graça do Batismo. Une mais estreitamente à Igreja e dá uma força especial do Espírito Santo para difundir e defender a fé por palavras e obras, como verdadeiras testemunhas de Cristo (Catecismo 1285)."
                ),
                context = t(
                    "Pentecostés era una fiesta judía celebrada cincuenta días después de la Pascua. Los discípulos están reunidos cuando llegan un ruido como de viento y lenguas como de fuego, y empiezan a hablar en otras lenguas. En Hechos 8, el diácono Felipe ha anunciado a Cristo en Samaría y muchos se han bautizado. Los apóstoles de Jerusalén envían a Pedro y a Juan, que oran por ellos y les imponen las manos. El versículo 16 aclara que ya estaban bautizados en el nombre del Señor Jesús.",
                    "Pentecost was a Jewish feast celebrated fifty days after Passover. The disciples are gathered when a sound like wind and tongues as of fire come, and they begin to speak in other languages. In Acts 8 the deacon Philip has proclaimed Christ in Samaria and many have been baptized. The apostles in Jerusalem send Peter and John, who pray for them and lay hands on them. Verse 16 explains that they had already been baptized in the name of the Lord Jesus.",
                    "Pentecostes era uma festa judaica celebrada cinquenta dias depois da Páscoa. Os discípulos estão reunidos quando chegam um ruído como de vento e línguas como de fogo, e começam a falar em outras línguas. Em Atos 8, o diácono Filipe anunciou Cristo na Samaria e muitos foram batizados. Os apóstolos de Jerusalém enviam Pedro e João, que rezam por eles e lhes impõem as mãos. O versículo 16 esclarece que já estavam batizados em nome do Senhor Jesus."
                ),
                sections = listOf(
                    section(t("De Pentecostés a la imposición de las manos", "From Pentecost to the laying on of hands", "De Pentecostes à imposição das mãos"), t(
                        "Cristo prometió derramar el Espíritu y cumplió su promesa de modo particular en Pentecostés (Catecismo 1287). Desde entonces, los apóstoles comunicaron a los recién bautizados, por la imposición de las manos, el don del Espíritu que completa la gracia del Bautismo; la tradición católica reconoce en este gesto el origen del sacramento de la Confirmación (1288). Hechos 8 no usa todavía el nombre del sacramento: la Iglesia lee en él ese origen. Muy pronto se añadió la unción con el crisma, que da sentido al nombre «cristiano», es decir, «ungido» (1289).",
                        "Christ promised to pour out the Spirit and fulfilled that promise in a particular way at Pentecost (Catechism 1287). From then on the apostles imparted to the newly baptized, by the laying on of hands, the gift of the Spirit that completes the grace of Baptism; Catholic tradition recognizes in this gesture the origin of the sacrament of Confirmation (1288). Acts 8 does not yet use the sacrament’s name: the Church reads its origin there. Very early an anointing with chrism was added, which gives meaning to the name “Christian”, that is, “anointed” (1289).",
                        "Cristo prometeu derramar o Espírito e cumpriu a promessa de modo particular em Pentecostes (Catecismo 1287). Desde então, os apóstolos comunicaram aos recém-batizados, pela imposição das mãos, o dom do Espírito que completa a graça do Batismo; a tradição católica reconhece nesse gesto a origem do sacramento da Confirmação (1288). Atos 8 ainda não usa o nome do sacramento: a Igreja lê nele essa origem. Muito cedo acrescentou-se a unção com o crisma, que dá sentido ao nome “cristão”, isto é, “ungido” (1289)."
                    )),
                    section(t("Qué da la Confirmación", "What Confirmation gives", "O que a Confirmação dá"), t(
                        "El Catecismo describe su efecto como la efusión plena del Espíritu Santo, como en Pentecostés (1302). Arraiga más en la filiación divina, une más firmemente a Cristo, aumenta los dones del Espíritu, hace más perfecto el vínculo con la Iglesia y da una fuerza especial para difundir y defender la fe (1303). Los siete dones son sabiduría, inteligencia, consejo, fortaleza, ciencia, piedad y temor de Dios (1831). Como el Bautismo, se recibe una sola vez, porque imprime un carácter (1304). Es ante todo un don, no solo un compromiso personal.",
                        "The Catechism describes its effect as the full outpouring of the Holy Spirit, as at Pentecost (1302). It roots us more deeply in divine sonship, unites us more firmly to Christ, increases the gifts of the Spirit, perfects our bond with the Church and gives a special strength to spread and defend the faith (1303). The seven gifts are wisdom, understanding, counsel, fortitude, knowledge, piety and fear of the Lord (1831). Like Baptism, it is received only once, because it imprints a character (1304). It is above all a gift, not only a personal commitment.",
                        "O Catecismo descreve seu efeito como a efusão plena do Espírito Santo, como em Pentecostes (1302). Enraíza mais na filiação divina, une mais firmemente a Cristo, aumenta os dons do Espírito, torna mais perfeito o vínculo com a Igreja e dá uma força especial para difundir e defender a fé (1303). Os sete dons são sabedoria, inteligência, conselho, fortaleza, ciência, piedade e temor de Deus (1831). Como o Batismo, é recebida uma só vez, porque imprime um caráter (1304). É antes de tudo um dom, não apenas um compromisso pessoal."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "Los samaritanos de Hechos 8, ¿no estaban bautizados?",
                        "Were the Samaritans in Acts 8 not baptized?",
                        "Os samaritanos de Atos 8 não estavam batizados?"
                    ), t(
                        "Sí lo estaban, como dice el versículo 16. Pedro y Juan oran por ellos y les imponen las manos para que reciban el Espíritu Santo. La Iglesia ve aquí el origen del sacramento que completa la gracia bautismal (Catecismo 1288).",
                        "Yes, they were, as verse 16 says. Peter and John pray for them and lay hands on them so that they receive the Holy Spirit. The Church sees here the origin of the sacrament that completes baptismal grace (Catechism 1288).",
                        "Sim, estavam, como diz o versículo 16. Pedro e João rezam por eles e lhes impõem as mãos para que recebam o Espírito Santo. A Igreja vê aqui a origem do sacramento que completa a graça batismal (Catecismo 1288)."
                    )),
                    question(t(
                        "¿La Confirmación es solo el momento en que uno confirma su fe?",
                        "Is Confirmation only the moment when someone confirms their faith?",
                        "A Confirmação é apenas o momento em que alguém confirma a sua fé?"
                    ), t(
                        "No. Es sobre todo un don de Dios: la efusión del Espíritu que completa la gracia del Bautismo (Catecismo 1285 y 1302). La respuesta personal, el testimonio con palabras y obras, nace de esa fuerza recibida (1303).",
                        "No. It is above all a gift from God: the outpouring of the Spirit that completes baptismal grace (Catechism 1285 and 1302). The personal response, witness by word and deed, springs from that strength received (1303).",
                        "Não. É sobretudo um dom de Deus: a efusão do Espírito que completa a graça do Batismo (Catecismo 1285 e 1302). A resposta pessoal, o testemunho por palavras e obras, nasce dessa força recebida (1303)."
                    ))
                ),
                objectives = listOf(
                    t("Explicar por qué Hechos 8 se relaciona con la Confirmación", "Explain why Acts 8 is related to Confirmation", "Explicar por que Atos 8 se relaciona com a Confirmação"),
                    t("Enumerar los efectos de la Confirmación según el Catecismo", "List the effects of Confirmation according to the Catechism", "Enumerar os efeitos da Confirmação segundo o Catecismo")
                ),
                lectio = t(
                    "En Hechos 2,1-4 fíjate en quiénes están reunidos, en los dos signos y en lo que ocurre después. En Hechos 8,14-17 sigue el orden de los hechos: reciben la palabra, se bautizan, los apóstoles oran, imponen las manos y reciben el Espíritu.",
                    "In Acts 2:1-4 notice who is gathered, the two signs and what happens next. In Acts 8:14-17 follow the order of events: they receive the word, are baptized, the apostles pray, lay on hands and they receive the Spirit.",
                    "Em Atos 2,1-4 observe quem está reunido, os dois sinais e o que acontece depois. Em Atos 8,14-17 siga a ordem dos fatos: recebem a palavra, são batizados, os apóstolos rezam, impõem as mãos e recebem o Espírito."
                ),
                meditatio = t(
                    "¿En qué situación concreta te cuesta dar testimonio de tu fe con palabras y obras? ¿Cuál de los siete dones del Espíritu necesitas más ahora?",
                    "In which concrete situation do you find it hard to bear witness to your faith by word and deed? Which of the seven gifts of the Spirit do you need most now?",
                    "Em que situação concreta você tem dificuldade de dar testemunho da sua fé por palavras e obras? De qual dos sete dons do Espírito você mais precisa agora?"
                ),
                oratio = t(
                    "Pide al Espíritu Santo, con tus palabras, el don que más necesitas. Puedes repetir con calma la invocación «Ven, Espíritu Santo».",
                    "Ask the Holy Spirit, in your own words, for the gift you most need. You may calmly repeat the invocation “Come, Holy Spirit”.",
                    "Peça ao Espírito Santo, com suas palavras, o dom de que mais precisa. Pode repetir com calma a invocação “Vinde, Espírito Santo”."
                ),
                contemplatio = t(
                    "Permanece en silencio recordando que el Espíritu se recibe como don: no tienes que producirlo. Si te distraes, vuelve a la imagen de los discípulos reunidos.",
                    "Remain in silence, remembering that the Spirit is received as a gift: you do not have to produce him. If distracted, return to the image of the disciples gathered together.",
                    "Permaneça em silêncio recordando que o Espírito é recebido como dom: você não precisa produzi-lo. Se se distrair, volte à imagem dos discípulos reunidos."
                ),
                action = t(
                    "Antes de una conversación o un trabajo difícil de hoy, detente unos segundos e invoca al Espíritu Santo. Si no estás confirmado, puedes preguntar en tu parroquia por la preparación.",
                    "Before a difficult conversation or task today, pause for a few seconds and call on the Holy Spirit. If you are not confirmed, you can ask your parish about preparation.",
                    "Antes de uma conversa ou de um trabalho difícil hoje, pare alguns segundos e invoque o Espírito Santo. Se você não é crismado, pode perguntar na sua paróquia pela preparação."
                ),
                sources = listOf(ccc(1285, 1289), ccc(1302, 1305), ccc(1831), lumenGentium11)
            ),
            lesson(
                "sac_3_eucharist", "track_sacraments", 3,
                t("La Eucaristía: Cuerpo y Sangre Real de Cristo", "The Holy Eucharist: Real Presence of Christ", "A Eucaristia: Presença Real de Cristo"),
                "Juan 6, 51-58 y 1 Corintios 11, 23-26", listOf("joh 6:51-58", "1co 11:23-26"),
                summary = t(
                    "La Eucaristía es «fuente y cumbre de toda la vida cristiana» (Lumen gentium 11; Catecismo 1324). En ella está verdadera, real y sustancialmente presente Cristo entero, con su cuerpo y su sangre, su alma y su divinidad (Catecismo 1374).",
                    "The Eucharist is “the source and summit of the Christian life” (Lumen gentium 11; Catechism 1324). In it the whole Christ, his body and blood together with his soul and divinity, is truly, really and substantially present (Catechism 1374).",
                    "A Eucaristia é “fonte e ápice de toda a vida cristã” (Lumen gentium 11; Catecismo 1324). Nela está verdadeira, real e substancialmente presente o Cristo todo, com seu corpo e seu sangue, sua alma e sua divindade (Catecismo 1374)."
                ),
                context = t(
                    "Juan 6 sigue a la multiplicación de los panes. En la sinagoga de Cafarnaún, Jesús se presenta como el pan bajado del cielo; sus oyentes discuten cómo puede darles a comer su carne. En las Biblias incluidas de inglés y portugués a partir del versículo 52 la numeración lleva un número más, y el pasaje termina en 6,59. Pablo escribe a los corintios porque sus reuniones se habían vuelto ocasión de división (1 Co 11,17-22). Les recuerda lo que él mismo recibió del Señor y les transmitió: un relato que se considera el más antiguo por escrito de la Última Cena.",
                    "John 6 follows the multiplication of the loaves. In the synagogue at Capernaum Jesus presents himself as the bread come down from heaven; his listeners argue about how he can give them his flesh to eat. In the included English and Portuguese Bibles these verses are numbered one higher (6:51-59). Paul writes to the Corinthians because their assemblies had become an occasion of division (1 Cor 11:17-22). He reminds them of what he himself received from the Lord and handed on: an account generally regarded as the oldest written record of the Last Supper.",
                    "João 6 vem depois da multiplicação dos pães. Na sinagoga de Cafarnaum, Jesus se apresenta como o pão descido do céu; os ouvintes discutem como ele pode dar-lhes a comer a sua carne. Nas Bíblias incluídas de inglês e português a partir do versículo 52 a numeração tem um número a mais, e a passagem termina em 6,59. Paulo escreve aos coríntios porque suas reuniões se tinham tornado ocasião de divisão (1Cor 11,17-22). Recorda-lhes o que ele mesmo recebeu do Senhor e lhes transmitiu: um relato considerado o mais antigo por escrito da Última Ceia."
                ),
                sections = listOf(
                    section(t("El pan de vida", "The bread of life", "O pão da vida"), t(
                        "Juan no narra la institución de la Eucaristía, pero recoge las palabras de Cafarnaún que la preparan: Cristo se llama a sí mismo pan de vida bajado del cielo (Catecismo 1338). Cuando los oyentes discuten, Jesús no suaviza su enseñanza: insiste en comer su carne y beber su sangre (1384). El Catecismo reconoce que este anuncio dividió a los discípulos y lo sigue haciendo (1336). La Iglesia confiesa que por la consagración se realiza el cambio de toda la sustancia del pan en el cuerpo de Cristo y del vino en su sangre: la transustanciación (1376).",
                        "John does not narrate the institution of the Eucharist, but he records the words at Capernaum that prepare for it: Christ calls himself the bread of life come down from heaven (Catechism 1338). When his listeners argue, Jesus does not soften his teaching: he insists on eating his flesh and drinking his blood (1384). The Catechism acknowledges that this announcement divided the disciples and still does (1336). The Church confesses that by the consecration the whole substance of the bread is changed into Christ’s body and of the wine into his blood: transubstantiation (1376).",
                        "João não narra a instituição da Eucaristia, mas recolhe as palavras de Cafarnaum que a preparam: Cristo se chama a si mesmo pão da vida descido do céu (Catecismo 1338). Quando os ouvintes discutem, Jesus não suaviza seu ensinamento: insiste em comer sua carne e beber seu sangue (1384). O Catecismo reconhece que esse anúncio dividiu os discípulos e continua a fazê-lo (1336). A Igreja professa que pela consagração se realiza a mudança de toda a substância do pão no corpo de Cristo e do vinho no seu sangue: a transubstanciação (1376)."
                    )),
                    section(t("«Haced esto en memoria mía»", "“Do this in remembrance of me”", "“Fazei isto em memória de mim”"), t(
                        "En la Última Cena, la noche en que iba a ser entregado, Jesús instituyó el sacrificio eucarístico de su cuerpo y su sangre para perpetuar el sacrificio de la cruz y confiar a la Iglesia el memorial de su muerte y resurrección (Catecismo 1323). Su mandato de repetir estos gestos no pide solo recordar: se dirige a la celebración litúrgica de los apóstoles y sus sucesores (1341). Pablo pide examinar la propia conciencia antes de comulgar (1 Co 11,27-29; Catecismo 1385), y la Iglesia pide además el ayuno eucarístico establecido y una actitud corporal de respeto (1387).",
                        "At the Last Supper, on the night he was betrayed, Jesus instituted the Eucharistic sacrifice of his body and blood to perpetuate the sacrifice of the cross and to entrust to the Church the memorial of his death and resurrection (Catechism 1323). His command to repeat these actions does not ask us only to remember: it is directed at the liturgical celebration by the apostles and their successors (1341). Paul asks us to examine our conscience before receiving communion (1 Cor 11:27-29; Catechism 1385), and the Church also asks for the prescribed Eucharistic fast and a respectful bodily demeanour (1387).",
                        "Na Última Ceia, na noite em que ia ser entregue, Jesus instituiu o sacrifício eucarístico do seu corpo e do seu sangue para perpetuar o sacrifício da cruz e confiar à Igreja o memorial de sua morte e ressurreição (Catecismo 1323). Seu mandato de repetir esses gestos não pede apenas recordar: dirige-se à celebração litúrgica dos apóstolos e de seus sucessores (1341). Paulo pede que se examine a própria consciência antes de comungar (1Cor 11,27-29; Catecismo 1385), e a Igreja pede ainda o jejum eucarístico estabelecido e uma atitude corporal de respeito (1387)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "Cuando sus oyentes discuten, ¿Jesús suaviza lo que ha dicho?",
                        "When his listeners argue, does Jesus soften what he has said?",
                        "Quando os ouvintes discutem, Jesus suaviza o que disse?"
                    ), t(
                        "No. En los versículos siguientes insiste: quien no come su carne y no bebe su sangre no tiene vida. El Catecismo recoge esta invitación (1384) y reconoce que ha sido siempre ocasión de división (1336).",
                        "No. In the following verses he insists that whoever does not eat his flesh and drink his blood has no life. The Catechism takes up this invitation (1384) and acknowledges that it has always been an occasion of division (1336).",
                        "Não. Nos versículos seguintes insiste: quem não come a sua carne e não bebe o seu sangue não tem a vida. O Catecismo recolhe esse convite (1384) e reconhece que ele sempre foi ocasião de divisão (1336)."
                    )),
                    question(t(
                        "¿Qué quiere decir «presencia real»?",
                        "What does “real presence” mean?",
                        "O que quer dizer “presença real”?"
                    ), t(
                        "Que en la Eucaristía no hay solo un símbolo: Cristo entero está verdadera, real y sustancialmente presente (Catecismo 1374). La Iglesia llama transustanciación al cambio de toda la sustancia del pan y del vino en su cuerpo y su sangre (1376).",
                        "That the Eucharist is not only a symbol: the whole Christ is truly, really and substantially present (Catechism 1374). The Church calls the change of the whole substance of the bread and wine into his body and blood transubstantiation (1376).",
                        "Que na Eucaristia não há apenas um símbolo: o Cristo todo está verdadeira, real e substancialmente presente (Catecismo 1374). A Igreja chama transubstanciação a mudança de toda a substância do pão e do vinho no seu corpo e no seu sangue (1376)."
                    ))
                ),
                objectives = listOf(
                    t("Relacionar el discurso del pan de vida con la Última Cena", "Relate the bread of life discourse to the Last Supper", "Relacionar o discurso do pão da vida com a Última Ceia"),
                    t("Explicar qué significa la presencia real", "Explain what the real presence means", "Explicar o que significa a presença real")
                ),
                lectio = t(
                    "En Juan 6, señala la pregunta de los oyentes y fíjate en cómo responde Jesús en los versículos siguientes. En 1 Corintios 11,23-26, distingue lo que Pablo recibió, los gestos de Jesús con el pan y con el cáliz, y el «hasta que venga» del final.",
                    "In John 6, mark the listeners’ question and notice how Jesus answers in the following verses. In 1 Corinthians 11:23-26, distinguish what Paul received, Jesus’ actions with the bread and with the cup, and the “until he come” at the end.",
                    "Em João 6, assinale a pergunta dos ouvintes e observe como Jesus responde nos versículos seguintes. Em 1 Coríntios 11,23-26, distinga o que Paulo recebeu, os gestos de Jesus com o pão e com o cálice, e o “até que ele venha” do final."
                ),
                meditatio = t(
                    "¿Cómo me preparo para comulgar? ¿Qué diferencia hay para mí entre asistir a Misa y participar en ella sabiendo que Cristo se da por entero?",
                    "How do I prepare to receive communion? What difference is there for me between attending Mass and taking part in it knowing that Christ gives himself entirely?",
                    "Como me preparo para comungar? Que diferença há para mim entre assistir à Missa e participar dela sabendo que Cristo se dá por inteiro?"
                ),
                oratio = t(
                    "Habla con Jesús, con tus palabras, sobre lo que crees y lo que te cuesta creer de su presencia. Puedes agradecerle que siga dándose a la Iglesia.",
                    "Talk to Jesus in your own words about what you believe and what you find hard to believe about his presence. You may thank him for continuing to give himself to the Church.",
                    "Fale com Jesus, com suas palavras, sobre o que você crê e o que você tem dificuldade em crer sobre a sua presença. Pode agradecer-lhe por continuar a dar-se à Igreja."
                ),
                contemplatio = t(
                    "Si puedes, haz este silencio ante el sagrario; si no, en tu lugar de oración. Permanece en la presencia de Cristo sin buscar palabras.",
                    "If you can, keep this silence before the tabernacle; if not, wherever you pray. Remain in Christ’s presence without searching for words.",
                    "Se puder, faça este silêncio diante do sacrário; se não, no seu lugar de oração. Permaneça na presença de Cristo sem procurar palavras."
                ),
                action = t(
                    "Esta semana, visita una iglesia unos minutos para adorar a Cristo en el Santísimo Sacramento (Catecismo 1418). Antes de tu próxima Misa, dedica un momento a examinar tu conciencia.",
                    "This week, visit a church for a few minutes to adore Christ in the Blessed Sacrament (Catechism 1418). Before your next Mass, take a moment to examine your conscience.",
                    "Nesta semana, visite uma igreja por alguns minutos para adorar Cristo no Santíssimo Sacramento (Catecismo 1418). Antes da sua próxima Missa, dedique um momento a examinar a consciência."
                ),
                sources = listOf(ccc(1322, 1324), ccc(1336, 1341), ccc(1374, 1376), ccc(1384, 1387), ccc(1418), lumenGentium11)
            ),
            lesson(
                "sac_4_confession", "track_sacraments", 4,
                t("Reconciliación: El Abrazo del Padre Misericordioso", "Penance & Reconciliation: The Father's Embrace", "Reconciliação: O Abraço do Pai Misericordioso"),
                "Juan 20, 21-23 y Lucas 15, 11-24", listOf("joh 20:21-23", "luk 15:11-24"),
                summary = t(
                    "Solo Dios perdona los pecados. Jesús, que tiene ese poder, lo confió a los apóstoles para que lo ejercieran en su nombre; hoy lo ejercen los obispos y los presbíteros (Catecismo 1441 y 1461). El sacramento devuelve la gracia de Dios y la amistad con él (1468).",
                    "Only God forgives sins. Jesus, who has that power, entrusted it to the apostles to exercise in his name; today bishops and priests exercise it (Catechism 1441 and 1461). The sacrament restores us to God’s grace and to friendship with him (1468).",
                    "Só Deus perdoa os pecados. Jesus, que tem esse poder, confiou-o aos apóstolos para que o exercessem em seu nome; hoje o exercem os bispos e os presbíteros (Catecismo 1441 e 1461). O sacramento devolve a graça de Deus e a amizade com ele (1468)."
                ),
                context = t(
                    "Juan 20 sucede al atardecer del primer día de la semana: los discípulos están encerrados por miedo cuando Jesús resucitado se presenta, les da la paz, los envía, sopla sobre ellos y les da el Espíritu. Lucas 15 contiene tres parábolas con las que Jesús responde a quienes le critican por comer con pecadores (15,1-2). Los versículos 11-24 cuentan la partida y el regreso del hijo menor; la parte del hermano mayor, hasta el versículo 32, se estudia en el curso de las parábolas.",
                    "John 20 takes place on the evening of the first day of the week: the disciples are locked in for fear when the risen Jesus appears, gives them peace, sends them, breathes on them and gives them the Spirit. Luke 15 contains three parables with which Jesus answers those who criticise him for eating with sinners (15:1-2). Verses 11-24 tell of the younger son’s departure and return; the elder brother’s part, up to verse 32, is studied in the parables course.",
                    "João 20 acontece ao entardecer do primeiro dia da semana: os discípulos estão trancados por medo quando Jesus ressuscitado se apresenta, lhes dá a paz, os envia, sopra sobre eles e lhes dá o Espírito. Lucas 15 contém três parábolas com que Jesus responde a quem o critica por comer com pecadores (15,1-2). Os versículos 11-24 contam a partida e a volta do filho mais novo; a parte do irmão mais velho, até o versículo 32, é estudada no curso das parábolas."
                ),
                sections = listOf(
                    section(t("Solo Dios perdona, y confía este ministerio", "Only God forgives, and he entrusts this ministry", "Só Deus perdoa, e confia este ministério"), t(
                        "El pecado es ante todo una ofensa a Dios y una ruptura de la comunión con él, pero también daña la comunión con la Iglesia (Catecismo 1440). Solo Dios perdona; Jesús, el Hijo de Dios, ejerce ese poder y lo da a hombres para que lo ejerzan en su nombre (1441). El Catecismo cita la escena de Juan 20 al hablar de este sacramento (1485). Los obispos, sucesores de los apóstoles, y los presbíteros, sus colaboradores, continúan este ministerio en virtud del Orden (1461). Por eso la reconciliación con Dios y con la Iglesia van juntas (1445).",
                        "Sin is above all an offence against God and a rupture of communion with him, but it also damages communion with the Church (Catechism 1440). Only God forgives; Jesus, the Son of God, exercises that power and gives it to men to exercise in his name (1441). The Catechism quotes the scene from John 20 when speaking of this sacrament (1485). Bishops, successors of the apostles, and priests, their collaborators, continue this ministry by virtue of Holy Orders (1461). This is why reconciliation with God and with the Church go together (1445).",
                        "O pecado é antes de tudo uma ofensa a Deus e uma ruptura da comunhão com ele, mas também fere a comunhão com a Igreja (Catecismo 1440). Só Deus perdoa; Jesus, o Filho de Deus, exerce esse poder e o dá a homens para que o exerçam em seu nome (1441). O Catecismo cita a cena de João 20 ao falar deste sacramento (1485). Os bispos, sucessores dos apóstolos, e os presbíteros, seus colaboradores, continuam esse ministério em virtude da Ordem (1461). Por isso a reconciliação com Deus e com a Igreja andam juntas (1445)."
                    )),
                    section(t("El camino de regreso", "The way back", "O caminho de volta"), t(
                        "La parábola no describe el rito del sacramento, pero el Catecismo la usa para describir la conversión, y su centro es el padre misericordioso: el hijo reconoce lo que ha perdido, decide volver y confesar su culpa, y el padre lo recibe con generosidad y alegría (1439). El vestido, el anillo y el banquete son símbolos de la vida nueva de quien vuelve a Dios. San Juan Pablo II dedicó a esta parábola una parte de Dives in misericordia (5-6). El sacramento es necesario para quien ha caído en pecado grave (1446) y se recomienda vivamente también para las faltas cotidianas (1458).",
                        "The parable does not describe the sacrament’s rite, but the Catechism uses it to describe conversion, and its center is the merciful father: the son recognizes what he has lost, decides to return and confess his guilt, and the father welcomes him with generosity and joy (1439). The robe, the ring and the banquet are symbols of the new life of whoever returns to God. Saint John Paul II devoted part of Dives in misericordia to this parable (5-6). The sacrament is necessary for those who have fallen into grave sin (1446) and is strongly recommended also for everyday faults (1458).",
                        "A parábola não descreve o rito do sacramento, mas o Catecismo a usa para descrever a conversão, e seu centro é o pai misericordioso: o filho reconhece o que perdeu, decide voltar e confessar sua culpa, e o pai o acolhe com generosidade e alegria (1439). A túnica, o anel e o banquete são símbolos da vida nova de quem volta a Deus. São João Paulo II dedicou a esta parábola uma parte da Dives in misericordia (5-6). O sacramento é necessário para quem caiu em pecado grave (1446) e é vivamente recomendado também para as faltas cotidianas (1458)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "Si solo Dios perdona, ¿por qué confesarse con un sacerdote?",
                        "If only God forgives, why confess to a priest?",
                        "Se só Deus perdoa, por que confessar-se com um sacerdote?"
                    ), t(
                        "Porque Cristo quiso dar a hombres el poder de perdonar en su nombre (Juan 20,22-23; Catecismo 1441-1442). El sacerdote no perdona por su cuenta: actúa como ministro. Además, el pecado daña la comunión con la Iglesia, y el sacramento reconcilia con Dios y con ella a la vez (1440 y 1445).",
                        "Because Christ willed to give men the power to forgive in his name (John 20:22-23; Catechism 1441-1442). The priest does not forgive on his own account: he acts as a minister. Moreover, sin damages communion with the Church, and the sacrament reconciles with God and with her at the same time (1440 and 1445).",
                        "Porque Cristo quis dar a homens o poder de perdoar em seu nome (João 20,22-23; Catecismo 1441-1442). O sacerdote não perdoa por conta própria: age como ministro. Além disso, o pecado fere a comunhão com a Igreja, e o sacramento reconcilia com Deus e com ela ao mesmo tempo (1440 e 1445)."
                    )),
                    question(t(
                        "¿Qué hace el padre antes de que el hijo termine de hablar?",
                        "What does the father do before the son finishes speaking?",
                        "O que o pai faz antes que o filho termine de falar?"
                    ), t(
                        "Lo ve de lejos, se conmueve, corre, lo abraza y lo besa; después manda traer el mejor vestido, el anillo y preparar un banquete. El Catecismo ve en ello la acogida generosa y la alegría de Dios ante quien se convierte (1439).",
                        "He sees him from afar, is moved, runs, embraces and kisses him; then he orders the best robe and a ring to be brought and a banquet prepared. The Catechism sees here God’s generous welcome and joy towards whoever converts (1439).",
                        "Ele o vê de longe, se comove, corre, o abraça e o beija; depois manda trazer a melhor túnica, o anel e preparar um banquete. O Catecismo vê nisso o acolhimento generoso e a alegria de Deus diante de quem se converte (1439)."
                    ))
                ),
                objectives = listOf(
                    t("Explicar por qué el perdón sacramental pasa por el ministerio de la Iglesia", "Explain why sacramental forgiveness passes through the Church’s ministry", "Explicar por que o perdão sacramental passa pelo ministério da Igreja"),
                    t("Reconocer en la parábola los pasos de la conversión", "Recognize the steps of conversion in the parable", "Reconhecer na parábola os passos da conversão")
                ),
                lectio = t(
                    "En Juan 20,21-23 señala los cuatro gestos de Jesús: da la paz, envía, sopla y da el poder de perdonar. En Lucas 15,11-24 sigue el recorrido del hijo y fíjate en qué hace el padre en cada momento.",
                    "In John 20:21-23 mark Jesus’ four actions: he gives peace, sends, breathes and gives the power to forgive. In Luke 15:11-24 follow the son’s journey and notice what the father does at each moment.",
                    "Em João 20,21-23 assinale os quatro gestos de Jesus: dá a paz, envia, sopra e dá o poder de perdoar. Em Lucas 15,11-24 siga o percurso do filho e observe o que o pai faz em cada momento."
                ),
                meditatio = t(
                    "¿Vivo la confesión como un trámite que temo o como un regreso a casa? ¿Qué me impide dar el primer paso de volver?",
                    "Do I experience confession as a procedure I fear or as a return home? What stops me from taking the first step back?",
                    "Vivo a confissão como uma formalidade que temo ou como uma volta para casa? O que me impede de dar o primeiro passo de volta?"
                ),
                oratio = t(
                    "Habla con Dios con confianza sobre aquello que necesitas que perdone. Puedes hacer tuyas las palabras del hijo, tal como las leíste en el pasaje.",
                    "Talk to God with trust about what you need him to forgive. You may make the son’s words your own, as you read them in the passage.",
                    "Fale com Deus com confiança sobre aquilo que você precisa que ele perdoe. Pode fazer suas as palavras do filho, tal como as leu na passagem."
                ),
                contemplatio = t(
                    "Permanece en silencio imaginando el abrazo del padre. No necesitas decir nada más: déjate recibir.",
                    "Remain in silence imagining the father’s embrace. You need say nothing more: let yourself be welcomed.",
                    "Permaneça em silêncio imaginando o abraço do pai. Não precisa dizer mais nada: deixe-se acolher."
                ),
                action = t(
                    "Consulta los horarios de confesión de tu parroquia. Si llevas tiempo sin confesarte, elige un día de esta semana o la próxima y prepara antes un examen de conciencia.",
                    "Check the confession times at your parish. If it has been a while since your last confession, choose a day this week or next and prepare an examination of conscience beforehand.",
                    "Consulte os horários de confissão da sua paróquia. Se faz tempo que não se confessa, escolha um dia desta semana ou da próxima e prepare antes um exame de consciência."
                ),
                sources = listOf(
                    ccc(1439, 1442), ccc(1444, 1446), ccc(1458), ccc(1461), ccc(1468), ccc(1485),
                    holySee("dim_5_6", t("Dives in misericordia, 5-6", "Dives in misericordia, 5-6", "Dives in misericordia, 5-6"),
                        "john-paul-ii/{l}/encyclicals/documents/hf_jp-ii_enc_30111980_dives-in-misericordia.html")
                )
            ),
            lesson(
                "sac_5_anointing", "track_sacraments", 5,
                t("Unción de los Enfermos: Sanación y Fortaleza", "Anointing of the Sick: Comfort and Healing", "Unção dos Enfermos: Conforto e Cura"),
                "Santiago 5, 14-15 y Marcos 6, 12-13", listOf("jam 5:14-15", "mar 6:12-13"),
                summary = t(
                    "La Unción de los enfermos da una gracia especial a quien atraviesa una enfermedad grave o la fragilidad de la vejez. No es solo para el momento de la muerte: el tiempo oportuno llega cuando alguien empieza a estar en peligro por enfermedad o vejez (Catecismo 1514 y 1527).",
                    "The Anointing of the Sick gives a special grace to anyone going through serious illness or the frailty of old age. It is not only for the moment of death: the fitting time comes when someone begins to be in danger because of illness or old age (Catechism 1514 and 1527).",
                    "A Unção dos enfermos dá uma graça especial a quem atravessa uma doença grave ou a fragilidade da velhice. Não é só para o momento da morte: o tempo oportuno chega quando alguém começa a estar em perigo por doença ou velhice (Catecismo 1514 e 1527)."
                ),
                context = t(
                    "La carta de Santiago termina con consejos prácticos sobre la oración en cada situación: quien sufre, que ore; quien está alegre, que cante; quien está enfermo, que llame a los presbíteros de la Iglesia. En Marcos 6, Jesús envía a los Doce de dos en dos: predican la conversión, expulsan demonios y ungen con aceite a muchos enfermos, que se curan.",
                    "The Letter of James ends with practical advice about prayer in every situation: whoever suffers should pray; whoever is cheerful should sing; whoever is sick should call the presbyters of the Church. In Mark 6 Jesus sends out the Twelve two by two: they preach repentance, cast out demons and anoint many sick people with oil, who are healed.",
                    "A carta de Tiago termina com conselhos práticos sobre a oração em cada situação: quem sofre, reze; quem está alegre, cante; quem está doente, chame os presbíteros da Igreja. Em Marcos 6, Jesus envia os Doze dois a dois: pregam a conversão, expulsam demônios e ungem com óleo muitos doentes, que são curados."
                ),
                sections = listOf(
                    section(t("Un rito de la Iglesia apostólica", "A rite of the apostolic Church", "Um rito da Igreja apostólica"), t(
                        "Jesús asocia a sus discípulos a su compasión por los enfermos, como muestra Marcos 6 (Catecismo 1506). La Iglesia apostólica tenía un rito propio para ellos, que atestigua Santiago (1510). La fe de la Iglesia confiesa que esta unción fue instituida por Cristo como verdadero sacramento: insinuada por Marcos, recomendada y promulgada por Santiago (1511). Hoy, en el rito romano, se unge al enfermo en la frente y en las manos con aceite bendecido, mientras el sacerdote ora por él (1513).",
                        "Jesus associates his disciples with his compassion for the sick, as Mark 6 shows (Catechism 1506). The apostolic Church had its own rite for them, attested by James (1510). The Church’s faith confesses that this anointing was instituted by Christ as a true sacrament: alluded to by Mark, recommended and promulgated by James (1511). Today in the Roman Rite the sick person is anointed on the forehead and hands with blessed oil while the priest prays for them (1513).",
                        "Jesus associa seus discípulos à sua compaixão pelos doentes, como mostra Marcos 6 (Catecismo 1506). A Igreja apostólica tinha um rito próprio para eles, atestado por Tiago (1510). A fé da Igreja professa que esta unção foi instituída por Cristo como verdadeiro sacramento: insinuada por Marcos, recomendada e promulgada por Tiago (1511). Hoje, no rito romano, o doente é ungido na fronte e nas mãos com óleo abençoado, enquanto o sacerdote reza por ele (1513)."
                    )),
                    section(t("No solo al final de la vida", "Not only at the end of life", "Não só no fim da vida"), t(
                        "Con el tiempo se reservó casi solo a los moribundos y se llamó «extremaunción». El Concilio Vaticano II recordó que no es un sacramento solo para quienes están a punto de morir (Sacrosanctum Concilium 73; Catecismo 1514). Puede repetirse si la enfermedad se agrava o llega otra grave, y conviene recibirlo antes de una operación seria o en la fragilidad de la vejez (1515). Su primera gracia es fortaleza, paz y ánimo; une al enfermo a la pasión de Cristo y puede llevar a la curación del alma, y también del cuerpo si Dios lo quiere (1520-1521).",
                        "Over time it came to be reserved almost only for the dying and was called “Extreme Unction”. The Second Vatican Council recalled that it is not a sacrament only for those at the point of death (Sacrosanctum Concilium 73; Catechism 1514). It may be repeated if the illness worsens or another serious one comes, and it is fitting to receive it before a serious operation or in the frailty of old age (1515). Its first grace is strength, peace and courage; it unites the sick person to Christ’s Passion and can lead to healing of the soul, and of the body too if such is God’s will (1520-1521).",
                        "Com o tempo, foi reservada quase só aos moribundos e chamada “extrema-unção”. O Concílio Vaticano II lembrou que não é um sacramento só para quem está prestes a morrer (Sacrosanctum Concilium 73; Catecismo 1514). Pode ser repetida se a doença se agravar ou vier outra grave, e convém recebê-la antes de uma operação séria ou na fragilidade da velhice (1515). Sua primeira graça é fortaleza, paz e ânimo; une o doente à paixão de Cristo e pode levar à cura da alma, e também do corpo se Deus quiser (1520-1521)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿Hay que esperar a la agonía para pedir la Unción?",
                        "Must one wait until the final agony to ask for the Anointing?",
                        "É preciso esperar a agonia para pedir a Unção?"
                    ), t(
                        "No. El tiempo oportuno llega en cuanto alguien empieza a estar en peligro por enfermedad o vejez (Sacrosanctum Concilium 73; Catecismo 1514). También es conveniente antes de una operación seria (1515).",
                        "No. The fitting time comes as soon as someone begins to be in danger because of illness or old age (Sacrosanctum Concilium 73; Catechism 1514). It is also fitting before a serious operation (1515).",
                        "Não. O tempo oportuno chega assim que alguém começa a estar em perigo por doença ou velhice (Sacrosanctum Concilium 73; Catecismo 1514). Também é conveniente antes de uma operação séria (1515)."
                    )),
                    question(t(
                        "¿La Unción garantiza la curación física?",
                        "Does the Anointing guarantee physical healing?",
                        "A Unção garante a cura física?"
                    ), t(
                        "No la garantiza. Su primera gracia es fortaleza, paz y ánimo ante la enfermedad; conduce a la curación del alma y también del cuerpo si Dios lo quiere (Catecismo 1520). El Catecismo reconoce que ni las oraciones más intensas obtienen siempre la curación (1508). No sustituye los cuidados médicos.",
                        "It does not guarantee it. Its first grace is strength, peace and courage in the face of illness; it leads to healing of the soul and of the body too if such is God’s will (Catechism 1520). The Catechism acknowledges that even the most intense prayers do not always obtain healing (1508). It does not replace medical care.",
                        "Não a garante. Sua primeira graça é fortaleza, paz e ânimo diante da doença; conduz à cura da alma e também do corpo se Deus quiser (Catecismo 1520). O Catecismo reconhece que nem as orações mais intensas obtêm sempre a cura (1508). Não substitui os cuidados médicos."
                    ))
                ),
                objectives = listOf(
                    t("Relacionar Santiago 5 y Marcos 6 con la Unción de los enfermos", "Relate James 5 and Mark 6 to the Anointing of the Sick", "Relacionar Tiago 5 e Marcos 6 com a Unção dos enfermos"),
                    t("Saber cuándo es oportuno pedir este sacramento", "Know when it is fitting to ask for this sacrament", "Saber quando é oportuno pedir este sacramento")
                ),
                lectio = t(
                    "En Santiago 5,14-15 señala quién llama, a quién llama, los dos gestos de los presbíteros y lo que se promete. En Marcos 6,12-13 enumera lo que hacen los Doce enviados por Jesús.",
                    "In James 5:14-15 mark who calls, whom they call, the presbyters’ two actions and what is promised. In Mark 6:12-13 list what the Twelve sent by Jesus do.",
                    "Em Tiago 5,14-15 assinale quem chama, a quem chama, os dois gestos dos presbíteros e o que se promete. Em Marcos 6,12-13 enumere o que fazem os Doze enviados por Jesus."
                ),
                meditatio = t(
                    "¿Cómo vivo mis propias limitaciones físicas? ¿Conozco a alguien enfermo o muy mayor que podría necesitar este sacramento y no lo sabe?",
                    "How do I live with my own physical limitations? Do I know someone ill or very elderly who might need this sacrament and does not know about it?",
                    "Como vivo minhas próprias limitações físicas? Conheço alguém doente ou muito idoso que poderia precisar deste sacramento e não sabe?"
                ),
                oratio = t(
                    "Presenta a Dios, con tus palabras, a las personas enfermas que conoces. Pide para ellas fortaleza y paz, y para ti la capacidad de acompañarlas.",
                    "Present to God, in your own words, the sick people you know. Ask for strength and peace for them, and for yourself the ability to accompany them.",
                    "Apresente a Deus, com suas palavras, as pessoas doentes que conhece. Peça para elas fortaleza e paz, e para você a capacidade de acompanhá-las."
                ),
                contemplatio = t(
                    "Permanece en silencio con la imagen de los discípulos que ungen con aceite a los enfermos. Presenta ante Dios tu propio cuerpo, con sus límites, sin pedir nada por un momento.",
                    "Remain in silence with the image of the disciples anointing the sick with oil. Present your own body to God, with its limits, without asking for anything for a moment.",
                    "Permaneça em silêncio com a imagem dos discípulos que ungem os doentes com óleo. Apresente a Deus o seu próprio corpo, com seus limites, sem pedir nada por um momento."
                ),
                action = t(
                    "Llama o visita hoy a una persona enferma o mayor. Si alguien cercano está gravemente enfermo, puedes ofrecerle ayuda para pedir la Unción en su parroquia. Si quieres, reza un misterio del Rosario por ella.",
                    "Call or visit a sick or elderly person today. If someone close to you is seriously ill, you can offer to help them ask their parish for the Anointing. If you wish, pray a decade of the Rosary for them.",
                    "Ligue ou visite hoje uma pessoa doente ou idosa. Se alguém próximo está gravemente doente, pode oferecer-lhe ajuda para pedir a Unção na sua paróquia. Se quiser, reze um mistério do Rosário por ela."
                ),
                sources = listOf(
                    ccc(1499), ccc(1506, 1513), ccc(1514, 1515), ccc(1520, 1523), ccc(1527, 1529),
                    council("sc_73", t("Sacrosanctum Concilium, 73", "Sacrosanctum Concilium, 73", "Sacrosanctum Concilium, 73"), "vat-ii_const_19631204_sacrosanctum-concilium")
                )
            ),
            lesson(
                "sac_6_vocation", "track_sacraments", 6,
                t("Orden Sagrado y Matrimonio: Sacramentos de Comunión", "Holy Orders & Matrimony: Sacraments of Service", "Ordem e Matrimônio: Sacramentos da Comunhão"),
                "Efesios 5, 25-32 y Hebreos 5, 1-6", listOf("eph 5:25-32", "heb 5:1-6"),
                summary = t(
                    "Los sacramentos son siete. Esta lección reúne los dos que el Catecismo llama «al servicio de la comunión»: el Orden y el Matrimonio. Están ordenados a la salvación de los demás y contribuyen a la propia por medio de ese servicio (Catecismo 1534).",
                    "There are seven sacraments. This lesson brings together the two that the Catechism calls sacraments “at the service of communion”: Holy Orders and Matrimony. They are directed towards the salvation of others and contribute to personal salvation through that service (Catechism 1534).",
                    "Os sacramentos são sete. Esta lição reúne os dois que o Catecismo chama “a serviço da comunhão”: a Ordem e o Matrimônio. Estão ordenados à salvação dos outros e contribuem para a própria por meio desse serviço (Catecismo 1534)."
                ),
                context = t(
                    "Efesios 5,25-32 forma parte de unas instrucciones para la vida en familia que comienzan pidiendo a todos estar sujetos unos a otros por respeto a Cristo (5,21). Pablo pide a los maridos amar a sus mujeres como Cristo amó a la Iglesia y se entregó por ella, y cita el Génesis: los dos serán una sola carne. La carta a los Hebreos explica que Jesús es el sumo sacerdote: el versículo 1 describe al sumo sacerdote de la antigua alianza y los versículos 5-6 aplican a Cristo dos salmos.",
                    "Ephesians 5:25-32 belongs to instructions for family life that begin by asking everyone to be subject to one another out of reverence for Christ (5:21). Paul asks husbands to love their wives as Christ loved the Church and gave himself up for her, and quotes Genesis: the two shall be one flesh. The Letter to the Hebrews explains that Jesus is the high priest: verse 1 describes the high priest of the old covenant, and verses 5-6 apply two psalms to Christ.",
                    "Efésios 5,25-32 faz parte de instruções para a vida em família que começam pedindo a todos que se submetam uns aos outros no temor de Cristo (5,21). Paulo pede aos maridos que amem suas mulheres como Cristo amou a Igreja e se entregou por ela, e cita o Gênesis: os dois serão uma só carne. A carta aos Hebreus explica que Jesus é o sumo sacerdote: o versículo 1 descreve o sumo sacerdote da antiga aliança e os versículos 5-6 aplicam a Cristo dois salmos."
                ),
                sections = listOf(
                    section(t("Un gran misterio: Cristo y la Iglesia", "A great mystery: Christ and the Church", "Um grande mistério: Cristo e a Igreja"), t(
                        "La alianza matrimonial entre bautizados fue elevada por Cristo a la dignidad de sacramento (Catecismo 1601). El Catecismo cita Efesios 5 para mostrar que el amor de los esposos está llamado a reflejar el de Cristo, que se entregó por la Iglesia (1616 y 1659). La gracia propia de este sacramento perfecciona el amor de los esposos y fortalece su unidad indisoluble (1641). El texto no pide a uno solo de los esposos la entrega: empieza con la sujeción mutua y exige al marido un amor capaz de dar la vida.",
                        "The marriage covenant between baptized persons has been raised by Christ to the dignity of a sacrament (Catechism 1601). The Catechism quotes Ephesians 5 to show that the spouses’ love is called to reflect that of Christ, who gave himself up for the Church (1616 and 1659). The grace proper to this sacrament perfects the couple’s love and strengthens their indissoluble unity (1641). The text does not ask self-giving of only one spouse: it begins with mutual subjection and demands of the husband a love ready to give his life.",
                        "A aliança matrimonial entre batizados foi elevada por Cristo à dignidade de sacramento (Catecismo 1601). O Catecismo cita Efésios 5 para mostrar que o amor dos esposos é chamado a refletir o de Cristo, que se entregou pela Igreja (1616 e 1659). A graça própria deste sacramento aperfeiçoa o amor dos esposos e fortalece sua unidade indissolúvel (1641). O texto não pede a entrega a um só dos esposos: começa com a submissão mútua e exige do marido um amor capaz de dar a vida."
                    )),
                    section(t("El único sacerdocio de Cristo", "The one priesthood of Christ", "O único sacerdócio de Cristo"), t(
                        "Hebreos no describe una ordenación: presenta a Cristo como sumo sacerdote llamado por Dios. El Catecismo recuerda que el sacerdocio de la antigua alianza, constituido para actuar a favor de los hombres en lo que se refiere a Dios (Hebreos 5,1), se cumple en Cristo, único mediador (1539 y 1544). Ese único sacerdocio se hace presente por el sacerdocio ministerial sin disminuir la unicidad del de Cristo (1545). El Orden es el sacramento por el que la misión confiada a los apóstoles sigue ejerciéndose en la Iglesia, en tres grados: episcopado, presbiterado y diaconado (1536).",
                        "Hebrews does not describe an ordination: it presents Christ as the high priest called by God. The Catechism recalls that the priesthood of the old covenant, appointed to act on behalf of men in relation to God (Hebrews 5:1), is fulfilled in Christ, the one mediator (1539 and 1544). That one priesthood is made present through the ministerial priesthood without diminishing the uniqueness of Christ’s (1545). Holy Orders is the sacrament through which the mission entrusted to the apostles continues to be exercised in the Church, in three degrees: episcopate, presbyterate and diaconate (1536).",
                        "Hebreus não descreve uma ordenação: apresenta Cristo como sumo sacerdote chamado por Deus. O Catecismo recorda que o sacerdócio da antiga aliança, constituído para agir em favor dos homens nas coisas que se referem a Deus (Hebreus 5,1), se cumpre em Cristo, único mediador (1539 e 1544). Esse único sacerdócio se torna presente pelo sacerdócio ministerial sem diminuir a unicidade do de Cristo (1545). A Ordem é o sacramento pelo qual a missão confiada aos apóstolos continua a ser exercida na Igreja, em três graus: episcopado, presbiterado e diaconato (1536)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "Si el curso tiene seis lecciones, ¿hay seis sacramentos?",
                        "If the course has six lessons, are there six sacraments?",
                        "Se o curso tem seis lições, há seis sacramentos?"
                    ), t(
                        "No, son siete. Esta lección reúne el Orden y el Matrimonio porque ambos están ordenados a la salvación de los demás y confieren una misión particular en la Iglesia (Catecismo 1534).",
                        "No, there are seven. This lesson brings together Holy Orders and Matrimony because both are directed towards the salvation of others and confer a particular mission in the Church (Catechism 1534).",
                        "Não, são sete. Esta lição reúne a Ordem e o Matrimônio porque ambos estão ordenados à salvação dos outros e conferem uma missão particular na Igreja (Catecismo 1534)."
                    )),
                    question(t(
                        "¿El sacerdocio ministerial compite con el de Cristo?",
                        "Does the ministerial priesthood compete with Christ’s?",
                        "O sacerdócio ministerial concorre com o de Cristo?"
                    ), t(
                        "No. Solo Cristo es el verdadero sacerdote; los demás son sus ministros. Su único sacerdocio se hace presente por el sacerdocio ministerial (Catecismo 1545). Todos los bautizados participan además, de otro modo, en ese mismo sacerdocio (1546-1547).",
                        "No. Only Christ is the true priest; the others are his ministers. His one priesthood is made present through the ministerial priesthood (Catechism 1545). All the baptized also share, in another way, in that same priesthood (1546-1547).",
                        "Não. Só Cristo é o verdadeiro sacerdote; os outros são seus ministros. Seu único sacerdócio se torna presente pelo sacerdócio ministerial (Catecismo 1545). Todos os batizados participam ainda, de outro modo, desse mesmo sacerdócio (1546-1547)."
                    ))
                ),
                objectives = listOf(
                    t("Explicar por qué el Orden y el Matrimonio son sacramentos al servicio de la comunión", "Explain why Holy Orders and Matrimony are sacraments at the service of communion", "Explicar por que a Ordem e o Matrimônio são sacramentos a serviço da comunhão"),
                    t("Distinguir el sacerdocio de Cristo, el ministerial y el común", "Distinguish Christ’s priesthood, the ministerial priesthood and the common priesthood", "Distinguir o sacerdócio de Cristo, o ministerial e o comum")
                ),
                lectio = t(
                    "En Efesios 5,25-32 señala lo que hace Cristo por la Iglesia y lo que se pide al marido; lee también el versículo 21. En Hebreos 5,1-6 distingue lo que se dice de todo sumo sacerdote (1-4) y lo que se dice de Cristo (5-6).",
                    "In Ephesians 5:25-32 mark what Christ does for the Church and what is asked of the husband; read verse 21 as well. In Hebrews 5:1-6 distinguish what is said of every high priest (1-4) from what is said of Christ (5-6).",
                    "Em Efésios 5,25-32 assinale o que Cristo faz pela Igreja e o que se pede ao marido; leia também o versículo 21. Em Hebreus 5,1-6 distinga o que se diz de todo sumo sacerdote (1-4) do que se diz de Cristo (5-6)."
                ),
                meditatio = t(
                    "¿A quién sirvo con mi propia vocación? ¿Cómo sostengo con mi oración y mi trato a los sacerdotes y a los matrimonios que conozco?",
                    "Whom do I serve through my own vocation? How do I support the priests and married couples I know with my prayer and the way I treat them?",
                    "A quem sirvo com minha própria vocação? Como sustento com minha oração e meu modo de tratar os sacerdotes e os casais que conheço?"
                ),
                oratio = t(
                    "Reza con tus palabras por los sacerdotes de tu parroquia y por un matrimonio concreto que conozcas. Si estás casado, presenta a Dios tu propio matrimonio.",
                    "Pray in your own words for the priests of your parish and for a particular married couple you know. If you are married, present your own marriage to God.",
                    "Reze com suas palavras pelos sacerdotes da sua paróquia e por um casal concreto que conheça. Se é casado, apresente a Deus o seu próprio matrimônio."
                ),
                contemplatio = t(
                    "Permanece en silencio con la imagen de Cristo que se entrega por la Iglesia. Deja que esa entrega ilumine, sin palabras, la vocación que vives o buscas.",
                    "Remain in silence with the image of Christ giving himself up for the Church. Let that self-giving shed light, without words, on the vocation you live or are seeking.",
                    "Permaneça em silêncio com a imagem de Cristo que se entrega pela Igreja. Deixe que essa entrega ilumine, sem palavras, a vocação que você vive ou procura."
                ),
                action = t(
                    "Haz hoy un gesto concreto de servicio en tu familia o en tu comunidad. Si puedes, agradece a un sacerdote o a un matrimonio su testimonio.",
                    "Do one concrete act of service in your family or community today. If you can, thank a priest or a married couple for their witness.",
                    "Faça hoje um gesto concreto de serviço na sua família ou na sua comunidade. Se puder, agradeça a um sacerdote ou a um casal o seu testemunho."
                ),
                sources = listOf(ccc(1533, 1536), ccc(1539, 1547), ccc(1601), ccc(1613, 1617), ccc(1638, 1642), ccc(1659), lumenGentium11)
            )
        )
    )

    // ------------------------------------------------------------------ parables

    private val parables = ScriptureCourseTrack(
        id = "track_parables",
        title = t(
            "Las parábolas del Reino de Dios",
            "The Parables of the Kingdom of God",
            "As parábolas do Reino de Deus"
        ),
        description = t(
            "Seis parábolas leídas en su contexto. Cada lección distingue lo que dice el texto, cómo lo interpreta la Iglesia y qué puede cambiar hoy en tu vida.",
            "Six parables read in context. Each lesson distinguishes what the text says, how the Church interprets it and what it can change in your life today.",
            "Seis parábolas lidas em seu contexto. Cada lição distingue o que o texto diz, como a Igreja o interpreta e o que pode mudar hoje na sua vida."
        ),
        iconName = "AutoStories",
        estimatedMinutes = 120,
        lessons = listOf(
            lesson(
                "par_1_sower", "track_parables", 1,
                t("El Sembrador y las Tierras del Alma", "The Sower & the Soil of the Soul", "O Semeador e as Terras da Alma"),
                "Mateo 13, 1-23", listOf("mat 13:1-23"),
                summary = t(
                    "La semilla es la palabra del Reino, y los terrenos son maneras de escucharla. Jesús mismo explica la parábola. El Catecismo dice que las parábolas son como espejos: ¿soy tierra dura o tierra buena para la palabra? (546).",
                    "The seed is the word of the kingdom, and the kinds of ground are ways of hearing it. Jesus himself explains the parable. The Catechism says the parables are like mirrors: am I hard soil or good earth for the word? (546).",
                    "A semente é a palavra do Reino, e os terrenos são maneiras de escutá-la. O próprio Jesus explica a parábola. O Catecismo diz que as parábolas são como espelhos: sou terra dura ou terra boa para a palavra? (546)."
                ),
                context = t(
                    "Mateo 13 reúne varias parábolas del Reino. Jesús enseña desde una barca a la multitud que está en la orilla. Entre la parábola (versículos 3-9) y su explicación (18-23), los discípulos le preguntan por qué habla en parábolas (10-17). Es una de las pocas parábolas que el propio Jesús explica en los evangelios.",
                    "Matthew 13 gathers several parables of the kingdom. Jesus teaches from a boat to the crowd standing on the shore. Between the parable (verses 3-9) and its explanation (18-23), the disciples ask him why he speaks in parables (10-17). It is one of the few parables that Jesus himself explains in the Gospels.",
                    "Mateus 13 reúne várias parábolas do Reino. Jesus ensina de uma barca à multidão que está na margem. Entre a parábola (versículos 3-9) e sua explicação (18-23), os discípulos lhe perguntam por que fala em parábolas (10-17). É uma das poucas parábolas que o próprio Jesus explica nos evangelhos."
                ),
                sections = listOf(
                    section(t("Lo que cuenta Jesús y lo que explica", "What Jesus tells and what he explains", "O que Jesus conta e o que explica"), t(
                        "En el relato, la misma semilla cae en cuatro terrenos. En la explicación, Jesús dice qué significa cada uno: quien escucha sin entender y pierde la palabra; quien la recibe con alegría pero no tiene raíz y cae en la prueba; quien deja que las preocupaciones del mundo y el engaño de las riquezas la ahoguen; y quien la escucha, la entiende y da fruto. Estas claves están en el propio texto. El Catecismo recoge la imagen: la palabra del Señor es como una semilla, y quien la escucha con fe recibe el Reino, que luego crece por su propia fuerza (543).",
                        "In the story, the same seed falls on four kinds of ground. In the explanation, Jesus says what each one means: someone who hears without understanding and loses the word; someone who receives it with joy but has no root and falls away under trial; someone who lets the cares of the world and the deceitfulness of riches choke it; and someone who hears it, understands it and bears fruit. These keys are in the text itself. The Catechism takes up the image: the word of the Lord is like a seed, and whoever hears it with faith receives the kingdom, which then grows by its own power (543).",
                        "No relato, a mesma semente cai em quatro terrenos. Na explicação, Jesus diz o que significa cada um: quem escuta sem entender e perde a palavra; quem a recebe com alegria mas não tem raiz e cai na provação; quem deixa que as preocupações do mundo e a sedução das riquezas a sufoquem; e quem a escuta, a entende e dá fruto. Essas chaves estão no próprio texto. O Catecismo recolhe a imagem: a palavra do Senhor é como uma semente, e quem a escuta com fé recebe o Reino, que depois cresce por sua própria força (543)."
                    )),
                    section(t("Un espejo para quien escucha", "A mirror for the listener", "Um espelho para quem escuta"), t(
                        "El Catecismo presenta las parábolas como espejos en los que el oyente se reconoce, y cita esta: ¿será tierra dura o tierra buena para la palabra? (546). La aplicación, por tanto, se dirige primero a uno mismo, no a clasificar a los demás. Los cuatro terrenos pueden convivir en una misma persona según las épocas. La Iglesia venera las Escrituras como venera el Cuerpo del Señor, y ofrece a los fieles el pan de vida de la mesa de la Palabra y del Cuerpo de Cristo (Dei Verbum 21). Escuchar bien la palabra es parte de la vida cristiana, no un añadido.",
                        "The Catechism presents the parables as mirrors in which the listener recognizes himself, and it cites this one: will he be hard soil or good earth for the word? (546). The application is therefore addressed first to oneself, rather than to classifying others. All four kinds of ground can coexist in one person at different times. The Church venerates the Scriptures as she venerates the Body of the Lord, and offers the faithful the bread of life from the table of both God’s word and Christ’s body (Dei Verbum 21). Listening well to the word is part of Christian life, not an extra.",
                        "O Catecismo apresenta as parábolas como espelhos nos quais o ouvinte se reconhece, e cita esta: será ele terra dura ou terra boa para a palavra? (546). A aplicação, portanto, dirige-se primeiro a si mesmo, não a classificar os outros. Os quatro terrenos podem conviver numa mesma pessoa em épocas diferentes. A Igreja venera as Escrituras como venera o Corpo do Senhor, e oferece aos fiéis o pão da vida da mesa da Palavra e do Corpo de Cristo (Dei Verbum 21). Escutar bem a palavra é parte da vida cristã, não um acréscimo."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿Quién explica esta parábola?",
                        "Who explains this parable?",
                        "Quem explica esta parábola?"
                    ), t(
                        "El propio Jesús, en los versículos 18-23. Por eso conviene leer la explicación antes de buscar otros sentidos: la semilla es la palabra del Reino y los terrenos son maneras de recibirla.",
                        "Jesus himself, in verses 18-23. This is why it is worth reading the explanation before looking for other meanings: the seed is the word of the kingdom and the kinds of ground are ways of receiving it.",
                        "O próprio Jesus, nos versículos 18-23. Por isso convém ler a explicação antes de buscar outros sentidos: a semente é a palavra do Reino e os terrenos são maneiras de recebê-la."
                    )),
                    question(t(
                        "¿Por qué no da fruto la semilla en tres de los terrenos?",
                        "Why does the seed not bear fruit on three of the kinds of ground?",
                        "Por que a semente não dá fruto em três dos terrenos?"
                    ), t(
                        "No porque la semilla sea distinta: es la misma en los cuatro casos. Lo que cambia es la acogida, como explica Jesús: falta de comprensión, falta de raíz ante la prueba, y preocupaciones y riquezas que la ahogan.",
                        "Not because the seed is different: it is the same in all four cases. What changes is how it is received, as Jesus explains: lack of understanding, lack of root under trial, and cares and riches that choke it.",
                        "Não porque a semente seja diferente: é a mesma nos quatro casos. O que muda é o acolhimento, como explica Jesus: falta de compreensão, falta de raiz diante da provação, e preocupações e riquezas que a sufocam."
                    ))
                ),
                objectives = listOf(
                    t("Distinguir la parábola de la explicación que da Jesús", "Distinguish the parable from the explanation Jesus gives", "Distinguir a parábola da explicação que Jesus dá"),
                    t("Aplicar la imagen de los terrenos a la propia escucha", "Apply the image of the kinds of ground to one’s own listening", "Aplicar a imagem dos terrenos à própria escuta")
                ),
                lectio = t(
                    "Lee primero la parábola (versículos 3-9) y después la explicación (18-23). Haz dos columnas: cada terreno y lo que Jesús dice que significa. Fíjate también en la pregunta de los discípulos (10).",
                    "Read the parable first (verses 3-9) and then the explanation (18-23). Make two columns: each kind of ground and what Jesus says it means. Notice the disciples’ question too (10).",
                    "Leia primeiro a parábola (versículos 3-9) e depois a explicação (18-23). Faça duas colunas: cada terreno e o que Jesus diz que significa. Observe também a pergunta dos discípulos (10)."
                ),
                meditatio = t(
                    "¿Qué preocupaciones o distracciones ahogan hoy en mí la palabra de Dios? ¿En qué momento de mi vida fui tierra buena y qué lo hizo posible?",
                    "Which worries or distractions are choking God’s word in me today? At what moment in my life was I good soil, and what made it possible?",
                    "Que preocupações ou distrações sufocam hoje em mim a palavra de Deus? Em que momento da minha vida fui terra boa e o que o tornou possível?"
                ),
                oratio = t(
                    "Habla con Dios, con tus palabras, de lo que impide que su palabra eche raíz en ti, y pídele un corazón capaz de escucharla.",
                    "Speak to God in your own words about what keeps his word from taking root in you, and ask him for a heart able to listen to it.",
                    "Fale com Deus, com suas palavras, sobre o que impede que sua palavra crie raiz em você, e peça-lhe um coração capaz de escutá-la."
                ),
                contemplatio = t(
                    "Permanece en silencio como tierra que recibe la semilla. No hace falta entender todo: basta con dejar que una frase del pasaje caiga en ti y quede allí.",
                    "Remain in silence like ground receiving the seed. You need not understand everything: just let one phrase of the passage fall into you and stay there.",
                    "Permaneça em silêncio como terra que recebe a semente. Não é preciso entender tudo: basta deixar que uma frase da passagem caia em você e fique ali."
                ),
                action = t(
                    "Reserva hoy quince minutos sin pantallas ni notificaciones para leer de nuevo el pasaje en silencio.",
                    "Set aside fifteen minutes today without screens or notifications to read the passage again in silence.",
                    "Reserve hoje quinze minutos sem telas nem notificações para ler de novo a passagem em silêncio."
                ),
                sources = listOf(
                    ccc(543, 546),
                    council("dv_21", t("Dei Verbum, 21", "Dei Verbum, 21", "Dei Verbum, 21"), "vat-ii_const_19651118_dei-verbum")
                )
            ),
            lesson(
                "par_2_samaritan", "track_parables", 2,
                t("El Buen Samaritano: El Amor sin Fronteras", "The Good Samaritan: Boundless Charity", "O Bom Samaritano: Amor Sem Fronteiras"),
                "Lucas 10, 25-37", listOf("luk 10:25-37"),
                summary = t(
                    "Un maestro de la Ley pregunta quién es su prójimo. Jesús responde con una parábola y le devuelve otra pregunta: quién se hizo prójimo del herido. Prójimo es cualquiera que me necesita y a quien puedo ayudar (Deus caritas est 15).",
                    "A lawyer asks who his neighbor is. Jesus answers with a parable and returns another question: who became a neighbor to the wounded man? My neighbor is anyone who needs me and whom I can help (Deus caritas est 15).",
                    "Um doutor da Lei pergunta quem é o seu próximo. Jesus responde com uma parábola e lhe devolve outra pergunta: quem se fez próximo do ferido? Próximo é qualquer um que precisa de mim e a quem posso ajudar (Deus caritas est 15)."
                ),
                context = t(
                    "Un experto en la Ley pregunta a Jesús, para ponerlo a prueba, qué debe hacer para heredar la vida eterna. Él mismo responde con el doble mandamiento del amor a Dios y al prójimo, y luego pregunta quién es su prójimo. El camino de Jerusalén a Jericó baja por una zona desértica. Judíos y samaritanos estaban enfrentados desde hacía siglos, por eso sorprende quién es el que se detiene.",
                    "An expert in the Law asks Jesus, to test him, what he must do to inherit eternal life. He himself answers with the double commandment of love of God and neighbor, and then asks who his neighbor is. The road from Jerusalem to Jericho descends through desert country. Jews and Samaritans had been at odds for centuries, which is why it is surprising who stops.",
                    "Um especialista na Lei pergunta a Jesus, para pô-lo à prova, o que deve fazer para herdar a vida eterna. Ele mesmo responde com o duplo mandamento do amor a Deus e ao próximo, e depois pergunta quem é o seu próximo. O caminho de Jerusalém a Jericó desce por uma região desértica. Judeus e samaritanos estavam em conflito havia séculos; por isso surpreende quem é o que para."
                ),
                sections = listOf(
                    section(t("De «¿quién es mi prójimo?» a hacerse prójimo", "From “who is my neighbor?” to becoming a neighbor", "De “quem é o meu próximo?” a fazer-se próximo"), t(
                        "Jesús no define una lista de personas a las que hay que amar. Al final cambia la pregunta: no «quién es mi prójimo», sino quién se comportó como prójimo. Benedicto XVI explica que la parábola elimina el límite que reducía el prójimo a los del propio pueblo: cualquiera que me necesita y a quien puedo ayudar es mi prójimo; un amor universal, pero concreto (Deus caritas est 15). Francisco dedica a esta parábola el capítulo segundo de Fratelli tutti y subraya que se trata de hacernos prójimos de todos (Fratelli tutti 80-81).",
                        "Jesus does not define a list of people to be loved. At the end he changes the question: not “who is my neighbor?” but who acted as a neighbor. Benedict XVI explains that the parable abolishes the limit that reduced the neighbor to one’s own people: anyone who needs me and whom I can help is my neighbor; a universal love, yet a concrete one (Deus caritas est 15). Francis devotes the second chapter of Fratelli tutti to this parable and stresses that it is about making ourselves neighbors to all (Fratelli tutti 80-81).",
                        "Jesus não define uma lista de pessoas que se devem amar. No final muda a pergunta: não “quem é o meu próximo?”, mas quem se comportou como próximo. Bento XVI explica que a parábola elimina o limite que reduzia o próximo aos do próprio povo: qualquer um que precisa de mim e a quem posso ajudar é meu próximo; um amor universal, mas concreto (Deus caritas est 15). Francisco dedica a esta parábola o segundo capítulo da Fratelli tutti e sublinha que se trata de nos fazermos próximos de todos (Fratelli tutti 80-81)."
                    )),
                    section(t("Una compasión que actúa", "Compassion that acts", "Uma compaixão que age"), t(
                        "El samaritano ve, se compadece y actúa: se acerca, cura las heridas con aceite y vino, lo venda, lo lleva a una posada, paga y se compromete a volver. El sacerdote y el levita también ven, pero pasan de largo. El Catecismo pide amar como Cristo, incluso a los enemigos, y hacerse prójimo de los más lejanos (1825), sobre todo cuando se trata de los más desfavorecidos (1932). Las obras de misericordia, corporales y espirituales, son la forma concreta de esta caridad (2447).",
                        "The Samaritan sees, is moved with compassion and acts: he approaches, treats the wounds with oil and wine, bandages them, takes the man to an inn, pays and promises to return. The priest and the Levite also see, but pass by. The Catechism asks us to love as Christ does, even our enemies, and to make ourselves the neighbor of those farthest away (1825), above all when it involves the disadvantaged (1932). The works of mercy, corporal and spiritual, are the concrete form of this charity (2447).",
                        "O samaritano vê, se compadece e age: aproxima-se, trata as feridas com óleo e vinho, faz curativos, leva-o a uma hospedaria, paga e se compromete a voltar. O sacerdote e o levita também veem, mas passam adiante. O Catecismo pede amar como Cristo, até os inimigos, e fazer-se próximo dos mais distantes (1825), sobretudo quando se trata dos mais desfavorecidos (1932). As obras de misericórdia, corporais e espirituais, são a forma concreta dessa caridade (2447)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿Qué pregunta cambia Jesús al final?",
                        "Which question does Jesus change at the end?",
                        "Que pergunta Jesus muda no final?"
                    ), t(
                        "El maestro de la Ley pregunta «¿quién es mi prójimo?». Jesús le pregunta cuál de los tres se hizo prójimo del herido. El acento pasa de definir quién merece mi amor a hacerme yo cercano de quien lo necesita.",
                        "The lawyer asks “who is my neighbor?”. Jesus asks him which of the three became a neighbor to the wounded man. The emphasis shifts from defining who deserves my love to making myself close to whoever needs it.",
                        "O doutor da Lei pergunta “quem é o meu próximo?”. Jesus lhe pergunta qual dos três se fez próximo do ferido. O acento passa de definir quem merece o meu amor a eu me fazer próximo de quem precisa."
                    )),
                    question(t(
                        "¿El prójimo es solo quien pertenece a mi grupo?",
                        "Is my neighbor only someone who belongs to my group?",
                        "O próximo é só quem pertence ao meu grupo?"
                    ), t(
                        "No. Quien ayuda es un samaritano, alguien de un pueblo enfrentado al del herido. Según Deus caritas est 15, la parábola elimina ese límite: es prójimo cualquiera que me necesita y a quien puedo ayudar.",
                        "No. The one who helps is a Samaritan, someone from a people at odds with the wounded man’s. According to Deus caritas est 15, the parable abolishes that limit: anyone who needs me and whom I can help is my neighbor.",
                        "Não. Quem ajuda é um samaritano, alguém de um povo em conflito com o do ferido. Segundo a Deus caritas est 15, a parábola elimina esse limite: é próximo qualquer um que precisa de mim e a quem posso ajudar."
                    ))
                ),
                objectives = listOf(
                    t("Explicar cómo Jesús cambia la pregunta del maestro de la Ley", "Explain how Jesus changes the lawyer’s question", "Explicar como Jesus muda a pergunta do doutor da Lei"),
                    t("Reconocer las obras de misericordia como respuesta concreta", "Recognize the works of mercy as a concrete response", "Reconhecer as obras de misericórdia como resposta concreta")
                ),
                lectio = t(
                    "Lee el diálogo inicial (versículos 25-29) y la parábola (30-37). Enumera todos los verbos del samaritano y compara su reacción con la del sacerdote y el levita. Fíjate en las dos preguntas sobre el prójimo.",
                    "Read the opening dialogue (verses 25-29) and the parable (30-37). List all the Samaritan’s verbs and compare his reaction with that of the priest and the Levite. Notice the two questions about the neighbor.",
                    "Leia o diálogo inicial (versículos 25-29) e a parábola (30-37). Enumere todos os verbos do samaritano e compare sua reação com a do sacerdote e do levita. Observe as duas perguntas sobre o próximo."
                ),
                meditatio = t(
                    "¿Ante quién suelo pasar de largo para no complicarme la vida? ¿Qué me impide detenerme: el tiempo, el miedo, el prejuicio?",
                    "Whom do I tend to pass by so as not to complicate my life? What stops me from stopping: time, fear, prejudice?",
                    "Diante de quem costumo passar adiante para não complicar a vida? O que me impede de parar: o tempo, o medo, o preconceito?"
                ),
                oratio = t(
                    "Presenta a Dios, con tus palabras, a una persona concreta que necesita ayuda, y pídele ojos para ver y valor para detenerte.",
                    "Present to God, in your own words, a particular person who needs help, and ask him for eyes to see and courage to stop.",
                    "Apresente a Deus, com suas palavras, uma pessoa concreta que precisa de ajuda, e peça-lhe olhos para ver e coragem para parar."
                ),
                contemplatio = t(
                    "Permanece en silencio con la imagen del samaritano que se detiene junto al herido. Déjate mirar por Dios con esa misma compasión.",
                    "Remain in silence with the image of the Samaritan stopping beside the wounded man. Let God look at you with that same compassion.",
                    "Permaneça em silêncio com a imagem do samaritano que para junto ao ferido. Deixe-se olhar por Deus com essa mesma compaixão."
                ),
                action = t(
                    "Haz hoy una obra de misericordia corporal o espiritual por alguien que no pueda devolvértela: acompañar, escuchar, visitar, compartir.",
                    "Perform a corporal or spiritual work of mercy today for someone who cannot repay you: accompanying, listening, visiting, sharing.",
                    "Faça hoje uma obra de misericórdia corporal ou espiritual por alguém que não possa retribuí-la: acompanhar, escutar, visitar, partilhar."
                ),
                sources = listOf(
                    ccc(1825), ccc(1931, 1932), ccc(2447),
                    holySee("dce_15", t("Deus caritas est, 15", "Deus caritas est, 15", "Deus caritas est, 15"),
                        "benedict-xvi/{l}/encyclicals/documents/hf_ben-xvi_enc_20051225_deus-caritas-est.html"),
                    holySee("ft_56_86", t("Fratelli tutti, 56-86", "Fratelli tutti, 56-86", "Fratelli tutti, 56-86"),
                        "francesco/{l}/encyclicals/documents/papa-francesco_20201003_enciclica-fratelli-tutti.html")
                )
            ),
            lesson(
                "par_3_prodigal_son", "track_parables", 3,
                t("El Padre Misericordioso y el Hijo Pródigo", "The Merciful Father & the Prodigal Son", "O Pai Misericordioso e o Filho Pródigo"),
                "Lucas 15, 11-32", listOf("luk 15:11-32"),
                summary = t(
                    "La parábola tiene dos hijos, pero su centro es el padre misericordioso (Catecismo 1439). Revela a Dios como un Padre que no se rinde hasta perdonar (Misericordiae vultus 9) y que sale al encuentro de los dos hijos (Lucas 15,20.28).",
                    "The parable has two sons, but its center is the merciful father (Catechism 1439). It reveals God as a Father who never gives up until he has forgiven (Misericordiae vultus 9), and who goes out to meet both sons (Luke 15:20, 28).",
                    "A parábola tem dois filhos, mas seu centro é o pai misericordioso (Catecismo 1439). Revela Deus como um Pai que não desiste até perdoar (Misericordiae vultus 9) e que sai ao encontro dos dois filhos (Lucas 15,20.28)."
                ),
                context = t(
                    "Lucas 15 comienza con una queja: fariseos y escribas critican que Jesús acoja a los pecadores y coma con ellos (15,1-2). Jesús responde con tres parábolas: la oveja perdida, la moneda perdida y el padre con dos hijos. Pedir la herencia en vida era una ruptura grave con el padre. Para un judío, cuidar cerdos, animales impuros según la Ley, expresaba la caída más baja. La parábola termina sin decir si el hijo mayor entra en la fiesta.",
                    "Luke 15 begins with a complaint: Pharisees and scribes criticise Jesus for welcoming sinners and eating with them (15:1-2). Jesus answers with three parables: the lost sheep, the lost coin and the father with two sons. Asking for one’s inheritance while the father was alive was a grave break with him. For a Jew, tending pigs, animals unclean under the Law, expressed the lowest fall. The parable ends without saying whether the elder son goes into the feast.",
                    "Lucas 15 começa com uma queixa: fariseus e escribas criticam que Jesus acolha os pecadores e coma com eles (15,1-2). Jesus responde com três parábolas: a ovelha perdida, a moeda perdida e o pai com dois filhos. Pedir a herança em vida era uma ruptura grave com o pai. Para um judeu, cuidar de porcos, animais impuros segundo a Lei, expressava a queda mais baixa. A parábola termina sem dizer se o filho mais velho entra na festa."
                ),
                sections = listOf(
                    section(t("El centro es el padre", "The center is the father", "O centro é o pai"), t(
                        "El Catecismo recorre la parábola como descripción de la conversión: la falsa libertad, la miseria, la reflexión sobre lo perdido, la decisión de volver y confesar la culpa, y la acogida generosa y la alegría del padre. El vestido, el anillo y el banquete simbolizan la vida nueva de quien vuelve a Dios (1439). Francisco ve en las parábolas de Lucas 15 el núcleo del Evangelio: Dios aparece siempre lleno de alegría cuando perdona (Misericordiae vultus 9). San Juan Pablo II subraya que el padre devuelve al hijo su dignidad (Dives in misericordia 5-6).",
                        "The Catechism goes through the parable as a description of conversion: the illusory freedom, the misery, the reflection on what was lost, the decision to return and confess, and the father’s generous welcome and joy. The robe, the ring and the banquet symbolise the new life of whoever returns to God (1439). Francis sees in the parables of Luke 15 the core of the Gospel: God always appears full of joy when he forgives (Misericordiae vultus 9). Saint John Paul II stresses that the father restores the son’s dignity (Dives in misericordia 5-6).",
                        "O Catecismo percorre a parábola como descrição da conversão: a falsa liberdade, a miséria, a reflexão sobre o que se perdeu, a decisão de voltar e confessar a culpa, e o acolhimento generoso e a alegria do pai. A túnica, o anel e o banquete simbolizam a vida nova de quem volta para Deus (1439). Francisco vê nas parábolas de Lucas 15 o núcleo do Evangelho: Deus aparece sempre cheio de alegria quando perdoa (Misericordiae vultus 9). São João Paulo II sublinha que o pai devolve ao filho sua dignidade (Dives in misericordia 5-6)."
                    )),
                    section(t("El hermano que no quiere entrar", "The brother who will not go in", "O irmão que não quer entrar"), t(
                        "La segunda parte (versículos 25-32) mira al hijo mayor, que nunca se fue pero se enfada y no quiere entrar. El padre sale también a buscarlo y le dice que todo lo suyo es suyo. Jesús cuenta la parábola a quienes murmuraban porque acogía a los pecadores; su final abierto invita a cada oyente a decidir si entra en la alegría del padre. Jesús muestra con palabras y obras la misericordia del Padre y la alegría del cielo por un pecador que se convierte (Catecismo 545). En el Padrenuestro volvemos a Dios como el hijo pródigo (2839).",
                        "The second part (verses 25-32) turns to the elder son, who never left but grows angry and refuses to go in. The father goes out to look for him too and tells him that all he has is his. Jesus tells the parable to those who grumbled because he welcomed sinners; its open ending invites each listener to decide whether to enter the father’s joy. Jesus shows in word and deed the Father’s mercy and heaven’s joy over one sinner who repents (Catechism 545). In the Our Father we return to God like the prodigal son (2839).",
                        "A segunda parte (versículos 25-32) olha para o filho mais velho, que nunca partiu mas se irrita e não quer entrar. O pai sai também para procurá-lo e lhe diz que tudo o que é dele é seu. Jesus conta a parábola a quem murmurava porque ele acolhia os pecadores; seu final aberto convida cada ouvinte a decidir se entra na alegria do pai. Jesus mostra com palavras e obras a misericórdia do Pai e a alegria do céu por um pecador que se converte (Catecismo 545). No Pai-Nosso voltamos a Deus como o filho pródigo (2839)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿Cómo termina la parábola?",
                        "How does the parable end?",
                        "Como termina a parábola?"
                    ), t(
                        "Sin desenlace: el padre sale a hablar con el hijo mayor, pero el texto no dice si entra en la fiesta. El final abierto interpela a quienes criticaban a Jesús y a cada lector.",
                        "Without a resolution: the father goes out to speak with the elder son, but the text does not say whether he goes into the feast. The open ending challenges those who criticised Jesus, and every reader.",
                        "Sem desfecho: o pai sai para falar com o filho mais velho, mas o texto não diz se ele entra na festa. O final aberto interpela quem criticava Jesus e cada leitor."
                    )),
                    question(t(
                        "¿Qué significan el vestido, el anillo y el banquete?",
                        "What do the robe, the ring and the banquet mean?",
                        "O que significam a túnica, o anel e o banquete?"
                    ), t(
                        "Según el Catecismo, son símbolos de la vida nueva, pura, digna y alegre de quien vuelve a Dios y a su familia, que es la Iglesia (1439). El padre no recibe al hijo como jornalero, sino como hijo.",
                        "According to the Catechism, they are symbols of the new life, pure, worthy and joyful, of anyone who returns to God and to his family, which is the Church (1439). The father does not receive his son as a hired servant, but as a son.",
                        "Segundo o Catecismo, são símbolos da vida nova, pura, digna e alegre de quem volta para Deus e para a sua família, que é a Igreja (1439). O pai não recebe o filho como empregado, mas como filho."
                    ))
                ),
                objectives = listOf(
                    t("Situar la parábola en la polémica de Lucas 15,1-2", "Place the parable within the dispute of Luke 15:1-2", "Situar a parábola na polêmica de Lucas 15,1-2"),
                    t("Reconocer en los dos hijos dos maneras de alejarse del padre", "Recognize in the two sons two ways of being far from the father", "Reconhecer nos dois filhos duas maneiras de se afastar do pai")
                ),
                lectio = t(
                    "Lee primero Lucas 15,1-2 y después la parábola. Divide el texto en dos partes: el hijo menor (11-24) y el mayor (25-32). En cada parte, fíjate en lo que hace el padre.",
                    "Read Luke 15:1-2 first and then the parable. Divide the text into two parts: the younger son (11-24) and the elder (25-32). In each part, notice what the father does.",
                    "Leia primeiro Lucas 15,1-2 e depois a parábola. Divida o texto em duas partes: o filho mais novo (11-24) e o mais velho (25-32). Em cada parte, observe o que o pai faz."
                ),
                meditatio = t(
                    "¿Me reconozco más en el hijo que se va o en el que se queda resentido? ¿Me alegro cuando alguien vuelve a Dios?",
                    "Do I recognize myself more in the son who leaves or in the one who stays and resents? Do I rejoice when someone returns to God?",
                    "Reconheço-me mais no filho que parte ou no que fica ressentido? Alegro-me quando alguém volta para Deus?"
                ),
                oratio = t(
                    "Habla con el Padre, con tus palabras, desde el lugar de la parábola en el que hoy te encuentras. Puedes hacer tuyas las palabras del hijo menor, tal como las leíste.",
                    "Talk to the Father in your own words from the place in the parable where you find yourself today. You may make the younger son’s words your own, as you read them.",
                    "Fale com o Pai, com suas palavras, a partir do lugar da parábola em que hoje se encontra. Pode fazer suas as palavras do filho mais novo, tal como as leu."
                ),
                contemplatio = t(
                    "Permanece en silencio con la imagen del padre que ve a su hijo de lejos y corre hacia él. Déjate mirar así.",
                    "Remain in silence with the image of the father who sees his son from afar and runs to him. Let yourself be looked at in that way.",
                    "Permaneça em silêncio com a imagem do pai que vê o filho de longe e corre ao seu encontro. Deixe-se olhar assim."
                ),
                action = t(
                    "Da hoy un paso concreto de reconciliación con alguien con quien guardas distancia o rencor, si puedes hacerlo sin exponerte a un daño: una palabra, un mensaje, una oración por esa persona.",
                    "Take a concrete step of reconciliation today with someone from whom you keep your distance or hold resentment, if you can do so without exposing yourself to harm: a word, a message, a prayer for that person.",
                    "Dê hoje um passo concreto de reconciliação com alguém de quem você guarda distância ou rancor, se puder fazê-lo sem se expor a algum dano: uma palavra, uma mensagem, uma oração por essa pessoa."
                ),
                sources = listOf(
                    ccc(545), ccc(1439), ccc(2839),
                    holySee("mv_9", t("Misericordiae vultus, 9", "Misericordiae vultus, 9", "Misericordiae vultus, 9"),
                        "francesco/{l}/bulls/documents/papa-francesco_bolla_20150411_misericordiae-vultus.html"),
                    holySee("dim_5_6", t("Dives in misericordia, 5-6", "Dives in misericordia, 5-6", "Dives in misericordia, 5-6"),
                        "john-paul-ii/{l}/encyclicals/documents/hf_jp-ii_enc_30111980_dives-in-misericordia.html")
                )
            ),
            lesson(
                "par_4_wheat_tares", "track_parables", 4,
                t("El Trigo y la Cizaña: La Paciencia de Dios", "The Wheat & the Weeds: God's Patience", "O Trigo e o Joio: A Paciência de Deus"),
                "Mateo 13, 24-30. 36-43", listOf("mat 13:24-30,36-43"),
                summary = t(
                    "El bien y el mal crecen juntos en la historia hasta el juicio final, que pertenece a Dios (Catecismo 681). La parábola enseña a no arrancar antes de tiempo lo que solo él puede separar, sin dejar de tomar en serio el mal.",
                    "Good and evil grow together in history until the final judgement, which belongs to God (Catechism 681). The parable teaches us not to uproot ahead of time what only he can separate, without ceasing to take evil seriously.",
                    "O bem e o mal crescem juntos na história até o juízo final, que pertence a Deus (Catecismo 681). A parábola ensina a não arrancar antes do tempo o que só ele pode separar, sem deixar de levar o mal a sério."
                ),
                context = t(
                    "La lección tiene dos fragmentos del mismo capítulo: la parábola (versículos 24-30) y la explicación que Jesús da después a los discípulos en casa (36-43). Entre ambos, el evangelio cuenta otras dos parábolas, la del grano de mostaza y la de la levadura, que aquí no se leen. La cizaña es una hierba que, mientras crece, se parece al trigo.",
                    "The lesson has two fragments of the same chapter: the parable (verses 24-30) and the explanation Jesus later gives the disciples in the house (36-43). Between them the Gospel tells two other parables, the mustard seed and the leaven, which are not read here. The weed is a plant that looks like wheat while it grows.",
                    "A lição tem dois fragmentos do mesmo capítulo: a parábola (versículos 24-30) e a explicação que Jesus dá depois aos discípulos em casa (36-43). Entre os dois, o evangelho conta outras duas parábolas, a do grão de mostarda e a do fermento, que aqui não se leem. O joio é uma erva que, enquanto cresce, se parece com o trigo."
                ),
                sections = listOf(
                    section(t("Lo que dice el texto y cómo lo explica Jesús", "What the text says and how Jesus explains it", "O que diz o texto e como Jesus o explica"), t(
                        "En el relato, un enemigo siembra cizaña entre el trigo; los siervos quieren arrancarla, y el dueño lo impide para no dañar el trigo hasta la siega. En la explicación, Jesús da las claves: el sembrador es el Hijo del hombre, el campo es el mundo, la buena semilla son los hijos del Reino, la cizaña los hijos del maligno, el enemigo es el diablo, la siega es el fin del mundo y los segadores son los ángeles. El Catecismo recoge esta imagen al hablar del juicio final: Cristo vendrá a dar el triunfo definitivo del bien sobre el mal, que como el trigo y la cizaña han crecido juntos en la historia (681-682).",
                        "In the story, an enemy sows weeds among the wheat; the servants want to pull them up, and the master forbids it so as not to harm the wheat until the harvest. In the explanation Jesus gives the keys: the sower is the Son of Man, the field is the world, the good seed are the children of the kingdom, the weeds the children of the evil one, the enemy is the devil, the harvest is the end of the world and the reapers are the angels. The Catechism takes up this image when speaking of the final judgement: Christ will come to achieve the definitive triumph of good over evil, which like the wheat and the tares have grown up together in history (681-682).",
                        "No relato, um inimigo semeia joio no meio do trigo; os servos querem arrancá-lo, e o dono o impede para não prejudicar o trigo até a colheita. Na explicação, Jesus dá as chaves: o semeador é o Filho do Homem, o campo é o mundo, a boa semente são os filhos do Reino, o joio os filhos do maligno, o inimigo é o diabo, a colheita é o fim do mundo e os ceifeiros são os anjos. O Catecismo recolhe essa imagem ao falar do juízo final: Cristo virá dar o triunfo definitivo do bem sobre o mal, que como o trigo e o joio cresceram juntos na história (681-682)."
                    )),
                    section(t("Una aplicación a la Iglesia y a cada uno", "An application to the Church and to each person", "Uma aplicação à Igreja e a cada um"), t(
                        "Jesús dice que el campo es el mundo. El Catecismo aplica además la imagen a la Iglesia y a cada persona: en todos, la cizaña del pecado se mezcla con el buen trigo del Evangelio hasta el fin; por eso la Iglesia es santa y a la vez necesitada siempre de purificación (827, que cita Lumen gentium 8). Esta es una aplicación, distinta de la explicación que da el texto. La paciencia del dueño no significa que el mal no importe: la parábola termina con el juicio (1034 y 1038-1039). Significa que el juicio definitivo pertenece a Dios, no a nuestra impaciencia.",
                        "Jesus says the field is the world. The Catechism also applies the image to the Church and to each person: in everyone, the weeds of sin are mixed with the good wheat of the Gospel until the end; this is why the Church is holy and at the same time always in need of purification (827, quoting Lumen gentium 8). This is an application, distinct from the explanation the text gives. The master’s patience does not mean that evil does not matter: the parable ends with the judgement (1034 and 1038-1039). It means that the definitive judgement belongs to God, not to our impatience.",
                        "Jesus diz que o campo é o mundo. O Catecismo aplica também a imagem à Igreja e a cada pessoa: em todos, o joio do pecado se mistura com o bom trigo do Evangelho até o fim; por isso a Igreja é santa e ao mesmo tempo sempre necessitada de purificação (827, que cita Lumen gentium 8). Esta é uma aplicação, distinta da explicação que o texto dá. A paciência do dono não significa que o mal não importe: a parábola termina com o juízo (1034 e 1038-1039). Significa que o juízo definitivo pertence a Deus, não à nossa impaciência."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "Según la explicación de Jesús, ¿qué es el campo?",
                        "According to Jesus’ explanation, what is the field?",
                        "Segundo a explicação de Jesus, o que é o campo?"
                    ), t(
                        "El mundo (versículo 38). La aplicación a la Iglesia y a cada persona la hace después el Catecismo (827): conviene distinguir lo que dice el texto de cómo lo aplica la Iglesia.",
                        "The world (verse 38). The application to the Church and to each person is made later by the Catechism (827): it is worth distinguishing what the text says from how the Church applies it.",
                        "O mundo (versículo 38). A aplicação à Igreja e a cada pessoa é feita depois pelo Catecismo (827): convém distinguir o que diz o texto de como a Igreja o aplica."
                    )),
                    question(t(
                        "Si el dueño deja crecer la cizaña, ¿da igual el mal?",
                        "If the master lets the weeds grow, does evil not matter?",
                        "Se o dono deixa o joio crescer, o mal não importa?"
                    ), t(
                        "No. La explicación termina con el juicio: los ángeles separarán a los que obran el mal y los justos brillarán como el sol (versículos 41-43; Catecismo 1034). La paciencia se refiere a quién juzga y cuándo, no a aprobar el mal.",
                        "No. The explanation ends with the judgement: the angels will separate the evildoers, and the righteous will shine like the sun (verses 41-43; Catechism 1034). The patience concerns who judges and when, not approving evil.",
                        "Não. A explicação termina com o juízo: os anjos separarão os que praticam o mal, e os justos brilharão como o sol (versículos 41-43; Catecismo 1034). A paciência refere-se a quem julga e quando, não a aprovar o mal."
                    ))
                ),
                objectives = listOf(
                    t("Leer los dos fragmentos y relacionar la parábola con su explicación", "Read both fragments and relate the parable to its explanation", "Ler os dois fragmentos e relacionar a parábola com sua explicação"),
                    t("Distinguir el texto, la interpretación y la aplicación", "Distinguish the text, its interpretation and its application", "Distinguir o texto, a interpretação e a aplicação")
                ),
                lectio = t(
                    "Lee la parábola (24-30) y después la explicación (36-43). Haz una lista con las siete claves que da Jesús. Fíjate en por qué el dueño no quiere arrancar la cizaña.",
                    "Read the parable (24-30) and then the explanation (36-43). List the seven keys Jesus gives. Notice why the master does not want the weeds pulled up.",
                    "Leia a parábola (24-30) e depois a explicação (36-43). Faça uma lista com as sete chaves que Jesus dá. Observe por que o dono não quer arrancar o joio."
                ),
                meditatio = t(
                    "¿Juzgo con prisa a los demás, también dentro de la Iglesia? ¿Reconozco en mí mismo trigo y cizaña?",
                    "Do I judge others hastily, also within the Church? Do I recognize both wheat and weeds in myself?",
                    "Julgo apressadamente os outros, também dentro da Igreja? Reconheço em mim mesmo trigo e joio?"
                ),
                oratio = t(
                    "Pide a Dios, con tus palabras, paciencia con los demás y verdad sobre ti mismo. Reza por la purificación y la santidad de la Iglesia.",
                    "Ask God in your own words for patience with others and truth about yourself. Pray for the purification and holiness of the Church.",
                    "Peça a Deus, com suas palavras, paciência com os outros e verdade sobre si mesmo. Reze pela purificação e pela santidade da Igreja."
                ),
                contemplatio = t(
                    "Permanece en silencio con la imagen del campo donde trigo y cizaña crecen juntos. Deja en manos de Dios la siega y descansa en su paciencia.",
                    "Remain in silence with the image of the field where wheat and weeds grow together. Leave the harvest in God’s hands and rest in his patience.",
                    "Permaneça em silêncio com a imagem do campo onde trigo e joio crescem juntos. Deixe nas mãos de Deus a colheita e descanse na sua paciência."
                ),
                action = t(
                    "Cuando hoy te descubras juzgando con dureza a alguien, nombra en silencio algo bueno de esa persona y confíasela a Dios.",
                    "When you catch yourself judging someone harshly today, silently name something good about that person and entrust them to God.",
                    "Quando hoje se perceber julgando alguém com dureza, nomeie em silêncio algo de bom dessa pessoa e confie-a a Deus."
                ),
                sources = listOf(
                    ccc(681, 682), ccc(827), ccc(1034), ccc(1038, 1039),
                    council("lg_8", t("Lumen gentium, 8", "Lumen gentium, 8", "Lumen gentium, 8"), "vat-ii_const_19641121_lumen-gentium")
                )
            ),
            lesson(
                "par_5_pearl", "track_parables", 5,
                t("El Tesoro Oculto y la Perla Preciosa", "The Hidden Treasure & the Pearl of Great Price", "O Tesouro Escondido e a Pérola Preciosa"),
                "Mateo 13, 44-46", listOf("mat 13:44-46"),
                summary = t(
                    "Dos parábolas breves con el mismo final: quien encuentra el Reino lo vende todo para tenerlo. El Catecismo lo resume así: para ganar el Reino hay que darlo todo (546). El primer motivo no es la renuncia, sino la alegría del hallazgo.",
                    "Two short parables with the same ending: whoever finds the kingdom sells everything to have it. The Catechism sums it up: to gain the kingdom, one must give everything (546). The first motive is not renunciation, but the joy of the find.",
                    "Duas parábolas breves com o mesmo final: quem encontra o Reino vende tudo para tê-lo. O Catecismo o resume assim: para ganhar o Reino é preciso dar tudo (546). O primeiro motivo não é a renúncia, mas a alegria da descoberta."
                ),
                context = t(
                    "Mateo suele decir «Reino de los cielos» donde otros evangelios dicen «Reino de Dios». Las dos parábolas forman una pareja: en la primera, alguien encuentra un tesoro escondido en un campo sin buscarlo; en la segunda, un comerciante busca perlas finas y encuentra una de gran valor. Jesús no explica estas parábolas, a diferencia del sembrador o de la cizaña.",
                    "Matthew usually says “kingdom of heaven” where other Gospels say “kingdom of God”. The two parables form a pair: in the first, someone finds a treasure hidden in a field without looking for it; in the second, a merchant looking for fine pearls finds one of great value. Jesus does not explain these parables, unlike the sower or the weeds.",
                    "Mateus costuma dizer “Reino dos céus” onde outros evangelhos dizem “Reino de Deus”. As duas parábolas formam um par: na primeira, alguém encontra um tesouro escondido num campo sem procurá-lo; na segunda, um comerciante procura pérolas finas e encontra uma de grande valor. Jesus não explica estas parábolas, diferentemente do semeador ou do joio."
                ),
                sections = listOf(
                    section(t("La alegría que lo cambia todo", "The joy that changes everything", "A alegria que muda tudo"), t(
                        "El texto dice que el hombre del campo va y vende todo «por la alegría» de lo encontrado. No vende para merecer el tesoro, sino porque ya lo ha encontrado y vale más que todo lo demás. Las dos parábolas muestran caminos distintos hacia el mismo hallazgo: a uno le sale al paso, el otro lo buscaba. El Catecismo las cita para explicar que, por medio de las parábolas, Jesús invita al banquete del Reino y pide a la vez una elección radical: para ganar el Reino hay que darlo todo (546).",
                        "The text says the man in the field goes and sells everything “for joy” at what he has found. He does not sell to earn the treasure, but because he has already found it and it is worth more than everything else. The two parables show different ways to the same discovery: one person stumbles upon it, the other was searching. The Catechism cites them to explain that through his parables Jesus invites people to the feast of the kingdom and at the same time asks for a radical choice: to gain the kingdom, one must give everything (546).",
                        "O texto diz que o homem do campo vai e vende tudo “pela alegria” do que encontrou. Não vende para merecer o tesouro, mas porque já o encontrou e ele vale mais do que todo o resto. As duas parábolas mostram caminhos diferentes para a mesma descoberta: um tropeça nele, o outro o procurava. O Catecismo as cita para explicar que, por meio das parábolas, Jesus convida ao banquete do Reino e pede ao mesmo tempo uma escolha radical: para ganhar o Reino é preciso dar tudo (546)."
                    )),
                    section(t("Desprendimiento, no desprecio", "Detachment, not contempt", "Desapego, não desprezo"), t(
                        "Jesús pide a sus discípulos preferirlo a él por encima de todo y de todos (Catecismo 2544). El desprendimiento de las riquezas es obligatorio para todos los que quieran entrar en el Reino, y consiste en ordenar bien los afectos para que el uso de los bienes no impida la caridad perfecta (2544-2545). No se trata de despreciar lo que Dios ha creado, ni pide a todos vender literalmente sus bienes: cada uno vive este desprendimiento según su vocación. Abandonarse a la providencia del Padre libera de la inquietud por el mañana (2547).",
                        "Jesus asks his disciples to prefer him to everything and everyone (Catechism 2544). Detachment from riches is obligatory for all who wish to enter the kingdom, and consists in directing one’s affections rightly so that the use of goods does not hinder perfect charity (2544-2545). It is not about despising what God has created, nor does it ask everyone to sell their goods literally: each person lives this detachment according to their vocation. Abandonment to the Father’s providence frees us from anxiety about tomorrow (2547).",
                        "Jesus pede a seus discípulos que o prefiram acima de tudo e de todos (Catecismo 2544). O desapego das riquezas é obrigatório para todos os que querem entrar no Reino, e consiste em ordenar bem os afetos para que o uso dos bens não impeça a caridade perfeita (2544-2545). Não se trata de desprezar o que Deus criou, nem pede a todos que vendam literalmente seus bens: cada um vive esse desapego segundo sua vocação. O abandono à providência do Pai liberta da inquietação pelo amanhã (2547)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿Venden todo con tristeza?",
                        "Do they sell everything sadly?",
                        "Eles vendem tudo com tristeza?"
                    ), t(
                        "No. El versículo 44 dice que el hombre vende todo por la alegría de lo encontrado. La renuncia es consecuencia del hallazgo, no su precio.",
                        "No. Verse 44 says the man sells everything for joy at what he has found. The renunciation is a consequence of the discovery, not its price.",
                        "Não. O versículo 44 diz que o homem vende tudo pela alegria do que encontrou. A renúncia é consequência da descoberta, não o seu preço."
                    )),
                    question(t(
                        "¿Pide Jesús a todos vender literalmente sus bienes?",
                        "Does Jesus ask everyone literally to sell their goods?",
                        "Jesus pede a todos que vendam literalmente seus bens?"
                    ), t(
                        "La parábola habla del valor del Reino. El Catecismo pide a todos el desprendimiento de las riquezas y ordenar bien los afectos (2544-2545). La forma concreta depende de la vocación de cada uno.",
                        "The parable speaks of the worth of the kingdom. The Catechism asks everyone for detachment from riches and for rightly directed affections (2544-2545). The concrete form depends on each person’s vocation.",
                        "A parábola fala do valor do Reino. O Catecismo pede a todos o desapego das riquezas e ordenar bem os afetos (2544-2545). A forma concreta depende da vocação de cada um."
                    ))
                ),
                objectives = listOf(
                    t("Comparar las dos parábolas y su final común", "Compare the two parables and their shared ending", "Comparar as duas parábolas e seu final comum"),
                    t("Explicar el desprendimiento cristiano sin confundirlo con desprecio", "Explain Christian detachment without confusing it with contempt", "Explicar o desapego cristão sem confundi-lo com desprezo")
                ),
                lectio = t(
                    "Lee las dos parábolas y compáralas: quién encuentra, si buscaba o no, qué siente, qué hace. Subraya lo que se repite en ambas.",
                    "Read the two parables and compare them: who finds, whether they were searching, what they feel, what they do. Underline what is repeated in both.",
                    "Leia as duas parábolas e compare-as: quem encontra, se procurava ou não, o que sente, o que faz. Sublinhe o que se repete em ambas."
                ),
                meditatio = t(
                    "¿Qué es para mí hoy el tesoro por el que vale la pena todo? ¿Qué apego me impide vivir con esa alegría?",
                    "What is the treasure worth everything for me today? Which attachment keeps me from living with that joy?",
                    "O que é para mim hoje o tesouro pelo qual vale tudo? Que apego me impede de viver com essa alegria?"
                ),
                oratio = t(
                    "Agradece a Dios, con tus palabras, lo que has encontrado en Cristo, y pídele libertad ante aquello a lo que estás demasiado apegado.",
                    "Thank God in your own words for what you have found in Christ, and ask him for freedom from whatever you are too attached to.",
                    "Agradeça a Deus, com suas palavras, o que encontrou em Cristo, e peça-lhe liberdade diante daquilo a que está apegado demais."
                ),
                contemplatio = t(
                    "Permanece en silencio con la alegría del que encuentra el tesoro. No pienses aún en lo que tendrías que dejar: quédate con el valor de lo encontrado.",
                    "Remain in silence with the joy of the one who finds the treasure. Do not think yet about what you would have to leave: stay with the worth of what was found.",
                    "Permaneça em silêncio com a alegria de quem encontra o tesouro. Não pense ainda no que teria de deixar: fique com o valor do que foi encontrado."
                ),
                action = t(
                    "Identifica hoy un apego concreto (una compra, una costumbre, la aprobación de otros) y haz un gesto pequeño de libertad: renunciar a ello hoy o compartir algo con quien lo necesita.",
                    "Identify a concrete attachment today (a purchase, a habit, other people’s approval) and make a small gesture of freedom: give it up today or share something with someone in need.",
                    "Identifique hoje um apego concreto (uma compra, um costume, a aprovação dos outros) e faça um pequeno gesto de liberdade: renunciar a ele hoje ou partilhar algo com quem precisa."
                ),
                sources = listOf(ccc(546), ccc(2544, 2547))
            ),
            lesson(
                "par_6_pharisee_tax_collector", "track_parables", 6,
                t("El Fariseo y el Publicano: La Verdadera Humildad", "The Pharisee & the Publican: Authentic Humility", "O Fariseu e o Publicano: A Verdadeira Humildade"),
                "Lucas 18, 9-14", listOf("luk 18:9-14"),
                summary = t(
                    "Dos hombres suben al templo a orar, pero solo uno vuelve justificado. El Catecismo resume la enseñanza de esta parábola: la humildad es el fundamento de la oración (2559).",
                    "Two men go up to the temple to pray, but only one goes home justified. The Catechism sums up the teaching of this parable: humility is the foundation of prayer (2559).",
                    "Dois homens sobem ao templo para rezar, mas só um volta justificado. O Catecismo resume o ensinamento desta parábola: a humildade é o fundamento da oração (2559)."
                ),
                context = t(
                    "Lucas dice a quién se dirige la parábola: a algunos que confiaban en sí mismos por considerarse justos y despreciaban a los demás (versículo 9). Los fariseos eran un grupo muy respetado por su fidelidad a la Ley. Los publicanos cobraban impuestos para las autoridades y muchos los consideraban colaboradores y deshonestos. El fariseo ayuna y da el diezmo; el publicano se queda lejos y se golpea el pecho.",
                    "Luke says to whom the parable is addressed: some who trusted in themselves as righteous and despised others (verse 9). The Pharisees were a group highly respected for their fidelity to the Law. Tax collectors collected taxes for the authorities, and many regarded them as collaborators and dishonest. The Pharisee fasts and pays tithes; the tax collector stands far off and beats his breast.",
                    "Lucas diz a quem se dirige a parábola: a alguns que confiavam em si mesmos por se considerarem justos e desprezavam os outros (versículo 9). Os fariseus eram um grupo muito respeitado por sua fidelidade à Lei. Os publicanos cobravam impostos para as autoridades e muitos os consideravam colaboradores e desonestos. O fariseu jejua e dá o dízimo; o publicano fica de longe e bate no peito."
                ),
                sections = listOf(
                    section(t("Dos maneras de presentarse ante Dios", "Two ways of standing before God", "Duas maneiras de se apresentar diante de Deus"), t(
                        "El problema del fariseo no son sus prácticas, que son buenas, sino que ora comparándose y despreciando al otro. El publicano no enumera méritos: pide compasión. El Catecismo comienza su enseñanza sobre la oración con esta pregunta: ¿hablamos desde la altura de nuestro orgullo o desde un corazón humilde y contrito? Y responde, con esta parábola en nota: la humildad es el fundamento de la oración (2559). El Catecismo cuenta esta parábola entre las tres principales sobre la oración que transmite Lucas (2613).",
                        "The Pharisee’s problem is not his practices, which are good, but that he prays by comparing himself and despising the other. The tax collector lists no merits: he asks for mercy. The Catechism begins its teaching on prayer with this question: do we speak from the height of our pride or from a humble and contrite heart? And it answers, with this parable in a footnote: humility is the foundation of prayer (2559). The Catechism counts this parable among the three principal parables on prayer handed on by Luke (2613).",
                        "O problema do fariseu não são suas práticas, que são boas, mas que reza comparando-se e desprezando o outro. O publicano não enumera méritos: pede compaixão. O Catecismo começa seu ensinamento sobre a oração com esta pergunta: falamos da altura do nosso orgulho ou de um coração humilde e contrito? E responde, com esta parábola em nota: a humildade é o fundamento da oração (2559). O Catecismo conta esta parábola entre as três principais sobre a oração transmitidas por Lucas (2613)."
                    )),
                    section(t("Pedir perdón al comenzar", "Asking forgiveness first", "Pedir perdão ao começar"), t(
                        "Según el Catecismo, el primer movimiento de la oración de petición es pedir perdón, como el publicano; es condición de una oración recta y pura (2631). La Iglesia sigue haciendo suya esa súplica: «Kyrie eleison», Señor, ten piedad (2613). La tradición une esta súplica a la invocación del nombre de Jesús en la oración de Jesús, que en su forma más habitual dice: «Señor Jesucristo, Hijo de Dios, ten piedad de nosotros, pecadores»; une el himno de Filipenses 2 con el grito del publicano y de los mendigos ciegos (2667).",
                        "According to the Catechism, the first movement of the prayer of petition is asking forgiveness, like the tax collector; it is a prerequisite for righteous and pure prayer (2631). The Church continues to make this plea her own: “Kyrie eleison”, Lord, have mercy (2613). Tradition joins this plea to the invocation of the name of Jesus in the Jesus Prayer, whose most usual form is: “Lord Jesus Christ, Son of God, have mercy on us sinners”; it combines the hymn of Philippians 2 with the cry of the publican and of the blind beggars (2667).",
                        "Segundo o Catecismo, o primeiro movimento da oração de pedido é pedir perdão, como o publicano; é condição de uma oração reta e pura (2631). A Igreja continua a fazer sua essa súplica: “Kyrie eleison”, Senhor, tende piedade (2613). A tradição une essa súplica à invocação do nome de Jesus na oração de Jesus, que em sua forma mais habitual diz: “Jesus, Cristo, Filho de Deus, Senhor, tende piedade de nós, pecadores!”; une o hino de Filipenses 2 à invocação do publicano e dos mendigos cegos (2667)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿El error del fariseo es ayunar y dar el diezmo?",
                        "Is the Pharisee’s mistake fasting and paying tithes?",
                        "O erro do fariseu é jejuar e dar o dízimo?"
                    ), t(
                        "No. Esas prácticas son buenas. El problema está en confiar en sí mismo y despreciar a los demás, como dice el versículo 9, y en orar comparándose con el publicano.",
                        "No. Those practices are good. The problem lies in trusting in himself and despising others, as verse 9 says, and in praying by comparing himself with the tax collector.",
                        "Não. Essas práticas são boas. O problema está em confiar em si mesmo e desprezar os outros, como diz o versículo 9, e em rezar comparando-se com o publicano."
                    )),
                    question(t(
                        "¿Por qué el publicano vuelve justificado?",
                        "Why does the tax collector go home justified?",
                        "Por que o publicano volta justificado?"
                    ), t(
                        "Porque reconoce su pecado y se confía a la misericordia de Dios. Jesús lo resume en el versículo 14: quien se humilla será enaltecido. El Catecismo ve en su súplica el primer movimiento de toda oración de petición (2631).",
                        "Because he acknowledges his sin and entrusts himself to God’s mercy. Jesus sums it up in verse 14: whoever humbles himself will be exalted. The Catechism sees in his plea the first movement of every prayer of petition (2631).",
                        "Porque reconhece o seu pecado e se confia à misericórdia de Deus. Jesus o resume no versículo 14: quem se humilha será exaltado. O Catecismo vê em sua súplica o primeiro movimento de toda oração de pedido (2631)."
                    ))
                ),
                objectives = listOf(
                    t("Identificar a quién se dirige la parábola", "Identify to whom the parable is addressed", "Identificar a quem se dirige a parábola"),
                    t("Explicar por qué la humildad es el fundamento de la oración", "Explain why humility is the foundation of prayer", "Explicar por que a humildade é o fundamento da oração")
                ),
                lectio = t(
                    "Lee el versículo 9 antes que la parábola. Compara las dos oraciones: dónde está cada uno, de quién habla, qué pide. Termina con la frase final de Jesús (14).",
                    "Read verse 9 before the parable. Compare the two prayers: where each man stands, whom he talks about, what he asks. End with Jesus’ final sentence (14).",
                    "Leia o versículo 9 antes da parábola. Compare as duas orações: onde cada um está, de quem fala, o que pede. Termine com a frase final de Jesus (14)."
                ),
                meditatio = t(
                    "¿Me comparo con otros cuando rezo o cuando pienso en mi fe? ¿Me cuesta reconocer ante Dios que necesito su misericordia?",
                    "Do I compare myself with others when I pray or think about my faith? Do I find it hard to admit before God that I need his mercy?",
                    "Comparo-me com os outros quando rezo ou quando penso na minha fé? Tenho dificuldade em reconhecer diante de Deus que preciso da sua misericórdia?"
                ),
                oratio = t(
                    "Haz tuya la súplica del publicano, tal como la leíste en el pasaje, y quédate en ella sin añadir comparaciones.",
                    "Make the tax collector’s plea your own, as you read it in the passage, and stay with it without adding comparisons.",
                    "Faça sua a súplica do publicano, tal como a leu na passagem, e permaneça nela sem acrescentar comparações."
                ),
                contemplatio = t(
                    "Permanece en silencio repitiendo despacio la oración de Jesús, en la forma que recoge el Catecismo, al ritmo de tu respiración.",
                    "Remain in silence, slowly repeating the Jesus Prayer in the form the Catechism records, at the pace of your breathing.",
                    "Permaneça em silêncio repetindo devagar a oração de Jesus, na forma que o Catecismo recolhe, no ritmo da sua respiração."
                ),
                action = t(
                    "La próxima vez que reces, empieza pidiendo perdón con sencillez antes de pedir otra cosa. Evita hoy un comentario que te ponga por encima de otra persona.",
                    "Next time you pray, begin by simply asking forgiveness before asking for anything else. Today, avoid a remark that puts you above someone else.",
                    "Da próxima vez que rezar, comece pedindo perdão com simplicidade antes de pedir outra coisa. Evite hoje um comentário que o coloque acima de outra pessoa."
                ),
                sources = listOf(ccc(2559), ccc(2613), ccc(2631), ccc(2667))
            )
        )
    )

    // ------------------------------------------------------------------ apostolic teaching

    private val apostolic = ScriptureCourseTrack(
        id = "track_apostolic",
        title = t(
            "Enseñanzas apostólicas y cartas paulinas",
            "Apostolic Teachings & Pauline Epistles",
            "Ensinamentos apostólicos e cartas paulinas"
        ),
        description = t(
            "Tres lecciones sobre cartas de san Pablo: la justificación y la esperanza, el himno a la caridad y la armadura de Dios.",
            "Three lessons on letters of Saint Paul: justification and hope, the hymn to charity and the armor of God.",
            "Três lições sobre cartas de São Paulo: a justificação e a esperança, o hino à caridade e a armadura de Deus."
        ),
        iconName = "MenuBook",
        estimatedMinutes = 60,
        lessons = listOf(
            lesson(
                "apo_1_justification", "track_apostolic", 1,
                t("Paz con Dios y la Esperanza que no Defrauda", "Peace with God & the Hope that Never Fails", "Paz com Deus e a Esperança que Não Decepciona"),
                "Romanos 5, 1-11 y Romanos 8, 35-39", listOf("rom 5:1-11", "rom 8:35-39"),
                summary = t(
                    "La justificación es obra gratuita de Dios: no solo perdona los pecados, sino que santifica y renueva interiormente (Catecismo 1989). De ella nace una esperanza que no defrauda, porque el amor de Dios ha sido derramado en nuestros corazones por el Espíritu Santo (Romanos 5,5; Catecismo 1820).",
                    "Justification is God’s free work: it does not only forgive sins, but sanctifies and renews us inwardly (Catechism 1989). From it springs a hope that does not disappoint, because God’s love has been poured into our hearts through the Holy Spirit (Romans 5:5; Catechism 1820).",
                    "A justificação é obra gratuita de Deus: não só perdoa os pecados, mas santifica e renova interiormente (Catecismo 1989). Dela nasce uma esperança que não decepciona, porque o amor de Deus foi derramado em nossos corações pelo Espírito Santo (Romanos 5,5; Catecismo 1820)."
                ),
                context = t(
                    "Pablo escribe a la comunidad de Roma, que no había fundado. En los capítulos anteriores ha explicado que todos, judíos y paganos, necesitan la gracia y que Dios justifica por la fe en Jesucristo. Romanos 5 saca las consecuencias: paz con Dios, esperanza y la certeza del amor de Dios, que se mostró en que Cristo murió por nosotros cuando aún éramos pecadores. Romanos 8,35-39 es el final de una larga sección sobre la vida en el Espíritu. Son dos pasajes distintos: la lección los lee por separado.",
                    "Paul writes to the community in Rome, which he had not founded. In the earlier chapters he has explained that everyone, Jew and Gentile, needs grace and that God justifies through faith in Jesus Christ. Romans 5 draws the consequences: peace with God, hope and the certainty of God’s love, shown in that Christ died for us while we were still sinners. Romans 8:35-39 closes a long section on life in the Spirit. They are two distinct passages: the lesson reads them separately.",
                    "Paulo escreve à comunidade de Roma, que ele não havia fundado. Nos capítulos anteriores explicou que todos, judeus e pagãos, precisam da graça e que Deus justifica pela fé em Jesus Cristo. Romanos 5 tira as consequências: paz com Deus, esperança e a certeza do amor de Deus, que se mostrou em que Cristo morreu por nós quando ainda éramos pecadores. Romanos 8,35-39 é o final de uma longa seção sobre a vida no Espírito. São duas passagens distintas: a lição as lê separadamente."
                ),
                sections = listOf(
                    section(t("Justificados: perdonados y renovados", "Justified: forgiven and renewed", "Justificados: perdoados e renovados"), t(
                        "La gracia del Espíritu Santo tiene el poder de justificarnos, es decir, de lavarnos de nuestros pecados y comunicarnos la justicia de Dios por la fe en Jesucristo y por el Bautismo (Catecismo 1987). La justificación no es solo la remisión de los pecados, sino también la santificación y renovación del hombre interior (1989). Fue merecida por la pasión de Cristo y se confiere en el Bautismo (1992). Es gracia: un favor gratuito e inmerecido (1996), que no anula la libertad, sino que establece la colaboración entre la gracia de Dios y la respuesta del hombre (1993).",
                        "The grace of the Holy Spirit has the power to justify us, that is, to cleanse us from our sins and to communicate to us the righteousness of God through faith in Jesus Christ and through Baptism (Catechism 1987). Justification is not only the remission of sins, but also the sanctification and renewal of the interior man (1989). It was merited by the Passion of Christ and is conferred in Baptism (1992). It is grace: a free and undeserved favor (1996), which does not cancel freedom but establishes cooperation between God’s grace and human response (1993).",
                        "A graça do Espírito Santo tem o poder de nos justificar, isto é, de nos purificar dos pecados e nos comunicar a justiça de Deus pela fé em Jesus Cristo e pelo Batismo (Catecismo 1987). A justificação não é só a remissão dos pecados, mas também a santificação e a renovação do homem interior (1989). Foi merecida pela paixão de Cristo e é conferida no Batismo (1992). É graça: um favor gratuito e imerecido (1996), que não anula a liberdade, mas estabelece a colaboração entre a graça de Deus e a resposta do homem (1993)."
                    )),
                    section(t("Una esperanza que no defrauda", "A hope that does not disappoint", "Uma esperança que não decepciona"), t(
                        "Romanos 5,5 une esperanza y amor: la esperanza no defrauda porque el amor de Dios ha sido derramado por el Espíritu Santo (Catecismo 733 y 1820). La esperanza es la virtud por la que deseamos el Reino y la vida eterna confiando en las promesas de Cristo, no en nuestras fuerzas (1817); preserva del desaliento y sostiene en el abandono (1818). Romanos 8 no promete que no habrá tribulación, angustia o persecución: las enumera. Lo que afirma es que nada de eso puede separarnos del amor de Dios manifestado en Cristo Jesús.",
                        "Romans 5:5 joins hope and love: hope does not disappoint because God’s love has been poured out through the Holy Spirit (Catechism 733 and 1820). Hope is the virtue by which we desire the kingdom and eternal life, placing our trust in Christ’s promises rather than our own strength (1817); it keeps us from discouragement and sustains us in abandonment (1818). Romans 8 does not promise that there will be no tribulation, distress or persecution: it lists them. What it affirms is that none of these can separate us from the love of God shown in Christ Jesus.",
                        "Romanos 5,5 une esperança e amor: a esperança não decepciona porque o amor de Deus foi derramado pelo Espírito Santo (Catecismo 733 e 1820). A esperança é a virtude pela qual desejamos o Reino e a vida eterna confiando nas promessas de Cristo, não nas nossas forças (1817); preserva do desânimo e sustenta no abandono (1818). Romanos 8 não promete que não haverá tribulação, angústia ou perseguição: ele as enumera. O que afirma é que nada disso pode nos separar do amor de Deus manifestado em Cristo Jesus."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿Ser justificado significa solo que Dios ya no tiene en cuenta mis pecados?",
                        "Does being justified only mean that God no longer counts my sins?",
                        "Ser justificado significa apenas que Deus já não leva em conta os meus pecados?"
                    ), t(
                        "No. Según el Catecismo, la justificación no es solo la remisión de los pecados, sino también la santificación y renovación interior (1989). Dios perdona y, a la vez, transforma.",
                        "No. According to the Catechism, justification is not only the remission of sins but also sanctification and inner renewal (1989). God forgives and, at the same time, transforms.",
                        "Não. Segundo o Catecismo, a justificação não é só a remissão dos pecados, mas também a santificação e a renovação interior (1989). Deus perdoa e, ao mesmo tempo, transforma."
                    )),
                    question(t(
                        "¿Promete Romanos 8 que el creyente no sufrirá?",
                        "Does Romans 8 promise that the believer will not suffer?",
                        "Romanos 8 promete que o crente não sofrerá?"
                    ), t(
                        "No. Pablo enumera tribulaciones, angustia, persecución, hambre, peligro y espada. Afirma que ninguna de ellas puede separarnos del amor de Cristo. La esperanza sostiene en medio de la prueba, no la suprime (Catecismo 1818).",
                        "No. Paul lists tribulation, distress, persecution, hunger, danger and the sword. He affirms that none of them can separate us from the love of Christ. Hope sustains us in the midst of trial; it does not remove it (Catechism 1818).",
                        "Não. Paulo enumera tribulação, angústia, perseguição, fome, perigo e espada. Afirma que nenhuma delas pode nos separar do amor de Cristo. A esperança sustenta no meio da provação, não a suprime (Catecismo 1818)."
                    ))
                ),
                objectives = listOf(
                    t("Explicar qué es la justificación según el Catecismo", "Explain what justification is according to the Catechism", "Explicar o que é a justificação segundo o Catecismo"),
                    t("Relacionar la esperanza cristiana con el amor de Dios derramado por el Espíritu", "Relate Christian hope to God’s love poured out through the Spirit", "Relacionar a esperança cristã com o amor de Deus derramado pelo Espírito")
                ),
                lectio = t(
                    "En Romanos 5,1-11 señala los frutos de la justificación (paz, esperanza, amor) y el versículo que dice cuándo murió Cristo por nosotros. En Romanos 8,35-39 haz la lista de lo que no puede separarnos del amor de Dios.",
                    "In Romans 5:1-11 mark the fruits of justification (peace, hope, love) and the verse that says when Christ died for us. In Romans 8:35-39 list what cannot separate us from God’s love.",
                    "Em Romanos 5,1-11 assinale os frutos da justificação (paz, esperança, amor) e o versículo que diz quando Cristo morreu por nós. Em Romanos 8,35-39 faça a lista do que não pode nos separar do amor de Deus."
                ),
                meditatio = t(
                    "¿Vivo la fe como algo que debo ganar o como un don que he recibido? ¿Qué dificultad actual me hace dudar del amor de Dios?",
                    "Do I live my faith as something I must earn or as a gift I have received? Which present difficulty makes me doubt God’s love?",
                    "Vivo a fé como algo que devo conquistar ou como um dom que recebi? Que dificuldade atual me faz duvidar do amor de Deus?"
                ),
                oratio = t(
                    "Habla con Dios, con tus palabras, de la dificultad que hoy pesa sobre ti, y entrégasela confiando en que nada puede separarte de su amor.",
                    "Talk to God in your own words about the difficulty weighing on you today, and hand it over to him trusting that nothing can separate you from his love.",
                    "Fale com Deus, com suas palavras, da dificuldade que hoje pesa sobre você, e entregue-a a ele confiando que nada pode separá-lo do seu amor."
                ),
                contemplatio = t(
                    "Permanece en silencio con la frase de Romanos 5,5: el amor de Dios ha sido derramado en tu corazón. Recíbelo sin hacer nada más.",
                    "Remain in silence with the words of Romans 5:5: God’s love has been poured into your heart. Receive it without doing anything else.",
                    "Permaneça em silêncio com a frase de Romanos 5,5: o amor de Deus foi derramado em seu coração. Receba-o sem fazer mais nada."
                ),
                action = t(
                    "Elige un versículo de estos pasajes, por ejemplo Romanos 5,5 u 8,35, apréndelo y repítelo hoy en un momento de tensión.",
                    "Choose one verse from these passages, for example Romans 5:5 or 8:35, learn it and repeat it today in a moment of tension.",
                    "Escolha um versículo destas passagens, por exemplo Romanos 5,5 ou 8,35, aprenda-o e repita-o hoje num momento de tensão."
                ),
                sources = listOf(ccc(733), ccc(1817, 1821), ccc(1987, 1996))
            ),
            lesson(
                "apo_2_charity", "track_apostolic", 2,
                t("El Himno a la Caridad Cristiana", "The Hymn of Christian Charity", "O Hino à Caridade Cristã"),
                "1 Corintios 13, 1-13", listOf("1co 13:1-13"),
                summary = t(
                    "La caridad es la virtud por la que amamos a Dios sobre todas las cosas y al prójimo como a nosotros mismos por amor de Dios (Catecismo 1822). Pablo la describe con hechos concretos y la pone por encima de todos los dones: sin ella, nada sirve (1826).",
                    "Charity is the virtue by which we love God above all things and our neighbor as ourselves for the love of God (Catechism 1822). Paul describes it in concrete deeds and places it above every gift: without it, nothing is of use (1826).",
                    "A caridade é a virtude pela qual amamos a Deus sobre todas as coisas e ao próximo como a nós mesmos por amor de Deus (Catecismo 1822). Paulo a descreve com atos concretos e a coloca acima de todos os dons: sem ela, nada serve (1826)."
                ),
                context = t(
                    "En la comunidad de Corinto había rivalidades por los dones espirituales, como hablar en lenguas o profetizar. Los capítulos 12 a 14 de la carta tratan de esos dones, y el capítulo 13 está en medio: Pablo muestra «un camino todavía más excelente» (12,31). Aunque hoy se lee a menudo en las bodas, el texto se escribió para una comunidad dividida.",
                    "In the community at Corinth there were rivalries over spiritual gifts such as speaking in tongues or prophesying. Chapters 12 to 14 of the letter deal with those gifts, and chapter 13 stands in the middle: Paul shows “a still more excellent way” (12:31). Although today it is often read at weddings, the text was written for a divided community.",
                    "Na comunidade de Corinto havia rivalidades pelos dons espirituais, como falar em línguas ou profetizar. Os capítulos 12 a 14 da carta tratam desses dons, e o capítulo 13 está no meio: Paulo mostra “um caminho ainda mais excelente” (12,31). Embora hoje seja lido com frequência nos casamentos, o texto foi escrito para uma comunidade dividida."
                ),
                sections = listOf(
                    section(t("Sin caridad, nada", "Without charity, nothing", "Sem caridade, nada"), t(
                        "Los primeros versículos ponen en la balanza los dones más admirados: lenguas, profecía, conocimiento, fe que mueve montañas, dar todos los bienes. Sin caridad, nada de eso vale. El Catecismo cita estas palabras para afirmar que la caridad es superior a todas las virtudes y la primera de las teologales (1826). Es la forma de todas las virtudes: las anima, las ordena y las eleva a la perfección del amor divino (1827).",
                        "The first verses weigh the most admired gifts: tongues, prophecy, knowledge, faith that moves mountains, giving away all one’s goods. Without charity, none of these is worth anything. The Catechism quotes these words to affirm that charity is superior to all the virtues and the first of the theological virtues (1826). It is the form of all the virtues: it animates them, orders them and raises them to the perfection of divine love (1827).",
                        "Os primeiros versículos põem na balança os dons mais admirados: línguas, profecia, conhecimento, fé que move montanhas, dar todos os bens. Sem caridade, nada disso vale. O Catecismo cita essas palavras para afirmar que a caridade é superior a todas as virtudes e a primeira das teologais (1826). É a forma de todas as virtudes: anima-as, ordena-as e as eleva à perfeição do amor divino (1827)."
                    )),
                    section(t("Una caridad descrita con obras", "Charity described in deeds", "Uma caridade descrita com obras"), t(
                        "Pablo no define la caridad con sentimientos, sino con maneras de actuar: es paciente y servicial, no es envidiosa ni se jacta, no busca su propio interés, no se irrita, todo lo excusa, lo cree, lo espera y lo soporta. El Catecismo reproduce esta descripción (1825) y enumera los frutos de la caridad: alegría, paz y misericordia (1829). Al final, Pablo compara: el conocimiento de ahora es parcial; permanecen la fe, la esperanza y la caridad, y la mayor es la caridad (1826).",
                        "Paul does not define charity by feelings, but by ways of acting: it is patient and kind, it is not envious or boastful, it does not seek its own interests, it is not irritable, it bears, believes, hopes and endures all things. The Catechism reproduces this description (1825) and lists the fruits of charity: joy, peace and mercy (1829). At the end Paul compares: present knowledge is partial; faith, hope and charity remain, and the greatest is charity (1826).",
                        "Paulo não define a caridade por sentimentos, mas por maneiras de agir: é paciente e prestativa, não é invejosa nem se vangloria, não busca o próprio interesse, não se irrita, tudo desculpa, tudo crê, tudo espera e tudo suporta. O Catecismo reproduz essa descrição (1825) e enumera os frutos da caridade: alegria, paz e misericórdia (1829). No final, Paulo compara: o conhecimento de agora é parcial; permanecem a fé, a esperança e a caridade, e a maior é a caridade (1826)."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿Para quién escribió Pablo este himno?",
                        "For whom did Paul write this hymn?",
                        "Para quem Paulo escreveu este hino?"
                    ), t(
                        "Para la comunidad de Corinto, dividida por rivalidades en torno a los dones espirituales. Está en medio de los capítulos 12 a 14, que tratan de esos dones; no se escribió originalmente para una boda.",
                        "For the community at Corinth, divided by rivalries over spiritual gifts. It stands in the middle of chapters 12 to 14, which deal with those gifts; it was not originally written for a wedding.",
                        "Para a comunidade de Corinto, dividida por rivalidades em torno dos dons espirituais. Está no meio dos capítulos 12 a 14, que tratam desses dons; não foi escrito originalmente para um casamento."
                    )),
                    question(t(
                        "¿Por qué la caridad es la mayor de las tres?",
                        "Why is charity the greatest of the three?",
                        "Por que a caridade é a maior das três?"
                    ), t(
                        "Pablo lo afirma en el versículo 13, después de decir que la caridad no pasa nunca. El Catecismo explica que es superior a todas las virtudes y la forma de todas ellas (1826-1827).",
                        "Paul states it in verse 13, after saying that charity never fails. The Catechism explains that it is superior to all the virtues and the form of all of them (1826-1827).",
                        "Paulo o afirma no versículo 13, depois de dizer que a caridade jamais passará. O Catecismo explica que ela é superior a todas as virtudes e a forma de todas elas (1826-1827)."
                    ))
                ),
                objectives = listOf(
                    t("Situar el himno en el contexto de los dones en Corinto", "Place the hymn in the context of the gifts at Corinth", "Situar o hino no contexto dos dons em Corinto"),
                    t("Describir la caridad con las obras que enumera Pablo", "Describe charity through the deeds Paul lists", "Descrever a caridade com as obras que Paulo enumera")
                ),
                lectio = t(
                    "Divide el capítulo en tres partes: sin caridad nada vale (1-3), cómo es la caridad (4-7) y lo que permanece (8-13). En la segunda parte, cuenta cuántas expresiones dicen lo que la caridad hace y cuántas lo que no hace.",
                    "Divide the chapter into three parts: without charity nothing is worth anything (1-3), what charity is like (4-7) and what remains (8-13). In the second part, count how many expressions say what charity does and how many what it does not do.",
                    "Divida o capítulo em três partes: sem caridade nada vale (1-3), como é a caridade (4-7) e o que permanece (8-13). Na segunda parte, conte quantas expressões dizem o que a caridade faz e quantas o que ela não faz."
                ),
                meditatio = t(
                    "Lee los versículos 4-7 poniendo tu nombre donde dice «la caridad». ¿Qué frase te resulta más difícil de sostener? ¿Con quién?",
                    "Read verses 4-7 putting your name where it says “charity”. Which phrase is hardest for you to sustain? With whom?",
                    "Leia os versículos 4-7 colocando seu nome onde diz “a caridade”. Que frase é mais difícil de sustentar? Com quem?"
                ),
                oratio = t(
                    "Habla con Dios, con tus palabras, de la relación en la que más te cuesta amar, y pídele la caridad que tú solo no consigues.",
                    "Talk to God in your own words about the relationship in which you find it hardest to love, and ask him for the charity you cannot achieve on your own.",
                    "Fale com Deus, com suas palavras, da relação em que você tem mais dificuldade de amar, e peça-lhe a caridade que você sozinho não consegue."
                ),
                contemplatio = t(
                    "Permanece en silencio con la frase «el amor nunca se acaba» (versículo 8). Deja que el amor de Dios por ti sea, por un momento, lo único que importa.",
                    "Remain in silence with the words “charity never falleth away” (verse 8). For a moment, let God’s love for you be the only thing that matters.",
                    "Permaneça em silêncio com a frase “a caridade nunca há-de acabar” (versículo 8). Deixe que o amor de Deus por você seja, por um momento, a única coisa que importa."
                ),
                action = t(
                    "Ante la primera provocación de hoy, responde con una palabra amable o con un silencio paciente en lugar de una réplica.",
                    "At today’s first provocation, respond with a kind word or a patient silence instead of a retort.",
                    "Diante da primeira provocação de hoje, responda com uma palavra amável ou com um silêncio paciente em vez de uma réplica."
                ),
                sources = listOf(ccc(1822, 1829), ccc(1844))
            ),
            lesson(
                "apo_3_spiritual_armor", "track_apostolic", 3,
                t("La Armadura de Dios para el Combate Espiritual", "The Armor of God in Spiritual Warfare", "A Armadura de Deus para o Combate Espiritual"),
                "Efesios 6, 10-18", listOf("eph 6:10-18"),
                summary = t(
                    "La vida cristiana es un combate espiritual (Gaudete et exsultate 158), pero no contra personas: «nuestra lucha no es contra la carne y la sangre». Las armas son dones de Dios, y la última de ellas es la oración constante.",
                    "Christian life is a spiritual combat (Gaudete et exsultate 158), but not against people: “our struggle is not against flesh and blood”. The weapons are God’s gifts, and the last of them is constant prayer.",
                    "A vida cristã é um combate espiritual (Gaudete et exsultate 158), mas não contra pessoas: “a nossa luta não é contra a carne e o sangue”. As armas são dons de Deus, e a última delas é a oração constante."
                ),
                context = t(
                    "Es el final de la carta a los Efesios, después de las instrucciones para la vida en familia. Pablo usa la imagen del equipo de un soldado, pero toma varios elementos del profeta Isaías, que describe a Dios revestido de justicia como coraza y con el casco de la salvación (Isaías 59,17). La lucha que describe no se dirige contra seres humanos (versículo 12).",
                    "This is the end of the Letter to the Ephesians, after the instructions for family life. Paul uses the image of a soldier’s equipment, but he takes several elements from the prophet Isaiah, who describes God putting on righteousness as a breastplate and the helmet of salvation (Isaiah 59:17). The struggle he describes is not directed against human beings (verse 12).",
                    "É o final da carta aos Efésios, depois das instruções para a vida em família. Paulo usa a imagem do equipamento de um soldado, mas toma vários elementos do profeta Isaías, que descreve Deus revestido da justiça como couraça e com o capacete da salvação (Isaías 59,17). A luta que descreve não se dirige contra seres humanos (versículo 12)."
                ),
                sections = listOf(
                    section(t("Un combate real, no contra personas", "A real combat, not against people", "Um combate real, não contra pessoas"), t(
                        "El Catecismo enseña que, desde el pecado original, la vida humana es una lucha contra las fuerzas del mal (407-409) y que no hay santidad sin renuncia y combate espiritual (2015). Francisco dedica a este tema un capítulo de Gaudete et exsultate: la vida cristiana es un combate permanente que requiere fuerza y valentía, y que es también gozoso, porque permite celebrar cada victoria del Señor (158). Cita Efesios 6 y enumera las armas: la oración, la palabra de Dios, la Misa, la adoración, la confesión, las obras de caridad, la vida comunitaria y la misión (162).",
                        "The Catechism teaches that since original sin human life has been a battle against the powers of evil (407-409) and that there is no holiness without renunciation and spiritual battle (2015). Francis devotes a chapter of Gaudete et exsultate to this theme: Christian life is a constant battle that requires strength and courage, and it is also joyful, because it lets us rejoice in each of the Lord’s victories (158). He quotes Ephesians 6 and lists the weapons: prayer, God’s word, Mass, adoration, confession, works of charity, community life and mission (162).",
                        "O Catecismo ensina que, desde o pecado original, a vida humana é uma luta contra as forças do mal (407-409) e que não há santidade sem renúncia e combate espiritual (2015). Francisco dedica a este tema um capítulo da Gaudete et exsultate: a vida cristã é um combate permanente que exige força e coragem, e que é também alegre, porque permite celebrar cada vitória do Senhor (158). Cita Efésios 6 e enumera as armas: a oração, a palavra de Deus, a Missa, a adoração, a confissão, as obras de caridade, a vida comunitária e a missão (162)."
                    )),
                    section(t("Las armas son dones de Dios", "The weapons are God’s gifts", "As armas são dons de Deus"), t(
                        "La armadura es «de Dios»: la verdad, la justicia, la disposición a anunciar el Evangelio de la paz, la fe, la salvación y la palabra de Dios, que es la espada del Espíritu. El versículo 18 añade la oración en todo tiempo; el Catecismo cita este versículo al hablar de la oración incesante (2742). En la última petición del Padrenuestro, el mal no es una abstracción, sino una persona, Satanás (2851), y la victoria sobre él ya fue ganada por Cristo en su pasión (2853). Por eso el combate se vive con vigilancia, pero sin miedo.",
                        "The armor is “of God”: truth, righteousness, readiness to proclaim the gospel of peace, faith, salvation and God’s word, which is the sword of the Spirit. Verse 18 adds prayer at all times; the Catechism quotes this verse when speaking of unceasing prayer (2742). In the last petition of the Our Father, evil is not an abstraction but a person, Satan (2851), and victory over him has already been won by Christ in his Passion (2853). This is why the battle is lived with vigilance, but without fear.",
                        "A armadura é “de Deus”: a verdade, a justiça, a prontidão para anunciar o Evangelho da paz, a fé, a salvação e a palavra de Deus, que é a espada do Espírito. O versículo 18 acrescenta a oração em todo o tempo; o Catecismo cita esse versículo ao falar da oração incessante (2742). Na última petição do Pai-Nosso, o mal não é uma abstração, mas uma pessoa, Satanás (2851), e a vitória sobre ele já foi alcançada por Cristo em sua paixão (2853). Por isso o combate se vive com vigilância, mas sem medo."
                    ))
                ),
                questions = listOf(
                    question(t(
                        "¿Contra quién es la lucha que describe Pablo?",
                        "Against whom is the struggle Paul describes?",
                        "Contra quem é a luta que Paulo descreve?"
                    ), t(
                        "No contra «la carne y la sangre», es decir, no contra otras personas (versículo 12), sino contra las fuerzas espirituales del mal. El combate cristiano nunca justifica tratar a alguien como enemigo.",
                        "Not against “flesh and blood”, that is, not against other people (verse 12), but against the spiritual forces of evil. Christian combat never justifies treating someone as an enemy.",
                        "Não contra “a carne e o sangue”, isto é, não contra outras pessoas (versículo 12), mas contra as forças espirituais do mal. O combate cristão nunca justifica tratar alguém como inimigo."
                    )),
                    question(t(
                        "¿Qué añade Pablo después de describir la armadura?",
                        "What does Paul add after describing the armor?",
                        "O que Paulo acrescenta depois de descrever a armadura?"
                    ), t(
                        "La oración en todo tiempo, en el Espíritu, con vigilancia y perseverancia, por todos los creyentes (versículo 18). El Catecismo cita este versículo al hablar de la oración incesante (2742).",
                        "Prayer at all times, in the Spirit, with vigilance and perseverance, for all believers (verse 18). The Catechism quotes this verse when speaking of unceasing prayer (2742).",
                        "A oração em todo o tempo, no Espírito, com vigilância e perseverança, por todos os crentes (versículo 18). O Catecismo cita esse versículo ao falar da oração incessante (2742)."
                    ))
                ),
                objectives = listOf(
                    t("Nombrar las piezas de la armadura y lo que significan", "Name the pieces of the armor and what they mean", "Nomear as peças da armadura e o que significam"),
                    t("Explicar el combate espiritual sin convertirlo en miedo ni en enemistad", "Explain spiritual combat without turning it into fear or enmity", "Explicar o combate espiritual sem transformá-lo em medo nem em inimizade")
                ),
                lectio = t(
                    "Haz una lista con cada pieza de la armadura y lo que representa según el texto. Fíjate en el versículo 12, que dice contra quién es la lucha, y en el 18, que añade la oración.",
                    "List each piece of the armor and what it represents according to the text. Notice verse 12, which says against whom the struggle is, and verse 18, which adds prayer.",
                    "Faça uma lista com cada peça da armadura e o que representa segundo o texto. Observe o versículo 12, que diz contra quem é a luta, e o 18, que acrescenta a oração."
                ),
                meditatio = t(
                    "¿Dónde se libra hoy mi combate interior? ¿Qué pieza de la armadura descuido más: la verdad, la fe, la palabra, la oración?",
                    "Where is my inner battle being fought today? Which piece of the armor do I neglect most: truth, faith, the word, prayer?",
                    "Onde se trava hoje o meu combate interior? Que peça da armadura mais descuido: a verdade, a fé, a palavra, a oração?"
                ),
                oratio = t(
                    "Pide a Dios, con tus palabras, fortaleza en el punto concreto en el que eres tentado. Si quieres, reza también la oración a san Miguel Arcángel.",
                    "Ask God in your own words for strength at the particular point where you are tempted. If you wish, also pray the prayer to Saint Michael the Archangel.",
                    "Peça a Deus, com suas palavras, fortaleza no ponto concreto em que você é tentado. Se quiser, reze também a oração a São Miguel Arcanjo."
                ),
                contemplatio = t(
                    "Permanece en silencio, firme como quien ya está revestido de la armadura de Dios. No luches ahora: descansa en la fuerza del Señor (versículo 10).",
                    "Remain in silence, steady as one already clothed in God’s armor. Do not fight now: rest in the Lord’s strength (verse 10).",
                    "Permaneça em silêncio, firme como quem já está revestido da armadura de Deus. Não lute agora: descanse na força do Senhor (versículo 10)."
                ),
                action = t(
                    "Empieza mañana el día con un minuto de oración antes de mirar el teléfono. Ante una tentación concreta, detente y pide ayuda a Dios en ese mismo momento.",
                    "Begin tomorrow with a minute of prayer before looking at your phone. Faced with a particular temptation, stop and ask God for help at that very moment.",
                    "Comece amanhã o dia com um minuto de oração antes de olhar o telefone. Diante de uma tentação concreta, pare e peça ajuda a Deus nesse mesmo momento."
                ),
                sources = listOf(
                    ccc(407, 409), ccc(2015), ccc(2742), ccc(2849, 2854),
                    holySee("ge_158_165", t("Gaudete et exsultate, 158-165", "Gaudete et exsultate, 158-165", "Gaudete et exsultate, 158-165"),
                        "francesco/{l}/apost_exhortations/documents/papa-francesco_esortazione-ap_20180319_gaudete-et-exsultate.html")
                )
            )
        )
    )

    val tracks: List<ScriptureCourseTrack> = listOf(sacraments, parables, apostolic)
}
