package com.example.ui.screens

import com.example.data.models.AppLanguage

internal const val KNOTS_NOVENA_ID = "novena-a-maria-desatanudos"

// Lot 67: complete reviewed local bodies, not inferred from a matching rubric.
private val knotsBodies = mapOf(
    "es" to setOf("0bc8d65cd117f363412fdaac250999570f332ed97ac180dc9501ff676f0a5f3b", "1523e223fbb418ec900858cd4f5381a16d79d2fccf029a8f9089ed9d5e4e1870", "acd4a03611636e2385683cf62039eb4877f250f3e25cb42d2730c5f8a7f9dcac", "b34405f97826b0b49387bca0a718c2ab7b8fd65ea89fc20d79205624d82fc0d2", "b8c26c9adfadc7c3129f27b16b0e70becad1c0f071bf93ff0498e6471e1f615a", "c61943f1c79c6a49c9bc0baa9a92b9dae03a24fc0f05869f3b330b4feefdb1e3", "d447d49683defc922be75d4b6a032103715a1eb309695a4549fbcaef98af132a", "d53711c163910294f9ee1f32e05b6068f18f80fb35a30d99b3b5563d71532736", "e856103f62834c9a70a82676bb58e054ffb0e109f30d52a596be5be99cccea32"),
    "en" to setOf("03d9e11a5bf31ac7e46f6b09156320db7025dfa5e5d9fe0e53372d0687d05b58", "15874a0056347b332bfde8affbb82e94c0b5969f7bd4288e981579ad69ec5ce4", "27a0605c9a3aa6aa68cc3f2e4553f3871f5b18252c92f635f3040a11b7f20262", "3cde6cf523015d88b37625e07a3a52dc4034c1d1482be2a6d3d3dbcc7e0d7d02", "4d5ffbb4297aec807b3ad93ba53973e222b85ac576eaeeef5adb8adf1a0ba986", "65f10a3acca4abd81a8b9e8202b35490651d7178b5263795819a0d4b4c73834a", "8106a0a27746145550b3e7afbc18a54dc1a1ea442c0990d0fe38f6c317b6e0e5", "8264227b25cf8002890bbf000ff8c8796997f5778e48fac45a49824d04a744b5", "c75068294664b2c3c8c54e5f774f27a0fbc5dde5648eadfa669cb2bb5c926283"),
    "pt" to setOf("270a2c786a925684064402643f87a00abc64982bd7fbf384fbab681a083607da", "2d95a8d260df7fa4d44fa99ce8bb03a0c9dad4a59b14c47bc03cb32508a7c624", "5698ffa30c976cef76cfc60f2d4f7ad99e13c43813c95607f27c0d8df892d1be", "588efd41e09c7ed22b71f38f7c09a567aaeaaaea35fb0c1665bee9a11b97c2d9", "592e8551eea3b208c2128e83f1e924aa07773275cc8169796cc18a7662f2013c", "844bb39b3be41e4f37eb8faa3b93d7d17b829bc0f22e4da99ad2d105139aed3a", "8d65df3531c835f5bf1af4f5f34d6d317b8ed582a198a6d51285298dae8a2b5e", "b67a3b6c8a7383ee8a3bdbe9a8abb5d3c07c1a70897001a936367b6de06653f6", "fe9efadfeb0c5e5c8f162de882bfbbab8192d0e0190d6c0b5438fd1773d4222b"),
)

internal fun acceptsKnotsRosaryBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean {
    if (id != KNOTS_NOVENA_ID || paragraphs.size != 17) return false
    return reviewedBodyFingerprint(paragraphs) in (knotsBodies[language.code] ?: return false)
}
