"""
Extract frames from shoplifting video dataset
Processes both 'shop lifters' and 'non shop lifters' folders
"""

import cv2
import os
from pathlib import Path
from tqdm import tqdm
import json
import argparse

def count_videos(directory):
    """Count total video files"""
    video_extensions = ['.mp4', '.avi', '.mov', '.mkv']
    count = 0
    for ext in video_extensions:
        count += len(list(Path(directory).glob(f"*{ext}")))
    return count

def extract_frames_from_video(video_path, output_dir, fps=1, max_frames=30, label=""):
    """Extract frames from a single video"""
    cap = cv2.VideoCapture(str(video_path))
    if not cap.isOpened():
        return 0
    
    video_fps = cap.get(cv2.CAP_PROP_FPS)
    frame_interval = int(video_fps / fps) if fps > 0 else 1
    
    frame_count = 0
    extracted_count = 0
    video_name = video_path.stem
    
    while extracted_count < max_frames:
        ret, frame = cap.read()
        if not ret:
            break
        
        if frame_count % frame_interval == 0:
            # Save frame with label prefix
            frame_filename = f"{label}_{video_name}_frame_{extracted_count:04d}.jpg"
            frame_path = os.path.join(output_dir, frame_filename)
            cv2.imwrite(frame_path, frame)
            extracted_count += 1
        
        frame_count += 1
    
    cap.release()
    return extracted_count

def process_dataset(shoplifting_dir, normal_dir, output_dir, fps=1, max_frames_per_video=30):
    """
    Process entire dataset
    
    Args:
        shoplifting_dir: Directory with shoplifting videos
        normal_dir: Directory with normal shopping videos
        output_dir: Output directory for frames
        fps: Frames per second to extract
        max_frames_per_video: Maximum frames per video
    """
    
    print("=" * 70)
    print("🎬 SHOPLIFTING DATASET FRAME EXTRACTION")
    print("=" * 70)
    print()
    
    # Create output directory
    os.makedirs(output_dir, exist_ok=True)
    
    # Count videos
    shoplifting_count = count_videos(shoplifting_dir)
    normal_count = count_videos(normal_dir)
    total_videos = shoplifting_count + normal_count
    
    print(f"📊 Dataset Statistics:")
    print(f"  Shoplifting videos: {shoplifting_count}")
    print(f"  Normal videos: {normal_count}")
    print(f"  Total videos: {total_videos}")
    print()
    
    print(f"⚙️ Extraction Settings:")
    print(f"  FPS: {fps} (1 frame every {1/fps:.1f} seconds)")
    print(f"  Max frames per video: {max_frames_per_video}")
    print(f"  Expected total frames: ~{total_videos * max_frames_per_video:,}")
    print()
    
    # Statistics
    stats = {
        'shoplifting_videos': shoplifting_count,
        'normal_videos': normal_count,
        'total_videos': total_videos,
        'shoplifting_frames': 0,
        'normal_frames': 0,
        'total_frames': 0,
        'failed_videos': []
    }
    
    # Process shoplifting videos
    print("🚨 Processing SHOPLIFTING videos...")
    print("-" * 70)
    
    shoplifting_videos = list(Path(shoplifting_dir).glob("*.mp4"))
    for video_path in tqdm(shoplifting_videos, desc="Shoplifting"):
        try:
            extracted = extract_frames_from_video(
                video_path, 
                output_dir, 
                fps=fps, 
                max_frames=max_frames_per_video,
                label="shoplifting"
            )
            stats['shoplifting_frames'] += extracted
        except Exception as e:
            stats['failed_videos'].append({
                'video': str(video_path),
                'error': str(e)
            })
    
    print()
    
    # Process normal videos
    print("✅ Processing NORMAL shopping videos...")
    print("-" * 70)
    
    normal_videos = list(Path(normal_dir).glob("*.mp4"))
    for video_path in tqdm(normal_videos, desc="Normal"):
        try:
            extracted = extract_frames_from_video(
                video_path, 
                output_dir, 
                fps=fps, 
                max_frames=max_frames_per_video,
                label="normal"
            )
            stats['normal_frames'] += extracted
        except Exception as e:
            stats['failed_videos'].append({
                'video': str(video_path),
                'error': str(e)
            })
    
    print()
    
    # Calculate totals
    stats['total_frames'] = stats['shoplifting_frames'] + stats['normal_frames']
    
    # Save statistics
    stats_file = Path(output_dir) / 'extraction_stats.json'
    with open(stats_file, 'w') as f:
        json.dump(stats, f, indent=2)
    
    # Print summary
    print("=" * 70)
    print("✅ EXTRACTION COMPLETE!")
    print("=" * 70)
    print()
    print(f"📊 Results:")
    print(f"  Shoplifting frames: {stats['shoplifting_frames']:,}")
    print(f"  Normal frames: {stats['normal_frames']:,}")
    print(f"  Total frames: {stats['total_frames']:,}")
    print(f"  Failed videos: {len(stats['failed_videos'])}")
    print()
    print(f"💾 Frames saved to: {output_dir}")
    print(f"📈 Stats saved to: {stats_file}")
    print()
    
    if stats['failed_videos']:
        print(f"⚠️ {len(stats['failed_videos'])} videos failed to process")
        print("   Check extraction_stats.json for details")
        print()
    
    print("=" * 70)
    print("🎯 NEXT STEPS:")
    print("=" * 70)
    print()
    print("1. Review extracted frames:")
    print(f"   Open folder: {output_dir}")
    print()
    print("2. Annotate frames using Roboflow:")
    print("   - Go to: https://roboflow.com")
    print("   - Create project: 'Shoplifting Detection'")
    print("   - Upload all frames")
    print("   - Draw bounding boxes around:")
    print("     • person_shoplifting (in shoplifting frames)")
    print("     • person_normal (in normal frames)")
    print("     • bag, backpack, handbag")
    print("     • concealing, suspicious_behavior")
    print()
    print("3. Export from Roboflow:")
    print("   - Format: YOLO v8")
    print("   - Split: 70% train, 20% val, 10% test")
    print("   - Download and extract to: datasets/shoplifting/")
    print()
    print("4. Train the model:")
    print("   python train_shoplifting.py")
    print()
    print("=" * 70)

def main():
    parser = argparse.ArgumentParser(description='Extract frames from shoplifting dataset')
    parser.add_argument('--fps', type=float, default=1, help='Frames per second (default: 1)')
    parser.add_argument('--max-frames', type=int, default=30, help='Max frames per video (default: 30)')
    parser.add_argument('--output', default='datasets/shoplifting/raw_frames', help='Output directory')
    
    args = parser.parse_args()
    
    # Paths
    shoplifting_dir = "datasets/shoplifting/videos/shop lifters"
    normal_dir = "datasets/shoplifting/videos/non shop lifters"
    output_dir = args.output
    
    # Check if directories exist
    if not os.path.exists(shoplifting_dir):
        print(f"❌ Error: Shoplifting directory not found: {shoplifting_dir}")
        return
    
    if not os.path.exists(normal_dir):
        print(f"❌ Error: Normal directory not found: {normal_dir}")
        return
    
    # Process dataset
    process_dataset(
        shoplifting_dir,
        normal_dir,
        output_dir,
        fps=args.fps,
        max_frames_per_video=args.max_frames
    )

if __name__ == "__main__":
    main()
