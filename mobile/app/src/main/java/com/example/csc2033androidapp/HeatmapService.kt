package com.example.csc2033androidapp

import android.util.Log
import com.example.csc2033androidapp.HeatmapData
import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.serialization.json.Json

/**
 * Service for fetching heatmap data from the backend
 */
class HeatmapService {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Fetches heatmap data from the backend
     * @return List of heatmap data points or empty list if fetch fails
     */
    suspend fun fetchHeatmapData(): List<HeatmapData> {
        return try {
            val response = httpClient.get("http://ec2-54-165-7-140.compute-1.amazonaws.com/heatmap")
            response.body<List<HeatmapData>>()
        } catch (e: Exception) {
            Log.e("HeatmapService", "Failed to fetch heatmap data", e)
            emptyList()
        }
    }
}