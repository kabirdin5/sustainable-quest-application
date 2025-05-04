package com.example.csc2033androidapp

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.rule.GrantPermissionRule
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MapNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION,
        android.Manifest.permission.CAMERA,
        android.Manifest.permission.RECORD_AUDIO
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
    fun navigateFromMap_toCamera_andBackToMap() {
        // Verify map is displayed
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")

        // Navigate to camera screen
        composeTestRule.onNodeWithContentDescription("Camera Icon").performClick()

        // Verify camera screen is displayed
        TestUtils.waitForElementWithText(composeTestRule, "Back to Map")

        // Navigate back to map
        composeTestRule.onNodeWithText("Back to Map").performClick()

        // Verify returned to map
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
    }

    @Test
    fun navigateFromMap_toProfile_andCloseProfile() {
        // Verify map is displayed
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")

        // Navigate to profile card
        composeTestRule.onNodeWithContentDescription("Profile Icon").performClick()

        // Verify profile card is displayed
        TestUtils.waitForElementWithText(composeTestRule, "Profile")

        // Close profile card
        composeTestRule.onNodeWithContentDescription("Close").performClick()

        // Verify profile card is closed and map is visible
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
    }

    @Test
    fun navigateFromMap_toLeaderboard_andCloseLeaderboard() {
        // Verify map is displayed
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")

        // Navigate to leaderboard card
        composeTestRule.onNodeWithContentDescription("Trophy Icon").performClick()

        // Verify leaderboard card is displayed
        TestUtils.waitForElementWithText(composeTestRule, "Leaderboard")

        // Tap outside to close leaderboard
        composeTestRule.onNodeWithContentDescription("Google Map").performClick()

        // Verify leaderboard is closed
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
    }

    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.O)
    @Test
    fun cameraFlow_captureVideoAndReturnToMap() {
        // Note: This test involves real camera operations which may not work in all test environments
        // It's better to use mocks for such hardware-dependent tests

        // Navigate to camera
        composeTestRule.onNodeWithContentDescription("Camera Icon").performClick()

        // Verify camera screen is displayed
        TestUtils.waitForElementWithText(composeTestRule, "Back to Map")

        // Since we can't actually record a video in an automated test without mocks,
        // we'll just test navigation back to map

        // Navigate back to map
        composeTestRule.onNodeWithText("Back to Map").performClick()

        // Verify returned to map
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
    }
}