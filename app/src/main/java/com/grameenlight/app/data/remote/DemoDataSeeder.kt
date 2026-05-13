package com.grameenlight.app.data.remote

import com.grameenlight.app.domain.model.Complaint
import com.grameenlight.app.domain.model.Pole
import com.grameenlight.app.domain.model.PoleStatus
import com.grameenlight.app.domain.model.RepairStatus
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoDataSeeder @Inject constructor(
    private val firebaseService: FirebaseService
) {
    suspend fun seedDemoComplaints(phone: String = "9876543210") {
        try {
            // First seed some poles so they exist on the map
            seedDemoPoles()

            val demoComplaints = listOf<Complaint>(
            Complaint(
                complaintId = "CMP-${UUID.randomUUID().toString().take(6).uppercase()}",
                poleId = "POLE-101",
                reportedStatus = PoleStatus.FUSED,
                timestamp = System.currentTimeMillis() - 86400000 * 5, // 5 days ago
                reporterPhone = phone,
                repairStatus = RepairStatus.FIXED
            ),
            Complaint(
                complaintId = "CMP-${UUID.randomUUID().toString().take(6).uppercase()}",
                poleId = "POLE-202",
                reportedStatus = PoleStatus.DAYTIME_ON,
                timestamp = System.currentTimeMillis() - 86400000 * 3, // 3 days ago
                reporterPhone = phone,
                repairStatus = RepairStatus.ASSIGNED
            ),
            Complaint(
                complaintId = "CMP-${UUID.randomUUID().toString().take(6).uppercase()}",
                poleId = "POLE-303",
                reportedStatus = PoleStatus.FUSED,
                timestamp = System.currentTimeMillis() - 86400000 * 1, // 1 day ago
                reporterPhone = phone,
                repairStatus = RepairStatus.PENDING
            ),
            Complaint(
                complaintId = "CMP-${UUID.randomUUID().toString().take(6).uppercase()}",
                poleId = "POLE-404",
                reportedStatus = PoleStatus.FUSED,
                timestamp = System.currentTimeMillis() - 3600000 * 5, // 5 hours ago
                reporterPhone = phone,
                repairStatus = RepairStatus.PENDING
            ),
            Complaint(
                complaintId = "CMP-${UUID.randomUUID().toString().take(6).uppercase()}",
                poleId = "POLE-505",
                reportedStatus = PoleStatus.DAYTIME_ON,
                timestamp = System.currentTimeMillis() - 86400000 * 10, // 10 days ago
                reporterPhone = phone,
                repairStatus = RepairStatus.FIXED
            )
            // ... (keeping the others as well)
        )
        // Adding more to make it 12 as before
        val additionalComplaints = List(7) { i ->
            Complaint(
                complaintId = "CMP-${UUID.randomUUID().toString().take(6).uppercase()}",
                poleId = "POLE-${606 + i}",
                reportedStatus = if (i % 2 == 0) PoleStatus.FUSED else PoleStatus.DAYTIME_ON,
                timestamp = System.currentTimeMillis() - 86400000 * (i + 1),
                reporterPhone = phone,
                repairStatus = if (i % 3 == 0) RepairStatus.FIXED else if (i % 3 == 1) RepairStatus.ASSIGNED else RepairStatus.PENDING
            )
        }
        
        firebaseService.seedComplaints(demoComplaints + additionalComplaints)
        } catch (e: Exception) {
            android.util.Log.e("DemoDataSeeder", "Seeding failed", e)
        }
    }

    private suspend fun seedDemoPoles() {
        val centerLat = 12.8943
        val centerLng = 77.4667
        val demoPoles = listOf<Pole>(
            Pole("POLE-101", "Market Road Pole A", centerLat + 0.001, centerLng + 0.001, PoleStatus.FUSED),
            Pole("POLE-202", "Temple Street Pole 4", centerLat - 0.001, centerLng + 0.002, PoleStatus.DAYTIME_ON),
            Pole("POLE-303", "Main Gate Entrance", centerLat + 0.002, centerLng - 0.001, PoleStatus.FUSED),
            Pole("POLE-404", "School Back Gate", centerLat - 0.002, centerLng - 0.002, PoleStatus.FUSED),
            Pole("POLE-505", "Village Panchayat Office", centerLat + 0.003, centerLng + 0.003, PoleStatus.DAYTIME_ON),
            Pole("POLE-606", "Primary Health Center", centerLat - 0.003, centerLng + 0.001, PoleStatus.FUSED),
            Pole("POLE-707", "Community Hall Pole", centerLat + 0.001, centerLng - 0.003, PoleStatus.WORKING),
            Pole("POLE-808", "Library Corner", centerLat - 0.001, centerLng - 0.004, PoleStatus.WORKING),
            Pole("POLE-909", "Bus Stand Pole 1", centerLat + 0.004, centerLng + 0.004, PoleStatus.FUSED)
        )
        firebaseService.seedPoles(demoPoles)
    }
}
