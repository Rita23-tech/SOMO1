package com.example.somo1.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.somo1.models.AttendanceRecord
import com.example.somo1.models.Session
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlin.collections.emptyMap

// Handles everything about sessions and attendance (separate from AuthViewModel
// so each ViewModel has one job).
class AttendanceViewModel : ViewModel() {

    // "by lazy" = only create Firebase when first used (keeps previews working)
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    // The list of unit names for the lecturer's dropdown
    var units by mutableStateOf<List<String>>(emptyList())
        private set

    // The session this lecturer currently has open (null = none open)
    var mySession by mutableStateOf<Session?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Reads every document in the "units" collection and keeps just the names
    fun loadUnits() {
        db.collection("units").get()
            .addOnSuccessListener { snapshot ->
                units = snapshot.documents
                    .mapNotNull { it.getString("name") }  // take the "name" field
                    .sorted()                             // alphabetical order
            }
            .addOnFailureListener { errorMessage = it.message }
    }

    // If this lecturer already has an open session (e.g. they logged out and back in),
    // find it so the screen shows the "End check-in" button again
    fun loadMySession() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("sessions")
            .whereEqualTo("lecturerId", uid)
            .whereEqualTo("active", true)
            .limit(1)
            .get()
            .addOnSuccessListener { snapshot ->
                mySession = snapshot.documents.firstOrNull()?.toObject(Session::class.java)
            }
            .addOnFailureListener { errorMessage = it.message }
    }

    // Opens the check-in window for a unit
    fun openSession(unitName: String) {
        val uid = auth.currentUser?.uid ?: return
        val ref = db.collection("sessions").document()   // new document with an auto id
        val session = Session(
            id = ref.id,
            unitName = unitName,
            lecturerId = uid,
            active = true,
            createdAt = System.currentTimeMillis()
        )
        ref.set(session)
            .addOnSuccessListener { mySession = session }
            .addOnFailureListener { errorMessage = it.message }
    }

    // Closes the window: students can no longer check in
    fun endSession() {
        val session = mySession ?: return
        db.collection("sessions").document(session.id)
            .update("active", false)                     // change just this one field
            .addOnSuccessListener {
                mySession = null
                sessionRecords = emptyList()        // clear the list on the lecturer's screen
                sessionRecordsListener?.remove()    // stop watching this session
            }
            .addOnFailureListener { errorMessage = it.message }
    }


    // ---------- STUDENT SIDE ----------

    // Every session that is currently open (updates live)
    var openSessions by mutableStateOf<List<Session>>(emptyList())
        private set

    // This student's check-ins, keyed by sessionId so the screen can look one up quickly
    var myRecords by mutableStateOf<Map<String, AttendanceRecord>>(emptyMap())
        private set

    // A "listener" is Firestore's live connection: whenever the data changes on the
// server, our code runs again. We keep them so we can switch them off later.
    private var sessionsListener: ListenerRegistration? = null
    private var recordsListener: ListenerRegistration? = null

    // Watch all sessions where active == true
    fun listenToOpenSessions() {
        sessionsListener?.remove() // avoid doubling up if the screen reloads
        sessionsListener = db.collection("sessions")
            .whereEqualTo("active", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = error.message
                    return@addSnapshotListener
                }
                openSessions = snapshot?.documents
                    ?.mapNotNull { it.toObject(Session::class.java) } // document -> Session object
                    ?: emptyList()
            }
    }

    // Watch this student's own attendance records
    fun listenToMyRecords() {
        val uid = auth.currentUser?.uid ?: return
        recordsListener?.remove()
        recordsListener = db.collection("attendance")
            .whereEqualTo("studentId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = error.message
                    return@addSnapshotListener
                }
                myRecords = snapshot?.documents
                    ?.mapNotNull { it.toObject(AttendanceRecord::class.java) }
                    ?.associateBy { it.sessionId } // turn the list into a map: sessionId -> record
                    ?: emptyMap()
            }
    }

    // The student taps "Attended": save a "pending" record for this session
    fun markAttended(session: Session) {
        val user = auth.currentUser ?: return
        // Don't overwrite an existing record (it might already be approved!)
        if (myRecords.containsKey(session.id)) return

        // First read the student's profile so the record carries their name and reg number
        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                val record = AttendanceRecord(
                    sessionId = session.id,
                    studentId = user.uid,
                    studentName = doc.getString("name") ?: "",
                    regNo = doc.getString("regNo") ?: "",
                    status = "pending"
                )
                // Document id = sessionId_studentId, so one student can only ever have one record per session
                db.collection("attendance").document("${session.id}_${user.uid}")
                    .set(record)
                    .addOnFailureListener { errorMessage = it.message }
            }
            .addOnFailureListener { errorMessage = it.message }
    }


    // ---------- LECTURER: REVIEWING CHECK-INS ----------

    // Every student record for the session the lecturer has open (updates live)
    var sessionRecords by mutableStateOf<List<AttendanceRecord>>(emptyList())
        private set

    private var sessionRecordsListener: ListenerRegistration? = null

    // Watch all attendance records that belong to one session
    fun listenToSessionRecords(sessionId: String) {
        sessionRecordsListener?.remove()
        sessionRecordsListener = db.collection("attendance")
            .whereEqualTo("sessionId", sessionId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    errorMessage = error.message
                    return@addSnapshotListener
                }
                sessionRecords = snapshot?.documents
                    ?.mapNotNull { it.toObject(AttendanceRecord::class.java) }
                    ?.sortedBy { it.studentName }   // alphabetical so the list doesn't jump around
                    ?: emptyList()
            }
    }

    // Approve or reject ONE student (status = "approved" or "rejected")
    fun setStatus(record: AttendanceRecord, status: String) {
        db.collection("attendance")
            .document("${record.sessionId}_${record.studentId}")
            .update("status", status)   // change only the status field
            .addOnFailureListener { errorMessage = it.message }
    }

    // Approve EVERY student whose status is still "pending", in one go
    fun approveAllPending() {
        // A batch sends many updates together, as one operation
        val batch = db.batch()
        sessionRecords
            .filter { it.status == "pending" }
            .forEach { record ->
                val ref = db.collection("attendance")
                    .document("${record.sessionId}_${record.studentId}")
                batch.update(ref, "status", "approved")
            }
        batch.commit().addOnFailureListener { errorMessage = it.message }
    }


    // Switch the live connections off when this ViewModel is thrown away
    override fun onCleared() {
        sessionsListener?.remove()
        recordsListener?.remove()
    }




}