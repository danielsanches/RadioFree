package com.radiofree.wave.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radiofree.wave.data.remote.RadioBrowserClient
import com.radiofree.wave.data.remote.TopStationsKind
import com.radiofree.wave.data.repository.LibraryRepository
import com.radiofree.wave.domain.model.LibraryStation
import com.radiofree.wave.domain.model.PlaybackStatus
import com.radiofree.wave.domain.model.Station
import com.radiofree.wave.domain.model.StreamUrlValidator
import com.radiofree.wave.domain.model.ValidationResult
import com.radiofree.wave.playback.PlayerController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchViewModel(
    private val radioBrowserClient: RadioBrowserClient,
    private val libraryRepository: LibraryRepository,
    private val playerController: PlayerController,
) : ViewModel() {

    private data class DraftState(
        val activeTab: SearchTab = SearchTab.DEFAULT,
        val nameQuery: String = "",
        val countryQuery: String = "",
        val isLoading: Boolean = false,
        val errorMessage: String? = null,
        val results: List<Station> = emptyList(),
        val manualNameInput: String = "",
        val manualUrlInput: String = "",
        val editingManualStation: LibraryStation? = null,
        val editNameInput: String = "",
        val editUrlInput: String = "",
        val editErrorMessage: String? = null,
    )

    private val draft = MutableStateFlow(DraftState())
    private var fetchJob: Job? = null

    val uiState: StateFlow<SearchUiState> = combine(
        draft,
        libraryRepository.observeAll(),
        libraryRepository.observeManualStations(),
        playerController.state,
    ) { d, allLibrary, manuals, playback ->
        val playingUuid = playback.currentStation?.stationUuid
        val activePlaying = playback.status == PlaybackStatus.PLAYING ||
            playback.status == PlaybackStatus.BUFFERING

        SearchUiState(
            activeTab = d.activeTab,
            nameQuery = d.nameQuery,
            countryQuery = d.countryQuery,
            isLoading = d.isLoading,
            errorMessage = d.errorMessage,
            results = d.results,
            savedUuids = allLibrary.map { it.uuid.lowercase() }.toSet(),
            playingStationUuid = playingUuid,
            isPlaying = activePlaying,
            manualNameInput = d.manualNameInput,
            manualUrlInput = d.manualUrlInput,
            manualStations = manuals,
            editingManualStation = d.editingManualStation,
            editNameInput = d.editNameInput,
            editUrlInput = d.editUrlInput,
            editErrorMessage = d.editErrorMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SearchUiState(isLoading = true),
    )

    init {
        loadPopular()
    }

    fun selectTab(tab: SearchTab) {
        draft.update { it.copy(activeTab = tab, errorMessage = null) }
    }

    fun onNameQueryChange(value: String) {
        draft.update { it.copy(nameQuery = value) }
    }

    fun onCountryQueryChange(value: String) {
        draft.update { it.copy(countryQuery = value) }
    }

    fun search() {
        val current = draft.value
        runStationQuery {
            radioBrowserClient.searchStations(
                name = current.nameQuery,
                country = current.countryQuery,
                limit = DEFAULT_LIMIT,
                offset = 0,
            )
        }
    }

    fun loadPopular(kind: TopStationsKind = TopStationsKind.CLICKS) {
        runStationQuery {
            radioBrowserClient.getTopStations(
                kind = kind,
                limit = DEFAULT_LIMIT,
                offset = 0,
            )
        }
    }

    fun clearSearch() {
        draft.update {
            it.copy(
                nameQuery = "",
                countryQuery = "",
                errorMessage = null,
            )
        }
        loadPopular()
    }

    fun togglePreview(station: Station) {
        val currentPlayback = playerController.state.value
        val activeUuid = currentPlayback.currentStation?.stationUuid
        if (activeUuid != null && activeUuid.equals(station.stationUuid, ignoreCase = true)) {
            playerController.togglePlayPause()
        } else {
            playerController.play(station)
        }
    }

    fun saveStation(station: Station) {
        if (station.stationUuid.isBlank()) return
        viewModelScope.launch {
            draft.update { it.copy(errorMessage = null) }
            runCatching {
                libraryRepository.saveRemoteStation(station)
            }.onFailure { err ->
                draft.update {
                    it.copy(errorMessage = err.message ?: "Não foi possível salvar a estação.")
                }
            }
        }
    }

    fun onManualNameChange(value: String) {
        draft.update { it.copy(manualNameInput = value) }
    }

    fun onManualUrlChange(value: String) {
        draft.update { it.copy(manualUrlInput = value) }
    }

    fun addManualStation() {
        val current = draft.value
        val validation = StreamUrlValidator.validateManualStation(
            name = current.manualNameInput,
            url = current.manualUrlInput,
        )
        if (validation is ValidationResult.Invalid) {
            draft.update { it.copy(errorMessage = validation.message) }
            return
        }

        viewModelScope.launch {
            draft.update { it.copy(errorMessage = null) }
            libraryRepository.createManualStation(
                name = current.manualNameInput,
                url = current.manualUrlInput,
            ).onSuccess {
                draft.update {
                    it.copy(
                        manualNameInput = "",
                        manualUrlInput = "",
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                draft.update {
                    it.copy(errorMessage = err.message ?: "Não foi possível salvar a rádio manual.")
                }
            }
        }
    }

    fun startEditManual(station: LibraryStation) {
        draft.update {
            it.copy(
                editingManualStation = station,
                editNameInput = station.metadata.name,
                editUrlInput = station.metadata.preferredStreamUrl.orEmpty(),
                editErrorMessage = null,
            )
        }
    }

    fun onEditNameChange(value: String) {
        draft.update { it.copy(editNameInput = value, editErrorMessage = null) }
    }

    fun onEditUrlChange(value: String) {
        draft.update { it.copy(editUrlInput = value, editErrorMessage = null) }
    }

    fun dismissEditManual() {
        draft.update {
            it.copy(
                editingManualStation = null,
                editNameInput = "",
                editUrlInput = "",
                editErrorMessage = null,
            )
        }
    }

    fun confirmEditManual() {
        val current = draft.value
        val target = current.editingManualStation ?: return

        val validation = StreamUrlValidator.validateManualStation(
            name = current.editNameInput,
            url = current.editUrlInput,
        )
        if (validation is ValidationResult.Invalid) {
            draft.update { it.copy(editErrorMessage = validation.message) }
            return
        }

        viewModelScope.launch {
            libraryRepository.updateManualStation(
                uuid = target.uuid,
                name = current.editNameInput,
                url = current.editUrlInput,
            ).onSuccess {
                dismissEditManual()
            }.onFailure { err ->
                draft.update {
                    it.copy(editErrorMessage = err.message ?: "Não foi possível atualizar a rádio.")
                }
            }
        }
    }

    fun deleteManualStation(uuid: String) {
        viewModelScope.launch {
            draft.update { it.copy(errorMessage = null) }
            runCatching {
                libraryRepository.deleteStation(uuid)
            }.onSuccess {
                val activeUuid = playerController.state.value.currentStation?.stationUuid
                if (activeUuid != null && activeUuid.equals(uuid, ignoreCase = true)) {
                    playerController.stopAndClear()
                }
            }.onFailure { err ->
                draft.update {
                    it.copy(errorMessage = err.message ?: "Não foi possível remover a rádio manual.")
                }
            }
        }
    }

    fun dismissError() {
        draft.update { it.copy(errorMessage = null) }
    }

    private fun runStationQuery(loader: suspend () -> List<Station>) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            draft.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val list = loader()
                draft.update { it.copy(isLoading = false, results = list, errorMessage = null) }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                draft.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = t.message ?: "Falha ao buscar estações.",
                    )
                }
            }
        }
    }

    companion object {
        private const val DEFAULT_LIMIT = 50
    }
}
