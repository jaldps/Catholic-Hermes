package com.example.ui.screens

import com.example.data.models.AppLanguage
import java.security.MessageDigest

/**
 * Explicitly reviewed local closing cycles, lot 38. Each fingerprint is for
 * the entire normalized paragraph body shared by the nine days of that
 * language. A new edition must be reviewed before its audio is expanded.
 * Evidence and generator: docs/tasks/novena-source-evidence/lot38-2026-12-11.
 */
internal data class ReviewedClosingCycle(val start: Int, val bodySha256: String)

private val reviewedClosingCycles = mapOf(
    "novena-a-nuestra-senora-de-la-leche|es" to ReviewedClosingCycle(35, "7fe98a49db98d68870b8abc60c23c466a9a693b397ed481be685002ca460c608"),
    "novena-a-nuestra-senora-de-la-leche|en" to ReviewedClosingCycle(35, "92f00c8cef8b43faef9144e3c6959f438628a95f076b90de41331b14b411e520"),
    "novena-a-nuestra-senora-de-la-leche|pt" to ReviewedClosingCycle(35, "c86ac3531590a865a54f6bf133997feb18eb9499262a07a35db938ab6e87e31a"),
    "novena-a-nuestra-senora-de-las-nieves|es" to ReviewedClosingCycle(13, "058c6e04f79a9fd4e19319ddafd8e62215c748f95c61bd0b9f24f1dd66cd38b6"),
    "novena-a-nuestra-senora-de-las-nieves|en" to ReviewedClosingCycle(13, "3bcc95575fba6682879ac7abeeee2f648dbfa22e3213b94d6adff4f26e906e99"),
    "novena-a-nuestra-senora-de-las-nieves|pt" to ReviewedClosingCycle(13, "315a0c1069cdce0890d38f5e38d7fc38a75b5bf230247a819ad33699ad84842d"),
    "novena-a-nuestra-senora-del-buen-consejo|es" to ReviewedClosingCycle(9, "c3d110032d78598fce8524a05abfec0a6d97b11720c7f3172d3cdf6d90137f88"),
    "novena-a-nuestra-senora-del-buen-consejo|en" to ReviewedClosingCycle(9, "b77fa5e1172beba01561cffa51d0f1bf45119005411de2db9874e9681ecc74be"),
    "novena-a-nuestra-senora-del-buen-consejo|pt" to ReviewedClosingCycle(9, "a122d6ac74cba37470f26d0c60f60936bc710a66c252b632f3693a1936ba781b"),
    "novena-a-nuestra-senora-estrella-del-mar|es" to ReviewedClosingCycle(45, "ec567147c8183d00791bfc8d925a75665e3f978d6a09bb9972739831f333c4aa"),
    "novena-a-nuestra-senora-estrella-del-mar|en" to ReviewedClosingCycle(45, "a3fbb881633cfff26dd5f195f52c98ffb965aab02427fd83d3e53e548dcd79dc"),
    "novena-a-nuestra-senora-estrella-del-mar|pt" to ReviewedClosingCycle(45, "e9478801b809dc8f5896921065967c295cfb96fb4832a40c32cbdad9c2325fc3"),
    "novena-a-san-alfonso-maria-de-ligorio|es" to ReviewedClosingCycle(12, "5a7bcb751ad7cb28c731d2cd2be59208395c68cde6fe11bb16f6631f358ffcdf"),
    "novena-a-san-alfonso-maria-de-ligorio|en" to ReviewedClosingCycle(12, "90d9e5fd63e9ec8eb11f20267ce007762b78075d5d4822dc2330793e495bf16f"),
    "novena-a-san-alfonso-maria-de-ligorio|pt" to ReviewedClosingCycle(12, "63f3604701e8a50ced604d7507ed87a093a4a9417dbefe623275ab510d8e5117"),
    "novena-a-san-bernardino-de-siena|es" to ReviewedClosingCycle(23, "ccc240beb318aea370595610ddb0e2ea816bf0d95e1dac4ed68373cc1257a80c"),
    "novena-a-san-bernardino-de-siena|en" to ReviewedClosingCycle(23, "b60bdb22114eac2294b138268024176b7b49ac3e52751e0267da39a34bff3fb7"),
    "novena-a-san-bernardino-de-siena|pt" to ReviewedClosingCycle(23, "5d42f9b71beb14ad4c76d5b7456c946302a5b349e441dc2c747069010892ebc3"),
    "novena-a-san-bernardo-de-claraval|es" to ReviewedClosingCycle(32, "0bce9a87411deb307897dae921f33c4822cf12168e26d98567514591845ff991"),
    "novena-a-san-bernardo-de-claraval|en" to ReviewedClosingCycle(32, "a2333f713be1e397635201aee7edd7c950c773d673480c766e3be9ba1766eec3"),
    "novena-a-san-bernardo-de-claraval|pt" to ReviewedClosingCycle(32, "de27110798d026b365315d1eb67650b39b172d9692f1f60f94e166618892131f"),
    "novena-a-san-carlo-acutis|es" to ReviewedClosingCycle(11, "5d7765cdae01b377cae54d96da09112d8ba6dd138f1cf769e0dfa40e02c7600e"),
    "novena-a-san-carlo-acutis|en" to ReviewedClosingCycle(11, "74aa1a8d954f153d373f15526f1ca6c4acb780a934b4fe0ce61a95bb9fc18ae9"),
    "novena-a-san-carlo-acutis|pt" to ReviewedClosingCycle(11, "619954f00cc5c891fac947c2f38ca1e47030a240e90fe67bb562ecea85c715fd"),
    "novena-a-san-carlos-borromeo|es" to ReviewedClosingCycle(15, "96c812581f299e5bbf5e074bc7f0ccb1a45e2f9eadeb47053b101842f38dbe88"),
    "novena-a-san-carlos-borromeo|en" to ReviewedClosingCycle(15, "7a96e7a80db68a16d6fe0b273072816a0516ff20c96e98651ac15c04cdef4fc2"),
    "novena-a-san-carlos-borromeo|pt" to ReviewedClosingCycle(15, "b37ba7db6c80235bed7989408c8fe2e2de7f16bde0febf2cce7f7ce5c7853ad2"),
    "novena-a-san-cirilo-de-jerusalen|es" to ReviewedClosingCycle(8, "2fda3b26c705275eb6fc6f725438dfdaf763c375f8d3e6662f76d19c9871e4aa"),
    "novena-a-san-cirilo-de-jerusalen|en" to ReviewedClosingCycle(8, "f557a0f01b59a484ff192857bcfb7f30ebe8945b0f59f444386a6718ac0a2079"),
    "novena-a-san-cirilo-de-jerusalen|pt" to ReviewedClosingCycle(8, "57b1ccc55c27d627b3693c15bf5d252fa15e6b3b9952ddd5959d9e587ffc6f4d"),
    "novena-a-san-cristobal|es" to ReviewedClosingCycle(17, "eba13e68e2fcee65eb96e8a89c64a8d9cc7c5c78e724189e6658e33fc0b856d0"),
    "novena-a-san-cristobal|en" to ReviewedClosingCycle(17, "a50356cd9e95a7e1b7ee5a7eae23ecfeeef993c3a99315b299d9f6d95a757003"),
    "novena-a-san-cristobal|pt" to ReviewedClosingCycle(17, "39bd23eed5582c1fe626bd2ed81cf01ccd5b8386b04ba2a58854704ded23ca77"),
    "novena-a-san-damian-de-molokai|es" to ReviewedClosingCycle(11, "e1af2d4eb98c9c351196449c04e613d996a4b1c8a0491e6f6f489c0d33ab412a"),
    "novena-a-san-damian-de-molokai|pt" to ReviewedClosingCycle(11, "cba2abba359348ac43b80dd5957c945817803b61afe2158e25acdb2ebc881b5a"),
    "novena-a-san-dionisio|es" to ReviewedClosingCycle(70, "637d2493158a5f1b2d1a94a6c0ad25e9273e32bb70fd3cbf30a74ddf6f5b6e82"),
    "novena-a-san-dionisio|en" to ReviewedClosingCycle(70, "b7dcb33e96a31b38f1bf730f0b1bf6cd39f4698c82d29137a01e10ff06b8658c"),
    "novena-a-san-dionisio|pt" to ReviewedClosingCycle(70, "de23aa7a43bd336add0390a776a0688cfa315f90e1050d67fb8c227e988f132c"),
    "novena-a-san-edmundo-campion|es" to ReviewedClosingCycle(11, "2a65328db67909b0f2e03d560fcfafc21fa8c66c31b10b65bbbe4c03b3c0f164"),
    "novena-a-san-edmundo-campion|en" to ReviewedClosingCycle(11, "191880bee2f7d0d1390cee0effcce90d6e982af137a471e1d33546eeeb10bf18"),
    "novena-a-san-edmundo-campion|pt" to ReviewedClosingCycle(11, "b0aa91c9e236fd040cb485dbce543f94e10f6045017517b971cae038213451be"),
    "novena-a-san-isidoro-de-sevilla|es" to ReviewedClosingCycle(5, "b36e00dd11b194a610a7f8a71547d3cb894bb2adb139176ca6fefab1a12462b7"),
    "novena-a-san-isidoro-de-sevilla|en" to ReviewedClosingCycle(5, "56f2fec8947c6c518a01226bab34c50605089f7f1345d58f1443a87b109cc947"),
    "novena-a-san-isidoro-de-sevilla|pt" to ReviewedClosingCycle(5, "7aa804dee06c444e8310999f85ee60f71105b2115d88cbd74e66decf2c83f271"),
    "novena-a-san-isidro-labrador|en" to ReviewedClosingCycle(14, "b9160f8770d40600cc7695dbfa424b6074f9e7dc37fd3b6f2ef27ca17ae106ff"),
    "novena-a-san-isidro-labrador|pt" to ReviewedClosingCycle(14, "8f9a25e71d7ee4a3a19fef0929affda3ff41c9751c779f0ecf9abadde0fea4a7"),
    "novena-a-san-john-henry-newman|es" to ReviewedClosingCycle(8, "4900f61aed8cbf544038a65cb292e137c2f38e68545353e4f39cd05d745c4583"),
    "novena-a-san-john-henry-newman|en" to ReviewedClosingCycle(8, "7961408534541a5a6d6b9fe06759007ea940c326b7019041c0845413799daed1"),
    "novena-a-san-john-henry-newman|pt" to ReviewedClosingCycle(8, "64ba9359a036b13dbb4fa032718323289e226d474e73da100a01ce9a4391838f"),
    "novena-a-san-jorge|es" to ReviewedClosingCycle(22, "eceec8178ea4a9e4b531f4858e259f6446b9180a4dd9278decb4471865cd6087"),
    "novena-a-san-jorge|en" to ReviewedClosingCycle(22, "5c7cf954df15dd4feb83947da7dc2492f8691a0908993e6f035a096728c6485c"),
    "novena-a-san-jorge|pt" to ReviewedClosingCycle(22, "57070f3bc9750f821c675399f4b7e76e48454889fb81a6b9186c1ff86a200752"),
    "novena-a-san-jose-luis-sanchez-del-rio|es" to ReviewedClosingCycle(6, "4c3ebdd449897ea9a76ca88a6fb807ef9080aec79be29f0e80de350e9b4a5069"),
    "novena-a-san-jose-luis-sanchez-del-rio|en" to ReviewedClosingCycle(6, "3a8b0ca7c309f572b1f768417e583b4197d7d3f271cffc59567adb076a211b28"),
    "novena-a-san-jose-luis-sanchez-del-rio|pt" to ReviewedClosingCycle(6, "fe1b7bd5cde165b9454217e997b7f9d2b87c07950c98418c1add90478629a193"),
    "novena-a-san-juan-apostol|es" to ReviewedClosingCycle(7, "a488449a45ce3137d47e949a36474f6009d45ec04546a8ed5b4eeabe71546e72"),
    "novena-a-san-juan-apostol|en" to ReviewedClosingCycle(7, "371c3c53f0e90e97485ec9d98f25a70976c7640ea655607171bc90479dd35fce"),
    "novena-a-san-juan-apostol|pt" to ReviewedClosingCycle(7, "79f842bf34026971b9b89c2066073533cf99b55ef00e369c55a9a6f235b6e66f"),
    "novena-a-san-juan-neumann|es" to ReviewedClosingCycle(21, "214ea8f28d9685d98e983e96d9cc7cdd9caac4e2d2708415e4e15010d2fe3c1f"),
    "novena-a-san-juan-neumann|en" to ReviewedClosingCycle(21, "2aa649750e18c63734a0ffc002d1ed6140cd895749a9ed66ac91cabf37b53bca"),
    "novena-a-san-juan-neumann|pt" to ReviewedClosingCycle(21, "b3509f3912364b4149237db2704300c5b93bc52a7fe16896109e314f6d1c9921"),
    "novena-a-san-lorenzo|es" to ReviewedClosingCycle(12, "b2273da7d015f26d12efd31576c1934c6f577210c02a313afa0eb64ec71cb949"),
    "novena-a-san-lorenzo|en" to ReviewedClosingCycle(12, "de42c137bae8c9b8cf91b9a6835e7f682ee389234e8659395adc1958cf7cd1c1"),
    "novena-a-san-lorenzo|pt" to ReviewedClosingCycle(12, "f608244c4eacd47a8871c6480e125b98277553a0fa80028acef686fa8c9f0dd4"),
    "novena-a-san-lucas|es" to ReviewedClosingCycle(9, "b063b8c470f08a6cb7bbdf9034cef002da8be67eafd5d8a76eec37b1cfb225be"),
    "novena-a-san-lucas|en" to ReviewedClosingCycle(9, "9f42d62472a2bf7b630105d0e717d87ea874460327ee5e529ca97e30b07f684a"),
    "novena-a-san-lucas|pt" to ReviewedClosingCycle(9, "cc5f80d8a28a8d327001d6fa36d5b17d92c8170ac9f72494e47a8a93333097e3"),
    "novena-a-san-luis-gonzaga|es" to ReviewedClosingCycle(15, "225e4d3afb5dafcb6cc137817aae50005ed7eb8c4373fab883453f0d59490abb"),
    "novena-a-san-luis-gonzaga|en" to ReviewedClosingCycle(15, "641163dc8ab48ff19a8b95af1ceb5124e70971f6760b3c2e8f33c1573a16cbd6"),
    "novena-a-san-luis-gonzaga|pt" to ReviewedClosingCycle(15, "50ccc767a919e9b7235771f8f588d31e5c0b4419efaa4bbbe98191423fafa250"),
    "novena-a-san-luis-y-santa-celia-martin|es" to ReviewedClosingCycle(9, "8071b0889520511729206b2d653936d87737bfbf783b42c05dfb9768c138183c"),
    "novena-a-san-luis-y-santa-celia-martin|en" to ReviewedClosingCycle(9, "2e810418542fe9d85791133734de9eccb0ac65c2d741b37a79730f7bdb2bcd6e"),
    "novena-a-san-luis-y-santa-celia-martin|pt" to ReviewedClosingCycle(9, "df64df11096e58bbc0f701d3ffc84c6691d378acb8dda3c949c4602005248e36"),
    "novena-a-san-matias-apostol|es" to ReviewedClosingCycle(8, "ffa5db36ea788484d498410d4607a0e7436031ce213def5cea36a0cc8ba03952"),
    "novena-a-san-matias-apostol|en" to ReviewedClosingCycle(8, "bc78aa7ed46c1afd1527a03142d14353be8aa50ac072b0ce5b748479b12fce44"),
    "novena-a-san-matias-apostol|pt" to ReviewedClosingCycle(8, "00dfa418f1624bf512479217e922a6f7e40ad9a146ba0094cae4e14a3dce05dc"),
    "novena-a-san-pablo-de-la-cruz|es" to ReviewedClosingCycle(9, "d11b348537e6727a5d9945db1331f7de14ec4f236eb7c30bce35df2ba41e2fa5"),
    "novena-a-san-pablo-de-la-cruz|pt" to ReviewedClosingCycle(9, "5ebf74cdff781ffa9a9d2cbe12bc71e6f498f45fef223eb54464c369fb5a415c"),
    "novena-a-san-pedro-calungsod|es" to ReviewedClosingCycle(9, "cccd373e6b5e31c32ae37dbdb4f5043981190ff75a4df080ab60afbdc96c79a9"),
    "novena-a-san-pedro-calungsod|en" to ReviewedClosingCycle(9, "ce40fd48dd8e7cd7137f3f8e0768e6b267245c0dfd5d9001a81113fa6a0543c6"),
    "novena-a-san-pedro-calungsod|pt" to ReviewedClosingCycle(9, "7db45443f5e272a0cc6100dbd9d2ae6f0e33ef16058f4d5fa7f70b5b9bd7de03"),
    "novena-a-san-pedro-chanel|es" to ReviewedClosingCycle(13, "1593ad6034d4a0dad8792b06a76c749cbf263d66d50a947f5260a21ca75c1260"),
    "novena-a-san-pedro-chanel|en" to ReviewedClosingCycle(13, "c24ef0974fafcc65f3ee9bbf0f1e1d0797d47258d79436685b14ec65ed9f8f6c"),
    "novena-a-san-pedro-chanel|pt" to ReviewedClosingCycle(13, "79cf2fd2cd440adb2b1ea20397a2cff0fb8baf5fd987cc1f4595bdcfa739baf6"),
    "novena-a-san-roberto-belarmino|es" to ReviewedClosingCycle(13, "f061e979f656c4fb15a43a526ee46153d0b785300b8e6e1b0ecd7ff379bc06cb"),
    "novena-a-san-roberto-belarmino|en" to ReviewedClosingCycle(13, "7d2fba8d9133dcff4f48dace7f11154644ebf1451e64761d597e3912a6f393ee"),
    "novena-a-san-roberto-belarmino|pt" to ReviewedClosingCycle(13, "1f3ee3cdce48ae0ebe8df937e80b4eb42574256f0ac12f1367f5e17f4e979bc7"),
    "novena-a-san-vicente-de-paul|es" to ReviewedClosingCycle(9, "d3623046bb0d925f534f2905d0871581895a7c4c197c97e0d185ba1f9095fdde"),
    "novena-a-san-vicente-de-paul|en" to ReviewedClosingCycle(9, "7dd8ccc0047028fd893e1d866b8fce8a170c4556553aaf50f30dd38c3c6201fb"),
    "novena-a-san-vicente-de-paul|pt" to ReviewedClosingCycle(9, "196b32ffd7ec3b1dc6ad6bd462f13a89bd5e636b415d5624629710fcbe66cbc2"),
    "novena-a-santa-adelaida|es" to ReviewedClosingCycle(11, "c5c0fc9cadd4d4f1352dde8f1c9e5b5f9b7081805cbfb397115e9ee64c04abd0"),
    "novena-a-santa-adelaida|en" to ReviewedClosingCycle(11, "a92ccb31a33e60ccc00c27a5208318fd78dd26f66a7cfc39234b56937439e27b"),
    "novena-a-santa-adelaida|pt" to ReviewedClosingCycle(11, "d51caca2c13fe2436378e926186226e387c8a32ae155a6bf9e379f9dc8fb1702"),
    "novena-a-santa-agueda|es" to ReviewedClosingCycle(6, "68e52cecfc0395ec79b6598028e3a4d90f6e3993b578df252174e8db189d21c3"),
    "novena-a-santa-agueda|en" to ReviewedClosingCycle(6, "fe573a53ba22c143d4db5485303fa101c888403a0208a7d7d9e90934ef1384d7"),
    "novena-a-santa-agueda|pt" to ReviewedClosingCycle(6, "44f5b19a4613a40899d27abbc0b244c30eb670979bb715aab05825fed5a0873e"),
    "novena-a-santa-angela-merici|es" to ReviewedClosingCycle(8, "dbd18847da037f7b65075d3dbed87c40662417741998639dc8f3f0a3a2ba75bf"),
    "novena-a-santa-angela-merici|en" to ReviewedClosingCycle(8, "04b1d8d51d3960ada3e860aad97c3e77b1a896d75ce2ceab12709b87010bccbc"),
    "novena-a-santa-angela-merici|pt" to ReviewedClosingCycle(8, "2127bcbfdcbb1287b58e6fb366fe5d26ac5b89187ccc3f9a48423edcd97d023e"),
    "novena-a-santa-catalina-de-alejandria|es" to ReviewedClosingCycle(14, "1b653a0f6014dbccf6814d274da8a251213ea193d751b2cf3d90f16a06895811"),
    "novena-a-santa-catalina-de-alejandria|pt" to ReviewedClosingCycle(14, "b929a091fb56591bad3a9eb7b47d218555748d76aece0375abf0f8e813482131"),
    "novena-a-santa-catalina-de-siena|es" to ReviewedClosingCycle(12, "eef5b03e231844389eef3337381bf4950cefe467564767734eaa6f81c14311d0"),
    "novena-a-santa-catalina-de-siena|en" to ReviewedClosingCycle(12, "d0ba6cf1e1f00d9ae1cce85316b9bd06876ea944062ebb70b37d77b48fa8e1cb"),
    "novena-a-santa-catalina-de-siena|pt" to ReviewedClosingCycle(12, "845040eb137368c2042b6f90b06f176dd34a04aa6a62a627cac6751e73f2f53f"),
    "novena-a-santa-coleta|es" to ReviewedClosingCycle(9, "b75856c84a4938007c206ea3a3b481f006fd0e467522c5dc3cd92d28faf12c21"),
    "novena-a-santa-coleta|en" to ReviewedClosingCycle(9, "ff4dad47a1f4095bb213165605fc7a80795c5af7520524a9e52276f6e9b78a87"),
    "novena-a-santa-coleta|pt" to ReviewedClosingCycle(9, "b07458b68aba2fb155097001c3a5ed1b55d94d0ba08c2aa02f7d79ea19ce2333"),
    "novena-a-santa-corona|es" to ReviewedClosingCycle(6, "aa6b3bfee61168f081a5b9f28c645820427f6ace607541b150f25457a1830fc3"),
    "novena-a-santa-corona|en" to ReviewedClosingCycle(8, "b0e8847aa8bd51d58e07df34d5fcecdbf7c0983eafa941fa754d89ac67abae5d"),
    "novena-a-santa-corona|pt" to ReviewedClosingCycle(6, "97a8cffd22eabc9bc235d30e4bc16984db097c612733fe94673b8b1e3861ed18"),
    "novena-a-santa-edith-stein|es" to ReviewedClosingCycle(32, "50751d99673e424c4d4e3ec9d674527fceae79667d722c89ea893ab6d8fdb881"),
    "novena-a-santa-edith-stein|en" to ReviewedClosingCycle(32, "04734a1887ae635b1c94aebd24c4ead529bdee40f3853b3bb60ac543f7fd518e"),
    "novena-a-santa-edith-stein|pt" to ReviewedClosingCycle(32, "6c1e3d5be7fa60acff3b6d498584641a8de4863d1b0010a33759ed155fb50e37"),
    "novena-a-santa-escolastica|es" to ReviewedClosingCycle(18, "ba189963296fb29a1d07ad77625707f585e860b66acf75eae90f397991d1f0ec"),
    "novena-a-santa-escolastica|en" to ReviewedClosingCycle(18, "2f66e32e7d937d5ae6e0400e75f9cc49d32828f2b920484c88fe89c875b126d8"),
    "novena-a-santa-escolastica|pt" to ReviewedClosingCycle(18, "47759c887d852bd1c1dbc442f20052660185bd1eebaf6955c634f83cf7d3c936"),
    "novena-a-santa-germana-cousin|es" to ReviewedClosingCycle(11, "8821ec797c8a99d38b254b5cabab2e10a3ca69f19e2b437946f35a873dba25fc"),
    "novena-a-santa-germana-cousin|en" to ReviewedClosingCycle(11, "1cb33736136f6757d86fd5111b04dd7683b72c88425a99749eb6d7fa66e6374e"),
    "novena-a-santa-germana-cousin|pt" to ReviewedClosingCycle(11, "84c3d921d8e133f5cecd45e5be020c239d256a30e4d08fbea91aea7297668492"),
    "novena-a-santa-isabel-de-portugal|es" to ReviewedClosingCycle(14, "bb48151fc7c1657c82f8953a83e4508ae1f7cfac67d0cc333303aa21184d1150"),
    "novena-a-santa-isabel-de-portugal|en" to ReviewedClosingCycle(14, "00e83e47ee3100ec619f25604fecebcff3e817e71dbb266dd9aec94be5e059c7"),
    "novena-a-santa-isabel-de-portugal|pt" to ReviewedClosingCycle(14, "4560863ae386faaf02cc9faa7d41c4fcf590ed4163cf92fb20770f176112652a"),
    "novena-a-santa-isabel-madre-de-juan-bautista|es" to ReviewedClosingCycle(9, "98ce2e7e527dea98681a4422c9c9bdcf9f441bb660b30dbad5a8ead04458400d"),
    "novena-a-santa-isabel-madre-de-juan-bautista|en" to ReviewedClosingCycle(9, "e1def5340a78849494f973dc00ea59cd9e2226c7e9e15a2bfaf702b4b76ff3ca"),
    "novena-a-santa-isabel-madre-de-juan-bautista|pt" to ReviewedClosingCycle(9, "4e55eb76ea457e718aeaf7f3f84b183cfe1d1ba0828ed21bbbc16b5b10dabfa6"),
    "novena-a-santa-juana-francisca-de-chantal|es" to ReviewedClosingCycle(11, "80b85ab949ca2fff5b7900dc6ceaf8fd26842921eee1201ce6f90342d8e35b25"),
    "novena-a-santa-juana-francisca-de-chantal|en" to ReviewedClosingCycle(11, "f0c214f9558e88a0a128322438a8d63801aff01c1f962a0898286a165ffcd44f"),
    "novena-a-santa-juana-francisca-de-chantal|pt" to ReviewedClosingCycle(11, "326e82bd6430e927feb068a644758c6eb59eed904e1e350a95e8e5dc49ddb7f0"),
    "novena-a-santa-kateri-tekakwitha|es" to ReviewedClosingCycle(7, "e6d0334f046c4dfa4cc85dcde55aefb9340f3e3a8ce65e09e28bfe03e5bcf2cd"),
    "novena-a-santa-kateri-tekakwitha|en" to ReviewedClosingCycle(7, "114c7b365aec5a523bed387fccaef9398ae6efc63b125e06849247918e2fc84f"),
    "novena-a-santa-kateri-tekakwitha|pt" to ReviewedClosingCycle(7, "ad783d68b47d04c3f848c28876ba1eb5c06c6cbb8b1659df3a09af5756dc3e3b"),
    "novena-a-santa-margarita-de-cortona|es" to ReviewedClosingCycle(9, "b5ff405c22f8ea96786cc43ee4129318aae942276ba0b8c964f853bd5ac35a11"),
    "novena-a-santa-margarita-de-cortona|en" to ReviewedClosingCycle(9, "c0c0dcf3318bbbc8288ad19710ff95ecc0f37e8173b221b950fd11c976d9ea04"),
    "novena-a-santa-margarita-de-cortona|pt" to ReviewedClosingCycle(9, "530bb21e35bc048b5353ae8cec4027429766b5cef060e5244af0591efca4157a"),
    "novena-a-santa-margarita-de-escocia|es" to ReviewedClosingCycle(8, "c84fe772d51ec1d39bb1ae79b39dcebae2e387a628027bb5999b5873322c7f16"),
    "novena-a-santa-margarita-de-escocia|en" to ReviewedClosingCycle(8, "605e6c1cc0255f98a91912dde8cacd318745efa8ee4a8fab3810764561323491"),
    "novena-a-santa-margarita-de-escocia|pt" to ReviewedClosingCycle(8, "4678922d63b18613498f49aff3ff48df1c69e8aadbfbc248d2b8bc100af799aa"),
    "novena-a-santa-maria-mackillop|es" to ReviewedClosingCycle(11, "0381a978aa589c93af19137628fa7d1dbb5d1162c37120d73b7c1e8aa0bdf577"),
    "novena-a-santa-maria-mackillop|en" to ReviewedClosingCycle(11, "03dd3472d663b40e9f5e0d3c007d2f1be0f0904eb51c7b20ddcd49c90814b55e"),
    "novena-a-santa-maria-mackillop|pt" to ReviewedClosingCycle(11, "f9050e4955d0b8e4fb78f2f34fe68d97f1e9c4acd25da7c6131cca14eee12ee4"),
    "novena-a-santa-teresa-de-los-andes|es" to ReviewedClosingCycle(7, "a87d1fb867317f570ab254d348820a95d1a4354df27fe51e1d8e2e74a0244c10"),
    "novena-a-santa-teresa-de-los-andes|en" to ReviewedClosingCycle(7, "44e83e913b2987c891b046216dc3d95bb75b73a61d6ace905eec7de53e2bff44"),
    "novena-a-santa-teresa-de-los-andes|pt" to ReviewedClosingCycle(7, "bc02a85a94477162976b9d54822edfb83bf72defcd2b2d86b9eac4fb707fec3c"),
    "novena-a-santa-veronica-giuliani|es" to ReviewedClosingCycle(23, "9c0db5a4bd444195e06b73f428ad544a593626824d914892950e45fb645f6fb8"),
    "novena-a-santa-veronica-giuliani|en" to ReviewedClosingCycle(23, "523220bb8c565347c82a981c67d5f1aaa4dd45141055598f9db3ad521f370d4e"),
    "novena-a-santa-veronica-giuliani|pt" to ReviewedClosingCycle(23, "717da55110a3d74feebae160ae5763b9e89f9943fec4ab43ed4e940af5ee4931"),
    "novena-a-santas-perpetua-y-felicidad|es" to ReviewedClosingCycle(9, "68ff093b11a5be5e00356cdaaa5b4469a43a6d38588334d279282b58d310ca72"),
    "novena-a-santas-perpetua-y-felicidad|pt" to ReviewedClosingCycle(9, "06e8f79767e15cb98d407e8123dd98c15e4b5fba15f67585adeb3ce8b2da7e0d"),
    "novena-a-santo-tomas-becket|es" to ReviewedClosingCycle(12, "63e161bb6e59b75d7e6358a42631057f6e6d5ec131eb41340aad3234ca898d27"),
    "novena-a-santo-tomas-becket|en" to ReviewedClosingCycle(12, "03ea0ded1373b740dde40c510598da29dec5b2b28276f69bcba2531ab958c200"),
    "novena-a-santo-tomas-becket|pt" to ReviewedClosingCycle(12, "596fa7d29e0bf28868486519653ddb4a4f3e6ae3d471a322e73552dace73baa2"),
    "novena-a-santo-tomas-moro|es" to ReviewedClosingCycle(30, "1e7d6c1244ca1f236619b0b87e0d7d1dc09a8627e3bf6deadc706491e59cb935"),
    "novena-a-santo-tomas-moro|en" to ReviewedClosingCycle(30, "c4ce42e2096b00b225f85bc462d190760150fb9ed41416c273956052d82a62db"),
    "novena-a-santo-tomas-moro|pt" to ReviewedClosingCycle(30, "14d391a38dbd66095e29acea49f280b3f74a55f8ff5ef10e00abbee23f8de96c"),
    "novena-al-beato-francisco-javier-seelos|es" to ReviewedClosingCycle(26, "09fce6a28af96a2cc88233b638cd0f40fb3c3596fa6c867c4289ab20228e828a"),
    "novena-al-beato-francisco-javier-seelos|en" to ReviewedClosingCycle(26, "6cc9f74777ee880f342d559c3fbe4d1f3746b0526dfbc532fa32f85c950c1650"),
    "novena-al-beato-francisco-javier-seelos|pt" to ReviewedClosingCycle(26, "8cb58adb06fe4fab958a6515c07526e75d69ba2892d90eab843a72d9acbf1a83"),
    "novena-al-beato-fulton-sheen|es" to ReviewedClosingCycle(10, "87a41ae4c600549332252eb757050c7eb705eff636d553698d531728c03b0ad0"),
    "novena-al-beato-fulton-sheen|en" to ReviewedClosingCycle(10, "1b34f366b166851b4afe3fd5a5d7633b5a26df5ff154c8cd88a9485eb0dfd5c6"),
    "novena-al-beato-fulton-sheen|pt" to ReviewedClosingCycle(10, "09bc80a35dd338a4c3a33a7640b1ee9fd921be64c1c90b99b0fe2f6f3faa1fcc"),
    "novena-al-beato-michael-mcgivney|es" to ReviewedClosingCycle(12, "7ce947a06320d318d888fd678354b03648605a5e09ecf7d3d177a0a7eb0ffb5c"),
    "novena-al-beato-michael-mcgivney|en" to ReviewedClosingCycle(12, "ac5c276a882eb2a34dc0e3807259f7afa176f75b0ad0d6bab19bf7bb14233b1e"),
    "novena-al-beato-michael-mcgivney|pt" to ReviewedClosingCycle(12, "f05603c45eee1aeb9db5b62865ee907dc8e9c7915a1641ce61b817879d48a59a"),
    "novena-de-la-gracia-a-san-francisco-javier|en" to ReviewedClosingCycle(6, "87c3631825743ae3fb6f53051c43f25e014799fce848f947f424ddef6b0351f6"),
    "novena-de-la-gracia-a-san-francisco-javier|pt" to ReviewedClosingCycle(6, "f693a7ab6f8ae690e3c979a2894c3634789e8c4c9f4325fb75d6aaf955c8773e"),
    "novena-de-la-visitacion|es" to ReviewedClosingCycle(13, "03eb30dba17136c5513d6e0609c4b085f1bfb8c520fa1962f51b5a973af2aafc"),
    "novena-de-la-visitacion|en" to ReviewedClosingCycle(13, "c6ab38b2eb2d7aad1f89e7f6bc1708c7d9175a7d2f9de20cd4d2dc5bbbed53f7"),
    "novena-de-la-visitacion|pt" to ReviewedClosingCycle(13, "73d496b93e240f0c5fda38ad707fcdd9c0dfe24cfe20379bc7f3daa37366f62a"),
    "novena-de-los-santos-reyes-magos|es" to ReviewedClosingCycle(22, "7b2175e523a4a8bf11186f8dee32bc0436a6b2c42f5ef29bdf4e68d607e7a816"),
    "novena-de-los-santos-reyes-magos|pt" to ReviewedClosingCycle(22, "2b42687796ebee7d90bffa58c25fc70864f0ae5bb7c61c719d124705f389f340"),
)

