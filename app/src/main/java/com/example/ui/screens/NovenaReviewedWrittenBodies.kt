package com.example.ui.screens

import com.example.data.models.AppLanguage

// Reviewed editions with fully written prayers: no additional narration is generated.
private val reviewedWrittenBodies = mapOf(
    "novena-a-padre-pio|es" to setOf(
        "960fa0e86afe7ea481182562bd904809befad56ea167a351d197c9635b642ad9",
    ),
    "novena-a-padre-pio|en" to setOf(
        "85f6eab29d21d7d0274e13657c46f0a3917620e2352d8d1ec32d34b9244beec7",
    ),
    "novena-a-padre-pio|pt" to setOf(
        "741bcf93471eeac75dbe4fa086638b2224f25ae25661e0b9e5ba2351473a03b3",
    ),
    "novena-a-san-peregrino|es" to setOf(
        "fec31abf89bbf5987f7199f83fccf4640132a98bdc8d5b8f03ab4b7044316ce6",
        "a4eceabb5ac454352a1bdbefca61bd4119fbac5b06aa1bc87b93a68b7146c013",
        "4e5ff6157a35d06343c5206d163282f9a71844a2aed9a3704ef89a39e2f297f0",
        "96677b6a9a32f2136a7a4100cea11fe14bb54b7e1df7288657420c097645cdd1",
        "020fa3c4a20e82c00658b8087d818788b41762f91e6f9468154b443a8ae9fbef",
        "1de66cea8182f32483ed766b182764b2bf0201c5b6ebd622b62cde9858023e5f",
        "355770dbc1ba1f41c15a5b49ac7bd08909bfd161b2a03a43641f170c5120e7c0",
        "bac009ef44a040708ee53a484138fd79164aec460305b5e1c85ad94fdc5cd7c8",
        "6777844d1e459b6545ec32e2dd7dfc0d03e109dcb42047431f144b58caff0f6e",
    ),
    "novena-a-san-peregrino|en" to setOf(
        "49e5c20988d7c1753d0bbdcac5768ab80ee11d8d3883e228423879f37b31bcf0",
        "f964f43d7988abac4115fdbdb866637ec66e6049ce9135adc49389356eceb53a",
        "b44902cf8f6060dd2e407c26e99eab7d8a29e6ad3da914cd859e3fbc2a9be83a",
        "62e2eea614628ae14013a65e74df2c8d68aa193ec32200bf5f649f8289c4162b",
        "2fcc73656b91119ef8cf226251c70b8de8250de25990a5c9e319a444d50f2e5b",
        "7824b5d3b2048ab3c514cdf72d3b149382417e71be75884f22274de12d1ec594",
        "9b32b6e24ab51f6e1be9d24ceae25d7c9b7170dd5edb3131b4d0793150e63901",
        "093716cdbf1ed9bf96186105e657a1017a603228d895e580009664782d7a3656",
        "c6026bdf532cfcd3f58f3acff7869e37835a4aa791daf561e77a05dc9fd5f0fe",
    ),
    "novena-a-san-peregrino|pt" to setOf(
        "ca49fd66f76067c338fbd91ee36a695c4def00b52b49ab8d493cfa4f40a1ea5c",
        "73f5864bfff0f954c63544d89986505fba4ef2d1d375d08518f214638e3c4a2f",
        "ac73105ebc7c1263d37a923787b979c91c9a92769acd28d9804629c8fcb5dfb1",
        "47ffbf7ced1d8d22347036cb3174c3cd4f5af012ee9da4cff3dbdab7db6c044c",
        "40dd48021306b997da4c367af7615700bc2ff50d4d1cf003b1228ab004f7a715",
        "d9a5fc8a814ebcb9da30cc9e6620c0781df08f3393ab813342fc2b7e88723dd4",
        "13c7afdfbc534ea4d0c94bd7cabb8b8c925e1c377d2aa27442e0aabb26375ebf",
        "37f5f3183351d9e38e908ad896772408f7979368ecb663c4d0b267e05f0a99de",
        "e65757bad8ff45d91cec33a8e275dfabb0cd93468bb942d9770a146620b736b8",
    ),
    "novena-a-sao-benedito|es" to setOf(
        "45126d8cf17cb69b1785be9dcf6acd18522fcf19252969c4d94d514a3b18a87a",
        "6fe6519918c028a9b7fed375633d312197c423fb69fa7b8541a3d072d8f3e334",
        "9093ac28b381fbdfae0fc451c97d229027ba150fc841af1e0a58799e0b7b50c6",
        "f2fec1e147dec73819f68919864e1ea567928ba707e52c84a48653494c67ce30",
        "784e9581effa2244a81b41f1ec5bcfce81fd586a4f03c90f46540c30dedcf21c",
        "af5446afbbef98f6680896446129c74ef2ee7ec908b70653e915213c8ac71e2f",
        "d604169ed73f393cd04f0d77fd29d1bd6bc31f426d027691612374d29e3fb843",
        "453e545ea2e71178b6e56d0db38582f234bb6c74d15f9b5cc87900d573006496",
        "33399610361c2dd6fd6fad9b0892d394faef7261d7a68ed3ff2e92d18c659c32",
    ),
    "novena-a-sao-benedito|en" to setOf(
        "76eac3ddf19110ad1636b9971cebea9d082e3cb620680931d1217ac40128004b",
        "30b0922bfa689d8cea0ce13beb3746a693fde8dc4198cd09201d176db873edff",
        "28cd396674e1f6266f89781149f6e95d0a0ae68112b50b302cb867b87411e408",
        "6d16a57015362474ae88e99fdade42c5913daabbefb8d6c65b528038d08905df",
        "89b9ac99e934774884870bddff3b0f5154a79971bb8f42d18189a5f1f73bfd14",
        "aa1d58ff30d4b476987e29c60f57533ae6709fec41cb61fe4601d30ad1eba195",
        "38c263c43f6dafef383788299b948971ccdc5aaff497ecd1868b9885794601ab",
        "0f52de411474772bc0fb617a4e0ed252d54abef825fd4c39f10cf1ad392d1e6e",
        "70494ed69ccf1fac7e328d0ff0624add1aae4b58d098e705e11a9df95399e600",
    ),
)

internal fun acceptsReviewedWrittenBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =
    reviewedWrittenBodies[id + "|" + language.code]?.contains(reviewedBodyFingerprint(paragraphs)) ?: true
