package com.example.somo1.ui.screens.authenticationscreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.somo1.navigation.ROUT_ADMIN_HOME
import com.example.somo1.navigation.ROUT_LECTURER_HOME
import com.example.somo1.navigation.ROUT_LOGIN
import com.example.somo1.navigation.ROUT_SIGNUP
import com.example.somo1.navigation.ROUT_STUDENT_HOME
import com.example.somo1.viewmodels.AuthViewModel

// LoginScreen: the user types email + password, we sign in with Firebase,
// then read their role and open the matching home screen.
@Composable
fun LoginScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel() // same ViewModel as signup, gives us login()
) {
    // Text typed into the fields (remember = survives redraws)
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    // Our own message for empty fields (Firebase errors come from the ViewModel)
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()          // keeps content below the camera/status bar
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Welcome back", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(), // shows dots, not letters
            modifier = Modifier.fillMaxWidth()
        )

        // Show our own error first, otherwise the ViewModel's Firebase error (wrong password etc.)
        (localError ?: authViewModel.errorMessage)?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    localError = "Enter your email and password."
                } else {
                    localError = null
                    // login() signs in, reads the role from Firestore, then calls this block
                    authViewModel.login(email.trim(), password) { role ->
                        // Choose the home screen based on the role
                        val home = when (role) {
                            "admin" -> ROUT_ADMIN_HOME
                            "lecturer" -> ROUT_LECTURER_HOME
                            else -> ROUT_STUDENT_HOME
                        }
                        // popUpTo removes the login screen so Back won't return to it
                        navController.navigate(home) {
                            popUpTo(ROUT_LOGIN) { inclusive = true }
                        }
                    }
                }
            },
            enabled = !authViewModel.isLoading, // disabled while waiting for Firebase
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (authViewModel.isLoading) "Please wait..." else "Log in")
        }

        TextButton(onClick = { navController.navigate(ROUT_SIGNUP) }) {
            Text("No account? Sign up")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(rememberNavController())
}