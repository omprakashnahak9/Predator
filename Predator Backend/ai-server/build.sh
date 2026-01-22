#!/usr/bin/env bash
# Render build script

set -o errexit

echo "Installing system dependencies..."
apt-get update
apt-get install -y ffmpeg

echo "Installing Python dependencies..."
pip install --upgrade pip
pip install -r requirements-minimal.txt

echo "Build complete!"
