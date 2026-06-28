@echo off
echo ============================================
echo    Grand Palace Hotel Reservation System   
echo ============================================

cd /d "%~dp0"
mkdir out 2>nul
mkdir data 2>nul

echo [1/2] Compiling Java sources...
javac -d out src\hotel\*.java

if %errorlevel% == 0 (
    echo [2/2] Starting application...
    java -cp out hotel.HotelGUI
) else (
    echo Compilation failed. Please ensure JDK is installed.
    pause
)
