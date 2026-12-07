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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

@Composable
fun ContentFragment(
    login: String = "",
    displayName: String = "",
    pageSize: Int = 12,
    loadedCharactersChange: (List<CharacterEntity>) -> Unit = {},
    settingsClick: () -> Unit = {}
) {
    LifecycleLogger("ContentFragment")

    val context = LocalContext.current
    val database = remember { DatabaseProvider.getDatabase(context) }
    val repository = remember { CharacterRepository(database.characterDao()) }
    val charactersFlow = remember(repository) { repository.observeCharacters() }
    val savedCharacters by charactersFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var page by remember { mutableIntStateOf(1) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    suspend fun loadPage(requestedPage: Int) {
        if (loading) return

        if (requestedPage < 1) {
            error = "Enter a page number greater than 0"
            return
        }

        page = requestedPage
        loading = true
        error = null

        try {
            val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE ) as ConnectivityManager
            val network = manager.activeNetwork
            val capabilities = manager.getNetworkCapabilities(network)
            if (capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true) {
                error = "No internet connection"
                return
            }
            val result = repository.loadPage(requestedPage, pageSize)
            if (result.data.isNullOrEmpty()) {
                error = "No characters found"
                return
            }
        } catch (_: IOException) {
            error = "Could not load characters. Check your connection."
        } catch (e: HttpException) {
            error = "Server error: ${e.code()}"
        } finally {
            loading = false
        }
    }

    LaunchedEffect(pageSize) {
        val storedCharacters = charactersFlow.first()

        if (storedCharacters.isEmpty()) {
            loadPage(1)
        }
    }

    LaunchedEffect(savedCharacters) {
        loadedCharactersChange(savedCharacters)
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

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(savedCharacters) { character ->
                    DisneyCharacterCard(character)
                }

                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch { loadPage(page) }
                            },
                            enabled = !loading
                        ) {
                            Text("Refresh")
                        }

                        Button(
                            onClick = {
                                scope.launch { loadPage(page + 1) }
                            },
                            enabled = !loading
                        ) {
                            Text("Load more")
                        }
                    }

                    if (loading) {
                        CircularProgressIndicator()
                    }

                    if (error != null) {
                        Text(error!!)

                        Button(
                            onClick = {
                                scope.launch { loadPage(page) }
                            },
                            enabled = !loading
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisneyCharacterCard(character: CharacterEntity) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = character.name,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text("Film: ${character.film}")
            Text("Films: ${character.filmsCount}")
        }
    }
}
