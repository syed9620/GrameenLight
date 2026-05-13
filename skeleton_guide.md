S# 🌟 Grameen-Light — Android App Skeleton Guide
**Project ID:** 47 | **MindMatrix VTU Internship Program**  
**Tech Stack:** Kotlin · Jetpack Compose · Room DB · Firebase Realtime DB  
**Target:** Android 8.0+ (API 26)  
**Architecture:** MVVM + Repository + Clean Architecture

---

## 📁 Full Project Structure

```
GrameenLight/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/grameenlight/app/
│   │       │   ├── MainActivity.kt                  ← App entry point
│   │       │   ├── GrameenLightApp.kt               ← Application class (Hilt)
│   │       │   │
│   │       │   ├── data/
│   │       │   │   ├── local/
│   │       │   │   │   ├── AppDatabase.kt           ← Room DB definition
│   │       │   │   │   ├── dao/
│   │       │   │   │   │   ├── PoleDao.kt           ← Pole CRUD operations
│   │       │   │   │   │   └── ComplaintDao.kt      ← Complaint CRUD operations
│   │       │   │   │   └── entity/
│   │       │   │   │       ├── PoleEntity.kt        ← Room table: poles
│   │       │   │   │       └── ComplaintEntity.kt   ← Room table: complaints
│   │       │   │   │
│   │       │   │   ├── remote/
│   │       │   │   │   └── FirebaseService.kt       ← Firebase read/write
│   │       │   │   │
│   │       │   │   └── repository/
│   │       │   │       ├── PoleRepository.kt        ← Offline-first logic
│   │       │   │       └── ComplaintRepository.kt   ← Complaint sync logic
│   │       │   │
│   │       │   ├── domain/
│   │       │   │   └── model/
│   │       │   │       ├── Pole.kt                  ← Domain model
│   │       │   │       └── Complaint.kt             ← Domain model
│   │       │   │
│   │       │   ├── ui/
│   │       │   │   ├── theme/
│   │       │   │   │   ├── Theme.kt                 ← Dark/Light theme switch
│   │       │   │   │   ├── Color.kt                 ← App color palette
│   │       │   │   │   └── Type.kt                  ← Typography (min 16sp)
│   │       │   │   │
│   │       │   │   ├── screens/
│   │       │   │   │   ├── map/
│   │       │   │   │   │   ├── PoleMapScreen.kt     ← FR-01: Simulated map UI
│   │       │   │   │   │   └── PoleMapViewModel.kt  ← Map state & events
│   │       │   │   │   │
│   │       │   │   │   ├── report/
│   │       │   │   │   │   ├── ReportBottomSheet.kt ← FR-03: One-tap submission
│   │       │   │   │   │   └── ReportViewModel.kt   ← Report logic + ID gen
│   │       │   │   │   │
│   │       │   │   │   ├── tracker/
│   │       │   │   │   │   ├── RepairTrackerScreen.kt ← FR-06: Assigned/Fixed
│   │       │   │   │   │   └── RepairTrackerViewModel.kt
│   │       │   │   │   │
│   │       │   │   │   └── dashboard/
│   │       │   │   │       ├── EnergyDashboardScreen.kt ← FR-07: kWh saved chart
│   │       │   │   │       └── EnergyDashboardViewModel.kt
│   │       │   │   │
│   │       │   │   └── components/
│   │       │   │       ├── PoleMarker.kt            ← Color-coded dot component
│   │       │   │       ├── ComplaintCard.kt         ← Complaint ID display card
│   │       │   │       └── StatusChip.kt            ← Working/Fused/Daytime chip
│   │       │   │
│   │       │   ├── navigation/
│   │       │   │   └── NavGraph.kt                  ← Compose Navigation setup
│   │       │   │
│   │       │   └── di/
│   │       │       ├── AppModule.kt                 ← Hilt: DB + Firebase bindings
│   │       │       └── RepositoryModule.kt          ← Hilt: Repository bindings
│   │       │
│   │       ├── res/
│   │       │   ├── values/
│   │       │   │   ├── strings.xml
│   │       │   │   └── colors.xml
│   │       │   └── drawable/
│   │       │       └── ic_pole.xml                  ← Pole icon
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── build.gradle.kts
└── google-services.json                             ← Firebase config (add manually)
```

---

## 🔑 Key Files — Skeleton Code

### 1. `MainActivity.kt`
**Role:** Entry point. Hosts Compose content + sets up theme toggle.

