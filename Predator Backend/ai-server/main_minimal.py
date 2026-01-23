"""
Predator HLS Streaming Server - Minimal Version
Production-grade HLS streaming without AI models
"""
from fastapi import FastAPI, WebSocket, WebSocketDisconnect, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse
import uvicorn
import logging
import os
import asyncio
import shutil
import subprocess
from pathlib import Path
from typing import Dict
import tempfile

# Setup logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

# Configuration
HOST = "0.0.0.0"
PORT = int(os.getenv("PORT", "8000"))  # Use PORT from environment or default to 8000
HLS_BASE_DIR = os.path.join(tempfile.gettempdir(), "predator_hls")

# Active streams tracking
active_streams: Dict[str, Dict] = {}

# Create FastAPI app
app = FastAPI(
    title="Predator HLS Streaming Server",
    description="Production-grade HLS streaming for security cameras",
    version="1.0.0"
)

# CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Create base directory
os.makedirs(HLS_BASE_DIR, exist_ok=True)


@app.on_event("startup")
async def startup_event():
    """Startup event"""
    logger.info("🚀 Starting Predator HLS Streaming Server...")
    logger.info(f"📁 HLS Directory: {HLS_BASE_DIR}")
    logger.info(f"🌐 Server: http://{HOST}:{PORT}")
    logger.info("✅ Server started successfully!")


@app.on_event("shutdown")
async def shutdown_event():
    """Shutdown event"""
    logger.info("Shutting down server...")
    # Cleanup all streams
    for camera_id in list(active_streams.keys()):
        await stop_stream(camera_id)


@app.get("/")
async def root():
    """Root endpoint"""
    return {
        "service": "Predator HLS Streaming Server",
        "version": "1.0.0",
        "status": "running"
    }


@app.get("/health")
async def health_check():
    """Health check endpoint"""
    return {
        "status": "healthy",
        "streaming": {
            "active_streams": len(active_streams),
            "camera_ids": list(active_streams.keys())
        }
    }


@app.websocket("/api/v1/stream/{camera_id}/upload")
async def stream_upload(websocket: WebSocket, camera_id: str):
    """
    WebSocket endpoint for camera to upload frames
    Camera sends JPEG frames, server converts to HLS
    """
    client_host = websocket.client.host if websocket.client else "unknown"
    logger.info(f"=== NEW WEBSOCKET CONNECTION ===")
    logger.info(f"Camera ID: {camera_id}")
    logger.info(f"Client IP: {client_host}")
    
    await websocket.accept()
    logger.info(f"✅ WebSocket accepted for camera {camera_id}")
    
    try:
        # Create stream directory
        stream_dir = os.path.join(HLS_BASE_DIR, camera_id)
        os.makedirs(stream_dir, exist_ok=True)
        logger.info(f"📁 Created stream directory: {stream_dir}")
        
        playlist_path = os.path.join(stream_dir, "playlist.m3u8")
        logger.info(f"📝 Playlist path: {playlist_path}")
        
        # Start FFmpeg process
        logger.info(f"🎬 Starting FFmpeg process...")
        ffmpeg_cmd = [
            "ffmpeg",
            "-f", "image2pipe",
            "-framerate", "15",
            "-i", "-",
            "-c:v", "libx264",
            "-preset", "ultrafast",
            "-tune", "zerolatency",
            "-g", "30",
            "-sc_threshold", "0",
            "-b:v", "1500k",
            "-maxrate", "2000k",
            "-bufsize", "3000k",
            "-pix_fmt", "yuv420p",
            "-f", "hls",
            "-hls_time", "2",
            "-hls_list_size", "10",
            "-hls_flags", "delete_segments+append_list",
            "-hls_segment_filename", os.path.join(stream_dir, "segment_%03d.ts"),
            playlist_path
        ]
        
        process = await asyncio.create_subprocess_exec(
            *ffmpeg_cmd,
            stdin=asyncio.subprocess.PIPE,
            stdout=asyncio.subprocess.PIPE,
            stderr=asyncio.subprocess.PIPE
        )
        
        logger.info(f"✅ FFmpeg process started (PID: {process.pid})")
        
        stream_info = {
            "camera_id": camera_id,
            "stream_dir": stream_dir,
            "playlist_path": playlist_path,
            "process": process,
            "frame_count": 0
        }
        
        active_streams[camera_id] = stream_info
        
        logger.info(f"✅ Stream started for camera {camera_id}")
        logger.info(f"📊 Active streams: {len(active_streams)}")
        
        # Send confirmation
        confirmation = {
            "status": "ready",
            "stream_url": f"/api/v1/stream/{camera_id}/playlist.m3u8",
            "camera_id": camera_id
        }
        logger.info(f"📤 Sending confirmation: {confirmation}")
        await websocket.send_json(confirmation)
        
        frame_count = 0
        
        while True:
            # Receive frame data
            data = await websocket.receive_bytes()
            
            if frame_count == 0:
                logger.info(f"📸 First frame received ({len(data)} bytes)")
            
            # Write frame to FFmpeg stdin
            if process.stdin:
                process.stdin.write(data)
                await process.stdin.drain()
            
            frame_count += 1
            stream_info["frame_count"] = frame_count
            
            # Send acknowledgment every 30 frames
            if frame_count % 30 == 0:
                await websocket.send_json({
                    "status": "streaming",
                    "frames_received": frame_count
                })
                logger.info(f"📹 Camera {camera_id}: {frame_count} frames received")
                
                # Check if playlist was created
                if frame_count == 30 and os.path.exists(playlist_path):
                    logger.info(f"✅ Playlist file created: {playlist_path}")
                elif frame_count == 30:
                    logger.warning(f"⚠️ Playlist not created yet after 30 frames")
                
    except WebSocketDisconnect:
        logger.info(f"📴 Camera {camera_id} disconnected (received {frame_count} frames)")
    except Exception as e:
        logger.error(f"❌ Error in stream upload for camera {camera_id}: {e}")
        logger.error(f"Error type: {type(e).__name__}")
        import traceback
        logger.error(f"Traceback: {traceback.format_exc()}")
    finally:
        # Cleanup stream
        await stop_stream(camera_id)
        await websocket.close()


