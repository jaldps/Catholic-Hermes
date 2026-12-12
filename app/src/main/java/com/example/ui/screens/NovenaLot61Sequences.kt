package com.example.ui.screens

import com.example.data.models.AppLanguage

// Lot 61: exact local bodies, including previously unguarded written cycles.
private val lot61Sequences = mapOf(
    "novena-a-san-ignacio-de-loyola|en" to ReviewedSequence(setOf("d31424dca4f39cab32853ba664a07d65d8e9ea91e36243f393dcf2ca5171e0f0"), listOf(SequenceBlock(2, "F", listOf())), listOf(SequenceEdit(2, "F")), emptyList()),
    "novena-a-san-ignacio-de-loyola|pt" to ReviewedSequence(setOf("51db61621e61980232089f026e5bced2ab91800dadb707767e5414671bbae1ce"), listOf(SequenceBlock(2, "F", listOf())), listOf(SequenceEdit(2, "F")), emptyList()),
    "novena-a-san-juan-bosco|en" to ReviewedSequence(setOf("bd581d612ded132bf436cceea510ff10c411a961465bba46799d55c4d7514e0d"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-juan-bosco|pt" to ReviewedSequence(setOf("0221f1c4e1909085f14daa3c9d62a806f2a8a8158a5fa72c71265543f136fe00"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-sebastian|es" to ReviewedSequence(setOf("6794dc3b76d19acc14130782eeaef023f21a2284f6fea3a7d769d9d42bd8ed85"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-sebastian|en" to ReviewedSequence(setOf("413dd7d2122e144d10f21cc29674835621c074ca05eec1aef24737a594afc336"), listOf(SequenceBlock(5, "FHG", listOf(6, 7, 8))), listOf(), emptyList()),
    "novena-a-san-sebastian|pt" to ReviewedSequence(setOf("2e4cf4cbe6dcbcd7d9fbfd5b7fe2e49b2bb99eb6ce5c3d71044bc8934ac6208b"), listOf(SequenceBlock(11, "FHG", listOf())), listOf(SequenceEdit(11, "FHG")), emptyList()),
    "novena-a-santa-liduvina|es" to ReviewedSequence(setOf("7cfa46237675888babe6f9df6e0f40c66ab6249a23d3535d212fae54c18ffe13"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-liduvina|en" to ReviewedSequence(setOf("c28e0fe7646923a25d6b434250e529b63b0c7b11ba3b95afb5cb8785b55f831b"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-liduvina|pt" to ReviewedSequence(setOf("3121a5a9014090d1aad0ba53196d2aaea1d64d9c70608d748fe1cb7c9388e6da"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-margarita-de-castello|es" to ReviewedSequence(setOf("79781b715a0976dd64faf0c79cfea27f145fcb2558cc4705f00defcb8fcec50b"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-margarita-de-castello|en" to ReviewedSequence(setOf("dddfd7832fba427b0f5bfd4657abc76d81e05413b0bb4267d0d12ec406669066"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-a-santa-margarita-de-castello|pt" to ReviewedSequence(setOf("858fb1b4f2604af4afb76df3e578e3bca91fa9c932f8de405d0aeef58ac124ff"), listOf(SequenceBlock(7, "FHG", listOf(8, 9, 10))), listOf(), emptyList()),
    "novena-al-corazon-sagrado-de-jesus|pt" to ReviewedSequence(setOf("be17902e365b96acc78a1709b5edb1ff27e3e9fea3c0cab92758b3ece5fedf91"), listOf(SequenceBlock(7, "FHG", listOf())), listOf(SequenceEdit(7, "FHG")), emptyList()),
    "novena-de-los-siete-dolores-y-gozos-de-san-jose|es" to ReviewedSequence(setOf("298e0bfb41d5d0655ad218fd88cf680b904553f7fb588821acfad3152773bdbf"), listOf(SequenceBlock(4, "FHG", listOf(5, 6, 7)), SequenceBlock(9, "FHG", listOf(10, 11, 12)), SequenceBlock(14, "FHG", listOf(15, 16, 17)), SequenceBlock(19, "FHG", listOf(20, 21, 22)), SequenceBlock(24, "FHG", listOf(25, 26, 27)), SequenceBlock(29, "FHG", listOf(30, 31, 32)), SequenceBlock(34, "FHG", listOf(35, 36, 37))), listOf(), emptyList()),
    "novena-de-los-siete-dolores-y-gozos-de-san-jose|en" to ReviewedSequence(setOf("19bbc8d124c250abe1948ed2d69bc50ab9da24b0b842a48767f3da482a8893d2"), listOf(SequenceBlock(4, "FHG", listOf(5, 6, 7)), SequenceBlock(9, "FHG", listOf(10, 11, 12)), SequenceBlock(14, "FHG", listOf(15, 16, 17)), SequenceBlock(19, "FHG", listOf(20, 21, 22)), SequenceBlock(25, "FHG", listOf(26, 27, 28)), SequenceBlock(30, "FHG", listOf(31, 32, 33)), SequenceBlock(35, "FHG", listOf(36, 37, 38))), listOf(), emptyList()),
    "novena-de-los-siete-dolores-y-gozos-de-san-jose|pt" to ReviewedSequence(setOf("eaa63272d90d47ac44391d46b4e89b3009de914a633b8a2e84aa59a90da61d9d"), listOf(SequenceBlock(4, "FHG", listOf(5, 6, 7)), SequenceBlock(9, "FHG", listOf(10, 11, 12)), SequenceBlock(14, "FHG", listOf(15, 16, 17)), SequenceBlock(19, "FHG", listOf(20, 21, 22)), SequenceBlock(24, "FHG", listOf(25, 26, 27)), SequenceBlock(29, "FHG", listOf(30, 31, 32)), SequenceBlock(34, "FHG", listOf(35, 36, 37))), listOf(), emptyList()),
    "novena-a-sao-benedito|pt" to ReviewedSequence(setOf("1c1dd4934dae79712b7e655b6aa22aba26a301cd4a04b28d2e4e26afefe44513", "22456f949eb522e59d8bdbee3105e375090e76348be0f8296b84f0020df55fd2", "55c306737279eabf6ab3153d6d80514a6a2a6a4c4430f52e6d0451193efdc1b6", "5d3cac582cb5bb1f51fd5724399b84b2e663223120578f669587980cc0c2b4ad", "7ef02748db7d4877c77d72076d50548efbf9e874ea9397c519760354d6b7a7bb", "94da34f41ffcedcaf57b54a5ac45834ec49e8da19e4b8f1504ed10c6c8e1b68e", "c9e48c8090a8bcde9d99f61ec97722e228ddedcabeb76a68d972d597f54d4495", "d8e836b99370e937fc9e092494815eea87346bdacb85695c608e5ed5b6254d67", "ef9b9e34342b88a66e94faf7799ceb09baded38cc430e894fb7bbfe4ff888a49"), listOf(SequenceBlock(-13, "FFF", listOf(-12, -11, -10))), listOf(), emptyList()),
)

internal fun hasLot61Sequence(id: String, language: AppLanguage): Boolean =
    lot61Sequences.containsKey(id + "|" + language.code)

internal fun lot61Sequence(id: String, language: AppLanguage, paragraphs: List<String>): ReviewedSequence? {
    val rule = lot61Sequences[id + "|" + language.code]?.takeIf { reviewedBodyFingerprint(paragraphs) in it.hashes } ?: return null
    fun resolve(i: Int) = if (i < 0) paragraphs.size + i else i
    return rule.copy(blocks = rule.blocks.map { it.copy(at = resolve(it.at), written = it.written.map(::resolve)) })
}
