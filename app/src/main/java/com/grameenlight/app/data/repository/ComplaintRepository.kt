package com.grameenlight.app.data.repository

import com.grameenlight.app.data.remote.FirebaseService
import com.grameenlight.app.domain.model.Complaint
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ComplaintRepository @Inject constructor(
    private val firebaseService: FirebaseService
) {
    suspend fun saveComplaint(complaint: Complaint) {
        firebaseService.submitComplaint(complaint)
    }

    fun observeUserComplaints(phone: String): Flow<List<Complaint>> {
        return firebaseService.observeUserComplaints(phone)
    }
}
