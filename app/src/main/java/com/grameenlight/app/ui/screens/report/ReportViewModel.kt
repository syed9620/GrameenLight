package com.grameenlight.app.ui.screens.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.app.domain.model.Complaint
import com.grameenlight.app.domain.model.PoleStatus
import com.grameenlight.app.domain.model.RepairStatus
import com.grameenlight.app.data.repository.ComplaintRepository
import com.grameenlight.app.data.local.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

sealed class ReportState {
    object Idle : ReportState()
    object Loading : ReportState()
    data class Success(val complaintId: String) : ReportState()
    data class Error(val message: String) : ReportState()
}

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val complaintRepository: ComplaintRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _reportState = MutableStateFlow<ReportState>(ReportState.Idle)
    val reportState: StateFlow<ReportState> = _reportState

    fun submitReport(poleId: String, poleName: String, status: PoleStatus) {
        Log.d("ReportViewModel", "Submit report initiated for $poleId")
        _reportState.value = ReportState.Loading
        viewModelScope.launch {
            try {
                val phone = userPreferencesRepository.userPhone.firstOrNull() ?: ""
                val complaintId = generateComplaintId()
                val complaint = Complaint(
                    complaintId = complaintId,
                    poleId = poleId,
                    reportedStatus = status,
                    timestamp = System.currentTimeMillis(),
                    reporterPhone = phone,
                    repairStatus = RepairStatus.PENDING
                )
                
                Log.d("ReportViewModel", "Saving complaint to repository...")
                complaintRepository.saveComplaint(complaint)
                
                Log.d("ReportViewModel", "Report submitted successfully: $complaintId")
                _reportState.value = ReportState.Success(complaintId)
            } catch (e: Exception) {
                Log.e("ReportViewModel", "Report submission failed: ${e.message}")
                _reportState.value = ReportState.Error(e.message ?: "Failed to submit report")
            }
        }
    }

    private fun generateComplaintId(): String {
        val date = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val seq = (System.currentTimeMillis() % 10000).toString().padStart(4, '0')
        return "GRL-$date-$seq"
    }
}
