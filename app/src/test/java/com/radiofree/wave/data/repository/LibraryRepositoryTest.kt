package com.radiofree.wave.data.repository

import com.radiofree.wave.data.local.LibraryStationDao
import com.radiofree.wave.data.local.LibraryStationEntity
import com.radiofree.wave.data.remote.RadioBrowserClient
import com.radiofree.wave.domain.model.Station
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LibraryRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var dao: FakeLibraryStationDao
    private var nowMs: Long = 10_000L
    private var nextUuidSeq: Int = 1

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        dao = FakeLibraryStationDao()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun createRepo(): LibraryRepository {
        val client = RadioBrowserClient.create(baseUrls = listOf(server.url("/").toString()))
        return LibraryRepository(
            dao = dao,
            radioBrowserClient = client,
            clock = { nowMs },
            uuidGenerator = { "00000000-0000-0000-0000-00000000000${nextUuidSeq++}" },
        )
    }

    @Test
    fun `saveRemoteStation inserts and updates preserving createdAt and sorting by updatedAt DESC`() = runTest {
        val repo = createRepo()

        nowMs = 1_000L
        repo.saveRemoteStation(Station(stationUuid = "s1", name = "Station 1", url = "https://1.test/s"))
        nowMs = 2_000L
        repo.saveRemoteStation(Station(stationUuid = "s2", name = "Station 2", url = "https://2.test/s"))

        val firstList = repo.observeAll().first()
        assertEquals(listOf("s2", "s1"), firstList.map { it.uuid })

        nowMs = 3_000L
        repo.saveRemoteStation(Station(stationUuid = "s1", name = "Station 1 Updated", url = "https://1.test/s2"))

        val updatedList = repo.observeAll().first()
        assertEquals(listOf("s1", "s2"), updatedList.map { it.uuid })
        assertEquals("Station 1 Updated", updatedList.first().metadata.name)
        assertEquals(1_000L, dao.getByUuid("s1")?.createdAtEpochMs)
        assertEquals(3_000L, dao.getByUuid("s1")?.updatedAtEpochMs)
    }

    @Test
    fun `create update and delete manual stations`() = runTest {
        val repo = createRepo()

        val invalid = repo.createManualStation("Rádio X", "ftp://bad.test/s")
        assertTrue(invalid.isFailure)

        nowMs = 5_000L
        val resZ = repo.createManualStation("Zeta FM", "https://z.test/live.mp3")
        val resA = repo.createManualStation("Alfa FM", "http://a.test/live")
        assertTrue(resZ.isSuccess)
        assertTrue(resA.isSuccess)

        val uuidZ = resZ.getOrThrow()
        assertTrue(uuidZ.startsWith("local-"))

        val manuals = repo.observeManualStations().first()
        assertEquals(listOf("Alfa FM", "Zeta FM"), manuals.map { it.metadata.name })
        assertTrue(manuals.all { it.isLocal })

        nowMs = 6_000L
        val upd = repo.updateManualStation(uuidZ, "Beta FM", "https://beta.test/live.mp3")
        assertTrue(upd.isSuccess)
        assertEquals(5_000L, dao.getByUuid(uuidZ)?.createdAtEpochMs)
        assertEquals(listOf("Alfa FM", "Beta FM"), repo.observeManualStations().first().map { it.metadata.name })

        repo.deleteStation(uuidZ)
        assertEquals(listOf("Alfa FM"), repo.observeManualStations().first().map { it.metadata.name })
    }

    @Test
    fun `updateManualStation fails on invalid url or missing uuid and preserves createdAt on success`() = runTest {
        val repo = createRepo()
        nowMs = 2_000L
        val uuid = repo.createManualStation("Original", "https://orig.test/live").getOrThrow()

        val invalidUrl = repo.updateManualStation(uuid, "Editado", "ftp://invalido.test/live")
        assertTrue(invalidUrl.isFailure)

        val notFound = repo.updateManualStation("local-inexistente", "Editado", "https://ok.test/live")
        assertTrue(notFound.isFailure)
        assertTrue(notFound.exceptionOrNull() is NoSuchElementException)

        nowMs = 8_500L
        val success = repo.updateManualStation(uuid, "  Renomeada  ", "  http://nova.test/stream  ")
        assertTrue(success.isSuccess)

        val stored = dao.getByUuid(uuid)!!
        assertEquals("Renomeada", stored.name)
        assertEquals("http://nova.test/stream", stored.url)
        assertEquals("http://nova.test/stream", stored.urlResolved)
        assertEquals("http://nova.test/stream", stored.homepage)
        assertEquals(2_000L, stored.createdAtEpochMs)
        assertEquals(8_500L, stored.updatedAtEpochMs)
    }

    @Test
    fun `syncFromRadioBrowser excludes local stations and marks missing remote stations as orphaned`() = runTest {
        val repo = createRepo()

        nowMs = 1_000L
        repo.createManualStation("Minha Rádio Local", "https://local.test/stream.mp3")
        repo.saveRemoteStation(Station(stationUuid = "remote-ok", name = "Old Name", url = "https://ok.test/old"))
        repo.saveRemoteStation(Station(stationUuid = "remote-gone", name = "Gone FM", url = "https://gone.test/s"))

        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    [
                      {
                        "stationuuid": "remote-ok",
                        "name": "New Name",
                        "url": "https://ok.test/new",
                        "codec": "AAC",
                        "bitrate": 192
                      }
                    ]
                    """.trimIndent(),
                ),
        )

        nowMs = 9_000L
        val summary = repo.syncFromRadioBrowser().getOrThrow()
        assertEquals(SyncSummary(totalChecked = 2, updatedCount = 1, orphanedCount = 1), summary)

        val recorded = server.takeRequest()
        val body = recorded.body.readUtf8()
        assertFalse(body.contains("local-"))
        assertTrue(body.contains("remote-ok"))
        assertTrue(body.contains("remote-gone"))

        val all = repo.observeAll().first().associateBy { it.uuid }
        assertEquals("New Name", all.getValue("remote-ok").metadata.name)
        assertFalse(all.getValue("remote-ok").isOrphaned)
        assertTrue(all.getValue("remote-gone").isOrphaned)
    }

    @Test
    fun `syncFromRadioBrowser skips network when only local stations exist`() = runTest {
        val repo = createRepo()
        repo.createManualStation("Local Only", "https://local.test/stream")

        val summary = repo.syncFromRadioBrowser().getOrThrow()
        assertEquals(SyncSummary(totalChecked = 0, updatedCount = 0, orphanedCount = 0), summary)
        assertEquals(0, server.requestCount)
    }

    private class FakeLibraryStationDao : LibraryStationDao {
        private val state = MutableStateFlow<Map<String, LibraryStationEntity>>(emptyMap())

        override fun observeAll(): Flow<List<LibraryStationEntity>> =
            state.map { map -> map.values.sortedByDescending { it.updatedAtEpochMs } }

        override fun observeManualStations(): Flow<List<LibraryStationEntity>> =
            state.map { map ->
                map.values
                    .filter { it.isLocal }
                    .sortedBy { it.name.lowercase() }
            }

        override suspend fun getNonLocalStations(): List<LibraryStationEntity> =
            state.value.values.filter { !it.isLocal }

        override suspend fun getByUuid(uuid: String): LibraryStationEntity? =
            state.value[uuid]

        override suspend fun upsert(entity: LibraryStationEntity) {
            state.value = state.value + (entity.uuid to entity)
        }

        override suspend fun upsertAll(entities: List<LibraryStationEntity>) {
            val mutable = state.value.toMutableMap()
            entities.forEach { mutable[it.uuid] = it }
            state.value = mutable
        }

        override suspend fun deleteByUuid(uuid: String) {
            state.value = state.value - uuid
        }
    }
}
