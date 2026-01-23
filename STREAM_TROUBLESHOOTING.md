# Stream Troubleshooting Guide

## Current Status

**Server:** ✅ Running (https://predator-hls-server.onrender.com)
**Active Streams:** 1 (Camera90E694)
**Issue:** Viewer can't play the stream

## Root Cause Analysis

The server shows the stream is active (WebSocket connected, frames being received), but the playlist file isn't accessible. This could be because:

1. **FFmpeg hasn't created the playlist yet** - Needs ~30 frames before creating HLS files
2. **Playlist file path issue** - File might be in wrong location
3. **Render deployment issue** - Server might need restart after code changes

## Immediate Solutions

### Solution 1: Wait for Playlist Creation

FFmpeg needs time to create the playlist:
- Receives frames from camera
- Buffers ~2 seconds of video
- Creates first segment
- Generates playlist.m3u8

**Action:** Wait 10-15 seconds after camera starts streaming, then try viewer again.

### Solution 2: Restart Camera Stream

1. On camera device: Stop streaming
2. Wait 5 seconds
3. Start streaming again
4. Wait 15 seconds for playlist to be created
5. Try viewer

### Solution 3: Check Server Logs

Render is auto-deploying the latest code. Check logs:
1. Go to https://dashboard.render.com
2. Click "predator-hls-server"
3. Click "Logs" tab
4. Look for:
   - "✅ Playlist file created"
   - "⚠️ Playlist not created yet"
   - Any FFmpeg errors

## Testing Steps

### Step 1: Verify Server is Updated

Wait 2-3 minutes for Render to deploy latest code, then test:

```bash
curl "https://predator-hls-server.onrender.com/health"
```

Should return: `{"status":"healthy"}`

### Step 2: Check Active Streams

```bash
curl "https://predator-hls-server.onrender.com/api/v1/stats"
```

Should show active streams and camera IDs.

### Step 3: Start Fresh Stream

**On Camera Device:**
1. Stop any existing stream
2. Close and reopen app
3. Go to Camera Mode
4. Start streaming
5. Wait 15 seconds
6. Check logs:
   ```bash
   adb logcat -s HLSStreamManager:* | grep "Stream ready"
   ```

### Step 4: Test Playlist URL

After camera has been streaming for 15+ seconds:

```bash
curl "https://predator-hls-server.onrender.com/api/v1/stream/Camera90E694/playlist.m3u8"
```

**Expected responses:**
- `503`: Stream starting, playlist not ready yet (wait longer)
- `404`: Stream not found (camera not streaming)
- `200`: Success! Playlist is ready

### Step 5: Try Viewer

**On Viewer Device:**
1. Open app
2. Go to Live View
3. Select camera
4. Should start playing within 5-10 seconds

## Debug Information

### Camera Device Logs

```bash
adb logcat -s CameraStreamingScreen:* HLSStreamManager:*
```

**Look for:**
- "Using consistent session ID: XXX"
- "✅ WebSocket connected successfully!"
- "Stream ready: https://..."
- "📹 Sent XX frames"

### Viewer Device Logs

```bash
adb logcat -s LiveViewScreen:*
```

**Look for:**
- "Session ID: XXX"
- "Stream URL: https://..."
- "✅ Stream playing successfully!"
- Error messages with specific error codes

### Server Logs (Render Dashboard)

**Look for:**
- "=== NEW WEBSOCKET CONNECTION ==="
- "✅ FFmpeg process started"
- "📸 First frame received"
- "📹 Camera XXX: 30 frames received"
- "✅ Playlist file created"

## Common Issues & Fixes

### Issue 1: "Stream not found"

**Cause:** Camera not streaming or wrong session ID

**Fix:**
1. Verify camera is actually streaming (check camera device)
2. Verify camera names match exactly
3. Check session IDs in logs match

### Issue 2: "Stream starting, playlist not ready"

**Cause:** FFmpeg hasn't created playlist yet

**Fix:**
1. Wait 10-15 seconds
2. Retry viewer
3. If still failing after 30 seconds, restart camera stream

### Issue 3: "Network error"

**Cause:** Connection issue or server down

**Fix:**
1. Check internet connection
2. Test health endpoint
3. Check Render service status

### Issue 4: Viewer shows loading forever

**Cause:** ExoPlayer waiting for data

**Fix:**
1. Check if playlist URL returns 200 OK
2. Restart viewer app
3. Clear app data and try again

## Advanced Debugging

### Check FFmpeg Process

In Render logs, look for FFmpeg command:
```
ffmpeg -f image2pipe -framerate 15 -i - -c:v libx264 ...
```

If FFmpeg crashes, you'll see error messages.

### Check Playlist File

The playlist should be at:
```
/tmp/predator_hls/Camera90E694/playlist.m3u8
```

Server logs will show if file exists.

### Check Segments

HLS creates video segments:
```
/tmp/predator_hls/Camera90E694/segment_000.ts
/tmp/predator_hls/Camera90E694/segment_001.ts
...
```

If segments aren't being created, FFmpeg has an issue.

## Quick Fix Checklist

- [ ] Server is running (test /health endpoint)
- [ ] Camera is streaming (check camera device shows "Streaming Active")
- [ ] Camera names match exactly on both devices
- [ ] Waited 15+ seconds after starting camera
- [ ] Tested playlist URL returns 200 OK
- [ ] Viewer app is using latest APK
- [ ] Both devices have internet connection
- [ ] Render service shows "Live" status

## If Nothing Works

### Nuclear Option: Full Reset

1. **Stop everything:**
   - Close camera app
   - Close viewer app
   - Wait 30 seconds

2. **Restart server:**
   - Go to Render dashboard
   - Click "Manual Deploy" → "Clear build cache & deploy"
   - Wait 3-4 minutes

3. **Fresh start:**
   - Install latest APK on both devices
   - Camera: Start streaming with simple name like "Test"
   - Wait 20 seconds
   - Viewer: Add camera with same name "Test"
   - Try Live View

## Expected Timeline

```
T+0s:  Camera starts streaming
T+1s:  WebSocket connected
T+2s:  First frame received
T+3s:  FFmpeg starts processing
T+5s:  First segment created
T+7s:  Playlist file created ✅
T+10s: Viewer can start playing
```

If playlist isn't created by T+30s, something is wrong.

## Contact Points

- **Server Health:** https://predator-hls-server.onrender.com/health
- **Server Stats:** https://predator-hls-server.onrender.com/api/v1/stats
- **Render Dashboard:** https://dashboard.render.com
- **GitHub Repo:** https://github.com/omprakashnahak9/Predator

---

**Status:** Investigating playlist creation delay

**Next:** Wait for Render to deploy latest code, then test again
