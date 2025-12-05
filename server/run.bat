@echo off
echo ========================================
echo  Starting Music Player Server
echo ========================================
echo.

REM Check if compiled
if not exist "bin\com\musicplayer\server\MusicServer.class" (
    echo Error: Server not compiled. Run compile.bat first.
    pause
    exit /b 1
)

REM Run server
java -cp bin com.musicplayer.server.MusicServer

pause
