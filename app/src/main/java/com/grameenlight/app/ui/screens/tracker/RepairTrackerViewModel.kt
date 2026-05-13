package com.grameenlight.app.ui.screens.tracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.app.domain.model.Complaint
import com.grameenlight.app.domain.model.PoleStatus
import com.grameenlight.app.domain.model.RepairStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import com.grameenlight.app.data.remote.FirebaseService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RepairTrackerViewModel @Inject constructor(
    private val firebaseService: FirebaseService
) : ViewModel() {
    
    private val _allComplaints = MutableStateFlow<List<Complaint>>(emptyList())
    val allComplaints: StateFlow<List<Complaint>> = _allComplaints.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            firebaseService.observeAllComplaints()
                .catch { e -> e.printStackTrace() }
                .collect { complaints ->
                    _allComplaints.value = complaints
                }
        }
    }

    fun updateRepairStatus(complaintId: String, newStatus: RepairStatus) {
        viewModelScope.launch {
            try {
                // Update Firebase
                firebaseService.updateComplaintStatus(complaintId, newStatus)
                
                // Locally update UI for immediate feedback
                val updatedList = _allComplaints.value.map {
                    if (it.complaintId == complaintId) it.copy(repairStatus = newStatus) else it
                }
                _allComplaints.value = updatedList
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update status"
                e.printStackTrace()
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
