package com.example.data.repository

import com.example.data.models.GuideCitation
import com.example.data.models.GuidePhase
import com.example.data.models.GuideScripture
import com.example.data.models.LocalizedText
import com.example.data.models.TemptationGuide

private fun t(es: String, en: String, pt: String) = LocalizedText(es, en, pt)

/** Long-form guides: GLUTTONY and SLOTH (referenced from [TemptationGuidesPartA]). */
internal object TemptationGuidesPartA2 {
    val guides: List<TemptationGuide> = listOf(gluttony, sloth)
}

private val gluttony = TemptationGuide(
    sinKey = "GLUTTONY",
    summary = t(
        "La gula es el apetito desordenado de comer o beber (CEC 2290). La virtud que ayuda a ordenar este apetito es la templanza. La dificultad para controlar la alimentación no determina por sí sola la culpa. Si tienes un trastorno alimentario o riesgo de padecerlo, no sigas las pautas de restricción de comida o ayuno de esta guía; busca atención profesional y elige prácticas de oración y caridad.",
        "Gluttony is a disordered appetite for food or drink (CCC 2290). Temperance is the virtue that helps order this appetite. Difficulty controlling eating does not in itself establish guilt. If you have an eating disorder or are at risk of one, do not follow this guide's food-restriction or fasting practices; seek professional care and choose prayer and acts of charity.",
        "A gula é o apetite desordenado por comida ou bebida (CIC 2290). A temperança é a virtude que ajuda a ordenar esse apetite. A dificuldade de controlar a alimentação não determina, por si só, a culpa. Se você tem um transtorno alimentar ou corre risco de desenvolvê-lo, não siga as práticas de restrição alimentar ou jejum deste guia; procure atendimento profissional e escolha práticas de oração e caridade."
    ),
    howItWorks = t(
        "La gula es el uso desordenado de la comida o la bebida cuando se acepta libremente un exceso contrario a la templanza. El cansancio, el estrés o la soledad pueden influir en nuestra relación con la comida. Los atracones, las conductas compulsivas y los trastornos alimentarios no son por sí mismos prueba de pecado; los hábitos y otros factores psicológicos pueden reducir la responsabilidad moral (CEC 1735, 1767).\n\nLa tradición invita a distinguir el impulso involuntario de la elección deliberada. Disfrutar de una comida, sentir hambre o necesitar comer no es gula. La templanza incluye cuidar la salud, recibir los alimentos con gratitud y respetar las necesidades del cuerpo (CEC 2288-2290).\n\nSi tienes dificultades con la alimentación, el alcohol o conductas compulsivas, busca orientación profesional. Las prácticas y el plan de esta guía son propuestas espirituales para quienes puedan realizarlas sin perjuicio de su salud; no son un tratamiento. No restrinjas alimentos necesarios ni hagas ayunos si tienes un trastorno alimentario o riesgo de padecerlo. Puedes elegir una obra de caridad o una renuncia que no afecte a la alimentación.",
        "Gluttony is the disordered use of food or drink when one freely chooses an excess contrary to temperance. Tiredness, stress or loneliness can affect our relationship with food. Binge eating, compulsive behaviours and eating disorders are not in themselves evidence of sin; habits and other psychological factors may reduce moral responsibility (CCC 1735, 1767).\n\nThe tradition invites us to distinguish an involuntary impulse from a deliberate choice. Enjoying a meal, feeling hungry or needing to eat is not gluttony. Temperance includes caring for health, receiving food gratefully and respecting the body's needs (CCC 2288–2290).\n\nIf you have difficulties with eating, alcohol or compulsive behaviours, seek professional guidance. The practices and plan in this guide are spiritual suggestions for those who can follow them without harming their health; they are not treatment. Do not restrict necessary food or fast if you have an eating disorder or are at risk of one. You can choose an act of charity or a sacrifice unrelated to food.",
        "A gula é o uso desordenado da comida ou da bebida quando se escolhe livremente um excesso contrário à temperança. O cansaço, o estresse ou a solidão podem influenciar nossa relação com a comida. Episódios de compulsão alimentar, comportamentos compulsivos e transtornos alimentares não são, por si só, prova de pecado; hábitos e outros fatores psicológicos podem diminuir a responsabilidade moral (CIC 1735, 1767).\n\nA tradição nos convida a distinguir o impulso involuntário da escolha deliberada. Desfrutar de uma refeição, sentir fome ou precisar comer não é gula. A temperança inclui cuidar da saúde, receber os alimentos com gratidão e respeitar as necessidades do corpo (CIC 2288-2290).\n\nSe você tem dificuldades com a alimentação, o álcool ou comportamentos compulsivos, procure orientação profissional. As práticas e o plano deste guia são propostas espirituais para quem pode realizá-las sem prejuízo à saúde; não são tratamento. Não restrinja alimentos necessários nem faça jejuns se tiver um transtorno alimentar ou risco de desenvolvê-lo. Você pode escolher uma obra de caridade ou uma renúncia que não envolva a alimentação."
    ),
    whyItIsHard = t(
        "Comer es necesario: no se puede «abandonar» la comida como se abandona otra cosa, hay que aprender a convivir con ella cada día, tres veces o más. Además, los alimentos ricos en azúcar, grasa o sal están diseñados para gustar y estimulan el circuito de la recompensa, de modo que el cuerpo aprende a pedir alivio rápido ante la tristeza o el estrés, y el hábito se refuerza solo. En lenguaje sencillo: si cada emoción incómoda se calma con comida, el cuerpo aprende que esa es la salida. A ello se suman la concupiscencia (CEC 405, 1264, 2515), una cultura de abundancia y publicidad constante, y los ritos sociales donde comer y beber es lo normal.\n\nEl ciclo de la vergüenza también aparece: se come en exceso, se siente culpa, se intenta compensar con una restricción rígida, que a su vez provoca más hambre y otro atracón. Por eso conviene unir templanza con compasión: se educa el apetito con orden y paciencia, no con castigo.",
        "Eating is necessary: you cannot “give up” food as you give up other things; you must learn to live with it every day, three times or more. Also, foods rich in sugar, fat or salt are designed to please and stimulate the reward circuit, so the body learns to ask for quick relief in sadness or stress, and the habit reinforces itself. Put simply: if every uncomfortable emotion is soothed with food, the body learns that this is the way out. Add concupiscence (CCC 405, 1264, 2515), a culture of abundance and constant advertising, and social rites where eating and drinking is the norm.\n\nThe shame cycle shows up too: overeating, guilt, an attempt to compensate with rigid restriction, which brings more hunger and another binge. So temperance should go with compassion: the appetite is educated with order and patience, not punishment.",
        "Comer é necessário: não se pode «abandonar» a comida como se abandona outra coisa, é preciso aprender a conviver com ela todos os dias, três vezes ou mais. Além disso, alimentos ricos em açúcar, gordura ou sal são desenhados para agradar e estimulam o circuito da recompensa, de modo que o corpo aprende a pedir alívio rápido diante da tristeza ou do estresse, e o hábito se reforça sozinho. Em linguagem simples: se toda emoção desconfortável é acalmada com comida, o corpo aprende que essa é a saída. Somam-se a concupiscência (CIC 405, 1264, 2515), uma cultura de abundância e publicidade constante, e ritos sociais em que comer e beber é o normal.\n\nO ciclo da vergonha também aparece: come-se demais, sente-se culpa, tenta-se compensar com restrição rígida, o que traz mais fome e outra compulsão alimentar. Por isso convém unir a temperança à compaixão: o apetite se educa com ordem e paciência, não com castigo."
    ),
    warningSigns = listOf(
        t("Comes o bebes cuando estás triste, ansioso, aburrido o enfadado, más que cuando tienes hambre.", "You eat or drink when sad, anxious, bored or angry, more than when hungry.", "Você come ou bebe quando está triste, ansioso, entediado ou irritado, mais do que quando tem fome."),
        t("Sigues comiendo después de estar saciado o te cuesta parar una vez que empiezas.", "You keep eating after being full or find it hard to stop once you start.", "Você continua comendo depois de saciado ou tem dificuldade de parar depois de começar."),
        t("Planificas el día en torno a la próxima comida, dulce o copa; piensas en ello con frecuencia.", "You plan the day around the next meal, sweet or drink; you think about it often.", "Você planeja o dia em torno da próxima refeição, doce ou bebida; pensa nisso com frequência."),
        t("Comes a escondidas o minimizas lo que tomas, y sientes culpa o vergüenza después.", "You eat in secret or minimise what you take, and feel guilt or shame afterwards.", "Você come escondido ou minimiza o que consome, e sente culpa ou vergonha depois."),
        t("Bebes para relajarte, dormir o «poder con el día», y te molesta que alguien lo comente.", "You drink to relax, sleep or “get through the day”, and it irritates you when someone mentions it.", "Você bebe para relaxar, dormir ou «aguentar o dia», e se incomoda quando alguém comenta."),
        t("Impones a otros tus antojos o no soportas que el menú o los horarios no sean los tuyos.", "You impose your cravings on others or cannot bear a menu or schedule that isn't yours.", "Você impõe seus desejos aos outros ou não suporta que o cardápio ou os horários não sejam os seus.")
    ),
    inTheMoment = listOf(
        t("Haz una pausa de diez minutos: toma agua, camina, respira. Muchos antojos pasan como una ola.", "Pause for ten minutes: drink water, walk, breathe. Many cravings pass like a wave.", "Faça uma pausa de dez minutos: beba água, caminhe, respire. Muitas vontades passam como uma onda."),
        t("Pregúntate con sinceridad: ¿tengo hambre del cuerpo o necesito consuelo, descanso, compañía?", "Ask yourself honestly: am I hungry in body, or do I need comfort, rest, company?", "Pergunte-se com sinceridade: tenho fome de corpo ou preciso de consolo, descanso, companhia?"),
        t("Reza brevemente: «Señor, dame libertad» o un Ave María, y da gracias antes de comer.", "Pray briefly: “Lord, give me freedom” or a Hail Mary, and give thanks before eating.", "Reze brevemente: «Senhor, dá-me liberdade» ou uma Ave-Maria, e agradeça antes de comer."),
        t("Cambia de lugar o de actividad; si hay comida o alcohol a mano, aléjate de ella.", "Change place or activity; if food or alcohol is at hand, move away from it.", "Mude de lugar ou de atividade; se há comida ou álcool à mão, afaste-se."),
        t("Sírvete una porción y deja la fuente en la cocina; come sentado, sin pantalla, despacio.", "Serve a portion and leave the dish in the kitchen; eat seated, without a screen, slowly.", "Sirva uma porção e deixe a travessa na cozinha; coma sentado, sem tela, devagar."),
        t("Ofrece una obra de servicio por alguien y habla con una persona de confianza si te cuesta.", "Offer an act of service for someone and speak with a trusted person if you are struggling.", "Ofereça uma obra de serviço por alguém e converse com uma pessoa de confiança se estiver com dificuldade."),
        t("Si cedes, no te castigues con una restricción extrema: retoma la siguiente comida con normalidad y gratitud.", "If you give in, do not punish yourself with extreme restriction: resume the next meal normally and gratefully.", "Se ceder, não se castigue com restrição extrema: retome a próxima refeição com normalidade e gratidão.")
    ),
    dailyRoutine = listOf(
        t("Mañana: ofrece el día y pide templanza; elige un pequeño servicio o una renuncia que no comprometa tu alimentación.", "Morning: offer the day and ask for temperance; choose a small act of service or a sacrifice that does not compromise your nutrition.", "Manhã: ofereça o dia e peça temperança; escolha um pequeno serviço ou uma renúncia que não comprometa sua alimentação."),
        t("Comidas ordenadas: horarios regulares, platos en la mesa, sin comer de pie ni frente a pantallas; compra con lista y sin hambre.", "Orderly meals: regular times, plates at the table, no eating standing up or before screens; shop with a list and not hungry.", "Refeições ordenadas: horários regulares, pratos à mesa, sem comer em pé nem diante de telas; compre com lista e sem fome."),
        t("Bendice y da gracias antes y después de cada comida; recuerda a quien no tiene qué comer.", "Bless and give thanks before and after each meal; remember those who have nothing to eat.", "Abençoe e agradeça antes e depois de cada refeição; lembre-se de quem não tem o que comer."),
        t("Mediodía: pregúntate cómo te sientes antes de ir a por el café o el dulce; reza un Ave María.", "Midday: ask how you feel before going for the coffee or the sweet; pray a Hail Mary.", "Meio-dia: pergunte como se sente antes de buscar o café ou o doce; reze uma Ave-Maria."),
        t("Noche: examen de conciencia al modo de San Ignacio: gracias, luz, repaso (¿cuándo comí o bebí por emoción?, ¿qué lo provocó?), perdón y propósito; sin dramatizar.", "Evening: an examen in the manner of St Ignatius: thanks, light, review (when did I eat or drink from emotion, what prompted it?), forgiveness and resolve; without drama.", "Noite: exame de consciência ao modo de Santo Inácio: ação de graças, luz, revisão (quando comi ou bebi por emoção, o que provocou?), perdão e propósito; sem dramatizar."),
        t("Ayuno y abstinencia: observa los preceptos cuando te obligan; elige libremente una obra de caridad o penitencia no alimentaria según tu salud.", "Fasting and abstinence: observe the precepts when they bind you; freely choose an act of charity or non-food penance suited to your health.", "Jejum e abstinência: observe os preceitos quando eles o obrigarem; escolha livremente uma obra de caridade ou penitência não alimentar adequada à sua saúde."),
        t("Semanal: confesión regular, Misa dominical y una comida compartida con otros, vivida con gratitud.", "Weekly: regular confession, Sunday Mass and a meal shared with others, lived with gratitude.", "Semanal: confissão regular, Missa dominical e uma refeição partilhada com outros, vivida com gratidão.")
    ),
    plan = listOf(
        GuidePhase(
            title = t("Observar y ordenar", "Observe and put in order", "Observar e ordenar"),
            days = "1–7",
            focus = t("Entender cuándo y por qué comes o bebes de más, sin juzgarte, y ordenar lo básico.", "Understand when and why you overeat or over-drink, without judging yourself, and put the basics in order.", "Entender quando e por que come ou bebe demais, sem se julgar, e ordenar o básico."),
            practices = listOf(
                t("Observa tus emociones durante una semana sin controlar cantidades de comida; busca ayuda profesional si la alimentación te causa angustia.", "Observe your emotions for a week without tracking food amounts; seek professional help if eating causes distress.", "Observe suas emoções durante uma semana sem controlar quantidades de comida; procure ajuda profissional se a alimentação causar angústia."),
                t("Fija horarios regulares de comida y de sueño; el desorden alimenta el antojo.", "Set regular meal and sleep times; disorder feeds craving.", "Fixe horários regulares de refeição e de sono; a desordem alimenta a vontade."),
                t("Confiésate y pide la gracia de la templanza; consulta a tu médico si hay dudas sobre tu salud o alimentación.", "Go to confession and ask for the grace of temperance; consult your doctor if there are doubts about your health or diet.", "Confesse-se e peça a graça da temperança; consulte seu médico se houver dúvidas sobre saúde ou alimentação."),
                t("Empieza con la bendición de la mesa en cada comida.", "Begin with grace at the table at every meal.", "Comece com a bênção da mesa em cada refeição.")
            )
        ),
        GuidePhase(
            title = t("Quitar ocasiones", "Remove occasions", "Retirar ocasiões"),
            days = "8–14",
            focus = t("Hacer menos fácil el exceso: el entorno vence a la fuerza de voluntad.", "Make excess less easy: environment beats willpower.", "Tornar o excesso menos fácil: o ambiente vence a força de vontade."),
            practices = listOf(
                t("Retira de casa o de la vista lo que más te tienta; compra solo lo necesario.", "Remove from home or sight what tempts you most; buy only what you need.", "Retire de casa ou da vista o que mais o tenta; compre só o necessário."),
                t("Quita aplicaciones de pedido de comida o limita el alcohol en casa.", "Delete food-delivery apps or limit alcohol at home.", "Remova aplicativos de pedido de comida ou limite o álcool em casa."),
                t("Sirve raciones en el plato; come en la mesa, sin pantallas.", "Serve portions on the plate; eat at the table without screens.", "Sirva porções no prato; coma à mesa, sem telas."),
                t("Elige una pequeña obra de caridad diaria ofrecida por alguien.", "Choose a small daily act of charity offered for someone.", "Escolha uma pequena obra de caridade diária oferecida por alguém.")
            )
        ),
        GuidePhase(
            title = t("Atender la emoción de fondo", "Attend to the underlying emotion", "Atender a emoção de fundo"),
            days = "15–21",
            focus = t("Dar a la tristeza, el estrés o la soledad una respuesta mejor que la comida.", "Give sadness, stress or loneliness a better answer than food.", "Dar à tristeza, ao estresse ou à solidão uma resposta melhor que a comida."),
            practices = listOf(
                t("Para cada antojo emocional, prepara una alternativa: llamar, caminar, rezar, escribir, ducharte.", "For each emotional craving, prepare an alternative: call, walk, pray, write, shower.", "Para cada vontade emocional, prepare uma alternativa: ligar, caminhar, rezar, escrever, tomar banho."),
                t("Dedica diez minutos de oración a presentar a Dios lo que sientes, sin taparlo con comida.", "Give ten minutes of prayer to presenting to God what you feel, instead of covering it with food.", "Dedique dez minutos de oração a apresentar a Deus o que sente, sem tampar com comida."),
                t("Habla con alguien de confianza o con tu director espiritual sobre lo que hay debajo.", "Talk with a trusted person or your spiritual director about what lies beneath.", "Converse com alguém de confiança ou com seu diretor espiritual sobre o que há por baixo."),
                t("Cuida el descanso y el movimiento, adecuados a tu salud.", "Look after rest and movement, suited to your health.", "Cuide do descanso e do movimento, adequados à sua saúde.")
            )
        ),
        GuidePhase(
            title = t("Ayuno, gratitud y generosidad", "Fasting, gratitude and generosity", "Jejum, gratidão e generosidade"),
            days = "22–30",
            focus = t("Aprender a disfrutar con libertad y a compartir.", "Learn to enjoy with freedom and to share.", "Aprender a desfrutar com liberdade e a partilhar."),
            practices = listOf(
                t("Elige una obra de caridad o una penitencia no alimentaria; no adoptes ayunos voluntarios si pueden perjudicar tu salud.", "Choose an act of charity or a non-food penance; do not undertake voluntary fasting if it may harm your health.", "Escolha uma obra de caridade ou uma penitência não alimentar; não adote jejuns voluntários se puderem prejudicar sua saúde."),
                t("Dona el ahorro a alguien necesitado o comparte una comida con quien está solo.", "Give the savings to someone in need or share a meal with someone alone.", "Doe a economia a alguém necessitado ou partilhe uma refeição com quem está sozinho."),
                t("Cada comida, nombra un motivo de gratitud (el alimento, quien lo cocinó, quien no tiene).", "At each meal, name a reason for gratitude (the food, the cook, those who have none).", "Em cada refeição, diga um motivo de gratidão (o alimento, quem cozinhou, quem não tem)."),
                t("Protocolo de recaída: si te excedes, da gracias por lo que sí lograste, no ayunes por castigo, retoma el plan en la siguiente comida y cuéntalo en confesión si fue falta grave.", "Relapse protocol: if you overdo it, give thanks for what you did achieve, do not fast as punishment, resume the plan at the next meal and tell it in confession if it was grave.", "Protocolo de recaída: se exagerar, agradeça o que conseguiu, não jejue como castigo, retome o plano na próxima refeição e conte na confissão se foi falta grave.")
            )
        ),
        GuidePhase(
            title = t("Consolidar y escribir una regla", "Consolidate and write a rule", "Consolidar e escrever uma regra"),
            days = "31–40",
            focus = t("Hacer duradera la templanza con una regla sencilla y sostenible.", "Make temperance last with a simple, sustainable rule.", "Tornar a temperança duradoura com uma regra simples e sustentável."),
            practices = listOf(
                t("Escribe tu regla de vida: horarios, cuidado de la salud, bendición de mesa, caridad y apoyo.", "Write your rule of life: schedules, care for health, grace at table, charity and support.", "Escreva sua regra de vida: horários, cuidado com a saúde, bênção da mesa, caridade e apoio."),
                t("Revísala con tu director y, si procede, con un profesional de salud o nutrición.", "Review it with your director and, where appropriate, with a health or nutrition professional.", "Revise-a com seu diretor e, se for o caso, com um profissional de saúde ou nutrição."),
                t("Celebra con moderación y gratitud: la fiesta también es parte de la templanza.", "Celebrate with moderation and gratitude: feasting is also part of temperance.", "Celebre com moderação e gratidão: a festa também faz parte da temperança."),
                t("Haz un repaso mensual y pide ayuda si el patrón vuelve.", "Review monthly and ask for help if the pattern returns.", "Faça uma revisão mensal e peça ajuda se o padrão voltar.")
            )
        )
    ),
    scripture = listOf(
        GuideScripture(
            t("1 Co 10,31", "1 Cor 10:31", "1Cor 10,31"),
            t("Comer y beber también se hacen para la gloria de Dios: la comida es don, y la templanza consiste en recibirla con gratitud y medida.", "Eating and drinking too are done for God's glory: food is a gift, and temperance is receiving it with gratitude and measure.", "Comer e beber também se fazem para a glória de Deus: a comida é dom, e a temperança consiste em recebê-la com gratidão e medida.")
        ),
        GuideScripture(
            t("Lc 21,34", "Luke 21:34", "Lc 21,34"),
            t("Jesús advierte de que el corazón se embota con los excesos de la comida y la bebida y los afanes de la vida: invita a estar despiertos.", "Jesus warns that the heart grows dull with excess of food and drink and the cares of life: he invites us to stay awake.", "Jesus adverte que o coração se embota com os excessos da comida e da bebida e os cuidados da vida: convida a permanecer despertos.")
        ),
        GuideScripture(
            t("Flp 3,18-19", "Phil 3:18-19", "Fl 3,18-19"),
            t("Pablo describe a quienes tienen por dios su vientre: advierte contra poner el centro de la vida en el apetito.", "Paul describes those whose god is their belly: a warning against placing the centre of life in appetite.", "Paulo descreve aqueles cujo deus é o ventre: adverte contra pôr o centro da vida no apetite.")
        ),
        GuideScripture(
            t("Mt 4,1-4", "Matt 4:1-4", "Mt 4,1-4"),
            t("Jesús, tras ayunar en el desierto, responde que no solo de pan vive el hombre: el ayuno enseña a distinguir el hambre del cuerpo y la del alma.", "Jesus, after fasting in the desert, answers that man does not live by bread alone: fasting teaches us to tell bodily hunger from hunger of the soul.", "Jesus, depois de jejuar no deserto, responde que nem só de pão vive o homem: o jejum ensina a distinguir a fome do corpo da fome da alma.")
        ),
        GuideScripture(
            t("Ga 5,22-23", "Gal 5:22-23", "Gl 5,22-23"),
            t("El dominio de sí figura entre los frutos del Espíritu: no es solo conquista propia, es don que se pide y crece.", "Self-control is listed among the fruits of the Spirit: not merely our own conquest, but a gift that is asked for and grows.", "O domínio de si figura entre os frutos do Espírito: não é só conquista própria, é dom que se pede e cresce.")
        )
    ),
    saintsWisdom = listOf(
        GuideCitation(
            t("Santo Tomás de Aquino", "St Thomas Aquinas", "Santo Tomás de Aquino"),
            t("Define la gula como el apetito desordenado de comer y beber y explica que el pecado está en apartarse de la razón, no en el placer de comer en sí; de ella nacen (a. 6) la alegría desordenada, la chocarrería, la impureza, la locuacidad y el embotamiento de la mente.", "He defines gluttony as the disordered appetite for food and drink and explains that the sin lies in departing from reason, not in the pleasure of eating itself; from it arise (a. 6) inane joy, scurrility, uncleanness, talkativeness and dullness of mind.", "Define a gula como o apetite desordenado de comer e beber e explica que o pecado está em afastar-se da razão, não no prazer de comer em si; dela nascem (a. 6) a alegria desordenada, a chocarrice, a impureza, a loquacidade e o embotamento da mente."),
            t("Suma Teológica II-II, q. 148", "Summa Theologiae II-II, q. 148", "Suma Teológica II-II, q. 148"),
            false
        ),
        GuideCitation(
            t("San Gregorio Magno", "St Gregory the Great", "São Gregório Magno"),
            t("Distingue cinco maneras de pecar de gula (antes de tiempo, con lujo, en exceso, con avidez, con rebuscamiento) y enumera las hijas de la gula; enseña que quien no domina el vientre queda expuesto a otros vicios.", "He distinguishes five ways of sinning by gluttony (too soon, too sumptuously, too much, too greedily, too elaborately) and lists the daughters of gluttony; he teaches that whoever does not master the belly is exposed to other vices.", "Distingue cinco modos de pecar por gula (antes da hora, com luxo, em excesso, com avidez, com requinte excessivo) e enumera as filhas da gula; ensina que quem não domina o ventre fica exposto a outros vícios."),
            t("Moralia in Job XXX, 18 y XXXI, 45", "Moralia in Job XXX, 18 and XXXI, 45", "Moralia in Job XXX, 18 e XXXI, 45"),
            false
        ),
        GuideCitation(
            t("San Juan Casiano", "St John Cassian", "São João Cassiano"),
            t("Casiano trata la gula como la primera batalla del monje: enseña a comer con medida y a hora regular, evitando tanto el exceso como los ayunos desmedidos, y pone la prudencia (discreción) como guía del ayuno.", "Cassian treats gluttony as the monk's first battle: he teaches eating with measure and at regular hours, avoiding both excess and immoderate fasts, and makes prudence (discretion) the guide of fasting.", "Cassiano trata a gula como a primeira batalha do monge: ensina a comer com medida e em hora regular, evitando tanto o excesso quanto os jejuns desmedidos, e põe a prudência (discrição) como guia do jejum."),
            t("Instituciones V (sobre la gula) y Conferencias II (sobre la discreción)", "Institutes, Book V (on gluttony) and Conferences II (on discretion)", "Instituições, livro V (sobre a gula) e Conferências II (sobre a discrição)"),
            false
        ),
        GuideCitation(
            t("Evagrio Póntico", "Evagrius Ponticus", "Evágrio Pôntico"),
            t("Evagrio presenta la gula como el primero de los pensamientos o «logismoi» que el monje debe enfrentar, porque abre la puerta a los demás, y enseña a vencerla con la constancia y la moderación en lo pequeño.", "Evagrius presents gluttony as the first of the thoughts or “logismoi” the monk must face, because it opens the door to the others, and teaches overcoming it by constancy and moderation in small things.", "Evágrio apresenta a gula como o primeiro dos pensamentos ou «logismoi» que o monge deve enfrentar, porque abre a porta aos demais, e ensina a vencê-la com constância e moderação nas pequenas coisas."),
            t("Praktikos 6-7", "Praktikos 6–7", "Praktikos 6-7"),
            false
        )
    ),
    sacramentalHelps = t(
        "La confesión regular da perdón y fuerza para empezar de nuevo sin escrúpulo. La Eucaristía, banquete verdadero, educa el hambre más profunda: preparar la comunión con el ayuno eucarístico y con gratitud ordena también el resto de las comidas. Ayuda la bendición de la mesa, el ayuno y la abstinencia en los días que la Iglesia señala y, si tu salud lo permite, el ayuno voluntario ofrecido por los pobres o las almas del purgatorio (CEC 1434, 2043). También la dirección espiritual y la oración ante el Señor por lo que hay debajo del apetito. Los sacramentales (la bendición de los alimentos) recuerdan que todo es don.",
        "Regular confession brings forgiveness and strength to begin again without scruple. The Eucharist, the true banquet, educates the deepest hunger: preparing for communion with the Eucharistic fast and with gratitude also orders every other meal. Helpful are grace at table, fasting and abstinence on the days the Church sets and, if your health allows, voluntary fasting offered for the poor or the holy souls (CCC 1434, 2043). Also spiritual direction and prayer before the Lord about what lies beneath the appetite. Sacramentals (the blessing of food) remind us that everything is gift.",
        "A confissão regular dá perdão e força para recomeçar sem escrúpulo. A Eucaristia, o verdadeiro banquete, educa a fome mais profunda: preparar a comunhão com o jejum eucarístico e com gratidão ordena também as demais refeições. Ajudam a bênção da mesa, o jejum e a abstinência nos dias que a Igreja determina e, se a saúde permitir, o jejum voluntário oferecido pelos pobres ou pelas almas do purgatório (CIC 1434, 2043). Também a direção espiritual e a oração diante do Senhor sobre o que há por baixo do apetite. Os sacramentais (a bênção dos alimentos) lembram que tudo é dom."
    ),
    whenToSeekHelp = t(
        "Habla con un confesor o director espiritual si la gula te domina o te avergüenza. Si comes de forma incontrolable, haces atracones seguidos de purgas o ayunos extremos, te obsesionas con el peso o la imagen, o si bebes alcohol de modo que no logras controlar, que daña tu salud, tu trabajo o tu familia, o con síntomas de abstinencia, busca ayuda profesional cuanto antes: un médico, un psicólogo o un servicio especializado, y grupos de apoyo donde los haya. No son faltas de fe sino problemas de salud que se atienden también con la gracia. Con alcohol u otras sustancias, no suspendas el consumo de golpe sin consejo médico. Si hay riesgo para tu vida o la de otros, llama a emergencias. Nunca ayunes sin consultar si estás embarazada, enferma, eres menor o tienes diabetes u otra condición.",
        "Speak with a confessor or spiritual director if gluttony dominates or shames you. If you eat uncontrollably, binge followed by purging or extreme fasting, obsess over weight or image, or drink alcohol in a way you cannot control, that damages your health, work or family, or with withdrawal symptoms, seek professional help as soon as possible: a doctor, a psychologist or a specialised service, and support groups where available. These are not failures of faith but health problems, also met with grace. With alcohol or other substances, do not stop suddenly without medical advice. If life is at risk, call emergency services. Never fast without consulting if you are pregnant, ill, a minor, diabetic or have another condition.",
        "Converse com um confessor ou diretor espiritual se a gula o domina ou o envergonha. Se você come de forma incontrolável, tem episódios de compulsão seguidos de purgação ou jejuns extremos, tem obsessão por peso ou imagem, ou bebe álcool de um modo que não consegue controlar, que prejudica sua saúde, trabalho ou família, ou com sintomas de abstinência, procure ajuda profissional quanto antes: um médico, um psicólogo ou um serviço especializado, e grupos de apoio onde houver. Não são falhas de fé, mas problemas de saúde, também acolhidos pela graça. Com álcool ou outras substâncias, não pare de repente sem orientação médica. Se há risco de vida, ligue para a emergência. Nunca jejue sem consultar se estiver grávida, doente, for menor de idade, tiver diabetes ou outra condição."
    ),
    sources = listOf(
        t("Catecismo de la Iglesia Católica 1735 y 1767 (responsabilidad), 1809 (templanza), 2288-2290 (salud, comida, bebida, embriaguez), 1866 (vicios capitales), 1434 y 2043 (ayuno y penitencia)", "Catechism of the Catholic Church 1735 and 1767 (responsibility), 1809 (temperance), 2288–2290 (health, food, drink, drunkenness), 1866 (capital vices), 1434 and 2043 (fasting and penance)", "Catecismo da Igreja Católica 1735 e 1767 (responsabilidade), 1809 (temperança), 2288-2290 (saúde, comida, bebida, embriaguez), 1866 (vícios capitais), 1434 e 2043 (jejum e penitência)"),
        t("Santo Tomás de Aquino, Suma Teológica II-II, qq. 146-148", "St Thomas Aquinas, Summa Theologiae II-II, qq. 146-148", "Santo Tomás de Aquino, Suma Teológica II-II, qq. 146-148"),
        t("San Juan Casiano, Instituciones, libro V; Conferencias II", "St John Cassian, Institutes, Book V; Conferences II", "São João Cassiano, Instituições, livro V; Conferências II"),
        t("San Gregorio Magno, Moralia in Job XXX, 18 y XXXI, 45", "St Gregory the Great, Moralia in Job XXX, 18 and XXXI, 45", "São Gregório Magno, Moralia in Job XXX, 18 e XXXI, 45"),
        t("Evagrio Póntico, Praktikos 6-7", "Evagrius Ponticus, Praktikos 6–7", "Evágrio Pôntico, Praktikos 6-7")
    )
)

