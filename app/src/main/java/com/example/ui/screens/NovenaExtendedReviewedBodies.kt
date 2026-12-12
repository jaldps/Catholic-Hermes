package com.example.ui.screens

import com.example.data.models.AppLanguage

// Generated from individually reviewed local bodies; special durations are not nine-day novenas.
private val extendedReviewedBodies = mapOf(
    "novena-a-nuestra-senora-del-perpetuo-socorro|es" to setOf("a78bf4de828c835feaac81bfa0c55f3fe07d60231ca21ca85b835e2167c634d8"),
    "novena-a-santa-brigida-de-suecia|es" to setOf("c3e82809ab14dc88bba8bf1e7581bad251dbc024794898d4d3d0e4d6807ef64f"),
    "novena-de-la-cuaresma-de-san-miguel|es" to setOf("1785c3ebda25b985d2c9487658c4374e9e25b0ad7cd205fc2893356c9525dca8"),
    "novena-de-navidad-de-san-andres|es" to setOf("6cb3d067a00353510bf4bef701984254893020fc934cfdc460e8188a0102bd47"),
    "novena-del-rosario-de-54-dias|es" to setOf("1c62727fc6142282ba4694d09d56d6bcc3d266e562f00218778a1bff763c4fa5", "28af2f019d64e7cedd67fc9337277195926d65a914c6df64a48d76e17f05ca5e", "3790be5335353de12b41d5561aac197cdbfc04b4431531412a78c4390779822f", "7918bd5ef7122b3548e2ecccdb386bfd75fa51725e662dd29c6ce6e4c7735308", "ca9fcd50de955a6512a6e6b2bb621c36c0e4c868a0ae7d319b6710964dfb31a5", "d651f657dbf4498cc1bfcb8027ec4b8bb676946529b61b19341d54012f9265cb"),
    "novena-del-santo-manto-de-san-jose|es" to setOf("add2a2140134afbdb78e35da5f0fd64730e07a55d5993f1e2c37663aa7617afe"),
    "novena-a-nuestra-senora-del-perpetuo-socorro|en" to setOf("be216ab2f8453628434d4357aa5f3e57972af092450553497e45be38ba8d332c"),
    "novena-a-santa-brigida-de-suecia|en" to setOf("1825ce80036190af323d67d462b7cff41ef1f032aa4333e431bf3a33dd47135c"),
    "novena-de-la-cuaresma-de-san-miguel|en" to setOf("86203ff68c79d677586496fc60bfb7ec8c3afc5f48dc88adbe9471e1be1e4176"),
    "novena-de-navidad-de-san-andres|en" to setOf("5b35a68030a208f162e9d317dbc3483ffa9946ebcd9bed12ae799fddd2594f22"),
    "novena-del-rosario-de-54-dias|en" to setOf("2ce3fbe3f1ae401fb67db83021913f726d4e49efc839be6ee07d842b82dcc80a", "426e847fe74fd79a12cebc0e1b14229deb451b4ffc95d8469019342255770f5f", "464760a6c6ce6098474f824a25633896a79e59550029b75d0b30355f6f1a69ef", "800e1bf0175a0be46d2787479e93361484e31cae4b7afc368bd01a9a1a51f3f8", "8d371b649de823b1542a14971eaae319dad65fbb32e641b76d5fc452c2a09ef7", "d0661c2561541241865d4ae5161ff4f5b255811e4ddecc8b58ea3485cfb88201"),
    "novena-del-santo-manto-de-san-jose|en" to setOf("4916916e21c8419ac802ee8e212d3702f920897b12ac69c4ce898b4eae480eea"),
    "novena-a-nuestra-senora-del-perpetuo-socorro|pt" to setOf("0cf93685950a37a8c5fe4211644537b400e64889f5e1fcec61f973e53c247efe", "4c8cbd968e059522cff8abba047f270eff97afcc9dcd663c354c4860168c8e4b", "70aa96742cbd40e96eb781b1cbfcb0b77c994f69c044923f0a9ab9ba408c1562", "757d6a1563f5d99fe79b8c7b671cc42a5d67e35fd9e97cd853d59c98d904e4d2", "85872e8eb352c9094d37c1a291bb15d7c244646d4d6abc346a904ad21a0b4ff0", "a359fd61af58d3539e6a39ea425baf4414d18db5b8379ee02d2bfb74993ead34", "a8e280d171a13dd4acb00fe9d2495842f22f1dfcf97c82fd7059ca028fb74c3c", "d2ddbaaa0e22b7ed124561173e8a8613d05cbd4c3d485e470bd685ca238487b8"),
    "novena-a-santa-brigida-de-suecia|pt" to setOf("2ca6151b963e95b12b582528ce829a3c253fbc6b2ad88fc915a354a1d5619163"),
    "novena-de-la-cuaresma-de-san-miguel|pt" to setOf("3312e040e994e5f53386114d467bc9c8746d15608929286ad23127f9ff5ba820"),
    "novena-de-navidad-de-san-andres|pt" to setOf("98aeb31c4769c420df2d643f556aa89896969c7042711917111c20fbace789f6"),
    "novena-del-rosario-de-54-dias|pt" to setOf("217e873c73ea5687764baef004e7ac07a91755134d104cf5f7cb3d3947f75681", "2f94b797d099fe82d04f3722adc626a46483b95e95af8e5b56a55824e3ece1bb", "85251e5622ed0d1bfaa22655f44cf723354e87bdba491f18fb576cb234152fb9", "b2c30a3b1f5acaa8164d09d6b5b84339a8aa78d8251608a1cc962cca3ef0c2ea", "badf4782634ac1d6dd60304701954ca034abd0d884ac253496937fa734de64c6", "e3b56208239c5cc314e2572c9e06ab3ae4a88a72abd428ef047955d45789761a"),
    "novena-del-santo-manto-de-san-jose|pt" to setOf("b1bb8da0e14f681a6e4c755783d226fba4157c98c6fbb25823f57df8236d0ae0"),
    "novena-al-corazon-sagrado-de-jesus|es" to setOf("145ad1381922057d672318a638ca35327512d90233c3414903b9bbbc4b7f6276", "2030e2a89c5806bf3abf5f96ec36f03bb14973e1074b704ec49b22be30038c5b", "46cb1b0d77111191784cd163a474e0ae358ca74b46e765226805f2f321712fb7", "4d0b00f46bf875620e0e7f81d0b36e9d28f5c5770d81b7e1b78679aa94c5b691", "610f024cd6edf210c50ddd040eca7152a50f48daa0566b85e4434be5a6cbb52f", "66123145c8e3c501aabf2bf2bf32e255ffae516e067236d9e2dad903f92d2bb3", "6da3171032d805ec55b37b6074771cdc373b323eb6fc78769df87b609c457717", "e2c5006db4c60690a224e55be961589230078cb3885e73fd3f63b23dc1a5536e", "ecfb7b252583b1fcb56291c542b8b488e7ea012ed8752dbec875d6b6caf0c3c9"),
    "novena-al-corazon-sagrado-de-jesus|en" to setOf("1ca35553b78c35c43da7f78c39a744238fcc4f7a378f14e52626dd9cc825b2e6"),
    "novena-de-alguinaldos|es" to setOf("1be591c595a5a5603ea8741c8a84cd58095d32cb91c1b384cc51fc7a2e20cc9a", "60e5ae99280d3be63f9b6f66d82d09da161889f6763d28ae52fda529eddb0d29", "63cd5089419793105575cf223423353e3dee34ab2d798e83887ba6737ef69d4d", "77d6d9b809fc2862736f37cb2c35928df4bd099b335ff5b9ae92622d08f18f55", "b7b9c0dd00515aaab878b001f12492027cde84dc3abfef1860386417be8aade2", "c839e7253da88d4c9e10a1494a324d2aa86e989a25735ffbd37eba0eacd08d49", "ccedb26d9b8e162ba7066e6a097d21d5d807d9e9e077983f16cd458ba5c83ba0", "d447f75635ea98daa71c2cfaa086057127acfded27afb753eefcd5e677e8df65", "dbe1009847d0944b28408b440f6a6a6247162f294a79661974cd24fd8ce2ec92"),
)

internal fun acceptsExtendedReviewedBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =
    extendedReviewedBodies[id + "|" + language.code]
        ?.contains(reviewedBodyFingerprint(paragraphs)) ?: true
