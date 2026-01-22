# Predator AI Server

Production-grade FastAPI server for AI-powered security monitoring with YOLO object detection, pose estimation, and suspicious activity analysis.

## Features

- ✅ **YOLOv8 Object Detection** - Real-time person, vehicle, and object detection
- ✅ **Pose Estimation** - Human pose analysis using MediaPipe
- ✅ **Suspicious Activity Detection** - AI-powered threat analysis
- ✅ **Intrusion Detection** - Unauthorized access detection
- ✅ **Loitering Detection** - Prolonged presence monitoring
- ✅ **Crowd Detection** - Multiple person tracking
- ✅ **Alert Generation** - Automatic alert creation with evidence
- ✅ **Supabase Integration** - Direct database and storage access
- ✅ **Real-time Processing** - Stream and frame processing
- ✅ **Production Ready** - Logging, monitoring, error handling

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│                  FastAPI AI Server                      │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │ YOLO Detector│  │Pose Estimator│  │Face Recognizer│ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
│                                                         │
│  ┌──────────────────────────────────────────────────┐ │
│  │         Video Processor Service                  │ │
│  │  • Frame processing                              │ │
│  │  • Stream processing                             │ │
│  │  • Activity analysis                             │ │
│  └──────────────────────────────────────────────────┘ │
│                                                         │
│  ┌──────────────────────────────────────────────────┐ │
│  │         Alert Generator Service                  │ │
│  │  • Threat scoring                                │ │
│  │  • Alert creation                                │ │
│  │  • Evidence upload                               │ │
│  └──────────────────────────────────────────────────┘ │
│                                                         │
│  ┌──────────────────────────────────────────────────┐ │
│  │         Supabase Client                          │ │
│  │  • Database operations                           │ │
│  │  • Storage uploads                               │ │
│  │  • Real-time updates                             │ │
│  └──────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
                        ↓ HTTPS
┌─────────────────────────────────────────────────────────┐
│                    Supabase Backend                     │
│  • PostgreSQL Database                                  │
│  • Storage Buckets                                      │
│  • Real-time Subscriptions                              │
└─────────────────────────────────────────────────────────┘
```

## Quick Start

### 1. Install Dependencies

```bash
cd "Predator Backend/ai-server"
pip install -r requirements.txt
```

### 2. Configure Environment

```bash
cp .env.example .env
# Edit .env with your Supabase credentials
```

### 3. Run Server

```bash
# Development
python main.py

# Production with Uvicorn
uvicorn main:app --host 0.0.0.0 --port 8000 --workers 4
```

### 4. Test API

```bash
curl http://localhost:8000/health
```

## API Endpoints

### Health Check

```http
GET /health
```

Response:
```json
{
  "status": "healthy",
  "models": {
    "yolo": true,
    "pose": true
  }
}
```

### Process Frame

```http
POST /api/v1/process-frame
Headers:
  X-API-Key: your-api-key
  Content-Type: multipart/form-data
Body:
  camera_id: uuid
  user_id: uuid
  file: image.jpg
```

Response:
```json
{
  "detections": [
    {
      "class": "person",
      "confidence": 0.95,
      "bbox": {"x1": 100, "y1": 200, "x2": 300, "y2": 500}
    }
  ],
  "threat_score": 75,
  "should_alert": true,
  "event_id": "uuid"
}
```

### Process Stream

```http
POST /api/v1/process-stream
Headers:
  X-API-Key: your-api-key
Body:
  {
    "camera_id": "uuid",
    "user_id": "uuid",
    "stream_url": "rtsp://camera-ip/stream",
    "duration_seconds": 10
  }
```

### Analyze Activity

```http
POST /api/v1/analyze-activity
Headers:
  X-API-Key: your-api-key
  Content-Type: multipart/form-data
Body:
  camera_id: uuid
  user_id: uuid
  file: image.jpg
