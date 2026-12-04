package com.example.data.repository

import com.example.data.models.LocalizedText
import java.time.LocalDate

internal data class WorkOfMercy(val title: LocalizedText, val invitation: LocalizedText)

internal object WorksOfMercy {
    private val firstMonday = LocalDate.of(2026, 11, 30).toEpochDay()

    fun forWeek(date: LocalDate): WorkOfMercy {
        val week = Math.floorDiv(date.toEpochDay() - firstMonday, 7L)
        return works[Math.floorMod(week, works.size.toLong()).toInt()]
    }

    // The corporal and spiritual works are described in Catechism §2447.
    // The invitations are applications for daily life.
    private val works = listOf(
        WorkOfMercy(
            LocalizedText("Visitar a los enfermos", "Visit the sick", "Visitar os doentes"),
            LocalizedText("Pregunta a una persona enferma cuándo le vendría bien una llamada o una visita. Escúchala con calma y ofrece una ayuda que puedas cumplir.",
                "Ask someone who is ill when a call or visit would be welcome. Give them time to talk and offer help you can follow through on.",
                "Pergunte a alguém que está doente quando seria bom receber uma ligação ou visita. Escute com calma e ofereça uma ajuda que você possa cumprir.")
        ),
        WorkOfMercy(
            LocalizedText("Dar de comer al hambriento", "Feed the hungry", "Dar de comer a quem tem fome"),
            LocalizedText("Pregunta a la despensa parroquial qué alimentos necesita esta semana. Lleva uno de ellos si puedes, o ayuda a ordenar lo que ya se recibió.",
                "Ask a parish food pantry what it needs this week. Bring one of those items if you can, or offer to sort what has already been donated.",
                "Pergunte à pastoral ou ao banco de alimentos o que está faltando nesta semana. Leve um item, se puder, ou ajude a organizar o que já foi doado.")
        ),
        WorkOfMercy(
            LocalizedText("Consolar al triste", "Comfort the sorrowful", "Consolar quem está triste"),
            LocalizedText("Escribe a alguien que atraviesa una pérdida. Ofrécele tiempo para escuchar, sin prisa por encontrar las palabras perfectas.",
                "Reach out to someone experiencing loss. Offer time to listen and give yourself permission to leave room for silence.",
                "Procure alguém que esteja passando por uma perda. Ofereça tempo para escutar e deixe espaço para o silêncio.")
        ),
        WorkOfMercy(
            LocalizedText("Dar de beber al sediento", "Give drink to the thirsty", "Dar de beber a quem tem sede"),
            LocalizedText("Ofrece agua a alguien que la necesite, o pregunta a una organización local cómo apoyar su servicio de agua potable.",
                "Offer water to someone who needs it, or ask a local organization how you can support its work providing safe drinking water.",
                "Ofereça água a alguém que precise ou pergunte a uma organização local como apoiar o acesso à água potável.")
        ),
        WorkOfMercy(
            LocalizedText("Enseñar al que no sabe", "Teach those who need instruction", "Ensinar quem precisa aprender"),
            LocalizedText("Ofrece enseñar algo que domines a quien te haya pedido ayuda. Deja que la otra persona marque el ritmo.",
                "Offer to teach a skill you know to someone who has asked for help. Let them set the pace.",
                "Ofereça-se para ensinar algo que você conhece a quem pediu ajuda. Deixe a pessoa definir o ritmo.")
        ),
        WorkOfMercy(
            LocalizedText("Vestir al desnudo", "Clothe the naked", "Vestir quem precisa de roupa"),
            LocalizedText("Separa una prenda limpia y en buen estado. Pregunta antes si es de la talla o del tipo que necesita quien la recibirá.",
                "Set aside a clean item of clothing in good condition. Ask first what sizes or kinds of clothing the recipient needs.",
                "Separe uma peça limpa e em bom estado. Pergunte antes quais tipos e tamanhos de roupa são necessários.")
        ),
        WorkOfMercy(
            LocalizedText("Dar buen consejo", "Counsel the doubtful", "Dar bom conselho"),
            LocalizedText("Si alguien te pide orientación, empieza por escuchar y aclarar qué decisión enfrenta. Ayúdale a encontrar a una persona de confianza si el asunto te supera.",
                "If someone asks for advice, listen first and clarify the decision they are facing. Help them find a trusted person if the matter is beyond your experience.",
                "Se alguém pedir orientação, escute primeiro e procure entender a decisão em questão. Ajude a encontrar alguém de confiança se o assunto estiver além da sua experiência.")
        ),
        WorkOfMercy(
            LocalizedText("Dar posada al peregrino", "Shelter the homeless", "Acolher quem precisa de abrigo"),
            LocalizedText("Pregunta a un albergue de tu zona qué ayuda concreta necesita. Un turno de servicio o un artículo solicitado puede ser un buen comienzo.",
                "Ask a local shelter what practical help it needs. A volunteer shift or a requested item can be a good place to start.",
                "Pergunte a um abrigo da sua região de que ajuda precisa. Um turno de voluntariado ou um item solicitado pode ser um bom começo.")
        ),
        WorkOfMercy(
            LocalizedText("Corregir con caridad", "Correct with charity", "Corrigir com caridade"),
            LocalizedText("Si necesitas hablar de un daño concreto, busca un momento en privado. Describe lo ocurrido con respeto, escucha y ofrece ayuda para repararlo.",
                "If you need to speak about a specific harm, choose a private moment. Describe what happened respectfully, listen and offer to help put it right.",
                "Se precisar falar de um dano concreto, procure um momento em particular. Descreva o que aconteceu com respeito, escute e ofereça ajuda para reparar o dano.")
        ),
        WorkOfMercy(
            LocalizedText("Visitar a los presos", "Visit prisoners", "Visitar os presos"),
            LocalizedText("Pregunta a la pastoral penitenciaria cómo colaborar. Puede haber formas de apoyar a personas presas o a sus familias mediante canales autorizados.",
                "Ask prison ministry how you can help. There may be approved ways to support people in prison or their families.",
                "Pergunte à Pastoral Carcerária como colaborar. Pode haver formas autorizadas de apoiar pessoas presas ou suas famílias.")
        ),
        WorkOfMercy(
            LocalizedText("Perdonar las ofensas", "Forgive offenses", "Perdoar as ofensas"),
            LocalizedText("Pon ante Dios una ofensa que todavía te pesa. Considera un paso posible hacia el perdón, sin abandonar límites necesarios para estar a salvo.",
                "Bring before God an offense that still weighs on you. Consider one possible step toward forgiveness while keeping any boundaries you need to be safe.",
                "Apresente a Deus uma ofensa que ainda pesa. Pense em um passo possível em direção ao perdão, preservando os limites necessários para estar em segurança.")
        ),
        WorkOfMercy(
            LocalizedText("Enterrar a los muertos", "Bury the dead", "Sepultar os mortos"),
            LocalizedText("Acompaña a una familia en un funeral si te es posible. También puedes ofrecer una ayuda concreta para que la familia pueda despedirse con tiempo.",
                "Attend a funeral in support of a family if you can. You can also offer practical help so the family has time to say goodbye.",
                "Acompanhe uma família em um funeral, se puder. Você também pode oferecer ajuda concreta para que a família tenha tempo de se despedir.")
        ),
        WorkOfMercy(
            LocalizedText("Soportar con paciencia", "Bear wrongs patiently", "Suportar com paciência"),
            LocalizedText("Ante una contrariedad cotidiana, haz una pausa antes de responder. Distingue lo que puedes pasar por alto de lo que necesita una conversación serena.",
                "When a small frustration comes up, pause before answering. Consider what you can let go and what needs a calm conversation.",
                "Diante de uma contrariedade do dia a dia, faça uma pausa antes de responder. Distinga o que pode deixar passar do que pede uma conversa tranquila.")
        ),
        WorkOfMercy(
            LocalizedText("Rezar por vivos y difuntos", "Pray for the living and the dead", "Rezar pelos vivos e falecidos"),
            LocalizedText("Recuerda por su nombre a una persona viva y a alguien que haya fallecido. Encomiéndalos a Dios en tu oración de hoy.",
                "Remember by name someone who is living and someone who has died. Bring both before God in your prayer today.",
                "Lembre pelo nome uma pessoa viva e alguém que faleceu. Confie as duas pessoas a Deus na sua oração de hoje.")
        )
    )
}
