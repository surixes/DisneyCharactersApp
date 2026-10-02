package com.example.disneycharactersapp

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsFragment(
    login: String = "",
    darkThemeEnabled: Boolean = false,
    darkThemeChange: (Boolean) -> Unit = {},
    backupExists: Boolean = false,
    createBackup: () -> Unit = {},
    deleteBackup: () -> Unit = {},
    backClick: () -> Unit = {}
) {
    LifecycleLogger("SettingsFragment")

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
                        onClick = backClick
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
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Profile",
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = login,
                onValueChange = {},
                label = {
                    Text("Login")
                },
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = "Appearance",
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text("Dark theme")

                Switch(
                    checked = darkThemeEnabled,
                    onCheckedChange = darkThemeChange
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "Backup",
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                if (backupExists) {
                    "Backup is available"
                } else {
                    "No backup available"
                }
            )

            if (backupMessage.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))

                Text(backupMessage)
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    createBackup()
                    backupMessage = "Backup created"
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create backup")
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    backupMessage = "Backup restored"
                },
                enabled = backupExists,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restore backup")
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    deleteBackup()
                    backupMessage = "Backup deleted"
                },
                enabled = backupExists,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete backup")
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}