package com.grameenlight.app.data.remote

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.grameenlight.app.domain.model.Complaint
import com.grameenlight.app.domain.model.Pole
import com.grameenlight.app.domain.model.RepairStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton
import android.util.Log
import com.google.firebase.auth.FirebaseAuth

@Singleton
class FirebaseService @Inject constructor() {
    private val auth by lazy { try { FirebaseAuth.getInstance() } catch (e: Exception) { null } }
    private val db by lazy { 
        try { 
            FirebaseDatabase.getInstance("https://grameenlight-b3b3f-default-rtdb.asia-southeast1.firebasedatabase.app/").reference 
        } catch (e: Exception) { 
            Log.e("FirebaseService", "Failed to initialize Database: ${e.message}")
            null 
        } 
    }

    init {
        signInAnonymously()
    }

    private fun signInAnonymously() {
        auth?.let { a ->
            if (a.currentUser == null) {
                a.signInAnonymously()
                    .addOnSuccessListener { Log.d("FirebaseService", "Anonymous sign-in successful") }
                    .addOnFailureListener { Log.e("FirebaseService", "Anonymous sign-in failed: ${it.message}") }
            }
        }
    }

    fun observePoles(): Flow<List<Pole>> = callbackFlow {
        Log.d("FirebaseService", "Starting to observe poles...")
        val currentDb = db ?: run { 
            Log.e("FirebaseService", "Database reference is null, closing flow")
            close(); return@callbackFlow 
        }
        
        // Ensure auth before observing
        if (auth?.currentUser == null) {
            Log.d("FirebaseService", "No user authenticated, signing in anonymously...")
            try { auth?.signInAnonymously()?.await() } catch (e: Exception) { 
                Log.e("FirebaseService", "Anonymous sign-in failed during observe: ${e.message}")
            }
        } else {
            Log.d("FirebaseService", "User already authenticated: ${auth?.currentUser?.uid}")
        }

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val poles = snapshot.children.mapNotNull { child ->
                        try {
                            child.getValue(Pole::class.java)
                        } catch (e: Exception) {
                            Log.e("FirebaseService", "Failed to parse Pole: ${e.message}")
                            null
                        }
                    }
                    trySend(poles)
                } catch (e: Exception) {
                    Log.e("FirebaseService", "Error in onDataChange: ${e.message}")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseService", "Poles observation cancelled: ${error.message} (${error.details})")
                close(error.toException())
            }
        }
        
        Log.d("FirebaseService", "Attaching listener to 'poles' node")
        currentDb.child("poles").addValueEventListener(listener)
        awaitClose { 
            Log.d("FirebaseService", "Removing listener from 'poles' node")
            currentDb.child("poles").removeEventListener(listener) 
        }
    }

    suspend fun submitComplaint(complaint: Complaint) {
        try {
            val currentDb = db ?: throw Exception("Database connection failed. Please check your internet.")
            
            // Explicitly ensure authentication before writing
            if (auth?.currentUser == null) {
                Log.d("FirebaseService", "No user authenticated during submit, attempting anonymous sign-in...")
                try {
                    auth?.signInAnonymously()?.await()
                } catch (e: Exception) {
                    throw Exception("Authentication failed: ${e.message}. Please enable Anonymous Auth in Firebase Console.")
                }
            }
            
            Log.d("FirebaseService", "Submitting complaint for user: ${auth?.currentUser?.uid}")
            
            withTimeout(5000) {
                currentDb.child("complaints").child(complaint.complaintId).setValue(complaint).await()
            }
            Log.d("FirebaseService", "Complaint submitted successfully: ${complaint.complaintId}")
        } catch (e: Exception) {
            val errorMsg = if (e.message?.contains("permission_denied", ignoreCase = true) == true) {
                "Permission Denied: Please check your Firebase Database rules and ensure Anonymous Auth is enabled."
            } else {
                e.message ?: "Failed to submit complaint"
            }
            Log.e("FirebaseService", "Error submitting complaint: $errorMsg")
            throw Exception(errorMsg)
        }
    }

    fun observeAllComplaints(): Flow<List<Complaint>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val complaints = snapshot.children.mapNotNull { child ->
                        try {
                            child.getValue(Complaint::class.java)
                        } catch (e: Exception) {
                            Log.e("FirebaseService", "Failed to parse Complaint: ${e.message}")
                            null
                        }
                    }
                    trySend(complaints)
                } catch (e: Exception) {
                    Log.e("FirebaseService", "Error in onDataChange (all complaints): ${e.message}")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseService", "All complaints observation cancelled: ${error.message}")
                close(error.toException())
            }
        }
        
        val currentDb = db ?: run { close(); return@callbackFlow }
        currentDb.child("complaints").addValueEventListener(listener)
        awaitClose { currentDb.child("complaints").removeEventListener(listener) }
    }

    fun observeUserComplaints(phone: String): Flow<List<Complaint>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val complaints = snapshot.children.mapNotNull { child ->
                        try {
                            child.getValue(Complaint::class.java)
                        } catch (e: Exception) {
                            Log.e("FirebaseService", "Failed to parse Complaint: ${e.message}")
                            null
                        }
                    }.filter { it.reporterPhone == phone }
                    trySend(complaints)
                } catch (e: Exception) {
                    Log.e("FirebaseService", "Error in onDataChange (user complaints): ${e.message}")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        val currentDb = db ?: run { close(); return@callbackFlow }
        currentDb.child("complaints").addValueEventListener(listener)
        awaitClose { currentDb.child("complaints").removeEventListener(listener) }
    }

    suspend fun updateComplaintStatus(complaintId: String, status: RepairStatus) {
        try {
            val currentDb = db ?: throw Exception("Database connection failed")
            
            // Ensure auth before updating
            if (auth?.currentUser == null) {
                Log.d("FirebaseService", "No user authenticated during update, attempting anonymous sign-in...")
                auth?.signInAnonymously()?.await()
            }

            withTimeout(5000) {
                currentDb.child("complaints").child(complaintId).child("repairStatus").setValue(status.name).await()
            }
            Log.d("FirebaseService", "Status updated for $complaintId to $status")
        } catch (e: Exception) {
            val errorMsg = if (e.message?.contains("permission_denied", ignoreCase = true) == true) {
                "Firebase Error: Permission Denied. Please ensure Anonymous Auth is enabled and Rules allow updates."
            } else {
                e.message ?: "Failed to update status"
            }
            Log.e("FirebaseService", "Error updating status: $errorMsg")
            throw Exception(errorMsg)
        }
    }

    suspend fun seedComplaints(complaints: List<Complaint>) {
        try {
            val currentDb = db ?: return
            if (auth?.currentUser == null) auth?.signInAnonymously()?.await()
            withTimeout(10000) {
                val complaintsMap = complaints.associateBy { it.complaintId }
                currentDb.child("complaints").updateChildren(complaintsMap).await()
            }
        } catch (e: Exception) {
            Log.e("FirebaseService", "Failed to seed complaints: ${e.message}")
        }
    }

    suspend fun seedPoles(poles: List<Pole>) {
        try {
            val currentDb = db ?: return
            if (auth?.currentUser == null) auth?.signInAnonymously()?.await()
            withTimeout(10000) {
                val polesMap = poles.associateBy { it.id }
                currentDb.child("poles").updateChildren(polesMap).await()
            }
        } catch (e: Exception) {
            Log.e("FirebaseService", "Failed to seed poles: ${e.message}")
        }
    }
}
