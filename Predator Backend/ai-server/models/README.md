# 🤖 Models Directory

This directory stores all trained models and pretrained weights.

## Structure

```
models/
├── rtdetr-x.pt              # Pretrained RT-DETR-X (auto-downloaded)
├── shoplifting_model.pt     # Custom trained model
├── shoplifting_model.onnx   # ONNX export (for deployment)
└── checkpoints/             # Training checkpoints
    ├── epoch_10.pt
    ├── epoch_20.pt
    └── best.pt
```

## Model Files

### Pretrained Models

**RT-DETR-X** (Default)
- File: `rtdetr-x.pt`
- Size: ~130 MB
- Accuracy: 55% mAP (COCO dataset)
- Auto-downloads on first run

**Other RT-DETR Models:**
- `rtdetr-l.pt` - Large (87 MB, 52% mAP)
- `rtdetr-m.pt` - Medium (52 MB, 50% mAP)
- `rtdetr-s.pt` - Small (22 MB, 45% mAP)

### Custom Trained Models

**shoplifting_model.pt**
- Your trained model for shoplifting detection
- Created by: `python train_shoplifting.py`
- Target accuracy: 80-92% mAP
- Size: ~130 MB

**shoplifting_model.onnx**
- ONNX export for deployment
- Created automatically during training
- Compatible with ONNX Runtime
- Faster inference on some platforms

## Download Pretrained Models

Models are downloaded automatically, but you can also download manually:

```bash
# RT-DETR-X
wget https://github.com/ultralytics/assets/releases/download/v8.2.0/rtdetr-x.pt

# RT-DETR-L
wget https://github.com/ultralytics/assets/releases/download/v8.2.0/rtdetr-l.pt
```

Or using Python:
```python
from ultralytics import RTDETR
model = RTDETR('rtdetr-x.pt')  # Auto-downloads
```

## Training Checkpoints

During training, checkpoints are saved in `shoplifting_training/rtdetr_shoplifting/weights/`:
- `best.pt` - Best model (highest mAP)
- `last.pt` - Last epoch
- `epoch_N.pt` - Periodic checkpoints (every 10 epochs)

Copy the best model here after training:
```bash
cp shoplifting_training/rtdetr_shoplifting/weights/best.pt models/shoplifting_model.pt
```

## Model Loading Priority

The server loads models in this order:
1. `shoplifting_model.pt` (custom trained) - if exists
2. `rtdetr-x.pt` (pretrained) - fallback

## Model Conversion

### Export to ONNX
```python
from ultralytics import RTDETR
model = RTDETR('shoplifting_model.pt')
model.export(format='onnx', dynamic=True, simplify=True)
```

### Export to TensorRT (GPU optimization)
```python
model.export(format='engine', device=0)
```

### Export to CoreML (iOS)
```python
model.export(format='coreml')
```

## Model Versioning

Keep track of model versions:
```
models/
├── shoplifting_model_v1.0.pt
├── shoplifting_model_v1.1.pt
├── shoplifting_model_v2.0.pt
└── shoplifting_model.pt -> shoplifting_model_v2.0.pt (symlink)
```

## Model Metadata

Create a `model_info.json` for each model:
```json
{
  "name": "shoplifting_model_v1.0",
  "version": "1.0.0",
  "created": "2024-01-24",
  "accuracy": {
    "mAP50": 0.85,
    "mAP50-95": 0.65
  },
  "dataset": {
    "name": "shoplifting_v1",
    "images": 2000,
    "classes": 15
  },
  "training": {
    "epochs": 100,
    "batch_size": 16,
    "time_hours": 6
  }
}
```

## .gitignore

Add to `.gitignore`:
```
models/*.pt
models/*.onnx
models/*.engine
models/checkpoints/
```

Only commit model metadata and README files.

## Notes

- Models are large files (100+ MB)
- Don't commit to Git (use Git LFS or cloud storage)
- Keep backups of trained models
- Document model performance
- Version your models properly
