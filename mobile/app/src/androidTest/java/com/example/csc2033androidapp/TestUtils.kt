package com.example.csc2033androidapp

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.idling.CountingIdlingResource
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.filters.SdkSuppress
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.*
import java.util.concurrent.TimeUnit

object TestUtils {

    val networkIdlingResource = CountingIdlingResource("NETWORK_IDLE")

    fun loginIfNeeded(composeRule: AndroidComposeTestRule<*, *>) { // Updated parameter type
        if (Routes.startingScreen == composeRule.activity.intent.getStringExtra("startDestination")) {
            composeRule.onNodeWithText("Login").performClick()
            composeRule.onNodeWithText("Username or Email").performTextInput("testuser")
            composeRule.onNodeWithText("Password").performTextInput("password123")
            composeRule.onNodeWithText("Login").performClick()
            composeRule.waitForIdle()
        }
    }

    fun waitForElementWithText(
        composeRule: AndroidComposeTestRule<*, *>,  // Updated parameter type
        text: String,
        timeoutMillis: Long = 5000
    ) {
        composeRule.waitUntil(timeoutMillis = timeoutMillis) {
            composeRule.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun waitForElementWithContentDescription(
        composeRule: AndroidComposeTestRule<*, *>,  // Updated parameter type
        contentDescription: String,
        timeoutMillis: Long = 5000
    ) {
        composeRule.waitUntil(timeoutMillis = timeoutMillis) {
            composeRule.onAllNodesWithContentDescription(contentDescription).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun registerIdlingResources() {
        IdlingRegistry.getInstance().register(networkIdlingResource)
    }

    fun unregisterIdlingResources() {
        IdlingRegistry.getInstance().unregister(networkIdlingResource)
    }

    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.O)
    fun generateMockHeatmapDataForTesting(count: Int = 20): List<HeatmapData> {
        val newcastleLatLng = LatLng(54.9783, -1.6178)
        return HeatmapUtils.generateMockHeatmapData(newcastleLatLng, count, 0.5)
    }

    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }
}
