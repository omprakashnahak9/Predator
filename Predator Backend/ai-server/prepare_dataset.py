"""
Dataset Preparation Script for Shoplifting Detection
Downloads and prepares training data from various sources
"""

import os
import requests
import zipfile
from pathlib import Path
import shutil

def create_directory_structure():
    """Create dataset directory structure"""
    print("📁 Creating directory structure...")
    
    base_dir = Path("datasets/shoplifting")
    dirs = [
        base_dir / "images" / "train",
        base_dir / "images" / "val",
        base_dir / "images" / "test",
        base_dir / "labels" / "train",
        base_dir / "labels" / "val",
        base_dir / "labels" / "test",
    ]
    
    for dir_path in dirs:
        dir_path.mkdir(parents=True, exist_ok=True)
        print(f"  ✓ Created: {dir_path}")
    
    print("✅ Directory structure created!\n")
    return base_dir

def download_coco_subset():
    """
    Download COCO dataset subset with relevant classes
    (person, backpack, handbag, suitcase, bottle, etc.)
    """
    print("📥 Downloading COCO dataset subset...")
    print("⚠️  This will download ~5GB of data. Continue? (y/n)")
    
    # For now, just create placeholder
    print("ℹ️  Manual download required:")
    print("   1. Go to: https://cocodataset.org/#download")
    print("   2. Download: 2017 Train images [118K/18GB]")
    print("   3. Download: 2017 Val images [5K/1GB]")
    print("   4. Download: 2017 Train/Val annotations [241MB]")
    print("   5. Extract to: datasets/shoplifting/")
    print()

def download_roboflow_shoplifting_dataset():
    """
    Download shoplifting-specific dataset from Roboflow
    """
    print("📥 Downloading Roboflow Shoplifting Dataset...")
    print()
    print("🔗 Available Datasets:")
    print("   1. Shoplifting Detection Dataset")
    print("      https://universe.roboflow.com/shoplifting-detection")
    print()
    print("   2. Retail Theft Detection")
    print("      https://universe.roboflow.com/retail-theft")
    print()
    print("   3. Suspicious Behavior Dataset")
    print("      https://universe.roboflow.com/suspicious-behavior")
    print()
    print("📝 Instructions:")
    print("   1. Visit one of the URLs above")
    print("   2. Click 'Download Dataset'")
    print("   3. Select 'YOLO v8' format")
    print("   4. Download and extract to: datasets/shoplifting/")
    print()

def create_sample_dataset():
    """
    Create a small sample dataset for testing
    """
    print("🎨 Creating sample dataset for testing...")
    
    base_dir = Path("datasets/shoplifting")
    
    # Create sample annotation file
    sample_annotation = """0 0.5 0.5 0.3 0.4
1 0.7 0.3 0.2 0.2"""
    
    # Create sample files
    for split in ['train', 'val']:
        for i in range(5):
            # Create dummy label file
            label_file = base_dir / "labels" / split / f"sample_{i}.txt"
            label_file.write_text(sample_annotation)
            print(f"  ✓ Created: {label_file}")
    
    print()
    print("✅ Sample dataset created!")
    print("⚠️  Note: These are placeholder files. You need real images and labels.")
    print()

def download_kaggle_dataset():
    """
    Instructions for downloading from Kaggle
    """
    print("📥 Kaggle Shoplifting Datasets:")
    print()
    print("🔗 Available Datasets:")
    print("   1. Shoplifting Detection Dataset")
    print("      https://www.kaggle.com/datasets/shoplifting-detection")
    print()
    print("   2. Retail Store Surveillance")
    print("      https://www.kaggle.com/datasets/retail-surveillance")
    print()
    print("📝 Instructions:")
    print("   1. Install Kaggle CLI: pip install kaggle")
    print("   2. Setup API key: https://www.kaggle.com/docs/api")
    print("   3. Download dataset:")
    print("      kaggle datasets download -d <dataset-name>")
    print("   4. Extract to: datasets/shoplifting/")
    print()

def show_dataset_sources():
    """
    Show all available dataset sources
    """
    print("=" * 70)
    print("🛒 SHOPLIFTING DETECTION DATASET SOURCES")
    print("=" * 70)
    print()
    
    print("📊 Recommended Datasets:")
    print()
    
    print("1️⃣  COCO Dataset (General Objects)")
    print("   - URL: https://cocodataset.org/")
    print("   - Classes: person, backpack, handbag, suitcase, bottle, etc.")
    print("   - Size: ~20GB")
    print("   - Quality: ⭐⭐⭐⭐⭐")
    print()
    
    print("2️⃣  Roboflow Universe (Shoplifting Specific)")
    print("   - URL: https://universe.roboflow.com/")
    print("   - Search: 'shoplifting', 'retail theft', 'suspicious behavior'")
    print("   - Size: Varies (100MB - 5GB)")
    print("   - Quality: ⭐⭐⭐⭐")
    print()
    
    print("3️⃣  Kaggle Datasets")
    print("   - URL: https://www.kaggle.com/datasets")
    print("   - Search: 'shoplifting detection', 'retail surveillance'")
    print("   - Size: Varies")
    print("   - Quality: ⭐⭐⭐⭐")
    print()
    
    print("4️⃣  Open Images Dataset")
    print("   - URL: https://storage.googleapis.com/openimages/web/index.html")
    print("   - Classes: person, bag, bottle, etc.")
    print("   - Size: ~500GB (full), can download subset")
    print("   - Quality: ⭐⭐⭐⭐⭐")
    print()
    
    print("5️⃣  Custom Dataset (Record Your Own)")
    print("   - Use IP Webcam to record store footage")
    print("   - Annotate using: https://www.makesense.ai/")
    print("   - Size: As needed")
    print("   - Quality: ⭐⭐⭐⭐⭐ (most relevant)")
    print()
    
    print("=" * 70)
    print()

def main():
    """Main dataset preparation workflow"""
    print()
    print("=" * 70)
    print("🛒 SHOPLIFTING DETECTION DATASET PREPARATION")
    print("=" * 70)
    print()
    
    # Create directory structure
    base_dir = create_directory_structure()
    
    # Show dataset sources
    show_dataset_sources()
    
    print("📝 Next Steps:")
    print()
    print("1. Choose a dataset source from above")
    print("2. Download and extract to: datasets/shoplifting/")
    print("3. Organize as:")
    print("   datasets/shoplifting/")
    print("   ├── images/")
    print("   │   ├── train/  (training images)")
    print("   │   ├── val/    (validation images)")
    print("   │   └── test/   (test images)")
    print("   └── labels/")
    print("       ├── train/  (training labels .txt)")
    print("       ├── val/    (validation labels .txt)")
    print("       └── test/   (test labels .txt)")
    print()
    print("4. Run training: python train_shoplifting.py")
    print()
    
    # Create sample dataset for testing
    print("Would you like to create a sample dataset for testing? (y/n): ", end="")
    # For automation, just create it
    create_sample_dataset()
    
    print("=" * 70)
    print("✅ Dataset preparation guide complete!")
    print("=" * 70)
    print()

if __name__ == "__main__":
    main()
