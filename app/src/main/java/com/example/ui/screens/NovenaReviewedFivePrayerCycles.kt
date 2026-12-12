package com.example.ui.screens

import com.example.data.models.AppLanguage

// Generated from the 81 reviewed days by GenerateFivePrayerCycles.ps1.
private data class FivePrayerRule(val start: Int, val labels: List<String>, val hashes: Set<String>)

private val fivePrayerRules = mapOf(
    "novena-a-san-maximiliano-kolbe|es" to FivePrayerRule(9, listOf("Padre nuestro.", "Dios te salve, María. (3 veces)", "Gloria al Padre."), setOf("3945d04e71beb89060614f3e571bf32a975d818fcbe79cd6179df3a7784e677b")),
    "novena-a-san-maximiliano-kolbe|en" to FivePrayerRule(9, listOf("Our Father", "Hail Mary x3", "Glory Be"), setOf("af31b8b53ec6c6981d9b9469fc6088f3378c2bd39824e5e54da659c50f1645ba")),
    "novena-a-san-maximiliano-kolbe|pt" to FivePrayerRule(9, listOf("Pai-Nosso.", "Ave-Maria (3 vezes).", "Glória ao Pai."), setOf("51c36fb0cb8c50883217d2b7f39dc0f7761d09043ccd98b00fe173a035eeeb30")),
    "novena-a-santa-juana-de-arco|es" to FivePrayerRule(8, listOf("Padre nuestro.", "Dios te salve, María. (3 veces)", "Gloria al Padre."), setOf("afd520742792fcaf6ae63b04a9b50e3f95b8a01a3d7d664e1ce145d3efc18b0c")),
    "novena-a-santa-juana-de-arco|en" to FivePrayerRule(8, listOf("Our Father", "Hail Mary x3", "Glory be"), setOf("da591d64f540897fa737daecf0337f76ad0e434b2aec001ea9e1ac5ebf1d85ac")),
    "novena-a-santa-juana-de-arco|pt" to FivePrayerRule(8, listOf("Pai-Nosso.", "Ave-Maria. (3 vezes)", "Glória ao Pai."), setOf("48f439aac1d2373e3b5cc3ee23d521f4957f64bc1c8f6f47be3051397066321d")),
    "novena-por-el-respeto-a-la-vida|es" to FivePrayerRule(7, listOf("Padre nuestro.", "Dios te salve, María. (3 veces)", "Gloria al Padre."), setOf("cc624703600606b8b8f57edd95b9fc382e179a8c563dab346be61bd3f2b06911")),
    "novena-por-el-respeto-a-la-vida|en" to FivePrayerRule(7, listOf("Our Father", "3 Hail Marys", "Glory Be"), setOf("7f5b7dd2e2063e9e37b7eefb1a995f82189266e257f53e00e58edac7f130e907")),
    "novena-por-el-respeto-a-la-vida|pt" to FivePrayerRule(7, listOf("Pai-Nosso.", "Ave-Maria. (3 vezes)", "Glória ao Pai."), setOf("41139ff7417fc755456c976fdfa89b9ad926d4230ca77256f44d1fed3390759e")),
)

internal fun hasReviewedFivePrayerCycle(id: String): Boolean =
    fivePrayerRules.keys.any { it.substringBefore("|") == id }

internal fun reviewedFivePrayerCycleStart(id: String, language: AppLanguage, paragraphs: List<String>): Int? {
    val rule = fivePrayerRules[id + "|" + language.code] ?: return null
    if (reviewedBodyFingerprint(paragraphs) !in rule.hashes) return null
    return rule.start.takeIf { paragraphs.drop(it).take(3) == rule.labels }
}
