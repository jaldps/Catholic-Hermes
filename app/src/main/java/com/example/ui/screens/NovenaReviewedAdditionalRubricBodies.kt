package com.example.ui.screens

import com.example.data.models.AppLanguage

// Reviewed complete bodies; the existing rubric and invocation guards remain in force.
private val additionalRubricBodies = mapOf(
    "novena-a-la-virgen-de-fatima|pt" to setOf(
        "f58bc1319d52ff44782d12bccbc7b87a5b5827f8fe2e9a7d0b6ba0f20e030c57",
        "bbdabc6749537ae621d4ace4606282d57221c3bf0e9ee76360d0e732077e56a8",
        "392004feee463d5e4fd2093c197d60b712417949ba9a932ec240d6088e344a50",
        "b4bc3f5de95c1b12efb27520d21cae2c20536f44dc9363ede6ffa5e1680921b3",
        "e0aaeefecb00736af85ef58c2ece509aeb7eac345a0c7f567820868f9af0f178",
        "226a0037e72e5e845f58ccad70264a19e1c3fbebc8d1f6163bc7cd1cdff49e09",
        "86a82887b6d38c7cec257112bb5ee33c753529b315ec83112de6c4d6840cd9f8",
        "18b8c5e2826f7f19b47b575e7fa9daea3ecf5a83894439045fccb46248b69b2a",
        "666f2dc73c54df95731fbcd1d4ac151e8429eb4a2201058344ee4d0300dce9d8",
    ),
    "novena-al-beato-miguel-pro|en" to setOf(
        "44748d205f78e8e7908641cad0c866ff4ba8a428e9b6b16c0411b291c84c7628",
    ),
    "novena-a-nuestra-senora-de-lourdes|es" to setOf(
        "0512ac33e211f00f5ff59429a3db3939908e7f388cdfc00f53676a25b5e35b98",
        "27bd968100904e838f976429a3435dd6a03ff2eefff2630d48e27a4f93bc7a94",
        "33297fc0be55d4b2c7f3c9ce6280c36a6c8db7ed914bfc45df58f97dc732563d",
        "5b916e7511de2e9befce8b5616e77cc821e07d82c1a54741fb0143b142d0043d",
        "543d9550316b8128dbe838e9999a217f97b37aae1a8a7116a61d79b45e9ebf6b",
        "8c5e042d0696fb5d64dd7d619a0211e3730858a9b65ccca90b4aa34128083cd9",
        "682ed20b39efc4bc0c0743acdbcf33510053bd5448c035a31c422be4eda2e35b",
        "0bdff6b5a0ee2f71735653437b3b16ead4c428fce9c8f1eb52d5e62bd7b7ed6b",
        "768282b5fca5724eaa4b0fd89f565dcbdd1aeefb00645a84ad9c70aec4bc2b1e",
    ),
    "novena-a-nuestra-senora-de-lourdes|pt" to setOf(
        "537bd15a0cd2611b5b7297e1ff45d973ba5a9223c0940d8bbd4bf0089aa8a917",
        "15d48ae48d9395e291ce2fe4246192d463d1555277d3910a5ef25a762801a791",
        "56606be73958498dc2428c48469459123bafdefc3bb6936f2c9e104f5c923822",
        "826b8bfc349ceffa83d92a86108958fcad7053b33d712cbd30b4364ae731b4f6",
        "d6ef2009d5677ff0dee42b1207b5a424d617a9c3b014f0d5b90681a2f528e3cc",
        "c58784ffd47e77f7af8d038a7ba3619be02589a79a154fa4d7d212e548e0d1ec",
        "edb88f135d983198186835988938abd5366de13ff6a7e85d3fa1779158347e0c",
        "ef6d17bf632ee01c7f5ec57d6a37630664d1cec5c8843f277d48716d1fc5f980",
        "26bebbf8b9c61698437a68a56f794da211da6e2fb2e972ed4f0210d23f7e7376",
    ),
    "novena-a-nuestra-senora-del-buen-suceso|es" to setOf(
        "34a98ebb9dfc725d02486b50d9af3297a1821299172c7e96f9b1e6020d04e8a8",
    ),
    "novena-a-nuestra-senora-del-buen-suceso|en" to setOf(
        "967a36e52fd54ebf280d68c4d312541dbc656d92479f0f0a9e96d2df517d04dc",
    ),
    "novena-a-nuestra-senora-del-buen-suceso|pt" to setOf(
        "0c1037c0d0ff3408e88dc327907c02495a19429bd2b26b28be3e107004fb4fa4",
    ),
    "novena-a-san-expedito|en" to setOf(
        "b91aaf4ee75d8446459ab084171a1407378e2c11c137e291250f452ff6c43961",
        "55d4dc26ca2c393ec0df223a7a811bf2abd113a82e8873fbeeefbe1023187d10",
        "8f8906d1c29af49a6c7c846322b40acb0d686cad0f9355435472cbe459436a07",
        "316d1cd2f169b23ec651641f4ddfe7ca03e0060e17eddb454abf1a9bb2572b7c",
        "f3dd6759cba3ad095b7d2b93a971981224a3cd1e0debba803aa28e07feb966ce",
        "2fddc5e3ff62d55f92e4871da333a166a32ef13bc1753076d838f6ba235a9403",
        "f38f50c94edcfca6eec5d861ba0dcaf547f082483502959635c131bdb9f34494",
        "9875507067d9fe3d701491fb3c3afa8625f9db125bd40dd1edf5bdc568f1f0b8",
        "8c9c0556aba7f32c5cb1a896190fa6f9a0aa97764ff00a9aac88420ae1fdb769",
    ),
    "novena-a-san-expedito|pt" to setOf(
        "dfc1b08603064168770f34ba10f795efc1308988ccc36b6f195ead5074d494ff",
        "8e1ead92b22e3d2b5aa1b64f56088772931ac7c9ad861f4f5cc4e277f3d82eee",
        "e7cc7b30cb80581f2adfe9992a1a5f5e993ad07192423847030d7c0bb67241ce",
        "c0afe19fc7c7efb5fbefd86a55bc9e2a93fefe2ae3848953dc38fd2a6f3d13b6",
        "90b20b1989b0e0f5f7be9becefd4182b4bdbb5374b04a98b185e9d41bf04e71b",
        "3d323a6059ad01f3fbf83e9c4da495ed3340b4d5c39e3afac09c7c09f40cf887",
        "93e48f8dafc30a6e7e10f44523bd32d0e6fb9f21de05a07277ed4eafc849eafd",
        "5504a457463c2ecfe0feeb4782aa5a986910e867cde44be06df8f1caea76e8c2",
        "f4ecbd948a10206af6c9e4e2871d65226988a03d5a8582b994dca545abeb4b70",
    ),
    "novena-a-san-miguel-arcangel|es" to setOf(
        "bc3827811e9dea972d61ef121e7473c0de3a54ef4d762f6b8b056138bb2d1473",
    ),
    "novena-al-inmaculado-corazon-de-maria|es" to setOf(
        "cde5186688248a1e78d9ff8d61b71e8c742b2b5055227149f331040ee0cd44dc",
    ),
    "novena-al-nino-jesus-de-praga|pt" to setOf(
        "4460b650fd03d2ae97a0056d1c152029b61390b6da601c8b1f9325b0c99906ff",
        "05d3d9d74301fd42de28460465edc257ab664f98ecd14fe328c7dd7942e020a9",
        "dd306237c28822fc86327f50a5b0e2718cc00d3b24e3885b69a3dce2b898e338",
        "f969cc4eeb3427807970357f9f46ffea395c8ab36edeb85b21e51b74e683b485",
        "fe94bf9f923809bbccaac1795ef0c211dc366f84bdb86c5ee49440e72a1c4fe3",
        "7d91d1a3c8e745f9ded74b078bc11f8c7029579570d6b6ed029adefc3fe7c4cb",
        "4e5e228cf8ec98ec1971a1d9b7f3ab6cea2994d417df43e652d6adf066afb0c0",
        "7e00ef6d67ed132873d4ae78915f6cd3c44e8fab808d28c298d0c58b674095ec",
        "8412de3ed1305bbbf96cebc0edb308edf52165acbb8c36afd55406035a044c41",
    ),
    "novena-de-alguinaldos|en" to setOf(
        "451df17b9c4330c15e26a60d6f5fb4fe671bed3b52bddeac2aa642e5f2e18705",
        "756f99938597c199962a831734ae6001524a7a647f8e807f03dfec7188e5a5a6",
        "c1e3504d38493bd812981a994811b96839ba2f189161763e5bad9d2d07e4ee5a",
        "9f17225cc4a599f65c02f0fd8fef8985565a86914b2271e031e4ec8d6d6f5110",
        "acf3577edb90a6ebd825355ca88f7b87293a2a69fda948cc20d2bd0e76e7fd12",
        "9e7e978dd2a97ee368e0f0979a3cf6f83640c1287bef175818ca82b64f7a65c3",
        "32af0908b2f62c938724e3822337add1ecc5abd812e235a7a3b65d3f7a88abb1",
        "ba1126b0dccfd29d92a3a12054e99346dc0bdb614f69ee6d0158a5a60e612710",
        "935796004dfcb75f6b568541e6349614eb808505205ba87d4545536e17da7c6d",
    ),
    "novena-de-alguinaldos|pt" to setOf(
        "185f7d6ac7d91a5f7169c5be40bfdee2555cbe54044aee02cbd08c11a8ac97ea",
        "1f9076d8b7de398bb73f7be878902841bb35c1d8f32f1a4ccd30e829edccfae2",
        "19e9072521b7b2c88797f456193a98090fbdbf3d52cb6fd577af32076f137a7a",
        "04f8e8911a899eec3ea9aba674b129a24ca16d6275342d64e67a47b17c3c34da",
        "507b0aded271b952afb17409b7b9d133c596036f859688ea9e56803a9c16750b",
        "38fc6e27fd26cf325f70a0931b1515284bc1b2372b19cc89ad4773b58ba3c3be",
        "3b74e466a0f4d2fea137753e58040e263e671f1d70f37485aa5d480436525726",
        "689ecd9b30fab4aa8d2c6ac1d543f80848ea4f9b155183e5e10b6f8de8037ed1",
        "937ef31b31ec53f6d7ebebbf1b56ebe57ecceb9955e38b8b8039fa124954d14d",
    ),
)

internal fun acceptsAdditionalRubricBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =
    additionalRubricBodies[id + "|" + language.code]?.contains(reviewedBodyFingerprint(paragraphs)) ?: true
