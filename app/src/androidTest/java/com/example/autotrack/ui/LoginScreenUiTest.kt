package com.example.autotrack.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.autotrack.ui.auth.LoginScreen
import com.example.autotrack.ui.theme.AutoTrackTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_displaysAllFieldsAndHandlesInput() {
        var registerClicked = false

        composeTestRule.setContent {
            AutoTrackTheme {
                LoginScreen(
                    onLoginSuccess = {},
                    onNavigateToRegister = { registerClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Welcome to AutoTrack").assertIsDisplayed()
        composeTestRule.onNodeWithText("Email").assertIsDisplayed()
        composeTestRule.onNodeWithText("Password").assertIsDisplayed()
        composeTestRule.onNodeWithText("Login").assertIsDisplayed().assertIsEnabled()

        composeTestRule.onNodeWithText("Email").performTextInput("testuser@example.com")
        composeTestRule.onNodeWithText("Password").performTextInput("password123")

        composeTestRule.onNodeWithText("Don't have an account? Register").performClick()
        assertTrue(registerClicked)
    }
}
