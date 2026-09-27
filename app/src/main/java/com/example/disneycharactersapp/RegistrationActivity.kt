package com.example.disneycharactersapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.disneycharactersapp.ui.theme.DisneyCharactersAppTheme

class RegistrationActivity : ComponentActivity() {

    private val logTag = "LifecycleLab"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(logTag, "RegistrationActivity: onCreate")

        enableEdgeToEdge()

        setContent {
            DisneyCharactersAppTheme {

                RegistrationScreen(
                    onRegister = { login ->

                        val resultIntent = Intent().apply {
                            putExtra(
                                StartActivity.EXTRA_LOGIN,
                                login
                            )
                        }

                        setResult(
                            RESULT_OK,
                            resultIntent
                        )

                        finish()
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(logTag, "RegistrationActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(logTag, "RegistrationActivity: onResume")
    }

    override fun onPause() {
        Log.d(logTag, "RegistrationActivity: onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(logTag, "RegistrationActivity: onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(logTag, "RegistrationActivity: onRestart")
    }

    override fun onDestroy() {
        Log.d(logTag, "RegistrationActivity: onDestroy")
        super.onDestroy()
    }
}

@Composable
fun RegistrationScreen(
    onRegister: (String) -> Unit
) {

    var name by rememberSaveable {
        mutableStateOf("")
    }

    var login by rememberSaveable {
        mutableStateOf("")
    }

    var password by rememberSaveable {
        mutableStateOf("")
    }

    var repeatPassword by rememberSaveable {
        mutableStateOf("")
    }

    var errorMessage by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Create account",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                errorMessage = ""
            },
            label = {
                Text("Name")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        OutlinedTextField(
            value = login,
            onValueChange = {
                login = it
                errorMessage = ""
            },
            label = {
                Text("Login")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            label = {
                Text("Password")
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        OutlinedTextField(
            value = repeatPassword,
            onValueChange = {
                repeatPassword = it
                errorMessage = ""
            },
            label = {
                Text("Repeat password")
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage.isNotEmpty()) {

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = errorMessage
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Button(
            onClick = {

                errorMessage = when {

                    name.isBlank() ->
                        "Enter your name"

                    login.isBlank() ->
                        "Enter login"

                    password.isBlank() ->
                        "Enter password"

                    password.length < 6 ->
                        "Password must contain at least 6 characters"

                    password != repeatPassword ->
                        "Passwords do not match"

                    else ->
                        ""
                }

                if (errorMessage.isEmpty()) {
                    onRegister(login)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Register")
        }
    }
}