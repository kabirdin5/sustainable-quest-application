package com.example.csc2033androidapp.com.example.csc2033androidapp

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.csc2033androidapp.HeatmapData
import com.example.csc2033androidapp.HeatmapService
import com.example.csc2033androidapp.Location
import com.example.csc2033androidapp.httpClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class HeatmapServiceTest {

    private lateinit var mockEngine: MockEngine
    private lateinit var json: Json
    private lateinit var originalHttpClient: HttpClient
    private lateinit var mockHttpClient: HttpClient

    @Before
    fun setup() {
        json = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

        // Store original client to restore later
        originalHttpClient = httpClient

        // Create mock response data
        val mockData = listOf(
            HeatmapData(
                location = Location(
                    type = "Point",
                    coordinates = listOf(-1.6178, 54.9783) // Newcastle coordinates (lng, lat)
                ),
                strength = 8,
                validationTime = Instant.now().toString()
            ),
            HeatmapData(
                location = Location(
                    type = "Point",
                    coordinates = listOf(-1.6100, 54.9700) // nearby location
                ),
                strength = 5,
                validationTime = Instant.now().toString()
            )
        )

        // Configure mock engine
        mockEngine = MockEngine.Companion { request ->
            if (request.url.toString() == "http://ec2-98-82-3-82.compute-1.amazonaws.com/heatmap") {
                respond(
                    content = ByteReadChannel(json.encodeToString(mockData)),
                    status = HttpStatusCode.Companion.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            } else {
                respond(
                    content = ByteReadChannel("Not found"),
                    status = HttpStatusCode.Companion.NotFound
                )
            }
        }

        // Create mock client
        mockHttpClient = HttpClient(mockEngine)

        // Replace the real client with mock
        httpClient = mockHttpClient
    }

    @After
    fun tearDown() {
        // Restore original client
        httpClient = originalHttpClient
    }

    @Test
    fun heatmapService_fetchesDataSuccessfully() = runBlocking {
        // Create service instance
        val service = HeatmapService()

        // Fetch data
        val result = service.fetchHeatmapData()

        // Verify data
        Assert.assertEquals(2, result.size)

        // Check first point
        val firstPoint = result[0]
        Assert.assertEquals("Point", firstPoint.location.type)
        Assert.assertEquals(-1.6178, firstPoint.location.coordinates[0], 0.0001)
        Assert.assertEquals(54.9783, firstPoint.location.coordinates[1], 0.0001)
        Assert.assertEquals(8, firstPoint.strength)

        // Check second point
        val secondPoint = result[1]
        Assert.assertEquals("Point", secondPoint.location.type)
        Assert.assertEquals(-1.6100, secondPoint.location.coordinates[0], 0.0001)
        Assert.assertEquals(54.9700, secondPoint.location.coordinates[1], 0.0001)
        Assert.assertEquals(5, secondPoint.strength)
    }

    @Test
    fun heatmapService_handlesErrorGracefully() = runBlocking {
        // Configure mock engine to fail
        httpClient = HttpClient(MockEngine.Companion { _ ->
            respond(
                content = ByteReadChannel("Internal server error"),
                status = HttpStatusCode.Companion.InternalServerError
            )
        })

        // Create service instance
        val service = HeatmapService()

        // Fetch data
        val result = service.fetchHeatmapData()

        // Verify empty result on error
        Assert.assertTrue(result.isEmpty())
    }
}