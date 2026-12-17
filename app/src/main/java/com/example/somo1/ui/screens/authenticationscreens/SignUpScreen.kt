package com.example.somo1.ui.screens.authenticationscreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.somo1.models.User
import com.example.somo1.navigation.ROUT_LECTURER_HOME
import com.example.somo1.navigation.ROUT_LOGIN
import com.example.somo1.navigation.ROUT_SIGNUP
import com.example.somo1.navigation.ROUT_STUDENT_HOME
import com.example.somo1.viewmodels.AuthViewModel

@Composable
fun SignUpScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {
    var role by remember { mutableStateOf("student") }
    var name by remember { mutableStateOf("") }
    var regNo by remember { mutableStateOf("") }
    var programme by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var staffCode by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    // Is the programme dropdown showing?
    var programmeMenuOpen by remember { mutableStateOf(false) }
    // Edit this list to match your school's real programmes
    val programmes = listOf(
        "Data Science",
        "Full Stack (MIT)",
        "Cyber Security",
        "Web Development",
        "Mobile Application"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Create account", style = MaterialTheme.typography.headlineMedium)

        // Role picker
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = role == "student", onClick = { role = "student" })
            Text("Student")
            Spacer(Modifier.width(16.dp))
            RadioButton(selected = role == "lecturer", onClick = { role = "lecturer" })
            Text("Lecturer")
        }

        OutlinedTextField(name, { name = it }, label = { Text("Full name") },
            modifier = Modifier.fillMaxWidth())

        // Student-only fields
        if (role == "student") {
            OutlinedTextField(regNo, { regNo = it }, label = { Text("Registration number") },
                modifier = Modifier.fillMaxWidth())

            // Programme: pick from a list (same pattern as the lecturer's unit picker)
            Box {
                OutlinedButton(
                    onClick = { programmeMenuOpen = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (programme.isEmpty()) "Choose your programme" else programme)
                }
                DropdownMenu(
                    expanded = programmeMenuOpen,
                    onDismissRequest = { programmeMenuOpen = false }
                ) {
                    programmes.forEach { p ->
                        DropdownMenuItem(
                            text = { Text(p) },
                            onClick = {
                                programme = p
                                programmeMenuOpen = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(year, { year = it }, label = { Text("Year of study") },
                modifier = Modifier.fillMaxWidth())
        }

        OutlinedTextField(phone, { phone = it }, label = { Text("Phone number") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Email") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(confirmPassword, { confirmPassword = it }, label = { Text("Confirm password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth())

        // Lecturer-only field
        if (role == "lecturer") {
            OutlinedTextField(staffCode, { staffCode = it }, label = { Text("Staff code") },
                modifier = Modifier.fillMaxWidth())
        }

        // Show our own error first, otherwise the ViewModel's Firebase error
        (localError ?: authViewModel.errorMessage)?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                // Checks run top to bottom; the first problem found is shown
                if (name.isBlank() || email.isBlank() || phone.isBlank()) {
                    localError = "Fill in your name, phone and email."
                } else if (role == "student" && (regNo.isBlank() || programme.isBlank() || year.isBlank())) {
                    localError = "Students must fill in reg number, programme and year."
                } else if (password.length < 6) {
                    localError = "Password needs at least 6 characters."
                } else if (password != confirmPassword) {
                    localError = "Passwords do not match."
                } else if (role == "lecturer" && staffCode != "SOMO-STAFF") {
                    localError = "Wrong staff code."
                } else {
                    // All good: build the user and sign up
                    localError = null
                    val user = User(
                        name = name, regNo = regNo, programme = programme,
                        year = year, phone = phone, email = email, role = role
                    )
                    authViewModel.signUp(user, password) {
                        val home = if (role == "lecturer") ROUT_LECTURER_HOME else ROUT_STUDENT_HOME
                        navController.navigate(home) {
                            popUpTo(ROUT_SIGNUP) { inclusive = true }
                        }
                    }
                }
            },
            enabled = !authViewModel.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (authViewModel.isLoading) "Please wait..." else "Sign up")
        }

        TextButton(onClick = { navController.navigate(ROUT_LOGIN) }) {
            Text("Already have an account? Log in")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    SignUpScreen(rememberNavController())
}