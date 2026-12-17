package com.example.somo1.models

data class User(
    val uid: String = "", //this means unique ID. it's usually generated to point out to a record
    val name: String = "",
    val regNo: String = "",
    val programme: String = "",
    val year: String = "",
    val phone: String = "",
    val email: String = "",
    //val password: String = "", stores password values we have removed password because we cant store password at firebase only firestore
    val role: String = "student", //"student", "lecturer" or "admin"
    val feeTotal: Long = 0L,   // total fee the student owes, in whole KES (set by the admin)
)