```kotlin
// app/src/main/java/com/grameenlight/app/MainActivity.kt
package com.grameenlight.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.grameenlight.app.navigation.NavGraph
import com.grameenlight.app.ui.theme.GrameenLightTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }
            GrameenLightTheme(darkTheme = isDarkTheme) {
                NavGraph(
                    onThemeToggle = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}
```

**Common Errors:**
- ❌ `@AndroidEntryPoint` missing → Hilt crash on launch
- ❌ `google-services.json` not in `/app` folder → Firebase init fails

---

### 2. `GrameenLightApp.kt`
**Role:** Application class. Required for Hilt DI.

```kotlin
// app/src/main/java/com/grameenlight/app/GrameenLightApp.kt
package com.grameenlight.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class GrameenLightApp : Application()
```

**AndroidManifest.xml** — Add `android:name`:
```xml
<application
    android:name=".GrameenLightApp"
    ...>
```

---

### 3. `Pole.kt` (Domain Model)
**Role:** Core data model representing one streetlight pole.

```kotlin
// domain/model/Pole.kt
package com.grameenlight.app.domain.model

data class Pole(
    val id: String,           // e.g., "POLE_001"
    val name: String,
    val x: Float,             // Grid X position (0–100 range for simulated map)
    val y: Float,             // Grid Y position
    val status: PoleStatus,
    val lastUpdated: Long = System.currentTimeMillis()
)

enum class PoleStatus {
    WORKING,      // Green dot
    FUSED,        // Red dot
    DAYTIME_ON    // Yellow dot — light ON during day (energy waste)
}
```

---

### 4. `Complaint.kt` (Domain Model)
**Role:** Represents a citizen's report. Complaint ID is auto-generated.

```kotlin
// domain/model/Complaint.kt
package com.grameenlight.app.domain.model

data class Complaint(
    val complaintId: String,     // AUTO-GENERATED: "GRL-20260507-0001"
    val poleId: String,
    val reportedStatus: PoleStatus,
    val timestamp: Long,
    val repairStatus: RepairStatus = RepairStatus.PENDING
)

enum class RepairStatus {
    PENDING,     // Just submitted
    ASSIGNED,    // Panchayat acknowledged
    FIXED        // Resolved
}
```

**Complaint ID Generation Logic:**
```kotlin
// In ComplaintRepository.kt
fun generateComplaintId(): String {
    val date = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
    val seq = (System.currentTimeMillis() % 10000).toString().padStart(4, '0')
    return "GRL-$date-$seq"     // e.g., GRL-20260507-3421
}
```

---

### 5. `PoleEntity.kt` + `ComplaintEntity.kt` (Room Entities)

```kotlin
// data/local/entity/PoleEntity.kt
@Entity(tableName = "poles")
data class PoleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val x: Float,
    val y: Float,
    val status: String,          // Store enum as String
    val lastUpdated: Long
)

// data/local/entity/ComplaintEntity.kt
@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val complaintId: String,
    val poleId: String,
    val reportedStatus: String,
    val timestamp: Long,
    val repairStatus: String
)
```

---

### 6. `AppDatabase.kt`
**Role:** Room database, holds both tables.

```kotlin
// data/local/AppDatabase.kt
@Database(entities = [PoleEntity::class, ComplaintEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun poleDao(): PoleDao
    abstract fun complaintDao(): ComplaintDao
}
```

---

### 7. `PoleMapScreen.kt` ← ⭐ CRITICAL SCREEN
**Role:** Shows simulated village map with color-coded pole dots (FR-01, FR-02).

```kotlin
// ui/screens/map/PoleMapScreen.kt
@Composable
fun PoleMapScreen(
    viewModel: PoleMapViewModel = hiltViewModel(),
    onPoleTapped: (Pole) -> Unit,
    onThemeToggle: () -> Unit
) {
    val poles by viewModel.poles.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Simulated map grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            poles.forEach { pole ->
                val color = when (pole.status) {
                    PoleStatus.WORKING    -> Color(0xFF4CAF50)  // Green
                    PoleStatus.FUSED      -> Color(0xFFF44336)  // Red
                    PoleStatus.DAYTIME_ON -> Color(0xFFFFEB3B)  // Yellow
                }
                // Draw dot at pole's grid position
                drawCircle(
                    color = color,
                    radius = 18f,
                    center = Offset(
                        x = pole.x / 100f * size.width,
                        y = pole.y / 100f * size.height
                    )
                )
            }
        }

        // Tap detection overlay — each pole marker is tappable
        poles.forEach { pole ->
            // Clickable Box positioned over each dot
            Box(
                modifier = Modifier
                    .offset(
                        x = with(LocalDensity.current) { (pole.x / 100f * ...).toDp() },
                        y = with(LocalDensity.current) { (pole.y / 100f * ...).toDp() }
                    )
                    .size(36.dp)
                    .clickable { onPoleTapped(pole) }
            )
        }

        // Theme toggle button
        IconButton(onClick = onThemeToggle, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
            Icon(Icons.Default.LightMode, contentDescription = "Toggle Theme")
        }
    }
}
```