internal fun hasReviewedClosingCycle(id: String, language: AppLanguage): Boolean =
    reviewedCycle(id, language) != null || hasReviewedVariantCycle(id, language)

private fun reviewedCycle(id: String, language: AppLanguage): ReviewedClosingCycle? {
    val key = "$id|${language.code}"
    return reviewedClosingCycles[key] ?: reviewedContextCycles[key] ?: reviewedAttributionCycles[key]
}

internal fun reviewedClosingCycleStart(id: String, language: AppLanguage, paragraphs: List<String>): Int? {
    val rule = reviewedCycle(id, language) ?: return reviewedVariantCycleStart(id, language, paragraphs)
    return validatedClosingCycleStart(rule, language, paragraphs)
}

internal fun validatedClosingCycleStart(rule: ReviewedClosingCycle, language: AppLanguage, paragraphs: List<String>): Int? {
    val labels = when (language) {
        AppLanguage.ES -> listOf("Padre nuestro.", "Dios te salve, María.", "Gloria al Padre.")
        AppLanguage.EN -> listOf("Our Father", "Hail Mary", "Glory Be")
        AppLanguage.PT -> listOf("Pai-Nosso.", "Ave-Maria.", "Glória ao Pai.")
    }
    if (!hasExactUniqueCycleLabels(rule.start, labels, paragraphs)) return null
    return rule.start.takeIf { reviewedBodyFingerprint(paragraphs) == rule.bodySha256 }
}

internal fun hasExactUniqueCycleLabels(start: Int, labels: List<String>, paragraphs: List<String>): Boolean =
    paragraphs.drop(start).take(3) == labels &&
        labels.all { label -> paragraphs.count { it == label } == 1 }

internal fun reviewedBodyFingerprint(paragraphs: List<String>): String =
    MessageDigest.getInstance("SHA-256")
        .digest(paragraphs.joinToString("\n\n").toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }
