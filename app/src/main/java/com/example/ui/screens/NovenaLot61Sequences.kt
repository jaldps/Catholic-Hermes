package com.example.ui.screens

import com.example.data.models.AppLanguage

// Lot 61: exact local bodies, including previously unguarded written cycles.
private val lot61Sequences = mapOf(
    "novena-a-san-pier-giorgio-frassati|pt" to ReviewedSequence(setOf("795c8c7720482189b79c507103e3febaf6d87af23b9556043c48122fb06350e2", "544abc04eaf2b81e6bc2391755302020a580f825aef604eb8c7bff33bfa3d179", "f7fb0bd6b8e54caa6dc4cdaa7e1204f791150a5e627624c66e3e865f4024e571", "441473879d3ed70cca8662933ef7cab8105a40ecfacbc1a21af7da7d6b78e3bf", "4117ba87a90e908b4d5ed22155ad936da9a020b774ef4090644c9e866b18977d", "0c5c0215c71a141323f62f79cdb9caaf0b68e4490dfa0d42151ed045cb4cbfed", "65d5600d6a890b9a69ed5a800a4377a3ebdb6c81c8a7a646f0a14fdba6a3ea5f", "d0a68549a1f629cd558cd98f4d078ce0a35c525dea89c6204a839e062483d594", "bec12981f17e5377dbd1a8a0795a5bb03749aa85c5cec7bf10dedf4c26f32740"), listOf(SequenceBlock(1, "FHGFHGFHG", listOf(2, 3, 4, 5, 6, 7, 8, 9, 10))), emptyList(), emptyList()),
    "novena-a-san-pier-giorgio-frassati|en" to ReviewedSequence(setOf("4c7c488b7a3a29c6161ccbf374b2bc10b7306a4af4a483f7bf59bcb5b7f779f8", "27e769eeae954ae671370c2edc8c9f1ef60411921c1749ab1741a2badcc8ae38", "77cb0942d0cfc4b864ee9cd34a102a5fc45e91814440b6400542d59341351b96", "5304bb9287febfdea93a0afbeb33a9d10e726c042b0163263f694df6dc733e56", "51c8a2dbd2b4996839b4f4c4d455f28b02687cea7643a7e13e7dec7c8ff5e1f1", "54769aee0ea20d20cefb151701d5680cb7fc3ca1bb426309fcf2e22343c68ec7", "365f6b19b1c5f6b729f03b9dc66767d64fb8b0973bfe49d3504b189ae83056de", "ce555987f7da4fca9d66256206a40fcd815034045b54234ca3c381e48051c42e", "042822db842d9ae444e529960fa209f1c26546b277c27d88593eb3502e6d75b4"), listOf(SequenceBlock(1, "FHGFHGFHG", listOf(2, 3, 4, 5, 6, 7, 8, 9, 10))), emptyList(), emptyList()),
    "novena-a-san-pier-giorgio-frassati|es" to ReviewedSequence(setOf("623839a2ba859a7fc15c5be40306f42376fab35a64c1af2255064c35860caa9e", "7ba71f3690e8654cce2e33893a890c12278c4d93db87026903e89f8d1ab48bae", "4b3ac9f2552902a26595d59e78a0e4c7fc229b6e7686241514f2fd7fc2bb7ab6", "78d64af8a39710e909766ec1c9626639e23ac043b458542edc7bf54850f23183", "a25b3ad32ed46119e0f72297c4a6c3a1a6e75e4e4e3c42fface0316c7846daec", "9912bcfb407e996a4ca0fe9d20481509e5576028bfb7edf9d93ac9f64624ffa2", "37eadef9eb5aa73aff5ef0359c6008332a554db5b3e94c748d436685d8951beb", "9607f749bf447b53f69e7f5f064abb419dad16bbcd8d56467fc8e09f3e10b51d", "7cadac85cee19d596fdd44a5bc19f9d8f4c1dd6ea9f0393749cfec78b9ab262a"), listOf(SequenceBlock(1, "FHGFHGFHG", listOf(2, 3, 4, 5, 6, 7, 8, 9, 10))), emptyList(), emptyList()),
    "novena-al-corazon-sagrado-de-jesus|en" to ReviewedSequence(setOf("04136413f8ca312cbc1c1e29e0715bd98b39c768132284f38af2edfdd0cbe560", "11e8754c3c91ba99bb2a6cd6365f8100d917b84ab2716fac38ef0d3fa0d694d4", "6934a6e2ecc0e735d1309657f3b0ebcd7b38d239b61f92292f003e8af9697893", "36b858c9b210d098813f4c0f50866010720d1dc2544d6300b9a5b8b09d1b85b1", "5cd2b19f8af7a08ccd4e62a408a338818bcea4dd5bd5d59fea10d35abf7cfa52", "7fee44b945d84c67150d8d24e6000819b453a776557f392313ab75b24120cbb6", "97102d755646a8d9b7bf6c0ce1fd3a261844a7880a9c89ff50a3309c66f5e83d", "97110c42f0ef20617337d39c1ea8457bd0e1cc7b4565b41e8caf4ad708944e50", "a899d6e4c45520c4a00010b32584b71f977c811d7f84d962f94329b41981607d"), listOf(SequenceBlock(7, "FHFHFH", listOf(8, 9, 10, 11, 12, 13))), emptyList(), emptyList()),
    "novena-al-corazon-sagrado-de-jesus|es" to ReviewedSequence(setOf("1c89dfb3f6a4bfecc7c512ea722b65ce8d056137b66b86cf2efb71d394f33437", "3040961ce7765e0e302990c67a737f67a9ae22264b35c6c5667bb11bb7eb5277", "44db354110788d772c6bab24f10694b78eede54d8252d9a963a90cbfef82cdc7", "4b8b9fbefe903d7635fd48a55f6a82775fe8f51f717eecabfd1ec98da443f5ba", "79bf9bb170246d9e04fc0e46aff6b24fcab2c8190cb67377ecba7fb7c4fecb0b", "8310e10b4e7b6385215c148636a274e31f7a1019fc08513f47f5dd64fb3b13b4", "bed8463c326aee1f3538ef1b3217834d6b1f11b384d72c82c04fa6b8a0e8b896", "da0468793f2f68fc2bc3eb549da73179c475b7dd57b7900a971328499c252c69", "fbe0edf691ad386107aaae421a4edac257da227000816bdbf46a4c8f04cc6ac5"), listOf(SequenceBlock(7, "FHFHFH", listOf(8, 9, 10, 11, 12, 13))), emptyList(), emptyList()),
    "novena-a-san-benito-de-nursia|pt" to ReviewedSequence(setOf("f0d309a78f28f900712b9884558ad8e8768f314475adc1cab8697727128db614"), listOf(SequenceBlock(5, "HHH", listOf(6, 7, 8)), SequenceBlock(10, "FHG", listOf(11, 12, 13))), emptyList(), emptyList()),
    "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe|pt" to ReviewedSequence(setOf("43d1c152657cac700fdf40886c251faf8a1d05d257b1e7c36e1fd384fe9047e5"), listOf(SequenceBlock(6, "FHG", listOf(7, 8, 9))), emptyList(), emptyList()),
    "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe|en" to ReviewedSequence(setOf("e26e652f7bbfd79657a2eb9498ae0972fe1c719cf67dc55d27a83ab203fe5096"), listOf(SequenceBlock(6, "FHG", listOf(7, 8, 9))), emptyList(), emptyList()),
    "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe|es" to ReviewedSequence(setOf("6b0850bec21e98768b18c955697b43b67e9689018012a5f56eb696cb67ed67e5"), listOf(SequenceBlock(6, "FHG", listOf(7, 8, 9))), emptyList(), emptyList()),
    "novena-a-san-ignacio-de-loyola|en" to ReviewedSequence(setOf("d31424dca4f39cab32853ba664a07d65d8e9ea91e36243f393dcf2ca5171e0f0"), listOf(SequenceBlock(2, "F", listOf())), listOf(SequenceEdit(2, "F")), emptyList()),
    "novena-a-san-ignacio-de-loyola|pt" to ReviewedSequence(setOf("51db61621e61980232089f026e5bced2ab91800dadb707767e5414671bbae1ce"), listOf(SequenceBlock(2, "F", listOf())), listOf(SequenceEdit(2, "F")), emptyList()),
    "novena-a-san-juan-bosco|en" to ReviewedSequence(setOf("bd581d612ded132bf436cceea510ff10c411a961465bba46799d55c4d7514e0d"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-juan-bosco|pt" to ReviewedSequence(setOf("0221f1c4e1909085f14daa3c9d62a806f2a8a8158a5fa72c71265543f136fe00"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-sebastian|es" to ReviewedSequence(setOf("0783df9766a95f6802d1a1cd379a22b8ce45467794c9cf08f4b449f49f16b609", "41aedafdcd3a5c615f9f98081ddf822e6ddb79ad065142920bc7a7218edbef8a", "48fccd6455a24f32c2e9b6d3fa741042a9c94d7b31af4d6e02f108e75f0e5be8", "6842f3fd3fddc7822395c23cf7ee88e5064d655319a9b66913e14828bb1932bd", "6b4cf1d60b3cfd9931f42d446c0a53a5087a8365620f71cd86907c0a6d0fc3f6", "6c64a5f94c388bdd64c4cc6519320c457493d0eeeb119748e617dbf6540110cc", "7b354f9ff2c6696190e460a2b168e2252431725547d16e0026ed2a88bd7aa977", "b9ea7690880375c396c39e895e4a1d4da503399fea726ec53144bb7a42b4a237", "efb2be2034c70e49e6c5a80527f3490f9ee0a5b5b190d7024f8586d26807ceda", "bd9a4cad19777ac76bacb221f37972fde71c7707d2be94a6a414e9d5a630b695"), listOf(SequenceBlock(6, "FHFHFHFHFH", listOf(7, 8, 9, 10, 11, 12, 13, 14, 15, 16))), emptyList(), emptyList()),
    "novena-a-san-sebastian|en" to ReviewedSequence(setOf("0b610226dd3d21891b3cd6379d2f4afb9d451f1dc9757a3f0e6b4b1aa5adc808", "29cb9ac0b2cab78226a8f291792622c4da6a427b1a07da15472b61f63226bff8", "447db201cd60b475b4b724820f4fbf7681cbe57261f1461aad363d1dd11b2cf0", "63055b67f654a2ad98f26c745a24abb75c41f0d337a74534a84691c1599752a7", "56d88f24c50aa0c5d49f158b240d557d5fce742c19dce93e780ea3c587fddcb2", "7dc0e3ae261e9c10a43277c1bba9f71d2006ce2404def52e0e16bb9ebea724fb", "871541a9fb27a15fcc3615c6e752098d7f22352d1676ebbba6dcb8faa7c522ab", "b5e0d07ff559753530d36607704c455250f2258b86537b9fbf16036d552b13c8", "d1c58c742ef8a3fd33caa40d5cd259888c7bc1e1eee2273f15e656b73c4bdd68", "f3b3f615942c01d68068cab7e07e88c838d41a0b8ba9986e08cd81322e34b3d5"), listOf(SequenceBlock(6, "FHFHFHFHFH", listOf(7, 8, 9, 10, 11, 12, 13, 14, 15, 16))), emptyList(), emptyList()),
    "novena-a-san-sebastian|pt" to ReviewedSequence(setOf("1f34fd03db34f5d84e0347ec091525ff2b86a698fbc3890e566754aea8de3f8f", "316cdae7e743551ed7d387ee1df7659998e55afebe29bb7769ad537faf164207", "4882a49d9fa7a6e767c4f215575384b332bd39856bbc47955c5f4f464637ae8f", "b005ca4e7a7963deb758e1032c37b40ab5323b74f1d499d8fa267658af6e8c30", "b6abbfb311d8db7b166e17e25671f2d3bb9a42ba3d14975d8d885bf47fffa1eb", "c9b842ec9bed365bb823d7ddf4ca65a140e76192d46966263bbf680d43424336", "d4fd0155cc010b3c07316f44c75f707f80d2b5c2d0381dfc27764366c678a742", "9c7d481b5ac406476a62b42bb4a314093ea344e439314e0a4831bd2c98b157df", "dd0430c5196205eca25a86b0b87000dd65399d2aa887a7b910330b6c0a0971eb", "e6f1ebe54b4f2a94a3d98af555a6e814b65dc635c4df73e8dd484fe921641f7f"), listOf(SequenceBlock(6, "FHFHFHFHFH", listOf(7, 8, 9, 10, 11, 12, 13, 14, 15, 16))), emptyList(), emptyList()),
    "novena-a-santa-liduvina|es" to ReviewedSequence(setOf("7cfa46237675888babe6f9df6e0f40c66ab6249a23d3535d212fae54c18ffe13"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-liduvina|en" to ReviewedSequence(setOf("c28e0fe7646923a25d6b434250e529b63b0c7b11ba3b95afb5cb8785b55f831b"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-liduvina|pt" to ReviewedSequence(setOf("3121a5a9014090d1aad0ba53196d2aaea1d64d9c70608d748fe1cb7c9388e6da"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-margarita-de-castello|es" to ReviewedSequence(setOf("79781b715a0976dd64faf0c79cfea27f145fcb2558cc4705f00defcb8fcec50b"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-margarita-de-castello|en" to ReviewedSequence(setOf("dddfd7832fba427b0f5bfd4657abc76d81e05413b0bb4267d0d12ec406669066"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-margarita-de-castello|pt" to ReviewedSequence(setOf("858fb1b4f2604af4afb76df3e578e3bca91fa9c932f8de405d0aeef58ac124ff"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-al-corazon-sagrado-de-jesus|pt" to ReviewedSequence(setOf("235165b9d4f85ac15adc623fda6196e49bafde0f518fc823213886d5350b867f", "25bfe20502cc7f32d28b6844ae79ea7a53433ee23c1c52e277cd2c3a7bbc4195", "27cc27609caf4c5cce2586aca4b70bdf5d64c2dca08e5ea716de48c3599844d2", "55ce97135b88745450b5d014941d154abd99f805120542e16c3212342fb767eb", "58e51fad79f9ff2ac42e3dd0a4554ecee96ea48a52aece52a9a4904cb74b1172", "b3426aea0b2602b431acdc3771617d90a303f32dbcdd615cabca02f7f821ccc8", "91f5d28a649eb479d585a03c5f9804f090115c9e98056f47fc40e5a706487e1d", "c79e08094f1ece59cd30495390c922a1dc43d3775b9bfc2592d0cf23d4d44113", "f0df7fe65ba6abbd762000c922731601d90dacecb0a9bb85b7ea62103ceb5e13"), listOf(SequenceBlock(7, "FHFHFH", listOf(8, 9, 10, 11, 12, 13))), emptyList(), emptyList()),
    "novena-de-los-siete-dolores-y-gozos-de-san-jose|es" to ReviewedSequence(setOf("298e0bfb41d5d0655ad218fd88cf680b904553f7fb588821acfad3152773bdbf"), listOf(SequenceBlock(4, "FHG", listOf(5, 6, 7)), SequenceBlock(9, "FHG", listOf(10, 11, 12)), SequenceBlock(14, "FHG", listOf(15, 16, 17)), SequenceBlock(19, "FHG", listOf(20, 21, 22)), SequenceBlock(24, "FHG", listOf(25, 26, 27)), SequenceBlock(29, "FHG", listOf(30, 31, 32)), SequenceBlock(34, "FHG", listOf(35, 36, 37))), listOf(), emptyList()),
    "novena-de-los-siete-dolores-y-gozos-de-san-jose|en" to ReviewedSequence(setOf("19bbc8d124c250abe1948ed2d69bc50ab9da24b0b842a48767f3da482a8893d2"), listOf(SequenceBlock(4, "FHG", listOf(5, 6, 7)), SequenceBlock(9, "FHG", listOf(10, 11, 12)), SequenceBlock(14, "FHG", listOf(15, 16, 17)), SequenceBlock(19, "FHG", listOf(20, 21, 22)), SequenceBlock(25, "FHG", listOf(26, 27, 28)), SequenceBlock(30, "FHG", listOf(31, 32, 33)), SequenceBlock(35, "FHG", listOf(36, 37, 38))), listOf(), emptyList()),
    "novena-de-los-siete-dolores-y-gozos-de-san-jose|pt" to ReviewedSequence(setOf("eaa63272d90d47ac44391d46b4e89b3009de914a633b8a2e84aa59a90da61d9d"), listOf(SequenceBlock(4, "FHG", listOf(5, 6, 7)), SequenceBlock(9, "FHG", listOf(10, 11, 12)), SequenceBlock(14, "FHG", listOf(15, 16, 17)), SequenceBlock(19, "FHG", listOf(20, 21, 22)), SequenceBlock(24, "FHG", listOf(25, 26, 27)), SequenceBlock(29, "FHG", listOf(30, 31, 32)), SequenceBlock(34, "FHG", listOf(35, 36, 37))), listOf(), emptyList()),
    "novena-a-sao-benedito|pt" to ReviewedSequence(setOf("1c1dd4934dae79712b7e655b6aa22aba26a301cd4a04b28d2e4e26afefe44513", "22456f949eb522e59d8bdbee3105e375090e76348be0f8296b84f0020df55fd2", "55c306737279eabf6ab3153d6d80514a6a2a6a4c4430f52e6d0451193efdc1b6", "5d3cac582cb5bb1f51fd5724399b84b2e663223120578f669587980cc0c2b4ad", "7ef02748db7d4877c77d72076d50548efbf9e874ea9397c519760354d6b7a7bb", "94da34f41ffcedcaf57b54a5ac45834ec49e8da19e4b8f1504ed10c6c8e1b68e", "c9e48c8090a8bcde9d99f61ec97722e228ddedcabeb76a68d972d597f54d4495", "d8e836b99370e937fc9e092494815eea87346bdacb85695c608e5ed5b6254d67", "ef9b9e34342b88a66e94faf7799ceb09baded38cc430e894fb7bbfe4ff888a49"), listOf(SequenceBlock(-13, "FFF", listOf(-12, -11, -10))), listOf(), emptyList()),
)

// Only the doxology is unambiguously named and placed in these historical bodies.
// The mixed opening group and the nine closing Ave Marias are kept as rubrics.
private const val atochaId = "novena-al-santo-nino-de-atocha"
private val atochaGloryFromEnd = mapOf(
    "es" to mapOf(
        "92c45305bbb4abe161208e6c75efb371a0e00ad83005aed6bbfbc43065f31f5e" to 7,
        "a779d5c06af6ae9b38b8924a416e8cb76c1c3398c496a57b57f15c0f57b20595" to 7,
        "e7af0f7a9f3768dfd38792457f50af4490c74e848d75c4837a8483c55a6e7439" to 7,
        "54f8e76e0d35c12042b26521e69f4c8e658125a897fdf98fe116f987ae2e9794" to 8,
        "56138bbc1ac76f67fc08ec024af1c939879e789ded79d31fb0e6c2123e320481" to 8,
        "c8062e3ea90cdd37bf68e735afe4fe775fdeb195fc850e0285f951c1117ff973" to 8,
        "faaace931a11cd9849a31ab7b369ded0812cc2790be9ddc1d0ea1ef25b714b9c" to 8,
    ),
    "en" to mapOf(
        "4d1e77e1105104133bff979d385b5d828345ee42d8fea8ebeb4e0189bab93975" to 7,
        "5b08560907fee9c9943297c54de3619928498423e1bf3a12e1b6e49385a154dd" to 7,
        "f7cb457ab2644e79c0c86a291c952f75fd16c38ab6f0c278fcbf6b54dee49bed" to 7,
        "1a3701b0948609517cb45374797964c0b1cf04a79f27459657e33280564d30ae" to 8,
        "22c5dad1d0890c1937b262678d2326abbc798b54a00355bd8a63fa6fc5ad7acc" to 8,
        "cdecfd37d4da12053e917fff595577fdf45b25cf74849853fe51a6a57ce7c4b8" to 8,
        "e14883193d4007dcf2ac770bde4a6c939c044063a7e217a52014e1fe2c6f4cf3" to 8,
    ),
    "pt" to mapOf(
        "0938a12f71184264236521c8cb6a9aff792620a870b95b9fa133f4045cb6cfc9" to 7,
        "ce148079b532a739aed882fdb08c1911727a0f0396fdcba9482aff8980fdae9f" to 7,
        "eefd51ba8b70aadd0498804928dabdc212d3ba4153b7ce64dc26d67a6c67eb76" to 7,
        "04fa52fedabccd164229ca4d63c9dce632df8e62fbbfc74a8337dba945fc6fc1" to 8,
        "59f85a3d443b6ff02ddea6c0fc480003368a7d06fbc9d783abfdaab41a9812c1" to 8,
        "8186913cb46200d7c98a92d245a16b3f294301557e96c12d17187ffad5628348" to 8,
        "8a0a8bd0881c777024e37e818891d4cf72b0deac77fdc87a72f0ccb211b61fb4" to 8,
    ),
)

internal fun hasLot61Sequence(id: String, language: AppLanguage): Boolean =
    id == atochaId || lot61Sequences.containsKey(id + "|" + language.code)

internal fun lot61Sequence(id: String, language: AppLanguage, paragraphs: List<String>): ReviewedSequence? {
    if (id == atochaId) {
        val hash = reviewedBodyFingerprint(paragraphs)
        val fromEnd = atochaGloryFromEnd[language.code]?.get(hash) ?: return null
        val at = paragraphs.size - fromEnd
        return ReviewedSequence(setOf(hash), listOf(SequenceBlock(at, "G", emptyList())),
            listOf(SequenceEdit(at, "G")), emptyList())
    }
    val rule = lot61Sequences[id + "|" + language.code]?.takeIf { reviewedBodyFingerprint(paragraphs) in it.hashes } ?: return null
    fun resolve(i: Int) = if (i < 0) paragraphs.size + i else i
    return rule.copy(blocks = rule.blocks.map { it.copy(at = resolve(it.at), written = it.written.map(::resolve)) })
}
