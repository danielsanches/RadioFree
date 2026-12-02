package com.radiofree.wave.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryStationDao {
    @Query("SELECT * FROM library_stations ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<LibraryStationEntity>>

    @Query("SELECT * FROM library_stations WHERE isLocal = 1 ORDER BY name COLLATE NOCASE ASC")
    fun observeManualStations(): Flow<List<LibraryStationEntity>>

    @Query("SELECT * FROM library_stations WHERE isLocal = 0")
    suspend fun getNonLocalStations(): List<LibraryStationEntity>

    @Query("SELECT * FROM library_stations WHERE uuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): LibraryStationEntity?

    @Upsert
    suspend fun upsert(entity: LibraryStationEntity)

    @Upsert
    suspend fun upsertAll(entities: List<LibraryStationEntity>)

    @Query("DELETE FROM library_stations WHERE uuid = :uuid")
    suspend fun deleteByUuid(uuid: String)
}