**Common Errors:**
- ❌ Tap offset math — test `LocalDensity` conversion carefully
- ❌ Poles not showing — check `viewModel.poles` StateFlow is emitting

---

### 8. `ReportBottomSheet.kt` ← ⭐ CRITICAL SCREEN
**Role:** One-tap reporting + shows generated Complaint ID (FR-03, FR-04).

```kotlin
// ui/screens/report/ReportBottomSheet.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportBottomSheet(
    pole: Pole,
    onDismiss: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val complaintId by viewModel.lastComplaintId.collectAsState()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Report Pole: ${pole.name}", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            // Status selector — one tap to choose
            PoleStatus.entries.forEach { status ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.submitReport(pole, status) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusChip(status = status)
                    Spacer(Modifier.width(12.dp))
                    Text(status.name.replace('_', ' '))
                }
            }

            // Show generated Complaint ID after submission
            complaintId?.let {
                Spacer(Modifier.height(16.dp))
                Text("✅ Complaint ID: $it", style = MaterialTheme.typography.bodyLarge, color = Color.Green)
            }
        }
    }
}
```

---

### 9. `RepairTrackerScreen.kt`
**Role:** Panchayat view — lists complaints with PENDING/ASSIGNED/FIXED status (FR-06).

```kotlin
// ui/screens/tracker/RepairTrackerScreen.kt
@Composable
fun RepairTrackerScreen(viewModel: RepairTrackerViewModel = hiltViewModel()) {
    val complaints by viewModel.allComplaints.collectAsState()

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(complaints) { complaint ->
            ComplaintCard(
                complaint = complaint,
                onMarkAssigned = { viewModel.updateRepairStatus(complaint.complaintId, RepairStatus.ASSIGNED) },
                onMarkFixed    = { viewModel.updateRepairStatus(complaint.complaintId, RepairStatus.FIXED) }
            )
        }
    }
}
```

---

### 10. `NavGraph.kt`
**Role:** Wires all screens with Compose Navigation.

```kotlin
// navigation/NavGraph.kt
@Composable
fun NavGraph(onThemeToggle: () -> Unit) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "map") {
        composable("map") {
            PoleMapScreen(
                onPoleTapped = { pole ->
                    navController.navigate("report/${pole.id}")
                },
                onThemeToggle = onThemeToggle
            )
        }
        composable("report/{poleId}") { backStackEntry ->
            val poleId = backStackEntry.arguments?.getString("poleId") ?: return@composable
            ReportBottomSheet(pole = /* fetch pole by ID */ , onDismiss = { navController.popBackStack() })
        }
        composable("tracker") {
            RepairTrackerScreen()
        }
        composable("dashboard") {
            EnergyDashboardScreen()
        }
    }
}
```

---

### 11. `FirebaseService.kt`
**Role:** Reads/writes pole + complaint data to Firebase Realtime DB (FR-05).

```kotlin
// data/remote/FirebaseService.kt
class FirebaseService @Inject constructor() {
    private val db = FirebaseDatabase.getInstance().reference

    fun syncPoleStatus(pole: Pole) {
        db.child("poles").child(pole.id).setValue(
            mapOf("status" to pole.status.name, "lastUpdated" to pole.lastUpdated)
        )
    }

    fun observePoles(onUpdate: (List<Pole>) -> Unit) {
        db.child("poles").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val poles = snapshot.children.mapNotNull { it.toPole() }
                onUpdate(poles)
            }
            override fun onCancelled(error: DatabaseError) { /* log error */ }
        })
    }

    fun submitComplaint(complaint: Complaint) {
        db.child("complaints").child(complaint.complaintId).setValue(complaint)
    }
}
```

---

### 12. `AppModule.kt` (Hilt DI)

```kotlin
// di/AppModule.kt
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "grameen_light_db").build()

    @Provides fun providePoleDao(db: AppDatabase): PoleDao = db.poleDao()
    @Provides fun provideComplaintDao(db: AppDatabase): ComplaintDao = db.complaintDao()

    @Provides @Singleton
    fun provideFirebaseService(): FirebaseService = FirebaseService()
}
```

