# Stream Viewer Fix

## Problem
Camera device was streaming successfully, but viewer device showed "Stream unavailable".

## Root Cause
- Camera device used a random UUID as session ID
- Viewer device tried to use camera database ID
- Session IDs didn't match, so viewer couldn't find the stream

## Solution
Both camera and viewer now use the **camera name** as the session ID (with spaces/special chars removed).

### How It Works

**Camera Device:**
```
Camera Name: "Living Room"
Session ID: "LivingRoom"
Stream URL: https://predator-hls-server.onrender.com/api/v1/stream/LivingRoom/playlist.m3u8
```

**Viewer Device:**
```
Camera Name: "Living Room" (from database)
Session ID: "LivingRoom" (computed from name)
Stream URL: https://predator-hls-server.onrender.com/api/v1/stream/LivingRoom/playlist.m3u8
```

Now both devices use the same URL! ✅

## Testing Steps

### 1. Install Updated APK

```bash
adb install -r "Predator App/app/build/outputs/apk/debug/app-debug.apk"
```

Install on BOTH camera and viewer devices.

### 2. On Camera Device

1. Open app → Login
2. Go to "Camera Mode"
3. Choose "Become a Camera"
4. Enter camera name: **"TestCamera"** (remember this exact name!)
5. Start streaming
6. Check logs:
   ```bash
   adb logcat -s CameraStreamingScreen:*
   ```
7. Look for: `Using consistent session ID: TestCamera`

### 3. On Viewer Device

1. Open app → Login
2. Go to "Home"
3. Add a camera with the SAME name: **"TestCamera"**
4. Go to "Live View" → Select "TestCamera"
5. Stream should start playing!
6. Check logs:
   ```bash
   adb logcat -s LiveViewScreen:*
   ```
7. Look for: `Session ID: TestCamera`

## Important Notes

### Camera Names Must Match EXACTLY

❌ **Won't Work:**
- Camera: "Living Room"
- Viewer: "living room" (different case)

✅ **Will Work:**
- Camera: "Living Room"
- Viewer: "Living Room" (exact match)

### Special Characters Are Removed

Both devices remove spaces and special characters:
- "Living Room" → "LivingRoom"
- "Front-Door" → "FrontDoor"
- "Camera #1" → "Camera1"

So these will match:
- Camera: "Living Room"
- Viewer: "Living Room"
- Session ID: "LivingRoom" (both)

### Multiple Cameras

Each camera needs a unique name:
- "Camera1" → Session ID: "Camera1"
- "Camera2" → Session ID: "Camera2"
- "LivingRoom" → Session ID: "LivingRoom"

## Debug Logs

### Camera Device Logs

```bash
adb logcat -s CameraStreamingScreen:* HLSStreamManager:*
```

**Expected Output:**
```
I/CameraStreamingScreen: Camera Name: TestCamera
I/CameraStreamingScreen: Using consistent session ID: TestCamera
I/HLSStreamManager: Server URL: https://predator-hls-server.onrender.com
I/HLSStreamManager: WebSocket URL: wss://predator-hls-server.onrender.com/api/v1/stream/TestCamera/upload
I/HLSStreamManager: ✅ WebSocket connected successfully!
I/HLSStreamManager: Stream ready: https://predator-hls-server.onrender.com/api/v1/stream/TestCamera/playlist.m3u8
```

### Viewer Device Logs

```bash
adb logcat -s LiveViewScreen:*
```

**Expected Output:**
```
D/LiveViewScreen: === LIVE VIEW DEBUG ===
D/LiveViewScreen: Server URL: https://predator-hls-server.onrender.com
D/LiveViewScreen: Camera Name: TestCamera
D/LiveViewScreen: Session ID: TestCamera
D/LiveViewScreen: Stream URL: https://predator-hls-server.onrender.com/api/v1/stream/TestCamera/playlist.m3u8
```

## Troubleshooting

### Still Shows "Stream unavailable"

**Check 1: Camera Names Match**
- Camera device: Check what name you entered
- Viewer device: Check camera name in database
- Must be EXACTLY the same

**Check 2: Camera Is Actually Streaming**
- Camera device should show "Streaming Active"
- Check camera device logs for "WebSocket connected"

**Check 3: Session IDs Match**
- Camera logs: Look for "Using consistent session ID: XXX"
- Viewer logs: Look for "Session ID: XXX"
- Should be identical

**Check 4: Server Is Running**
- Test: https://predator-hls-server.onrender.com/health
- Should return: `{"status":"healthy"}`

### Stream Starts Then Stops

**Render Free Tier:**
- Spins down after 15 min of inactivity
- First request takes 30-60 seconds to wake up
- Solution: Wait 1 minute and retry

### Multiple Viewers

All viewers can watch the same stream:
- Camera: "LivingRoom" (streaming)
- Viewer 1: "LivingRoom" (watching)
- Viewer 2: "LivingRoom" (watching)
- Viewer 3: "LivingRoom" (watching)

All use session ID "LivingRoom" ✅

## Summary

**Before Fix:**
- Camera: Random UUID (e.g., "a1b2c3d4-...")
- Viewer: Database ID (e.g., "1", "2", "3")
- Result: ❌ Didn't match

**After Fix:**
- Camera: Camera name (e.g., "LivingRoom")
- Viewer: Camera name (e.g., "LivingRoom")
- Result: ✅ Match!

---

**Status:** ✅ FIXED

**APK:** Rebuilt and ready to test

**Next:** Install and test with matching camera names!
