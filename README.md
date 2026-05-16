# 🚌 Vidya-Vahini — Student Commute Buddy

**"Waze for Rural Students"** — A crowdsourced bus tracking Android app that ensures students never miss their bus again.

## 📋 Overview

Vidya-Vahini is a real-time, crowdsourced bus status tracker for student-specific routes. When one student sees the bus passing a landmark, they "Ping" the app, and all other students on that route get an instant update with an estimated arrival time.

## ✨ Features

- **🚌 Bus Ping** — One-tap to report "Bus just crossed [stop name]"
- **⏱️ ETA Display** — "Bus expected at your stop in 12 min"
- **📍 Route Visualization** — Horizontal route line showing bus's last known position
- **⚠️ Breakdown Reporting** — Alert other students about bus issues
- **✅ Safe-Reach** — Notify parents/guardians when you reach college safely
- **📱 Lightweight** — Works on low-end smartphones with minimal data usage
- **🔄 Real-time Sync** — Firebase Realtime Database for instant updates

## 🏗️ Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Kotlin |
| Min SDK | 24 (Android 7.0) |
| Architecture | MVVM + Navigation Component |
| Backend | Firebase Realtime Database |
| UI | Material Design 3 + Custom Views |
| Offline | Firebase Persistence + SharedPreferences |

## 🚀 Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1+) or newer
- JDK 17
- Android SDK 34
- A Firebase project

### Step 1: Clone/Open the Project
Open this folder in Android Studio.

### Step 2: Configure Firebase
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project (or use an existing one)
3. Add an Android app with package name: `com.vidyavahini.app`
4. Download the `google-services.json` file
5. **Replace** `app/google-services.json` with your downloaded file

### Step 3: Enable Realtime Database
1. In Firebase Console → Build → Realtime Database
2. Click "Create Database"
3. Start in **Test Mode** (for development)
4. Choose your region

### Step 4: Build & Run
1. Sync Gradle (Android Studio will prompt)
2. Connect an Android device or start an emulator
3. Click ▶️ Run

## 📱 App Flow

```
Splash Screen
    ↓
Registration (Name + Phone + Emergency Contact)
    ↓
Route Selection (Choose your college route + home stop)
    ↓
Dashboard (Main screen)
    ├── ETA Card — shows estimated arrival
    ├── Route Line — visual bus position
    ├── Ping Button — report bus sighting
    └── Breakdown Alert — active issues
    
Bottom Navigation:
    📊 Dashboard | 🕐 History | ⚠️ Alerts | 👤 Profile
```

## 📂 Project Structure

```
app/src/main/
├── java/com/vidyavahini/app/
│   ├── VidyaVahiniApp.kt          # App initialization
│   ├── MainActivity.kt             # Single activity host
│   ├── data/
│   │   ├── model/                   # Data classes (Route, Stop, Ping, etc.)
│   │   └── repository/             # Firebase + SharedPreferences repos
│   ├── ui/
│   │   ├── splash/                  # Splash screen
│   │   ├── register/               # User registration
│   │   ├── routes/                  # Route selection
│   │   ├── dashboard/              # Main dashboard
│   │   ├── ping/                    # Ping bottom sheet
│   │   ├── history/                # Ping history timeline
│   │   ├── breakdown/              # Breakdown reporting
│   │   ├── profile/                # User profile + Safe-Reach
│   │   └── views/                   # Custom views (RouteLineView)
│   └── util/                        # ETA calculator, time utils, constants
└── res/
    ├── layout/                      # XML layouts
    ├── drawable/                     # Icons, shapes, backgrounds
    ├── navigation/                  # Nav graph
    ├── values/                      # Colors, strings, themes, dimens
    └── menu/                        # Bottom navigation menu
```

## 🎯 Impact Goals

- **Educational Access**: Reducing school dropouts caused by transport uncertainty
- **Safety**: Minimizing wait times at isolated stops, especially for girls
- **Efficiency**: Helping students manage study time by knowing commute delays

## 📸 Screenshots

*Open the app in Android Studio and run to see the UI!*

## 📜 License

This project is developed for educational purposes.
