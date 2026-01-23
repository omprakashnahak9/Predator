"""
Predator Socket.IO Streaming Server
Real-time frame streaming using Socket.IO
"""
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
import socketio
import uvicorn
import logging
import os
from typing import Dict
import base64

# Setup logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

# Configuration
HOST = "0.0.0.0"
PORT = int(os.getenv("PORT", "8000"))

# Create Socket.IO server
sio = socketio.AsyncServer(
    async_mode='asgi',
    cors_allowed_origins='*',
    logger=True,
    engineio_logger=True
)

# Create FastAPI app
app = FastAPI(
    title="Predator Socket.IO Streaming Server",
    description="Real-time frame streaming for security cameras",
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

# Active streams tracking
active_streams: Dict[str, Dict] = {}
# Room mapping: camera_id -> set of viewer socket IDs
viewers: Dict[str, set] = {}


@app.on_event("startup")
async def startup_event():
    """Startup event"""
    logger.info("🚀 Starting Predator Socket.IO Streaming Server...")
    logger.info(f"🌐 Server: http://{HOST}:{PORT}")
    logger.info("✅ Server started successfully!")


@app.get("/")
async def root():
    """Root endpoint"""
    return {
        "service": "Predator Socket.IO Streaming Server",
        "version": "1.0.0",
        "status": "running",
        "protocol": "Socket.IO"
    }


@app.get("/health")
async def health_check():
    """Health check endpoint"""
    return {
        "status": "healthy",
        "streaming": {
            "active_cameras": len(active_streams),
            "camera_ids": list(active_streams.keys()),
            "total_viewers": sum(len(v) for v in viewers.values())
        }
    }


@app.get("/api/v1/stats")
async def get_stats():
    """Get server statistics"""
    return {
        "cameras": {
            "active": len(active_streams),
            "ids": list(active_streams.keys())
        },
        "viewers": {
            "total": sum(len(v) for v in viewers.values()),
            "by_camera": {cam_id: len(v) for cam_id, v in viewers.items()}
        }
    }


# Socket.IO Events

@sio.event
async def connect(sid, environ):
    """Client connected"""
    logger.info(f"🔌 Client connected: {sid}")
    return True


@sio.event
async def disconnect(sid):
    """Client disconnected"""
    logger.info(f"📴 Client disconnected: {sid}")
    
    # Remove from viewers
    for camera_id, viewer_set in viewers.items():
        if sid in viewer_set:
            viewer_set.remove(sid)
            logger.info(f"Removed viewer {sid} from camera {camera_id}")
    
    # Remove from active streams if it was a camera
    camera_to_remove = None
    for camera_id, stream_info in active_streams.items():
        if stream_info.get("socket_id") == sid:
            camera_to_remove = camera_id
            break
    
    if camera_to_remove:
        del active_streams[camera_to_remove]
        logger.info(f"🛑 Camera {camera_to_remove} stopped streaming")


@sio.event
async def start_camera(sid, data):
    """Camera starts streaming"""
    camera_id = data.get("camera_id")
    camera_name = data.get("camera_name", "Unknown")
    
    logger.info(f"📹 Camera starting: {camera_id} ({camera_name})")
    
    active_streams[camera_id] = {
        "socket_id": sid,
        "camera_name": camera_name,
        "frame_count": 0,
        "viewers": 0
    }
    
    # Initialize viewers set for this camera
    if camera_id not in viewers:
        viewers[camera_id] = set()
    
    await sio.emit('camera_ready', {
        "status": "ready",
        "camera_id": camera_id,
        "message": "Camera is ready to stream"
    }, room=sid)
    
    logger.info(f"✅ Camera {camera_id} ready to stream")


@sio.event
async def stop_camera(sid, data):
    """Camera stops streaming"""
    camera_id = data.get("camera_id")
    
    if camera_id in active_streams:
        del active_streams[camera_id]
        logger.info(f"🛑 Camera {camera_id} stopped")
        
        # Notify all viewers
        if camera_id in viewers:
            for viewer_sid in viewers[camera_id]:
                await sio.emit('camera_stopped', {
                    "camera_id": camera_id,
                    "message": "Camera stopped streaming"
                }, room=viewer_sid)


@sio.event
async def frame(sid, data):
    """Receive frame from camera and broadcast to viewers"""
    camera_id = data.get("camera_id")
    frame_data = data.get("frame")  # Base64 encoded JPEG
    
    if camera_id not in active_streams:
        logger.warning(f"⚠️ Frame from unknown camera: {camera_id}")
        return
    
    # Update frame count
    active_streams[camera_id]["frame_count"] += 1
    frame_count = active_streams[camera_id]["frame_count"]
    
    # Log every 30 frames
    if frame_count % 30 == 0:
        viewer_count = len(viewers.get(camera_id, set()))
        logger.info(f"📹 Camera {camera_id}: {frame_count} frames, {viewer_count} viewers")
    
    # Broadcast frame to all viewers of this camera
    if camera_id in viewers and viewers[camera_id]:
        await sio.emit('video_frame', {
            "camera_id": camera_id,
            "frame": frame_data,
            "timestamp": data.get("timestamp")
        }, room=list(viewers[camera_id]))


@sio.event
async def join_viewer(sid, data):
    """Viewer joins to watch a camera"""
    camera_id = data.get("camera_id")
    
    logger.info(f"👁️ Viewer {sid} joining camera {camera_id}")
    
    # Check if camera is streaming
    if camera_id not in active_streams:
        await sio.emit('error', {
            "message": f"Camera {camera_id} is not streaming"
        }, room=sid)
        logger.warning(f"⚠️ Viewer tried to join inactive camera: {camera_id}")
        return
    
    # Add viewer to camera's viewer set
    if camera_id not in viewers:
        viewers[camera_id] = set()
    
    viewers[camera_id].add(sid)
    active_streams[camera_id]["viewers"] = len(viewers[camera_id])
    
    await sio.emit('viewer_joined', {
        "status": "joined",
        "camera_id": camera_id,
        "camera_name": active_streams[camera_id]["camera_name"],
        "message": "Successfully joined camera stream"
    }, room=sid)
    
    logger.info(f"✅ Viewer {sid} joined camera {camera_id} ({len(viewers[camera_id])} total viewers)")


@sio.event
async def leave_viewer(sid, data):
    """Viewer leaves camera stream"""
    camera_id = data.get("camera_id")
    
    if camera_id in viewers and sid in viewers[camera_id]:
        viewers[camera_id].remove(sid)
        if camera_id in active_streams:
            active_streams[camera_id]["viewers"] = len(viewers[camera_id])
        logger.info(f"👋 Viewer {sid} left camera {camera_id}")


# Mount Socket.IO app
socket_app = socketio.ASGIApp(
    sio,
    other_asgi_app=app,
    socketio_path='socket.io'
)


if __name__ == "__main__":
    print("=" * 60)
    print("🎥 Predator Socket.IO Streaming Server")
    print("=" * 60)
    print(f"🌐 Server URL: http://{HOST}:{PORT}")
    print(f"📊 Health Check: http://{HOST}:{PORT}/health")
    print(f"🔌 Socket.IO Path: /socket.io")
    print("=" * 60)
    print("Starting server...")
    print()
    
    uvicorn.run(
        socket_app,
        host=HOST,
        port=PORT,
        log_level="info"
    )
