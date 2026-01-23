# Predator AI Detection Server

FastAPI server for YOLO-based threat detection in security camera feeds.

## Features

- Real-time object detection using YOLOv8
- Person counting
- Threat level assessment (low/medium/high)
- Weapon detection (knife, gun)
- RESTful API for mobile app integration

## Setup

### Local Development

1. Install dependencies:
```bash
pip install -r requirements.txt
```

2. Set environment variables (optional):
```bash
export YOLO_MODEL_PATH=yolov8n.pt  # Default model
export PORT=8000                    # Default port
```

3. Run the server:
```bash
python main.py
```

Or with uvicorn:
```bash
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

### Deploy to Render

1. Create a new Web Service on Render
2. Connect your GitHub repository
3. Set the following:
   - **Root Directory**: `Predator Backend/ai-server`
   - **Build Command**: `pip install -r requirements.txt`
   - **Start Command**: `uvicorn main:app --host 0.0.0.0 --port $PORT`
4. Deploy!

## API Endpoints

### GET /
Health check endpoint
```json
{
  "status": "online",
  "service": "Predator AI Detection Server",
  "model": "yolov8n.pt",
  "timestamp": "2024-01-23T10:30:00"
}
```

### GET /health
Detailed health check
```json
{
  "status": "healthy",
  "model_loaded": true,
  "timestamp": "2024-01-23T10:30:00"
}
```

### POST /detect
Detect objects in uploaded image

**Request:**
- Content-Type: multipart/form-data
- Body: image file

**Response:**
```json
{
  "success": true,
  "detections": [
    {
      "class": "person",
      "confidence": 0.95,
      "bbox": {
        "x1": 100,
        "y1": 150,
        "x2": 300,
        "y2": 450
      }
    }
  ],
  "person_count": 1,
  "threat_level": "low",
  "timestamp": "2024-01-23T10:30:00"
}
```

### POST /analyze-frame
Simplified endpoint for mobile app

**Request:**
- Content-Type: multipart/form-data
- Body: image file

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

## Threat Levels

- **Low**: Normal activity, no threats
- **Medium**: Multiple people detected (>3)
- **High**: Weapons detected (knife, gun)

## YOLO Models

The server uses YOLOv8 by default. You can use different models:

- `yolov8n.pt` - Nano (fastest, least accurate)
- `yolov8s.pt` - Small
- `yolov8m.pt` - Medium
- `yolov8l.pt` - Large
- `yolov8x.pt` - Extra Large (slowest, most accurate)

Set the model via environment variable:
```bash
export YOLO_MODEL_PATH=yolov8m.pt
```

## Integration with Android App

The Android app sends camera frames to the `/analyze-frame` endpoint for real-time threat detection. The server responds with threat level and alert messages.

Example usage in Android:
```kotlin
val client = OkHttpClient()
val requestBody = MultipartBody.Builder()
    .setType(MultipartBody.FORM)
    .addFormDataPart("file", "frame.jpg",
        bitmap.toRequestBody())
    .build()

val request = Request.Builder()
    .url("https://your-server.onrender.com/analyze-frame")
    .post(requestBody)
    .build()

val response = client.newCall(request).execute()
```

## License

MIT
