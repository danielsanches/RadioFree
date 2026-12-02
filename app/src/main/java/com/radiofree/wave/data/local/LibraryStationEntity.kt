package com.radiofree.wave.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.radiofree.wave.domain.model.LibraryStation
import com.radiofree.wave.domain.model.Station

@Entity(tableName = "library_stations")
data class LibraryStationEntity(
    @PrimaryKey val uuid: String,
    val isLocal: Boolean,
    val isOrphaned: Boolean,
    val name: String,
    val url: String? = null,
    val urlResolved: String? = null,
    val homepage: String? = null,
    val favicon: String? = null,
    val tags: String? = null,
    val country: String? = null,
    val countryCode: String? = null,
    val state: String? = null,
    val language: String? = null,
    val languageCodes: String? = null,
    val votes: Int? = null,
    val codec: String? = null,
    val bitrate: Int? = null,
    val hls: Int? = null,
    val clickCount: Int? = null,
    val clickTrend: Int? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

fun LibraryStationEntity.toDomain(): LibraryStation = LibraryStation(
    uuid = uuid,
    isLocal = isLocal,
    isOrphaned = isOrphaned,
    metadata = Station(
        stationUuid = uuid,
        name = name,
        url = url,
        urlResolved = urlResolved,
        homepage = homepage,
        favicon = favicon,
        tags = tags,
        country = country,
        countryCode = countryCode,
        state = state,
        language = language,
        languageCodes = languageCodes,
        votes = votes,
        codec = codec,
        bitrate = bitrate,
        hls = hls,
        clickCount = clickCount,
        clickTrend = clickTrend,
    ),
    updatedAtEpochMs = updatedAtEpochMs,
)

fun Station.toLibraryEntity(
    uuid: String = stationUuid,
    isLocal: Boolean,
    isOrphaned: Boolean,
    createdAtEpochMs: Long,
    updatedAtEpochMs: Long,
): LibraryStationEntity = LibraryStationEntity(
    uuid = uuid,
    isLocal = isLocal,
    isOrphaned = isOrphaned,
    name = name,
    url = url,
    urlResolved = urlResolved,
    homepage = homepage,
    favicon = favicon,
    tags = tags,
    country = country,
    countryCode = countryCode,
    state = state,
    language = language,
    languageCodes = languageCodes,
    votes = votes,
    codec = codec,
    bitrate = bitrate,
    hls = hls,
    clickCount = clickCount,
    clickTrend = clickTrend,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)
