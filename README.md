# 🌟 Grameen Light

**Grameen Light** is a citizen-led streetlight audit and monitoring application designed to empower rural communities in India. By bridging the gap between citizens and local governance (Panchayats), the app ensures efficient maintenance of public infrastructure and promotes energy conservation.

---

## 🚀 Key Features

- **📍 Interactive Village Map**: A simulated map view with color-coded markers representing every streetlight pole.
- **⚡ One-Tap Reporting**: Citizens can report streetlight status (*Working*, *Fused*, or *Daytime-On*) in under 3 seconds.
- **🎫 Unique Complaint Tracking**: Every report generates a unique ID (e.g., `GRL-20260513-4821`) for transparent tracking.
- **🛠️ Repair Management**: A dedicated interface for Panchayats to acknowledge complaints, assign workers, and mark issues as resolved.
- **📊 Energy Dashboard**: Real-time visualization of energy saved by identifying "Daytime-On" poles.
- **📶 Offline-First Design**: Fully functional without internet access; data syncs automatically with Firebase when the connection is restored.
- **🌓 Dynamic UI**: Modern, accessible interface with support for both Light and Dark themes.

---

## 🛠️ Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Modern Declarative UI)
- **Database**: 
  - **Room DB**: Local persistence for offline-first reliability.
  - **Firebase Realtime DB**: Instant cloud synchronization.
- **Dependency Injection**: Hilt (Dagger)
- **Architecture**: MVVM + Repository Pattern + Clean Architecture
- **Charts**: Vico for the Energy Dashboard

---

## 📂 Project Structure

```text
GrameenLight/
├── app/
│   ├── src/main/java/com/grameenlight/app/
│   │   ├── data/          # Local (Room) & Remote (Firebase) data sources
│   │   ├── domain/        # Business logic models
│   │   ├── ui/            # Compose screens, themes, and components
│   │   ├── navigation/    # App routing logic
│   │   └── di/            # Hilt dependency injection modules
│   └── build.gradle.kts   # Dependencies & build config
└── google-services.json    # Firebase configuration
```

---

## ⚙️ Getting Started

### Prerequisites
- Android Studio Ladybug (or newer)
- JDK 17+
- A Firebase Project (for Realtime Database)

### Installation
1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/grameen-light.git
   ```
2. **Add Firebase**:
   - Place your `google-services.json` in the `/app` directory.
   - Enable **Realtime Database** and **Anonymous Authentication** in the Firebase Console.
3. **Build & Run**:
   - Open the project in Android Studio.
   - Sync Gradle and run the app on an emulator or physical device (Android 8.0+).

---

## 🔴 Color Coding Reference

| Status | Marker Color | Meaning |
|---|---|---|
| `WORKING` | 🟢 Green | Light functioning normally at night. |
| `FUSED` | 🔴 Red | Bulb is fused or not working. |
| `DAYTIME_ON` | 🟡 Yellow | Light is ON during the day (Energy Waste). |
| `ASSIGNED` | 🔵 Blue | Panchayat has acknowledged the report. |
| `FIXED` | ⚪ Grey | Complaint has been resolved. |

---

## 🔑 Panchayat Login Details

To access the **Panchayat Officer** features (Repair Tracker, Energy Dashboard):
- **Role**: Select "Panchayat Officer"
- **Authorized Phone Number**: `9380635627`
- **Name**: Any valid name

**Citizen Login**:
- **Role**: Select "Citizen"
- **Phone Number**: Any valid 10-digit number

---

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📝 License

Distributed under the MIT License. See `LICENSE` for more information.

---

*Built with ❤️ for rural empowerment as part of the MindMatrix VTU Internship Program.*
