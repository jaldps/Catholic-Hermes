package com.example.data.repository

import com.example.data.models.LocalizedText

internal enum class FaithPillar(val title: LocalizedText, val subtitle: LocalizedText) {
    CREED(LocalizedText("Credo", "Creed", "Credo"), LocalizedText("Quién es Jesús y qué esperamos", "Who Jesus is and what we hope for", "Quem é Jesus e o que esperamos")),
    SACRAMENTS(LocalizedText("Sacramentos", "Sacraments", "Sacramentos"), LocalizedText("Cómo actúa Cristo en la Iglesia", "How Christ acts in the Church", "Como Cristo age na Igreja")),
    LIFE(LocalizedText("Vida en Cristo", "Life in Christ", "Vida em Cristo"), LocalizedText("Conciencia, caridad, familia y trabajo", "Conscience, charity, family and work", "Consciência, caridade, família e trabalho")),
    PRAYER(LocalizedText("Oración", "Prayer", "Oração"), LocalizedText("Escuchar a Dios y perseverar", "Listening to God and persevering", "Escutar a Deus e perseverar"))
}

internal data class FaithTopic(
    val id: String,
    val pillar: FaithPillar,
    val title: LocalizedText,
    val explanation: LocalizedText,
    val scripture: String,
    val catechism: Int,
    val practice: LocalizedText,
    val lessonId: String
)

