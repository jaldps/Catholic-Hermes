package com.example.data.news

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** One short-lived response per provider, shared by Mass and prayer. The existing
 * disk caches still handle offline use. Different languages, days or editions
 * never have to wait on a slow/cancelled request for the previous selection. */
internal class RecentMassFeed<T>(private val clock: () -> Long = System::nanoTime) {
    private class Slot<T>(val key: MassSelectionKey) {
        val lock = Mutex()
        var last: Pair<Long, T>? = null
    }

    private var active: Slot<T>? = null

    @Synchronized
    private fun slot(key: MassSelectionKey) =
        active?.takeIf { it.key == key } ?: Slot<T>(key).also { active = it }

    suspend fun load(key: MassSelectionKey, retry: Boolean, accept: (T) -> Boolean, fetch: suspend () -> T): T {
        val slot = slot(key)
        return slot.lock.withLock {
            val previous = slot.last
            if (!retry && previous != null && clock() - previous.first in 0L..120_000_000_000L)
                return@withLock previous.second
            slot.last = null
            val value = fetch()
            currentCoroutineContext().ensureActive()
            if (accept(value)) slot.last = clock() to value
            value
        }
    }
}
