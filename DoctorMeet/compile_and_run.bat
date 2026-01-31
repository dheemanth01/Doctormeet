@echo off
echo ========================================
echo    DoctorMeet - Compilation Script
echo ========================================
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH!
    echo Please install Java JDK and try again.
    pause
    exit /b 1
)

echo [1/3] Creating output directory...
if not exist "bin" mkdir bin

echo [2/3] Downloading Gson library...
if not exist "lib" mkdir lib
if not exist "lib\gson-2.10.1.jar" (
    echo Downloading Gson...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar' -OutFile 'lib\gson-2.10.1.jar'"
    if %errorlevel% neq 0 (
        echo ERROR: Failed to download Gson library!
        echo Please download gson-2.10.1.jar manually and place it in the lib folder.
        pause
        exit /b 1
    )
) else (
    echo Gson library already exists.
)

echo [3/3] Compiling Java files...
javac -d bin -cp "lib\gson-2.10.1.jar" src\models\*.java src\utils\*.java src\handlers\*.java src\DoctorMeetServer.java

if %errorlevel% neq 0 (
    echo.
    echo ERROR: Compilation failed!
    echo Please check the error messages above.
    pause
    exit /b 1
)

echo.
echo ========================================
echo     Compilation Successful!
echo ========================================
echo.
echo Starting DoctorMeet Server...
echo.

REM Run the server
java -cp "bin;lib\gson-2.10.1.jar" DoctorMeetServer

pause
