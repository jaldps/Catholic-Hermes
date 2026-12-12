package com.example.ui.screens

import com.example.data.models.AppLanguage

// Lot 65: exact bodies for the legacy written Hails and contextual Rosary link.
private val lot65Bodies = mapOf(
    "novena-a-la-virgen-del-carmen|es" to setOf("00a66d6da3b9e96309eb8964361496f3e0eadf391aedcd86cae72fa54ea9ff13", "053adf7f34fc14c79f1c1e6ca30c75bd978d9ad02120c8b36da7b39b5d5ecde9", "0d40eb7c7432d0795771f0ba6c0d30387cd69540eb32489d9d537a0e57ce965f", "0fdd279a6e88e4dbfeb32bf8e87d2d59ffbcbbab3a8cf61bce9e98ab0954ad1d", "35afbe42f68701d8a31ba4a86083d692683aecf519145527d50a61cfa17c09e5", "60468487137dece5a88d335a296e47e6da5c6cfd4d38e879855d8f474a1b0d35", "64a5325349dc05c87ff19cee9ced731d410137a5d50c4c743ab3fd837981ed19", "9d715a2635f3fc904084a3dc60afaccd9c21b99357a18fcf97994f3c996b5c04", "d135bfb3c8af9bb9a841b2ed296f9412ce929dedf988ebea6edb94f8eab6df94"),
    "novena-a-la-virgen-del-rosario|en" to setOf("ac8f0d50e12fbe75e136c3c0f8b5154b21cea553d4ca9f1f73eb440480491529"),
    "novena-a-la-virgen-del-rosario|pt" to setOf("06c5ea8fd402b68e3d48e0fae38f1c30c5fa9dddcd8038eb9c0f652880159b83"),
)

internal fun acceptsLot65WrittenBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean {
    if (id != "novena-a-la-virgen-del-carmen" || language != AppLanguage.ES) return true
    return reviewedBodyFingerprint(paragraphs) in lot65Bodies.getValue(id + "|" + language.code)
}

internal fun acceptsLot65RosaryBody(id: String, language: AppLanguage, paragraphs: List<String>): Boolean {
    if (id != "novena-a-la-virgen-del-rosario" || language == AppLanguage.ES) return false
    val hashes = lot65Bodies[id + "|" + language.code] ?: return false
    return reviewedBodyFingerprint(paragraphs) in hashes
}
