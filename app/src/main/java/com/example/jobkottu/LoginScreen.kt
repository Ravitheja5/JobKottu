package com.example.jobkottu

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable
fun LoginScreen(
    viewModel: JobViewModel,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.loginUser(
                    email,
                    password,
                    onSuccess = {
                        onLoginSuccess()
                    },
                    onError = { }
                )
            }
        ) {
            Text("Login")
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = {
                viewModel.resetPassword(
                    email,
                    onSuccess = { },
                    onError = { }
                )
            }
        ) {
            Text("Forgot Password?")
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = {
                onRegisterClick()
            }
        ) {
            Text("Create Account")
        }
    }
    Spacer(modifier = Modifier.height(8.dp))

    TextButton(
        onClick = {
            viewModel.resetPassword(
                email,
                onSuccess = { },
                onError = { }
            )
        }
    ) {
        Text("Forgot Password?")
    }

    Spacer(modifier = Modifier.height(16.dp))

    TextButton(
        onClick = {
            onRegisterClick()
        }
    ) {
        Text("Create Account")
    }
}