package com.example.ui.screens

import com.example.data.models.AppLanguage

/** Lot 44: literal label variants and reviewed, distinct daily bodies. */
private data class VariantCycle(val start: Int, val labels: List<String>, val bodySha256s: Set<String>)

private val reviewedVariantCycles = mapOf(
    "novena-a-san-isidro-labrador|es" to VariantCycle(14, listOf("Padre Nuestro", "Dios te salve, María", "Gloria al Padre"), setOf(
            "6fa81058bab7af3905aa021c6200db103779f5b7d8e63d31c147e54088164837"
    )),
    "novena-a-san-joaquin-y-santa-ana|en" to VariantCycle(13, listOf("Our Father", "Hail Mary", "Glory be"), setOf(
            "be1c2110b65ce5a32bc0a1c63bd0e6a1eac66c86d37dd7a7def6378cdc1a931f"
    )),
    "novena-a-san-luis-rey-de-francia|es" to VariantCycle(70, listOf("Padre nuestro.", "Ave María.", "Gloria al Padre."), setOf(
            "37d0b9613eec68f732ef96ca8c6db89f90dd1f6e8841dfaab75446ff675a02c8"
    )),
    "novena-a-san-pedro-y-san-pablo|en" to VariantCycle(6, listOf("Our Father", "Hail Mary", "Glory be"), setOf(
            "7bb22b082e45b1504d676e6af929840cf55973ecc0ed5ae81fd3111b1a779059"
    )),
    "novena-a-santa-ana|en" to VariantCycle(7, listOf("Our Father", "Hail Mary", "Glory be to the Father"), setOf(
            "7483190c99670e44acbd86f373e2b682c661b3b2daf09397ad91755ac0451126",
            "1c076ac31094310159e2ab29d74fe60ff09ce634449526e7eea24927a1173843",
            "3279bbb042a4c2d33328d9e0c9f59c406abe6c0351aeadea68284e0c32066732",
            "ba1ad6c466c3ba15e03206f11958e20b7412ec9721050f43671d029ffe4a9577",
            "5166d2e13e96844392b7863f3407c66dc27a740c41210338a32227c918b37442",
            "36a6c6aa4df0af190df5062c030c1a239550bbd458c44e3ffda84c57d1f5ea30",
            "71aef698dea006c8a18fd5fed2f59cc96fdb9d8421e461394ff8eecacdd68a61",
            "aac348641e9620cd408d10fdca4248e50ca30fbecffb5e58770859896b53834c",
            "d14dae1856e0137990fc4299bbbee7bdbdf96e883333c62c2b6d2d9ff9a40225"
    )),
    "novena-a-santa-ana|pt" to VariantCycle(7, listOf("Pai-Nosso", "Ave-Maria", "Glória ao Pai"), setOf(
            "47cf7edb8bfe7962bdcdfee0215d137f27c205a9a55bd10112dd9d573629c599",
            "193187f277025f23b802ccd524c667b6c8e7f425b6f7e20b0d34c8995193ae78",
            "4c28a312447d36fd337f9ce66372074c9acb0b3ad00db3fea8476d173a02cce8",
            "a6c91e331a70944f9c1d67916a39590d763525024ded9d870f7d7601b0056e9c",
            "9352ee8be6754a6eb818911156335514c4ad18ed896ad2d75079b43f168761d1",
            "aa6ffcef8ef4b0c1333c8c4c350ae650b23506beba71921dd38fff8fa6b600d8",
            "c64c78ec95ba961f14ff44c8d98bf7fc00e3cb72ff1985607c68c293f43c85d1",
            "871383e049d058d4968d30528f8ff5b7d8da9d9b93698dc4ef145112544934a3",
            "af8fbc5d0124483477b6d724c64f3f48985bd0df07eccf7e0218ee55731dad69"
    )),
    "novena-a-santa-lucia|pt" to VariantCycle(8, listOf("Pai-Nosso", "Ave-Maria", "Glória ao Pai"), setOf(
            "84923b4f6d3643a0721fc3592892a20ae3c722de37bbb019d2540724ab1b5900"
    )),
    "novena-de-los-santos-reyes-magos|en" to VariantCycle(22, listOf("Our Father", "Hail Mary", "Glory be"), setOf(
            "2c12c9ea4aec0f040e35c85e233c3e2759989507ef83a1083683b5d9b8e6c0f6"
    )),
)

internal fun hasReviewedVariantCycle(id: String, language: AppLanguage): Boolean =
    "$id|${language.code}" in reviewedVariantCycles

internal fun reviewedVariantCycleStart(id: String, language: AppLanguage, paragraphs: List<String>): Int? {
    val rule = reviewedVariantCycles["$id|${language.code}"] ?: return null
    if (!hasExactUniqueCycleLabels(rule.start, rule.labels, paragraphs)) return null
    return rule.start.takeIf { reviewedBodyFingerprint(paragraphs) in rule.bodySha256s }
}
