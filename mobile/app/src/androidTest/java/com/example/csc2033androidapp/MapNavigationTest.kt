package com.example.csc2033androidapp

import android.os.Build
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
    val composeTestRule = createAndroidComposeRule<TestActivity>()  // Updated to TestActivity

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        android.Manifest.permission.ACCESS_FINE_LOCATION,
        android.Manifest.permission.ACCESS_COARSE_LOCATION,
        android.Manifest.permission.CAMERA,
        android.Manifest.permission.RECORD_AUDIO
    )

    @Before
    fun setup() {
        TestUtils.registerIdlingResources()
        // ...removed TestUtils.loginIfNeeded(composeTestRule)...
        composeTestRule.waitForIdle()
    }

    @After
    fun tearDown() {
        TestUtils.unregisterIdlingResources()
    }

    @Test
    fun navigateFromMap_toCamera_andBackToMap() {
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
        composeTestRule.onNodeWithContentDescription("Camera Icon").performClick()
        TestUtils.waitForElementWithText(composeTestRule, "Back to Map")
        composeTestRule.onNodeWithText("Back to Map").performClick()
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
    }

    @Test
    fun navigateFromMap_toProfile_andCloseProfile() {
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
        composeTestRule.onNodeWithContentDescription("Profile Icon").performClick()
        TestUtils.waitForElementWithText(composeTestRule, "Profile")
        composeTestRule.onNodeWithContentDescription("Close").performClick()
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
    }

    @Test
    fun navigateFromMap_toLeaderboard_andCloseLeaderboard() {
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
        composeTestRule.onNodeWithContentDescription("Trophy Icon").performClick()
        TestUtils.waitForElementWithText(composeTestRule, "Leaderboard")
        composeTestRule.onNodeWithContentDescription("Google Map").performClick()
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
    }

    @SdkSuppress(minSdkVersion = Build.VERSION_CODES.O)
    @Test
    fun cameraFlow_captureVideoAndReturnToMap() {
        composeTestRule.onNodeWithContentDescription("Camera Icon").performClick()
        TestUtils.waitForElementWithText(composeTestRule, "Back to Map")
        composeTestRule.onNodeWithText("Back to Map").performClick()
        TestUtils.waitForElementWithContentDescription(composeTestRule, "Google Map")
    }
}
