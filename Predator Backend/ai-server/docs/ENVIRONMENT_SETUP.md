# ⚙️ Environment Configuration Guide

Complete guide for configuring the `.env` file.

## 📍 Location

```
Predator Backend/ai-server/.env
```

## 🚀 Quick Setup

### 1. Copy Template

```bash
cd "Predator Backend/ai-server"
copy .env.example .env
```

### 2. Edit Configuration

Open `.env` and update the values according to your setup.

---

## 📝 Configuration Options

### Server Configuration

```env
HOST=0.0.0.0              # Server host (0.0.0.0 = all interfaces)
PORT=8000                 # Server port
WORKERS=1                 # Number of worker processes
RELOAD=true               # Auto-reload on code changes (dev only)
```

**Recommendations:**
- Development: `WORKERS=1`, `RELOAD=true`
- Production: `WORKERS=4`, `RELOAD=false`

---

### Model Configuration

```env
MODEL_PATH=rtdetr-x.pt                    # Pretrained model
CUSTOM_MODEL_PATH=shoplifting_model.pt    # Custom trained model
USE_GPU=true                              # Use GPU if available
DEVICE=cuda                               # cuda or cpu
CONFIDENCE_THRESHOLD=0.45                 # Detection confidence (0.0-1.0)
```

**Model Options:**
- `rtdetr-x.pt` - Most accurate (130 MB)
- `rtdetr-l.pt` - Large (87 MB)
- `rtdetr-m.pt` - Medium (52 MB)
- `rtdetr-s.pt` - Small (22 MB)

**Device Options:**
- `cuda` - NVIDIA GPU (requires CUDA)
- `cpu` - CPU only (slower)

**Confidence Threshold:**
- `0.3` - More detections, more false positives
- `0.45` - Balanced (recommended)
- `0.6` - Fewer detections, fewer false positives

---

### Supabase Configuration (Optional)

```env
SUPABASE_URL=https://xxxxx.supabase.co
SUPABASE_KEY=eyJhbGc...
```

**How to get:**
1. Go to https://app.supabase.com
2. Select your project
3. Go to Settings → API
4. Copy "Project URL" and "anon/public key"

**Note:** Only needed if you want to store detections in Supabase database.

---

### Logging Configuration

```env
LOG_LEVEL=INFO                        # DEBUG, INFO, WARNING, ERROR, CRITICAL
LOG_FILE=logs/server/server.log       # Log file path
ENABLE_FILE_LOGGING=true              # Save logs to file
```

**Log Levels:**
- `DEBUG` - Detailed information (development)
- `INFO` - General information (recommended)
- `WARNING` - Warning messages only
- `ERROR` - Error messages only
- `CRITICAL` - Critical errors only

---

### API Configuration

```env
CORS_ORIGINS=*                        # Allowed origins (* = all)
MAX_UPLOAD_SIZE_MB=10                 # Max image upload size
RATE_LIMIT=100                        # Requests per minute
```

**CORS Origins:**
- Development: `*` (allow all)
- Production: `https://yourdomain.com,https://app.yourdomain.com`

**Rate Limiting:**
- Development: `100` requests/minute
- Production: `60` requests/minute

---

### Performance Configuration

```env
BATCH_SIZE=1                          # Batch size for inference
IMAGE_SIZE=640                        # Image size for detection
ENABLE_CACHE=false                    # Enable result caching
```

**Batch Size:**
- `1` - Process one image at a time (recommended)
- `4+` - Process multiple images (requires more memory)

**Image Size:**
- `416` - Faster, less accurate
- `640` - Balanced (recommended)
- `1280` - Slower, more accurate

---

### Environment Mode

```env
ENVIRONMENT=development               # development or production
DEBUG=true                            # Enable debug mode
```

**Development:**
```env
ENVIRONMENT=development
DEBUG=true
RELOAD=true
LOG_LEVEL=DEBUG
```

**Production:**
```env
ENVIRONMENT=production
DEBUG=false
RELOAD=false
LOG_LEVEL=INFO
```

