# Socket.IO Connection Fix

## Issue
Error: `io.socket.engineio.client.EngineIOException: xhr poll error`

## Root Cause
Socket.IO client couldn't connect to server because:
1. Server wasn't running the Socket.IO ASGI app correctly
2. Client timeout was too short
3. Transport configuration wasn't optimal

## Solution Applied

### Backend Changes
**Updated `render.yaml`:**
```yaml
startCommand: python main_socketio.py
# Instead of: uvicorn main_socketio:socket_app --host 0.0.0.0 --port $PORT
```

This ensures the Socket.IO server runs with proper configuration.

### Android Changes
**Updated Socket.IO client options:**
```kotlin
val opts = IO.Options().apply {
    reconnection = true
    reconnectionAttempts = 5
    reconnectionDelay = 1000
    timeout = 20000  // Increased from 10s to 20s
    transports = arrayOf("websocket", "polling")  // Try WebSocket first
    forceNew = true  // Force new connection
}
```

## Deployment Status

### Render Auto-Deployment
Code has been pushed to GitHub. Render will automatically:
1. Detect the changes
2. Rebuild the server
3. Redeploy with new configuration

**Check deployment progress:**
1. Go to https://dashboard.render.com
2. Click "predator-hls-server"
3. Watch the "Events" tab for deployment status

**Expected timeline:**
- Build: 1-2 minutes
- Deploy: 30 seconds
- Total: ~2-3 minutes

### Verify Deployment

**1. Check health endpoint:**
```
https://predator-hls-server.onrender.com/health
```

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

**2. Check server logs:**
- Go to Render dashboard → Logs
- Look for: "🚀 Starting Predator Socket.IO Streaming Server..."
- Should see: "✅ Server started successfully!"

## Testing After Deployment

### 1. Install Updated APK

```bash
adb install -r "Predator App/app/build/outputs/apk/debug/app-debug.apk"
```

Install on BOTH camera and viewer devices.

### 2. Wait for Render Deployment

**Before testing, ensure:**
- ✅ Render shows "Live" status (green)
- ✅ Health endpoint returns 200 OK
- ✅ Server logs show "Server started successfully"

**If Render is still deploying:**
- Wait 2-3 minutes
- Refresh Render dashboard
- Check "Events" tab for completion

### 3. Test Camera Device

1. Open app → Login
2. Go to "Camera Mode"
3. Choose "Become a Camera"
4. Enter name: **"TestCamera"**
5. Start streaming

**Check logs:**
```bash
adb logcat -s SocketIOStreamManager:* | grep -E "connected|error|ready"
```

**Expected:**
```
I/SocketIOStreamManager: ✅ Socket.IO connected!
I/SocketIOStreamManager: ✅ Camera ready to stream
```

**If still getting error:**
- Wait 1-2 more minutes (Render might still be deploying)
- Click "Retry" button
- Check Render deployment status

### 4. Test Viewer Device

1. Open app → Login
2. Go to "Home" → Add Camera
3. Enter SAME name: **"TestCamera"**
4. Go to "Live View" → Select "TestCamera"

**Check logs:**
```bash
adb logcat -s SocketIOViewerManager:* | grep -E "connected|joined|frame"
```

**Expected:**
```
I/SocketIOViewerManager: ✅ Socket.IO connected!
I/SocketIOViewerManager: ✅ Joined camera: TestCamera
I/SocketIOViewerManager: 📺 Received 30 frames
```

## Troubleshooting

### Still Getting "xhr poll error"

**1. Check Render Deployment**
```
https://dashboard.render.com
```
- Service should be "Live" (green)
- Check "Events" tab - deployment should be complete
- Check "Logs" tab - should show server started

**2. Test Health Endpoint**
```
https://predator-hls-server.onrender.com/health
```
- Should return JSON response
- If 404 or error, deployment isn't complete

**3. Check Server Logs**
In Render dashboard → Logs, look for:
```
🚀 Starting Predator Socket.IO Streaming Server...
🌐 Server URL: http://0.0.0.0:XXXXX
✅ Server started successfully!
```

**4. Wait for Cold Start**
Render free tier spins down after 15 min:
- First request takes 30-60 seconds
- Click "Retry" after 1 minute
- Subsequent requests are instant

### "Connection timeout"

**Increase timeout further:**
Edit both `SocketIOStreamManager.kt` and `SocketIOViewerManager.kt`:
```kotlin
timeout = 30000  // 30 seconds
```

Then rebuild APK.

### "Connection refused"

**Check network:**
- Both devices need internet
- Works on WiFi or mobile data
- Check firewall isn't blocking

**Check server URL:**
Edit `local.properties`:
```properties
streaming.server.url=https://predator-hls-server.onrender.com
```
- Must use `https://` (not `http://`)
- No trailing slash
- Correct domain

## Expected Timeline

**From now:**
- 0-2 min: Render building
- 2-3 min: Render deploying
- 3+ min: Ready to test

**Total wait time: ~3-5 minutes**

## Success Indicators

### Render Dashboard
- ✅ Status: "Live" (green circle)
- ✅ Last deploy: "Just now" or recent
- ✅ Logs: "Server started successfully"

### Health Endpoint
- ✅ Returns 200 OK
- ✅ JSON response with "healthy" status

### Android App
- ✅ Camera: "Streaming Active"
- ✅ Viewer: Shows live video
- ✅ Logs: "Socket.IO connected"

## Quick Test Command

**Test from command line:**
```bash
curl https://predator-hls-server.onrender.com/health
```

**Expected:**
```json
{"status":"healthy","streaming":{"active_cameras":0,"camera_ids":[],"total_viewers":0}}
```

---

**Status:** ✅ Fix deployed, waiting for Render

**Next:** Wait 3-5 minutes, then test!
