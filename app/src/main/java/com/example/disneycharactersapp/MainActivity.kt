package com.example.disneycharactersapp

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.disneycharactersapp.ui.theme.DisneyCharactersAppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.settingsDataStore by preferencesDataStore(name = "user_settings")
private val darkThemeKey = booleanPreferencesKey("dark_theme")
private val largePageKey = booleanPreferencesKey("large_page")

class MainActivity : ComponentActivity() {

    private val logTag = "LifecycleLab"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(logTag, "MainActivity: onCreate")

        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val preferences = remember {
                context.getSharedPreferences("user_settings", Context.MODE_PRIVATE)
            }

            var darkThemeEnabled by rememberSaveable {
                mutableStateOf(false)
            }
            var largePageEnabled by rememberSaveable {
                mutableStateOf(false)
            }
            var displayName by rememberSaveable {
                mutableStateOf(preferences.getString("display_name", "") ?: "")
            }
            var fileName by rememberSaveable {
                mutableStateOf(preferences.getString("file_name", "") ?: "")
            }

            LaunchedEffect(Unit) {
                val saved = context.settingsDataStore.data.first()
                darkThemeEnabled = saved[darkThemeKey] ?: false
                largePageEnabled = saved[largePageKey] ?: false
            }

            DisneyCharactersAppTheme(
                darkTheme = darkThemeEnabled
            ) {
                DisneyCharactersApp(
                    darkThemeEnabled = darkThemeEnabled,
                    darkThemeChange = {
                        darkThemeEnabled = it
                        scope.launch {
                            context.settingsDataStore.edit { values -> values[darkThemeKey] = it }
                        }
                    },
                    largePageEnabled = largePageEnabled,
                    largePageChange = {
                        largePageEnabled = it
                        scope.launch {
                            context.settingsDataStore.edit { values -> values[largePageKey] = it }
                        }
                    },
                    displayName = displayName,
                    displayNameChange = {
                        displayName = it
                        preferences.edit().putString("display_name", it).apply()
                    },
                    fileName = fileName,
                    fileNameChange = {
                        fileName = it
                        preferences.edit().putString("file_name", it).apply()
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
    darkThemeChange: (Boolean) -> Unit,
    largePageEnabled: Boolean,
    largePageChange: (Boolean) -> Unit,
    displayName: String,
    displayNameChange: (String) -> Unit,
    fileName: String,
    fileNameChange: (String) -> Unit
) {
    val navController = rememberNavController()

    var registeredLogin by rememberSaveable {
        mutableStateOf("")
    }

    var currentLogin by rememberSaveable {
        mutableStateOf("")
    }

    var downloadedCharacters by remember {
        mutableStateOf(emptyList<DisneyCharacter>())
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
                displayName = displayName,
                pageSize = if (largePageEnabled) 24 else 12,
                loadedCharactersChange = { downloadedCharacters = it },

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
                largePageEnabled = largePageEnabled,
                largePageChange = largePageChange,
                displayName = displayName,
                displayNameChange = displayNameChange,
                fileName = fileName,
                fileNameChange = fileNameChange,
                downloadedCharacters = downloadedCharacters,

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
