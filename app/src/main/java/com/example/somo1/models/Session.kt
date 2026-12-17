package com.example.somo1.models

// One class session opened by a lecturer (a document in the "sessions" collection)
data class Session(
    val id: String = "",          // the Firestore document id
    val unitName: String = "",    // e.g. "Mobile Apps"
    val lecturerId: String = "",  // uid of the lecturer who opened it
    val active: Boolean = true,   // true = students can check in; false = window closed
    val createdAt: Long = 0L      // time in milliseconds
)