@app.get("/api/v1/stream/{camera_id}/playlist.m3u8")
async def get_playlist(camera_id: str):
    """Get HLS playlist for camera stream"""
    try:
        playlist_path = os.path.join(HLS_BASE_DIR, camera_id, "playlist.m3u8")
        
        # Check if stream is active
        if camera_id in active_streams:
            # Stream is active, check if playlist exists
            if not os.path.exists(playlist_path):
                # Stream is active but playlist not ready yet
                raise HTTPException(
                    status_code=503,
                    detail="Stream is starting, playlist not ready yet. Please wait a few seconds."
                )
        else:
            # Stream is not active
            raise HTTPException(status_code=404, detail="Stream not found. Camera is not streaming.")
        
        return FileResponse(
            playlist_path,
            media_type="application/vnd.apple.mpegurl",
            headers={
                "Cache-Control": "no-cache, no-store, must-revalidate",
                "Pragma": "no-cache",
                "Expires": "0"
            }
        )
    except HTTPException:
        raise
    except Exception as e:
        logger.error(f"❌ Error serving playlist: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/api/v1/stream/{camera_id}/segment/{segment_name}")
async def get_segment(camera_id: str, segment_name: str):
    """Get HLS video segment"""
    try:
        segment_path = os.path.join(HLS_BASE_DIR, camera_id, segment_name)
        
        if not os.path.exists(segment_path):
            raise HTTPException(status_code=404, detail="Segment not found")
        
        return FileResponse(
            segment_path,
            media_type="video/mp2t",
            headers={
                "Cache-Control": "public, max-age=31536000",
                "Access-Control-Allow-Origin": "*"
            }
        )
    except Exception as e:
        logger.error(f"❌ Error serving segment: {e}")
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/api/v1/stream/{camera_id}/status")
async def get_stream_status(camera_id: str):
    """Get current stream status"""
    if camera_id in active_streams:
        stream_info = active_streams[camera_id]
        return {
            "status": "active",
            "camera_id": camera_id,
            "frames_received": stream_info.get("frame_count", 0)
        }
    else:
        return {
            "status": "inactive",
            "message": "No active stream for this camera"
        }


@app.get("/api/v1/stats")
async def get_stats():
    """Get server statistics"""
    return {
        "streaming": {
            "active_streams": len(active_streams),
            "camera_ids": list(active_streams.keys())
        },
        "hls_directory": HLS_BASE_DIR
    }


async def stop_stream(camera_id: str):
    """Stop streaming for a camera"""
    try:
        if camera_id not in active_streams:
            return
        
        stream_info = active_streams[camera_id]
        process = stream_info.get("process")
        
        if process:
            try:
                # Close stdin to signal end of stream
                if process.stdin:
                    process.stdin.close()
                
                # Wait for process to finish (with timeout)
                await asyncio.wait_for(process.wait(), timeout=5.0)
                
            except asyncio.TimeoutError:
                # Force kill if it doesn't stop gracefully
                process.kill()
                await process.wait()
        
        # Clean up stream directory
        stream_dir = stream_info.get("stream_dir")
        if stream_dir and os.path.exists(stream_dir):
            shutil.rmtree(stream_dir)
        
        # Remove from active streams
        del active_streams[camera_id]
        
        logger.info(f"🛑 Stopped stream for camera {camera_id}")
        
    except Exception as e:
        logger.error(f"❌ Error stopping stream for camera {camera_id}: {e}")


if __name__ == "__main__":
    print("=" * 60)
    print("🎥 Predator HLS Streaming Server")
    print("=" * 60)
    print(f"📁 HLS Directory: {HLS_BASE_DIR}")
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
