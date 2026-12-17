package com.example.somo1.models

// One payment attempt (a document in the "payments" collection)
data class Payment(
    val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val regNo: String = "",
    val amount: Long = 0L,                // whole KES
    val phone: String = "",               // format 2547XXXXXXXX (what M-Pesa needs)
    val status: String = "pending",       // "pending", "success" or "failed"
    val mpesaReceipt: String = "",        // filled in later by the server, e.g. "QGH7..."
    val checkoutRequestId: String = "",   // M-Pesa's id for this request (filled in later)
    val createdAt: Long = 0L              // time in milliseconds
)