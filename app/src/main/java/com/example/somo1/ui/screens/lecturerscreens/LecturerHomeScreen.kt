package com.example.somo1.ui.screens.lecturerscreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.somo1.navigation.ROUT_LOGIN
import com.example.somo1.viewmodels.AttendanceViewModel
import com.example.somo1.viewmodels.AuthViewModel

@Composable
fun LecturerHomeScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),           // for logout
    attendanceViewModel: AttendanceViewModel = viewModel() // for sessions
) {
    var selectedUnit by remember { mutableStateOf("") }   // the unit picked in the dropdown
    var menuOpen by remember { mutableStateOf(false) }    // is the dropdown showing?

    // Runs once when the screen appears: load the units and any session left open
    LaunchedEffect(Unit) {
        attendanceViewModel.loadUnits()
        attendanceViewModel.loadMySession()
    }

    val session = attendanceViewModel.mySession  // null = no session open

    // When a session is open, watch its check-ins. Re-runs if the session id changes.
    LaunchedEffect(session?.id) {
        session?.let { attendanceViewModel.listenToSessionRecords(it.id) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Lecturer home", style = MaterialTheme.typography.headlineMedium)

        if (session == null) {
            // ---- No session open: pick a unit and open the window ----
            Box {
                OutlinedButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (selectedUnit.isEmpty()) "Choose a unit" else selectedUnit)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    // One menu item per unit loaded from Firestore
                    attendanceViewModel.units.forEach { unit ->
                        DropdownMenuItem(
                            text = { Text(unit) },
                            onClick = {
                                selectedUnit = unit
                                menuOpen = false
                            }
                        )
                    }
                }
            }
            Button(
                onClick = { attendanceViewModel.openSession(selectedUnit) },
                enabled = selectedUnit.isNotEmpty(),   // can't open until a unit is chosen
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open check-in window")
            }
        } else {
            // ---- A session is open: show it, the live list, and the controls ----
            val records = attendanceViewModel.sessionRecords
            val pendingCount = records.count { it.status == "pending" }

            Text("Check-in is open for: ${session.unitName}")
            Text("${records.size} checked in, $pendingCount waiting for approval")

            // Bulk action: approve everyone who is still pending
            Button(
                onClick = { attendanceViewModel.approveAllPending() },
                enabled = pendingCount > 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Approve all pending")
            }

            // The live list. weight(1f) makes it use the space left over, so it can scroll
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(records) { record ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(record.studentName, style = MaterialTheme.typography.titleMedium)
                            Text(record.regNo)
                            Spacer(Modifier.height(8.dp))

                            when (record.status) {
                                // Pending: the lecturer decides
                                "pending" -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { attendanceViewModel.setStatus(record, "approved") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                    ) { Text("Approve") }
                                    Button(
                                        onClick = { attendanceViewModel.setStatus(record, "rejected") },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                                    ) { Text("Reject") }
                                }
                                // Already decided: just show the result
                                "approved" -> Text("Approved", color = Color(0xFF2E7D32))
                                "rejected" -> Text("Rejected", color = Color(0xFFC62828))
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { attendanceViewModel.endSession() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("End check-in")
            }
        }

        // Any error from Firestore
        attendanceViewModel.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))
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
fun LecturerHomeScreenPreview() {
    LecturerHomeScreen(rememberNavController())
}