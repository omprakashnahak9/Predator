"""
Quick test script for shoplifting detection model
"""

from ultralytics import RTDETR
import cv2
import sys
from pathlib import Path

def test_pretrained_model():
    """Test with pretrained RT-DETR model"""
    print("=" * 60)
    print("🧪 Testing Pretrained RT-DETR-X Model")
    print("=" * 60)
    print()
    
    try:
        print("📦 Loading pretrained model...")
        model = RTDETR('rtdetr-x.pt')
        print("✅ Model loaded successfully!")
        print()
        
        # Test with sample image
        if len(sys.argv) > 1:
            image_path = sys.argv[1]
        else:
            print("⚠️  No image provided. Usage: python test_model.py <image_path>")
            print("   Creating test image...")
            import numpy as np
            test_img = np.zeros((640, 640, 3), dtype=np.uint8)
            cv2.imwrite('test_image.jpg', test_img)
            image_path = 'test_image.jpg'
        
        print(f"🖼️  Testing on: {image_path}")
        
        if not Path(image_path).exists():
            print(f"❌ Image not found: {image_path}")
            return
        
        # Run detection
        print("🔍 Running detection...")
        results = model(image_path, conf=0.45, verbose=False)
        
        # Display results
        print()
        print("📊 Detection Results:")
        print("-" * 60)
        
        for result in results:
            boxes = result.boxes
            if len(boxes) == 0:
                print("   No objects detected")
            else:
                print(f"   Detected {len(boxes)} object(s):")
                for i, box in enumerate(boxes):
                    cls = int(box.cls[0])
                    conf = float(box.conf[0])
                    class_name = model.names[cls]
                    print(f"   {i+1}. {class_name} (confidence: {conf:.2%})")
        
        print("-" * 60)
        print()
        
        # Save result
        output_path = 'detection_result.jpg'
        results[0].save(output_path)
        print(f"💾 Result saved to: {output_path}")
        print()
        
        print("=" * 60)
        print("✅ Test completed successfully!")
        print("=" * 60)
        
    except Exception as e:
        print(f"❌ Error: {e}")
        import traceback
        traceback.print_exc()

def test_custom_model():
    """Test with custom trained model"""
    print("=" * 60)
    print("🧪 Testing Custom Shoplifting Detection Model")
    print("=" * 60)
    print()
    
    model_path = 'shoplifting_model.pt'
    
    if not Path(model_path).exists():
        print(f"❌ Custom model not found: {model_path}")
        print("   Train the model first: python train_shoplifting.py")
        return
    
    try:
        print(f"📦 Loading custom model: {model_path}")
        model = RTDETR(model_path)
        print("✅ Model loaded successfully!")
        print()
        
        # Test with sample image
        if len(sys.argv) > 1:
            image_path = sys.argv[1]
        else:
            print("⚠️  No image provided. Usage: python test_model.py <image_path>")
            return
        
        print(f"🖼️  Testing on: {image_path}")
        
        if not Path(image_path).exists():
            print(f"❌ Image not found: {image_path}")
            return
        
        # Run detection
        print("🔍 Running shoplifting detection...")
        results = model(image_path, conf=0.45, verbose=False)
        
        # Analyze results
        print()
        print("📊 Shoplifting Analysis:")
        print("-" * 60)
        
        person_count = 0
        suspicious_items = []
        threat_level = "low"
        
        for result in results:
            boxes = result.boxes
            if len(boxes) == 0:
                print("   ✓ No suspicious activity detected")
            else:
                print(f"   Detected {len(boxes)} object(s):")
                for i, box in enumerate(boxes):
                    cls = int(box.cls[0])
                    conf = float(box.conf[0])
                    class_name = model.names[cls]
                    
                    print(f"   {i+1}. {class_name} (confidence: {conf:.2%})")
                    
                    if class_name == "person":
                        person_count += 1
                    
                    if class_name in ["backpack", "handbag", "suitcase"]:
                        suspicious_items.append(class_name)
                        threat_level = "medium"
                    
                    if class_name in ["suspicious_behavior", "concealing"]:
                        threat_level = "critical"
        
        print()
        print(f"   👥 People detected: {person_count}")
        print(f"   🎒 Suspicious items: {len(suspicious_items)}")
        print(f"   ⚠️  Threat level: {threat_level.upper()}")
        
        print("-" * 60)
        print()
        
        # Save result
        output_path = 'shoplifting_detection_result.jpg'
        results[0].save(output_path)
        print(f"💾 Result saved to: {output_path}")
        print()
        
        print("=" * 60)
        print("✅ Test completed successfully!")
        print("=" * 60)
        
    except Exception as e:
        print(f"❌ Error: {e}")
        import traceback
        traceback.print_exc()

def main():
    """Main test function"""
    print()
    
    # Check if custom model exists
    if Path('shoplifting_model.pt').exists():
        test_custom_model()
    else:
        print("ℹ️  Custom model not found. Testing with pretrained model...")
        print()
        test_pretrained_model()

if __name__ == "__main__":
    main()
