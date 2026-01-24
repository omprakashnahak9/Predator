"""
Shoplifting Detection Model Training Script
Train RT-DETR-X on custom shoplifting dataset
"""

from ultralytics import RTDETR
import os
from datetime import datetime

def train_shoplifting_model():
    """
    Train RT-DETR-X model for shoplifting detection
    """
    
    print("=" * 60)
    print("🛒 SHOPLIFTING DETECTION MODEL TRAINING")
    print("=" * 60)
    print(f"Start time: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print()
    
    # Load pretrained RT-DETR-X model
    print("📦 Loading pretrained RT-DETR-X model...")
    model = RTDETR('rtdetr-x.pt')
    print("✅ Model loaded successfully!")
    print()
    
    # Training configuration
    print("⚙️ Training Configuration:")
    config = {
        'data': 'shoplifting_dataset.yaml',  # Dataset config file
        'epochs': 100,                        # Number of training epochs
        'imgsz': 640,                         # Image size
        'batch': 16,                          # Batch size (adjust based on GPU memory)
        'patience': 20,                       # Early stopping patience
        'device': 'cpu',                      # Use CPU (change to 'cuda' if GPU available)
        'workers': 8,                         # Number of data loading workers
        'project': 'shoplifting_training',    # Project name
        'name': 'rtdetr_shoplifting',         # Run name
        'exist_ok': True,                     # Overwrite existing project
        'pretrained': True,                   # Use pretrained weights
        'optimizer': 'AdamW',                 # Optimizer
        'lr0': 0.001,                         # Initial learning rate
        'lrf': 0.01,                          # Final learning rate
        'momentum': 0.937,                    # Momentum
        'weight_decay': 0.0005,               # Weight decay
        'warmup_epochs': 3,                   # Warmup epochs
        'warmup_momentum': 0.8,               # Warmup momentum
        'box': 7.5,                           # Box loss gain
        'cls': 0.5,                           # Class loss gain
        'dfl': 1.5,                           # DFL loss gain
        'save': True,                         # Save checkpoints
        'save_period': 10,                    # Save checkpoint every N epochs
        'cache': False,                       # Cache images for faster training
        'rect': False,                        # Rectangular training
        'cos_lr': True,                       # Cosine learning rate scheduler
        'close_mosaic': 10,                   # Disable mosaic augmentation for last N epochs
        'resume': False,                      # Resume from last checkpoint
        'amp': True,                          # Automatic Mixed Precision
        'fraction': 1.0,                      # Dataset fraction to train on
        'profile': False,                     # Profile ONNX and TensorRT speeds
        'freeze': None,                       # Freeze layers (None = train all)
        'multi_scale': False,                 # Multi-scale training
        'overlap_mask': True,                 # Overlap masks
        'mask_ratio': 4,                      # Mask downsample ratio
        'dropout': 0.0,                       # Dropout rate
        'val': True,                          # Validate during training
        'plots': True,                        # Save plots
    }
    
    for key, value in config.items():
        print(f"  {key}: {value}")
    print()
    
    # Start training
    print("🚀 Starting training...")
    print("=" * 60)
    print()
    
    try:
        results = model.train(**config)
        
        print()
        print("=" * 60)
        print("✅ TRAINING COMPLETED SUCCESSFULLY!")
        print("=" * 60)
        print()
        
        # Print results
        print("📊 Training Results:")
        print(f"  Best mAP@50: {results.results_dict.get('metrics/mAP50(B)', 'N/A')}")
        print(f"  Best mAP@50-95: {results.results_dict.get('metrics/mAP50-95(B)', 'N/A')}")
        print(f"  Final Box Loss: {results.results_dict.get('train/box_loss', 'N/A')}")
        print(f"  Final Class Loss: {results.results_dict.get('train/cls_loss', 'N/A')}")
        print()
        
        # Save final model
        print("💾 Saving final model...")
        model.save('shoplifting_model.pt')
        print("✅ Model saved as 'shoplifting_model.pt'")
        print()
        
        # Export to ONNX for deployment
        print("📦 Exporting to ONNX format...")
        try:
            model.export(format='onnx', dynamic=True, simplify=True)
            print("✅ ONNX model exported successfully!")
        except Exception as e:
            print(f"⚠️ ONNX export failed: {e}")
        print()
        
        print("=" * 60)
        print("🎉 ALL DONE!")
        print(f"End time: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
        print("=" * 60)
        
    except Exception as e:
        print()
        print("=" * 60)
        print(f"❌ TRAINING FAILED: {e}")
        print("=" * 60)
        raise

def validate_model():
    """
    Validate trained model on test dataset
    """
    print("🔍 Validating trained model...")
    
    if not os.path.exists('shoplifting_model.pt'):
        print("❌ Model file not found. Please train the model first.")
        return
    
    model = RTDETR('shoplifting_model.pt')
    
    results = model.val(
        data='shoplifting_dataset.yaml',
        batch=16,
        imgsz=640,
        device='cuda',
        plots=True
    )
    
    print("✅ Validation completed!")
    print(f"  mAP@50: {results.box.map50}")
    print(f"  mAP@50-95: {results.box.map}")

if __name__ == "__main__":
    import argparse
    
    parser = argparse.ArgumentParser(description='Train shoplifting detection model')
    parser.add_argument('--validate', action='store_true', help='Validate trained model')
    args = parser.parse_args()
    
    if args.validate:
        validate_model()
    else:
        train_shoplifting_model()
