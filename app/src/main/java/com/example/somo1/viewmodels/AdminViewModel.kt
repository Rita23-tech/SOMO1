package com.example.somo1.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.somo1.models.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

// Everything the admin screens need: the student list and setting fees
class AdminViewModel : ViewModel() {

    private val db by lazy { FirebaseFirestore.getInstance() }

    // All users whose role is "student" (updates live)
    var students by mutableStateOf<List<User>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var studentsListener: ListenerRegistration? = null

    // Watch the "users" collection, keeping only students
    fun listenToStudents() {
        studentsListener?.remove()
        studentsListener = db.collection("users")
            .whereEqualTo("role", "student")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = error.message
                    return@addSnapshotListener
                }
                students = snapshot?.documents
                    ?.mapNotNull { it.toObject(User::class.java) }
                    ?.sortedBy { it.name }        // alphabetical
                    ?: emptyList()
            }
    }

    // Save the total fee on one student's document
    fun setFee(studentId: String, amount: Long) {
        db.collection("users").document(studentId)
            .update("feeTotal", amount)           // change only this field
            .addOnFailureListener { errorMessage = it.message }
    }

    // studentId -> number of APPROVED attendance records
    var attendanceCounts by mutableStateOf<Map<String, Int>>(emptyMap())
        private set

    // studentId -> total KES paid (successful payments only)
    var paidTotals by mutableStateOf<Map<String, Long>>(emptyMap())
        private set

    private var attendanceListener: ListenerRegistration? = null
    private var paymentsListener: ListenerRegistration? = null

    // Watch approved attendance and successful payments, and total them per student
    fun listenToAttendanceAndPayments() {
        attendanceListener?.remove()
        attendanceListener = db.collection("attendance")
            .whereEqualTo("status", "approved")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = error.message
                    return@addSnapshotListener
                }
                // Take every record's studentId, then count how many times each id appears
                attendanceCounts = snapshot?.documents
                    ?.mapNotNull { it.getString("studentId") }
                    ?.groupingBy { it }
                    ?.eachCount()
                    ?: emptyMap()
            }

        paymentsListener?.remove()
        paymentsListener = db.collection("payments")
            .whereEqualTo("status", "success")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = error.message
                    return@addSnapshotListener
                }
                // Group payments by student, then add up each student's amounts
                paidTotals = snapshot?.documents
                    ?.groupBy { it.getString("studentId") ?: "" }
                    ?.mapValues { entry -> entry.value.sumOf { it.getLong("amount") ?: 0L } }
                    ?: emptyMap()
            }
    }

    override fun onCleared() {
        studentsListener?.remove()
        attendanceListener?.remove()
        paymentsListener?.remove()
    }
}













