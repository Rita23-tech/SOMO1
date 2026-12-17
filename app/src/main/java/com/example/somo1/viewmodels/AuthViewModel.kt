package com.example.somo1.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.somo1.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthViewModel : ViewModel() {

    private val auth by lazy {FirebaseAuth.getInstance()}
    private val db by lazy {FirebaseFirestore.getInstance()}

    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun signUp(user: User, password: String, onSuccess: () -> Unit) {
        isLoading = true
        errorMessage = null
        auth.createUserWithEmailAndPassword(user.email, password)
            .addOnSuccessListener { result ->
                val uid = result.user!!.uid
                db.collection("users").document(uid)
                    .set(user.copy(uid = uid))
                    .addOnSuccessListener {
                        isLoading = false
                        onSuccess()
                    }
                    .addOnFailureListener {
                        isLoading = false
                        errorMessage = it.message
                    }
            }
            .addOnFailureListener {
                isLoading = false
                errorMessage = it.message
            }
    }

    fun login(email: String, password: String, onSuccess: (String) -> Unit) {
        isLoading = true
        errorMessage = null
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                db.collection("users").document(result.user!!.uid).get()
                    .addOnSuccessListener { doc ->
                        isLoading = false
                        onSuccess(doc.getString("role") ?: "student")
                    }
                    .addOnFailureListener {
                        isLoading = false
                        errorMessage = it.message
                    }
            }
            .addOnFailureListener {
                isLoading = false
                errorMessage = it.message
            }
    }

    // Signs the current user out of Firebase
    fun logout() {
        auth.signOut()
    }

}