---

## 🏗️ build.gradle.kts (app level) — Key Dependencies

```kotlin
dependencies {
    // Jetpack Compose
    implementation(platform("androidx.compose:compose-bom:2024.04.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Room DB
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // Firebase
    implementation(platform("com.google.firebase:firebase-bom:33.0.0"))
    implementation("com.google.firebase:firebase-database-ktx")

    // Hilt DI
    implementation("com.google.dagger:hilt-android:2.51")
    kapt("com.google.dagger:hilt-compiler:2.51")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")

    // Charts (Energy Dashboard)
    implementation("com.patrykandpatrick.vico:compose-m3:2.0.0")
}
```

---

## 🔴 Color Coding Reference (FR-02)

| Status | Color | Hex | Meaning |
|---|---|---|---|
| `WORKING` | 🟢 Green | `#4CAF50` | Light functioning normally at night |
| `FUSED` | 🔴 Red | `#F44336` | Bulb is fused / not working |
| `DAYTIME_ON` | 🟡 Yellow | `#FFEB3B` | Light is ON during the day (energy waste) |
| `ASSIGNED` | 🔵 Blue | `#2196F3` | Panchayat has acknowledged the complaint |
| `FIXED` | ⚪ Grey | `#9E9E9E` | Complaint resolved |

---

## 🧾 Complaint ID Format (FR-04)

```
GRL - YYYYMMDD - XXXX
 |       |         |
 |       |         └── 4-digit sequence (from timestamp millis mod 10000)
 |       └──────────── Date of report
 └──────────────────── Grameen Light prefix

Example: GRL-20260507-3421
```

---

## 🔄 Data Flow Summary

```
[Citizen taps pole on map]
        ↓
[ReportBottomSheet opens]  ← FR-03: One tap
        ↓
[Complaint ID generated]   ← FR-04: GRL-YYYYMMDD-XXXX
        ↓
[Saved to Room DB]         ← FR-08: Offline first
        ↓
[Synced to Firebase]       ← FR-05: Real-time
        ↓
[Panchayat sees update]    ← FR-06: Repair tracker
        ↓
[Energy dashboard updates] ← FR-07: kWh saved
```

---

## ✅ Success Criteria Checklist

| SC ID | Criterion | Implemented In |
|---|---|---|
| SC-01 | Color-coded dots on map | `PoleMapScreen.kt` + `PoleMarker.kt` |
| SC-02 | Complaint ID for every report | `ReportViewModel.kt` → `generateComplaintId()` |
| SC-03 | Reporting flow < 3 seconds | `ReportBottomSheet.kt` (one-tap design) |
| SC-04 | Firebase sync < 3 seconds | `FirebaseService.kt` → `observePoles()` |
| SC-05 | Offline functionality | `AppDatabase.kt` + `PoleRepository.kt` |

---

## ⚠️ Common Errors & Fixes

| Screen / File | Error | Fix |
|---|---|---|
| `MainActivity.kt` | App crashes on launch | Add `@AndroidEntryPoint`, check `GrameenLightApp` in Manifest |
| `FirebaseService.kt` | Firebase not connecting | Verify `google-services.json` is in `/app`, apply plugin in gradle |
| `PoleMapScreen.kt` | Dots not appearing | Check `Canvas` size is non-zero; print pole list in logs |
| `ReportBottomSheet.kt` | Complaint ID is null | Ensure `submitReport()` sets `lastComplaintId` StateFlow |
| `AppDatabase.kt` | Room schema error | Increment `version` + add migration OR use `fallbackToDestructiveMigration()` |
| `NavGraph.kt` | Navigation crash | Pass pole object via ViewModel, not NavArgs (use `SavedStateHandle`) |
| General | Hilt injection fails | Check `@HiltViewModel` on ViewModels, `@Inject constructor` on repos |

---

## 🚀 Recommended Build Order

1. **Week 1** — Domain models + Room DB + Hilt setup
2. **Week 2** — `PoleMapScreen` with simulated poles (hardcoded JSON first)
3. **Week 3** — `ReportBottomSheet` + Complaint ID + Firebase sync
4. **Week 4** — `RepairTrackerScreen` + `EnergyDashboardScreen` + Dark/Light theme

---

*Grameen-Light — Citizen-Led Streetlight Audit for Rural India*  
*MindMatrix VTU Internship | Project 47 | v1.0 | April 2026*
