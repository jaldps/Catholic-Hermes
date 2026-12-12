package com.example.ui.screens

import com.example.data.models.AppLanguage

// Exact catalog bodies; the displayed and shared text is never modified.
internal data class ReviewedEditorialRitual(val attribution: Int, val hailRubric: Int?)

private val reviewedEditorialRituals = mapOf(
    "novena-a-san-josemaria-escriva|es" to mapOf(
        "a25257928c13d61156bd97842d85e123e9a4b3ffb1d638b557454f0d2dc7205e" to ReviewedEditorialRitual(8, null),
        "856904cf4f7a2d57fb6f8f8760e72328af45e140a7d26e27399d909e08971340" to ReviewedEditorialRitual(8, null),
        "de1bcdf2deb158ff0c8727795d2d5f96e2ffbef88aabd1c86053b0ed46d46668" to ReviewedEditorialRitual(8, null),
        "babdc56a61ea655c32216044f6aeaa2c51b64b87120a16a998b5d2df853e4684" to ReviewedEditorialRitual(8, null),
        "ab2a85c43af4bf98afc392401b77b9bcb80f2f108da7ed62ae2e5e25011cdfbc" to ReviewedEditorialRitual(8, null),
        "f38b7e090131d6e44864aa6b676108749daa2c6c70a0e6b9a6c94a92720fb9b2" to ReviewedEditorialRitual(8, null),
        "0f46baa1de4fae9ecbccdf68021fbb4d27d46e38e486211854bf50b51232f5fa" to ReviewedEditorialRitual(8, null),
        "3a902d89e49eb56a6d482f0938e09d75cf763b6fc37a4f552c8f3112574e9322" to ReviewedEditorialRitual(8, null),
        "8cd5f7bea667fdda2f1763f07acdbce8e9021cda935454930936f93fc935bec9" to ReviewedEditorialRitual(8, null),
    ),
    "novena-a-san-josemaria-escriva|en" to mapOf(
        "0c71f8aed21aa8a62cb0d8616afacdf46b2ebb5880cc9fd0266319faaf2824c7" to ReviewedEditorialRitual(8, null),
        "97755546a657c21e72616ec31b7d56872cb721a95f17fda0472b33460b956599" to ReviewedEditorialRitual(8, null),
        "ccb1ec0eaa38a9cf377fe061ba40a9db29cb1fa8bfe12452f2df96ebb4d20e9f" to ReviewedEditorialRitual(8, null),
        "1c75e48d698f39caddc64e904638fdd5301800900c502dd691e23e2acf4fcbe4" to ReviewedEditorialRitual(8, null),
        "9133aa84e364942149800dfdc358217ef22b1aa044c8eeb438258a663e34eaba" to ReviewedEditorialRitual(8, null),
        "b1426f5e6e9048baecf42e1f9b75d6086faa741b72e0cbf7b872877b8af79ef6" to ReviewedEditorialRitual(8, null),
        "a03cce57d6fb121250ab2b6e7135834d06419a1fe9454a41e288023ac6d4ec68" to ReviewedEditorialRitual(8, null),
        "7694ba31f8a2e2f3090017406d272149d371397066fc058532615383fc642d83" to ReviewedEditorialRitual(8, null),
        "4f58f63e419c861578c449b3a95f681b81255493192f3fa63c281f66e9d60299" to ReviewedEditorialRitual(8, null),
    ),
    "novena-a-san-josemaria-escriva|pt" to mapOf(
        "9b57c7215130beecb3f721e47bdd84416d1f3251e3de5d68e2ec8f7d2f393234" to ReviewedEditorialRitual(8, null),
        "f44543ea37ae01ebe134f877adc90ba8523b4eff54b52e10e360f48c41658cbc" to ReviewedEditorialRitual(8, null),
        "370a34bd5072a97951e5e1ab75108d692d96d9d83aca570dbd45e346c6557aab" to ReviewedEditorialRitual(8, null),
        "2a9128ff64d771cb993f081a25c89aa15bcf3b7bc4f305486010c2c1522e8d3e" to ReviewedEditorialRitual(8, null),
        "f2f54889b3a736304141d78bf68b87fe50f192c3e926759fb6d47e152e6f7b9b" to ReviewedEditorialRitual(8, null),
        "55c9d9ac9119444bf4be1862cd386c59bc294b262adb6ccd53a19c05ab5a5414" to ReviewedEditorialRitual(8, null),
        "4644fa3cea59e32241a4b94a1eeeaa49e8639f902e0c3da869519f40962ee5ba" to ReviewedEditorialRitual(8, null),
        "746a3172bcffdc32c9c63dd715ac44d3fb6632eeb26d5f5fa678eac84ae1df7e" to ReviewedEditorialRitual(8, null),
        "89ff50dc2357e23315fe2ec5553143a3afa35117812d29daef8cad46a52c9a1e" to ReviewedEditorialRitual(8, null),
    ),
    "novena-a-nuestra-senora-de-chiquinquira|es" to mapOf(
        "18cdbe984b87c73b2f18decdf0fa6d6ac9f4826ee4146de78c0f3dd1fbb01546" to ReviewedEditorialRitual(13, 18),
        "af21b79c4ee60c5c3165bd930eaee054649c11680f79fe6364bbadd2449e51cc" to ReviewedEditorialRitual(13, 17),
        "97a762d19ef3b19e8063c949496c7bb7a41da2378036112f3683f5ca5607f6ea" to ReviewedEditorialRitual(13, 19),
        "9d0504068b7baae921066f2658269520093d7d832ccea95e5aa34966f18f0c0e" to ReviewedEditorialRitual(13, 15),
        "a3276e0a2f04ee48883976c5594b74ef18c78250f4b74b50107b2f33c7f00312" to ReviewedEditorialRitual(13, 17),
        "ed44be1bd513ae0f9a55eb64e6d32520db53287fdc441a9b3d821d220980cb4f" to ReviewedEditorialRitual(13, 17),
        "4793289c165bfb8d4a8fb9b72ef76380365c29deb1ee323c8c74e77eb195049d" to ReviewedEditorialRitual(13, 17),
        "89e281b94bcd1e5f0baedbf86c23b6d3b6a890830b80e4265d0bfd05fdfe32a8" to ReviewedEditorialRitual(13, 16),
        "5e3e54aa39d3ad45bb11059d5b8437369b1e0fb023878261f59c9bfac4b729fc" to ReviewedEditorialRitual(13, 19),
    ),
    "novena-a-nuestra-senora-de-chiquinquira|en" to mapOf(
        "ced3ea8a96f6aa8d279fb32dfc7b2a9c98db33b290330cedd295369b7323c3ba" to ReviewedEditorialRitual(13, 18),
        "5ac71e9938054ef2593b993974d275d60b384c914e318fb368b313826692d6ed" to ReviewedEditorialRitual(13, 17),
        "ea5497a2939ca1512b54b303e8e75372714afc2d450056bdc74370d883a08473" to ReviewedEditorialRitual(13, 19),
        "7e6951e4ccf72f5551ac85b2b772fb05f789a065bf771f2b9d102dd8303ea583" to ReviewedEditorialRitual(13, 15),
        "2e754690469c3b98c6d4b76ff3247e1d9cbc898f84ea9afbf4ab962e20e79fc1" to ReviewedEditorialRitual(13, 17),
        "7bdcc85059380027575ae6eb3e9d1578a0d6caee734f4e02a39d7fe0ea92636f" to ReviewedEditorialRitual(13, 17),
        "aad44b971a7ed3dff8a69918d5373e270a03a5adcaef76284caf8650aa36a5f8" to ReviewedEditorialRitual(13, 17),
        "d765c9389ac6b6803a7e49a910ac7960672c474131d34c38c7434ccd3053f819" to ReviewedEditorialRitual(13, 16),
        "ef89b0da08f38f7b79caf563c77a70c5df7c5275d23a24a7ee9d9e2a85cb552d" to ReviewedEditorialRitual(13, 19),
    ),
    "novena-a-nuestra-senora-de-chiquinquira|pt" to mapOf(
        "61b76a5943ed5638d179457c9ab77b2e44e18b9d3da2f7129243a3d5131bb521" to ReviewedEditorialRitual(13, 18),
        "dffc80c4b3aa719abb1b9ff8a0b395bfaf737073648b32764bac130d3190143e" to ReviewedEditorialRitual(13, 17),
        "6b57c35108bb7d38b7911c7ec03edf31f1b7f9ea0873780e389a8c3ffc7925cb" to ReviewedEditorialRitual(13, 19),
        "afff304fc8e7a955e3a727a0ee06cb4c3a770b809eae2528befcec3d5a861ab6" to ReviewedEditorialRitual(13, 15),
        "47c3c7a77de90f2582c17b67b4b2da747bf6c966b26cbbc7f81eac56b8164880" to ReviewedEditorialRitual(13, 17),
        "3132bc8e8f50532d1bb716b799216b9d5a62a264a36dfa936ef5a94655babd70" to ReviewedEditorialRitual(13, 17),
        "424a0c1ce25a7404099589138081d1a876bce1c8121ea6d587a52a99dbb46400" to ReviewedEditorialRitual(13, 17),
        "66c1d2e2328e4dba0de9a149ef3c9c824b658316d836d8909c0951043633f9f8" to ReviewedEditorialRitual(13, 16),
        "d138c7e41132c81be66f87f6b6280e724532c2140a5f3615531c44a964366ee9" to ReviewedEditorialRitual(13, 19),
    ),
)

internal fun reviewedEditorialRitual(id: String, language: AppLanguage, paragraphs: List<String>): ReviewedEditorialRitual? =
    reviewedEditorialRituals[id + "|" + language.code]?.get(reviewedBodyFingerprint(paragraphs))
