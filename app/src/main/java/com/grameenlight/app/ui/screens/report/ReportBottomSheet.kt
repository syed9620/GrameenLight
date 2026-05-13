package com.grameenlight.app.ui.screens.report

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.app.domain.model.PoleStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportBottomSheet(
    poleId: String,
    poleName: String,
    currentStatus: PoleStatus,
    onDismiss: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val reportState by viewModel.reportState.collectAsState()
    var selectedStatus by remember { mutableStateOf<PoleStatus?>(null) }
    
    val isSuccess = reportState is ReportState.Success
    val complaintId = if (isSuccess) (reportState as ReportState.Success).complaintId else ""

    ModalBottomSheet(onDismissRequest = onDismiss) {
        ReportSheetContent(
            isSuccess = isSuccess,
            complaintId = complaintId,
            poleId = poleId,
            poleName = poleName,
            currentStatus = currentStatus,
            selectedStatus = selectedStatus,
            onStatusSelected = { selectedStatus = it },
            isLoading = reportState is ReportState.Loading,
            errorMessage = if (reportState is ReportState.Error) (reportState as ReportState.Error).message else null,
            onSubmit = { 
                selectedStatus?.let {
                    viewModel.submitReport(poleId, poleName, it)
                }
            },
            onDismiss = onDismiss
        )
    }
}

@Composable
fun ReportSheetContent(
    isSuccess: Boolean,
    complaintId: String,
    poleId: String,
    poleName: String,
    currentStatus: PoleStatus,
    selectedStatus: PoleStatus?,
    onStatusSelected: (PoleStatus) -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)) {
        
        // FORM VIEW
        AnimatedVisibility(
            visible = !isSuccess,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Text(
                    text = "Report Pole",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = poleName, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(12.dp))
                    StatusChip(status = currentStatus)
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                StatusPickerCard(
                    title = "Working Fine",
                    color = Color(0xFF4CAF50),
                    isSelected = selectedStatus == PoleStatus.WORKING,
                    onClick = { onStatusSelected(PoleStatus.WORKING) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                StatusPickerCard(
                    title = "Bulb is Fused",
                    color = Color(0xFFF44336),
                    isSelected = selectedStatus == PoleStatus.FUSED,
                    onClick = { onStatusSelected(PoleStatus.FUSED) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                StatusPickerCard(
                    title = "ON During Daytime",
                    color = Color(0xFFFFEB3B),
                    isSelected = selectedStatus == PoleStatus.DAYTIME_ON,
                    onClick = { onStatusSelected(PoleStatus.DAYTIME_ON) }
                )

                Spacer(modifier = Modifier.height(32.dp))

                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Button(
                    onClick = onSubmit,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = selectedStatus != null && !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Submit Report", fontSize = 16.sp)
                    }
                }
            }
        }

        // SUCCESS VIEW
        AnimatedVisibility(
            visible = isSuccess,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 50 }),
            exit = fadeOut()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier.size(80.dp).background(Color(0xFF4CAF50).copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Success", tint = Color(0xFF4CAF50), modifier = Modifier.size(48.dp))
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text("Report Successfully Submitted!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Your Complaint ID is:", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Text(
                        text = complaintId,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Done", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun StatusPickerCard(
    title: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        border = if (isSelected) BorderStroke(2.dp, color) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) color.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(color, RoundedCornerShape(50))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun StatusChip(status: PoleStatus) {
    val (text, color) = when (status) {
        PoleStatus.WORKING -> "Working" to Color(0xFF4CAF50)
        PoleStatus.FUSED -> "Fused" to Color(0xFFF44336)
        PoleStatus.DAYTIME_ON -> "Daytime ON" to Color(0xFFFFEB3B)
    }
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, color)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
