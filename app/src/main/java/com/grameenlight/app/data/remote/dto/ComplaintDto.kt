package com.grameenlight.app.data.remote.dto

import com.grameenlight.app.domain.model.Complaint
import com.grameenlight.app.domain.model.PoleStatus
import com.grameenlight.app.domain.model.RepairStatus

data class ComplaintDto(
    val complaintId: String = "",
    val poleId: String = "",
    val reportedStatus: String = PoleStatus.WORKING.name,
    val timestamp: Long = 0L,
    val reporterPhone: String = "",
    val repairStatus: String = RepairStatus.PENDING.name
)

fun Complaint.toDto(): ComplaintDto {
    return ComplaintDto(
        complaintId = this.complaintId,
        poleId = this.poleId,
        reportedStatus = this.reportedStatus.name,
        timestamp = this.timestamp,
        reporterPhone = this.reporterPhone,
        repairStatus = this.repairStatus.name
    )
}

fun ComplaintDto.toDomain(): Complaint {
    return Complaint(
        complaintId = this.complaintId,
        poleId = this.poleId,
        reportedStatus = try { PoleStatus.valueOf(this.reportedStatus) } catch (e: Exception) { PoleStatus.WORKING },
        timestamp = this.timestamp,
        reporterPhone = this.reporterPhone,
        repairStatus = try { RepairStatus.valueOf(this.repairStatus) } catch (e: Exception) { RepairStatus.PENDING }
    )
}
