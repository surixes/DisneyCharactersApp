package com.example.disneycharactersapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.disneycharactersapp.ui.theme.DisneyCharactersAppTheme

class MainActivity : ComponentActivity() {

    private val logTag = "LifecycleLab"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(logTag, "MainActivity: onCreate")

        enableEdgeToEdge()

        setContent {
            var darkThemeEnabled by rememberSaveable {
                mutableStateOf(false)
            }

            DisneyCharactersAppTheme(
                darkTheme = darkThemeEnabled
            ) {
                DisneyCharactersApp(
                    darkThemeEnabled = darkThemeEnabled,
                    darkThemeChange = {
                        darkThemeEnabled = it
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(logTag, "MainActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(logTag, "MainActivity: onResume")
    }

    override fun onPause() {
        Log.d(logTag, "MainActivity: onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(logTag, "MainActivity: onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(logTag, "MainActivity: onRestart")
    }

    override fun onDestroy() {
        Log.d(logTag, "MainActivity: onDestroy")
        super.onDestroy()
    }
}

private object Routes {
    const val START = "start"
    const val REGISTRATION = "registration"
    const val CONTENT = "content"
    const val SETTINGS = "settings"
}

@Composable
private fun DisneyCharactersApp(
    darkThemeEnabled: Boolean,
    darkThemeChange: (Boolean) -> Unit
) {
    val navController = rememberNavController()

    var registeredLogin by rememberSaveable {
        mutableStateOf("")
    }

    var currentLogin by rememberSaveable {
        mutableStateOf("")
    }

    var backupExists by rememberSaveable {
        mutableStateOf(false)
    }

    NavHost(
        navController = navController,
        startDestination = Routes.START
    ) {

        composable(Routes.START) {

            StartFragment(
                initialLogin = registeredLogin,

                registrationClick = {
                    navController.navigate(Routes.REGISTRATION)
                },

                signInClick = { login ->
                    currentLogin = login

                    navController.navigate(Routes.CONTENT) {
                        popUpTo(Routes.START) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.REGISTRATION) {

            RegistrationFragment(
                registerClick = { login ->
                    registeredLogin = login

                    navController.popBackStack()
                }
            )
        }

        composable(Routes.CONTENT) {

            ContentFragment(
                login = currentLogin,

                settingsClick = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        composable(Routes.SETTINGS) {

            SettingsFragment(
                login = currentLogin,
                darkThemeEnabled = darkThemeEnabled,
                darkThemeChange = darkThemeChange,
                backupExists = backupExists,

                createBackup = {
                    backupExists = true
                },

                deleteBackup = {
                    backupExists = false
                },

                backClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}

/*
 *
 * val intent = Intent(context, RegistrationActivity::class.java)
 * resultLauncher.launch(intent)
 *
 * val intent = Intent(context, ContentActivity::class.java)
 * startActivity(intent)
 *
 * val intent = Intent(context, SettingsActivity::class.java)
 * startActivity(intent)
 *
 */