package com.radiofree.wave.ui.search

import com.radiofree.wave.domain.model.LibraryStation
import com.radiofree.wave.domain.model.Station

enum class SearchTab {
    DEFAULT,
    CUSTOM,
}

data class SearchUiState(
    val activeTab: SearchTab = SearchTab.DEFAULT,
    val nameQuery: String = "",
    val countryQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val results: List<Station> = emptyList(),
    val savedUuids: Set<String> = emptySet(),
    val playingStationUuid: String? = null,
    val isPlaying: Boolean = false,
    val manualNameInput: String = "",
    val manualUrlInput: String = "",
    val manualStations: List<LibraryStation> = emptyList(),
    val editingManualStation: LibraryStation? = null,
    val editNameInput: String = "",
    val editUrlInput: String = "",
    val editErrorMessage: String? = null,
)
