package com.radiofree.wave.data.remote

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap

/**
 * Cache em memória thread-safe com expiração por TTL e single-flight por chave.
 */
class ResponseCache<V : Any>(
    private val defaultTtlMs: Long = DEFAULT_TTL_MS,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private data class Entry<V>(
        val value: V,
        val expiresAtMs: Long,
    )

    private val entries = ConcurrentHashMap<String, Entry<V>>()
    private val keyLocks = ConcurrentHashMap<String, Mutex>()

    suspend fun getOrPut(
        key: String,
        ttlMs: Long = defaultTtlMs,
        loader: suspend () -> V,
    ): V {
        val now = clock()
        val cached = entries[key]
        if (cached != null && cached.expiresAtMs > now) {
            return cached.value
        }

        val mutex = keyLocks.computeIfAbsent(key) { Mutex() }
        return mutex.withLock {
            val recheckNow = clock()
            val recheckCached = entries[key]
            if (recheckCached != null && recheckCached.expiresAtMs > recheckNow) {
                return@withLock recheckCached.value
            }

            val loaded = loader()
            if (ttlMs > 0L) {
                entries[key] = Entry(value = loaded, expiresAtMs = clock() + ttlMs)
            }
            loaded
        }
    }

    fun clear() {
        entries.clear()
    }

    companion object {
        const val DEFAULT_TTL_MS: Long = 5 * 60_000L
    }
}
