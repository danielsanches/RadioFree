package com.radiofree.wave.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackHistoryTrackerTest {
    @Test
    fun `recordTitle prepends newest tracks and deduplicates consecutive identical titles`() {
        val tracker = TrackHistoryTracker()
        tracker.resetForStation("st-1")

        assertEquals(listOf("Artist A - Song 1"), tracker.recordTitle("  Artist A - Song 1  "))
        assertEquals(listOf("Artist A - Song 1"), tracker.recordTitle("Artist A - Song 1"))
        assertEquals(
            listOf("Artist B - Song 2", "Artist A - Song 1"),
            tracker.recordTitle("Artist B - Song 2"),
        )
        // Repetição não-consecutiva deve voltar ao topo
        assertEquals(
            listOf("Artist A - Song 1", "Artist B - Song 2", "Artist A - Song 1"),
            tracker.recordTitle("Artist A - Song 1"),
        )
    }

    @Test
    fun `recordTitle ignores blank titles and station name`() {
        val tracker = TrackHistoryTracker()
        tracker.resetForStation("st-1")

        assertEquals(emptyList<String>(), tracker.recordTitle("   ", ignoreStationName = "Radio Jazz"))
        assertEquals(emptyList<String>(), tracker.recordTitle("radio jazz", ignoreStationName = "Radio Jazz"))
        assertEquals(listOf("Miles Davis - So What"), tracker.recordTitle("Miles Davis - So What", ignoreStationName = "Radio Jazz"))
    }

    @Test
    fun `recordTitle enforces max 25 cap`() {
        val tracker = TrackHistoryTracker()
        tracker.resetForStation("st-1")

        for (i in 1..30) {
            tracker.recordTitle("Track $i")
        }

        val snapshot = tracker.currentTracks()
        assertEquals(25, snapshot.size)
        assertEquals("Track 30", snapshot.first())
        assertEquals("Track 6", snapshot.last())
    }

    @Test
    fun `resetForStation clears on different station and preserves on same station`() {
        val tracker = TrackHistoryTracker()
        tracker.resetForStation("st-1")
        tracker.recordTitle("Song A")

        assertEquals(listOf("Song A"), tracker.resetForStation("st-1"))
        assertEquals(emptyList<String>(), tracker.resetForStation("st-2"))

        tracker.recordTitle("Song B")
        assertEquals(emptyList<String>(), tracker.clear())
        assertEquals(emptyList<String>(), tracker.currentTracks())
    }
}
