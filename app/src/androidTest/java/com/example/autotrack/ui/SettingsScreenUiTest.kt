package com.example.autotrack.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.autotrack.ui.settings.SettingsScreen
import com.example.autotrack.ui.theme.AutoTrackTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun settingsScreen_displaysOptionsAndHandlesLogout() {
        var logoutClicked = false

        composeTestRule.setContent {
            AutoTrackTheme {
                SettingsScreen(
                    onLogout = { logoutClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Settings & Profile").assertIsDisplayed()
        composeTestRule.onNodeWithText("APPEARANCE THEME").assertIsDisplayed()
        composeTestRule.onNodeWithText("System Default").assertIsDisplayed()
        composeTestRule.onNodeWithText("Light Mode").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dark Mode").assertIsDisplayed()

        composeTestRule.onNodeWithText("Dark Mode").performClick()
        composeTestRule.onNodeWithText("Light Mode").performClick()

        composeTestRule.onNodeWithText("Logout").assertIsDisplayed().performClick()
        assertTrue(logoutClicked)
    }
}
