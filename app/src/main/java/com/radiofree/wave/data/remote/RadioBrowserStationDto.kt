package com.radiofree.wave.data.remote

import com.radiofree.wave.domain.model.Station
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RadioBrowserStationDto(
    @SerialName("stationuuid") val stationUuid: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("url_resolved") val urlResolved: String? = null,
    @SerialName("homepage") val homepage: String? = null,
    @SerialName("favicon") val favicon: String? = null,
    @SerialName("tags") val tags: String? = null,
    @SerialName("country") val country: String? = null,
    @SerialName("countrycode") val countryCode: String? = null,
    @SerialName("state") val state: String? = null,
    @SerialName("language") val language: String? = null,
    @SerialName("languagecodes") val languageCodes: String? = null,
    @SerialName("votes") val votes: Int? = null,
    @SerialName("codec") val codec: String? = null,
    @SerialName("bitrate") val bitrate: Int? = null,
    @SerialName("hls") val hls: Int? = null,
    @SerialName("clickcount") val clickCount: Int? = null,
    @SerialName("clicktrend") val clickTrend: Int? = null,
)

@Serializable
data class ByUuidRequest(
    @SerialName("uuids") val uuids: List<String>,
)

fun RadioBrowserStationDto.toDomain(): Station = Station(
    stationUuid = stationUuid.orEmpty(),
    name = name.orEmpty(),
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
)
