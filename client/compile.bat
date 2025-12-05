@echo off
echo ========================================
echo  Compiling Music Player Client
echo ========================================

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin
if not exist "temp" mkdir temp

REM Set JavaFX path - EDIT THIS LINE TO YOUR JAVAFX PATH
set JAVAFX_PATH=C:\javafx-sdk-21\lib

REM Check if JavaFX exists
if not exist "%JAVAFX_PATH%\javafx.base.jar" (
    echo.
    echo ERROR: JavaFX not found at %JAVAFX_PATH%
    echo Please download JavaFX SDK from: https://openjfx.io/
    echo Extract it and edit compile.bat to set the correct JAVAFX_PATH
    echo.
    pause
    exit /b 1
)

REM Copy models from server
xcopy /Y /I ..\server\src\com\musicplayer\models\*.java src\com\musicplayer\models\ >nul 2>&1

REM Copy protocol
xcopy /Y /I ..\shared\src\com\musicplayer\protocol\*.java src\com\musicplayer\protocol\ >nul 2>&1

REM Compile client
javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.media -d bin -sourcepath src src\com\musicplayer\client\*.java src\com\musicplayer\models\*.java src\com\musicplayer\protocol\*.java

if %ERRORLEVEL% EQU 0 (
    REM Copy resources
    if exist "src\style.css" copy "src\style.css" "bin\" >nul
    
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
