package com.example.csc2033androidapp

import android.os.Build
import androidx.annotation.RequiresApi
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.TileProvider
import com.google.maps.android.heatmaps.HeatmapTileProvider
import com.google.maps.android.heatmaps.WeightedLatLng
import com.example.csc2033androidapp.HeatmapData
import com.example.csc2033androidapp.Location
import kotlin.random.Random

/**
 * Utility functions for working with heatmap data
 */
object HeatmapUtils {

    /**
     * Creates a heatmap tile provider from a list of heatmap data points
     *
     * @param heatmapData The list of heatmap data points
     * @param radius The radius of influence for each point (default: 50)
     * @param opacity The opacity of the heatmap (default: 0.7)
     * @return A heatmap tile provider or null if no valid data
     */
    fun createHeatmapTileProvider(
        heatmapData: List<HeatmapData>,
        radius: Int = 50,
        opacity: Double = 0.7
    ): TileProvider? {
        if (heatmapData.isEmpty()) return null

        // Convert our heatmap data to weighted lat longs
        val weightedData = heatmapData
            .filter { it.location.coordinates.size >= 2 }
            .map { data ->
                // Note: Backend returns [longitude, latitude]
                val lng = data.location.coordinates[0]
                val lat = data.location.coordinates[1]

                // Create weighted point with strength as weight
                WeightedLatLng(LatLng(lat, lng), data.strength.toDouble())
            }

        if (weightedData.isEmpty()) return null

        // Create the heatmap tile provider
        return HeatmapTileProvider.Builder()
            .weightedData(weightedData)
            .radius(radius)
            .opacity(opacity)
            .build()
    }

    /**
     * Generates mock heatmap data for testing purposes
     *
     * @param center The center point around which to generate data
     * @param count Number of data points to generate
     * @param radiusInKm Radius in kilometers around the center to distribute points
     * @return List of mock heatmap data
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun generateMockHeatmapData(
        center: LatLng,
        count: Int = 50,
        radiusInKm: Double = 1.0
    ): List<HeatmapData> {
        val result = mutableListOf<HeatmapData>()
        val random = Random(System.currentTimeMillis())

        // Generate random points around the center
        for (i in 0 until count) {
            // Random angle in radians
            val angle = random.nextDouble() * 2 * Math.PI

            // Random distance (use square root to ensure uniform distribution)
            val distance = radiusInKm * Math.sqrt(random.nextDouble())

            // Convert polar to Cartesian coordinates
            // Approximate conversion (not accounting for earth's curvature for small distances)
            val lat = center.latitude + (distance * Math.sin(angle) / 111.0) // 1 degree lat ≈ 111 km
            val lng = center.longitude + (distance * Math.cos(angle) / (111.0 * Math.cos(Math.toRadians(center.latitude))))

            // Random strength between 1-10
            val strength = random.nextInt(1, 11)

            result.add(
                HeatmapData(
                    location = Location(
                        type = "Point",
                        coordinates = listOf(lng, lat) // Backend format: [lng, lat]
                    ),
                    strength = strength,
                    validationTime = java.time.Instant.now().toString()
                )
            )
        }

        // Create some hotspots (clusters) with higher intensity
        val hotspotCount = 3
        for (i in 0 until hotspotCount) {
            // Create hotspot within the radius
            val hotspotAngle = random.nextDouble() * 2 * Math.PI
            val hotspotDistance = radiusInKm * 0.7 * random.nextDouble()

            val hotspotLat = center.latitude + (hotspotDistance * Math.sin(hotspotAngle) / 111.0)
            val hotspotLng = center.longitude + (hotspotDistance * Math.cos(hotspotAngle) / (111.0 * Math.cos(Math.toRadians(center.latitude))))

            // Add 10-20 points in a tight cluster with high strength
            val clusterSize = random.nextInt(10, 21)
            val clusterRadius = 0.1 // 100 meters

            for (j in 0 until clusterSize) {
                val pointAngle = random.nextDouble() * 2 * Math.PI
                val pointDistance = clusterRadius * Math.sqrt(random.nextDouble())

                val lat = hotspotLat + (pointDistance * Math.sin(pointAngle) / 111.0)
                val lng = hotspotLng + (pointDistance * Math.cos(pointAngle) / (111.0 * Math.cos(Math.toRadians(hotspotLat))))

                // Higher strength for hotspot points (7-10)
                val strength = random.nextInt(7, 11)

                result.add(
                    HeatmapData(
                        location = Location(
                            type = "Point",
                            coordinates = listOf(lng, lat)
                        ),
                        strength = strength,
                        validationTime = java.time.Instant.now().toString()
                    )
                )
            }
        }

        return result
    }
}