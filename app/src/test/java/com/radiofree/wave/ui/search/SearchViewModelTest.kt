package com.radiofree.wave.ui.search

import com.radiofree.wave.data.local.LibraryStationDao
import com.radiofree.wave.data.local.LibraryStationEntity
import com.radiofree.wave.data.remote.RadioBrowserClient
import com.radiofree.wave.data.remote.ResponseCache
import com.radiofree.wave.data.repository.LibraryRepository
import com.radiofree.wave.domain.model.PlaybackStatus
import com.radiofree.wave.domain.model.Station
import com.radiofree.wave.testutil.FakePlayerController
import com.radiofree.wave.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var server: MockWebServer
    private lateinit var dao: InMemoryDao
    private lateinit var client: RadioBrowserClient
    private lateinit var repo: LibraryRepository
    private lateinit var player: FakePlayerController

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        dao = InMemoryDao()
        client = RadioBrowserClient.create(
            baseUrls = listOf(server.url("/").toString()),
            cache = ResponseCache(defaultTtlMs = 0L),
        )
        repo = LibraryRepository(dao = dao, radioBrowserClient = client)
        player = FakePlayerController()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `initializes loading popular stations and supports search and clearSearch`() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """[{"stationuuid":"pop-1","name":"Popular FM","url":"https://pop.test/live"}]""",
            ),
        )
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """[{"stationuuid":"jazz-1","name":"Jazz Brasil","url":"https://jazz.test/live"}]""",
            ),
        )
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """[{"stationuuid":"pop-1","name":"Popular FM","url":"https://pop.test/live"}]""",
            ),
        )

        val vm = SearchViewModel(client, repo, player)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        val initialState = vm.uiState.first { !it.isLoading && it.results.isNotEmpty() }
        assertEquals(listOf("pop-1"), initialState.results.map { it.stationUuid })
        assertTrue(server.takeRequest().path!!.startsWith("/json/stations/topclick"))

        vm.onNameQueryChange("jazz")
        vm.onCountryQueryChange("Brazil")
        vm.search()

        val searchState = vm.uiState.first { !it.isLoading && it.results.firstOrNull()?.stationUuid == "jazz-1" }
        assertEquals("Jazz Brasil", searchState.results.single().name)
        val searchReq = server.takeRequest()
        assertTrue(searchReq.path!!.contains("name=jazz"))
        assertTrue(searchReq.path!!.contains("country=Brazil"))

        vm.clearSearch()
        val clearedState = vm.uiState.first { !it.isLoading && it.results.firstOrNull()?.stationUuid == "pop-1" }
        assertEquals("", clearedState.nameQuery)
        assertEquals("", clearedState.countryQuery)

        job.cancel()
    }

    @Test
    fun `togglePreview and saveStation update playback and savedUuids`() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setBody("[]"))
        val vm = SearchViewModel(client, repo, player)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        val station = Station(stationUuid = "ST-1", name = "Rock FM", url = "https://rock.test/live")
        vm.togglePreview(station)
        assertEquals(1, player.playCalls)
        assertEquals("ST-1", vm.uiState.value.playingStationUuid)
        assertTrue(vm.uiState.value.isPlaying)

        vm.togglePreview(station)
        assertEquals(1, player.toggleCalls)
        assertEquals(PlaybackStatus.PAUSED, player.state.value.status)

        vm.saveStation(station)
        val savedState = vm.uiState.first { it.savedUuids.contains("st-1") }
        assertTrue(savedState.savedUuids.contains("st-1"))

        job.cancel()
    }

    @Test
    fun `manual station add edit validation and delete stop active player`() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setBody("[]"))
        val vm = SearchViewModel(client, repo, player)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        vm.selectTab(SearchTab.CUSTOM)
        vm.onManualNameChange(" ")
        vm.onManualUrlChange("https://ok.test/stream")
        vm.addManualStation()
        assertEquals("Informe um nome para a estação manual.", vm.uiState.value.errorMessage)

        vm.onManualNameChange("Viola Caipira")
        vm.onManualUrlChange("ftp://invalida.test/stream")
        vm.addManualStation()
        assertEquals("A URL precisa começar com http:// ou https://.", vm.uiState.value.errorMessage)

        vm.onManualUrlChange("https://viola.test/stream.mp3")
        vm.addManualStation()
        val addedState = vm.uiState.first { it.manualStations.size == 1 }
        assertEquals("", addedState.manualNameInput)
        assertEquals("", addedState.manualUrlInput)
        assertNull(addedState.errorMessage)

        val manual = addedState.manualStations.single()
        vm.startEditManual(manual)
        vm.onEditUrlChange("ftp://bad")
        vm.confirmEditManual()
        assertEquals("A URL precisa começar com http:// ou https://.", vm.uiState.value.editErrorMessage)

        vm.onEditNameChange("Viola HD")
        vm.onEditUrlChange("http://viola.test/hd.mp3")
        vm.confirmEditManual()
        val editedState = vm.uiState.first {
            it.editingManualStation == null && it.manualStations.firstOrNull()?.metadata?.name == "Viola HD"
        }
        assertEquals("http://viola.test/hd.mp3", editedState.manualStations.single().metadata.preferredStreamUrl)

        vm.togglePreview(editedState.manualStations.single().metadata)
        assertEquals(manual.uuid, vm.uiState.value.playingStationUuid)

        vm.deleteManualStation(manual.uuid)
        val afterDelete = vm.uiState.first { it.manualStations.isEmpty() }
        assertEquals(1, player.stopAndClearCalls)
        assertNull(afterDelete.playingStationUuid)

        job.cancel()
    }

    private class InMemoryDao : LibraryStationDao {
        private val flow = MutableStateFlow<Map<String, LibraryStationEntity>>(emptyMap())

        override fun observeAll(): Flow<List<LibraryStationEntity>> =
            flow.map { it.values.sortedByDescending { e -> e.updatedAtEpochMs } }

        override fun observeManualStations(): Flow<List<LibraryStationEntity>> =
            flow.map { it.values.filter { e -> e.isLocal }.sortedBy { e -> e.name.lowercase() } }

        override suspend fun getNonLocalStations(): List<LibraryStationEntity> =
            flow.value.values.filter { !it.isLocal }

        override suspend fun getByUuid(uuid: String): LibraryStationEntity? =
            flow.value[uuid]

        override suspend fun upsert(entity: LibraryStationEntity) {
            flow.value = flow.value + (entity.uuid to entity)
        }

        override suspend fun upsertAll(entities: List<LibraryStationEntity>) {
            val mutable = flow.value.toMutableMap()
            entities.forEach { mutable[it.uuid] = it }
            flow.value = mutable
        }

        override suspend fun deleteByUuid(uuid: String) {
            flow.value = flow.value - uuid
        }
    }
}
