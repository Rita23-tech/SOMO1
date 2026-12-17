package com.example.somo1.models

// One student's check-in for one session (a document in the "attendance" collection)
data class AttendanceRecord(
    val sessionId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val regNo: String = "",
    val status: String = "pending"   // "pending", "approved" or "rejected"
)