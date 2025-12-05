@echo off
echo ========================================
echo  Compiling Music Player Server
echo ========================================

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

REM Compile server and models
javac -d bin -sourcepath src src\com\musicplayer\server\*.java src\com\musicplayer\models\*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo  Compilation Successful!
    echo ========================================
    echo.
) else (
    echo.
    echo ========================================
    echo  Compilation Failed!
    echo ========================================
    echo.
    pause
    exit /b 1
)

pause
