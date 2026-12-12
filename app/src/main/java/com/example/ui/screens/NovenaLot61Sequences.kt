package com.example.ui.screens

import com.example.data.models.AppLanguage

// Lot 61: exact local bodies, including previously unguarded written cycles.
private val lot61Sequences = mapOf(
    "novena-a-san-benito-de-nursia|pt" to ReviewedSequence(setOf("f0d309a78f28f900712b9884558ad8e8768f314475adc1cab8697727128db614"), listOf(SequenceBlock(5, "HHH", listOf(6, 7, 8)), SequenceBlock(10, "FHG", listOf(11, 12, 13))), emptyList(), emptyList()),
    "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe|pt" to ReviewedSequence(setOf("43d1c152657cac700fdf40886c251faf8a1d05d257b1e7c36e1fd384fe9047e5"), listOf(SequenceBlock(6, "FHG", listOf(7, 8, 9))), emptyList(), emptyList()),
    "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe|en" to ReviewedSequence(setOf("e26e652f7bbfd79657a2eb9498ae0972fe1c719cf67dc55d27a83ab203fe5096"), listOf(SequenceBlock(6, "FHG", listOf(7, 8, 9))), emptyList(), emptyList()),
    "novena-del-cardenal-burke-a-nuestra-senora-de-guadalupe|es" to ReviewedSequence(setOf("6b0850bec21e98768b18c955697b43b67e9689018012a5f56eb696cb67ed67e5"), listOf(SequenceBlock(6, "FHG", listOf(7, 8, 9))), emptyList(), emptyList()),
    "novena-a-san-ignacio-de-loyola|en" to ReviewedSequence(setOf("d31424dca4f39cab32853ba664a07d65d8e9ea91e36243f393dcf2ca5171e0f0"), listOf(SequenceBlock(2, "F", listOf())), listOf(SequenceEdit(2, "F")), emptyList()),
    "novena-a-san-ignacio-de-loyola|pt" to ReviewedSequence(setOf("51db61621e61980232089f026e5bced2ab91800dadb707767e5414671bbae1ce"), listOf(SequenceBlock(2, "F", listOf())), listOf(SequenceEdit(2, "F")), emptyList()),
    "novena-a-san-juan-bosco|en" to ReviewedSequence(setOf("bd581d612ded132bf436cceea510ff10c411a961465bba46799d55c4d7514e0d"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-juan-bosco|pt" to ReviewedSequence(setOf("0221f1c4e1909085f14daa3c9d62a806f2a8a8158a5fa72c71265543f136fe00"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-sebastian|es" to ReviewedSequence(setOf("6794dc3b76d19acc14130782eeaef023f21a2284f6fea3a7d769d9d42bd8ed85"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-sebastian|en" to ReviewedSequence(setOf("413dd7d2122e144d10f21cc29674835621c074ca05eec1aef24737a594afc336"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-sebastian|pt" to ReviewedSequence(setOf("1f34fd03db34f5d84e0347ec091525ff2b86a698fbc3890e566754aea8de3f8f", "316cdae7e743551ed7d387ee1df7659998e55afebe29bb7769ad537faf164207", "4882a49d9fa7a6e767c4f215575384b332bd39856bbc47955c5f4f464637ae8f", "b005ca4e7a7963deb758e1032c37b40ab5323b74f1d499d8fa267658af6e8c30", "b6abbfb311d8db7b166e17e25671f2d3bb9a42ba3d14975d8d885bf47fffa1eb", "c9b842ec9bed365bb823d7ddf4ca65a140e76192d46966263bbf680d43424336", "d4fd0155cc010b3c07316f44c75f707f80d2b5c2d0381dfc27764366c678a742", "dd0430c5196205eca25a86b0b87000dd65399d2aa887a7b910330b6c0a0971eb", "e6f1ebe54b4f2a94a3d98af555a6e814b65dc635c4df73e8dd484fe921641f7f"), listOf(SequenceBlock(6, "FHFHFHFHFH", listOf(7, 8, 9, 10, 11, 12, 13, 14, 15, 16))), emptyList(), emptyList()),
    "novena-a-santa-liduvina|es" to ReviewedSequence(setOf("7cfa46237675888babe6f9df6e0f40c66ab6249a23d3535d212fae54c18ffe13"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-liduvina|en" to ReviewedSequence(setOf("c28e0fe7646923a25d6b434250e529b63b0c7b11ba3b95afb5cb8785b55f831b"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-liduvina|pt" to ReviewedSequence(setOf("3121a5a9014090d1aad0ba53196d2aaea1d64d9c70608d748fe1cb7c9388e6da"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-margarita-de-castello|es" to ReviewedSequence(setOf("79781b715a0976dd64faf0c79cfea27f145fcb2558cc4705f00defcb8fcec50b"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-margarita-de-castello|en" to ReviewedSequence(setOf("dddfd7832fba427b0f5bfd4657abc76d81e05413b0bb4267d0d12ec406669066"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-margarita-de-castello|pt" to ReviewedSequence(setOf("858fb1b4f2604af4afb76df3e578e3bca91fa9c932f8de405d0aeef58ac124ff"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-al-corazon-sagrado-de-jesus|pt" to ReviewedSequence(setOf("235165b9d4f85ac15adc623fda6196e49bafde0f518fc823213886d5350b867f", "25bfe20502cc7f32d28b6844ae79ea7a53433ee23c1c52e277cd2c3a7bbc4195", "27cc27609caf4c5cce2586aca4b70bdf5d64c2dca08e5ea716de48c3599844d2", "55ce97135b88745450b5d014941d154abd99f805120542e16c3212342fb767eb", "58e51fad79f9ff2ac42e3dd0a4554ecee96ea48a52aece52a9a4904cb74b1172", "87c8ae2681499af361ab11d17071a616038008b6f42cccd651807e487db6d0ef", "91f5d28a649eb479d585a03c5f9804f090115c9e98056f47fc40e5a706487e1d", "c79e08094f1ece59cd30495390c922a1dc43d3775b9bfc2592d0cf23d4d44113", "f0df7fe65ba6abbd762000c922731601d90dacecb0a9bb85b7ea62103ceb5e13"), listOf(SequenceBlock(7, "FHFHFH", listOf(8, 9, 10, 11, 12, 13))), emptyList(), emptyList()),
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
