package com.example.ui.screens

import com.example.data.models.AppLanguage

// Lot 48: exact local rubrics, independent of the historical candidate editions.
private data class AdditionalPackedCycle(val anchor: String, val positions: Map<String, Int>)

private val additionalPackedCycles = mapOf(
    "novena-a-la-virgen-de-guadalupe|en" to AdditionalPackedCycle("Our Father\n Hail Mary\n Glory Be", mapOf(
        "99b6e90e7059b64033dd5be032fd8af2f41fe48cd01e1fe6e224a0fbd3dab71b" to 11,
        "583b3e94be4f9117d18cc91bbcf3ba92bd3277ab79d7bd503b311a0dd4745970" to 11,
        "6018fd8d745311509e8fd5087a6a67f1c7a93294b07d86f679c993b476a0f64c" to 11,
        "6dbcf50dcbc0bf70e2ec24f6303745826abc5ee344052f911293e7e93c7c5d0f" to 11,
        "eaa6d4b2af0fb3cdb941c6cccd6f5bf95d94bb9c9ea548624472f09ed25c4cf6" to 11,
        "c21e3e8f84a5c32403a7e5a7e38dfe3f8a7f2a4ac8119d8270f465b9f291776d" to 11,
        "7d4cba44bac22babe7dba74940e56746975f17915c48de664ddc919c80e3bcf6" to 11,
        "35b989b5314b70bad6567e996b125a973c16f910984de3d99ccb67eda4b33088" to 11,
        "720a7855ba201c212f6970a8b35d8330afa6d15637086680934abe8770b74ac9" to 11,
    )),
    "novena-a-la-virgen-de-guadalupe|pt" to AdditionalPackedCycle("Pai-Nosso.\n Ave-Maria.\n Glória ao Pai.", mapOf(
        "e6e0d7dc17626873a4ea26720e6fbdc5a8bd898555a47d8527823843f9c5b046" to 11,
        "2a7a57a74b45918804d4f6e426681ea07c02890575f4b77f0958e74552678abe" to 11,
        "c5ecb4fb23e5c9166aa43ffb9bf51188dcddfcd17e4ac5a67b8c38b8ea3f5698" to 11,
        "3b7b0d3c4ea7cd77313819f3cf328420101db0e08013940082971f24ed175c91" to 11,
        "55a3d76579a73f6ca0ed7e4c154db3e1fa71435c0c8add936659cfe1c60fe08e" to 11,
        "22ae399fd8a6a6acd0d1d9ec296bdefb4f8cae93b42668de34230f505625a682" to 11,
        "2839bdf0aea85cc34989df1915ac98b8f5d295acb463172455e24d601cbfb254" to 11,
        "256feb761e424f1b6935295c55d749406221884b2afea5614b1075cc04691b78" to 11,
        "cebf3aadfbc816f522ff220f1714b3c0d2987766c7e858ca58b9219c86a39fcc" to 11,
    )),
    "novena-a-santa-rita|pt" to AdditionalPackedCycle("Reza-se 1 Pai Nosso; 1 Ave-Maria e 1 Glória ao Pai.", mapOf(
        "4d7501d9c8c86c2a66cadbd2f9372e0543ad7a201a657112648ba243bf90a0c9" to 7,
        "176a36066626255830598b359666e59b88f7221156bb24a093199f79e57a95b3" to 7,
        "b5abb6c7dfd1d259251fd004f1ab09713a425c22f90874a00a30faff3113576e" to 7,
        "d3eb4b97352e2bd78648f5e686a24053821771d702f5d997270cf5aafc42bdef" to 7,
        "c2fe8761abef61e6c5b7cba093c4930f49a1063191dd955345f157976b1c239f" to 6,
        "352a8007af462b0029831ba8aa54961da7cd5d09792994d47368f1589cf6e21c" to 7,
        "d671c439234c0acfbb5072c2fb1138648c67b366ec90cacde095a14ca68eed60" to 7,
        "8a3eb997dfa8690a1512956ddd42d63a18afc4cec3a4fc9c4b149d3c1ca21f31" to 7,
        "8df9e53ac4eb2c9e44fb280cbbcc66184401c669a0e7f606be58cd228c02e80b" to 7,
    )),
    "novena-por-las-elecciones|es" to AdditionalPackedCycle("Padre nuestro.\n Dios te salve, María.\n Gloria al Padre.", mapOf(
        "82bd06c405733ba12981962b8d77485f8e08309ca78635444f0ba68e59c762a3" to 4,
        "a18c43a939635a9144e2939b97114f8159206544dfa20c91c2f60d93268af87a" to 4,
        "eaa5a568e5e64df5d93746811851f3bfe9a4817b0a6f3fe1eab4fd01a9a17536" to 4,
        "a35f2f81d718172f716df1ba88c79c5278afc34e46c25a71c947b3c896bcbee6" to 4,
        "ba0940c38fd65d9fcdd9107146dc34522764f26c9837e4d90434021451dcbdf4" to 4,
        "d29bb9418bb3b42e3e94a7a7ef79d90b966ad38cf9711eefb2522cf8efa62ed5" to 4,
        "6e2b4338438d220c858879d2092eb3279f0478865b82f74fd8320b6da09d4046" to 4,
        "135cdf1740c99f5e9586777d42dc528d7e94fad129f8ff28d44f9da0b00b034c" to 4,
        "da8a424d1cd6d019bf0311b66092bab3d41fa5b00e2a60652197bbb2e2b84fe1" to 4,
    )),
    "novena-por-las-elecciones|en" to AdditionalPackedCycle("Our Father\n Hail Mary\n Glory Be", mapOf(
        "6e345b6e27202265259aff323166a76e94836b7e7f7c376b279455d03c6e411f" to 4,
        "60691a1df783f4152951edd82f26adb974fc95e64b65f1e7be49be1028c521ea" to 4,
        "10dcabf87c55d4629567da486296c6327f232eadec09f2afafd2a8512e3a5593" to 4,
        "08780c554429cef5dc39c4495214fabaf77d7e57e016f2761f6a63037162bb08" to 4,
        "a690bf630a15cee4c6ccb87151c8e11ccc3b7fc8afaed013f39fbb07faa8c2ad" to 4,
        "383ec8f0dde51e0384f9bef17ea8242a920eb283e1569b8fa5d776738a988c7f" to 4,
        "d0176cc18b4888dd5609950ca7ab0c57f95d408e80fdedc7431f231d4de51bfd" to 4,
        "5725d5742cd74f390699a7b4505b5ce538b4a7e214b50fd3eae4ab37abb752fc" to 4,
        "1856f16584a77db13469d144829014c7e52b1857ae2e59484f7da7456e6268cb" to 4,
    )),
    "novena-por-las-elecciones|pt" to AdditionalPackedCycle("Pai-Nosso.\n Ave-Maria.\n Glória ao Pai.", mapOf(
        "afa05c032b938588888b1743a35a11a5e9ba39d181e93e9a21f3c88e3542459a" to 4,
        "f6d6a00fd278ad94082c93965ddfb76a7d269b23626d9b50914fe115d495b958" to 4,
        "ed6b67167695129485b005cb09eb40d8d50cf020f2102da67dfdf276032fa5d9" to 4,
        "7bd6108e24bd1c6723ec9d702d0c1afb02f31813173af23495d40ccf5e2cd283" to 4,
        "f21a9e77560a2f90900bf5c6fbfbd1e9d2a2e207506ae41279c085cc54a0e99a" to 4,
        "c3cede9f0acdd6959cb883299077661f28ccb45dddcb9e84031678c149c584f6" to 4,
        "3045c2d16099dc02b98af6eb19b014c84232d37bd506a7eb9cf853926e79163a" to 4,
        "0a29e53191a04762ac31383097a0a00a71e48977170ab3eff25f2f25b711cf56" to 4,
        "c49a7e37fb56cf3469b2b08290624a9e5885838454b5ff4635557c53665fe328" to 4,
    )),
    "novena-a-santa-eduviges|es" to AdditionalPackedCycle("Se reza: 1 Padre Nuestro; 1 Avemaría y 1 Gloria al Padre.", mapOf(
        "bd9c5c9542ceb8e2e0bad377c6d6f5758a85dcc0a41e547693c6d1227de31bc3" to 4,
        "f1b12336d2ba94a29fb697498da4cbc5175666cb34c2ffadd3aefc0592e06756" to 4,
        "bd72e2dd77b5343ef04b5590a701786a0178ae0e81cdc3fb6d86a7cae8902aec" to 3,
        "61896d7eea93f8bec6b216a2c885ad447761b3ad8d7c6976711a9764b6eab16e" to 3,
        "ce5bef91f565aa349e42d062b73be2b7edeea41a917bd4789ae2f0c1c7af1cb3" to 4,
        "1dedec5847e7b63ddb63b00980e0a264b57e711be67e20ae5ed05872e039f68c" to 5,
        "0765b4665afb1bed7ce0bb19c96dbf4af2cc4d93c07bbf6241dccf53793847e5" to 3,
        "88ce85035a48c140eae6dbb7cb770a6830dfe5188fdb449a9149c0b6a728304a" to 4,
        "68d9e893067d339b068336d65aff7ee8cb46a9069dcf5229f20830378c10e043" to 5,
    )),
    "novena-a-santa-eduviges|en" to AdditionalPackedCycle("One Our Father, one Hail Mary and one Glory Be are said.", mapOf(
        "f751670b96a37f8942c22d9ad1619d4fd66be8bf107b5085896c87d21635a23c" to 4,
        "cd08464b39f3d5db487eb60f72b9a0a8d88bbddc1f030fd2c9faa1215a08b0bb" to 4,
        "2be3ed5a0c9465aa18e3b8ccab308db19b7c9a17c16cddd24955488c67eaf39a" to 3,
        "4382fda3a5f0ad64e4bafae28f32f2261f02e568ce369a7f584c9fdae73fca6d" to 3,
        "357f7f4a7d1096b883c38da20a77488054be4bc9eb62525258357462a0ebfdf5" to 4,
        "f6312491ded552f0dabe0edef184e0ddb0cdbef40fab3e4ae8a71ae289bb65b1" to 5,
        "e58907841db1faf5d6c4a793083628c83115d122bd7db94a744f1d7a8f0db81f" to 3,
        "95a1592a7ecb61e0093733ec167f0e13c84281e2e977b3cc91c88591fe5cff8b" to 4,
        "f1d163c14129389b63598b6faab4d4495bd45747db2a28334295ee976ec9af9b" to 5,
    )),
    "novena-a-santa-eduviges|pt" to AdditionalPackedCycle("Reza-se: 1 Pai Nosso; 1 Ave-Maria e 1 Glória ao Pai.", mapOf(
        "50c75175b2834440171aa25ffcc64ab62d8a8f0723bcfe42c39399556fd86ea5" to 4,
        "b5df0d4bbe0eed975cdb784d4f54d9533ba754422186eab4f3f4a49208f5af8b" to 4,
        "d07c528a58cdb8c93602890ef0ce26bfad88bdc5ce6315d5525ec753b7a7800c" to 3,
        "6dcc77a0ff3cf48409a58b8c5acb8a25287a47467d281f2ae83f41dac9dd6caf" to 3,
        "0bc103419979369cff308fd0fde73f57805190ae2a640bbb594d1f7669d5b93d" to 4,
        "38da61c3af24a4d67e935a4aa9d5439ecc6325fc0c7e9c1f9bcefed6cd9c1d93" to 5,
        "7e5ca416f85691b6a9a0770e5c8dd9d6516499f514f6a756474deff82ac141fc" to 3,
        "49a2a0dc6c7a2895193425499ca5ccfca11cc54db9472b28687f60737a514bba" to 4,
        "014cbe0dacb55c29cf9e7e525e46db1b132c84183d2a7cfe011d2a7cb48630db" to 5,
    )),
)

internal fun reviewedAdditionalPackedCycleParagraph(id: String, language: AppLanguage, paragraphs: List<String>): Int? {
    val rule = additionalPackedCycles[id + "|" + language.code] ?: return null
    val at = rule.positions[reviewedBodyFingerprint(paragraphs)] ?: return null
    return at.takeIf { paragraphs.getOrNull(it) == rule.anchor && paragraphs.count { p -> p == rule.anchor } == 1 }
}