private val sloth = TemptationGuide(
    sinKey = "SLOTH",
    summary = t(
        "La pereza espiritual, o acedia, es una tristeza y desgana ante los bienes de Dios y los deberes que nos pide: rezar, servir, perseverar (CEC 2094, 2733). La virtud que la sana es la diligencia unida a la esperanza, que sigue adelante por amor aunque no se sienta fervor. Se opone al gozo de la caridad (Santo Tomás, Suma Teológica II-II, q. 35, entre los vicios opuestos al gozo). No es lo mismo que el cansancio o la enfermedad, que merecen descanso y cuidado.",
        "Spiritual sloth, or acedia, is a sadness and listlessness before the goods of God and the duties he asks of us: praying, serving, persevering (CCC 2094, 2733). The virtue that heals it is diligence joined to hope, which goes on out of love even when no fervour is felt. It is opposed to the joy of charity (St Thomas, Summa Theologiae II-II, q. 35, among the vices opposed to joy). It is not the same as tiredness or illness, which deserve rest and care.",
        "A preguiça espiritual, ou acídia, é uma tristeza e desânimo diante dos bens de Deus e dos deveres que ele nos pede: rezar, servir, perseverar (CIC 2094, 2733). A virtude que a cura é a diligência unida à esperança, que segue em frente por amor mesmo sem sentir fervor. Opõe-se à alegria da caridade (Santo Tomás, Suma Teológica II-II, q. 35, entre os vícios opostos à alegria). Não é o mesmo que cansaço ou doença, que merecem descanso e cuidado."
    ),
    howItWorks = t(
        "La acedia no es simple pereza de cuerpo. Se presenta como un tedio que invade la oración y el deber: la oración parece vacía, el trabajo, inútil, y de pronto cualquier otra cosa resulta más urgente e interesante. Las ocasiones típicas son la rutina prolongada, las sequedades, el cansancio acumulado, el fracaso, la soledad y los momentos «de mediodía» de la vida, cuando la novedad ha pasado y el esfuerzo pesa. San Juan Casiano y Evagrio la llamaron el «demonio del mediodía», porque ataca cuando el día parece no acabar: el monje mira el reloj y la ventana, siente que el tiempo no avanza y sueña con estar en otro sitio.\n\nSus rostros son dos, opuestos y engañosos. Uno es la huida hacia la inercia: dormir de más, el móvil sin fin, aplazar siempre, abandonar la oración o la Misa «hasta que me sienta mejor». El otro es el activismo: llenarse de tareas, proyectos o incluso de obras buenas para no detenerse ante Dios ni ante uno mismo. Ambos comparten el mismo fondo: evitar la intimidad con Dios y la tarea concreta que hoy toca. Santo Tomás la define como tristeza ante el bien divino, y señala sus frutos: desesperanza, pusilanimidad, rencor, malicia, dispersión de la mente.\n\nLos tres pasos clásicos se reconocen: la sugestión (un «¿para qué?» o un «mañana»), el deleite (acariciar la idea de abandonar o de distraerse) y el consentimiento (omitir lo debido). Y el autoengaño dice: «Dios no me escucha», «soy un hipócrita si rezo sin ganas», «ya lo haré cuando tenga tiempo». Pero la fe no depende del sentimiento.",
        "Acedia is not simple laziness of body. It presents itself as a weariness that invades prayer and duty: prayer seems empty, work useless, and suddenly anything else feels more urgent and interesting. Typical occasions are prolonged routine, dryness, accumulated tiredness, failure, loneliness and the “noonday” moments of life, when novelty has passed and effort weighs. St John Cassian and Evagrius called it the “noonday demon”, because it strikes when the day seems endless: the monk watches the clock and the window, feels time standing still and dreams of being elsewhere.\n\nIt has two faces, opposite and deceptive. One is flight into inertia: oversleeping, the endless phone, always postponing, abandoning prayer or Mass “until I feel better”. The other is activism: filling oneself with tasks, projects or even good works so as never to stop before God or before oneself. Both share the same root: avoiding intimacy with God and the concrete task of today. Aquinas defines it as sorrow before the divine good, and notes its fruits: despair, faint-heartedness, rancour, malice, wandering of the mind.\n\nThe three classic steps are recognisable: suggestion (a “what for?” or a “tomorrow”), delight (caressing the idea of quitting or distraction) and consent (omitting what is due). And self-deception says: “God doesn't hear me”, “I'm a hypocrite if I pray without desire”, “I'll do it when I have time”. But faith does not depend on feeling.",
        "A acídia não é simples preguiça do corpo. Apresenta-se como um tédio que invade a oração e o dever: a oração parece vazia, o trabalho, inútil, e de repente qualquer outra coisa parece mais urgente e interessante. As ocasiões típicas são a rotina prolongada, as securas, o cansaço acumulado, o fracasso, a solidão e os momentos «de meio-dia» da vida, quando a novidade passou e o esforço pesa. São João Cassiano e Evágrio a chamaram de «demônio do meio-dia», porque ataca quando o dia parece não acabar: o monge olha o relógio e a janela, sente que o tempo não anda e sonha em estar em outro lugar.\n\nSeus rostos são dois, opostos e enganosos. Um é a fuga para a inércia: dormir demais, o celular sem fim, adiar sempre, abandonar a oração ou a Missa «até me sentir melhor». O outro é o ativismo: encher-se de tarefas, projetos ou até de boas obras para nunca parar diante de Deus nem de si mesmo. Ambos compartilham o mesmo fundo: evitar a intimidade com Deus e a tarefa concreta de hoje. Santo Tomás a define como tristeza diante do bem divino e aponta seus frutos: desesperança, pusilanimidade, rancor, malícia, dispersão da mente.\n\nOs três passos clássicos são reconhecíveis: a sugestão (um «para quê?» ou um «amanhã»), o deleite (acariciar a ideia de largar ou de se distrair) e o consentimento (omitir o devido). E o autoengano diz: «Deus não me escuta», «sou hipócrita se rezo sem vontade», «faço quando tiver tempo». Mas a fé não depende do sentimento."
    ),
    whyItIsHard = t(
        "Es difícil porque se disfraza de cansancio razonable, y porque su propio síntoma, la falta de ganas, es lo que parece impedirnos combatirla. El hábito de evitar lo costoso se refuerza: cada vez que se escapa de la incomodidad hacia una distracción, el cuerpo aprende que ese es el camino, y la próxima vez cuesta más empezar. Las pantallas, siempre a mano, ofrecen un alivio inmediato que deja más vacío. A ello se suma la concupiscencia, que debilita la voluntad (CEC 405, 1264, 2515), y una cultura de prisa y de entretenimiento continuo, que confunde estar ocupado con estar vivo.\n\nHay además un cansancio legítimo y una tristeza que puede ser enfermedad, y distinguirlos de la acedia no es fácil: por eso conviene acompañarse. Y la vergüenza («qué mala persona soy por no tener ganas») agrava el ciclo. La Iglesia recuerda que el combate de la oración es largo y que la perseverancia, más que el sentimiento, es la medida (CEC 2725, 2733).",
        "It is hard because it disguises itself as reasonable tiredness, and because its own symptom, lack of desire, seems to prevent us from fighting it. The habit of avoiding the costly reinforces itself: each time we escape discomfort into distraction, the body learns that this is the way, and next time it is harder to begin. Screens, always at hand, offer instant relief that leaves more emptiness. Add concupiscence, which weakens the will (CCC 405, 1264, 2515), and a culture of haste and continuous entertainment that confuses being busy with being alive.\n\nThere is also legitimate tiredness and a sadness that may be illness, and telling them from acedia is not easy: hence the value of accompaniment. And shame (“what a bad person I am for lacking desire”) worsens the cycle. The Church reminds us that the battle of prayer is long and that perseverance, more than feeling, is the measure (CCC 2725, 2733).",
        "É difícil porque se disfarça de cansaço razoável, e porque seu próprio sintoma, a falta de vontade, parece nos impedir de combatê-la. O hábito de evitar o custoso se reforça: cada vez que se foge do incômodo para uma distração, o corpo aprende que esse é o caminho, e da próxima vez custa mais começar. As telas, sempre à mão, oferecem um alívio imediato que deixa mais vazio. Soma-se a concupiscência, que enfraquece a vontade (CIC 405, 1264, 2515), e uma cultura de pressa e entretenimento contínuo, que confunde estar ocupado com estar vivo.\n\nHá também um cansaço legítimo e uma tristeza que pode ser doença, e distingui-los da acídia não é fácil: por isso convém ser acompanhado. E a vergonha («que pessoa má sou por não ter vontade») agrava o ciclo. A Igreja lembra que o combate da oração é longo e que a perseverança, mais que o sentimento, é a medida (CIC 2725, 2733)."
    ),
    warningSigns = listOf(
        t("Aplazas la oración, la Misa o un deber importante una y otra vez, con excusas razonables.", "You keep postponing prayer, Mass or an important duty, with reasonable excuses.", "Você adia a oração, a Missa ou um dever importante vezes sem conta, com desculpas razoáveis."),
        t("Cuando rezas, miras el reloj, te distraes o te quedas dormido, y sientes que «no sirve de nada».", "When you pray, you watch the clock, drift or fall asleep, and feel it is “no use”.", "Quando reza, olha o relógio, se distrai ou adormece, e sente que «não adianta nada»."),
        t("Te refugias en el móvil, series, compras o ruido para no estar a solas contigo ni con Dios.", "You take refuge in the phone, series, shopping or noise so as not to be alone with yourself or with God.", "Você se refugia no celular, séries, compras ou barulho para não ficar a sós consigo nem com Deus."),
        t("O al revés: llenas la agenda sin parar y no encuentras un rato de silencio ni de descanso.", "Or the reverse: you fill the agenda non-stop and cannot find a moment of silence or rest.", "Ou o contrário: enche a agenda sem parar e não encontra um momento de silêncio nem de descanso."),
        t("Las cosas de Dios te dan fastidio o indiferencia, y todo parece gris y sin sentido.", "The things of God bring annoyance or indifference, and everything seems grey and pointless.", "As coisas de Deus lhe dão fastio ou indiferença, e tudo parece cinza e sem sentido."),
        t("Sueñas con cambiar de trabajo, de vocación, de comunidad o de lugar para «empezar de cero».", "You dream of changing job, vocation, community or place to “start from scratch”.", "Você sonha em mudar de trabalho, de vocação, de comunidade ou de lugar para «recomeçar do zero».")
    ),
    inTheMoment = listOf(
        t("Da un paso mínimo ahora: diez minutos de oración, abrir el documento, hacer la primera llamada. Empieza pequeño y por poco tiempo.", "Take a minimal step now: ten minutes of prayer, open the document, make the first call. Start small and for a short time.", "Dê um passo mínimo agora: dez minutos de oração, abrir o documento, fazer o primeiro telefonema. Comece pequeno e por pouco tempo."),
        t("Nómbralo: «esto es acedia, no la verdad». El sentimiento es real, pero no es una orden.", "Name it: “this is acedia, not the truth”. The feeling is real, but it is not a command.", "Nomeie: «isto é acídia, não a verdade». O sentimento é real, mas não é uma ordem."),
        t("Reza con honestidad: «Señor, no tengo ganas; aquí estoy». Una oración seca y fiel vale más que una brillante e interrumpida.", "Pray honestly: “Lord, I have no desire; here I am”. A dry, faithful prayer is worth more than a brilliant one abandoned.", "Reze com honestidade: «Senhor, não tenho vontade; aqui estou». Uma oração seca e fiel vale mais que uma brilhante e abandonada."),
        t("Quédate en el sitio: no cambies de actividad en cuanto surja el tedio; aguanta unos minutos más y luego decide.", "Stay put: do not switch activity as soon as the weariness appears; hold on a few more minutes, then decide.", "Fique no lugar: não mude de atividade assim que surgir o tédio; aguente mais alguns minutos e depois decida."),
        t("Cuida el cuerpo: bebe agua, estira, sal a caminar, abre una ventana. A veces la acedia es también cansancio.", "Look after the body: drink water, stretch, go for a walk, open a window. Sometimes acedia is also tiredness.", "Cuide do corpo: beba água, alongue-se, saia para caminhar, abra uma janela. Às vezes a acídia é também cansaço."),
        t("Pide ayuda: escribe o llama a un amigo, un director o un hermano de comunidad. No pelees solo.", "Ask for help: text or call a friend, a director or a community member. Do not fight alone.", "Peça ajuda: escreva ou ligue para um amigo, um diretor ou um irmão de comunidade. Não lute sozinho."),
        t("Si hay desesperanza profunda o ideas de hacerte daño, deja la ascesis: pide ayuda inmediata a alguien de confianza o a emergencias.", "If there is deep hopelessness or thoughts of harming yourself, set the ascetic effort aside: seek immediate help from someone you trust or from emergency services.", "Se há desesperança profunda ou pensamentos de se ferir, deixe a ascese: peça ajuda imediata a alguém de confiança ou à emergência.")
    ),
    dailyRoutine = listOf(
        t("Mañana: ofrece el día, reza un salmo o una breve oración, y decide la primera tarea concreta antes de abrir el móvil.", "Morning: offer the day, pray a psalm or short prayer, and decide the first concrete task before opening the phone.", "Manhã: ofereça o dia, reze um salmo ou breve oração, e decida a primeira tarefa concreta antes de abrir o celular."),
        t("Horario fijo de oración, aunque sea breve (10-15 minutos), en el mismo lugar y a la misma hora; la regularidad vence al ánimo.", "A fixed prayer time, even short (10-15 minutes), in the same place at the same hour; regularity beats mood.", "Horário fixo de oração, ainda que breve (10-15 minutos), no mesmo lugar e à mesma hora; a regularidade vence o ânimo."),
        t("Orden en el trabajo: tres prioridades del día, bloques de concentración con descansos reales, sin pantallas tentadoras.", "Order in work: three priorities for the day, focused blocks with real breaks, without tempting screens.", "Ordem no trabalho: três prioridades do dia, blocos de concentração com descansos reais, sem telas tentadoras."),
        t("Mediodía: pausa de un minuto para ofrecer el cansancio y rezar un Ave María o el Ángelus; revisa si estás huyendo o corriendo.", "Midday: a one-minute pause to offer the tiredness and pray a Hail Mary or the Angelus; check whether you are fleeing or racing.", "Meio-dia: pausa de um minuto para oferecer o cansaço e rezar uma Ave-Maria ou o Angelus; veja se está fugindo ou correndo."),
        t("Noche: examen al modo de San Ignacio: gracias, luz, repaso (¿qué evité hoy?, ¿qué hice por amor?), perdón y propósito; duerme lo suficiente.", "Evening: an examen in the manner of St Ignatius: thanks, light, review (what did I avoid today, what did I do out of love?), forgiveness and resolve; sleep enough.", "Noite: exame ao modo de Santo Inácio: ação de graças, luz, revisão (o que evitei hoje, o que fiz por amor?), perdão e propósito; durma o suficiente."),
        t("Un acto de servicio concreto al día y un descanso sano (paseo, amigos, deporte) sin culpa.", "One concrete act of service a day and a healthy rest (a walk, friends, sport) without guilt.", "Um ato de serviço concreto por dia e um descanso saudável (passeio, amigos, esporte) sem culpa."),
        t("Semanal: Misa dominical, confesión regular y un día de descanso verdadero, sin activismo.", "Weekly: Sunday Mass, regular confession and a true day of rest, without activism.", "Semanal: Missa dominical, confissão regular e um dia de descanso verdadeiro, sem ativismo.")
    ),
    plan = listOf(
        GuidePhase(
            title = t("Ordenar lo básico", "Put the basics in order", "Ordenar o básico"),
            days = "1–7",
            focus = t("Distinguir cansancio, tristeza y acedia, y poner orden mínimo.", "Tell apart tiredness, sadness and acedia, and set a minimum order.", "Distinguir cansaço, tristeza e acídia, e pôr uma ordem mínima."),
            practices = listOf(
                t("Cuida sueño, comida y movimiento; si hay agotamiento o tristeza persistente, consulta a un médico.", "Care for sleep, food and movement; if there is persistent exhaustion or sadness, consult a doctor.", "Cuide do sono, da comida e do movimento; se há esgotamento ou tristeza persistente, consulte um médico."),
                t("Confiésate y cuéntale a tu confesor o director lo que sientes, sin maquillarlo.", "Go to confession and tell your confessor or director what you feel, without dressing it up.", "Confesse-se e conte ao seu confessor ou diretor o que sente, sem maquiar."),
                t("Fija una hora y un lugar para la oración de cada día; diez minutos bastan.", "Fix a time and a place for daily prayer; ten minutes are enough.", "Fixe uma hora e um lugar para a oração de cada dia; dez minutos bastam."),
                t("Anota tus «huidas» típicas (móvil, tele, comida, compras) y a qué horas.", "Note your typical “escapes” (phone, TV, food, shopping) and at what hours.", "Anote suas «fugas» típicas (celular, TV, comida, compras) e em que horas.")
            )
        ),
        GuidePhase(
            title = t("Empezar pequeño y fiel", "Begin small and faithful", "Começar pequeno e fiel"),
            days = "8–14",
            focus = t("Construir constancia con metas diminutas y cumplibles.", "Build constancy with tiny, doable goals.", "Construir constância com metas minúsculas e cumpríveis."),
            practices = listOf(
                t("Cada mañana, una sola tarea importante, la más difícil, antes de lo demás.", "Each morning, one important task, the hardest, before anything else.", "Cada manhã, uma única tarefa importante, a mais difícil, antes do resto."),
                t("Mantén la oración diaria aunque sea seca; no midas el éxito por el consuelo.", "Keep daily prayer even when dry; do not measure success by consolation.", "Mantenha a oração diária mesmo seca; não meça o sucesso pelo consolo."),
                t("Reduce las distracciones: notificaciones fuera, móvil lejos durante la oración y el trabajo.", "Reduce distractions: notifications off, phone away during prayer and work.", "Reduza as distrações: notificações desligadas, celular longe durante a oração e o trabalho."),
                t("Agradece al final del día un pequeño logro, aunque sea mínimo.", "At day's end give thanks for one small achievement, however minimal.", "No fim do dia agradeça uma pequena conquista, ainda que mínima.")
            )
        ),
        GuidePhase(
            title = t("Perseverar en la sequedad", "Persevere in dryness", "Perseverar na secura"),
            days = "15–21",
            focus = t("Aprender que la fidelidad vale más que el fervor sentido.", "Learn that fidelity is worth more than felt fervour.", "Aprender que a fidelidade vale mais que o fervor sentido."),
            practices = listOf(
                t("Lee con calma Hb 12,1-3 y Lc 18,1; medita la agonía de Jesús en Getsemaní.", "Read slowly Heb 12:1-3 and Luke 18:1; meditate on Jesus' agony in Gethsemane.", "Leia com calma Hb 12,1-3 e Lc 18,1; medite a agonia de Jesus no Getsêmani."),
                t("Añade lectura espiritual breve o un rosario despacio, con atención.", "Add brief spiritual reading or a slow, attentive rosary.", "Acrescente leitura espiritual breve ou um terço devagar, com atenção."),
                t("Practica una pequeña mortificación: levantarte a la primera, dejar el móvil un tramo del día.", "Practise a small mortification: getting up at the first alarm, leaving the phone aside for part of the day.", "Pratique uma pequena mortificação: levantar-se ao primeiro despertador, deixar o celular de lado em parte do dia."),
                t("Habla semanalmente con tu director o con un amigo sobre cómo va el tedio.", "Talk weekly with your director or a friend about how the weariness is going.", "Converse semanalmente com seu diretor ou um amigo sobre como vai o tédio.")
            )
        ),
        GuidePhase(
            title = t("Servir y reencontrar sentido", "Serve and rediscover meaning", "Servir e reencontrar sentido"),
            days = "22–30",
            focus = t("Salir de uno mismo: el servicio devuelve sentido al trabajo y a la oración.", "Step out of yourself: service gives meaning back to work and prayer.", "Sair de si: o serviço devolve sentido ao trabalho e à oração."),
            practices = listOf(
                t("Elige un servicio regular a otros (visita, parroquia, familia) y cúmplelo con constancia.", "Choose a regular service to others (a visit, parish, family) and keep it faithfully.", "Escolha um serviço regular aos outros (visita, paróquia, família) e cumpra-o com constância."),
                t("Ofrece cada tarea pesada por alguien concreto («esto es por…»).", "Offer each heavy task for someone specific (“this is for…”).", "Ofereça cada tarefa pesada por alguém concreto («isto é por…»)."),
                t("Si eres activista, reserva un tiempo de silencio sin producir nada ante Dios.", "If you are an activist, reserve a time of silence producing nothing before God.", "Se é ativista, reserve um tempo de silêncio sem produzir nada diante de Deus."),
                t("Protocolo de recaída: si abandonas un día, no esperes al lunes ni al «mes que viene»; retoma el mínimo hoy mismo y confiésalo si fue falta grave.", "Relapse protocol: if you drop a day, do not wait for Monday or “next month”; resume the minimum today and confess it if it was grave.", "Protocolo de recaída: se abandonar um dia, não espere a segunda-feira nem o «mês que vem»; retome o mínimo hoje mesmo e confesse se foi falta grave.")
            )
        ),
        GuidePhase(
            title = t("Consolidar y escribir una regla", "Consolidate and write a rule", "Consolidar e escrever uma regra"),
            days = "31–40",
            focus = t("Fijar un ritmo estable de oración, trabajo y descanso.", "Establish a steady rhythm of prayer, work and rest.", "Fixar um ritmo estável de oração, trabalho e descanso."),
            practices = listOf(
                t("Escribe tu regla de vida: horarios de oración y trabajo, descanso, servicio, apoyos, señales de alarma.", "Write your rule of life: prayer and work schedule, rest, service, supports, warning signals.", "Escreva sua regra de vida: horários de oração e trabalho, descanso, serviço, apoios, sinais de alarme."),
                t("Revísala con tu director y ajústala a tu estado de vida y salud.", "Review it with your director and adjust it to your state of life and health.", "Revise-a com seu diretor e ajuste-a ao seu estado de vida e saúde."),
                t("Planifica descanso verdadero y fiestas: la diligencia incluye el reposo.", "Plan real rest and feast days: diligence includes repose.", "Planeje descanso verdadeiro e festas: a diligência inclui o repouso."),
                t("Haz un repaso mensual y vuelve al mínimo cuando el tedio reaparezca.", "Review monthly and return to the minimum when weariness reappears.", "Faça uma revisão mensal e volte ao mínimo quando o tédio reaparecer.")
            )
        )
    ),
    scripture = listOf(
        GuideScripture(
            t("Hb 12,1-3", "Heb 12:1-3", "Hb 12,1-3"),
            t("Nos invita a correr con constancia, fijos los ojos en Jesús, para no cansarnos ni perder el ánimo: el remedio de la acedia es mirarlo a Él.", "It invites us to run with perseverance, eyes fixed on Jesus, so as not to grow weary or lose heart: the remedy for acedia is to look at him.", "Convida-nos a correr com perseverança, os olhos fixos em Jesus, para não nos cansarmos nem perdermos o ânimo: o remédio da acídia é olhar para Ele.")
        ),
        GuideScripture(
            t("Col 3,23-24", "Col 3:23-24", "Cl 3,23-24"),
            t("Trabajar de corazón, como para el Señor: da sentido y dignidad a lo ordinario, incluso cuando no se ve fruto.", "To work wholeheartedly as for the Lord gives meaning and dignity to the ordinary, even when no fruit is seen.", "Trabalhar de coração, como para o Senhor, dá sentido e dignidade ao ordinário, mesmo quando não se vê fruto.")
        ),
        GuideScripture(
            t("Ap 3,15-16", "Rev 3:15-16", "Ap 3,15-16"),
            t("La advertencia contra la tibieza: Cristo prefiere el fervor o incluso la franqueza del frío a una vida a medias. Es una llamada, no una condena.", "The warning against lukewarmness: Christ prefers fervour, or even the honesty of coldness, to a half-lived life. It is a call, not a condemnation.", "A advertência contra a mornidão: Cristo prefere o fervor, ou até a franqueza do frio, a uma vida pela metade. É um chamado, não uma condenação.")
        ),
        GuideScripture(
            t("Lc 18,1", "Luke 18:1", "Lc 18,1"),
            t("Jesús enseña que hay que orar siempre sin desfallecer: la perseverancia es parte de la oración.", "Jesus teaches that we must pray always without losing heart: perseverance is part of prayer.", "Jesus ensina que é preciso orar sempre sem desfalecer: a perseverança faz parte da oração.")
        ),
        GuideScripture(
            t("Ga 6,9", "Gal 6:9", "Gl 6,9"),
            t("No nos cansemos de hacer el bien: a su tiempo cosecharemos si no desfallecemos. Una promesa para el momento en que no se ve resultado.", "Let us not grow weary of doing good: in due time we shall reap if we do not lose heart. A promise for when no result is visible.", "Não nos cansemos de fazer o bem: a seu tempo colheremos se não desfalecermos. Uma promessa para quando não se vê resultado.")
        )
    ),
    saintsWisdom = listOf(
        GuideCitation(
            t("Evagrio Póntico", "Evagrius Ponticus", "Evágrio Pôntico"),
            t("Describe la acedia como el «demonio del mediodía»: hace que el día parezca larguísimo, lleva al monje a mirar sin cesar la ventana y el sol, a sentir aversión por el lugar y el trabajo, y a soñar con otros sitios; se vence con paciencia y con perseverancia en la celda y en la oración.", "He describes acedia as the “noonday demon”: it makes the day seem endless, leads the monk to keep looking at the window and the sun, to feel aversion for place and work, and to dream of other places; it is overcome with patience and perseverance in the cell and in prayer.", "Descreve a acídia como o «demônio do meio-dia»: faz o dia parecer longuíssimo, leva o monge a olhar sem cessar a janela e o sol, a sentir aversão pelo lugar e pelo trabalho, e a sonhar com outros lugares; vence-se com paciência e perseverança na cela e na oração."),
            t("Praktikos 12; 27-28", "Praktikos 12; 27–28", "Praktikos 12; 27-28"),
            false
        ),
        GuideCitation(
            t("San Juan Casiano", "St John Cassian", "São João Cassiano"),
            t("Casiano describe la acedia como el «demonio del mediodía» que ataca al monje con tedio, inquietud y deseo de huir, y recomienda el remedio del trabajo constante, la oración perseverante y la permanencia en el sitio; el ocioso es presa de muchos pensamientos.", "Cassian describes acedia as the “noonday demon” that assails the monk with weariness, restlessness and the wish to flee, and recommends the remedy of steady work, persevering prayer and staying in place; the idle person is prey to many thoughts.", "Cassiano descreve a acídia como o «demônio do meio-dia» que assalta o monge com tédio, inquietude e desejo de fugir, e recomenda o remédio do trabalho constante, da oração perseverante e da permanência no lugar; o ocioso é presa de muitos pensamentos."),
            t("Instituciones X (sobre la acedia)", "Institutes, Book X (on acedia)", "Instituições, livro X (sobre a acídia)"),
            false
        ),
        GuideCitation(
            t("Santo Tomás de Aquino", "St Thomas Aquinas", "Santo Tomás de Aquino"),
            t("Define la acedia como tristeza ante el bien espiritual divino, porque este supone esfuerzo; enseña que solo es grave cuando la razón consiente; los movimientos de la sola sensibilidad no lo son (a. 3). Enumera sus efectos (a. 4): desesperación, pusilanimidad, torpeza respecto de los mandamientos, rencor, malicia y divagación de la mente.", "He defines acedia as sorrow before the divine spiritual good, because it demands effort; he teaches that it is grave only when reason consents; movements of sensuality alone are not (a. 3). He lists its effects (a. 4): despair, faint-heartedness, sluggishness about the commandments, rancour, malice and wandering of the mind.", "Define a acídia como tristeza diante do bem espiritual divino, porque este exige esforço; ensina que só é grave quando a razão consente; os movimentos da mera sensibilidade não o são (a. 3). Enumera seus efeitos (a. 4): desespero, pusilanimidade, torpor quanto aos mandamentos, rancor, malícia e divagação da mente."),
            t("Suma Teológica II-II, q. 35", "Summa Theologiae II-II, q. 35", "Suma Teológica II-II, q. 35"),
            false
        ),
        GuideCitation(
            t("San Benito de Nursia", "St Benedict of Nursia", "São Bento de Núrsia"),
            t("San Benito advierte contra la ociosidad y organiza la jornada monástica con tiempos determinados de trabajo manual y lectura de la Palabra.", "Saint Benedict warns against idleness and orders the monastic day around set periods of manual work and sacred reading.", "São Bento alerta contra a ociosidade e organiza o dia monástico com horários definidos para o trabalho manual e a leitura da Palavra."),
            t("Regla de san Benito 48,1 (paráfrasis)", "Rule of St Benedict 48:1 (paraphrase)", "Regra de São Bento 48,1 (paráfrase)"),
            false
        )
    ),
    sacramentalHelps = t(
        "La confesión devuelve el ánimo: reconocer la desgana con sencillez, recibir el perdón y empezar de nuevo es ya un antídoto contra el desaliento. La Eucaristía, aunque no se sienta, es alimento de perseverancia; la adoración eucarística, aun en silencio y sequedad, enseña a estar ante el Señor sin buscar resultados. Ayudan la liturgia de las horas o un salmo diario, el Ángelus, el rosario, la lectura espiritual, el ayuno moderado y la dirección espiritual. Los sacramentales (el crucifijo a la vista, el agua bendita) sostienen la memoria. Y no olvides el descanso: el domingo, día del Señor (CEC 2184-2185), existe para reposar en Dios.",
        "Confession restores courage: acknowledging the listlessness simply, receiving forgiveness and beginning again is already an antidote to discouragement. The Eucharist, even unfelt, is food for perseverance; Eucharistic adoration, even in silence and dryness, teaches us to be before the Lord without seeking results. Helpful are the liturgy of the hours or a daily psalm, the Angelus, the rosary, spiritual reading, moderate fasting and spiritual direction. Sacramentals (the crucifix in view, holy water) sustain memory. And do not forget rest: Sunday, the Lord's Day (CCC 2184–2185), exists for resting in God.",
        "A confissão devolve o ânimo: reconhecer o desânimo com simplicidade, receber o perdão e recomeçar já é um antídoto contra o desalento. A Eucaristia, mesmo sem sentir, é alimento de perseverança; a adoração eucarística, ainda que em silêncio e secura, ensina a estar diante do Senhor sem buscar resultados. Ajudam a liturgia das horas ou um salmo diário, o Angelus, o terço, a leitura espiritual, o jejum moderado e a direção espiritual. Os sacramentais (o crucifixo à vista, a água benta) sustentam a memória. E não esqueça o descanso: o domingo, dia do Senhor (CIC 2184-2185), existe para repousar em Deus."
    ),
    whenToSeekHelp = t(
        "Habla con un confesor o director espiritual: la acedia se debilita cuando se comparte. Pero ten presente que el cansancio persistente, la pérdida de interés en casi todo, los cambios en el sueño o el apetito, o la tristeza que dura semanas pueden ser señales de un problema de salud, como la depresión, que no es falta de fe ni pecado y requiere atención médica y psicológica. Consulta a un profesional cualificado y combina esa ayuda con la espiritual. Si aparecen ideas de hacerte daño o de no querer vivir, pide ayuda de inmediato: habla con alguien de confianza y llama a los servicios de emergencia o de prevención del suicidio de tu país. Y evita los escrúpulos: tener sequedad o desgana no es en sí un pecado.",
        "Speak with a confessor or spiritual director: acedia weakens when shared. But keep in mind that persistent tiredness, loss of interest in almost everything, changes in sleep or appetite, or sadness lasting weeks may be signs of a health problem, such as depression, which is neither a lack of faith nor a sin and calls for medical and psychological care. Consult a qualified professional and combine that help with spiritual help. If thoughts of harming yourself or not wanting to live appear, seek help at once: speak with someone you trust and call emergency or suicide-prevention services in your country. And avoid scruples: dryness or listlessness is not in itself a sin.",
        "Converse com um confessor ou diretor espiritual: a acídia se enfraquece quando é partilhada. Mas tenha presente que cansaço persistente, perda de interesse em quase tudo, mudanças no sono ou no apetite, ou tristeza que dura semanas podem ser sinais de um problema de saúde, como a depressão, que não é falta de fé nem pecado e requer atenção médica e psicológica. Consulte um profissional qualificado e combine essa ajuda com a espiritual. Se surgirem pensamentos de se ferir ou de não querer viver, peça ajuda de imediato: fale com alguém de confiança e ligue para os serviços de emergência ou de prevenção do suicídio do seu país. E evite os escrúpulos: ter secura ou desânimo não é em si um pecado."
    ),
    sources = listOf(
        t("Catecismo de la Iglesia Católica 2094 (acedia y primer mandamiento), 2733 (acedia en la oración), 2725 (combate de la oración), 1866 (vicios capitales)", "Catechism of the Catholic Church 2094 (acedia and the first commandment), 2733 (acedia in prayer), 2725 (the battle of prayer), 1866 (capital vices)", "Catecismo da Igreja Católica 2094 (acídia e primeiro mandamento), 2733 (acídia na oração), 2725 (combate da oração), 1866 (vícios capitais)"),
        t("Santo Tomás de Aquino, Suma Teológica II-II, q. 35", "St Thomas Aquinas, Summa Theologiae II-II, q. 35", "Santo Tomás de Aquino, Suma Teológica II-II, q. 35"),
        t("San Juan Casiano, Instituciones, libro X", "St John Cassian, Institutes, Book X", "São João Cassiano, Instituições, livro X"),
        t("Evagrio Póntico, Praktikos 12; 27-28", "Evagrius Ponticus, Praktikos 12; 27–28", "Evágrio Pôntico, Praktikos 12; 27-28"),
        t("Regla de san Benito, cap. 48", "Rule of St Benedict, ch. 48", "Regra de São Bento, cap. 48")
    )
)
