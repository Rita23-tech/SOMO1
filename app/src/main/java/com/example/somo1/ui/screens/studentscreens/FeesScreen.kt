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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.somo1.utils.ReceiptHelper
import com.example.somo1.viewmodels.PaymentViewModel

// Turns what a student types ("0712 345 678", "+254712345678", "712345678")
// into 2547XXXXXXXX, the format M-Pesa needs. Returns null if it isn't a valid number.
private fun normalisePhone(input: String): String? {
    val digits = input.filter { it.isDigit() }          // drop spaces, +, dashes
    val normalised = when {
        digits.startsWith("254") -> digits
        digits.startsWith("0") -> "254" + digits.drop(1)  // 0712... -> 254712...
        digits.startsWith("7") || digits.startsWith("1") -> "254$digits"
        else -> return null
    }
    return if (normalised.length == 12) normalised else null
}

@Composable
fun FeesScreen(
    navController: NavController,
    paymentViewModel: PaymentViewModel = viewModel()
) {
    // Needed to open the share sheet for receipts
    val context = LocalContext.current

    // Pay dialog state
    var showDialog by remember { mutableStateOf(false) }
    var amountText by remember { mutableStateOf("") }
    var phoneText by remember { mutableStateOf("") }
    var dialogError by remember { mutableStateOf<String?>(null) }

    // Start the live listeners when the screen appears
    LaunchedEffect(Unit) { paymentViewModel.startListening() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Fees & payments", style = MaterialTheme.typography.headlineMedium)

        // ---- Summary card ----
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total fee: KES ${paymentViewModel.feeTotal}")
                Text("Paid: KES ${paymentViewModel.totalPaid}")
                Text(
                    "Balance: KES ${paymentViewModel.balance}",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        // Only offer to pay if something is owed
        Button(
            onClick = {
                amountText = ""
                phoneText = ""
                dialogError = null
                showDialog = true
            },
            enabled = paymentViewModel.balance > 0,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pay with M-Pesa")
        }

        Text("Payment history", style = MaterialTheme.typography.titleMedium)

        if (paymentViewModel.payments.isEmpty()) {
            Text("No payments yet.")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(paymentViewModel.payments) { payment ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("KES ${payment.amount}")

                        // The right-hand side depends on the payment status
                        when (payment.status) {
                            // Paid: show the status AND a button that makes the PDF receipt
                            "success" -> Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Paid", color = Color(0xFF2E7D32))
                                TextButton(onClick = { ReceiptHelper.shareReceipt(context, payment) }) {
                                    Text("Receipt")
                                }
                            }
                            "failed" -> Text("Failed", color = Color(0xFFC62828))
                            else -> Text("Pending", color = Color(0xFFF9A825))
                        }
                    }
                }
            }
        }

        paymentViewModel.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        // Shows "Request sent..." after a payment is started
        paymentViewModel.infoMessage?.let { Text(it) }

        OutlinedButton(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }

    // ---- The pay pop-up ----
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Pay with M-Pesa") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text("Amount (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = phoneText,
                        onValueChange = { phoneText = it },
                        label = { Text("M-Pesa phone number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    dialogError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amount = amountText.toLongOrNull()
                    val phone = normalisePhone(phoneText)
                    when {
                        amount == null || amount <= 0 ->
                            dialogError = "Enter an amount above 0."
                        amount > paymentViewModel.balance ->
                            dialogError = "That is more than your balance (KES ${paymentViewModel.balance})."
                        phone == null ->
                            dialogError = "Enter a valid Safaricom number, e.g. 0712345678."
                        else -> {
                            paymentViewModel.startPayment(amount, phone)
                            showDialog = false
                        }
                    }
                }) { Text("Pay") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FeesScreenPreview() {
    FeesScreen(rememberNavController())
}