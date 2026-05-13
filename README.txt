GRAMEEN LIGHT - PROJECT README
=============================

Grameen Light is a citizen-led streetlight audit and monitoring application designed to empower rural communities in India. By bridging the gap between citizens and local governance (Panchayats), the app ensures efficient maintenance of public infrastructure and promotes energy conservation.

KEY FEATURES
------------
- Interactive Village Map: A simulated map view with color-coded markers representing every streetlight pole.
- One-Tap Reporting: Citizens can report streetlight status (Working, Fused, or Daytime-On) in under 3 seconds.
- Unique Complaint Tracking: Every report generates a unique ID (e.g., GRL-20260513-4821) for transparent tracking.
- Repair Management: A dedicated interface for Panchayats to acknowledge complaints, assign workers, and mark issues as resolved.
- Energy Dashboard: Real-time visualization of energy saved by identifying "Daytime-On" poles.
- Offline-First Design: Fully functional without internet access; data syncs automatically with Firebase when the connection is restored.
- Dynamic UI: Modern, accessible interface with support for both Light and Dark themes.

TECH STACK
----------
- Language: Kotlin
- UI Framework: Jetpack Compose
- Database: Room DB (Local) & Firebase Realtime DB (Cloud)
- Dependency Injection: Hilt (Dagger)
- Architecture: MVVM + Repository Pattern + Clean Architecture
- Charts: Vico

PROJECT STRUCTURE
-----------------
GrameenLight/
├── app/
│   ├── src/main/java/com/grameenlight/app/
│   │   ├── data/          # Local & Remote data sources
│   │   ├── domain/        # Business logic models
│   │   ├── ui/            # Screens, themes, and components
│   │   ├── navigation/    # App routing logic
│   │   └── di/            # Hilt injection modules
│   └── build.gradle.kts   # Dependencies
└── google-services.json    # Firebase configuration

GETTING STARTED
---------------
Prerequisites:
- Android Studio Ladybug (or newer)
- JDK 17+
- A Firebase Project

Installation:
1. Clone the repository.
2. Add your google-services.json to the /app directory.
3. Enable Realtime Database and Anonymous Authentication in Firebase.
4. Build and run the project in Android Studio.

COLOR CODING REFERENCE
----------------------
Status        | Meaning
------------- | --------------------------------------------------
WORKING       | Light functioning normally at night (Green).
FUSED         | Bulb is fused or not working (Red).
DAYTIME_ON    | Light is ON during the day (Energy Waste - Yellow).
ASSIGNED      | Panchayat has acknowledged the report (Blue).
FIXED         | Complaint has been resolved (Grey).

PANCHAYAT LOGIN DETAILS
-----------------------
To access the Panchayat Officer features (Repair Tracker, Energy Dashboard):
- Role: Select "Panchayat Officer"
- Authorized Phone Number: 9380635627
- Name: Any valid name

Citizen Login:
- Role: Select "Citizen"
- Phone Number: Any valid 10-digit number

CONTRIBUTING
------------
Contributions are welcome! Please feel free to submit a Pull Request.

LICENSE
-------
Distributed under the MIT License.

----------------------------------------------------------------------
Built for rural empowerment as part of the MindMatrix VTU Internship Program.
