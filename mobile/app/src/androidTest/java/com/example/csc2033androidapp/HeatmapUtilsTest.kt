package com.example.csc2033androidapp

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.heatmaps.WeightedLatLng
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class HeatmapUtilsTest {

    @Test
    fun createHeatmapTileProvider_withValidData_returnsTileProvider() {
        // Create sample heatmap data
        val heatmapData = listOf(
            HeatmapData(
                location = Location("Point", listOf(-1.6178, 54.9783)),
                strength = 8,
                validationTime = Instant.now().toString()
            ),
            HeatmapData(
                location = Location("Point", listOf(-1.6100, 54.9700)),
                strength = 5,
                validationTime = Instant.now().toString()
            )
        )

        // Create tile provider
        val tileProvider = HeatmapUtils.createHeatmapTileProvider(heatmapData)

        // Verify tile provider is created
        assertNotNull("Tile provider should not be null", tileProvider)
    }

    @Test
    fun createHeatmapTileProvider_withEmptyData_returnsNull() {
        // Create empty heatmap data
        val heatmapData = emptyList<HeatmapData>()

        // Create tile provider
        val tileProvider = HeatmapUtils.createHeatmapTileProvider(heatmapData)

        // Verify tile provider is null
        assertNull("Tile provider should be null for empty data", tileProvider)
    }

    @Test
    fun createHeatmapTileProvider_withInvalidCoordinates_filtersOutInvalidPoints() {
        // Create heatmap data with invalid coordinates
        val heatmapData = listOf(
            HeatmapData(
                location = Location("Point", listOf(-1.6178, 54.9783)), // valid
                strength = 8,
                validationTime = Instant.now().toString()
            ),
            HeatmapData(
                location = Location("Point", listOf()), // invalid - empty coordinates
                strength = 5,
                validationTime = Instant.now().toString()
            )
        )

        // Create tile provider
        val tileProvider = HeatmapUtils.createHeatmapTileProvider(heatmapData)

        // Verify tile provider is created (with valid points only)
        assertNotNull("Tile provider should be created with valid points", tileProvider)
    }

    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.O)
    @Test
    fun generateMockHeatmapData_createsExpectedNumberOfPoints() {
        // Create center point
        val center = LatLng(54.9783, -1.6178) // Newcastle

        // Generate mock data
        val result = HeatmapUtils.generateMockHeatmapData(center, 30, 0.5)

        // Verify number of points
        // Note: The implementation adds 3 hotspots with 10-20 points each,
        // so the total will be more than the requested 30
        assertTrue("Should generate at least the requested number of points", result.size >= 30)

        // Verify coordinates format
        result.forEach { point ->
            assertEquals("Point type should be 'Point'", "Point", point.location.type)
            assertEquals("Coordinates list should have 2 elements", 2, point.location.coordinates.size)
            assertTrue("Strength should be between 1 and 10", point.strength in 1..10)
        }
    }

    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.O)
    @Test
    fun generateMockHeatmapData_pointsAreWithinSpecifiedRadius() {
        // Create center point
        val center = LatLng(54.9783, -1.6178) // Newcastle
        val radiusKm = 0.5

        // Generate mock data
        val result = HeatmapUtils.generateMockHeatmapData(center, 30, radiusKm)

        // Verify points are within radius
        result.forEach { point ->
            val lng = point.location.coordinates[0]
            val lat = point.location.coordinates[1]

            val distance = TestUtils.calculateDistance(center.latitude, center.longitude, lat, lng)
            assertTrue("Point should be within the specified radius", distance <= radiusKm)
        }
    }

    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.O)
    @Test
    fun generateMockHeatmapData_createsHotspots() {
        // Create center point
        val center = LatLng(54.9783, -1.6178) // Newcastle

        // Generate mock data
        val result = HeatmapUtils.generateMockHeatmapData(center, 30, 0.5)

        // Count points with high strength (7-10) which would be hotspots
        val hotspotPoints = result.count { it.strength >= 7 }

        // We should have a reasonable number of hotspot points
        // The implementation creates 3 hotspots with 10-20 points each, with strength 7-10
        assertTrue("Should have a significant number of hotspot points", hotspotPoints >= 10)
    }
}