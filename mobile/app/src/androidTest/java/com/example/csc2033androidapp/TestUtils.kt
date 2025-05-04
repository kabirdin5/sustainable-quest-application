package com.example.csc2033androidapp

import android.Manifest
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.idling.CountingIdlingResource
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.*
import java.util.concurrent.TimeUnit

/**
 * Utility functions for Android UI testing
 */
object TestUtils {

    // Create an idling resource for network calls
    val networkIdlingResource = CountingIdlingResource("NETWORK_IDLE")

    /**
     * Helper function to login if needed
     */
    fun loginIfNeeded(composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>) {
        if (Routes.startingScreen == composeRule.activity.intent.getStringExtra("startDestination")) {
            // If starting with login screen, need to simulate login first
            composeRule.onNodeWithText("Login").performClick()

            // Fill in credentials and click login
            composeRule.onNodeWithText("Username or Email").performTextInput("testuser")
            composeRule.onNodeWithText("Password").performTextInput("password123")
            composeRule.onNodeWithText("Login").performClick()

            // Wait for map to load
            composeRule.waitForIdle()
        }
    }

    /**
     * Helper function to wait for an element with text to be visible
     */
    fun waitForElementWithText(
        composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>,
        text: String,
        timeoutMillis: Long = 5000
    ) {
        composeRule.waitUntil(timeoutMillis = timeoutMillis) {
            composeRule.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /**
     * Helper function to wait for an element with content description to be visible
     */
    fun waitForElementWithContentDescription(
        composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>,
        contentDescription: String,
        timeoutMillis: Long = 5000
    ) {
        composeRule.waitUntil(timeoutMillis = timeoutMillis) {
            composeRule.onAllNodesWithContentDescription(contentDescription).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /**
     * Register network idling resource before network operations
     */
    fun registerIdlingResources() {
        IdlingRegistry.getInstance().register(networkIdlingResource)
    }

    /**
     * Unregister network idling resource after tests
     */
    fun unregisterIdlingResources() {
        IdlingRegistry.getInstance().unregister(networkIdlingResource)
    }

    /**
     * Helper function to generate mock heatmap data for testing
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun generateMockHeatmapDataForTesting(count: Int = 20): List<HeatmapData> {
        val newcastleLatLng = LatLng(54.9783, -1.6178)
        return HeatmapUtils.generateMockHeatmapData(newcastleLatLng, count, 0.5)
    }

    /**
     * Calculate distance between two points in kilometers
     */
    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371 // Earth radius in kilometers
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }
}