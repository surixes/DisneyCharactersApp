package com.example.disneycharactersapp

import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.disneycharactersapp.ui.theme.DisneyCharactersAppTheme

class ContentActivity : ComponentActivity() {

    private val logTag = "LifecycleLab"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(logTag, "ContentActivity: onCreate")

        val login = intent
            .getStringExtra(StartActivity.EXTRA_LOGIN)
            .orEmpty()

        enableEdgeToEdge()

        setContent {
            DisneyCharactersAppTheme {

                ContentScreen(
                    login = login,

                    onSettingsClick = {

                        val intent = Intent(
                            this,
                            SettingsActivity::class.java
                        ).apply {
                            putExtra(
                                StartActivity.EXTRA_LOGIN,
                                login
                            )
                        }

                        startActivity(intent)
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(logTag, "ContentActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(logTag, "ContentActivity: onResume")
    }

    override fun onPause() {
        Log.d(logTag, "ContentActivity: onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(logTag, "ContentActivity: onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(logTag, "ContentActivity: onRestart")
    }

    override fun onDestroy() {
        Log.d(logTag, "ContentActivity: onDestroy")
        super.onDestroy()
    }
}

data class DisneyCharacter(
    val name: String,
    val category: String,
    val filmsCount: Int
)

private val disneyCharacters = listOf(

    DisneyCharacter(
        name = "Mickey Mouse",
        category = "Classic",
        filmsCount = 25
    ),

    DisneyCharacter(
        name = "Minnie Mouse",
        category = "Classic",
        filmsCount = 20
    ),

    DisneyCharacter(
        name = "Donald Duck",
        category = "Classic",
        filmsCount = 18
    ),

    DisneyCharacter(
        name = "Goofy",
        category = "Classic",
        filmsCount = 15
    ),

    DisneyCharacter(
        name = "Elsa",
        category = "Frozen",
        filmsCount = 2
    ),

    DisneyCharacter(
        name = "Anna",
        category = "Frozen",
        filmsCount = 2
    ),

    DisneyCharacter(
        name = "Simba",
        category = "The Lion King",
        filmsCount = 3
    ),

    DisneyCharacter(
        name = "Aladdin",
        category = "Aladdin",
        filmsCount = 2
    ),

    DisneyCharacter(
        name = "Ariel",
        category = "The Little Mermaid",
        filmsCount = 2
    ),

    DisneyCharacter(
        name = "Stitch",
        category = "Lilo & Stitch",
        filmsCount = 4
    ),

    DisneyCharacter(
        name = "Rapunzel",
        category = "Tangled",
        filmsCount = 1
    ),

    DisneyCharacter(
        name = "Moana",
        category = "Moana",
        filmsCount = 2
    )
)

@Composable
fun ContentScreen(
    login: String,
    onSettingsClick: () -> Unit
) {

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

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

                    Text(
                        text = "Disney Characters",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Welcome, $login!"
                    )
                }

                Button(
                    onClick = onSettingsClick
                ) {
                    Text("Settings")
                }
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(disneyCharacters) { character ->

                    DisneyCharacterCard(
                        character = character
                    )
                }
            }
        }
    }
}

@Composable
fun DisneyCharacterCard(
    character: DisneyCharacter
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = character.name,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Category: ${character.category}"
            )

            Text(
                text = "Films: ${character.filmsCount}"
            )
        }
    }
}