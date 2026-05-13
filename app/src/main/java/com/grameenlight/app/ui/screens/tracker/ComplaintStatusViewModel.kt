package com.grameenlight.app.ui.screens.tracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.app.domain.model.Complaint
import com.grameenlight.app.domain.model.RepairStatus
import com.grameenlight.app.data.repository.ComplaintRepository
import com.grameenlight.app.data.local.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class ComplaintStatusViewModel @Inject constructor(
    private val complaintRepository: ComplaintRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _currentFilter = MutableStateFlow<RepairStatus?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val complaints: StateFlow<List<Complaint>> = userPreferencesRepository.userPhone
        .filterNotNull()
        .flatMapLatest { phone ->
            // Assume repository provides a Flow of complaints for the user
            complaintRepository.observeUserComplaints(phone)
        }
        .catch { e -> e.printStackTrace() }
        .combine(_currentFilter) { list, filter ->
            if (filter == null) list else list.filter { it.repairStatus == filter }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun filterBy(status: RepairStatus?) {
        _currentFilter.value = status
    }
}
