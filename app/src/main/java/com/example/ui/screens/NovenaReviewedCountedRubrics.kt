package com.example.ui.screens

import com.example.data.models.AppLanguage

// Exact body and position, including legacy single rubrics.
private data class CountedRubric(val at: Int, val anchor: String, val kind: String, val hashes: Set<String>)

private val countedRubrics = mapOf(
    "novena-a-la-inmaculada-concepcion|pt" to CountedRubric(14, "Rezar três Ave-Marias.", "hail", setOf(
        "c80f016abfbc00b46897094e0c0326256dd10bb9ec9d9cbbd6a930af3d96a463",
        "71a1483fd119f11a76f7f0466eeae55937191a86e0d2427c222746601de8ab1c",
        "49fbd2af426a305e5a3b4009f0aa718f9eb1eb0f398dbbeee54647fb88618628",
        "5afeaf7938a075782398755a9ae002a9495c083bf8dad4a65c08b0c056e156d9",
        "ac43889adca9b186effe4864f847670addbfd48807a4b53b1ae814c3aabfb9ed",
        "d9f474c201221ff779376d8502ddcae337191d8913f539fb1c90a9738d0e1136",
        "012eb2a48cc7813b648b9fd92777971f6596b2f5ef742fad6e01815b286e0b89",
        "a073f6ce0ca3bc84a4ea1874b2933933173878ab5bc1520cf2f57cb1020a5021",
        "26b406ead67cdff437f2cf464e46a208d907230e9c8c49a1fbabe54255588bb3",
    )),
    "novena-a-la-virgen-de-los-dolores|es" to CountedRubric(12, "Rezar tres avemarías.", "hail", setOf(
        "d9d12a1fd435d95751d2b05929e0601ceac65bac02ebe9e1bb0cf700fbec40f7",
        "8ff573380e219125d3bc2069c0302fde68e435c931174f3e405ca3e2f798ff03",
        "07f8c78049771daa44a4dde17481a9098d8cf24076f693eb0d1a461f77da905e",
        "7c54deefe1ae6d5643a3f082cce97252f76f3a86ad83a8a37ac34535a414c971",
        "8a300e08a7a4631b299d640872dfe23b4514a8667e90a38b722bf21f855a83e7",
        "0eeda784365cc6bc7ae4244c52f61c167b825200b441972d204dd52defb912d3",
        "ef2cc68731a9e8bc5af5ed8b3f5478e144c5aa8ca48d75a8eb26381b306a0384",
        "c24def5027e05dde917c580808e39a1e3656e1c60676230bb34338ce45c60376",
        "e7cc7e2c70238917c7e46d29f05ae4228a2c690364047402448aeda6a82b4849",
    )),
    "novena-a-nuestra-senora-de-las-gracias|pt" to CountedRubric(7, "Rezar três Ave-Marias.", "hail", setOf(
        "ed3d228d14794363f9b4a445e3b07ed126ba0f227ae3bdbf4e357ac63cc2dba7",
        "24ebada5795487ac0e57da3a48381e1b38d35515f5e592e798573649dac4b0aa",
        "8390531c1ce11208952f7db44edd447055dc1920914a5dfb4225c7eacc5cecbf",
        "b2966ed1ecd668d361ef42bd8a0466ec09bbfbc016850177f38abc8ef43a4575",
        "1c365788410204071992e5c04e571a7899b06a00d1df9a465b43ad18a4c4fcf6",
        "0f6fc1a7aa407fa2529465ab944dbd0d1d6dbbb3c95bb24e17e33e328dea73b3",
        "e218258ace18bc7e9dfef9386a1724b06d38417d2e897d628d63771c43ecb33a",
        "9631d59db7d609fc34ff6b7f141bdaf2a990ea492ae9e99e0aaad4a485dbf2aa",
        "9fc51bd99cb9e3552dbe895634723a4a9667a9748f67ade4c1a96dd1af8e2d56",
    )),
    "novena-a-san-rafael-arcangel|es" to CountedRubric(8, "Aquí se rezan tres Padre nuestros y tres Ave Marías.", "fatherHail", setOf(
        "8e2055be15049f30ead6e64ec28041468fa6c37ba2077f77eabff1f6d424809e",
        "68b51e5c0fd19d95e141d798532e1e180ba47c52cd267739ca998246be7887ae",
        "ade632aa6d003c029fab9cb722d795fb97d44b76d673189022bf9037d542195c",
        "458bbd8fe67a9d1f80cc2f0145fc5963af1a785d5238a36ce418a4e5e59d3e48",
        "78a962ad38d13a797e330187be6d447ff879f39672ca36b21ae199d4c3c902bf",
        "fa57287a5611f3343a665391fda1437fca8878bd69896c8a1ec8521b4cce6957",
        "cbcfbff35b34d151186360b4288e6826702b8aae9e718fba9e77fd2e34627c7e",
        "689a1c92b64016e374d46bb56f8be9cfd7cfc2cce361244c3eff080aab82f0f2",
        "f7d3c6ae313ac3330115bfa3eea3b137fb37766a7b006745dab4db4b80c0d77a",
    )),
    "novena-a-santa-teresa-de-avila|en" to CountedRubric(4, "Say one Our Father, Hail Mary and Glory be.", "cycle", setOf(
        "348d1a00b5bf5cf2c1827fd534cea466f30b4199661f112178b03763b663b9bc",
        "7e4f3b83a44192861e9031df55bcb10447719ecb4ec86d17536b1932cac1c362",
        "e4a7043233e3a1ca9e7a76271540f0aa7892fba5aae9a60a52876d52bdc8e715",
        "29cbfcbd48f822a62bca316542e749d5a9ed0d2d3c5dfe7de60eb6195faa6754",
        "5ea54ecb6520f15ad145970d6cfe8dfbd0f1db0fbd52d5eaf783a59a16211487",
        "883cdf466fc1f3fffb811c57998df1dd6a9b32103620ad88bbef8c93cefb8aa0",
        "a92ccf26e1530e33ac0a2fa6a407ee15ef59dec4fef7334334d79379c777cbe5",
        "c7b9f8098c1061294d9ddba53e4ae90b40a84b7bacd35834b201535e8e881999",
        "fecaedaa20ff1cb5ee888fc0abb5ac5e01fbcd3903633e548a2f48e43f5be374",
    )),
    "novena-a-santa-teresa-de-avila|pt" to CountedRubric(4, "Reze um Pai-Nosso, uma Ave-Maria e um Glória ao Pai.", "cycle", setOf(
        "84e011abc64e1bedb565435a8f6568559c3507500a0056b9c36cd338d3715331",
        "77d9e234013058603de24459d3716cf21194fc777092b07b95ae750b47789f4e",
        "894487960fd12fe424f01c986b9d52403e8558ba9fa1f242e8f2c658fb7bef79",
        "017fa72221debb962e8625143438fbc9feb66eaf19ec95c587dbb1f049238c78",
        "004fed539a5a7cb37b80df966f913f5b73b64807b6581d55187e716481627938",
        "f9d9c9f37aacdc01b7d12490f83f8af9af1fb014d30ebc327f55ae47c7add39f",
        "7c97edd8019707dbe5ff9274202dabf7e373cfef478b622ca182710d76f96589",
        "4af98d8baea09d414880f929b76b969e575326dbf5c3a056ef7c2060af260165",
        "35fbdafc85e34672cb89c28f8622633b9f1e8c91a7170d4ef833c823ccdb7bea",
    )),
)

internal fun reviewedCountedRubric(id: String, language: AppLanguage, paragraphs: List<String>, pn: String, am: String, gl: String): List<NovenaCountBlock> {
    val rule = countedRubrics[id + "|" + language.code] ?: return emptyList()
    if (reviewedBodyFingerprint(paragraphs) !in rule.hashes || paragraphs.getOrNull(rule.at) != rule.anchor || paragraphs.count { it == rule.anchor } != 1) return emptyList()
    val steps = when (rule.kind) {
        "hail" -> List(3) { am }
        "fatherHail" -> List(3) { pn } + List(3) { am }
        "cycle" -> listOf(pn, am, gl)
        else -> return emptyList()
    }
    return listOf(NovenaCountBlock(rule.at, steps))
}
