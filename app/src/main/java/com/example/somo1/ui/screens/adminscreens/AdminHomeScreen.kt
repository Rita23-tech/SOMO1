package com.example.somo1.ui.screens.adminscreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.somo1.navigation.ROUT_LOGIN
import com.example.somo1.viewmodels.AdminViewModel
import com.example.somo1.viewmodels.AuthViewModel
import com.example.somo1.models.User

@Composable
fun AdminHomeScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),      // logout
    adminViewModel: AdminViewModel = viewModel()     // students + fees
) {
    // The student whose fee is being edited (null = dialog closed)
    var editing by remember { mutableStateOf<User?>(null) }
    // The text typed into the fee box
    var feeText by remember { mutableStateOf("") }

    // Start watching the student list when the screen appears
    LaunchedEffect(Unit) {

            adminViewModel.listenToStudents()
            adminViewModel.listenToAttendanceAndPayments()

    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Admin home", style = MaterialTheme.typography.headlineMedium)
        Text("Students (${adminViewModel.students.size})",
            style = MaterialTheme.typography.titleMedium)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(adminViewModel.students) { student ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(student.name, style = MaterialTheme.typography.titleMedium)
                        Text("${student.regNo} • ${student.programme} • Year ${student.year}")
                        Text("Fee: KES ${student.feeTotal}")

                        // Look this student up in the two maps (0 if they have no entries yet)
                        val attended = adminViewModel.attendanceCounts[student.uid] ?: 0
                        val paid = adminViewModel.paidTotals[student.uid] ?: 0L
                        Text("Classes attended: $attended")
                        Text("Paid: KES $paid  •  Balance: KES ${student.feeTotal - paid}")

                        TextButton(onClick = {
                            editing = student                      // open the dialog for this student
                            feeText = student.feeTotal.toString()  // start with the current value
                        }) {
                            Text("Set fee")
                        }
                    }
                }
            }
        }

        adminViewModel.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        OutlinedButton(onClick = {
            authViewModel.logout()
            navController.navigate(ROUT_LOGIN) { popUpTo(0) { inclusive = true } }
        }) {
            Text("Log out")
        }
    }

    // The pop-up for typing a fee. `editing?.let` means: only show it if a student is selected.
    editing?.let { student ->
        AlertDialog(
            onDismissRequest = { editing = null },        // tapping outside closes it
            title = { Text("Set fee for ${student.name}") },
            text = {
                OutlinedTextField(
                    value = feeText,
                    // keep digits only, so nobody types "abc"
                    onValueChange = { feeText = it.filter { c -> c.isDigit() } },
                    label = { Text("Total fee (KES)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    adminViewModel.setFee(student.uid, feeText.toLongOrNull() ?: 0L)
                    editing = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdminHomeScreenPreview() {
    AdminHomeScreen(rememberNavController())
}