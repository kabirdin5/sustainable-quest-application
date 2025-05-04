package com.example.csc2033androidapp

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MapSectionTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION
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
    fun mapScreen_isDisplayed() {
        // When on the map screen, the map should be displayed
        composeTestRule.onNodeWithContentDescription("Google Map").assertExists()
    }

    @Test
    fun profileIcon_isDisplayed() {
        // Check if the profile icon is displayed
        composeTestRule.onNodeWithContentDescription("Profile Icon").assertExists()
        composeTestRule.onNodeWithContentDescription("Profile Icon").assertIsDisplayed()
    }

    @Test
    fun cameraIcon_isDisplayed() {
        // Check if the camera icon is displayed
        composeTestRule.onNodeWithContentDescription("Camera Icon").assertExists()
        composeTestRule.onNodeWithContentDescription("Camera Icon").assertIsDisplayed()
    }

    @Test
    fun trophyIcon_isDisplayed() {
        // Check if the trophy icon is displayed
        composeTestRule.onNodeWithContentDescription("Trophy Icon").assertExists()
        composeTestRule.onNodeWithContentDescription("Trophy Icon").assertIsDisplayed()
    }

    @Test
    fun profileCard_appearsWhenProfileIconClicked() {
        // Click on the profile icon
        composeTestRule.onNodeWithContentDescription("Profile Icon").performClick()

        // Verify profile card appears
        TestUtils.waitForElementWithText(composeTestRule, "Profile")

        // Close the profile card
        composeTestRule.onNodeWithContentDescription("Close").performClick()
    }

    @Test
    fun leaderboardCard_appearsWhenTrophyIconClicked() {
        // Click on the trophy icon
        composeTestRule.onNodeWithContentDescription("Trophy Icon").performClick()

        // Verify leaderboard appears
        TestUtils.waitForElementWithText(composeTestRule, "Leaderboard")

        // Tap outside to close leaderboard
        composeTestRule.onNodeWithContentDescription("Google Map").performClick()
    }

    @Test
    fun cameraScreen_opensWhenCameraIconClicked() {
        // Click on the camera icon
        composeTestRule.onNodeWithContentDescription("Camera Icon").performClick()

        // Verify camera screen opens (check for the back button)
        TestUtils.waitForElementWithText(composeTestRule, "Back to Map")

        // Go back to map
        composeTestRule.onNodeWithText("Back to Map").performClick()
    }

    @Test
    fun mapStyleChanges_whenStyleSelectorUsed() {
        // This test depends on the implementation details of your map styling feature
        // If your app has map style selectors, you would test them here

        // For example, if you have a button that opens style options:
        // composeTestRule.onNodeWithContentDescription("Map Style").performClick()
        // composeTestRule.onNodeWithText("Satellite").performClick()
        // Then verify the style changed (this is app-specific)
    }
}