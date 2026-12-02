package com.radiofree.wave.data.repository

import com.radiofree.wave.data.local.LibraryStationDao
import com.radiofree.wave.data.local.toDomain
import com.radiofree.wave.data.local.toLibraryEntity
import com.radiofree.wave.data.remote.RadioBrowserClient
import com.radiofree.wave.domain.model.LibraryStation
import com.radiofree.wave.domain.model.Station
import com.radiofree.wave.domain.model.StreamUrlValidator
import com.radiofree.wave.domain.model.ValidationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

data class SyncSummary(
    val totalChecked: Int,
    val updatedCount: Int,
    val orphanedCount: Int,
)

/**
 * Repositório único da biblioteca de estações (favoritas remotas e rádios manuais).
 */
class LibraryRepository(
    private val dao: LibraryStationDao,
    private val radioBrowserClient: RadioBrowserClient,
    private val clock: () -> Long = System::currentTimeMillis,
    private val uuidGenerator: () -> String = { UUID.randomUUID().toString() },
) {
    fun observeAll(): Flow<List<LibraryStation>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    fun observeManualStations(): Flow<List<LibraryStation>> =
        dao.observeManualStations().map { entities -> entities.map { it.toDomain() } }

    suspend fun saveRemoteStation(station: Station) {
        val uuid = station.stationUuid.trim()
        require(uuid.isNotEmpty()) { "Station UUID não pode ser vazio." }

        val now = clock()
        val existing = dao.getByUuid(uuid)
        val createdAt = existing?.createdAtEpochMs ?: now
        dao.upsert(
            station.toLibraryEntity(
                uuid = uuid,
                isLocal = false,
                isOrphaned = false,
                createdAtEpochMs = createdAt,
                updatedAtEpochMs = now,
            ),
        )
    }

    suspend fun createManualStation(name: String, url: String): Result<String> {
        val validation = StreamUrlValidator.validateManualStation(name, url)
        if (validation is ValidationResult.Invalid) {
            return Result.failure(IllegalArgumentException(validation.message))
        }

        val trimmedName = name.trim()
        val trimmedUrl = url.trim()
        val uuid = "local-${uuidGenerator().replace("-", "")}"
        val now = clock()

        val station = Station(
            stationUuid = uuid,
            name = trimmedName,
            url = trimmedUrl,
            urlResolved = trimmedUrl,
            homepage = trimmedUrl,
        )

        dao.upsert(
            station.toLibraryEntity(
                uuid = uuid,
                isLocal = true,
                isOrphaned = false,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            ),
        )
        return Result.success(uuid)
    }

    suspend fun updateManualStation(uuid: String, name: String, url: String): Result<Unit> {
        val validation = StreamUrlValidator.validateManualStation(name, url)
        if (validation is ValidationResult.Invalid) {
            return Result.failure(IllegalArgumentException(validation.message))
        }

        val trimmedName = name.trim()
        val trimmedUrl = url.trim()
        val existing = dao.getByUuid(uuid)
            ?: return Result.failure(NoSuchElementException("Estação manual não encontrada."))

        val now = clock()
        val station = Station(
            stationUuid = existing.uuid,
            name = trimmedName,
            url = trimmedUrl,
            urlResolved = trimmedUrl,
            homepage = trimmedUrl,
        )

        dao.upsert(
            station.toLibraryEntity(
                uuid = existing.uuid,
                isLocal = true,
                isOrphaned = false,
                createdAtEpochMs = existing.createdAtEpochMs,
                updatedAtEpochMs = now,
            ),
        )
        return Result.success(Unit)
    }

    suspend fun deleteStation(uuid: String) {
        dao.deleteByUuid(uuid)
    }

    suspend fun syncFromRadioBrowser(): Result<SyncSummary> {
        return try {
            val remoteStations = dao.getNonLocalStations()
            if (remoteStations.isEmpty()) {
                return Result.success(SyncSummary(totalChecked = 0, updatedCount = 0, orphanedCount = 0))
            }

            val uuids = remoteStations.map { it.uuid }.distinct()
            val freshByUuid = radioBrowserClient.getStationsByUuid(uuids)
                .filter { it.stationUuid.isNotBlank() }
                .associateBy { it.stationUuid.lowercase() }

            val now = clock()
            var updatedCount = 0
            var orphanedCount = 0

            val updatedEntities = remoteStations.map { current ->
                val fresh = freshByUuid[current.uuid.lowercase()]
                if (fresh != null) {
                    updatedCount++
                    fresh.toLibraryEntity(
                        uuid = current.uuid,
                        isLocal = false,
                        isOrphaned = false,
                        createdAtEpochMs = current.createdAtEpochMs,
                        updatedAtEpochMs = now,
                    )
                } else {
                    orphanedCount++
                    current.copy(
                        isOrphaned = true,
                        updatedAtEpochMs = now,
                    )
                }
            }

            dao.upsertAll(updatedEntities)
            Result.success(
                SyncSummary(
                    totalChecked = remoteStations.size,
                    updatedCount = updatedCount,
                    orphanedCount = orphanedCount,
                ),
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }
}