// Editorial introductions. Scripture is read verbatim from the included edition at runtime.
internal val faithTopics = listOf(
    FaithTopic(
        "son_of_god", FaithPillar.CREED, LocalizedText("¿Quién es Jesús?", "Who is Jesus?", "Quem é Jesus?"),
        LocalizedText(
            "Cuando el Credo dice que el Hijo se hizo hombre, afirma que el Hijo eterno asumió nuestra humanidad. Cristo es verdaderamente Dios y verdaderamente hombre. Su manera de tratar al enfermo, al pecador y al olvidado nos muestra de cerca quién es Dios y cómo nos ama.",
            "When the Creed says that the Son became man, it means that the eternal Son assumed our humanity. Christ is truly God and truly man. The way he treats the sick, the sinner and the forgotten lets us see at close quarters who God is and how he loves us.",
            "Quando o Credo afirma que o Filho se fez homem, ensina que o Filho eterno assumiu a nossa humanidade. Cristo é verdadeiro Deus e verdadeiro homem. Seu modo de tratar os doentes, os pecadores e os esquecidos nos deixa ver de perto quem é Deus e como ele nos ama."
        ), "joh 1:14-18", 464,
        LocalizedText("Fíjate en un gesto de Jesús en el Evangelio. ¿Qué te da a conocer del Padre?",
            "Notice one thing Jesus does in the Gospel. What does it reveal to you about the Father?",
            "Observe um gesto de Jesus no Evangelho. O que ele lhe revela sobre o Pai?"),
        "jesus_1_incarnation"
    ),
    FaithTopic(
        "paschal_hope", FaithPillar.CREED, LocalizedText("¿Qué esperanza trae la Pascua?", "What hope does Easter bring?", "Que esperança a Páscoa nos traz?"),
        LocalizedText(
            "La cruz y la resurrección forman un solo misterio pascual. La muerte de Jesús fue real y su resurrección abre una vida que la muerte ya no puede dominar. La esperanza cristiana deja espacio para llorar una pérdida y sostiene la confianza en que Dios tendrá la última palabra.",
            "The cross and resurrection form one Paschal Mystery. Jesus really died and his resurrection opens a life that death can no longer master. Christian hope leaves room to grieve and sustains the trust that God will have the final word.",
            "A cruz e a ressurreição formam um só mistério pascal. Jesus realmente morreu, e sua ressurreição abre uma vida que a morte já não pode dominar. A esperança cristã acolhe o luto e sustenta a confiança de que Deus terá a última palavra."
        ), "1co 15:20-23", 655,
        LocalizedText("Recuerda por su nombre a alguien que sufre o ha fallecido. Encomiéndalo a Cristo resucitado.",
            "Remember someone who is suffering or has died by name. Entrust that person to the risen Christ.",
            "Lembre pelo nome alguém que sofre ou faleceu. Confie essa pessoa a Cristo ressuscitado."),
        "jesus_5_risen_mission"
    ),
    FaithTopic(
        "baptism", FaithPillar.SACRAMENTS, LocalizedText("¿Qué comienza en el Bautismo?", "What begins in Baptism?", "O que começa no Batismo?"),
        LocalizedText(
            "En el Bautismo somos unidos a la muerte y resurrección de Cristo. Dios nos da una vida nueva como hijos suyos y nos incorpora a la Iglesia. La vida bautismal se aprende día a día, al escuchar la Palabra, participar en la comunidad y cuidar a los demás.",
            "In Baptism we are united with Christ in his death and resurrection. God gives us new life as his children and makes us members of the Church. We learn to live our Baptism day by day as we listen to the Word, take part in the community and care for others.",
            "No Batismo nos unimos à morte e à ressurreição de Cristo. Deus nos dá uma vida nova como seus filhos e nos incorpora à Igreja. Aprendemos a viver o Batismo dia a dia ao escutar a Palavra, participar da comunidade e cuidar dos outros."
        ), "rom 6:3-4", 1265,
        LocalizedText("Si estás bautizado, recuerda a alguien que te haya acompañado en la fe. Si buscas el Bautismo, pregunta a la parroquia cómo empezar la iniciación cristiana.",
            "If you are baptized, remember someone who has supported you in the faith. If you are seeking Baptism, ask a parish how to begin Christian initiation.",
            "Se você é batizado, lembre-se de alguém que acompanhou você na fé. Se busca o Batismo, pergunte a uma paróquia como começar a iniciação cristã."),
        "sac_1_baptism"
    ),
    FaithTopic(
        "eucharist", FaithPillar.SACRAMENTS, LocalizedText("¿Qué celebramos en la Eucaristía?", "What do we celebrate in the Eucharist?", "O que celebramos na Eucaristia?"),
        LocalizedText(
            "La Eucaristía es el memorial de la Pascua de Cristo. En la celebración se hace presente sacramentalmente el único sacrificio de Jesús. La Iglesia escucha su Palabra, da gracias al Padre y recibe el don que Cristo hace de sí mismo. Ese don da forma a nuestra manera de vivir con los demás.",
            "The Eucharist is the memorial of Christ’s Passover. In the celebration, the one sacrifice of Jesus is made sacramentally present. The Church listens to his Word, gives thanks to the Father and receives Christ’s gift of himself. That gift shapes the way we live with others.",
            "A Eucaristia é o memorial da Páscoa de Cristo. Na celebração, o único sacrifício de Jesus se torna sacramentalmente presente. A Igreja escuta a sua Palavra, dá graças ao Pai e recebe o dom que Cristo faz de si mesmo. Esse dom orienta nossa maneira de conviver."
        ), "1co 11:23-26", 1364,
        LocalizedText("Antes del domingo, lee el pasaje y piensa por quién quieres dar gracias en la Misa.",
            "Before Sunday, read the passage and think of someone for whom you want to give thanks at Mass.",
            "Antes do domingo, leia a passagem e pense em alguém por quem você quer dar graças na Missa."),
        "sac_3_eucharist"
    ),
    FaithTopic(
        "reconciliation", FaithPillar.SACRAMENTS, LocalizedText("¿Cómo volver después de una caída?", "How can I return after a fall?", "Como recomeçar depois de uma queda?"),
        LocalizedText(
            "En la Reconciliación, Cristo perdona y restaura la comunión con la Iglesia. La contrición incluye reconocer el pecado con dolor y decidir apartarse de él. Si hace mucho que no te confiesas, puedes decirlo al comienzo y pedir al sacerdote que te guíe. Reparar un daño, cuando es posible, también forma parte del regreso.",
            "In Reconciliation, Christ forgives and restores communion with the Church. Contrition includes sorrow for sin and the resolve to turn away from it. If it has been a long time, you can say so at the beginning and ask the priest to guide you. Making amends where possible is also part of returning.",
            "Na Reconciliação, Cristo perdoa e restaura a comunhão com a Igreja. A contrição inclui a dor pelo pecado e a decisão de se afastar dele. Se você está há muito tempo sem se confessar, pode dizer isso no início e pedir que o sacerdote o oriente. Reparar o dano, quando possível, também faz parte do caminho de volta."
        ), "joh 20:19-23", 1451,
        LocalizedText("Si quieres volver al sacramento, averigua un horario de confesión. Piensa también en un daño que puedas reparar.",
            "If you want to return to the sacrament, find a time for Confession. Consider one harm you may be able to put right.",
            "Se deseja voltar ao sacramento, procure um horário de confissão. Pense também em um dano que possa reparar."),
        "sac_4_confession"
    ),
    FaithTopic(
        "conscience", FaithPillar.LIFE, LocalizedText("Conciencia, dudas y escrúpulos", "Conscience, doubt and scruples", "Consciência, dúvidas e escrúpulos"),
        LocalizedText(
            "La conciencia juzga el bien o el mal de un acto concreto. Se forma con la Palabra de Dios, la enseñanza de la Iglesia y el consejo prudente. Una duda que vuelve una y otra vez puede agotar. Si te ocurre, busca orientación estable de un confesor. Cuando la ansiedad te dificulta la vida diaria, también puede ayudarte un profesional de salud.",
            "Conscience judges the good or evil of a concrete act. It is formed through the Word of God, the teaching of the Church and prudent advice. A doubt that keeps returning can be exhausting. If this happens to you, seek steady guidance from a confessor. If anxiety makes daily life difficult, a health professional may also help.",
            "A consciência julga o bem ou o mal de um ato concreto. Ela se forma com a Palavra de Deus, o ensinamento da Igreja e o conselho prudente. Uma dúvida que volta muitas vezes pode cansar. Se isso acontecer, procure orientação estável de um confessor. Se a ansiedade estiver dificultando o dia a dia, um profissional de saúde também pode ajudar."
        ), "rom 12:1-2", 1785,
        LocalizedText("Para una decisión concreta, identifica a quién afecta y qué bien puedes hacer. Si vuelves siempre a la misma duda, conversa sobre ella con un confesor de confianza.",
            "For one decision, name who it affects and what good you can do. If you keep returning to the same doubt, speak about it with a trusted confessor.",
            "Diante de uma decisão, identifique quem ela afeta e que bem você pode fazer. Se voltar sempre à mesma dúvida, converse com um confessor de confiança."),
        "sac_4_confession"
    ),
    FaithTopic(
        "mercy", FaithPillar.LIFE, LocalizedText("La caridad se hace concreta", "Charity takes concrete form", "A caridade se torna concreta"),
        LocalizedText(
            "Jesús detiene nuestra mirada en la persona concreta que necesita cuidado. Las obras de misericordia responden a necesidades del cuerpo y del espíritu. Preguntar qué le ayudaría a alguien permite que la otra persona participe en la decisión y que tu ayuda responda a su situación.",
            "Jesus draws our attention to the person in front of us who needs care. The works of mercy respond to bodily and spiritual needs. Asking what would help lets the other person take part in the decision and helps you respond to their situation.",
            "Jesus dirige nosso olhar para a pessoa concreta que precisa de cuidado. As obras de misericórdia respondem às necessidades do corpo e do espírito. Perguntar o que ajudaria permite que a pessoa participe da decisão e que a sua ajuda responda à situação dela."
        ), "luk 10:33-37", 2447,
        LocalizedText("Pregúntale a alguien cercano qué necesita esta semana. Ofrece una ayuda sencilla que puedas cumplir.",
            "Ask someone close to you what they could use this week. Offer one small thing you can follow through on.",
            "Pergunte a alguém próximo de que precisa nesta semana. Ofereça uma ajuda simples que você possa cumprir."),
        "par_2_samaritan"
    ),
    FaithTopic(
        "family", FaithPillar.LIFE, LocalizedText("La fe en casa", "Faith at home", "A fé em casa"),
        LocalizedText(
            "El Catecismo llama iglesia doméstica a la familia cristiana. En casa se aprende a orar, a pedir perdón y a cuidar de quien necesita más atención. Si otros en tu hogar viven la fe de otra manera, puedes proponer sin presionar y dar ejemplo con paciencia y servicio.",
            "The Catechism calls the Christian family a domestic church. At home we learn to pray, ask forgiveness and care for those who need extra attention. If others in your home live their faith differently, you can invite without pressure and lead by example through patience and service.",
            "O Catecismo chama a família cristã de igreja doméstica. Em casa aprendemos a rezar, a pedir perdão e a cuidar de quem precisa de mais atenção. Se outras pessoas em sua casa vivem a fé de outro modo, você pode convidar sem pressionar e dar exemplo com paciência e serviço."
        ), "col 3:12-15", 2204,
        LocalizedText("En un momento tranquilo, agradece por algo concreto que alguien de tu casa haya hecho.",
            "In a quiet moment, thank someone in your household for one specific thing they did.",
            "Em um momento tranquilo, agradeça a alguém da sua casa por algo concreto que essa pessoa fez."),
        "apo_2_charity"
    ),
    FaithTopic(
        "work", FaithPillar.LIFE, LocalizedText("Trabajo y dignidad", "Work and dignity", "Trabalho e dignidade"),
        LocalizedText(
            "El trabajo puede ser una forma de servicio y de participación en la obra creadora de Dios. La dignidad de quien trabaja orienta las decisiones sobre horarios, descanso y remuneración. Podemos aplicar este principio al trabajo remunerado, al cuidado en casa y a la forma en que tratamos a quienes nos prestan un servicio.",
            "Work can be a way to serve and take part in God’s work of creation. The dignity of workers should guide decisions about hours, rest and pay. This principle applies to paid work, care at home and the way we treat people who provide a service.",
            "O trabalho pode ser uma forma de servir e participar da obra criadora de Deus. A dignidade de quem trabalha deve orientar as decisões sobre horários, descanso e remuneração. Esse princípio vale para o trabalho remunerado, o cuidado em casa e o modo como tratamos quem nos presta um serviço."
        ), "jam 5:4-6", 2428,
        LocalizedText("Revisa una relación de trabajo de esta semana. ¿Puedes repartir una carga con más justicia, cumplir un pago pendiente o respetar mejor el descanso de alguien?",
            "Think about one working relationship this week. Can you share a burden more fairly, make an overdue payment or better respect someone’s rest?",
            "Reveja uma relação de trabalho desta semana. Você pode repartir melhor uma tarefa, fazer um pagamento pendente ou respeitar mais o descanso de alguém?"),
        "paul_4_greatest_love"
    ),
    FaithTopic(
        "lectio", FaithPillar.PRAYER, LocalizedText("Rezar con la Escritura", "Praying with Scripture", "Rezar com a Escritura"),
        LocalizedText(
            "La lectura orante empieza por escuchar lo que dice el pasaje. Tras leerlo, detente en lo que muestra de Dios y de tu vida. Puedes responder con tus palabras y permanecer un poco en silencio. La oración puede continuar en un gesto concreto durante el día.",
            "Prayerful reading starts by listening to what the passage says. After reading, consider what it shows about God and about your life. You can respond in your own words and remain in silence for a while. The prayer can continue in a concrete action during the day.",
            "A leitura orante começa pela escuta do que a passagem diz. Depois de ler, pense no que ela mostra de Deus e da sua vida. Você pode responder com suas palavras e permanecer um pouco em silêncio. A oração pode continuar em um gesto concreto durante o dia."
        ), "luk 10:38-42", 2708,
        LocalizedText("Dedica unos minutos al pasaje. ¿Qué hace María? ¿Qué le señala Jesús a Marta? Quédate con una de esas preguntas y responde a Jesús.",
            "Spend a few minutes with the passage. What does Mary do? What does Jesus point out to Martha? Stay with one question and respond to Jesus.",
            "Dedique alguns minutos à passagem. O que Maria faz? O que Jesus mostra a Marta? Fique com uma das perguntas e responda a Jesus."),
        "bible_5_prayer_church"
    ),
    FaithTopic(
        "dryness", FaithPillar.PRAYER, LocalizedText("Cuando cuesta rezar", "When prayer feels difficult", "Quando é difícil rezar"),
        LocalizedText(
            "La sequedad es una dificultad conocida en la oración. Puede costar concentrarse o sentir consuelo incluso cuando queremos estar con Dios. Una oración sencilla y fiel puede sostenerte en ese momento. Los salmos de lamentación ofrecen palabras para llevar a Dios el cansancio, las preguntas y la esperanza.",
            "Dryness is a familiar difficulty in prayer. Concentration and consolation may be hard to find even when we want to be with God. A simple, faithful prayer can sustain you in that moment. The psalms of lament offer words for bringing weariness, questions and hope before God.",
            "A aridez é uma dificuldade conhecida na oração. Pode ser difícil concentrar-se ou sentir consolo, mesmo quando queremos estar com Deus. Uma oração simples e fiel pode sustentar você nesse momento. Os salmos de lamentação oferecem palavras para levar a Deus o cansaço, as perguntas e a esperança."
        ), "mar 14:32-36", 2731,
        LocalizedText("Haz una pausa breve con Jesús en Getsemaní. Puedes decirle en tus palabras lo que hoy te cuesta.",
            "Pause briefly with Jesus in Gethsemane. You can tell him, in your own words, what feels hard today.",
            "Faça uma breve pausa com Jesus no Getsêmani. Você pode contar a ele, com suas palavras, o que está difícil hoje."),
        "psalms_3_lament"
    ),
    FaithTopic(
        "discernment", FaithPillar.PRAYER, LocalizedText("Orar ante una decisión", "Praying through a decision", "Rezar antes de uma decisão"),
        LocalizedText(
            "Pedir luz a Dios ayuda a mirar una decisión con libertad. Examina los hechos, las responsabilidades que ya tienes y cómo afectará a los demás. Pon lo que descubras ante el Señor y busca un consejo prudente si la decisión es importante. La Iglesia propone discernir con la Palabra, la prudencia y la ayuda del Espíritu Santo.",
            "Asking God for light helps us approach a decision with freedom. Consider the facts, your existing responsibilities and how others will be affected. Bring what you discover before the Lord and seek prudent advice for a major decision. The Church encourages discernment through the Word, prudence and the help of the Holy Spirit.",
            "Pedir luz a Deus ajuda a olhar para uma decisão com liberdade. Considere os fatos, as responsabilidades que você já tem e como outras pessoas serão afetadas. Apresente ao Senhor o que descobrir e peça um conselho prudente se a decisão for importante. A Igreja propõe discernir com a Palavra, a prudência e a ajuda do Espírito Santo."
        ), "1th 5:19-22", 1788,
        LocalizedText("Escribe las dos opciones reales y una responsabilidad que quieres honrar al decidir. Lleva esa intención a tu oración.",
            "Write down the two real options and one responsibility you want to honor in your decision. Bring that intention into prayer.",
            "Anote as duas opções reais e uma responsabilidade que deseja respeitar ao decidir. Leve essa intenção à sua oração."),
        "bible_5_prayer_church"
    )
)
