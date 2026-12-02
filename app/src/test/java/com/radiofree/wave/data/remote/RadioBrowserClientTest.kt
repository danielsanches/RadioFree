package com.radiofree.wave.data.remote

import com.radiofree.wave.domain.model.Station
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RadioBrowserClientTest {
    private lateinit var primaryServer: MockWebServer
    private lateinit var fallbackServer: MockWebServer

    @Before
    fun setUp() {
        primaryServer = MockWebServer()
        fallbackServer = MockWebServer()
        primaryServer.start()
        fallbackServer.start()
    }

    @After
    fun tearDown() {
        primaryServer.shutdown()
        fallbackServer.shutdown()
    }

    @Test
    fun `searchStations parses all 18 fields filters empty stream urls and sends User-Agent`() = runTest {
        primaryServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(
                    """
                    [
                      {
                        "stationuuid": "uuid-1",
                        "name": "Jazz FM",
                        "url": "http://fallback.example/stream",
                        "url_resolved": "https://resolved.example/live.m3u8",
                        "homepage": "https://jazz.example",
                        "favicon": "https://jazz.example/icon.png",
                        "tags": "jazz,smooth",
                        "country": "Brazil",
                        "countrycode": "BR",
                        "state": "SP",
                        "language": "portuguese",
                        "languagecodes": "pt",
                        "votes": 42,
                        "codec": "AAC",
                        "bitrate": 128,
                        "hls": 1,
                        "clickcount": 1000,
                        "clicktrend": 5
                      },
                      {
                        "stationuuid": "uuid-empty",
                        "name": "Sem URL",
                        "url": "",
                        "url_resolved": "   "
                      }
                    ]
                    """.trimIndent(),
                ),
        )

        val client = RadioBrowserClient.create(
            baseUrls = listOf(primaryServer.url("/").toString()),
        )

        val stations = client.searchStations(name = "jazz", country = "Brazil", limit = 50, offset = 0)

        assertEquals(1, stations.size)
        val s = stations.first()
        assertEquals("uuid-1", s.stationUuid)
        assertEquals("Jazz FM", s.name)
        assertEquals("https://resolved.example/live.m3u8", s.preferredStreamUrl)
        assertTrue(s.isHlsStream)
        assertEquals("Brazil · AAC · 128 kbps", s.technicalSubtitle)
        assertEquals(42, s.votes)
        assertEquals("BR", s.countryCode)
        assertEquals("SP", s.state)
        assertEquals("portuguese", s.language)
        assertEquals("pt", s.languageCodes)
        assertEquals(1000, s.clickCount)
        assertEquals(5, s.clickTrend)

        val recorded = primaryServer.takeRequest()
        assertEquals(RadioBrowserClient.USER_AGENT, recorded.getHeader("User-Agent"))
        assertTrue(recorded.path!!.startsWith("/json/stations/search"))
    }

    @Test
    fun `getTopStations caches within TTL and reloads after expiration`() = runTest {
        var currentTimeMs = 1_000L
        val cache = ResponseCache<List<Station>>(
            defaultTtlMs = 5 * 60_000L,
            clock = { currentTimeMs },
        )

        val body1 = """[{"stationuuid":"1","name":"One","url":"https://a.test/1.mp3","hls":0}]"""
        val body2 = """[{"stationuuid":"2","name":"Two","url":"https://b.test/2.mp3","hls":0}]"""
        primaryServer.enqueue(MockResponse().setResponseCode(200).setBody(body1))
        primaryServer.enqueue(MockResponse().setResponseCode(200).setBody(body2))

        val client = RadioBrowserClient.create(
            baseUrls = listOf(primaryServer.url("/").toString()),
            cache = cache,
        )

        val first = client.getTopStations(TopStationsKind.CLICKS)
        assertEquals("One", first.single().name)
        assertFalse(first.single().isHlsStream)

        // Dentro dos 5 minutos -> deve usar cache sem nova requisição HTTP
        currentTimeMs += 4 * 60_000L
        val cached = client.getTopStations(TopStationsKind.CLICKS)
        assertEquals("One", cached.single().name)
        assertEquals(1, primaryServer.requestCount)

        // Após 5 minutos -> cache expirado, deve consultar rede novamente
        currentTimeMs += 2 * 60_000L
        val refreshed = client.getTopStations(TopStationsKind.CLICKS)
        assertEquals("Two", refreshed.single().name)
        assertEquals(2, primaryServer.requestCount)
    }

    @Test
    fun `falls back to secondary mirror when primary returns 503`() = runTest {
        primaryServer.enqueue(MockResponse().setResponseCode(503))
        fallbackServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""[{"stationuuid":"fb-1","name":"Mirror OK","url":"http://mirror.test/s.mp3"}]"""),
        )

        val client = RadioBrowserClient.create(
            baseUrls = listOf(
                primaryServer.url("/").toString(),
                fallbackServer.url("/").toString(),
            ),
        )

        val result = client.getTopStations(TopStationsKind.VOTES)
        assertEquals("Mirror OK", result.single().name)
        assertEquals("/json/stations/topvote?limit=50&offset=0", fallbackServer.takeRequest().path)
    }

    @Test
    fun `getStationsByUuid posts deduplicated uuids`() = runTest {
        primaryServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("""[{"stationuuid":"u1","name":"Rádio 1","url":"https://r1.test/s.mp3"}]"""),
        )

        val client = RadioBrowserClient.create(
            baseUrls = listOf(primaryServer.url("/").toString()),
        )

        val result = client.getStationsByUuid(listOf("u1", " u1 ", "", "u2"))
        assertEquals(1, result.size)

        val recorded = primaryServer.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/json/stations/byuuid", recorded.path)
        assertEquals(RadioBrowserClient.USER_AGENT, recorded.getHeader("User-Agent"))
        assertEquals("""{"uuids":["u1","u2"]}""", recorded.body.readUtf8())
    }

    @Test
    fun `getStationsByUuid skips network call when input is empty or blank`() = runTest {
        val client = RadioBrowserClient.create(
            baseUrls = listOf(primaryServer.url("/").toString()),
        )

        val result = client.getStationsByUuid(listOf("", "   "))
        assertTrue(result.isEmpty())
        assertEquals(0, primaryServer.requestCount)
    }
}
