"""
Automatic annotation for shoplifting dataset
Uses pretrained YOLO to detect people and creates YOLO format labels
Based on folder structure (shoplifting vs normal)
"""

import cv2
import os
from pathlib import Path
from ultralytics import YOLO
from tqdm import tqdm
import json

def auto_annotate_dataset(frames_dir, output_dir, confidence=0.3):
    """
    Automatically annotate frames using pretrained YOLO
    
    Args:
        frames_dir: Directory with extracted frames
        output_dir: Output directory for annotated dataset
        confidence: Detection confidence threshold
    """
    
    print("=" * 70)
    print("🤖 AUTOMATIC ANNOTATION")
    print("=" * 70)
    print()
    
    # Load pretrained YOLO model (detects people, bags, etc.)
    print("📦 Loading pretrained YOLO model...")
    model = YOLO('yolov8x.pt')  # Most accurate YOLO
    print("✅ Model loaded!")
    print()
    
    # Create output directories
    images_train = Path(output_dir) / 'images' / 'train'
    images_val = Path(output_dir) / 'images' / 'val'
    images_test = Path(output_dir) / 'images' / 'test'
    labels_train = Path(output_dir) / 'labels' / 'train'
    labels_val = Path(output_dir) / 'labels' / 'val'
    labels_test = Path(output_dir) / 'labels' / 'test'
    
    for dir_path in [images_train, images_val, images_test, labels_train, labels_val, labels_test]:
        dir_path.mkdir(parents=True, exist_ok=True)
    
    # Get all frames
    frames = list(Path(frames_dir).glob("*.jpg"))
    print(f"📊 Found {len(frames)} frames")
    print()
    
    # Split into train/val/test (70/20/10)
    train_count = int(len(frames) * 0.7)
    val_count = int(len(frames) * 0.2)
    
    train_frames = frames[:train_count]
    val_frames = frames[train_count:train_count + val_count]
    test_frames = frames[train_count + val_count:]
    
    print(f"📂 Dataset split:")
    print(f"  Train: {len(train_frames)}")
    print(f"  Val: {len(val_frames)}")
    print(f"  Test: {len(test_frames)}")
    print()
    
    # Class mapping
    # 0 = person_shoplifting, 1 = person_normal, 2 = bag, 3 = backpack, 4 = handbag
    COCO_TO_CUSTOM = {
        0: None,  # person - will be mapped based on filename
        24: 2,    # backpack -> bag
        26: 2,    # handbag -> bag
        28: 2,    # suitcase -> bag
    }
    
    stats = {
        'train': {'images': 0, 'labels': 0, 'detections': 0},
        'val': {'images': 0, 'labels': 0, 'detections': 0},
        'test': {'images': 0, 'labels': 0, 'detections': 0}
    }
    
    def process_split(frames_list, split_name, images_dir, labels_dir):
        """Process a dataset split"""
        print(f"🔄 Processing {split_name} set...")
        
        for frame_path in tqdm(frames_list, desc=split_name):
            try:
                # Read image
                img = cv2.imread(str(frame_path))
                if img is None:
                    continue
                
                h, w = img.shape[:2]
                
                # Run detection
                results = model(img, conf=confidence, verbose=False)
                
                # Determine if shoplifting or normal based on filename
                is_shoplifting = frame_path.name.startswith('shoplifting_')
                
                # Create YOLO format label
                labels = []
                detection_count = 0
                
                for result in results:
                    boxes = result.boxes
                    for box in boxes:
                        cls = int(box.cls[0])
                        conf = float(box.conf[0])
                        xyxy = box.xyxy[0].tolist()
                        
                        # Map class
                        if cls == 0:  # person
                            # Label as shoplifting or normal based on folder
                            custom_cls = 0 if is_shoplifting else 1
                        elif cls in COCO_TO_CUSTOM:
                            custom_cls = COCO_TO_CUSTOM[cls]
                        else:
                            continue  # Skip other classes
                        
                        # Convert to YOLO format (normalized)
                        x_center = ((xyxy[0] + xyxy[2]) / 2) / w
                        y_center = ((xyxy[1] + xyxy[3]) / 2) / h
                        width = (xyxy[2] - xyxy[0]) / w
                        height = (xyxy[3] - xyxy[1]) / h
                        
                        # Add to labels
                        labels.append(f"{custom_cls} {x_center:.6f} {y_center:.6f} {width:.6f} {height:.6f}")
                        detection_count += 1
                
                # Save image and label
                if labels:  # Only save if we have detections
                    # Copy image
                    img_name = frame_path.name
                    cv2.imwrite(str(images_dir / img_name), img)
                    
                    # Save label
                    label_name = frame_path.stem + '.txt'
                    with open(labels_dir / label_name, 'w') as f:
                        f.write('\n'.join(labels))
                    
                    stats[split_name]['images'] += 1
                    stats[split_name]['labels'] += 1
                    stats[split_name]['detections'] += detection_count
                
            except Exception as e:
                print(f"Error processing {frame_path}: {e}")
                continue
    
    # Process each split
    process_split(train_frames, 'train', images_train, labels_train)
    process_split(val_frames, 'val', images_val, labels_val)
    process_split(test_frames, 'test', images_test, labels_test)
    
    print()
    print("=" * 70)
    print("✅ ANNOTATION COMPLETE!")
    print("=" * 70)
    print()
    print(f"📊 Results:")
    print(f"  Train: {stats['train']['images']} images, {stats['train']['detections']} detections")
    print(f"  Val: {stats['val']['images']} images, {stats['val']['detections']} detections")
    print(f"  Test: {stats['test']['images']} images, {stats['test']['detections']} detections")
    print()
    print(f"💾 Dataset saved to: {output_dir}")
    print()
    
    # Save stats
    stats_file = Path(output_dir) / 'annotation_stats.json'
    with open(stats_file, 'w') as f:
        json.dump(stats, f, indent=2)
    
    print("=" * 70)
    print("🎯 NEXT STEP:")
    print("=" * 70)
    print()
    print("Train the model:")
    print("  python train_shoplifting.py")
    print()
    print("=" * 70)

def main():
    import argparse
    
    parser = argparse.ArgumentParser(description='Auto-annotate shoplifting dataset')
    parser.add_argument('--frames', default='datasets/shoplifting/raw_frames', help='Frames directory')
    parser.add_argument('--output', default='datasets/shoplifting', help='Output directory')
    parser.add_argument('--confidence', type=float, default=0.3, help='Detection confidence')
    
    args = parser.parse_args()
    
    if not os.path.exists(args.frames):
        print(f"❌ Error: Frames directory not found: {args.frames}")
        print("Run frame extraction first:")
        print("  python extract_all_frames.py --fps 1 --max-frames 30")
        return
    
    auto_annotate_dataset(args.frames, args.output, args.confidence)

if __name__ == "__main__":
    main()
