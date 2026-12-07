package com.example.disneycharactersapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AppScenarioTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun dao() = DatabaseProvider.getDatabase(context).characterDao()

    private fun setInternet(enabled: Boolean) {
        val state = if (enabled) "enable" else "disable"
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        automation.executeShellCommand("svc wifi $state").close()
        automation.executeShellCommand("svc data $state").close()
        Thread.sleep(10000)
    }

    private fun registerAndSignIn() {
        rule.onNodeWithText("Create account").performClick()
        waitForText("Register")
        rule.onNodeWithText("Name").performTextInput("Ivan")
        rule.onNodeWithText("Login").performTextInput("ivan")
        rule.onNodeWithText("Password").performTextInput("123456")
        rule.onNodeWithText("Repeat password").performTextInput("123456")
        rule.onNodeWithText("Register").performClick()

        waitForText("Sign in")
        rule.onNodeWithText("Password").performTextInput("123456")
        rule.onNodeWithText("Sign in").performClick()
        waitForText("Settings")
    }

    private fun waitForText(text: String) {
        rule.waitUntil(60000) {
            rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Before
    fun clearBackup() {
        runBlocking {
            for (character in dao().observeCharacters().first()) {
                dao().deleteCharacter(character)
            }
        }
    }

    @After
    fun turnInternetOn() {
        setInternet(true)
    }

    @Test
    fun signInWithoutData_showsError() {
        rule.onNodeWithText("Sign in").performClick()

        rule.onNodeWithText("Enter login").assertIsDisplayed()
    }

    @Test
    fun registration_thenSignIn_opensContent() {
        setInternet(false)

        registerAndSignIn()

        rule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun noInternet_withBackup_showsSavedCharacters() {
        runBlocking { dao().insertCharacters(listOf(CharacterEntity(1, "Mickey", "Fantasia", 1))) }
        setInternet(false)

        registerAndSignIn()

        waitForText("Mickey")
        rule.onNodeWithText("Mickey").assertIsDisplayed()
    }

    @Test
    fun noInternet_withoutBackup_showsError() {
        setInternet(false)

        registerAndSignIn()

        waitForText("No internet connection")
        rule.onNodeWithText("No internet connection").assertIsDisplayed()
    }

    @Test
    fun settings_changeDisplayName_showsOnContent() {
        runBlocking { dao().insertCharacters(listOf(CharacterEntity(1, "Mickey", "Fantasia", 1))) }

        registerAndSignIn()
        rule.onNodeWithText("Settings").performClick()
        waitForText("Display name")
        rule.onNodeWithText("Display name").performTextReplacement("Vanya")
        rule.onNodeWithText("←").performClick()

        waitForText("Welcome, Vanya!")
        rule.onNodeWithText("Welcome, Vanya!").assertIsDisplayed()
    }
}
