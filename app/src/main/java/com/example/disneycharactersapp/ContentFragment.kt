package com.example.disneycharactersapp

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

@Composable
fun ContentFragment(
    login: String = "",
    displayName: String = "",
    pageSize: Int = 12,
    loadedCharactersChange: (List<DisneyCharacter>) -> Unit = {},
    settingsClick: () -> Unit = {}
) {
    LifecycleLogger("ContentFragment")

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var characters by remember { mutableStateOf(emptyList<DisneyCharacter>()) }
    var page by remember { mutableStateOf(0) }
    var totalPages by remember { mutableStateOf(1) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var offline by remember { mutableStateOf(false) }

    suspend fun showSavedCharacters() {
        if (page != 0) return
        val saved = BackupStorage.readCharacters(context)
        if (saved.isNotEmpty()) {
            characters = saved
            loadedCharactersChange(saved)
            page = 1
            totalPages = 1
            offline = true
            error = null
        }
    }

    suspend fun loadNextPage() {
        if (loading || page >= totalPages) return
        loading = true
        error = null

        try {
            val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = manager.activeNetwork
            val capabilities = manager.getNetworkCapabilities(network)
            if (capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true) {
                error = "No internet connection"
                showSavedCharacters()
                return
            }

            val result = DisneyService.api.getCharacters(page + 1, pageSize)
            val newCharacters = result.data.orEmpty()
            if (newCharacters.isEmpty()) {
                error = "No characters found"
                return
            }

            characters = characters + newCharacters
            loadedCharactersChange(characters)
            page += 1
            totalPages = result.info?.totalPages ?: page
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            error = "Could not load characters. Check your connection."
            showSavedCharacters()
        } catch (e: HttpException) {
            error = "Server error: ${e.code()}"
        } catch (e: Exception) {
            error = "Could not read server data"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(pageSize) {
        loadNextPage()
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Disney Characters", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Welcome, ${displayName.ifBlank { login }}!")
                }
                Button(onClick = settingsClick) {
                    Text("Settings")
                }
            }

            Spacer(Modifier.height(20.dp))

            if (offline) {
                Text("Showing saved characters")
                Spacer(Modifier.height(12.dp))
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(characters) { character ->
                    DisneyCharacterCard(character)
                }

                item {
                    if (loading) {
                        CircularProgressIndicator()
                    }
                    if (error != null) {
                        Text(error!!)
                        Button(onClick = { scope.launch { loadNextPage() } }) {
                            Text("Retry")
                        }
                    }
                    if (!loading && error == null && page < totalPages) {
                        Button(onClick = { scope.launch { loadNextPage() } }) {
                            Text("Load more")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisneyCharacterCard(character: DisneyCharacter) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = character.name ?: "Unknown character",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text("Film: ${character.films?.firstOrNull() ?: "No film listed"}")
            Text("Films: ${character.films?.size ?: 0}")
        }
    }
}
