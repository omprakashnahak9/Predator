# ⚙️ Configs Directory

This directory contains all configuration files for the AI server, training, and deployment.

## Structure

```
configs/
├── server/
│   ├── development.yaml     # Development server config
│   ├── production.yaml      # Production server config
│   └── testing.yaml         # Testing config
├── training/
│   ├── rtdetr_base.yaml     # Base RT-DETR training config
│   ├── rtdetr_advanced.yaml # Advanced training config
│   └── hyperparameters.yaml # Hyperparameter tuning
├── deployment/
│   ├── docker.yaml          # Docker configuration
│   ├── render.yaml          # Render deployment config
│   └── aws.yaml             # AWS deployment config
└── models/
    ├── rtdetr-x.yaml        # RT-DETR-X model config
    └── custom.yaml          # Custom model config
```

## Configuration Files

### Server Configurations

#### development.yaml
Development server settings.

```yaml
server:
  host: "0.0.0.0"
  port: 8000
  reload: true
  workers: 1
  log_level: "debug"

model:
  path: "models/rtdetr-x.pt"
  device: "cpu"
  confidence: 0.45
  
api:
  cors_origins: ["*"]
  max_upload_size: 10485760  # 10MB
  rate_limit: 100  # requests per minute
```

#### production.yaml
Production server settings.

```yaml
server:
  host: "0.0.0.0"
  port: 8000
  reload: false
  workers: 4
  log_level: "info"

model:
  path: "models/shoplifting_model.pt"
  device: "cuda"
  confidence: 0.50
  
api:
  cors_origins: ["https://yourdomain.com"]
  max_upload_size: 5242880  # 5MB
  rate_limit: 60  # requests per minute
  
monitoring:
  enabled: true
  metrics_port: 9090
```

### Training Configurations

#### rtdetr_base.yaml
Base training configuration.

```yaml
model:
  name: "rtdetr-x"
  pretrained: true

data:
  path: "datasets/shoplifting"
  train: "images/train"
  val: "images/val"
  nc: 15  # number of classes

training:
  epochs: 100
  batch: 16
  imgsz: 640
  device: "cuda"
  workers: 8
  
  # Optimizer
  optimizer: "AdamW"
  lr0: 0.001
  lrf: 0.01
  momentum: 0.937
  weight_decay: 0.0005
  
  # Augmentation
  hsv_h: 0.015
  hsv_s: 0.7
  hsv_v: 0.4
  degrees: 0.0
  translate: 0.1
  scale: 0.5
  flipud: 0.0
  fliplr: 0.5
  mosaic: 1.0
  
  # Loss weights
  box: 7.5
  cls: 0.5
  dfl: 1.5

validation:
  save_period: 10
  patience: 20
  plots: true
```

#### rtdetr_advanced.yaml
Advanced training with hyperparameter tuning.

```yaml
# Extends rtdetr_base.yaml
extends: "rtdetr_base.yaml"

training:
  epochs: 150
  batch: 32
  
  # Advanced augmentation
  mixup: 0.1
  copy_paste: 0.1
  
  # Learning rate schedule
  cos_lr: true
  warmup_epochs: 5
  warmup_momentum: 0.8
  
  # Multi-scale training
  multi_scale: true
  
hyperparameter_tuning:
  enabled: true
  method: "optuna"
  trials: 50
  parameters:
    lr0: [0.0001, 0.01]
    weight_decay: [0.0001, 0.001]
    box: [5.0, 10.0]
```

### Deployment Configurations

#### docker.yaml
Docker deployment configuration.

```yaml
docker:
  image: "predator-ai-server"
  tag: "latest"
  
  build:
    context: "."
    dockerfile: "Dockerfile"
    args:
      PYTHON_VERSION: "3.11"
  
  container:
    name: "predator-ai"
    ports:
      - "8000:8000"
    volumes:
      - "./models:/app/models"
      - "./logs:/app/logs"
    environment:
      MODEL_PATH: "models/shoplifting_model.pt"
      USE_GPU: "true"
    
  resources:
    cpus: "4"
    memory: "8g"
    gpus: "all"
```

#### render.yaml
Render deployment configuration.

```yaml
services:
  - type: web
    name: predator-ai-server
    env: python
    region: oregon
    plan: standard
    
    buildCommand: pip install -r requirements.txt
    startCommand: uvicorn main:app --host 0.0.0.0 --port $PORT
    
    envVars:
      - key: MODEL_PATH
        value: rtdetr-x.pt
      - key: USE_GPU
        value: "false"
      - key: PYTHON_VERSION
        value: "3.11"
    
    healthCheckPath: /health
    
    autoDeploy: true
```

### Model Configurations

#### rtdetr-x.yaml
RT-DETR-X model configuration.

```yaml
model:
  name: "RT-DETR-X"
  architecture: "rtdetr"
  backbone: "HGNetv2"
  neck: "HybridEncoder"
  head: "RTDETRDecoder"
  
  parameters:
    depth_multiple: 1.33
    width_multiple: 1.25
    
  input:
    size: [640, 640]
    channels: 3
    
  output:
    num_classes: 15
    max_detections: 100
    
  inference:
    confidence: 0.45
    iou_threshold: 0.45
    max_det: 300
```

## Using Configurations

### Load Configuration in Python

```python
import yaml

def load_config(config_path):
    with open(config_path, 'r') as f:
        config = yaml.safe_load(f)
    return config

# Load server config
config = load_config('configs/server/production.yaml')
print(config['server']['port'])

# Load training config
train_config = load_config('configs/training/rtdetr_base.yaml')
print(train_config['training']['epochs'])
```

### Override Configuration

```python
# Override specific values
config['training']['epochs'] = 150
config['training']['batch'] = 32

# Save modified config
with open('configs/training/custom.yaml', 'w') as f:
    yaml.dump(config, f)
```

### Environment Variables

Override config with environment variables:

```bash
# Set environment variables
export MODEL_PATH="models/custom_model.pt"
export DEVICE="cuda"
export CONFIDENCE=0.50

# Use in code
import os
model_path = os.getenv('MODEL_PATH', config['model']['path'])
```

## Configuration Best Practices

1. **Separation**: Keep dev/prod configs separate
2. **Defaults**: Provide sensible defaults
3. **Documentation**: Comment all settings
4. **Validation**: Validate configs on load
5. **Secrets**: Never commit secrets (use env vars)
6. **Versioning**: Version control configs
7. **Testing**: Test configs before deployment

## Configuration Validation

```python
from pydantic import BaseModel, validator

class ServerConfig(BaseModel):
    host: str = "0.0.0.0"
    port: int = 8000
    workers: int = 1
    
    @validator('port')
    def validate_port(cls, v):
        if not 1024 <= v <= 65535:
            raise ValueError('Port must be between 1024 and 65535')
        return v

# Validate config
config = ServerConfig(**yaml_config['server'])
```

## .gitignore

Add to `.gitignore`:
```
configs/**/*.local.yaml
configs/**/*.secret.yaml
configs/**/secrets/
*.env
```

## Notes

- Use YAML for human-readable configs
- Keep configs organized by purpose
- Document all configuration options
- Use environment variables for secrets
- Validate configs before use
- Version control all configs (except secrets)
