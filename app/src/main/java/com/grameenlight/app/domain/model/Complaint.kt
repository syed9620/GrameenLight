package com.grameenlight.app.domain.model

data class Complaint(
    val complaintId: String = "",
    val poleId: String = "",
    val reportedStatus: PoleStatus = PoleStatus.WORKING,
    val timestamp: Long = System.currentTimeMillis(),
    val reporterPhone: String = "",
    val repairStatus: RepairStatus = RepairStatus.PENDING
)

enum class RepairStatus {
    PENDING,
    ASSIGNED,
    FIXED
}
