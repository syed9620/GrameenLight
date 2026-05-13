package com.grameenlight.app.ui.screens.tracker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.app.domain.model.RepairStatus
import com.grameenlight.app.ui.components.ComplaintCard
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

@Composable
fun RepairTrackerScreen(
    viewModel: RepairTrackerViewModel = hiltViewModel()
) {
    val complaints by viewModel.allComplaints.collectAsState()
    val errorMessage by viewModel.error.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
        Text(
            text = "Repair Tracker",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(complaints) { complaint ->
                ComplaintCard(complaint = complaint)
                
                // Add Quick Action Buttons for Panchayat Officer
                if (complaint.repairStatus != RepairStatus.FIXED) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (complaint.repairStatus == RepairStatus.PENDING) {
                            TextButton(onClick = { viewModel.updateRepairStatus(complaint.complaintId, RepairStatus.ASSIGNED) }) {
                                Text("Mark Assigned", fontSize = 16.sp)
                            }
                        } else if (complaint.repairStatus == RepairStatus.ASSIGNED) {
                            TextButton(onClick = { viewModel.updateRepairStatus(complaint.complaintId, RepairStatus.FIXED) }) {
                                Text("Mark Fixed", fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
