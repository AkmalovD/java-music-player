@echo off
echo ========================================
echo  Starting Music Player Client
echo ========================================
echo.

REM Check if compiled
if not exist "bin\com\musicplayer\client\MusicPlayerApp.class" (
    echo Error: Client not compiled. Run compile.bat first.
    pause
    exit /b 1
)

REM Set JavaFX path - MUST MATCH compile.bat
set JAVAFX_PATH=C:\javafx-sdk-21\lib

REM Run client
java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.media -cp bin com.musicplayer.client.MusicPlayerApp

pause
