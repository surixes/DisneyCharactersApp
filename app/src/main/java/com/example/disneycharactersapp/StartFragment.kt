package com.example.disneycharactersapp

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
import androidx.compose.material3.TextButton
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

@Composable
fun StartFragment(
    initialLogin: String = "",
    registrationClick: () -> Unit = {},
    signInClick: (String) -> Unit = {}
) {
    LifecycleLogger("StartFragment")

    var login by rememberSaveable(initialLogin) {
        mutableStateOf(initialLogin)
    }

    var password by rememberSaveable {
        mutableStateOf("")
    }

    var errorMessage by rememberSaveable {
        mutableStateOf("")
    }

    val isLoginError = login.isBlank()
    val isPasswordError = password.isBlank() || password.length < 6

    val logInClick: () -> Unit = {
        errorMessage = when {
            isLoginError ->
                "Enter login"

            password.isBlank() ->
                "Enter password"

            password.length < 6 ->
                "Password must contain at least 6 characters"

            else ->
                ""
        }

        if (!isLoginError && !isPasswordError) {
            signInClick(login)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Disney Characters",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text("Discover Disney characters")

        Spacer(Modifier.height(40.dp))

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

        Spacer(Modifier.height(16.dp))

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

        if (errorMessage.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))

            Text(errorMessage)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = logInClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign in")
        }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = registrationClick
        ) {
            Text("Create account")
        }
    }
}