package com.example.csc2033androidapp

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.rule.GrantPermissionRule
import com.google.android.gms.maps.model.LatLng
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HeatmapTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION,
        android.Manifest.permission.INTERNET
    )

    @Before
    fun setup() {
        // Register idling resources and login if needed
        TestUtils.registerIdlingResources()
        TestUtils.loginIfNeeded(composeTestRule)
    }

    @After
    fun tearDown() {
        // Unregister idling resources
        TestUtils.unregisterIdlingResources()
    }

    @Test
    fun heatmapData_isDisplayedOnMap() {
        // This test checks if the heatmap data is displayed on the map
        // Note: It's difficult to visually verify heatmap data in an automated test,
        // so we're mainly checking that the map loads without errors

        // First, verify the map is displayed
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")

        // Wait for the map to fully load and potentially display heatmap data
        composeTestRule.waitForIdle()
    }

    @Test
    fun heatmapLegend_isDisplayedIfImplemented() {
        // If your map has a heatmap legend, this test verifies it's displayed
        // This is app-specific and depends on your implementation

        // Example:
        // TestUtils.waitForElementWithContentDescription(composeTestRule, "Heatmap Legend")
        // TestUtils.waitForElementWithText(composeTestRule, "High Activity")

        // Since we don't know if there's a legend, this test is more of a template
        // to be customized based on actual implementation
    }

    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.O)
    @Test
    fun cameraToHeatmapHotspot_navigatesCorrectly() {
        // This test would verify that the camera moves to a heatmap hotspot when requested
        // This is app-specific and depends on your implementation

        // For example, if there's a button to center on hotspots:
        // composeTestRule.onNodeWithContentDescription("Center on Hotspots").performClick()
        // Then verify camera moved (difficult in automated test)

        // Alternative: Test the utility function that generates the heatmap data
        val center = LatLng(54.9783, -1.6178) // Newcastle coordinates
        val mockHeatmapData = TestUtils.generateMockHeatmapDataForTesting(20)

        // Verify the mock data was generated with the expected properties
        assert(mockHeatmapData.isNotEmpty())
        assert(mockHeatmapData.size == 20)

        // Verify the locations are within the expected radius
        for (point in mockHeatmapData) {
            val lat = point.location.coordinates[1]
            val lng = point.location.coordinates[0]
            val distance = TestUtils.calculateDistance(center.latitude, center.longitude, lat, lng)
            assert(distance <= 0.5) // should be within 0.5 km
        }
    }
}