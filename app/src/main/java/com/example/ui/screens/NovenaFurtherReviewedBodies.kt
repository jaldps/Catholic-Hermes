package com.example.ui.screens

import com.example.data.models.AppLanguage

// Full-body guards for separately reviewed written, mixed and abbreviated legacy forms.
private val furtherReviewedBodies = mapOf(
    "novena-a-san-alberto-magno|es" to setOf(
        "63c1242bc18f9277b9ce732da2ccf8daa195b5a0bb9bfb1d13765cb934516ea5",
    ),
    "novena-a-san-alberto-magno|pt" to setOf(
        "a083ac6d78d65a8d9e5a9bfa73110f04586186b4538b1fc20839a033319c1602",
    ),
    "novena-a-san-antonio-maria-claret|es" to setOf(
        "0a68a868a76549b0e80ff92694860d9b9facf9efe94c87027b67bbe9be587f7b",
    ),
    "novena-a-san-antonio-maria-claret|pt" to setOf(
        "d62b114fda6d5ad2395e493f907b59c1439107501f5fc100c76c8b355930085a",
    ),
    "novena-a-santa-elena|en" to setOf(
        "f84368ca97012400ff801506fe7844f783b92a226240189a9dfc9bbd715e7fe4",
    ),
    "novena-a-nuestra-senora-de-walsingham|es" to setOf(
        "4f1d726ee2033bffff9a734bf32aaa50c52a781818323dd32e4435b1668b4c3f",
    ),
    "novena-a-nuestra-senora-de-walsingham|en" to setOf(
        "5e410f8c852a4e8fd11018e69a00b458fd36ac4bbf4e97ca137fd156e1becd2f",
    ),
    "novena-a-nuestra-senora-de-walsingham|pt" to setOf(
        "364a5fcaaedaf934c1b584aa865a687434bd21bd44d8adac51451408ab4085fb",
    ),
    "novena-a-maria-reina-de-los-apostoles|es" to setOf(
        "060894f743ff5ef6487ac2ebfa37439a073eebd5fc359c7ce6b12c760eb756b3",
    ),
    "novena-a-maria-reina-de-los-apostoles|en" to setOf(
        "69596b75198a4da4224edc41febd3fc5c77450d782dd0a6501e94d4d70d002b1",
    ),
    "novena-a-maria-reina-de-los-apostoles|pt" to setOf(
        "2e41a62a0d514840edf9fa45b496de56cd8e58a6d7f58d9490022ab648618533",
    ),
    "novena-a-santa-cristina-la-admirable|es" to setOf(
        "feef05ef077d212252dc7431e059e0667b09a356c23219074adf5211cf03315c",
    ),
    "novena-a-santa-cristina-la-admirable|en" to setOf(
        "81d7f55f98a5ebfa09a674285b19ec7015d6946e1c52071f06bdb5050ae9226c",
    ),
    "novena-a-santa-cristina-la-admirable|pt" to setOf(
        "63fdd51b59b8b0630c4702fddfdb9e75f0e4eeb028044badf00a00ac037a36a2",
    ),
    "novena-al-inmaculado-corazon-de-maria|en" to setOf(
        "eb4d9a3800fcc1cf9c4af9cade566fe64aa5a361884c07462b3eaf04f819a83d",
    ),
    "novena-al-inmaculado-corazon-de-maria|pt" to setOf(
        "aad41a68e5c98270d2d1a0c154f892ff7e8e6d7a0e39aa64d49a281ad3338f3e",
        "94efafafc0fbe012e5e96d0d6a361cebb8313d18fe2ae663e1a7dc52750b48c7",
        "db4364ad8bd3ed85d023c2068c962ebcaa50d93acccab5ad343d658d3e32e8ab",
        "5836d68a269eaf86f30b42248278caa26069625cc6ad5e45e4c309219c289e6a",
        "c73f8d3078b72bf6629036ee84388f3e0acf265eaa16ba144471b6afffbe6808",
        "b6550676c3f22e51a27c46c39901a31f08a83a36fb88a18b9902643aed5c74a7",
        "f1db1f2d24eb07c0844f505196d44ba195cf541ec304c4c63f130beabeca5a21",
        "1b852e300b032e57587e06ef52259ea499cc5f736c5cdb5826375d4dea04a17d",
        "83ee2e930bb09803b1b9d129d435ade0481cc5d18972c527d3281e89c8e2223d",
    ),
    "novena-al-espiritu-santo-pentecostes|en" to setOf(
        "2421afccdc28a2d93a119eeb578d2838c140032a069342b4432433fe5e85afbe",
        "e9fe165fe6fa2dbf69ad686b892d10c221f4e5e8d294a1394c55e4e443871372",
        "72b51366971185e40e33dcc327da7897bfd140a907efdd19122af8062a86564f",
        "173d0dad5dd930f7f12ca25e744f2a47c27aa0355b21a930a994f37b9b3c99b8",
        "a39f291659bf74cca9cfd3cc28ebd09c27862cdece880beb7e19b205e808906c",
        "36666697563301c53173f7a6fb93888fb7055ec6b20d22f05ba595740469e9f7",
        "a9e89361f142fd16d09d41dc0e4941d02eb9685f0f9eb387cd5523a75028e4cf",
        "f156064c9f57f87712a8c494aff26ffa3425a7a573e85499aebf1bd1ed200e5f",
        "af58e9044025394d91d4d451218031aa9b280d97575aa0070cfa4226cd5d86db",
    ),
    "novena-al-santo-rostro-de-jesus|es" to setOf(
        "52a89eaa7f031abce51e70092898cdd1ebcc043c2edde7cd2b50ed5c0966e132",
        "ab9adbce5d7bf9ee8214abf85f49f82ba40fd5578630bb18f9db5190d93e4777",
        "acafa0f3e8e16ad5c23dd5714394c68f0f2042879066158bfea299bdfc6a17ee",
        "471e9ec60a40871d79489ddb4d34286b9f1bae8d5ae4d41ade6932dd535379f2",
        "3f851c66d95f6e6e6f26d7d171e4aabc308bda3ed9b3e3ab8045f4cb663b472e",
        "af6d24b1bbc71eba1f7a4316b23acdd0c32f1c262cfa7fca23d1d5e7fed3c6b4",
        "8470378c7c430e03d26d5102cab3071bb5a210b213bd747ce68a6133bc36deba",
        "9efd5cf854624e9ec86eb0cee5ed9cd85c4216a41493291fb6d65a3b6a904b7f",
        "620c3511f08dc7567816b3886c100adea52d2a3c0b1f73f0288bc3108d7fa1b0",
    ),
    "novena-al-santo-rostro-de-jesus|en" to setOf(
        "423875ce0a11451ddb0c9906a67358cab391a0bd51a19904b5ba09cec07f30f1",
        "1d9aa37c807e3120aef43d1a5384c89bd63f16e7011aa8a5e01449613f68e4dd",
        "c03fc4cf2e0705712701c71b735fb3e0f7f25e92ea5d54468785daaa026391bc",
        "9153d5d652c5f5ec1d1f61cfd5ed353c9ef9214aad6053bf6fddc11ca6f0cd71",
        "b7f2816684e394882fe232b2e9cd4125ac7a9f0419d3f01deda9fd00b92b8ec7",
        "dc1331792747736b994641663f69aef596fcd373f5064508b3c032986729ddeb",
        "5a23d06ef5381f854330f87a61cf31a56762a0cf79b3d8f459d6b5d7e0503bde",
        "60bfd32d71ceee74d96199cd179c2b8f2d090519f79009b03fd406f17f2de140",
        "a17dd6b9a5a15f048ba7c3731c88b074fcf4bbe4bb3160fbf46a62e7a52c255c",
    ),
    "novena-al-santo-rostro-de-jesus|pt" to setOf(
        "ee8b36df4b342000dfcc1848c6a0ede99a7e8bf346391529981659d8ce962d16",
        "4bc4d6d9f2058c40a42e02c4f7e7fed313d759e8556d6dc5624af869345aa005",
        "55a13381e75c82bb310311236a4ce6c87c867b92bfc0c8be55ab7737dd3ff907",
        "6d69b6dd55c1e2c144e063c0e7554626e8cd3a450a094d5f6c7c3d6078998935",
        "dfd1f0bcb98e99145e740142bd420dd34b66979a785fb76cbca8f9bfe9bda012",
        "3d5b46cbe1ec4506596f3a1383626b74cea1fa04bb1ae03ab813f6c3e974dcb5",
        "c76efa9f376f051452d29e8b00907576de56f9190d4567b3f5fc6e442c9bba61",
        "59074f3d4348100d6ef0df53d70258c3ef8c9c54215f08380cac79b4c0ed7b10",
        "dc10c553f71a870eaae8ddcd5123ef5b14e7ca75972328820e08b1f3f588f00c",
    ),
    "novena-a-nuestra-senora-de-la-paz|es" to setOf(
        "e0a7c58b2a4fbaf63c3cf30907f3fff9eb47e873df24110e7d297b462969016c",
        "7c5e0dcdb3d2a6c74d85dba55ad2ffc49ab95a4d499d30ccc7f0985f04a8be00",
        "cc9a935a980af97f82ab45f8543343d662b6c2610d2af15e9f68c1ca41c762b8",
        "a2ed9b23e4df9d3dba13aece897da1338e98c02d9b08f98c527268399f579f43", "c8bd494d628e50f28721680f43616026619ce662db9ffc937e2c24ab3bdc8b09",
        "1eed24f7fbe36166ab2135daeb0388149f00af5eb222df2ab75b7abac83cdcfc",
        "e60ed316a57a5c23fa6e325234b8b10aa3981584fb79895339bcd4f269541980",
        "c12b475b33cf0a3cfe1086490d12a8c5fdf3dc5e975d3154976188cc98b09ad3",
        "bd96b3d44a7093926c523d0626d3fa6f574ab211e6731532de97a3cfd8c10368",
    ),
    "novena-a-nuestra-senora-de-la-paz|en" to setOf(
        "c35464da2fdea7b1252a8399b4c4dc86de8469746c0685b0c1dbf9d1f1136b7f",
        "8fad9f6a79e6252c59f31550ed7c14b92fa277023cac5e2235850021b2654e94",
        "2e8205ce719f5ec8749bbaf87b99db1de903621223f22d2d07180ac90cfc596f",
        "2f7ebf43eec67ab60fae4bfb750a756678ee26b9997876bd6a88f5a056cdc372", "a7c0fbc15a49fd030dbaa76a823b5c1e197caeee9c896c4c8e4ec5becce3a934",
        "7ea713002ebf3928f25e1e79c2d2be1b22289490d217086fa260fae1297a0f2f",
        "2cdeb20a4017d445bed216062638a62f03b20e8e86e95b1e9ff78d73d6904239",
        "476d2012b44ee2bc74ac58821c45125f453d57ac770bb42c68481bcc3b9cdb62",
        "c1096f2ed7d46acba96ebaa7d77c8c7d779354ee21dd7dec73561c243d6060f6",
    ),
    "novena-a-nuestra-senora-de-la-paz|pt" to setOf(
        "692a6c20434198ede4805db1daf975fd64a10f92778180763885972ee4c5444e",
        "43759de4697fc1ba5a7f506b5879371358bebbed7374660654c06bf8531e910a",
        "91c599295586557b314fa0d726d3db6015167e32f98440c2d40d1dfb05cdc630",
        "059916737a404924fb063fabb3a854eda7108b6c41daf68dd7bde3563b566518", "9aec56ae5dd668628e3d2b3bc1d94b9ae0495767666cab6877ad963a503a6e56",
        "68a74f058fc9fff227f29eb963b787ff0727f8774a16051fc85b90e5f5964ff5",
        "a34a337cf1922016475a28814fff251eeaa4bbc3dd4610951abb032c7535d58d",
        "b0ba2df8eaa7037e0db71711885768b960c55e19697d2a4db5145bcdea0355ca",
        "9348f7fc7d167b20114458701495e0ea7eed290520de15aba1a5123ac18dd404",
    ),
)

internal fun acceptsFurtherReviewedBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean =
    furtherReviewedBodies[id + "|" + language.code]?.contains(reviewedBodyFingerprint(paragraphs)) ?: true
