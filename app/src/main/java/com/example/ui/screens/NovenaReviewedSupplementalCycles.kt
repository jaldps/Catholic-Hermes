package com.example.ui.screens

import com.example.data.models.AppLanguage

/** Lot 42: exact cycles in IDs with other previously implemented rules. */
internal data class SupplementalCycle(val rule: ReviewedClosingCycle, val invocationParagraph: Int)

private val supplementalCycles = mapOf(
    "novena-a-san-alberto-magno|en" to SupplementalCycle(ReviewedClosingCycle(10, "18bb7c22e9543c7e27e99addc5ec116a1ad1b74d718c390e81d1429619487a30"), -1),
    "novena-a-san-antonio-maria-claret|en" to SupplementalCycle(ReviewedClosingCycle(9, "cade9e29ed55c403351b14e38234fc2c760fe88347d3d7025372e45d2e2b37ac"), -1),
    "novena-a-san-felipe-neri|es" to SupplementalCycle(ReviewedClosingCycle(7, "07338a6c9bae5d307884e316d300fbaa933f90a54e49c7c117132723bc487453"), 10),
    "novena-a-san-felipe-neri|en" to SupplementalCycle(ReviewedClosingCycle(7, "0bcca0702dbeda63c15d051667088e37b72dfe0c8cd32757f0e401242db56a99"), 10),
    "novena-a-san-felipe-neri|pt" to SupplementalCycle(ReviewedClosingCycle(7, "c85c96005333c6829824bb7cab35e0d2dd9476c7ccc258f9f3b5e326ec99a684"), 10),
    "novena-a-san-juan-de-dios|es" to SupplementalCycle(ReviewedClosingCycle(17, "93a10fa904f7eee2f8a5b07eada513596ee6ccb8afb5f1121c2a674563017e78"), 16),
    "novena-a-san-juan-de-dios|en" to SupplementalCycle(ReviewedClosingCycle(17, "87834a9969ab7437d0889a1c71da26d9d5d8e80ebf46003c55d2a34c98933967"), 16),
    "novena-a-san-juan-de-dios|pt" to SupplementalCycle(ReviewedClosingCycle(17, "f319320fa68702e85ff5c42af40d837921d4eb965e6269d5de2239857f210bc7"), 16),
    "novena-a-san-judas-tadeo|en" to SupplementalCycle(ReviewedClosingCycle(14, "df89204efd9d2018ebff692028fad5abd0da6fb31648c3211ffb6e6a6ad85979"), -1),
    "novena-a-san-luis-maria-de-montfort|es" to SupplementalCycle(ReviewedClosingCycle(5, "f6ca12b980389b4621361da787adffb60faf3b8dc4d0a305294a68f9b18055ae"), 8),
    "novena-a-san-luis-maria-de-montfort|en" to SupplementalCycle(ReviewedClosingCycle(5, "28b9835b19f4527cef3e3a673eee928901ffd00386c3ab44d094c7927379f2f8"), 8),
    "novena-a-san-luis-maria-de-montfort|pt" to SupplementalCycle(ReviewedClosingCycle(5, "78e8d423c41cf1730b7ba7fb762aff335488051f3e24f27b50b5e9414405a5fa"), 8),
    "novena-a-santa-elena|es" to SupplementalCycle(ReviewedClosingCycle(11, "f5ab286859e8869b5b15c5d3cd6acf930a6f41e16832995a3d3817b0dc00d216"), -1),
    "novena-a-santa-elena|pt" to SupplementalCycle(ReviewedClosingCycle(11, "e644dd2a5f1e06220adf25ec2b36973539fead37ebaeb0e817d0a0f23f09a4f2"), -1),
)

internal fun reviewedSupplementalCycle(id: String, language: AppLanguage, paragraphs: List<String>): SupplementalCycle? {
    val cycle = supplementalCycles["$id|${language.code}"] ?: return null
    return cycle.takeIf { validatedClosingCycleStart(it.rule, language, paragraphs) != null }
}
