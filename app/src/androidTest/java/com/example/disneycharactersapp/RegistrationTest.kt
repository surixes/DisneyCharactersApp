package com.example.disneycharactersapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RegistrationTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun emptyForm_showsNameError() {
        rule.setContent { RegistrationFragment() }

        rule.onNodeWithText("Register").performClick()

        rule.onNodeWithText("Enter your name").assertIsDisplayed()
    }

    @Test
    fun onlyNameEntered_showsLoginError() {
        rule.setContent { RegistrationFragment() }

        rule.onNodeWithText("Name").performTextInput("Ivan")
        rule.onNodeWithText("Register").performClick()

        rule.onNodeWithText("Enter login").assertIsDisplayed()
    }

    @Test
    fun wrongPasswords_showError() {
        rule.setContent { RegistrationFragment() }

        rule.onNodeWithText("Name").performTextInput("Ivan")
        rule.onNodeWithText("Login").performTextInput("ivan")
        rule.onNodeWithText("Password").performTextInput("123")
        rule.onNodeWithText("Register").performClick()
        rule.onNodeWithText("Password must contain at least 6 characters").assertIsDisplayed()

        rule.onNodeWithText("Password").performTextInput("456")
        rule.onNodeWithText("Repeat password").performTextInput("000000")
        rule.onNodeWithText("Register").performClick()
        rule.onNodeWithText("Passwords do not match").assertIsDisplayed()
    }

    @Test
    fun correctForm_callsRegisterClick() {
        var registeredLogin = ""
        rule.setContent { RegistrationFragment(registerClick = { registeredLogin = it }) }

        rule.onNodeWithText("Name").performTextInput("Ivan")
        rule.onNodeWithText("Login").performTextInput("ivan")
        rule.onNodeWithText("Password").performTextInput("123456")
        rule.onNodeWithText("Repeat password").performTextInput("123456")
        rule.onNodeWithText("Register").performClick()

        assertEquals("ivan", registeredLogin)
    }
}
