#!/bin/bash
# Hotel Reservation System - Build & Run Script

echo "============================================"
echo "   Grand Palace Hotel Reservation System   "
echo "============================================"

cd "$(dirname "$0")"

# Create output directory
mkdir -p out data

# Compile
echo "[1/2] Compiling Java sources..."
javac -d out src/hotel/*.java

if [ $? -eq 0 ]; then
    echo "[2/2] Starting application..."
    java -cp out hotel.HotelGUI
else
    echo "Compilation failed. Please ensure JDK is installed."
    exit 1
fi
