package com.example

import com.example.data.repository.NovenaCatalog
import com.squareup.moshi.Moshi
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * Read-only replay of the exact previous R2 cut. No worktree/checkout or duplicate
 * modern prayer assets. These checks remain historical; the current production
 * corpus is exercised separately by NovenaAdoptedHistoricalBodiesTest and UI tests.
 * A checkout without the ancestor must fetch the original commit before replay.
 */
private const val R2_BASE = "7838a114f96aebc8aad767e7fc51cd514bb354da"
private val changedFamilies = setOf("015","025","033","055","074","096","104","122","132","151","161","176","178","189","195","213","272","274").map { "$it.json" }.toSet()
private val repo by lazy {
    generateSequence(File(".").canonicalFile) { it.parentFile }
        .firstOrNull { File(it, ".git").exists() } ?: error("R2 history requires the repository")
}
private val blobs = ConcurrentHashMap<String, ByteArray>()
private fun baseBlob(path: String): ByteArray = blobs.computeIfAbsent(path) {
    val process = ProcessBuilder("git", "show", "$R2_BASE:$path").directory(repo).start()
    val bytes = process.inputStream.use { it.readBytes() }
    val error = process.errorStream.use { it.bufferedReader().readText() }
    check(process.waitFor() == 0) { "R2 base blob unavailable: $path: $error" }
    bytes
}
private val baseHashes by lazy {
    val rows = Moshi.Builder().build().adapter(List::class.java)
        .fromJson(baseBlob("app/src/test/resources/novena-body-hashes.json").toString(Charsets.UTF_8))!!
    rows.associate { (it as Map<*, *>)["file"] as String to it["sha256"] as String }
}
internal fun historicalR2Resource(loader: ClassLoader, file: String): InputStream {
    if (file !in changedFamilies && file != "index.json" && !file.startsWith("provenance/")) {
        return loader.getResourceAsStream(file) ?: error("Missing resource $file")
    }
    val bytes = baseBlob("app/src/main/assets/novenas/$file")
    if (file in changedFamilies) {
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        check(hash == baseHashes.getValue(file)) { "Historical byte mismatch: $file" }
    }
    return bytes.inputStream()
}
internal fun historicalR2Catalog(loader: ClassLoader) = NovenaCatalog { historicalR2Resource(loader, it) }
