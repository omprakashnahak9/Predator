# Predator - Security Monitoring System

A production-style Android security monitoring app built with Jetpack Compose for hackathons.

## Features

### ✅ Implemented
- **Login Screen** - Clean UI with dummy authentication
- **Home Screen** - List of cameras with add functionality
- **Add Camera** - Form to add camera details (name, location, stream URL)
- **Live View** - Play CCTV streams using ExoPlayer or WebView (MJPEG fallback)
- **Alerts Screen** - List of security alerts with threat scores
- **Alert Detail** - Detailed view of individual alerts
- **Profile Screen** - User profile with logout
- **Bottom Navigation** - Easy navigation between Cameras, Alerts, and Profile
- **Dark Theme** - Professional security app aesthetic
- **Room Database** - Local storage for cameras and alerts
- **MVVM Architecture** - Clean separation of concerns

## Tech Stack

- **Kotlin** - Modern Android development
- **Jetpack Compose** - Declarative UI
- **Navigation Compose** - Screen navigation
- **Room Database** - Local data persistence
- **ExoPlayer** - Video streaming (HLS, RTSP)
- **WebView** - MJPEG stream fallback
- **Material 3** - Modern design system
- **Coroutines & Flow** - Async operations

## Project Structure

```
app/src/main/java/com/hackathon/predator/
├── data/
│   ├── local/
│   │   ├── PredatorDatabase.kt
│   │   ├── CameraDao.kt
│   │   └── AlertDao.kt
│   ├── model/
│   │   ├── Camera.kt
│   │   └── Alert.kt
│   └── repository/
│       ├── CameraRepository.kt
│       └── AlertRepository.kt
├── navigation/
│   ├── Screen.kt
│   └── NavGraph.kt
├── ui/
│   ├── components/
│   │   ├── BottomNavBar.kt
│   │   └── ThreatBadge.kt
│   ├── screens/
│   │   ├── LoginScreen.kt
│   │   ├── HomeScreen.kt
│   │   ├── AddCameraScreen.kt
│   │   ├── LiveViewScreen.kt
│   │   ├── AlertsScreen.kt
│   │   ├── AlertDetailScreen.kt
│   │   └── ProfileScreen.kt
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
├── viewmodel/
│   ├── CameraViewModel.kt
│   └── AlertViewModel.kt
└── MainActivity.kt
```

## Setup Instructions

1. **Clone/Open Project** in Android Studio
2. **Sync Gradle** - Wait for dependencies to download
3. **Run on Emulator or Device** - Min SDK 24 (Android 7.0)

## Usage

### Login
- Enter any username/password (dummy authentication)
- Click LOGIN to proceed

### Add Camera
1. Click the **+** FAB on Home screen
2. Enter camera details:
   - Name: e.g., "Front Gate"
   - Location: e.g., "Main Entrance"
   - Stream URL: e.g., `http://192.168.1.8:8080/video`
3. Click SAVE CAMERA

### View Live Stream
- Tap any camera card to open live view
- Toggle between ExoPlayer and WebView if needed
- Supports HTTP/HTTPS streams, MJPEG, HLS

### View Alerts
- Navigate to Alerts tab
- Tap any alert to see details
- Threat scores color-coded:
  - 🟢 Green (0-30): Low
  - 🟡 Yellow (31-70): Medium
  - 🔴 Red (71-100): High

## Stream URL Examples

```
MJPEG: http://192.168.1.8:8080/video
HLS: http://example.com/stream.m3u8
RTSP: rtsp://192.168.1.100:554/stream
```

## Dependencies

See `app/build.gradle.kts` for complete list:
- Compose BOM 2023.10.01
- Navigation Compose 2.7.6
- Room 2.6.1
- ExoPlayer (Media3) 1.2.0
- Material 3

## Build Configuration

- **compileSdk**: 34
- **minSdk**: 24
- **targetSdk**: 34
- **Kotlin**: 1.9.20
- **Gradle**: 8.2

## Notes

- Dummy alerts are auto-generated on first launch
- Internet permission enabled for streaming
- Clear text traffic allowed for HTTP streams
- Dark theme enforced for security aesthetic

## License

MIT License - Free for hackathon use
