package com.example.csc2033androidapp

import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class HeatmapData(
    val location: Location,
    val strength: Int,
    val validationTime: String
)

@Serializable
data class Location(
    val type: String,
    val coordinates: List<Double> // [longitude, latitude]
)