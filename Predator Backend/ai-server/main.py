"""
Predator AI Detection Server
FastAPI server for YOLO-based threat detection
"""

from fastapi import FastAPI, File, UploadFile, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
import cv2
import numpy as np
from ultralytics import YOLO
import os
from datetime import datetime
from typing import List, Dict, Any
import logging

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="Predator AI Detection Server")

# CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Load YOLO model
MODEL_PATH = os.getenv("YOLO_MODEL_PATH", "yolov8n.pt")
model = None

@app.on_event("startup")
async def startup_event():
    """Load YOLO model on startup"""
    global model
    try:
        logger.info(f"Loading YOLO model: {MODEL_PATH}")
        model = YOLO(MODEL_PATH)
        logger.info("YOLO model loaded successfully")
    except Exception as e:
        logger.error(f"Failed to load YOLO model: {e}")
        raise

@app.get("/")
async def root():
    """Health check endpoint"""
    return {
        "status": "online",
        "service": "Predator AI Detection Server",
        "model": MODEL_PATH,
        "timestamp": datetime.now().isoformat()
    }

@app.get("/health")
async def health():
    """Detailed health check"""
    return {
        "status": "healthy",
        "model_loaded": model is not None,
        "timestamp": datetime.now().isoformat()
    }

@app.post("/detect")
async def detect_objects(file: UploadFile = File(...)):
    """
    Detect objects in uploaded image
    
    Returns:
        - detections: List of detected objects with bounding boxes
        - threat_level: Overall threat assessment (low/medium/high)
        - person_count: Number of people detected
    """
    if model is None:
        raise HTTPException(status_code=503, detail="Model not loaded")
    
    try:
        # Read image
        contents = await file.read()
        nparr = np.frombuffer(contents, np.uint8)
        img = cv2.imdecode(nparr, cv2.IMREAD_COLOR)
        
        if img is None:
            raise HTTPException(status_code=400, detail="Invalid image")
        
        # Run detection
        results = model(img, conf=0.5)
        
        # Process results
        detections = []
        person_count = 0
        threat_level = "low"
        
        for result in results:
            boxes = result.boxes
            for box in boxes:
                cls = int(box.cls[0])
                conf = float(box.conf[0])
                xyxy = box.xyxy[0].tolist()
                
                class_name = model.names[cls]
                
                detection = {
                    "class": class_name,
                    "confidence": conf,
                    "bbox": {
                        "x1": xyxy[0],
                        "y1": xyxy[1],
                        "x2": xyxy[2],
                        "y2": xyxy[3]
                    }
                }
                detections.append(detection)
                
                # Count people
                if class_name == "person":
                    person_count += 1
                
                # Assess threat level
                if class_name in ["knife", "gun", "weapon"]:
                    threat_level = "high"
                elif class_name in ["person"] and person_count > 3:
                    threat_level = "medium"
        
        return {
            "success": True,
            "detections": detections,
            "person_count": person_count,
            "threat_level": threat_level,
            "timestamp": datetime.now().isoformat()
        }
        
    except Exception as e:
        logger.error(f"Detection error: {e}")
        raise HTTPException(status_code=500, detail=str(e))

@app.post("/analyze-frame")
async def analyze_frame(file: UploadFile = File(...)):
    """
    Analyze a single frame for security threats
    Simplified endpoint for mobile app
    """
    result = await detect_objects(file)
    
    # Simplify response for mobile
    return {
        "threat_detected": result["threat_level"] in ["medium", "high"],
        "threat_level": result["threat_level"],
        "person_count": result["person_count"],
        "alert_message": _generate_alert_message(result),
        "timestamp": result["timestamp"]
    }

def _generate_alert_message(detection_result: Dict[str, Any]) -> str:
    """Generate human-readable alert message"""
    threat_level = detection_result["threat_level"]
    person_count = detection_result["person_count"]
    detections = detection_result["detections"]
    
    if threat_level == "high":
        weapons = [d for d in detections if d["class"] in ["knife", "gun", "weapon"]]
        if weapons:
            return f"⚠️ WEAPON DETECTED: {weapons[0]['class'].upper()}"
    
    if threat_level == "medium":
        return f"⚠️ Multiple people detected ({person_count})"
    
    if person_count > 0:
        return f"✓ {person_count} person(s) detected"
    
    return "✓ No threats detected"

if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", 8000))
    uvicorn.run(app, host="0.0.0.0", port=port)
