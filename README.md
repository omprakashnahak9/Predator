# Predator Security Monitoring System

Production-grade security monitoring system with AI-powered threat detection, multi-camera support, and real-time alerts.

## Architecture

### Hybrid Approach
- **Supabase**: Authentication, database, storage, real-time subscriptions
- **FastAPI AI Server**: YOLO-based threat detection and analysis
- **IP Webcam**: Camera streaming (external app)
- **Android App**: Viewer, monitoring, and control interface

### Why This Architecture?

1. **Supabase** handles all backend infrastructure (auth, database, storage, real-time)
2. **FastAPI** handles only AI processing (YOLO detection) - what Supabase can't do
3. **IP Webcam** handles camera streaming - proven, reliable, battery-efficient
4. **Android App** focuses on monitoring, alerts, and user experience

## Features

### ✅ Implemented
- User authentication (email/password)
- Multi-camera management
- Live MJPEG stream viewing
- Alert system with threat levels
- Secure token storage
- OTA updates via Supabase Storage
- Modern UI with green theme

### 🚧 In Progress
- AI threat detection integration
- Recording and playback
- Push notifications
- Camera analytics

### 📋 Planned
- Multi-camera grid view
- Advanced alert filtering
- Cloud recording
- Face recognition
- Pose detection

## Setup

### Prerequisites
- Android Studio (for app development)
- Python 3.11+ (for AI server)
- Supabase account
- IP Webcam app (for camera devices)

### 1. Supabase Setup

1. Create a Supabase project at https://supabase.com
2. Run the database schema:
   ```sql
   -- Copy contents from Predator Backend/database-schema-production.sql
   -- Run in Supabase SQL Editor
   ```
3. Disable email confirmation:
   - Go to Authentication > Settings
   - Uncheck "Enable email confirmations"
4. Get your credentials:
   - Project URL: `https://xxx.supabase.co`
   - Anon Key: `eyJhbGc...`

### 2. Android App Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/omprakashnahak9/Predator.git
   cd Predator
   ```

2. Create `Predator App/local.properties`:
   ```properties
   sdk.dir=C\:\\Users\\YourName\\AppData\\Local\\Android\\Sdk
   supabase.url=https://xxx.supabase.co
   supabase.key=eyJhbGc...
   streaming.server.url=https://your-ai-server.onrender.com
   ```

3. Build the app:
   ```bash
   cd "Predator App"
   $env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
   .\gradlew.bat assembleDebug
   ```

4. Install APK:
   ```bash
   # APK location: Predator App/app/build/outputs/apk/debug/app-debug.apk
   ```

### 3. AI Server Setup

#### Local Development
```bash
cd "Predator Backend/ai-server"
pip install -r requirements.txt
python main.py
```

#### Deploy to Render
1. Create a new Web Service on Render
2. Connect your GitHub repository
3. Set root directory: `Predator Backend/ai-server`
4. Build command: `pip install -r requirements.txt`
5. Start command: `uvicorn main:app --host 0.0.0.0 --port $PORT`
6. Deploy!

### 4. Camera Setup

1. Install "IP Webcam" from Play Store on camera device
2. Open IP Webcam app
3. Scroll down and tap "Start server"
4. Note the IP address (e.g., `http://192.168.1.100:8080`)
5. In Predator app, tap "Add Camera"
6. Enter camera name and IP address
7. Tap "Test Connection" then "Save"

## Usage

### For Viewers (Monitoring)
1. Open Predator app
2. Login with your credentials
3. View camera list on Home screen
4. Tap camera to view live feed
5. AI detection runs automatically
6. Receive alerts for threats

### For Camera Devices
1. Install IP Webcam app
2. Start server
3. Keep device plugged in and charged
4. App runs in background

## Project Structure

```
Predator/
├── Predator App/              # Android app
│   ├── app/
│   │   ├── src/main/java/com/hackathon/predator/
│   │   │   ├── data/          # Data layer
│   │   │   │   ├── auth/      # Authentication
│   │   │   │   ├── local/     # Local database
│   │   │   │   ├── model/     # Data models
│   │   │   │   ├── repository/# Repositories
│   │   │   │   ├── streaming/ # MJPEG viewer
│   │   │   │   └── update/    # OTA updates
│   │   │   ├── ui/            # UI layer
│   │   │   │   ├── components/# Reusable components
│   │   │   │   ├── screens/   # App screens
│   │   │   │   └── theme/     # Theme & colors
│   │   │   ├── viewmodel/     # ViewModels
│   │   │   └── navigation/    # Navigation
│   │   └── build.gradle.kts
│   └── local.properties       # Supabase credentials
├── Predator Backend/
│   ├── ai-server/             # FastAPI AI server
│   │   ├── main.py           # Server entry point
│   │   ├── requirements.txt  # Python dependencies
│   │   └── README.md         # Server documentation
│   └── database-schema-production.sql
└── README.md                  # This file
```

## API Documentation

### AI Server Endpoints

#### POST /analyze-frame
Analyze a camera frame for threats

**Request:**
```bash
curl -X POST https://your-server.onrender.com/analyze-frame \
  -F "file=@frame.jpg"
```

**Response:**
```json
{
  "threat_detected": false,
  "threat_level": "low",
  "person_count": 1,
  "alert_message": "✓ 1 person(s) detected",
  "timestamp": "2024-01-23T10:30:00"
}
```

## Database Schema

### Tables
- `profiles` - User profiles (auto-created on signup)
- `cameras` - Camera configurations
- `events` - Detection events
- `alerts` - Security alerts
- `camera_analytics` - Usage statistics
- `app_versions` - OTA update versions

### Row Level Security (RLS)
All tables have RLS policies to ensure users can only access their own data.

## Security

- JWT-based authentication via Supabase
- Encrypted token storage on device
- Row Level Security on all database tables
- HTTPS for all API calls
- No hardcoded credentials

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

MIT License - see LICENSE file for details

## Support

For issues and questions:
- GitHub Issues: https://github.com/omprakashnahak9/Predator/issues
- Email: 211161779+omprakashnahak9@users.noreply.github.com

## Acknowledgments

- Supabase for backend infrastructure
- YOLOv8 for object detection
- IP Webcam for camera streaming
- Jetpack Compose for modern Android UI
