package com.example.somo1.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.somo1.models.Payment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException


// Everything the student's fees screen needs
class PaymentViewModel : ViewModel() {


    // Shown on the Fees screen after a payment request is sent
    var infoMessage by mutableStateOf<String?>(null)
        private set

    private val client = OkHttpClient()
    private val serverUrl = "https://somo-server.vercel.app"   // <-- your Vercel address

    // Tells OUR server to ask M-Pesa to prompt the student's phone
    private fun requestStkPush(paymentId: String) {
        val user = auth.currentUser ?: return
        // Get the user's login token so the server knows who is asking
        user.getIdToken(false).addOnSuccessListener { result ->
            val body = JSONObject().put("paymentId", paymentId).toString()
                .toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$serverUrl/api/stkpush")
                .addHeader("Authorization", "Bearer ${result.token}")
                .post(body)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    errorMessage = "Could not reach the payment server."
                }
                override fun onResponse(call: Call, response: Response) {
                    if (response.isSuccessful) {
                        infoMessage = "Request sent. Enter your M-Pesa PIN when prompted."
                    } else {
                        errorMessage = "Payment request failed (${response.code})."
                    }
                    response.close()
                }
            })
        }.addOnFailureListener { errorMessage = it.message }
    }



    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    // The total fee the admin set for this student
    var feeTotal by mutableStateOf(0L)
        private set

    // This student's payments, newest first
    var payments by mutableStateOf<List<Payment>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Computed values. They re-calculate whenever payments or feeTotal change.
    val totalPaid: Long
        get() = payments.filter { it.status == "success" }.sumOf { it.amount }
    val balance: Long
        get() = feeTotal - totalPaid

    private var userListener: ListenerRegistration? = null
    private var paymentsListener: ListenerRegistration? = null

    // Start two live connections: the student's own document (for feeTotal)
    // and their payments
    fun startListening() {
        val uid = auth.currentUser?.uid ?: return

        userListener?.remove()
        userListener = db.collection("users").document(uid)
            .addSnapshotListener { doc, error ->
                if (error != null) {
                    errorMessage = error.message
                    return@addSnapshotListener
                }
                feeTotal = doc?.getLong("feeTotal") ?: 0L
            }

        paymentsListener?.remove()
        paymentsListener = db.collection("payments")
            .whereEqualTo("studentId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = error.message
                    return@addSnapshotListener
                }
                payments = snapshot?.documents
                    ?.mapNotNull { it.toObject(Payment::class.java) }
                    ?.sortedByDescending { it.createdAt }   // newest first
                    ?: emptyList()
            }
    }

    // Record a new payment request with status "pending".

    fun startPayment(amount: Long, phone: String) {
        val user = auth.currentUser ?: return
        // Read the student's profile so the payment carries their name and reg number
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                val ref = db.collection("payments").document()   // auto id
                val payment = Payment(
                    id = ref.id,
                    studentId = user.uid,
                    studentName = doc.getString("name") ?: "",
                    regNo = doc.getString("regNo") ?: "",
                    amount = amount,
                    phone = phone,
                    status = "pending",
                    createdAt = System.currentTimeMillis()
                )
                ref.set(payment)
                    .addOnSuccessListener { requestStkPush(ref.id) }   // payment saved, now ask M-Pesa
                    .addOnFailureListener { errorMessage = it.message }
            }
            .addOnFailureListener { errorMessage = it.message }
    }

    override fun onCleared() {
        userListener?.remove()
        paymentsListener?.remove()
    }
}



