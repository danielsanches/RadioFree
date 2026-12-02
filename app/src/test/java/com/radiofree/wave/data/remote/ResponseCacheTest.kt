package com.radiofree.wave.data.remote

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class ResponseCacheTest {
    @Test
    fun `concurrent calls for same key execute loader only once`() = runTest {
        val cache = ResponseCache<String>(defaultTtlMs = 60_000L)
        val calls = AtomicInteger(0)
        val gate = CompletableDeferred<Unit>()

        val first = async {
            cache.getOrPut("same-key") {
                calls.incrementAndGet()
                gate.await()
                "payload"
            }
        }
        val second = async {
            cache.getOrPut("same-key") {
                calls.incrementAndGet()
                "payload-2"
            }
        }

        delay(20)
        gate.complete(Unit)

        val results = awaitAll(first, second)
        assertEquals(listOf("payload", "payload"), results)
        assertEquals(1, calls.get())
    }

    @Test
    fun `different keys do not block each other`() = runTest {
        val cache = ResponseCache<String>(defaultTtlMs = 60_000L)
        val key1Started = CompletableDeferred<Unit>()
        val releaseKey1 = CompletableDeferred<Unit>()

        val first = async {
            cache.getOrPut("k1") {
                key1Started.complete(Unit)
                releaseKey1.await()
                "v1"
            }
        }

        key1Started.await()
        val secondResult = cache.getOrPut("k2") { "v2" }
        assertEquals("v2", secondResult)

        releaseKey1.complete(Unit)
        assertEquals("v1", first.await())
    }

    @Test
    fun `reloads value after ttl expiration`() = runTest {
        var nowMs = 1_000L
        val cache = ResponseCache<Int>(defaultTtlMs = 5_000L, clock = { nowMs })
        var seq = 0

        assertEquals(1, cache.getOrPut("k") { ++seq })
        nowMs += 4_000L
        assertEquals(1, cache.getOrPut("k") { ++seq })

        nowMs += 1_000L
        assertEquals(2, cache.getOrPut("k") { ++seq })
    }
}
