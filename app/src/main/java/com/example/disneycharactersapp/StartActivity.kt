package com.example.disneycharactersapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import com.example.disneycharactersapp.ui.theme.DisneyCharactersAppTheme

class StartActivity : ComponentActivity() {

    private val logTag = "LifecycleLab"

    private val registeredLogin = mutableStateOf("")

    companion object {
        const val EXTRA_LOGIN = "login"
    }

    private val registrationLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {
                registeredLogin.value =
                    result.data
                        ?.getStringExtra(EXTRA_LOGIN)
                        .orEmpty()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(logTag, "StartActivity: onCreate")

        enableEdgeToEdge()

        setContent {
            DisneyCharactersAppTheme {

                StartScreen(
                    initialLogin = registeredLogin.value,

                    onRegistrationClick = {
                        val intent = Intent(
                            this,
                            RegistrationActivity::class.java
                        )

                        registrationLauncher.launch(intent)
                    },

                    onSignInClick = { login ->
                        val intent = Intent(
                            this,
                            ContentActivity::class.java
                        ).apply {
                            putExtra(EXTRA_LOGIN, login)
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(logTag, "StartActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(logTag, "StartActivity: onResume")
    }

    override fun onPause() {
        Log.d(logTag, "StartActivity: onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(logTag, "StartActivity: onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(logTag, "StartActivity: onRestart")
    }

    override fun onDestroy() {
        Log.d(logTag, "StartActivity: onDestroy")
        super.onDestroy()
    }
}

@Composable
fun StartScreen(
    initialLogin: String,
    onRegistrationClick: () -> Unit,
    onSignInClick: (String) -> Unit
) {

    var login by rememberSaveable(initialLogin) {
        mutableStateOf(initialLogin)
    }

    var password by rememberSaveable {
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
            text = "Disney Characters",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "Discover Disney characters"
        )

        Spacer(
            modifier = Modifier.height(40.dp)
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
            modifier = Modifier.height(16.dp)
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

                    login.isBlank() ->
                        "Enter login"

                    password.isBlank() ->
                        "Enter password"

                    password.length < 6 ->
                        "Password must contain at least 6 characters"

                    else ->
                        ""
                }

                if (errorMessage.isEmpty()) {
                    onSignInClick(login)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign in")
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        TextButton(
            onClick = onRegistrationClick
        ) {
            Text("Create account")
        }
    }
}