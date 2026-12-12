package com.example.ui.screens

import com.example.data.models.AppLanguage

// Exact, individually reviewed local rubrics. Written formulas retain their original audio.
internal data class ResidualBlock(val at: Int, val steps: String, val written: List<Int>)
internal data class ResidualRitual(val hashes: Set<String>, val blocks: List<ResidualBlock>)

private val residualRituals = mapOf(
    "novena-a-la-natividad-de-la-virgen-maria|es" to ResidualRitual(setOf("1bd6686dc49c0f38d4cecad5fd933e58d73986b533e69a345de57cd02940cfe5", "4b4761d143a7624e0ad9ea5ec059ff181653ed87764482e479ac8fa566ad22b5", "4c4e05cf4a0d33f1c18fa28dc53f835a555305ab906c89cafe2aadd6f961d609", "4ea385ee4b48819fa14e3d0bb637258d9cff8c1d6ba5dce9034b97395122b7cc", "719586b9937764c816a438da291a81b738dc27793407de2d5c11b5db969af2ec", "a73d9b9b79f2d7850089596473e4a251693681bd0d5c8a2ddc6b5157202c28ad", "b0eb7562fd1c793e4038bdf1b436948f1c35ed6861d8dc4cf9cb5707b10cbb89", "e8101c66d224937b436ee7101fdd57052dc162f934bf0c01da7dcd63696496bd", "e81903af38e38ce371671f1fe34bbcebbfbf5d36a3e5e3648d8737eb3ec729bc"), listOf(ResidualBlock(9, "H", listOf()))),
    "novena-a-la-natividad-de-la-virgen-maria|en" to ResidualRitual(setOf("3ce7877e9c7ec38b684f7ac8beb7743461806a658c7b1932eb88294419827305", "47548d67f0728ccfdd1c922167b3310c54711df211c8ee0330e27a106d226cdd", "4d8b651be26253efba95ede68bbe4c25553f5d94cdf2eb8c1b34e6c08f5da1f1", "8b8979c33aa89f24733860053b8341c6b1200af20a3ef02c326575de99764ca1", "8f1318e6ef2029379baed8add40e9cf6d0fc95c29df0e1a49d1384a68cbfd17a", "981908e66b77909326a969ae2c18118473ffedda926cd9af1a881b489e2d122a", "98468f9883c3b5e93c1fa211f9a3995d93bc8988f9de04283be3c93f2c183b60", "af430924a94af13df86697b4285f92665c568e8608708f61ef22a7c836fca4a7", "cbbf756850c309290659f0489334833aef3b6055b8df7678c7621b188be973c0"), listOf(ResidualBlock(9, "H", listOf()))),
    "novena-a-la-natividad-de-la-virgen-maria|pt" to ResidualRitual(setOf("05a4bdb345cf9e09d5c868e8cd6d15dc6f09cda2994e6aa4b279962ff5e0a8df", "1a51cf935d92c434c13f75f242672fe23dc1b5c7591eaefb1b217ea2bb63ff39", "2d3a66642786a6e370f96d41b8779992aa8db158911f7303701df8e7aae282dd", "2eb9cd5a90dabd50fcc3eb43944fb1e6732cd09341afa2a58c704929a1c0d8e9", "35d9f2faf94f0d837575936e92de38fa1361037e288397509d60f3b2f8da92f5", "35fe6e6faca05fffe4cb56be71bb5cadc43a7e295ab5b00573559965f4c5d70b", "77d15ffddb7cd3277a976fbd8050deda7f2108052100d5aeaa9eb363df1c1e80", "c14e38eb20cf32a1f95d7f4555179b1e92194f64966b1fa9e26407d7f0e80cad", "d36b5d5871eefeafed6d0d1fe619fdc13594e143ec7d163fb130de55a42eb2ae"), listOf(ResidualBlock(9, "H", listOf()))),
    "novena-al-beato-miguel-pro|es" to ResidualRitual(setOf("d4930414e85b1daa38ea468cc0865b8651215831a4fade60851bc9e0bcb73e30"), listOf(ResidualBlock(6, "G", listOf()), ResidualBlock(9, "F", listOf()), ResidualBlock(11, "H", listOf()))),
    "novena-al-beato-miguel-pro|pt" to ResidualRitual(setOf("d62ef9c6fea2b87d42c1b649c225b511351a44446d1ccadcad59f427da50b57e"), listOf(ResidualBlock(6, "G", listOf()), ResidualBlock(9, "F", listOf()), ResidualBlock(11, "H", listOf()))),
    "novena-a-santa-rita|es" to ResidualRitual(setOf("d3e219c4fcae7f1c506a20cce8373bf9b54a413dac5250f902b60080c7347965"), listOf(ResidualBlock(7, "FHG", listOf(8, 9, 10)), ResidualBlock(11, "FHG", listOf(12, 13, 14)), ResidualBlock(15, "FHG", listOf(16, 17, 18)), ResidualBlock(19, "FHG", listOf(20, 21, 22)))),
    "novena-de-las-tres-avemarias|es" to ResidualRitual(setOf("2c497488388df91ef2ff4ef2f817d9994e74a0038b81bfacee86e246f7cfdbf8"), listOf(ResidualBlock(5, "H", listOf(13)), ResidualBlock(16, "H", listOf(24)), ResidualBlock(28, "H", listOf(36)))),
    "novena-de-las-tres-avemarias|en" to ResidualRitual(setOf("263c5876f1d5b5959a45c4ce4da257f34dccfc0442b0e02d553089b04a8e8487"), listOf(ResidualBlock(5, "H", listOf(8)), ResidualBlock(11, "H", listOf(14)), ResidualBlock(18, "H", listOf(21)))),
    "novena-de-las-tres-avemarias|pt" to ResidualRitual(setOf("3f099094620a70cf17948e1eb1d1b81f6b5d3ba4b945a311155b2ee5502299bc"), listOf(ResidualBlock(5, "H", listOf(12)), ResidualBlock(15, "H", listOf(22)), ResidualBlock(26, "H", listOf(33)))),
)

internal fun hasReviewedResidualRitual(id: String, language: AppLanguage): Boolean =
    residualRituals.containsKey(id + "|" + language.code)

internal fun reviewedResidualRitual(id: String, language: AppLanguage, paragraphs: List<String>): ResidualRitual? =
    residualRituals[id + "|" + language.code]?.takeIf { reviewedBodyFingerprint(paragraphs) in it.hashes }