---

## 🔒 Security Best Practices

### 1. Never Commit .env to Git

The `.env` file is already in `.gitignore`. Never remove it!

### 2. Use Strong Keys

For production, use strong, unique keys:
```bash
# Generate random key (Linux/Mac)
openssl rand -hex 32

# Generate random key (Windows PowerShell)
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))
```

### 3. Separate Dev/Prod Configs

Use different `.env` files:
- `.env` - Development
- `.env.production` - Production
- `.env.local` - Local overrides

### 4. Restrict File Permissions

```bash
# Linux/Mac
chmod 600 .env

# Windows
icacls .env /inheritance:r /grant:r "%USERNAME%:F"
```

---

## 🧪 Testing Configuration

### Test if .env is loaded:

```python
import os
from dotenv import load_dotenv

load_dotenv()

print(f"PORT: {os.getenv('PORT')}")
print(f"MODEL_PATH: {os.getenv('MODEL_PATH')}")
print(f"USE_GPU: {os.getenv('USE_GPU')}")
```

### Test server with config:

```bash
python main.py
```

Check output for:
```
INFO:     Loading model: rtdetr-x.pt
INFO:     Using device: cuda
INFO:     Uvicorn running on http://0.0.0.0:8000
```

---

## 🔧 Common Configurations

### Local Development (CPU)

```env
HOST=0.0.0.0
PORT=8000
USE_GPU=false
DEVICE=cpu
ENVIRONMENT=development
DEBUG=true
RELOAD=true
LOG_LEVEL=DEBUG
```

### Local Development (GPU)

```env
HOST=0.0.0.0
PORT=8000
USE_GPU=true
DEVICE=cuda
ENVIRONMENT=development
DEBUG=true
RELOAD=true
LOG_LEVEL=DEBUG
```

### Production (Cloud)

```env
HOST=0.0.0.0
PORT=8000
USE_GPU=false
DEVICE=cpu
ENVIRONMENT=production
DEBUG=false
RELOAD=false
LOG_LEVEL=INFO
CORS_ORIGINS=https://yourdomain.com
RATE_LIMIT=60
```

### Production (GPU Server)

```env
HOST=0.0.0.0
PORT=8000
USE_GPU=true
DEVICE=cuda
WORKERS=4
ENVIRONMENT=production
DEBUG=false
RELOAD=false
LOG_LEVEL=INFO
CORS_ORIGINS=https://yourdomain.com
RATE_LIMIT=60
```

---

## 🐛 Troubleshooting

### Issue: Environment variables not loading

**Solution:**
```python
# Add to main.py
from dotenv import load_dotenv
load_dotenv()  # Load .env file
```

### Issue: GPU not detected

**Solution:**
1. Check CUDA installation: `nvidia-smi`
2. Install PyTorch with CUDA: `pip install torch torchvision --index-url https://download.pytorch.org/whl/cu118`
3. Set `USE_GPU=true` and `DEVICE=cuda`

### Issue: Port already in use

**Solution:**
Change port in `.env`:
```env
PORT=8080
```

### Issue: Model not found

**Solution:**
Model will auto-download on first run. If it fails:
```bash
# Download manually
python -c "from ultralytics import RTDETR; RTDETR('rtdetr-x.pt')"
```

---

## 📚 Additional Resources

- [FastAPI Settings](https://fastapi.tiangolo.com/advanced/settings/)
- [python-dotenv](https://github.com/theskumar/python-dotenv)
- [Environment Variables Best Practices](https://12factor.net/config)

---

## ✅ Checklist

- [ ] Created `.env` file from `.env.example`
- [ ] Updated `PORT` if needed
- [ ] Set `USE_GPU` based on hardware
- [ ] Configured `LOG_LEVEL` appropriately
- [ ] Set `ENVIRONMENT` (development/production)
- [ ] Added Supabase credentials (if using)
- [ ] Tested configuration with `python main.py`
- [ ] Verified `.env` is in `.gitignore`

---

**Your environment is now configured!** 🎉
