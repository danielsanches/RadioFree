package com.radiofree.wave.playback

/**
 * Acumula e deduplica o histórico de faixas ICY da estação em reprodução.
 */
class TrackHistoryTracker(
    private val maxTracks: Int = DEFAULT_MAX_TRACKS,
) {
    private var activeStationUuid: String? = null
    private val tracks = ArrayList<String>()

    @Synchronized
    fun resetForStation(stationUuid: String?): List<String> {
        if (stationUuid == null || !stationUuid.equals(activeStationUuid, ignoreCase = true)) {
            activeStationUuid = stationUuid
            tracks.clear()
        }
        return tracks.toList()
    }

    @Synchronized
    fun clear(): List<String> {
        activeStationUuid = null
        tracks.clear()
        return emptyList()
    }

    @Synchronized
    fun recordTitle(rawTitle: String?, ignoreStationName: String? = null): List<String> {
        val normalized = rawTitle?.trim().orEmpty()
        if (normalized.isEmpty()) {
            return tracks.toList()
        }
        val stationName = ignoreStationName?.trim()
        if (!stationName.isNullOrEmpty() && normalized.equals(stationName, ignoreCase = true)) {
            return tracks.toList()
        }
        if (tracks.firstOrNull() == normalized) {
            return tracks.toList()
        }
        tracks.add(0, normalized)
        while (tracks.size > maxTracks) {
            tracks.removeAt(tracks.lastIndex)
        }
        return tracks.toList()
    }

    @Synchronized
    fun currentTracks(): List<String> = tracks.toList()

    companion object {
        const val DEFAULT_MAX_TRACKS = 25
    }
}
