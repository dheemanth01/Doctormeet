#!/bin/bash

echo "========================================"
echo "   DoctorMeet - Compilation Script"
echo "========================================"
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH!"
    echo "Please install Java JDK and try again."
    exit 1
fi

echo "[1/3] Creating output directory..."
mkdir -p bin

echo "[2/3] Downloading Gson library..."
mkdir -p lib
if [ ! -f "lib/gson-2.10.1.jar" ]; then
    echo "Downloading Gson..."
    curl -L "https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar" -o "lib/gson-2.10.1.jar"
    if [ $? -ne 0 ]; then
        echo "ERROR: Failed to download Gson library!"
        echo "Please download gson-2.10.1.jar manually and place it in the lib folder."
        exit 1
    fi
else
    echo "Gson library already exists."
fi

echo "[3/3] Compiling Java files..."
javac -d bin -cp "lib/gson-2.10.1.jar" src/models/*.java src/utils/*.java src/handlers/*.java src/DoctorMeetServer.java

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Compilation failed!"
    echo "Please check the error messages above."
    exit 1
fi

echo ""
echo "========================================"
echo "    Compilation Successful!"
echo "========================================"
echo ""
echo "Starting DoctorMeet Server..."
echo ""

# Run the server
java -cp "bin:lib/gson-2.10.1.jar" DoctorMeetServer
