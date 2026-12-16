package com.example.ui.screens

import com.example.data.models.AppLanguage

/** Lot 44: literal label variants and reviewed, distinct daily bodies. */
private data class VariantCycle(val start: Int, val labels: List<String>, val bodySha256s: Set<String>)

private val reviewedVariantCycles = mapOf(
    "novena-a-san-pedro-calungsod|pt" to VariantCycle(-7, listOf("Pai-Nosso.", "Ave-Maria.", "Glória ao Pai."), setOf("1dc47f865bb85b4b86d3f921f841f4f9bd10d6ac229e2aadf6fd2974f544d3a2", "3fbfa26f0c41099196a846b19ff5f371d368026f2092f59f01311bc8e7100fc1", "5229460bd83f3ecd2c70221901a262368a50bb21fe48a8d36df9c6cd6b0f4523", "b185d3573ea311341cc320e694e138d274701d83a163ab2abda78384583fbba7", "bc5bd83ab494c59209bcf86652b83bb68c2d8bfe39a0092d3934b4a45bb3b85f", "bdf1664446cb2f1abd9acb577274aad84ec4110c873a13c1e93f6c16617ff8a3", "d6458f4f81b7378f536a1b6f1f073a8b0236c3d524f0132cbdbf88050ee7aadd", "e2d20f6054937e04d1d6b51fd701d5866b4f1b4da9e6c6c44febd9bd140b4193", "e34c96d653570ab59e6402f473bbf6878f21b3b79e02e9ceb84ca6c6c725a76b")),
    "novena-a-san-pedro-calungsod|en" to VariantCycle(-7, listOf("Our Father", "Hail Mary", "Glory Be"), setOf("07bbf35ab588e9a96b05a529c012caca75e175ff7a426ba344c0e5090f6d9416", "1fbb96f116cb829fd581e74b5fb364a3a4623adb8e5927750fb7b3212ddb6a58", "46cc20f1edae796042eda7685ecd4e51534afc99af028a30b8ff4bfd23d9a173", "52294e39792ec18ad0fbdc040b0b4447b338b6b19b7b5935819112165e981ed7", "6ebca6751d855fe3544bd151d61f2d55ce162f5088280ec2cd3981b328b8dec5", "7b3f52380f2489306bb834483e9f610550d446b36a0a8cebcdba8adec6cbe6ad", "b875ab518f6d618883b82589d8b9b4de52a883c4715ee917b731f503b5f8db1f", "d085665b49c8b8965000f0079086b6c5720d5cfb7479f0e09c213277442967d8", "ecd86881c5b0af1bbbc047103a7fbec5d4a4ae6280dd8ae5cdfa88a07921a7ea")),
    "novena-a-san-pedro-calungsod|es" to VariantCycle(-7, listOf("Padre nuestro.", "Dios te salve, María.", "Gloria al Padre."), setOf("29f69a894b9fc31e68ded74350dd052858c6518408c83bcb0b370ba1c6aa2eca", "58f0321fa136938bf06be6cf95c074117c8aee276109277e8e62651c218f6f05", "65294725ead9d34829f70c86af8ff6b5bcff53e8476ea3d29e043deec07c0884", "665721329b8a903a9e267f29f1374d1b446d2d77c0600bb5444ac2083b486dc3", "7d4f8b7c5bf402bb7f8607d166a4609daf937da5a413bf4f2007d77fc557fbd9", "951f90e44898c4b0668fd4e1e807d064f45083958994c10331e752e840adb4c3", "b3223494b2406ee96f6a8cbedeca1b54c7037526d3db3b9ee2daf277e9c55e0f", "b9aad85aa6d53463647b27ffac7818a0d01e8c036744c3e22b374f2b7f295c9b", "d8b5a6189d170717d8a97c4a3396bed5b683b6d49f625f60c59b0951ebaf18a6")),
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
    val start = if (rule.start < 0) paragraphs.size + rule.start else rule.start
    if (start < 0 || !hasExactUniqueCycleLabels(start, rule.labels, paragraphs)) return null
    return start.takeIf { reviewedBodyFingerprint(paragraphs) in rule.bodySha256s }
}
