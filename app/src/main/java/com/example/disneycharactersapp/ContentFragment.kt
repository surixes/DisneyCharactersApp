package com.example.disneycharactersapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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

data class DisneyCharacter(
    val name: String,
    val category: String,
    val filmsCount: Int
)

private val disneyCharacters = listOf(
    DisneyCharacter("Mickey Mouse", "Classic", 25),
    DisneyCharacter("Minnie Mouse", "Classic", 20),
    DisneyCharacter("Donald Duck", "Classic", 18),
    DisneyCharacter("Goofy", "Classic", 15),
    DisneyCharacter("Elsa", "Frozen", 2),
    DisneyCharacter("Anna", "Frozen", 2),
    DisneyCharacter("Simba", "The Lion King", 3),
    DisneyCharacter("Aladdin", "Aladdin", 2),
    DisneyCharacter("Ariel", "The Little Mermaid", 2),
    DisneyCharacter("Stitch", "Lilo & Stitch", 4),
    DisneyCharacter("Rapunzel", "Tangled", 1),
    DisneyCharacter("Moana", "Moana", 2)
)

@Composable
fun ContentFragment(
    login: String = "",
    settingsClick: () -> Unit = {}
) {
    LifecycleLogger("ContentFragment")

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

                    Text("Welcome, $login!")
                }

                Button(
                    onClick = settingsClick
                ) {
                    Text("Settings")
                }
            }

            Spacer(Modifier.height(20.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                disneyCharacters.forEach { character ->

                    item {
                        DisneyCharacterCard(character)
                    }
                }
            }
        }
    }
}

@Composable
private fun DisneyCharacterCard(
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

            Spacer(Modifier.height(8.dp))

            Text("Category: ${character.category}")
            Text("Films: ${character.filmsCount}")
        }
    }
}