```

## Configuration

### Environment Variables

See `.env.example` for all configuration options.

Key settings:
- `SUPABASE_URL` - Your Supabase project URL
- `SUPABASE_KEY` - Supabase anon key
- `SUPABASE_SERVICE_KEY` - Service role key (for admin operations)
- `YOLO_MODEL` - YOLO model size (yolov8n, yolov8s, yolov8m, yolov8l, yolov8x)
- `API_KEY` - Secret key for API authentication

### YOLO Models

| Model | Size | Speed | Accuracy |
|-------|------|-------|----------|
| yolov8n | 6MB | Fastest | Good |
| yolov8s | 22MB | Fast | Better |
| yolov8m | 52MB | Medium | Great |
| yolov8l | 87MB | Slow | Excellent |
| yolov8x | 131MB | Slowest | Best |

**Recommendation**: 
- Development: `yolov8n` (fastest)
- Production: `yolov8m` (balanced)
- High accuracy: `yolov8l` or `yolov8x`

## Deployment

### Docker

```bash
docker build -t predator-ai-server .
docker run -p 8000:8000 --env-file .env predator-ai-server
```

### Railway.app

1. Connect GitHub repository
2. Add environment variables
3. Deploy automatically

### AWS EC2 with GPU

```bash
# Launch EC2 instance with GPU (p3.2xlarge recommended)
# Install CUDA and dependencies
# Clone repository
# Install requirements
# Run with systemd service
```

### Google Cloud Run

```bash
gcloud run deploy predator-ai-server \
  --source . \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated
```

## Performance

### Benchmarks (on CPU)

| Model | FPS | Latency | Memory |
|-------|-----|---------|--------|
| yolov8n | 45 | 22ms | 500MB |
| yolov8s | 30 | 33ms | 800MB |
| yolov8m | 20 | 50ms | 1.2GB |
| yolov8l | 12 | 83ms | 1.8GB |

### Benchmarks (on GPU - NVIDIA T4)

| Model | FPS | Latency | Memory |
|-------|-----|---------|--------|
| yolov8n | 200+ | 5ms | 1GB |
| yolov8s | 150+ | 7ms | 1.5GB |
| yolov8m | 100+ | 10ms | 2GB |
| yolov8l | 70+ | 14ms | 3GB |

## Monitoring

### Prometheus Metrics

Available at `http://localhost:9090/metrics`

Metrics:
- `predator_frames_processed_total` - Total frames processed
- `predator_alerts_generated_total` - Total alerts generated
- `predator_processing_duration_seconds` - Processing time histogram
- `predator_model_inference_duration_seconds` - Model inference time

### Logging

Structured JSON logging to stdout:

```json
{
  "timestamp": "2024-01-22T10:30:00Z",
  "level": "INFO",
  "message": "Frame processed",
  "camera_id": "uuid",
  "detections": 3,
  "processing_time_ms": 45
}
```

### Sentry Integration

Add `SENTRY_DSN` to `.env` for error tracking.

## Security

### API Key Authentication

All endpoints require `X-API-Key` header:

```bash
curl -H "X-API-Key: your-secret-key" http://localhost:8000/api/v1/process-frame
```

### Rate Limiting

Default: 60 requests per minute per IP

Configure with `RATE_LIMIT_PER_MINUTE` environment variable.

### CORS

Configure allowed origins in `ALLOWED_ORIGINS` environment variable.

## Development

### Run Tests

```bash
pytest tests/
```

### Code Formatting

```bash
black .
flake8 .
mypy .
```

### Hot Reload

```bash
uvicorn main:app --reload
```

## Troubleshooting

### YOLO Model Not Loading

```bash
# Download model manually
wget https://github.com/ultralytics/assets/releases/download/v0.0.0/yolov8n.pt
```

### CUDA Out of Memory

- Use smaller model (yolov8n or yolov8s)
- Reduce batch size
- Process frames at lower resolution

### Slow Processing

- Use GPU instead of CPU
- Use smaller YOLO model
- Reduce frame rate
- Disable pose estimation

### Connection to Supabase Failed

- Check `SUPABASE_URL` and `SUPABASE_KEY`
- Verify network connectivity
- Check Supabase project status

## Production Checklist

- [ ] Use production YOLO model (yolov8m or larger)
- [ ] Enable GPU acceleration
- [ ] Set up monitoring (Prometheus + Grafana)
- [ ] Configure error tracking (Sentry)
- [ ] Set up logging aggregation
- [ ] Enable rate limiting
- [ ] Use strong API key
- [ ] Configure CORS properly
- [ ] Set up load balancing
- [ ] Enable auto-scaling
- [ ] Set up health checks
- [ ] Configure alerts for errors
- [ ] Set up backup processing servers
- [ ] Test failover scenarios

## Support

- Documentation: See `/docs` endpoint
- Issues: GitHub Issues
- Email: support@predator-security.com

## License

MIT License - See LICENSE file
