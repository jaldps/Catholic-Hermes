package com.example.ui.screens

import com.example.data.diagnostics.CatechismStyleFailure
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

internal data class CatechismStyleResult(val ok: Boolean, val reason: String? = null)

private val styleMoshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
private val styleResultAdapter = styleMoshi.adapter(CatechismStyleResult::class.java)
private val styleStringAdapter = styleMoshi.adapter(String::class.java)

/** The page is untrusted: only the four fixed reason codes leave the callback. */
internal fun applyCatechismStyleResult(
    raw: String?,
    night: Boolean,
    setBaseDarkening: (Boolean) -> Unit,
    logFailure: (CatechismStyleFailure) -> Unit
): Boolean {
    val result = runCatching {
        val value = raw?.trim() ?: return@runCatching null
        val json = if (value.startsWith('"')) styleStringAdapter.fromJson(value) else value
        json?.let { styleResultAdapter.fromJson(it) }
    }.getOrNull()
    if (result?.ok == true && result.reason == null) {
        setBaseDarkening(false)
        return true
    }
    setBaseDarkening(night)
    val reason = CatechismStyleFailure.entries.firstOrNull { it.name == result?.reason }
        ?: CatechismStyleFailure.SCRIPT_ERROR
    logFailure(reason)
    return false
}
