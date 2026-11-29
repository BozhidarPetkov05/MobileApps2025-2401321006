package com.example.autotrack.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.autotrack.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavigationUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testAppNavigationAndTabs() {
        if (composeTestRule.onAllNodes(hasText("Welcome to AutoTrack")).fetchSemanticsNodes().isNotEmpty()) {
            composeTestRule.onNodeWithText("Welcome to AutoTrack").assertIsDisplayed()
            composeTestRule.onNodeWithText("Email").assertIsDisplayed()
            composeTestRule.onNodeWithText("Password").assertIsDisplayed()
            composeTestRule.onNodeWithText("Login").assertIsDisplayed()

            composeTestRule.onNodeWithText("Don't have an account? Register").performClick()
            composeTestRule.onNodeWithText("Create Account").assertIsDisplayed()
        } else {
            composeTestRule.onNodeWithContentDescription("Dashboard").assertIsDisplayed()
            composeTestRule.onNodeWithContentDescription("Garage").assertIsDisplayed()
            composeTestRule.onNodeWithContentDescription("Maintenance").assertIsDisplayed()
            composeTestRule.onNodeWithContentDescription("Fuel").assertIsDisplayed()
            composeTestRule.onNodeWithContentDescription("Settings").assertIsDisplayed()

            composeTestRule.onNodeWithContentDescription("Garage").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithContentDescription("Maintenance").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithContentDescription("Fuel").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithContentDescription("Settings").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Settings & Profile").assertIsDisplayed()

            composeTestRule.onNodeWithContentDescription("Dashboard").performClick()
            composeTestRule.waitForIdle()
        }
    }
}
