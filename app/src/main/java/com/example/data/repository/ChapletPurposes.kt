package com.example.data.repository

import com.example.data.models.LocalizedText

// ---------------------------------------------------------------------------
// What a chaplet is prayed for. Each entry rests on the chaplet's own file:
// its prayers, its summary or its «when» ask for exactly that. Nothing is
// inferred from the saint alone, so a chaplet whose text names no purpose is
// listed only under whom it is addressed to.
// ---------------------------------------------------------------------------

enum class ChapletPurpose(val key: String, val title: LocalizedText, val summary: LocalizedText, val chapletIds: List<String>, val includesDivineMercy: Boolean = false) {
    /** Psalm 91; the archangels' choirs; «líbranos de todos los peligros». */
    PROTECTION(
        "protection",
        LocalizedText("Protección", "Protection", "Proteção"),
        LocalizedText("En el peligro, el miedo o una gran tribulación.", "In danger, fear or great tribulation.", "No perigo, no medo ou numa grande tribulação."),
        listOf("confianza-tribulaciones", "corona-san-miguel-raccolta", "perpetuo-socorro-rosario", "estrella-mar-coronilla", "san-patricio-coronilla")
    ),
    /** «Ángel de la salud»; for the sick with Lourdes; relief from emotional distress; fears, addictions and wounds. */
    HEALING(
        "healing",
        LocalizedText("Salud y sanación", "Health and healing", "Saúde e cura"),
        LocalizedText("Por los enfermos y por las heridas del cuerpo y del alma.", "For the sick and for the wounds of body and soul.", "Pelos doentes e pelas feridas do corpo e da alma."),
        listOf("san-rafael-coronilla", "lourdes-rosario", "santa-dimpna-coronilla", "coronilla-liberacion")
    ),
    /** «Bendice nuestras familias»; children and parents; «los de mi propia casa». */
    FAMILY(
        "family",
        LocalizedText("Familia y hogar", "Family and home", "Família e lar"),
        LocalizedText("Por los tuyos, el hogar y el trabajo.", "For your loved ones, home and work.", "Pelos seus, pelo lar e pelo trabalho."),
        listOf("coronilla-san-jose-hozana", "santa-rita-coronilla", "santa-gertrudis-coronilla")
    ),
    /** The chaplets whose own words ask for a grace, a favour or a desperate cause. */
    FAVOUR(
        "favour",
        LocalizedText("Causas difíciles", "Difficult causes", "Causas difíceis"),
        LocalizedText("Para pedir una gracia concreta, aunque parezca imposible.", "To ask for a specific grace, even when it seems impossible.", "Para pedir uma graça concreta, mesmo que pareça impossível."),
        listOf(
            "san-judas-coronilla", "santa-rita-coronilla", "santa-ana-coronilla", "padre-pio-coronilla", "santo-nombre-coronilla",
            "santa-filomena-coronilla", "dos-corazones-coronilla", "estrella-mar-coronilla",
            "san-charbel", "teresita-24-glorias", "coronilla-lagrimas"
        )
    ),
    CONVERSION(
        "conversion",
        LocalizedText("Conversión", "Conversion", "Conversão"),
        LocalizedText("Por los pecadores y por quienes se alejaron de Dios.", "For sinners and for those who have drifted from God.", "Pelos pecadores e por quem se afastou de Deus."),
        listOf("conversion-coronilla", "santa-gertrudis-coronilla", "fe-coronilla", "coronilla-liberacion"),
        includesDivineMercy = true
    ),
    /** Forgiveness asked, or reparation offered, in the chaplet's own prayers. */
    REPARATION(
        "reparation",
        LocalizedText("Perdón y reparación", "Forgiveness and reparation", "Perdão e reparação"),
        LocalizedText("Para pedir misericordia y reparar las ofensas.", "To ask for mercy and make reparation for offences.", "Para pedir misericórdia e reparar as ofensas."),
        listOf(
            "misericordia-perdon", "pasiones-cristo-rosario", "llagas-cristo-coronilla", "desagravio-maria", "santisima-trinidad-coronilla",
            "dos-corazones-coronilla", "sagrado-corazon-jesus"
        ),
        includesDivineMercy = true
    ),
    /** The two Eucharistic chaplets and the one that professes faith in the Eucharist. */
    EUCHARIST(
        "eucharist",
        LocalizedText("Adoración", "Adoration", "Adoração"),
        LocalizedText("Ante el Santísimo o cuando no puedes comulgar.", "Before the Blessed Sacrament or when you cannot receive Communion.", "Diante do Santíssimo ou quando não pode comungar."),
        listOf("sagrada-eucaristia-33", "santisimo-meditar-adorar", "madre-eucaristia-coronilla")
    ),
    FAITH(
        "faith",
        LocalizedText("Fe y unidad", "Faith and unity", "Fé e unidade"),
        LocalizedText("Para fortalecer la fe y por la unidad y la paz.", "To strengthen faith, and for unity and peace.", "Para fortalecer a fé e pela unidade e pela paz."),
        listOf("san-patricio-coronilla", "fe-coronilla", "unidad-coronilla", "guadalupe-coronilla")
    ),
    DEPARTED(
        "departed",
        LocalizedText("Difuntos", "The departed", "Defuntos"),
        LocalizedText("Por un ser querido que murió y por las almas del Purgatorio.", "For a loved one who has died and for the souls in Purgatory.", "Por um ente querido que morreu e pelas almas do Purgatório."),
        listOf("coronilla-difuntos-45", "rosario-difuntos-hozana", "almas-purgatorio-coronilla", "santa-gertrudis-coronilla")
    );

    companion object {
        fun parse(key: String?): ChapletPurpose? = entries.firstOrNull { it.key == key }
        /** What [chapletId] is prayed for, in the order of the tiles. */
        fun of(chapletId: String): List<ChapletPurpose> = entries.filter { chapletId in it.chapletIds }
    }
}

/** The chaplets for [purpose], in the order of its list; an id whose file did not load is left out. */
fun ChapletCatalog.forPurpose(purpose: ChapletPurpose): List<Chaplet> = purpose.chapletIds.mapNotNull { get(it) }
