"""
Extract frames from video datasets for training
Converts video files into individual frames for annotation
"""

import cv2
import os
from pathlib import Path
import argparse
from tqdm import tqdm
import json

def extract_frames(video_path, output_dir, fps=2, max_frames=None, skip_similar=True):
    """
    Extract frames from video
    
    Args:
        video_path: Path to video file
        output_dir: Directory to save frames
        fps: Frames per second to extract (default: 2 = every 0.5 seconds)
        max_frames: Maximum frames to extract (None = all)
        skip_similar: Skip very similar consecutive frames
    """
    # Create output directory
    os.makedirs(output_dir, exist_ok=True)
    
    # Open video
    cap = cv2.VideoCapture(str(video_path))
    if not cap.isOpened():
        print(f"Error: Cannot open video {video_path}")
        return 0
    
    # Get video properties
    total_frames = int(cap.get(cv2.CAP_PROP_FRAME_COUNT))
    video_fps = cap.get(cv2.CAP_PROP_FPS)
    duration = total_frames / video_fps if video_fps > 0 else 0
    
    print(f"\nVideo: {video_path.name}")
    print(f"Total frames: {total_frames}")
    print(f"FPS: {video_fps:.2f}")
    print(f"Duration: {duration:.2f} seconds")
    print(f"Extracting at: {fps} frames/second")
    
    # Calculate frame interval
    frame_interval = int(video_fps / fps) if fps > 0 else 1
    
    frame_count = 0
    extracted_count = 0
    prev_frame = None
    
    video_name = video_path.stem
    
    with tqdm(total=total_frames, desc="Extracting frames") as pbar:
        while True:
            ret, frame = cap.read()
            if not ret:
                break
            
            # Extract frame at interval
            if frame_count % frame_interval == 0:
                # Skip similar frames (optional)
                if skip_similar and prev_frame is not None:
                    # Calculate difference
                    diff = cv2.absdiff(frame, prev_frame)
                    diff_score = diff.mean()
                    
                    # Skip if too similar (threshold: 5)
                    if diff_score < 5:
                        frame_count += 1
                        pbar.update(1)
                        continue
                
                # Save frame
                frame_filename = f"{video_name}_frame_{extracted_count:06d}.jpg"
                frame_path = os.path.join(output_dir, frame_filename)
                cv2.imwrite(frame_path, frame)
                
                extracted_count += 1
                prev_frame = frame.copy()
                
                # Check max frames limit
                if max_frames and extracted_count >= max_frames:
                    break
            
            frame_count += 1
            pbar.update(1)
    
    cap.release()
    print(f"✓ Extracted {extracted_count} frames from {video_path.name}")
    return extracted_count

def process_video_directory(video_dir, output_dir, fps=2, max_frames_per_video=None):
    """
    Process all videos in a directory
    
    Args:
        video_dir: Directory containing video files
        output_dir: Directory to save extracted frames
        fps: Frames per second to extract
        max_frames_per_video: Max frames per video
    """
    video_dir = Path(video_dir)
    output_dir = Path(output_dir)
    
    # Supported video formats
    video_extensions = ['.mp4', '.avi', '.mov', '.mkv', '.flv', '.wmv', '.webm']
    
    # Find all video files
    video_files = []
    for ext in video_extensions:
        video_files.extend(video_dir.glob(f"*{ext}"))
        video_files.extend(video_dir.glob(f"*{ext.upper()}"))
    
    if not video_files:
        print(f"No video files found in {video_dir}")
        return
    
    print(f"\nFound {len(video_files)} video files")
    print("=" * 60)
    
    total_extracted = 0
    stats = []
    
    for video_path in video_files:
        extracted = extract_frames(
            video_path, 
            output_dir, 
            fps=fps, 
            max_frames=max_frames_per_video
        )
        total_extracted += extracted
        
        stats.append({
            'video': video_path.name,
            'frames_extracted': extracted
        })
    
    # Save extraction stats
    stats_file = output_dir / 'extraction_stats.json'
    with open(stats_file, 'w') as f:
        json.dump(stats, f, indent=2)
    
    print("\n" + "=" * 60)
    print(f"✓ Total frames extracted: {total_extracted}")
    print(f"✓ Saved to: {output_dir}")
    print(f"✓ Stats saved to: {stats_file}")
    print("\n" + "=" * 60)
    print("\nNext steps:")
    print("1. Review extracted frames")
    print("2. Annotate frames using Roboflow, LabelImg, or CVAT")
    print("3. Export annotations in YOLO format")
    print("4. Run prepare_dataset.py to organize for training")

def main():
    parser = argparse.ArgumentParser(description='Extract frames from videos for training')
    parser.add_argument('--video-dir', required=True, help='Directory containing video files')
    parser.add_argument('--output-dir', required=True, help='Directory to save extracted frames')
    parser.add_argument('--fps', type=float, default=2, help='Frames per second to extract (default: 2)')
    parser.add_argument('--max-frames', type=int, default=None, help='Max frames per video (default: no limit)')
    parser.add_argument('--no-skip-similar', action='store_true', help='Do not skip similar frames')
    
    args = parser.parse_args()
    
    process_video_directory(
        args.video_dir,
        args.output_dir,
        fps=args.fps,
        max_frames_per_video=args.max_frames
    )

if __name__ == "__main__":
    # Example usage
    print("""
    ╔════════════════════════════════════════════════════════════╗
    ║         Video Frame Extraction for Training               ║
    ╚════════════════════════════════════════════════════════════╝
    
    Usage:
    ------
    python extract_frames_from_videos.py \\
        --video-dir "path/to/videos" \\
        --output-dir "datasets/shoplifting/raw_frames" \\
        --fps 2 \\
        --max-frames 500
    
    Parameters:
    -----------
    --video-dir     : Directory with your video files
    --output-dir    : Where to save extracted frames
    --fps           : How many frames per second (2 = every 0.5s)
    --max-frames    : Max frames per video (optional)
    
    Example:
    --------
    python extract_frames_from_videos.py \\
        --video-dir "D:/Videos/Shoplifting" \\
        --output-dir "datasets/shoplifting/raw_frames" \\
        --fps 2
    """)
    
    main()
