# Socket.IO Real-Time Streaming

## ✅ What Changed

Replaced HLS streaming with Socket.IO for simpler, real-time frame streaming.

### Before (HLS)
- Camera → WebSocket → FFmpeg → HLS segments → Viewer
- Complex: FFmpeg processing, file management, segment cleanup
- Higher latency: 2-4 seconds
- Heavy dependencies

### After (Socket.IO)
- Camera → Socket.IO → Viewer
- Simple: Direct frame broadcasting
- Lower latency: < 1 second
- Lightweight: No FFmpeg needed

## 🏗️ Architecture

```
┌─────────────┐         ┌─────────────┐         ┌─────────────┐
│   Camera    │────────▶│  Socket.IO  │────────▶│   Viewer    │
│   Device    │  Frames │   Server    │  Frames │   Device    │
│  (Android)  │  Base64 │  (Render)   │  Base64 │  (Android)  │
└─────────────┘         └─────────────┘         └─────────────┘
```

## 📦 Components

### Backend (Python)
- **main_socketio.py** - Socket.IO server
- **requirements-socketio.txt** - Dependencies (no FFmpeg!)

### Android
- **SocketIOStreamManager.kt** - Camera frame sender
- **SocketIOViewerManager.kt** - Viewer frame receiver
- **CameraStreamingScreen.kt** - Camera UI
- **LiveViewScreen.kt** - Viewer UI

## 🔄 How It Works

### Camera Device

1. **Connect to Socket.IO server**
   ```kotlin
   socket.connect()
   ```

2. **Register as camera**
   ```kotlin
   socket.emit("start_camera", {
       camera_id: "LivingRoom",
       camera_name: "Living Room"
   })
   ```

3. **Send frames (15 FPS)**
   ```kotlin
   socket.emit("frame", {
       camera_id: "LivingRoom",
       frame: "base64_jpeg_data",
       timestamp: 1234567890
   })
   ```

### Viewer Device

1. **Connect to Socket.IO server**
   ```kotlin
   socket.connect()
   ```

2. **Join camera stream**
   ```kotlin
   socket.emit("join_viewer", {
       camera_id: "LivingRoom"
   })
   ```

3. **Receive frames**
   ```kotlin
   socket.on("video_frame") { data ->
       val bitmap = decodeBase64ToBitmap(data.frame)
       displayFrame(bitmap)
   }
   ```

## 🚀 Deployment

### Update Render

The code is already pushed to GitHub. Render will auto-deploy the new Socket.IO server.

**Check deployment:**
1. Go to https://dashboard.render.com
2. Click "predator-hls-server"
3. Check logs for: "Predator Socket.IO Streaming Server"
4. Test: https://predator-hls-server.onrender.com/health

**Expected response:**
```json
{
  "status": "healthy",
  "streaming": {
    "active_cameras": 0,
    "camera_ids": [],
    "total_viewers": 0
  }
}
```

### Install Updated APK

```bash
adb install -r "Predator App/app/build/outputs/apk/debug/app-debug.apk"
```

Install on BOTH camera and viewer devices.

## 🧪 Testing

### 1. Camera Device

1. Open app → Login
2. Go to "Camera Mode"
3. Choose "Become a Camera"
4. Enter name: **"TestCamera"**
5. Start streaming
6. Should show: "Streaming Active"

**Check logs:**
```bash
adb logcat -s SocketIOStreamManager:*
```

**Expected:**
```
I/SocketIOStreamManager: ✅ Socket.IO connected!
I/SocketIOStreamManager: ✅ Camera ready to stream
I/SocketIOStreamManager: 📹 Sent 30 frames
I/SocketIOStreamManager: 📹 Sent 60 frames
```

### 2. Viewer Device

1. Open app → Login
2. Go to "Home" → Add Camera
3. Enter SAME name: **"TestCamera"**
4. Go to "Live View" → Select "TestCamera"
5. Should see live video!

**Check logs:**
```bash
adb logcat -s SocketIOViewerManager:* LiveViewScreen:*
```

**Expected:**
```
I/SocketIOViewerManager: ✅ Socket.IO connected!
I/SocketIOViewerManager: ✅ Joined camera: TestCamera
I/SocketIOViewerManager: 📺 Received 30 frames
I/SocketIOViewerManager: 📺 Received 60 frames
```

## 📊 Performance

### Frame Rate
- Camera: 15 FPS (configurable)
- Viewer: Matches camera FPS

### Latency
- Local network: < 500ms
- Internet: < 1 second
- Much better than HLS (2-4 seconds)

### Bandwidth
- 640x480 JPEG @ 80% quality
- ~20-30 KB per frame
- ~300-450 KB/s @ 15 FPS

### Scalability
- 1 camera → Multiple viewers ✅
- Server broadcasts to all viewers
- Render free tier: 1-2 concurrent cameras

## 🔧 Configuration

### Frame Rate (Camera)
Edit `SocketIOStreamManager.kt`:
```kotlin
private val targetFrameInterval = 66L // 15 FPS
// Change to:
private val targetFrameInterval = 33L // 30 FPS
private val targetFrameInterval = 100L // 10 FPS
```

### Frame Quality (Camera)
Edit `SocketIOStreamManager.kt`:
```kotlin
private const val JPEG_QUALITY = 80 // 0-100
private const val MAX_FRAME_WIDTH = 640
private const val MAX_FRAME_HEIGHT = 480
```

## 🐛 Troubleshooting

### "Connection failed"

**Check 1: Server is running**
```
https://predator-hls-server.onrender.com/health
```
Should return `{"status":"healthy"}`

**Check 2: Render deployment**
- Go to Render dashboard
- Check service is "Live" (green)
- Check logs for errors

**Check 3: Network**
- Both devices need internet
- Works on WiFi or mobile data

### "Camera not streaming"

**Check 1: Camera device logs**
```bash
adb logcat -s SocketIOStreamManager:*
```
Look for "Socket.IO connected" and "Camera ready"

**Check 2: Camera names match**
- Camera: "TestCamera"
- Viewer: "TestCamera"
- Must be EXACTLY the same

### "No frames received"

**Check 1: Camera is sending**
- Camera logs should show "Sent X frames"

**Check 2: Viewer is connected**
- Viewer logs should show "Joined camera"

**Check 3: Server logs**
- Go to Render dashboard → Logs
- Should show "Camera starting" and "Viewer joining"

## 🎯 Advantages of Socket.IO

### vs HLS
✅ Lower latency (< 1s vs 2-4s)
✅ Simpler code (no FFmpeg)
✅ Easier deployment (no system dependencies)
✅ Real-time (no buffering)

### vs WebRTC
✅ Simpler implementation
✅ Better for one-to-many (1 camera → N viewers)
✅ Works through firewalls
✅ No STUN/TURN servers needed

## 📈 Next Steps

### Current Features
- ✅ Real-time frame streaming
- ✅ Multiple viewers per camera
- ✅ Auto-reconnection
- ✅ Frame rate limiting
- ✅ Image compression

### Future Enhancements
- [ ] Audio streaming
- [ ] Recording to storage
- [ ] Motion detection
- [ ] AI threat detection
- [ ] Stream quality adaptation

## 🎉 Summary

Socket.IO streaming is now live!

**Benefits:**
- ✅ Simpler architecture
- ✅ Lower latency
- ✅ Easier to maintain
- ✅ No FFmpeg dependency
- ✅ Works from anywhere

**APK Location:**
```
Predator App/app/build/outputs/apk/debug/app-debug.apk
```

**Install and test now!** 🚀
