# 📝 Logs Directory

This directory stores all server logs, training logs, and monitoring data.

## Structure

```
logs/
├── server/
│   ├── server_2024-01-24.log
│   ├── server_2024-01-25.log
│   └── error.log
├── training/
│   ├── training_2024-01-24.log
│   └── tensorboard/
│       └── events.out.tfevents...
├── inference/
│   ├── detections_2024-01-24.log
│   └── performance.log
└── monitoring/
    ├── metrics.log
    └── alerts.log
```

## Log Types

### Server Logs
- **server_YYYY-MM-DD.log**: Daily server activity
- **error.log**: Error messages and stack traces
- **access.log**: API request logs

### Training Logs
- **training_YYYY-MM-DD.log**: Training progress
- **tensorboard/**: TensorBoard event files
- **results.csv**: Training metrics per epoch

### Inference Logs
- **detections_YYYY-MM-DD.log**: Detection results
- **performance.log**: Inference speed metrics
- **false_positives.log**: Flagged false detections

### Monitoring Logs
- **metrics.log**: System metrics (CPU, RAM, GPU)
- **alerts.log**: Alert history
- **uptime.log**: Server uptime tracking

## Log Format

### Server Log Format
```
[2024-01-24 10:30:00] [INFO] Server started on port 8000
[2024-01-24 10:30:15] [INFO] Model loaded: rtdetr-x.pt
[2024-01-24 10:31:00] [INFO] POST /analyze-frame - 200 OK (52ms)
[2024-01-24 10:31:05] [WARNING] High inference time: 150ms
[2024-01-24 10:31:10] [ERROR] Failed to decode image: Invalid format
```

### Detection Log Format
```json
{
  "timestamp": "2024-01-24T10:30:00",
  "camera_id": "cam_001",
  "threat_level": "medium",
  "detections": [
    {"class": "person", "confidence": 0.95},
    {"class": "backpack", "confidence": 0.87}
  ],
  "inference_time_ms": 52
}
```

## Log Rotation

Logs are rotated daily to prevent disk space issues:
- Keep last 30 days of logs
- Compress old logs (gzip)
- Delete logs older than 90 days

### Configure Log Rotation

Create `logrotate.conf`:
```
/path/to/logs/*.log {
    daily
    rotate 30
    compress
    delaycompress
    missingok
    notifempty
}
```

## Viewing Logs

### Real-time Monitoring
```bash
# Server logs
tail -f logs/server/server_$(date +%Y-%m-%d).log

# Training logs
tail -f logs/training/training_$(date +%Y-%m-%d).log

# All errors
tail -f logs/server/error.log
```

### Search Logs
```bash
# Find errors
grep "ERROR" logs/server/*.log

# Find specific detection
grep "threat_level.*high" logs/inference/*.log

# Count detections per day
grep "threat_detected.*true" logs/inference/*.log | wc -l
```

## TensorBoard

View training progress:
```bash
tensorboard --logdir logs/training/tensorboard
# Open: http://localhost:6006
```

## Log Analysis

### Performance Analysis
```python
import pandas as pd

# Load training results
df = pd.read_csv('logs/training/results.csv')
print(df[['epoch', 'train/box_loss', 'metrics/mAP50']])

# Plot training curve
import matplotlib.pyplot as plt
plt.plot(df['epoch'], df['metrics/mAP50'])
plt.xlabel('Epoch')
plt.ylabel('mAP@50')
plt.title('Training Progress')
plt.show()
```

### Detection Statistics
```python
import json

# Count detections by threat level
threat_counts = {'low': 0, 'medium': 0, 'high': 0, 'critical': 0}

with open('logs/inference/detections_2024-01-24.log') as f:
    for line in f:
        data = json.loads(line)
        threat_counts[data['threat_level']] += 1

print(threat_counts)
```

## Monitoring Dashboard

Create a simple monitoring dashboard:
```python
# monitor.py
import time
import psutil
import logging

logging.basicConfig(
    filename='logs/monitoring/metrics.log',
    level=logging.INFO,
    format='%(asctime)s - %(message)s'
)

while True:
    cpu = psutil.cpu_percent()
    ram = psutil.virtual_memory().percent
    
    logging.info(f"CPU: {cpu}% | RAM: {ram}%")
    time.sleep(60)  # Log every minute
```

## .gitignore

Add to `.gitignore`:
```
logs/**/*.log
logs/**/*.csv
logs/**/events.out.tfevents*
logs/**/*.gz
```

Keep only the structure and README files in Git.

## Best Practices

1. **Log Levels**: Use appropriate levels (DEBUG, INFO, WARNING, ERROR, CRITICAL)
2. **Structured Logging**: Use JSON format for easy parsing
3. **Sensitive Data**: Never log passwords, tokens, or personal data
4. **Performance**: Don't log every frame (sample or aggregate)
5. **Rotation**: Implement log rotation to save disk space
6. **Monitoring**: Set up alerts for critical errors
7. **Backup**: Backup important logs before deletion

## Troubleshooting

### Disk Space Full
```bash
# Check log sizes
du -sh logs/*

# Delete old logs
find logs/ -name "*.log" -mtime +90 -delete

# Compress logs
gzip logs/**/*.log
```

### Missing Logs
```bash
# Check permissions
ls -la logs/

# Create missing directories
mkdir -p logs/{server,training,inference,monitoring}
```

## Notes

- Logs help debug issues and track performance
- Regular monitoring prevents problems
- Keep logs organized and rotated
- Use log analysis for insights
- Set up alerts for critical issues
