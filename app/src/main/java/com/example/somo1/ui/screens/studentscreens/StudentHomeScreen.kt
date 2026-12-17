package com.example.somo1.ui.screens.studentscreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.somo1.navigation.ROUT_FEES
import com.example.somo1.navigation.ROUT_LOGIN
import com.example.somo1.viewmodels.AttendanceViewModel
import com.example.somo1.viewmodels.AuthViewModel

@Composable
fun StudentHomeScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),            // logout
    attendanceViewModel: AttendanceViewModel = viewModel() // sessions + check-in
) {
    // Start the two live listeners when the screen appears
    LaunchedEffect(Unit) {
        attendanceViewModel.listenToOpenSessions()
        attendanceViewModel.listenToMyRecords()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Student home", style = MaterialTheme.typography.headlineMedium)
        Text("Open classes", style = MaterialTheme.typography.titleMedium)

        if (attendanceViewModel.openSessions.isEmpty()) {
            Text("No class is open for check-in right now.")
        }

        // LazyColumn = a scrolling list that only draws the rows on screen
        LazyColumn(
            modifier = Modifier.weight(1f), // take the space between the title and the logout button
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(attendanceViewModel.openSessions) { session ->
                // Look up this student's record for this session (null = not checked in yet)
                val record = attendanceViewModel.myRecords[session.id]

                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(session.unitName, style = MaterialTheme.typography.titleMedium)

                        // The right-hand side depends on the status
                        when (record?.status) {
                            null -> Button(onClick = { attendanceViewModel.markAttended(session) }) {
                                Text("Attended")
                            }
                            "pending" -> Text("Pending", color = Color(0xFFF9A825))
                            "approved" -> Text("Approved", color = Color(0xFF2E7D32))
                            "rejected" -> Text("Rejected", color = Color(0xFFC62828))
                        }
                    }
                }
            }
        }

        attendanceViewModel.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        // Opens the fees screen
        Button(
            onClick = { navController.navigate(ROUT_FEES) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Fees & payments")
        }

        OutlinedButton(onClick = {
            authViewModel.logout()
            navController.navigate(ROUT_LOGIN) { popUpTo(0) { inclusive = true } }
        }) {
            Text("Log out")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudentHomeScreenPreview() {
    StudentHomeScreen(rememberNavController())
}