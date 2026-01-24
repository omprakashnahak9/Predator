# 📊 Datasets Directory

This directory contains all training, validation, and test datasets for the shoplifting detection model.

## Structure

```
datasets/
└── shoplifting/
    ├── images/
    │   ├── train/      # Training images (70% of dataset)
    │   ├── val/        # Validation images (20% of dataset)
    │   └── test/       # Test images (10% of dataset)
    └── labels/
        ├── train/      # Training labels (YOLO format .txt)
        ├── val/        # Validation labels
        └── test/       # Test labels
```

## Dataset Requirements

### Minimum Requirements
- **1000+ images** total
- **700 train / 200 val / 100 test** split
- All images must have corresponding label files

### Recommended
- **2000-5000 images** for 80%+ accuracy
- Diverse scenarios (different lighting, angles, stores)
- Balanced classes (equal samples per class)

## Image Format

- **Format**: JPG, PNG
- **Size**: Any (will be resized to 640x640)
- **Naming**: `img001.jpg`, `img002.jpg`, etc.

## Label Format (YOLO)

Each image must have a corresponding `.txt` file with the same name.

**Format**: `class_id center_x center_y width height`

Example (`img001.txt`):
```
0 0.5 0.5 0.3 0.4
1 0.7 0.3 0.2 0.2
```

- All values are normalized (0-1)
- `class_id`: Integer from 0 to (num_classes - 1)
- `center_x, center_y`: Center of bounding box
- `width, height`: Size of bounding box

## Classes

See `shoplifting_dataset.yaml` for class definitions:
- 0: person
- 1: backpack
- 2: handbag
- 3: suitcase
- 4: bottle
- ... (15 classes total)

## How to Get Dataset

### Option 1: Roboflow Universe (Recommended)
1. Visit: https://universe.roboflow.com/
2. Search: "shoplifting detection" or "retail theft"
3. Download as **YOLOv8** format
4. Extract to `datasets/shoplifting/`

### Option 2: Kaggle
```bash
pip install kaggle
kaggle datasets download -d <dataset-name>
unzip <dataset-name>.zip -d datasets/shoplifting/
```

### Option 3: COCO Dataset
```bash
# Download COCO 2017
wget http://images.cocodataset.org/zips/train2017.zip
wget http://images.cocodataset.org/annotations/annotations_trainval2017.zip
# Convert to YOLO format (script needed)
```

### Option 4: Custom Dataset
1. Record footage with IP Webcam
2. Extract frames: `python scripts/extract_frames.py`
3. Annotate with Roboflow or LabelImg
4. Export as YOLO format

## Preparation Script

Run the dataset preparation helper:
```bash
python prepare_dataset.py
```

## Validation

Before training, verify your dataset:
```bash
python -c "
from pathlib import Path
base = Path('datasets/shoplifting')
print(f'Train images: {len(list((base / 'images/train').glob('*.jpg')))}')
print(f'Val images: {len(list((base / 'images/val').glob('*.jpg')))}')
print(f'Train labels: {len(list((base / 'labels/train').glob('*.txt')))}')
print(f'Val labels: {len(list((base / 'labels/val').glob('*.txt')))}')
"
```

## Notes

- Keep images and labels in sync (same filenames)
- Use consistent naming conventions
- Backup your dataset before training
- Don't commit large datasets to Git (use .gitignore)

## .gitignore

Add to `.gitignore`:
```
datasets/shoplifting/images/
datasets/shoplifting/labels/
*.jpg
*.png
*.txt
```

Keep only the structure and README files in Git.
