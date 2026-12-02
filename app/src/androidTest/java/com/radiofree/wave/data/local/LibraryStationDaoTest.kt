package com.radiofree.wave.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibraryStationDaoTest {
    private lateinit var db: ShortwaveDatabase
    private lateinit var dao: LibraryStationDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, ShortwaveDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.libraryStationDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun observeAll_returnsStationsOrderedByUpdatedAtDesc() = runTest {
        dao.upsertAll(
            listOf(
                entity(uuid = "s1", name = "Antiga", isLocal = false, updatedAt = 1_000L),
                entity(uuid = "s2", name = "Recente", isLocal = true, updatedAt = 3_000L),
                entity(uuid = "s3", name = "Intermediaria", isLocal = false, updatedAt = 2_000L),
            ),
        )

        val observed = dao.observeAll().first()
        assertEquals(listOf("s2", "s3", "s1"), observed.map { it.uuid })
    }

    @Test
    fun observeManualStations_filtersLocalAndSortsCaseInsensitive() = runTest {
        dao.upsertAll(
            listOf(
                entity(uuid = "r1", name = "AAA Remota", isLocal = false, updatedAt = 5_000L),
                entity(uuid = "l1", name = "zeta", isLocal = true, updatedAt = 1_000L),
                entity(uuid = "l2", name = "Alfa", isLocal = true, updatedAt = 2_000L),
                entity(uuid = "l3", name = "beta", isLocal = true, updatedAt = 3_000L),
            ),
        )

        val manuals = dao.observeManualStations().first()
        assertEquals(listOf("Alfa", "beta", "zeta"), manuals.map { it.name })
    }

    @Test
    fun getNonLocalStations_upsert_and_deleteByUuid() = runTest {
        dao.upsert(entity(uuid = "local-1", name = "Manual", isLocal = true, updatedAt = 1_000L))
        dao.upsert(entity(uuid = "remote-1", name = "Remota", isLocal = false, updatedAt = 2_000L))

        val nonLocal = dao.getNonLocalStations()
        assertEquals(listOf("remote-1"), nonLocal.map { it.uuid })

        dao.upsert(entity(uuid = "remote-1", name = "Remota Editada", isLocal = false, updatedAt = 4_000L))
        assertEquals("Remota Editada", dao.getByUuid("remote-1")?.name)

        dao.deleteByUuid("remote-1")
        assertNull(dao.getByUuid("remote-1"))
    }

    private fun entity(
        uuid: String,
        name: String,
        isLocal: Boolean,
        updatedAt: Long,
    ): LibraryStationEntity = LibraryStationEntity(
        uuid = uuid,
        isLocal = isLocal,
        isOrphaned = false,
        name = name,
        url = "https://example.com/$uuid",
        urlResolved = "https://example.com/$uuid",
        createdAtEpochMs = 1_000L,
        updatedAtEpochMs = updatedAt,
    )
}
