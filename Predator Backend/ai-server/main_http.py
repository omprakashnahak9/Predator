"""
Predator HTTP Streaming Server
Simple HTTP-based frame streaming (no WebSocket needed)
"""
from fastapi import FastAPI, HTTPException, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import StreamingResponse, JSONResponse
import uvicorn
import logging
import os
from typing import Dict
import asyncio
import base64
from datetime import datetime

# Setup logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

# Configuration
HOST = "0.0.0.0"
PORT = int(os.getenv("PORT", "8000"))

# Create FastAPI app
app = FastAPI(
    title="Predator HTTP Streaming Server",
    description="Simple HTTP-based frame streaming",
    version="1.0.0"
)

# Add CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Active streams: camera_id -> latest frame data
active_streams: Dict[str, Dict] = {}
# Frame queues for viewers
viewer_queues: Dict[str, asyncio.Queue] = {}


@app.on_event("startup")
async def startup_event():
    """Startup event"""
    logger.info("🚀 Starting Predator HTTP Streaming Server...")
    logger.info(f"🌐 Server: http://{HOST}:{PORT}")
    logger.info("✅ Server started successfully!")


@app.get("/")
async def root():
    """Root endpoint"""
    return {
        "service": "Predator HTTP Streaming Server",
        "version": "1.0.0",
        "status": "running",
        "protocol": "HTTP"
    }


@app.get("/health")
async def health_check():
    """Health check endpoint"""
    return {
        "status": "healthy",
        "streaming": {
            "active_cameras": len(active_streams),
            "camera_ids": list(active_streams.keys())
        }
    }


@app.post("/api/v1/camera/{camera_id}/start")
async def start_camera(camera_id: str, request: Request):
    """Start camera streaming"""
    data = await request.json()
    camera_name = data.get("camera_name", "Unknown")
    
    logger.info(f"📹 Camera starting: {camera_id} ({camera_name})")
    
    active_streams[camera_id] = {
        "camera_name": camera_name,
        "frame_count": 0,
        "last_frame": None,
        "last_update": datetime.now()
    }
    
    return {
        "status": "ready",
        "camera_id": camera_id,
        "message": "Camera is ready to stream"
    }


@app.post("/api/v1/camera/{camera_id}/frame")
async def upload_frame(camera_id: str, request: Request):
    """Upload frame from camera"""
    data = await request.json()
    frame_data = data.get("frame")  # Base64 encoded JPEG
    
    if camera_id not in active_streams:
        raise HTTPException(status_code=404, detail="Camera not found")
    
    # Update frame
    active_streams[camera_id]["last_frame"] = frame_data
    active_streams[camera_id]["frame_count"] += 1
    active_streams[camera_id]["last_update"] = datetime.now()
    
    frame_count = active_streams[camera_id]["frame_count"]
    
    # Log every 30 frames
    if frame_count % 30 == 0:
        logger.info(f"📹 Camera {camera_id}: {frame_count} frames")
    
    return {"status": "ok", "frame_count": frame_count}


@app.get("/api/v1/camera/{camera_id}/frame")
async def get_frame(camera_id: str):
    """Get latest frame from camera"""
    if camera_id not in active_streams:
        raise HTTPException(status_code=404, detail="Camera not streaming")
    
    frame_data = active_streams[camera_id].get("last_frame")
    
    if not frame_data:
        raise HTTPException(status_code=404, detail="No frame available")
    
    return {
        "camera_id": camera_id,
        "frame": frame_data,
        "frame_count": active_streams[camera_id]["frame_count"],
        "timestamp": active_streams[camera_id]["last_update"].isoformat()
    }


@app.get("/api/v1/camera/{camera_id}/status")
async def get_camera_status(camera_id: str):
    """Get camera status"""
    if camera_id in active_streams:
        return {
            "status": "active",
            "camera_id": camera_id,
            "camera_name": active_streams[camera_id]["camera_name"],
            "frame_count": active_streams[camera_id]["frame_count"],
            "has_frame": active_streams[camera_id]["last_frame"] is not None
        }
    else:
        return {
            "status": "inactive",
            "message": "Camera not streaming"
        }


@app.post("/api/v1/camera/{camera_id}/stop")
async def stop_camera(camera_id: str):
    """Stop camera streaming"""
    if camera_id in active_streams:
        del active_streams[camera_id]
        logger.info(f"🛑 Camera {camera_id} stopped")
        return {"status": "stopped"}
    
    raise HTTPException(status_code=404, detail="Camera not found")


@app.get("/api/v1/stats")
async def get_stats():
    """Get server statistics"""
    return {
        "cameras": {
            "active": len(active_streams),
            "ids": list(active_streams.keys())
        }
    }


if __name__ == "__main__":
    print("=" * 60)
    print("🎥 Predator HTTP Streaming Server")
    print("=" * 60)
    print(f"🌐 Server URL: http://{HOST}:{PORT}")
    print(f"📊 Health Check: http://{HOST}:{PORT}/health")
    print("=" * 60)
    print("Starting server...")
    print()
    
    uvicorn.run(
        app,
        host=HOST,
        port=PORT,
        log_level="info"
    )
