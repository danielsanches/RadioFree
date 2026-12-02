package com.radiofree.wave.data.remote

import com.radiofree.wave.domain.model.Station
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

enum class TopStationsKind {
    CLICKS,
    VOTES,
}

/**
 * Cliente para consulta ao diretório público radio-browser.info com cache TTL e fallback entre mirrors.
 */
class RadioBrowserClient(
    private val apis: List<RadioBrowserApi>,
    private val cache: ResponseCache<List<Station>> = ResponseCache(),
    private val cacheTtlMs: Long = ResponseCache.DEFAULT_TTL_MS,
) {
    init {
        require(apis.isNotEmpty()) { "Ao menos uma instância de RadioBrowserApi deve ser fornecida." }
    }

    suspend fun getTopStations(
        kind: TopStationsKind = TopStationsKind.CLICKS,
        limit: Int = 50,
        offset: Int = 0,
    ): List<Station> {
        val key = "top:${kind.name.lowercase()}:$limit:$offset"
        return cache.getOrPut(key, cacheTtlMs) {
            executeWithFallback { api ->
                val raw = when (kind) {
                    TopStationsKind.CLICKS -> api.topClickStations(limit = limit, offset = offset)
                    TopStationsKind.VOTES -> api.topVoteStations(limit = limit, offset = offset)
                }
                raw.map { it.toDomain() }
                    .filter { it.preferredStreamUrl != null }
            }
        }
    }

    suspend fun searchStations(
        name: String? = null,
        country: String? = null,
        limit: Int = 50,
        offset: Int = 0,
    ): List<Station> {
        val normalizedName = name?.trim()?.takeIf { it.isNotEmpty() }
        val normalizedCountry = country?.trim()?.takeIf { it.isNotEmpty() }

        val params = sortedMapOf<String, String>(
            "country" to normalizedCountry.orEmpty(),
            "limit" to limit.toString(),
            "name" to normalizedName.orEmpty(),
            "offset" to offset.toString(),
        )
        val cacheKey = "search:" + params.entries.joinToString("&") { "${it.key}=${it.value}" }

        return cache.getOrPut(cacheKey, cacheTtlMs) {
            executeWithFallback { api ->
                api.searchStations(
                    name = normalizedName,
                    country = normalizedCountry,
                    limit = limit,
                    offset = offset,
                ).map { it.toDomain() }
                    .filter { it.preferredStreamUrl != null }
            }
        }
    }

    suspend fun getStationsByUuid(uuids: List<String>): List<Station> {
        val distinctUuids = uuids.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (distinctUuids.isEmpty()) return emptyList()

        return executeWithFallback { api ->
            api.stationsByUuid(ByUuidRequest(distinctUuids)).map { it.toDomain() }
        }
    }

    private suspend fun <T> executeWithFallback(block: suspend (RadioBrowserApi) -> T): T {
        var lastError: Throwable? = null
        for (api in apis) {
            try {
                return block(api)
            } catch (ce: CancellationException) {
                throw ce
            } catch (io: IOException) {
                lastError = io
            } catch (http: HttpException) {
                if (http.code() >= 500) {
                    lastError = http
                } else {
                    throw http
                }
            }
        }
        throw lastError ?: IllegalStateException("Falha ao consultar servidores do RadioBrowser.")
    }

    companion object {
        const val USER_AGENT = "RadioFreeWave/1.0"

        val DEFAULT_BASE_URLS = listOf(
            "https://de1.api.radio-browser.info/",
            "https://at1.api.radio-browser.info/",
            "https://nl1.api.radio-browser.info/",
        )

        private val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            explicitNulls = false
        }

        fun defaultOkHttpClient(): OkHttpClient =
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", USER_AGENT)
                        .build()
                    chain.proceed(request)
                }
                .build()

        fun create(
            baseUrls: List<String> = DEFAULT_BASE_URLS,
            okHttpClient: OkHttpClient = defaultOkHttpClient(),
            cache: ResponseCache<List<Station>> = ResponseCache(),
        ): RadioBrowserClient {
            val mediaType = "application/json".toMediaType()
            val apis = baseUrls.map { baseUrl ->
                val normalized = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
                Retrofit.Builder()
                    .baseUrl(normalized)
                    .client(okHttpClient)
                    .addConverterFactory(json.asConverterFactory(mediaType))
                    .build()
                    .create(RadioBrowserApi::class.java)
            }
            return RadioBrowserClient(apis = apis, cache = cache)
        }
    }
}
