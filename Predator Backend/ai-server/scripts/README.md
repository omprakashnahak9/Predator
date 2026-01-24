# 🔧 Scripts Directory

This directory contains utility scripts for data processing, model management, and automation.

## Structure

```
scripts/
├── data/
│   ├── extract_frames.py       # Extract frames from video
│   ├── augment_dataset.py      # Data augmentation
│   ├── split_dataset.py        # Train/val/test split
│   └── convert_annotations.py  # Convert label formats
├── model/
│   ├── export_model.py         # Export to ONNX/TensorRT
│   ├── optimize_model.py       # Model optimization
│   └── benchmark_model.py      # Performance benchmarking
├── deployment/
│   ├── deploy_render.sh        # Deploy to Render
│   ├── deploy_docker.sh        # Docker deployment
│   └── health_check.py         # Server health monitoring
└── utils/
    ├── download_dataset.py     # Download datasets
    ├── visualize_results.py    # Visualize detections
    └── generate_report.py      # Generate training report
```

## Available Scripts

### Data Processing Scripts

#### extract_frames.py
Extract frames from video files for training dataset.

```bash
python scripts/data/extract_frames.py \
  --video footage.mp4 \
  --output datasets/shoplifting/images/train \
  --fps 1 \
  --format jpg
```

**Options:**
- `--video`: Input video file
- `--output`: Output directory
- `--fps`: Frames per second to extract
- `--format`: Image format (jpg, png)
- `--resize`: Resize to (width, height)

#### augment_dataset.py
Apply data augmentation to increase dataset size.

```bash
python scripts/data/augment_dataset.py \
  --input datasets/shoplifting/images/train \
  --output datasets/shoplifting/images/train_augmented \
  --augmentations flip,rotate,brightness
```

**Augmentations:**
- `flip`: Horizontal/vertical flip
- `rotate`: Random rotation
- `brightness`: Brightness adjustment
- `contrast`: Contrast adjustment
- `blur`: Gaussian blur
- `noise`: Add noise

#### split_dataset.py
Split dataset into train/val/test sets.

```bash
python scripts/data/split_dataset.py \
  --input datasets/raw \
  --output datasets/shoplifting \
  --split 0.7 0.2 0.1
```

**Options:**
- `--split`: Train/val/test ratios (must sum to 1.0)
- `--shuffle`: Shuffle before splitting
- `--seed`: Random seed for reproducibility

#### convert_annotations.py
Convert between annotation formats (COCO, YOLO, Pascal VOC).

```bash
python scripts/data/convert_annotations.py \
  --input annotations.json \
  --format coco \
  --output datasets/shoplifting/labels \
  --target yolo
```

### Model Management Scripts

#### export_model.py
Export trained model to different formats.

```bash
python scripts/model/export_model.py \
  --model models/shoplifting_model.pt \
  --format onnx \
  --output models/shoplifting_model.onnx
```

**Formats:**
- `onnx`: ONNX format (cross-platform)
- `engine`: TensorRT (NVIDIA GPU)
- `coreml`: CoreML (iOS)
- `tflite`: TensorFlow Lite (mobile)

#### optimize_model.py
Optimize model for faster inference.

```bash
python scripts/model/optimize_model.py \
  --model models/shoplifting_model.pt \
  --method quantization \
  --output models/shoplifting_model_optimized.pt
```

**Methods:**
- `quantization`: INT8 quantization
- `pruning`: Remove redundant weights
- `distillation`: Knowledge distillation

#### benchmark_model.py
Benchmark model performance.

```bash
python scripts/model/benchmark_model.py \
  --model models/shoplifting_model.pt \
  --images datasets/shoplifting/images/test \
  --device cuda
```

**Metrics:**
- Inference time (ms)
- FPS (frames per second)
- Memory usage (MB)
- Accuracy (mAP)

### Deployment Scripts

#### deploy_render.sh
Deploy to Render cloud platform.

```bash
bash scripts/deployment/deploy_render.sh
```

#### deploy_docker.sh
Build and deploy Docker container.

```bash
bash scripts/deployment/deploy_docker.sh
```

#### health_check.py
Monitor server health and send alerts.

```bash
python scripts/deployment/health_check.py \
  --url http://localhost:8000 \
  --interval 60 \
  --alert-email admin@example.com
```

### Utility Scripts

#### download_dataset.py
Download datasets from various sources.

```bash
python scripts/utils/download_dataset.py \
  --source roboflow \
  --dataset shoplifting-detection \
  --output datasets/shoplifting
```

**Sources:**
- `roboflow`: Roboflow Universe
- `kaggle`: Kaggle datasets
- `coco`: COCO dataset
- `openimages`: Open Images

#### visualize_results.py
Visualize detection results.

```bash
python scripts/utils/visualize_results.py \
  --model models/shoplifting_model.pt \
  --image test_image.jpg \
  --output result.jpg
```

#### generate_report.py
Generate training report with metrics and plots.

```bash
python scripts/utils/generate_report.py \
  --training-dir shoplifting_training/rtdetr_shoplifting \
  --output reports/training_report.pdf
```

## Creating New Scripts

### Template Script

```python
#!/usr/bin/env python3
"""
Script Name: my_script.py
Description: Brief description of what this script does
Author: Your Name
Date: 2024-01-24
"""

import argparse
import logging

# Setup logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

def main(args):
    """Main function"""
    logger.info("Starting script...")
    
    # Your code here
    
    logger.info("Script completed!")

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description='Script description')
    parser.add_argument('--input', required=True, help='Input file/directory')
    parser.add_argument('--output', required=True, help='Output file/directory')
    parser.add_argument('--verbose', action='store_true', help='Verbose output')
    
    args = parser.parse_args()
    
    if args.verbose:
        logging.getLogger().setLevel(logging.DEBUG)
    
    main(args)
```

## Best Practices

1. **Documentation**: Add docstrings and comments
2. **Error Handling**: Use try-except blocks
3. **Logging**: Log important steps and errors
4. **Arguments**: Use argparse for CLI arguments
5. **Testing**: Test scripts before committing
6. **Modularity**: Break complex scripts into functions
7. **Reusability**: Make scripts configurable and reusable

## Running Scripts

### Make Scripts Executable (Linux/Mac)
```bash
chmod +x scripts/**/*.py
chmod +x scripts/**/*.sh
```

### Run with Python
```bash
python scripts/data/extract_frames.py --help
```

### Run as Module
```bash
python -m scripts.data.extract_frames --help
```

## Notes

- Keep scripts organized by category
- Document all scripts with README
- Use consistent naming conventions
- Test scripts before deployment
- Version control all scripts
- Add error handling and logging
