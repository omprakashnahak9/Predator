# 🛡️ Predator Security Monitoring System

Production-grade security monitoring system with AI-powered threat detection, real-time alerts, and live camera streaming.

## ✨ Features

- 🎥 **Live Camera Streaming** - HLS streaming with low latency
- 🤖 **AI Threat Detection** - YOLO object detection + pose estimation
- 📱 **Android App** - Camera mode & viewer mode
- 🔔 **Real-time Alerts** - Instant notifications for threats
- 👤 **User Authentication** - Secure login with Supabase
- 📊 **Analytics** - Camera statistics and event tracking
- 🔄 **OTA Updates** - Wireless app updates

## 🏗️ Architecture

```
┌─────────────┐         ┌─────────────┐         ┌─────────────┐
│   Camera    │────────▶│   Cloud     │────────▶│   Viewer    │
│   Device    │  Upload │   Server    │  Stream │   Device    │
│  (Android)  │  Frames │  (Render)   │   HLS   │  (Android)  │
└─────────────┘         └─────────────┘         └─────────────┘
                              │
                              ▼
                        ┌─────────────┐
                        │  Supabase   │
                        │  Database   │
                        └─────────────┘
```

## 🚀 Tech Stack

### Backend
- **Supabase** - PostgreSQL database, authentication, storage
- **FastAPI** - Python web framework for AI processing
- **FFmpeg** - Video processing and HLS conversion
- **Docker** - Containerized deployment

### AI Models
- **YOLOv8** - Object detection
- **MediaPipe** - Pose estimation
- **OpenCV** - Image processing

### Mobile App
- **Kotlin** - Programming language
- **Jetpack Compose** - Modern UI framework
- **CameraX** - Camera API
- **ExoPlayer** - Video playback
- **Room** - Local database
- **OkHttp** - Networking

### Streaming
- **HLS** - HTTP Live Streaming protocol
- **WebSocket** - Real-time frame upload
- **H.264** - Video codec

## 📦 Project Structure

```
Predator/
├── Predator App/              # Android application
│   ├── app/src/main/
│   │   ├── java/com/hackathon/predator/
│   │   │   ├── data/          # Data layer
│   │   │   ├── ui/            # UI components
│   │   │   ├── viewmodel/     # ViewModels
│   │   │   └── navigation/    # Navigation
│   │   └── res/               # Resources
│   └── build.gradle.kts
│
├── Predator Backend/          # Backend services
│   ├── ai-server/             # FastAPI streaming server
│   │   ├── main_minimal.py    # HLS streaming server
│   │   ├── Dockerfile         # Docker configuration
│   │   ├── requirements-minimal.txt
│   │   └── render.yaml        # Render deployment config
│   └── *.sql                  # Database schemas
│
└── DEPLOY_NOW.md              # Deployment guide
```

## 🎯 Quick Start

### 1. Deploy Backend

```bash
# See DEPLOY_NOW.md for detailed instructions
# Deploy to Render (recommended) or Railway
```

### 2. Setup Supabase

1. Create account at https://supabase.com
2. Create new project
3. Run SQL schemas from `Predator Backend/`
4. Get API keys from project settings

### 3. Configure Android App

Edit `Predator App/local.properties`:
```properties
supabase.url=YOUR_SUPABASE_URL
supabase.key=YOUR_SUPABASE_KEY
streaming.server.url=YOUR_RENDER_URL
```

### 4. Build & Install

```bash
cd "Predator App"
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 📖 Documentation

- **[DEPLOY_NOW.md](DEPLOY_NOW.md)** - Quick deployment guide
- **[GETTING_STARTED.md](GETTING_STARTED.md)** - Setup instructions

## 🔐 Security Features

- ✅ End-to-end encryption (HTTPS/WSS)
- ✅ Row Level Security (RLS) in database
- ✅ Secure token storage (Android Keystore)
- ✅ Authentication with Supabase Auth
- ✅ API key protection

## 🌐 Deployment

### Recommended: Render

- Free tier: 750 hours/month
- Automatic HTTPS/SSL
- Docker support
- Auto-deploy from GitHub

See [DEPLOY_NOW.md](DEPLOY_NOW.md) for step-by-step guide.

## 📱 App Features

### Camera Mode
- Real-time video capture
- Frame upload to cloud
- Connection status monitoring
- Camera controls

### Viewer Mode
- Live stream playback
- Multiple camera support
- Low latency streaming
- Automatic reconnection

### Alerts
- Real-time threat notifications
- Alert history
- Threat level indicators
- Detailed event information

### Profile
- User information
- Camera management
- Settings
- Logout

## 🛠️ Development

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 11 or later
- Python 3.11
- FFmpeg
- Git

### Local Development

**Backend:**
```bash
cd "Predator Backend/ai-server"
pip install -r requirements-minimal.txt
python main_minimal.py
```

**Android:**
```bash
cd "Predator App"
./gradlew assembleDebug
```

## 📊 Performance

- **Streaming Latency:** 2-4 seconds
- **Frame Rate:** 15 FPS
- **Video Quality:** 720p H.264
- **Bandwidth:** ~1.5 Mbps per stream

## 🤝 Contributing

This is a hackathon project. Feel free to fork and improve!

## 📄 License

MIT License - See LICENSE file for details

## 🙏 Acknowledgments

- Supabase for backend infrastructure
- FastAPI for Python web framework
- YOLOv8 for object detection
- MediaPipe for pose estimation

---

**Built for Srusti Hackathon 2026** 🚀
