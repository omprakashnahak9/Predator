# 📡 API Documentation

Complete API reference for the Predator AI Server.

## Base URL

```
Local: http://localhost:8000
Production: https://your-server.onrender.com
```

## Endpoints

### 1. Health Check

**GET** `/`

Check if server is online.

**Response:**
```json
{
  "status": "online",
  "service": "Predator Shoplifting Detection Server",
  "model": "RT-DETR-X",
  "version": "2.0.0",
  "custom_trained": false,
  "timestamp": "2024-01-24T10:30:00"
}
```

---

### 2. Detailed Health

**GET** `/health`

Get detailed server health status.

**Response:**
```json
{
  "status": "healthy",
  "model_loaded": true,
  "model_type": "RT-DETR-X",
  "device": "cuda",
  "custom_model": false,
  "detection_classes": ["person", "backpack", "handbag", ...],
  "timestamp": "2024-01-24T10:30:00"
}
```

---

### 3. Full Detection

**POST** `/detect`

Perform full object detection with bounding boxes.

**Request:**
- Method: POST
- Content-Type: multipart/form-data
- Body: `file` (image file)

**Example:**
```bash
curl -X POST http://localhost:8000/detect \
  -F "file=@image.jpg"
```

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
        "y2": 500
      }
    },
    {
      "class": "backpack",
      "confidence": 0.87,
      "bbox": {
        "x1": 200,
        "y1": 250,
        "x2": 280,
        "y2": 350
      }
    }
  ],
  "person_count": 1,
  "suspicious_items": [
    {
      "item": "backpack",
      "confidence": 0.87,
      "location": {"x1": 200, "y1": 250, "x2": 280, "y2": 350}
    }
  ],
  "threat_level": "medium",
  "behavior_flags": ["Large bag detected: backpack"],
  "timestamp": "2024-01-24T10:30:00"
}
```

---

### 4. Simplified Detection (Mobile)

**POST** `/analyze-frame`

Simplified detection endpoint optimized for mobile apps.

**Request:**
- Method: POST
- Content-Type: multipart/form-data
- Body: `file` (image file)

**Example:**
```bash
curl -X POST http://localhost:8000/analyze-frame \
  -F "file=@frame.jpg"
```

**Response:**
```json
{
  "threat_detected": true,
  "threat_level": "medium",
  "person_count": 1,
  "suspicious_items_count": 1,
  "alert_message": "⚠️ MEDIUM: 1 suspicious item(s) detected",
  "behavior_flags": ["Large bag detected: backpack"],
  "timestamp": "2024-01-24T10:30:00"
}
```

---

## Threat Levels

| Level | Description | Criteria |
|-------|-------------|----------|
| `low` | Normal activity | 1 person, 0-1 items |
| `medium` | Suspicious activity | 2+ items OR 3+ people |
| `high` | High risk | 3+ suspicious items |
| `critical` | Immediate threat | Concealing/suspicious behavior detected |

---

## Detection Classes

### Standard Classes (Pretrained)
- person
- backpack
- handbag
- suitcase
- bottle
- cell phone
- laptop
- book

### Custom Classes (After Training)
- suspicious_behavior
- concealing
- loitering
- running
- fighting

---

## Error Responses

### 400 Bad Request
```json
{
  "detail": "Invalid image format"
}
```

### 503 Service Unavailable
```json
{
  "detail": "Model not loaded"
}
```

### 500 Internal Server Error
```json
{
  "detail": "Detection error: <error message>"
}
```

---

## Rate Limiting

- Development: 100 requests/minute
- Production: 60 requests/minute

---

## Integration Examples

### Python
```python
import requests

url = "http://localhost:8000/analyze-frame"
files = {"file": open("image.jpg", "rb")}

response = requests.post(url, files=files)
result = response.json()

if result["threat_detected"]:
    print(f"Alert: {result['alert_message']}")
```

### JavaScript
```javascript
const formData = new FormData();
formData.append('file', imageFile);

fetch('http://localhost:8000/analyze-frame', {
  method: 'POST',
  body: formData
})
.then(response => response.json())
.then(data => {
  if (data.threat_detected) {
    console.log('Alert:', data.alert_message);
  }
});
```

### Kotlin (Android)
```kotlin
val client = OkHttpClient()
val requestBody = MultipartBody.Builder()
    .setType(MultipartBody.FORM)
    .addFormDataPart("file", "frame.jpg",
        bitmap.toRequestBody("image/jpeg".toMediaType()))
    .build()

val request = Request.Builder()
    .url("http://your-server.com/analyze-frame")
    .post(requestBody)
    .build()

val response = client.newCall(request).execute()
val result = response.body?.string()
```

---

## Performance

- **Inference Time**: 50-100ms per frame (GPU)
- **Max Image Size**: 10MB
- **Supported Formats**: JPG, PNG, BMP
- **Recommended Size**: 640x640 pixels

---

## Support

For issues or questions:
- Check [README.md](../README.md)
- Review [Troubleshooting Guide](TROUBLESHOOTING.md)
- Open GitHub issue
