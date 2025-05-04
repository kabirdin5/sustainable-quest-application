package com.example.csc2033androidapp

import android.Manifest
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
    val composeTestRule = createAndroidComposeRule<TestActivity>()

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    @Before
    fun setup() {
        composeTestRule.waitForIdle()
    }

    @Test
    fun mapScreen_isDisplayed() {
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithContentDescription("Google Map")
                .fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithContentDescription("Google Map").assertExists()
    }

    @Test
    fun profileIcon_isDisplayed() {
        composeTestRule.onNodeWithContentDescription("Profile Icon").assertExists()
        composeTestRule.onNodeWithContentDescription("Profile Icon").assertIsDisplayed()
    }

    @Test
    fun cameraIcon_isDisplayed() {
        composeTestRule.onNodeWithContentDescription("Camera Icon").assertExists()
        composeTestRule.onNodeWithContentDescription("Camera Icon").assertIsDisplayed()
    }

    @Test
    fun trophyIconIsDisplayed() {
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithContentDescription("Trophy Icon")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithContentDescription("Trophy Icon", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    // Other test methods remain the same...
}