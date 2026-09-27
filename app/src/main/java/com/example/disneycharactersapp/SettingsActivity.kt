package com.example.disneycharactersapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.disneycharactersapp.ui.theme.DisneyCharactersAppTheme

class SettingsActivity : ComponentActivity() {

    private val logTag = "LifecycleLab"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(logTag, "SettingsActivity: onCreate")

        val login = intent
            .getStringExtra(StartActivity.EXTRA_LOGIN)
            .orEmpty()

        enableEdgeToEdge()

        setContent {

            var darkThemeEnabled by rememberSaveable {
                mutableStateOf(false)
            }

            DisneyCharactersAppTheme(
                darkTheme = darkThemeEnabled
            ) {
                SettingsScreen(
                    login = login,
                    darkThemeEnabled = darkThemeEnabled,
                    onDarkThemeChange = {
                        darkThemeEnabled = it
                    },
                    onBackClick = {
                        finish()
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(logTag, "SettingsActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(logTag, "SettingsActivity: onResume")
    }

    override fun onPause() {
        Log.d(logTag, "SettingsActivity: onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(logTag, "SettingsActivity: onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(logTag, "SettingsActivity: onRestart")
    }

    override fun onDestroy() {
        Log.d(logTag, "SettingsActivity: onDestroy")
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    login: String,
    darkThemeEnabled: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onBackClick: () -> Unit
) {

    var backupExists by rememberSaveable {
        mutableStateOf(false)
    }

    var backupMessage by rememberSaveable {
        mutableStateOf("")
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text("Settings")
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Text(
                            text = "←",
                            fontSize = 28.sp
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(
                    rememberScrollState()
                )
        ) {

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = "Profile",
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            OutlinedTextField(
                value = login,
                onValueChange = {},
                label = {
                    Text("Login")
                },
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            Text(
                text = "Appearance",
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Dark theme"
                )

                Switch(
                    checked = darkThemeEnabled,
                    onCheckedChange = onDarkThemeChange
                )
            }

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            Text(
                text = "Backup",
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = if (backupExists) {
                    "Backup is available"
                } else {
                    "No backup available"
                }
            )

            if (backupMessage.isNotEmpty()) {

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = backupMessage
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Button(
                onClick = {
                    backupExists = true
                    backupMessage = "Backup created"
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create backup")
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Button(
                onClick = {
                    backupMessage = "Backup restored"
                },
                enabled = backupExists,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restore backup")
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Button(
                onClick = {
                    backupExists = false
                    backupMessage = "Backup deleted"
                },
                enabled = backupExists,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete backup")
            }

            Spacer(
                modifier = Modifier.height(32.dp)
            )
        }
    }
}