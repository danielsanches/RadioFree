package com.radiofree.wave.ui.home

import com.radiofree.wave.data.local.LibraryStationDao
import com.radiofree.wave.data.local.LibraryStationEntity
import com.radiofree.wave.data.remote.RadioBrowserClient
import com.radiofree.wave.data.repository.LibraryRepository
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var server: MockWebServer
    private lateinit var dao: InMemoryDao
    private lateinit var repo: LibraryRepository
    private lateinit var player: FakePlayerController

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        dao = InMemoryDao()
        repo = LibraryRepository(
            dao = dao,
            radioBrowserClient = RadioBrowserClient.create(baseUrls = listOf(server.url("/").toString())),
        )
        player = FakePlayerController()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `emits empty list when repository has no stations`() = runTest {
        val vm = HomeViewModel(repo, player)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        assertFalse(vm.uiState.value.isLoading)
        assertTrue(vm.uiState.value.stations.isEmpty())
        assertNull(vm.uiState.value.playingStationUuid)

        job.cancel()
    }

    @Test
    fun `removing active station stops player while removing inactive station preserves playback`() = runTest {
        repo.saveRemoteStation(Station(stationUuid = "s1", name = "One", url = "https://1.test/s"))
        repo.saveRemoteStation(Station(stationUuid = "s2", name = "Two", url = "https://2.test/s"))

        val vm = HomeViewModel(repo, player)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        val firstStation = vm.uiState.value.stations.first { it.uuid == "s1" }
        vm.playStation(firstStation)
        assertEquals("s1", vm.uiState.value.playingStationUuid)

        // Remover estação diferente não interrompe reprodução
        vm.removeStation("s2")
        assertEquals(0, player.stopAndClearCalls)
        assertEquals("s1", vm.uiState.value.playingStationUuid)

        // Remover estação ativa deve limpar reprodução
        vm.removeStation("s1")
        assertEquals(1, player.stopAndClearCalls)
        assertNull(vm.uiState.value.playingStationUuid)

        job.cancel()
    }

    @Test
    fun `syncLibrary surfaces error and dismissError clears it`() = runTest {
        repo.saveRemoteStation(Station(stationUuid = "s1", name = "One", url = "https://1.test/s"))
        server.enqueue(MockResponse().setResponseCode(500))

        val vm = HomeViewModel(repo, player)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        vm.syncLibrary()
        val errorState = vm.uiState.first { !it.isSyncing && !it.errorMessage.isNullOrBlank() }
        assertFalse(errorState.isSyncing)
        assertTrue(!errorState.errorMessage.isNullOrBlank())

        vm.dismissError()
        assertNull(vm.uiState.value.errorMessage)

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
