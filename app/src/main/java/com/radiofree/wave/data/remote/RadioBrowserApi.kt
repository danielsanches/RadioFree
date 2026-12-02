package com.radiofree.wave.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface RadioBrowserApi {
    @GET("json/stations/search")
    suspend fun searchStations(
        @Query("name") name: String? = null,
        @Query("country") country: String? = null,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): List<RadioBrowserStationDto>

    @GET("json/stations/topclick")
    suspend fun topClickStations(
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): List<RadioBrowserStationDto>

    @GET("json/stations/topvote")
    suspend fun topVoteStations(
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
    ): List<RadioBrowserStationDto>

    @POST("json/stations/byuuid")
    suspend fun stationsByUuid(
        @Body body: ByUuidRequest,
    ): List<RadioBrowserStationDto>
}
