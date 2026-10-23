package com.example.disneycharactersapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

private enum class BackupAction { CREATE, DELETE, RESTORE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsFragment(
    login: String = "",
    darkThemeEnabled: Boolean = false,
    darkThemeChange: (Boolean) -> Unit = {},
    largePageEnabled: Boolean = false,
    largePageChange: (Boolean) -> Unit = {},
    displayName: String = "",
    displayNameChange: (String) -> Unit = {},
    fileName: String = "",
    fileNameChange: (String) -> Unit = {},
    downloadedCharacters: List<DisneyCharacter> = emptyList(),
    backClick: () -> Unit = {}
) {
    LifecycleLogger("SettingsFragment")

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf(BackupStatus(null, false)) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<BackupAction?>(null) }

    suspend fun performAction(action: BackupAction) {
        busy = true
        message = ""
        try {
            when (action) {
                BackupAction.CREATE -> {
                    BackupStorage.create(context, fileName, downloadedCharacters)
                    message = "File created in Downloads"
                }
                BackupAction.DELETE -> {
                    BackupStorage.delete(context)
                    message = "File saved internally and removed from Downloads"
                }
                BackupAction.RESTORE -> {
                    BackupStorage.restore(context)
                    message = "File restored to Downloads"
                }
            }
        } catch (e: Exception) {
            message = e.message ?: "File operation failed"
        }
        status = BackupStorage.status(context)
        busy = false
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val action = pendingAction
        pendingAction = null
        if (permissions.values.all { it } && action != null) {
            scope.launch { performAction(action) }
        } else {
            message = "Storage permission is required"
        }
    }

    fun startAction(action: BackupAction) {
        val permissions = arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
        if (Build.VERSION.SDK_INT <= 28 && permissions.any {
                ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
            }) {
            pendingAction = action
            permissionLauncher.launch(permissions)
        } else {
            scope.launch { performAction(action) }
        }
    }

    LaunchedEffect(Unit) {
        status = BackupStorage.status(context)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = backClick) {
                        Text("←", fontSize = 28.sp)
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
            Text("Profile", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = login,
                onValueChange = {},
                label = { Text("Login") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = displayName,
                onValueChange = displayNameChange,
                label = { Text("Display name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(28.dp))
            Text("Appearance and content", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dark theme")
                Switch(checked = darkThemeEnabled, onCheckedChange = darkThemeChange)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("24 characters per page")
                Switch(checked = largePageEnabled, onCheckedChange = largePageChange)
            }

            Spacer(Modifier.height(28.dp))
            Text("Backup", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = fileName,
                onValueChange = fileNameChange,
                label = { Text("File name (without .txt)") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Loaded characters: ${downloadedCharacters.size}")
            Spacer(Modifier.height(8.dp))

            val publicFile = status.publicFile
            if (publicFile == null) {
                Text("No file in Downloads")
            } else {
                Text("File: ${publicFile.name}")
                Text("Location: Downloads")
                Text("Size: ${publicFile.size} bytes")
                if (publicFile.createdAt > 0) {
                    Text("Created: ${DateFormat.getDateTimeInstance().format(Date(publicFile.createdAt))}")
                }
            }
            Text(if (status.internalCopyExists) "Internal copy available" else "No internal copy")

            if (message.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(message)
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { startAction(BackupAction.CREATE) },
                enabled = !busy && downloadedCharacters.isNotEmpty() && fileName.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Create backup") }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { startAction(BackupAction.RESTORE) },
                enabled = !busy && status.internalCopyExists && publicFile == null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Restore backup") }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { startAction(BackupAction.DELETE) },
                enabled = !busy && publicFile != null,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Delete backup") }

            Spacer(Modifier.height(32.dp))
        }
    }
}
